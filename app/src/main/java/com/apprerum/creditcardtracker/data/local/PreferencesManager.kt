package com.apprerum.creditcardtracker.data.local

import android.content.Context
import android.content.SharedPreferences
import com.apprerum.creditcardtracker.ui.theme.ThemeMode
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PreferencesManager @Inject constructor(
    @ApplicationContext context: Context
) {
    private val prefs: SharedPreferences = context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)

    private val _themeMode = MutableStateFlow(getThemeMode())
    val themeMode: StateFlow<ThemeMode> = _themeMode.asStateFlow()

    private val _isOfflineMode = MutableStateFlow(prefs.getBoolean("offline_mode", false))
    val isOfflineMode: StateFlow<Boolean> = _isOfflineMode.asStateFlow()

    fun setThemeMode(mode: ThemeMode) {
        prefs.edit().putString("theme_mode", mode.name).apply()
        _themeMode.value = mode
    }

    private fun getThemeMode(): ThemeMode {
        val modeName = prefs.getString("theme_mode", ThemeMode.NEON.name)
        return try {
            ThemeMode.valueOf(modeName ?: ThemeMode.NEON.name)
        } catch (e: IllegalArgumentException) {
            ThemeMode.NEON
        }
    }

    fun setOfflineMode(enabled: Boolean) {
        prefs.edit().putBoolean("offline_mode", enabled).apply()
        _isOfflineMode.value = enabled
    }

    private val _lastSmsSyncTime = MutableStateFlow<Long?>(prefs.getLong("last_sms_sync_time", 0).let { if (it == 0L) null else it })
    val lastSmsSyncTime: StateFlow<Long?> = _lastSmsSyncTime.asStateFlow()

    private val _isInitialSmsImportCompleted = MutableStateFlow(getInitialSmsImportCompleted())
    val isInitialSmsImportCompleted: StateFlow<Boolean> = _isInitialSmsImportCompleted.asStateFlow()

    fun updateLastSmsSyncTime(timestamp: Long) {
        prefs.edit().putLong("last_sms_sync_time", timestamp).apply()
        _lastSmsSyncTime.value = timestamp
    }

    fun isInitialSmsImportCompleted(): Boolean = _isInitialSmsImportCompleted.value

    fun setInitialSmsImportCompleted(completed: Boolean) {
        prefs.edit().putBoolean("initial_sms_import_completed", completed).apply()
        _isInitialSmsImportCompleted.value = completed
    }

    private fun getInitialSmsImportCompleted(): Boolean {
        if (prefs.contains("initial_sms_import_completed")) {
            return prefs.getBoolean("initial_sms_import_completed", false)
        }

        // Treat users with an existing sync timestamp as already onboarded.
        return prefs.getLong("last_sms_sync_time", 0L) != 0L
    }
}
