package com.example.ui.webview

import android.annotation.SuppressLint
import android.net.Uri
import android.webkit.CookieManager
import android.webkit.WebSettings
import android.webkit.WebView

object DashboardWebViewHelper {

    private const val DESKTOP_USER_AGENT =
        "Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36"

    private val INTERNAL_HOST_SUFFIXES = listOf(
        "script.google.com",
        "script.googleusercontent.com",
        "googleusercontent.com",
        "accounts.google.com",
        "accounts.youtube.com",
        "drive.google.com",
        "docs.google.com",
        "gstatic.com",
        "apis.google.com",
        "googleapis.com",
    )

    @SuppressLint("SetJavaScriptEnabled")
    fun configure(
        webView: WebView,
        defaultUserAgent: String,
        textZoomPercent: Int,
        desktopMode: Boolean,
    ) {
        val cookieManager = CookieManager.getInstance()
        cookieManager.setAcceptCookie(true)
        cookieManager.setAcceptThirdPartyCookies(webView, true)

        webView.settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true
            @Suppress("DEPRECATION")
            databaseEnabled = true
            javaScriptCanOpenWindowsAutomatically = true
            setSupportMultipleWindows(false)
            allowFileAccess = false
            allowContentAccess = true
            mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
            loadWithOverviewMode = true
            useWideViewPort = true
            setSupportZoom(true)
            builtInZoomControls = true
            displayZoomControls = false
            cacheMode = WebSettings.LOAD_DEFAULT
            mediaPlaybackRequiresUserGesture = true
            textZoom = textZoomPercent.coerceIn(80, 130)
            userAgentString = if (desktopMode) {
                DESKTOP_USER_AGENT
            } else {
                sanitizeMobileUserAgent(defaultUserAgent)
            }
        }

        webView.isFocusable = true
        webView.isFocusableInTouchMode = true
    }

    fun applyDisplaySettings(
        webView: WebView,
        defaultUserAgent: String,
        textZoomPercent: Int,
        desktopMode: Boolean,
    ): Boolean {
        val settings = webView.settings
        val clampedZoom = textZoomPercent.coerceIn(80, 130)
        if (settings.textZoom != clampedZoom) {
            settings.textZoom = clampedZoom
        }
        val desiredUa = if (desktopMode) {
            DESKTOP_USER_AGENT
        } else {
            sanitizeMobileUserAgent(defaultUserAgent)
        }
        return if (settings.userAgentString != desiredUa) {
            settings.userAgentString = desiredUa
            true // UA changed; caller should reload
        } else {
            false
        }
    }

    fun shouldKeepInWebView(uri: Uri?): Boolean {
        if (uri == null) return false
        val scheme = uri.scheme?.lowercase() ?: return false
        if (scheme == "about" || scheme == "blob" || scheme == "data") return true
        if (scheme != "https") return false
        val host = uri.host?.lowercase() ?: return false
        return INTERNAL_HOST_SUFFIXES.any { suffix ->
            host == suffix || host.endsWith(".$suffix")
        }
    }

    fun isSafeExternalUri(uri: Uri?): Boolean {
        if (uri == null) return false
        val scheme = uri.scheme?.lowercase() ?: return false
        return scheme == "https" || scheme == "http" || scheme == "mailto" || scheme == "tel"
    }

    private fun sanitizeMobileUserAgent(rawUa: String): String {
        return rawUa.replace("; wv", "").replace("Version/4.0 ", "")
    }
}
