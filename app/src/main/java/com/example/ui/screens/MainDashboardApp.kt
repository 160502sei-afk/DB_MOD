package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Analytics
import androidx.compose.material.icons.outlined.CloudSync
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.outlined.Speed
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Analytics
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.R
import com.example.data.DataSourceKind
import com.example.data.PksCsvCodec
import com.example.data.PksDefaultData
import com.example.ui.state.PksTab
import com.example.ui.state.PksViewModel
import com.example.ui.theme.LocalDamaiPalette
import com.example.util.DownloadHelper

@Composable
fun MainDashboardApp(
    pksViewModel: PksViewModel = viewModel(),
) {
    val uiState by pksViewModel.uiState.collectAsStateWithLifecycle()
    val palette = LocalDamaiPalette.current
    val context = LocalContext.current
    val hostView = LocalView.current
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.settings.keepScreenOn) {
        hostView.keepScreenOn = uiState.settings.keepScreenOn
    }

    LaunchedEffect(uiState.snackbar?.id) {
        val event = uiState.snackbar ?: return@LaunchedEffect
        val actionLabel = if (event.reportToOpen != null) "Buka" else null
        val res = snackbarHostState.showSnackbar(
            message = event.message,
            actionLabel = actionLabel,
            duration = if (event.reportToOpen != null) SnackbarDuration.Long else SnackbarDuration.Short,
        )
        if (res == SnackbarResult.ActionPerformed && event.reportToOpen != null) {
            if (!DownloadHelper.openReport(context, event.reportToOpen)) {
                pksViewModel.showMessage("Tidak ada aplikasi untuk membuka file ini")
            }
        }
        pksViewModel.consumeSnackbar()
    }

    val csvImportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri: Uri? ->
        if (uri == null) return@rememberLauncherForActivityResult
        val text = runCatching {
            context.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }
        }.getOrNull()
        if (text.isNullOrBlank()) {
            pksViewModel.showMessage("Gagal membaca file CSV")
        } else {
            val count = pksViewModel.importCsvText(text)
            if (count == 0) {
                pksViewModel.showMessage("Format CSV tidak sesuai template PKS")
            }
        }
    }

    val exportCsvAction: () -> Unit = {
        val csv = PksCsvCodec.toCsv(uiState.filteredRecords)
        val saved = DownloadHelper.saveBytesToDownloads(
            context = context,
            rawFileName = "Laporan_PKS_Damai_Group.csv",
            rawMimeType = "text/csv",
            bytes = csv.toByteArray(Charsets.UTF_8),
        )
        if (saved != null) {
            pksViewModel.addExportedReport(saved, "Laporan tersimpan: ${saved.fileName}")
        } else {
            pksViewModel.showMessage("Gagal menyimpan laporan CSV")
        }
    }

    val downloadTemplateAction: () -> Unit = {
        val sample = PksDefaultData.generate().take(8)
        val csv = PksCsvCodec.toCsv(sample)
        val saved = DownloadHelper.saveBytesToDownloads(
            context = context,
            rawFileName = "Template_Upload_PKS_N1_N2.csv",
            rawMimeType = "text/csv",
            bytes = csv.toByteArray(Charsets.UTF_8),
        )
        if (saved != null) {
            pksViewModel.addExportedReport(saved, "Template tersimpan: ${saved.fileName}")
        } else {
            pksViewModel.showMessage("Gagal mengunduh template CSV")
        }
    }

    val copyUrlAction: () -> Unit = {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val clip = ClipData.newPlainText("Damai PKS", uiState.settings.dashboardUrl)
        clipboard.setPrimaryClip(clip)
        pksViewModel.showMessage("URL Google Apps Script disalin")
    }

    val openBrowserAction: () -> Unit = {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(uiState.settings.dashboardUrl)).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(intent) }
    }

    // Back from secondary tabs returns to Ringkasan; from Live Web returns to native dashboard
    BackHandler(enabled = uiState.showLiveWeb || uiState.activeTab != PksTab.RINGKASAN) {
        if (uiState.showLiveWeb) {
            pksViewModel.closeLiveWeb()
        } else {
            pksViewModel.selectTab(PksTab.RINGKASAN)
        }
    }

    if (uiState.showLiveWeb) {
        DashboardScreen(
            onExitToNative = { pksViewModel.closeLiveWeb() },
        )
        return
    }

    val bgBrush = Brush.verticalGradient(
        colors = listOf(palette.bgGradientEnd, palette.bgDeep, palette.bgVoid)
    )

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .background(bgBrush),
        containerColor = Color.Transparent,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = {
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars),
            )
        },
    ) { innerPadding ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            val useRail = maxWidth >= 720.dp

            val contentArea: @Composable (Modifier) -> Unit = { areaModifier ->
                Column(modifier = areaModifier.fillMaxSize()) {
                    NativeTopBar(
                        activeTab = uiState.activeTab,
                        source = uiState.dataSource,
                        onOpenLiveWeb = { pksViewModel.openLiveWeb() },
                    )
                    Crossfade(
                        targetState = uiState.activeTab,
                        animationSpec = tween(220),
                        label = "tab_crossfade",
                        modifier = Modifier.weight(1f),
                    ) { tab ->
                        when (tab) {
                            PksTab.RINGKASAN -> OverviewTab(
                                uiState = uiState,
                                onUnitSelected = pksViewModel::selectUnit,
                                onMonthSelected = pksViewModel::selectMonth,
                                onResetFilters = pksViewModel::resetFilters,
                                onChartModeChange = pksViewModel::setChartMode,
                                onNavigateTab = pksViewModel::selectTab,
                            )
                            PksTab.PRODUKSI -> ProduksiTab(
                                uiState = uiState,
                                onUnitSelected = pksViewModel::selectUnit,
                                onMonthSelected = pksViewModel::selectMonth,
                                onResetFilters = pksViewModel::resetFilters,
                            )
                            PksTab.BIAYA -> BiayaTab(
                                uiState = uiState,
                                onUnitSelected = pksViewModel::selectUnit,
                                onMonthSelected = pksViewModel::selectMonth,
                                onResetFilters = pksViewModel::resetFilters,
                            )
                            PksTab.KAPASITAS -> KapasitasTab(
                                uiState = uiState,
                                onUnitSelected = pksViewModel::selectUnit,
                                onMonthSelected = pksViewModel::selectMonth,
                                onResetFilters = pksViewModel::resetFilters,
                            )
                            PksTab.DATA -> DataSettingsTab(
                                uiState = uiState,
                                onOpenLiveWeb = { pksViewModel.openLiveWeb() },
                                onCopyUrl = copyUrlAction,
                                onOpenBrowser = openBrowserAction,
                                onImportCsv = {
                                    csvImportLauncher.launch(
                                        arrayOf("text/csv", "text/comma-separated-values", "application/csv", "*/*")
                                    )
                                },
                                onExportCsv = exportCsvAction,
                                onDownloadTemplate = downloadTemplateAction,
                                onUpsertRecord = pksViewModel::upsertRecord,
                                onResetDefaultData = pksViewModel::resetToDefaultData,
                                onThemeSelected = pksViewModel::setTheme,
                                onKeepScreenOnChange = pksViewModel::setKeepScreenOn,
                                onOpenReport = { report ->
                                    if (!DownloadHelper.openReport(context, report)) {
                                        pksViewModel.showMessage("Tidak ada aplikasi untuk membuka file ini")
                                    }
                                },
                            )
                        }
                    }
                }
            }

            if (useRail) {
                Row(modifier = Modifier.fillMaxSize()) {
                    Row(
                        modifier = Modifier
                            .fillMaxHeight()
                            .background(palette.bgDeep)
                            .windowInsetsPadding(
                                WindowInsets.safeDrawing.only(
                                    WindowInsetsSides.Vertical + WindowInsetsSides.Start
                                )
                            )
                    ) {
                        NavigationRail(
                            containerColor = palette.bgDeep,
                            contentColor = palette.textPrimary,
                            modifier = Modifier.width(80.dp),
                        ) {
                            Spacer(modifier = Modifier.weight(1f))
                            PksTab.entries.forEach { tab ->
                                val selected = tab == uiState.activeTab
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { pksViewModel.selectTab(tab) },
                                    icon = {
                                        Icon(
                                            imageVector = tabIcon(tab, selected),
                                            contentDescription = tab.label,
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = tab.label,
                                            style = MaterialTheme.typography.labelSmall,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    },
                                    colors = NavigationRailItemDefaults.colors(
                                        selectedIconColor = palette.textPrimary,
                                        selectedTextColor = palette.accentPrimary,
                                        indicatorColor = palette.accentPrimary.copy(alpha = 0.24f),
                                        unselectedIconColor = palette.textMuted,
                                        unselectedTextColor = palette.textMuted,
                                    ),
                                    modifier = Modifier.testTag("rail_tab_${tab.name.lowercase()}"),
                                )
                            }
                            Spacer(modifier = Modifier.weight(1f))
                        }
                        VerticalDivider(color = palette.border.copy(alpha = 0.65f))
                    }
                    contentArea(Modifier.weight(1f))
                }
            } else {
                Column(modifier = Modifier.fillMaxSize()) {
                    contentArea(Modifier.weight(1f))
                    HorizontalDivider(color = palette.border.copy(alpha = 0.65f))
                    NavigationBar(
                        containerColor = palette.bgDeep,
                        contentColor = palette.textPrimary,
                        windowInsets = WindowInsets.navigationBars,
                    ) {
                        PksTab.entries.forEach { tab ->
                            val selected = tab == uiState.activeTab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { pksViewModel.selectTab(tab) },
                                icon = {
                                    Icon(
                                        imageVector = tabIcon(tab, selected),
                                        contentDescription = tab.label,
                                    )
                                },
                                label = {
                                    Text(
                                        text = tab.label,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                        ),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = palette.textPrimary,
                                    selectedTextColor = palette.accentPrimary,
                                    indicatorColor = palette.accentPrimary.copy(alpha = 0.25f),
                                    unselectedIconColor = palette.textMuted,
                                    unselectedTextColor = palette.textMuted,
                                ),
                                modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}"),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun NativeTopBar(
    activeTab: PksTab,
    source: DataSourceKind,
    onOpenLiveWeb: () -> Unit,
) {
    val palette = LocalDamaiPalette.current
    val logoPreview = if (LocalInspectionMode.current) {
        painterResource(R.drawable.ic_damai_pks_logo_1798603162440)
    } else null

    val subtitle = when (activeTab) {
        PksTab.RINGKASAN -> "Basis Rp/kg TBS N1 • BL & BTL"
        PksTab.PRODUKSI -> "Perbandingan TBS N1, N2, OER & KER"
        PksTab.BIAYA -> "Biaya Langsung & Tidak Langsung"
        PksTab.KAPASITAS -> "Throughput & Downtime Pabrik"
        PksTab.DATA -> "Import CSV, Tema & Web Live"
    }

    val badgeColor = if (source == DataSourceKind.SIMULASI) palette.accentTertiary else palette.positive

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(palette.bgDeep.copy(alpha = 0.92f))
            .windowInsetsPadding(WindowInsets.statusBars),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 8.dp, top = 10.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .border(1.dp, palette.accentTertiary.copy(alpha = 0.45f), RoundedCornerShape(12.dp)),
            ) {
                AsyncImage(
                    model = R.drawable.ic_damai_pks_logo_1798603162440,
                    contentDescription = "Logo Damai PKS",
                    placeholder = logoPreview,
                    error = logoPreview,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = "Damai PKS",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = palette.textPrimary,
                        maxLines = 1,
                    )
                    Row(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(badgeColor.copy(alpha = 0.16f))
                            .border(1.dp, badgeColor.copy(alpha = 0.35f), CircleShape)
                            .padding(horizontal = 7.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(badgeColor)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = source.badgeLabel,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = badgeColor,
                            maxLines = 1,
                        )
                    }
                }
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.textMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            IconButton(
                onClick = onOpenLiveWeb,
                modifier = Modifier.testTag("topbar_live_web_button"),
            ) {
                Icon(
                    imageVector = Icons.Outlined.CloudSync,
                    contentDescription = "Buka Web Live Google Apps Script",
                    tint = palette.accentPrimary,
                    modifier = Modifier.size(23.dp),
                )
            }
        }
        HorizontalDivider(color = palette.border.copy(alpha = 0.5f))
    }
}

private fun tabIcon(tab: PksTab, selected: Boolean): ImageVector = when (tab) {
    PksTab.RINGKASAN -> if (selected) Icons.Rounded.Dashboard else Icons.Outlined.Dashboard
    PksTab.PRODUKSI -> if (selected) Icons.Rounded.Analytics else Icons.Outlined.Analytics
    PksTab.BIAYA -> if (selected) Icons.Rounded.AccountBalanceWallet else Icons.Outlined.AccountBalanceWallet
    PksTab.KAPASITAS -> if (selected) Icons.Rounded.Speed else Icons.Outlined.Speed
    PksTab.DATA -> if (selected) Icons.Rounded.FolderOpen else Icons.Outlined.FolderOpen
}
