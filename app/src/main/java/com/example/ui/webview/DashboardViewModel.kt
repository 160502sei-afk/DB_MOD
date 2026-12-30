package com.example.ui.webview

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.DashboardPreferences
import com.example.data.DashboardSettings
import com.example.data.DownloadedReport
import com.example.util.NetworkMonitor
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface DashboardError {
    data object None : DashboardError
    data object Offline : DashboardError
    data class HttpError(val code: Int) : DashboardError
}

data class SnackbarMessage(
    val id: Long,
    val message: String,
    val reportToOpen: DownloadedReport? = null,
)

data class DashboardUiState(
    val settings: DashboardSettings = DashboardSettings(),
    val isSettingsLoaded: Boolean = false,
    val isOnline: Boolean = true,
    val isSplashVisible: Boolean = true,
    val isPageLoading: Boolean = true,
    val loadProgress: Int = 0,
    val currentUrl: String = "",
    val pageTitle: String = "",
    val canGoBack: Boolean = false,
    val error: DashboardError = DashboardError.None,
    val downloadedReports: List<DownloadedReport> = emptyList(),
    val snackbar: SnackbarMessage? = null,
)

class DashboardViewModel(application: Application) : AndroidViewModel(application) {

    private val preferences = DashboardPreferences(application)
    private val networkMonitor = NetworkMonitor(application)

    private val _uiState = MutableStateFlow(DashboardUiState())
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()

    init {
        networkMonitor.start()

        viewModelScope.launch {
            preferences.settings.collect { settings ->
                _uiState.update { state ->
                    state.copy(
                        settings = settings,
                        isSettingsLoaded = true,
                        currentUrl = state.currentUrl.ifEmpty { settings.dashboardUrl },
                    )
                }
            }
        }

        viewModelScope.launch {
            networkMonitor.isOnline.collect { online ->
                _uiState.update { state ->
                    state.copy(isOnline = online)
                }
            }
        }

        // Failsafe: never keep splash screen blocking the user longer than 7 seconds
        viewModelScope.launch {
            delay(7_000L)
            dismissSplash()
        }
    }

    fun onPageStarted(url: String?) {
        _uiState.update { state ->
            state.copy(
                isPageLoading = true,
                loadProgress = state.loadProgress.coerceAtLeast(8),
                currentUrl = url?.takeIf { it.startsWith("https://") } ?: state.currentUrl,
                error = DashboardError.None,
            )
        }
    }

    fun onProgressChanged(progress: Int) {
        _uiState.update { state ->
            val finished = progress >= 100
            state.copy(
                loadProgress = progress.coerceIn(0, 100),
                isPageLoading = !finished,
            )
        }
        if (progress >= 85) {
            dismissSplash()
        }
    }

    fun onPageFinished(url: String?, title: String?, canGoBack: Boolean) {
        _uiState.update { state ->
            state.copy(
                isPageLoading = false,
                loadProgress = 100,
                currentUrl = url?.takeIf { it.startsWith("https://") } ?: state.currentUrl,
                pageTitle = title.orEmpty(),
                canGoBack = canGoBack,
            )
        }
        dismissSplash()
    }

    fun onHistoryUpdated(canGoBack: Boolean) {
        _uiState.update { it.copy(canGoBack = canGoBack) }
    }

    fun onMainFrameError() {
        _uiState.update { state ->
            state.copy(
                isPageLoading = false,
                error = DashboardError.Offline,
            )
        }
        dismissSplash()
    }

    fun onMainFrameHttpError(statusCode: Int) {
        if (statusCode < 400) return
        _uiState.update { state ->
            state.copy(
                isPageLoading = false,
                error = DashboardError.HttpError(statusCode),
            )
        }
        dismissSplash()
    }

    fun clearError() {
        _uiState.update { it.copy(error = DashboardError.None) }
    }

    fun dismissSplash() {
        if (_uiState.value.isSplashVisible) {
            _uiState.update { it.copy(isSplashVisible = false) }
        }
    }

    fun onDownloadSaved(report: DownloadedReport, message: String) {
        _uiState.update { state ->
            state.copy(
                downloadedReports = listOf(report) + state.downloadedReports.take(19),
                snackbar = SnackbarMessage(
                    id = System.nanoTime(),
                    message = message,
                    reportToOpen = report,
                ),
            )
        }
    }

    fun showMessage(message: String) {
        _uiState.update { state ->
            state.copy(
                snackbar = SnackbarMessage(
                    id = System.nanoTime(),
                    message = message,
                ),
            )
        }
    }

    fun consumeSnackbar() {
        _uiState.update { it.copy(snackbar = null) }
    }

    fun updateDashboardUrl(url: String): Boolean {
        val trimmed = url.trim()
        if (!DashboardPreferences.isValidHttpsUrl(trimmed)) return false
        viewModelScope.launch {
            preferences.updateDashboardUrl(trimmed)
        }
        _uiState.update { it.copy(currentUrl = trimmed, error = DashboardError.None) }
        return true
    }

    fun resetDashboardUrl() {
        viewModelScope.launch {
            preferences.resetDashboardUrl()
        }
        _uiState.update { it.copy(error = DashboardError.None) }
    }

    fun updateTextZoom(zoomPercent: Int) {
        viewModelScope.launch {
            preferences.updateTextZoom(zoomPercent)
        }
    }

    fun updateDesktopMode(enabled: Boolean) {
        viewModelScope.launch {
            preferences.updateDesktopMode(enabled)
        }
    }

    fun updateKeepScreenOn(enabled: Boolean) {
        viewModelScope.launch {
            preferences.updateKeepScreenOn(enabled)
        }
    }

    override fun onCleared() {
        super.onCleared()
        networkMonitor.stop()
    }
}
