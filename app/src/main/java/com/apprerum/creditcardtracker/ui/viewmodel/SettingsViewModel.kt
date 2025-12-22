package com.apprerum.creditcardtracker.ui.viewmodel

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

import com.apprerum.creditcardtracker.data.local.PreferencesManager
import com.apprerum.creditcardtracker.ui.theme.ThemeMode
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val preferencesManager: PreferencesManager
) : ViewModel() {

    val isOfflineMode: StateFlow<Boolean> = preferencesManager.isOfflineMode
    val themeMode: StateFlow<ThemeMode> = preferencesManager.themeMode

    fun toggleOfflineMode(enabled: Boolean) {
        preferencesManager.setOfflineMode(enabled)
    }

    fun setThemeMode(mode: ThemeMode) {
        preferencesManager.setThemeMode(mode)
    }
}
