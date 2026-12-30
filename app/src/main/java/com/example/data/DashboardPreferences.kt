package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.ui.theme.DamaiThemeId
import com.example.ui.theme.themeIdFromKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

const val DEFAULT_DASHBOARD_URL =
    "https://script.google.com/macros/s/AKfycbx4Yx8WvRV36E20v0mbIB5fGfrEx9TdUqP2zK3u6mnVKzQHfXRN_6TZLc9MFdL6xzgk/exec"

private val Context.dashboardDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "damai_pks_prefs"
)

data class DashboardSettings(
    val dashboardUrl: String = DEFAULT_DASHBOARD_URL,
    val textZoomPercent: Int = 100,
    val desktopMode: Boolean = false,
    val keepScreenOn: Boolean = false,
    val themeId: DamaiThemeId = DamaiThemeId.EMERALD,
)

class DashboardPreferences(private val context: Context) {

    private object Keys {
        val DASHBOARD_URL = stringPreferencesKey("dashboard_url")
        val TEXT_ZOOM_PERCENT = intPreferencesKey("text_zoom_percent")
        val DESKTOP_MODE = booleanPreferencesKey("desktop_mode")
        val KEEP_SCREEN_ON = booleanPreferencesKey("keep_screen_on")
        val THEME_ID = stringPreferencesKey("theme_id")
    }

    val settings: Flow<DashboardSettings> = context.dashboardDataStore.data.map { prefs ->
        val rawUrl = prefs[Keys.DASHBOARD_URL]?.trim().orEmpty()
        DashboardSettings(
            dashboardUrl = if (isValidHttpsUrl(rawUrl)) rawUrl else DEFAULT_DASHBOARD_URL,
            textZoomPercent = (prefs[Keys.TEXT_ZOOM_PERCENT] ?: 100).coerceIn(80, 130),
            desktopMode = prefs[Keys.DESKTOP_MODE] ?: false,
            keepScreenOn = prefs[Keys.KEEP_SCREEN_ON] ?: false,
            themeId = themeIdFromKey(prefs[Keys.THEME_ID]),
        )
    }

    suspend fun updateDashboardUrl(url: String) {
        val trimmed = url.trim()
        if (!isValidHttpsUrl(trimmed)) return
        context.dashboardDataStore.edit { prefs ->
            prefs[Keys.DASHBOARD_URL] = trimmed
        }
    }

    suspend fun resetDashboardUrl() {
        context.dashboardDataStore.edit { prefs ->
            prefs[Keys.DASHBOARD_URL] = DEFAULT_DASHBOARD_URL
        }
    }

    suspend fun updateTextZoom(zoomPercent: Int) {
        context.dashboardDataStore.edit { prefs ->
            prefs[Keys.TEXT_ZOOM_PERCENT] = zoomPercent.coerceIn(80, 130)
        }
    }

    suspend fun updateDesktopMode(enabled: Boolean) {
        context.dashboardDataStore.edit { prefs ->
            prefs[Keys.DESKTOP_MODE] = enabled
        }
    }

    suspend fun updateKeepScreenOn(enabled: Boolean) {
        context.dashboardDataStore.edit { prefs ->
            prefs[Keys.KEEP_SCREEN_ON] = enabled
        }
    }

    suspend fun updateThemeId(themeId: DamaiThemeId) {
        context.dashboardDataStore.edit { prefs ->
            prefs[Keys.THEME_ID] = themeId.key
        }
    }

    companion object {
        fun isValidHttpsUrl(url: String): Boolean {
            return url.startsWith("https://", ignoreCase = true) &&
                url.length > 10 &&
                !url.contains(" ")
        }
    }
}
