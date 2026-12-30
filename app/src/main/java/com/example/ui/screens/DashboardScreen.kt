package com.example.ui.screens

import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.Color as AndroidColor
import android.net.Uri
import android.os.SystemClock
import android.util.Base64
import android.view.ViewGroup
import android.webkit.DownloadListener
import android.webkit.URLUtil
import android.webkit.ValueCallback
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.movableContentOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.R
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.IndigoBorder
import com.example.ui.theme.IndigoVoid
import com.example.ui.webview.BlobDownloadBridge
import com.example.ui.webview.DashboardError
import com.example.ui.webview.DashboardViewModel
import com.example.ui.webview.DashboardWebViewHelper
import com.example.util.DownloadHelper

@Composable
fun DashboardScreen(
    onExitToNative: (() -> Unit)? = null,
    viewModel: DashboardViewModel = viewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val hostView = LocalView.current
    val snackbarHostState = remember { SnackbarHostState() }

    var showSettings by remember { mutableStateOf(false) }
    var webViewRef by remember { mutableStateOf<WebView?>(null) }
    var defaultUserAgent by remember { mutableStateOf("") }
    var lastLoadedUrl by remember { mutableStateOf("") }
    var filePathCallback by remember { mutableStateOf<ValueCallback<Array<Uri>>?>(null) }
    var lastBackPressTime by remember { mutableLongStateOf(0L) }

    val openActionLabel = stringResource(R.string.action_open)
    val pressBackMsg = stringResource(R.string.msg_press_back_again)
    val urlCopiedMsg = stringResource(R.string.msg_url_copied)
    val urlUpdatedMsg = stringResource(R.string.msg_url_updated)
    val cacheClearedMsg = stringResource(R.string.msg_cache_cleared)
    val noViewerMsg = stringResource(R.string.msg_no_viewer)
    val pickerFailedMsg = stringResource(R.string.msg_file_picker_failed)
    val shareChooserTitle = stringResource(R.string.share_chooser_title)

    // Keep screen on toggle for monitoring control rooms
    LaunchedEffect(uiState.settings.keepScreenOn) {
        hostView.keepScreenOn = uiState.settings.keepScreenOn
    }

    // File chooser launcher for Excel (.xlsx, .xls, .csv) and custom Logo uploads
    val fileChooserLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult(),
    ) { result ->
        val callback = filePathCallback
        filePathCallback = null
        if (callback == null) return@rememberLauncherForActivityResult
        if (result.resultCode != Activity.RESULT_OK || result.data == null) {
            callback.onReceiveValue(null)
            return@rememberLauncherForActivityResult
        }
        val uris = WebChromeClient.FileChooserParams.parseResult(result.resultCode, result.data)
        callback.onReceiveValue(uris)
    }

    // Snackbar delivery
    LaunchedEffect(uiState.snackbar?.id) {
        val event = uiState.snackbar ?: return@LaunchedEffect
        val actionLabel = if (event.reportToOpen != null) openActionLabel else null
        val outcome = snackbarHostState.showSnackbar(
            message = event.message,
            actionLabel = actionLabel,
            duration = if (event.reportToOpen != null) SnackbarDuration.Long else SnackbarDuration.Short,
        )
        if (outcome == SnackbarResult.ActionPerformed && event.reportToOpen != null) {
            if (!DownloadHelper.openReport(context, event.reportToOpen)) {
                viewModel.showMessage(noViewerMsg)
            }
        }
        viewModel.consumeSnackbar()
    }

    // Apply zoom and desktop UA changes live
    LaunchedEffect(uiState.settings.textZoomPercent, uiState.settings.desktopMode, webViewRef) {
        val wv = webViewRef ?: return@LaunchedEffect
        if (defaultUserAgent.isEmpty()) return@LaunchedEffect
        val shouldReload = DashboardWebViewHelper.applyDisplaySettings(
            webView = wv,
            defaultUserAgent = defaultUserAgent,
            textZoomPercent = uiState.settings.textZoomPercent,
            desktopMode = uiState.settings.desktopMode,
        )
        if (shouldReload) {
            wv.reload()
        }
    }

    // Load updated endpoint URL when saved from Settings
    LaunchedEffect(uiState.isSettingsLoaded, uiState.settings.dashboardUrl, webViewRef) {
        if (!uiState.isSettingsLoaded) return@LaunchedEffect
        val wv = webViewRef ?: return@LaunchedEffect
        val target = uiState.settings.dashboardUrl
        if (lastLoadedUrl != target) {
            lastLoadedUrl = target
            viewModel.clearError()
            wv.loadUrl(target)
        }
    }

    // Dispose WebView cleanly on exit
    DisposableEffect(Unit) {
        onDispose {
            filePathCallback?.onReceiveValue(null)
            filePathCallback = null
            webViewRef?.apply {
                stopLoading()
                removeJavascriptInterface(BlobDownloadBridge.INTERFACE_NAME)
                destroy()
            }
            webViewRef = null
        }
    }

    // Back navigation: WebView history first, then return to native UI (or double-press to exit)
    BackHandler(enabled = !showSettings) {
        val wv = webViewRef
        if (wv != null && wv.canGoBack() && uiState.error == DashboardError.None) {
            wv.goBack()
            viewModel.onHistoryUpdated(wv.canGoBack())
        } else if (onExitToNative != null) {
            onExitToNative()
        } else {
            val now = SystemClock.elapsedRealtime()
            if (now - lastBackPressTime < 2_000L) {
                (context as? Activity)?.finish()
            } else {
                lastBackPressTime = now
                viewModel.showMessage(pressBackMsg)
            }
        }
    }

    val openInBrowser: () -> Unit = {
        val targetUrl = uiState.currentUrl.ifEmpty { uiState.settings.dashboardUrl }
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(targetUrl)).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(intent) }
    }

    val shareDashboard: () -> Unit = {
        val targetUrl = uiState.currentUrl.ifEmpty { uiState.settings.dashboardUrl }
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, context.getString(R.string.share_text, targetUrl))
        }
        val chooser = Intent.createChooser(shareIntent, shareChooserTitle).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(chooser) }
    }

    val onBackAction: () -> Unit = {
        webViewRef?.let { wv ->
            if (wv.canGoBack()) {
                wv.goBack()
                viewModel.onHistoryUpdated(wv.canGoBack())
            }
        }
    }

    val onReloadAction: () -> Unit = {
        viewModel.clearError()
        val wv = webViewRef
        if (wv != null) {
            if (wv.url.isNullOrBlank()) {
                wv.loadUrl(uiState.settings.dashboardUrl)
            } else {
                wv.reload()
            }
        }
    }

    val onHomeAction: () -> Unit = {
        if (onExitToNative != null) {
            onExitToNative()
        } else {
            viewModel.clearError()
            webViewRef?.loadUrl(uiState.settings.dashboardUrl)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(IndigoVoid),
    ) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = IndigoVoid,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            snackbarHost = {
                SnackbarHost(
                    hostState = snackbarHostState,
                    modifier = Modifier.windowInsetsPadding(WindowInsets.safeDrawing),
                )
            },
        ) { innerPadding ->
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .imePadding(),
            ) {
                val useSideRail = maxWidth >= 720.dp

                val webViewPane = remember {
                    movableContentOf {
                        Box(modifier = Modifier.fillMaxSize()) {
                            AndroidView(
                                modifier = Modifier.fillMaxSize(),
                                factory = { ctx ->
                                    WebView(ctx).apply {
                                        layoutParams = ViewGroup.LayoutParams(
                                            ViewGroup.LayoutParams.MATCH_PARENT,
                                            ViewGroup.LayoutParams.MATCH_PARENT,
                                        )
                                        setBackgroundColor(AndroidColor.parseColor("#090B24"))
                                        defaultUserAgent = settings.userAgentString

                                        DashboardWebViewHelper.configure(
                                            webView = this,
                                            defaultUserAgent = defaultUserAgent,
                                            textZoomPercent = uiState.settings.textZoomPercent,
                                            desktopMode = uiState.settings.desktopMode,
                                        )

                                        val downloadBridge = BlobDownloadBridge(
                                            context = ctx.applicationContext,
                                            onSaved = { report ->
                                                viewModel.onDownloadSaved(
                                                    report = report,
                                                    message = ctx.getString(R.string.msg_download_saved, report.fileName),
                                                )
                                            },
                                            onFailed = { fileName ->
                                                viewModel.showMessage(
                                                    ctx.getString(R.string.msg_download_failed, fileName),
                                                )
                                            },
                                        )
                                        addJavascriptInterface(downloadBridge, BlobDownloadBridge.INTERFACE_NAME)

                                        setDownloadListener(
                                            DownloadListener { url, userAgent, contentDisposition, mimeType, _ ->
                                                handleWebDownload(
                                                    context = ctx,
                                                    webView = this,
                                                    url = url,
                                                    userAgent = userAgent,
                                                    contentDisposition = contentDisposition,
                                                    mimeType = mimeType,
                                                    onSaved = { report ->
                                                        viewModel.onDownloadSaved(
                                                            report = report,
                                                            message = ctx.getString(R.string.msg_download_saved, report.fileName),
                                                        )
                                                    },
                                                    onMessage = { msg -> viewModel.showMessage(msg) },
                                                )
                                            }
                                        )

                                        webViewClient = object : WebViewClient() {
                                            override fun shouldOverrideUrlLoading(
                                                view: WebView?,
                                                request: WebResourceRequest?,
                                            ): Boolean {
                                                val uri = request?.url ?: return false
                                                if (DashboardWebViewHelper.shouldKeepInWebView(uri)) {
                                                    return false
                                                }
                                                if (DashboardWebViewHelper.isSafeExternalUri(uri)) {
                                                    runCatching {
                                                        ctx.startActivity(
                                                            Intent(Intent.ACTION_VIEW, uri).apply {
                                                                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                                            }
                                                        )
                                                    }
                                                }
                                                return true
                                            }

                                            override fun onPageStarted(
                                                view: WebView?,
                                                url: String?,
                                                favicon: android.graphics.Bitmap?,
                                            ) {
                                                super.onPageStarted(view, url, favicon)
                                                viewModel.onPageStarted(url)
                                            }

                                            override fun onPageFinished(view: WebView?, url: String?) {
                                                super.onPageFinished(view, url)
                                                view?.evaluateJavascript(BlobDownloadBridge.INTERCEPTOR_SCRIPT, null)
                                                viewModel.onPageFinished(
                                                    url = url,
                                                    title = view?.title,
                                                    canGoBack = view?.canGoBack() ?: false,
                                                )
                                            }

                                            override fun onReceivedError(
                                                view: WebView?,
                                                request: WebResourceRequest?,
                                                error: WebResourceError?,
                                            ) {
                                                super.onReceivedError(view, request, error)
                                                if (request?.isForMainFrame == true) {
                                                    viewModel.onMainFrameError()
                                                }
                                            }

                                            override fun onReceivedHttpError(
                                                view: WebView?,
                                                request: WebResourceRequest?,
                                                errorResponse: WebResourceResponse?,
                                            ) {
                                                super.onReceivedHttpError(view, request, errorResponse)
                                                if (request?.isForMainFrame == true) {
                                                    val code = errorResponse?.statusCode ?: 500
                                                    if (code >= 400) {
                                                        viewModel.onMainFrameHttpError(code)
                                                    }
                                                }
                                            }
                                        }

                                        webChromeClient = object : WebChromeClient() {
                                            override fun onProgressChanged(view: WebView?, newProgress: Int) {
                                                viewModel.onProgressChanged(newProgress)
                                            }

                                            override fun onShowFileChooser(
                                                webView: WebView?,
                                                callback: ValueCallback<Array<Uri>>?,
                                                params: FileChooserParams?,
                                            ): Boolean {
                                                filePathCallback?.onReceiveValue(null)
                                                filePathCallback = callback
                                                val intent = params?.createIntent()
                                                    ?: Intent(Intent.ACTION_GET_CONTENT).apply {
                                                        addCategory(Intent.CATEGORY_OPENABLE)
                                                        type = "*/*"
                                                    }
                                                return try {
                                                    fileChooserLauncher.launch(intent)
                                                    true
                                                } catch (e: Exception) {
                                                    filePathCallback?.onReceiveValue(null)
                                                    filePathCallback = null
                                                    viewModel.showMessage(pickerFailedMsg)
                                                    false
                                                }
                                            }
                                        }

                                        webViewRef = this
                                        if (uiState.isSettingsLoaded) {
                                            lastLoadedUrl = uiState.settings.dashboardUrl
                                            loadUrl(uiState.settings.dashboardUrl)
                                        }
                                    }
                                },
                                update = { wv ->
                                    webViewRef = wv
                                },
                            )
                        }
                    }
                }

                val mainContent: @Composable (Modifier) -> Unit = { contentModifier ->
                    Column(
                        modifier = contentModifier
                            .fillMaxSize()
                            .windowInsetsPadding(WindowInsets.statusBars),
                    ) {
                        AnimatedVisibility(
                            visible = uiState.isPageLoading && !uiState.isSplashVisible,
                            enter = fadeIn(),
                            exit = fadeOut(),
                        ) {
                            LinearProgressIndicator(
                                progress = { (uiState.loadProgress / 100f).coerceIn(0.05f, 1f) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(3.dp),
                                color = EmeraldAccent,
                                trackColor = IndigoBorder.copy(alpha = 0.35f),
                            )
                        }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth(),
                        ) {
                            webViewPane()

                            if (uiState.error != DashboardError.None) {
                                ErrorStateScreen(
                                    error = uiState.error,
                                    onRetry = onReloadAction,
                                    onOpenBrowser = openInBrowser,
                                )
                            }
                        }
                    }
                }

                if (useSideRail) {
                    Row(modifier = Modifier.fillMaxSize()) {
                        DashboardSideRail(
                            canGoBack = uiState.canGoBack,
                            isLoading = uiState.isPageLoading,
                            onBack = onBackAction,
                            onReload = onReloadAction,
                            onHome = onHomeAction,
                            onShare = shareDashboard,
                            onOpenSettings = { showSettings = true },
                        )
                        mainContent(Modifier.weight(1f))
                    }
                } else {
                    Column(modifier = Modifier.fillMaxSize()) {
                        mainContent(Modifier.weight(1f))
                        DashboardBottomBar(
                            canGoBack = uiState.canGoBack,
                            isLoading = uiState.isPageLoading,
                            onBack = onBackAction,
                            onReload = onReloadAction,
                            onHome = onHomeAction,
                            onShare = shareDashboard,
                            onOpenSettings = { showSettings = true },
                        )
                    }
                }
            }
        }

        SplashOverlay(
            visible = uiState.isSplashVisible,
            progress = uiState.loadProgress,
        )

        if (showSettings) {
            SettingsSheet(
                uiState = uiState,
                onDismiss = { showSettings = false },
                onCopyUrl = {
                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                    val clip = ClipData.newPlainText(
                        context.getString(R.string.app_name),
                        uiState.settings.dashboardUrl,
                    )
                    clipboard.setPrimaryClip(clip)
                    viewModel.showMessage(urlCopiedMsg)
                },
                onOpenBrowser = {
                    showSettings = false
                    openInBrowser()
                },
                onUpdateUrl = { newUrl ->
                    val ok = viewModel.updateDashboardUrl(newUrl)
                    if (ok) {
                        showSettings = false
                        viewModel.showMessage(urlUpdatedMsg)
                    }
                    ok
                },
                onResetUrl = {
                    viewModel.resetDashboardUrl()
                    showSettings = false
                    viewModel.showMessage(urlUpdatedMsg)
                },
                onZoomChange = viewModel::updateTextZoom,
                onDesktopModeChange = viewModel::updateDesktopMode,
                onKeepScreenOnChange = viewModel::updateKeepScreenOn,
                onClearCache = {
                    showSettings = false
                    webViewRef?.apply {
                        clearCache(true)
                        reload()
                    }
                    viewModel.showMessage(cacheClearedMsg)
                },
                onOpenReport = { report ->
                    if (!DownloadHelper.openReport(context, report)) {
                        viewModel.showMessage(noViewerMsg)
                    }
                },
            )
        }
    }
}

private fun handleWebDownload(
    context: Context,
    webView: WebView,
    url: String,
    userAgent: String,
    contentDisposition: String?,
    mimeType: String?,
    onSaved: (com.example.data.DownloadedReport) -> Unit,
    onMessage: (String) -> Unit,
) {
    val fileName = DownloadHelper.sanitizeFileName(
        rawName = URLUtil.guessFileName(url, contentDisposition, mimeType),
        fallbackMimeType = mimeType,
    )

    when {
        url.startsWith("data:", ignoreCase = true) -> {
            val base64Data = url.substringAfter(",", "")
            val bytes = runCatching { Base64.decode(base64Data, Base64.DEFAULT) }.getOrNull()
            if (bytes != null && bytes.isNotEmpty()) {
                val saved = DownloadHelper.saveBytesToDownloads(
                    context = context.applicationContext,
                    rawFileName = fileName,
                    rawMimeType = mimeType,
                    bytes = bytes,
                )
                if (saved != null) {
                    onSaved(saved)
                } else {
                    onMessage(context.getString(R.string.msg_download_failed, fileName))
                }
            } else {
                onMessage(context.getString(R.string.msg_download_failed, fileName))
            }
        }

        url.startsWith("blob:", ignoreCase = true) -> {
            onMessage(context.getString(R.string.msg_download_started, fileName))
            val js = BlobDownloadBridge.buildBlobFetchScript(
                blobUrl = url,
                fileName = fileName,
                mimeType = mimeType.orEmpty(),
            )
            webView.evaluateJavascript(js, null)
        }

        url.startsWith("https://", ignoreCase = true) -> {
            val queued = DownloadHelper.enqueueHttpDownload(
                context = context,
                url = url,
                userAgent = userAgent,
                contentDisposition = contentDisposition,
                mimeType = mimeType,
            )
            if (queued != null) {
                onMessage(context.getString(R.string.msg_download_started, queued))
            } else {
                onMessage(context.getString(R.string.msg_download_failed, fileName))
            }
        }
    }
}
