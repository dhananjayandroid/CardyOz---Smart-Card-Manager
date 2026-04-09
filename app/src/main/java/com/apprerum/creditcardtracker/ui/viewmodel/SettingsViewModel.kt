package com.apprerum.creditcardtracker.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.apprerum.creditcardtracker.debug.DebugSmsFixtureImporter
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

import com.apprerum.creditcardtracker.data.local.PreferencesManager
import com.apprerum.creditcardtracker.ui.theme.ThemeMode
import kotlinx.coroutines.launch
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val preferencesManager: PreferencesManager,
    private val debugSmsFixtureImporter: DebugSmsFixtureImporter
) : ViewModel() {

    val isOfflineMode: StateFlow<Boolean> = preferencesManager.isOfflineMode
    val themeMode: StateFlow<ThemeMode> = preferencesManager.themeMode
    private val _debugImportState = MutableStateFlow<DebugImportUiState>(DebugImportUiState.Idle)
    val debugImportState: StateFlow<DebugImportUiState> = _debugImportState.asStateFlow()

    fun toggleOfflineMode(enabled: Boolean) {
        preferencesManager.setOfflineMode(enabled)
    }

    fun setThemeMode(mode: ThemeMode) {
        preferencesManager.setThemeMode(mode)
    }

    fun importDebugSmsFixture() {
        viewModelScope.launch {
            _debugImportState.value = DebugImportUiState.Importing
            try {
                val summary = withContext(Dispatchers.IO) { debugSmsFixtureImporter.importFixture() }
                _debugImportState.value = DebugImportUiState.Success(
                    total = summary.total,
                    statements = summary.statements,
                    payments = summary.payments,
                    relinkedPayments = summary.relinkedPayments
                )
            } catch (e: Exception) {
                e.printStackTrace()
                _debugImportState.value = DebugImportUiState.Error(
                    e.message ?: "Unable to import debug fixture"
                )
            }
        }
    }

    fun resetDebugImportState() {
        _debugImportState.value = DebugImportUiState.Idle
    }
}

sealed class DebugImportUiState {
    object Idle : DebugImportUiState()
    object Importing : DebugImportUiState()
    data class Success(
        val total: Int,
        val statements: Int,
        val payments: Int,
        val relinkedPayments: Int
    ) : DebugImportUiState()
    data class Error(val message: String) : DebugImportUiState()
}
