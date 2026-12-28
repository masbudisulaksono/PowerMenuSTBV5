package com.example.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.R
import com.example.data.DeviceInfo
import com.example.data.PowerAction
import com.example.data.PowerMenuSettings
import com.example.data.RootExecutor
import com.example.data.RootStatus
import com.example.data.SettingsRepository
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class AppDestination {
    POWER_MENU,
    SETTINGS,
}

data class PowerMenuUiState(
    val currentDestination: AppDestination = AppDestination.POWER_MENU,
    val settings: PowerMenuSettings = PowerMenuSettings(),
    val rootStatus: RootStatus = RootStatus.Checking,
    val deviceInfo: DeviceInfo = DeviceInfo("", "", "", "", "", 0, "", ""),
    val pendingAction: PowerAction? = null,
    val executingAction: PowerAction? = null,
    val showResetDialog: Boolean = false,
)

class PowerMenuViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = SettingsRepository(application.applicationContext)
    private val rootExecutor = RootExecutor()

    private val _uiState = MutableStateFlow(
        PowerMenuUiState(deviceInfo = rootExecutor.readDeviceInfo())
    )
    val uiState: StateFlow<PowerMenuUiState> = _uiState.asStateFlow()

    private val _messages = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val messages: SharedFlow<String> = _messages.asSharedFlow()

    init {
        viewModelScope.launch {
            repository.settingsFlow.collect { loadedSettings ->
                _uiState.update { it.copy(settings = loadedSettings) }
            }
        }
        refreshRootStatus(announce = false)
    }

    fun navigateTo(destination: AppDestination) {
        _uiState.update { it.copy(currentDestination = destination) }
    }

    fun refreshRootStatus(announce: Boolean = true) {
        _uiState.update { it.copy(rootStatus = RootStatus.Checking) }
        viewModelScope.launch {
            val status = rootExecutor.checkRootStatus()
            _uiState.update { it.copy(rootStatus = status) }
            if (announce) {
                val app = getApplication<Application>()
                val statusLabel = when (status) {
                    is RootStatus.Checking -> app.getString(R.string.root_status_checking)
                    is RootStatus.Granted -> app.getString(R.string.root_status_granted)
                    is RootStatus.Denied -> app.getString(R.string.root_status_denied)
                    is RootStatus.Unavailable -> app.getString(R.string.root_status_unavailable)
                }
                _messages.tryEmit(app.getString(R.string.msg_root_checked, statusLabel))
            }
        }
    }

    fun onActionSelected(action: PowerAction) {
        if (_uiState.value.settings.confirmBeforeAction) {
            _uiState.update { it.copy(pendingAction = action) }
        } else {
            executeAction(action)
        }
    }

    fun dismissConfirmDialog() {
        _uiState.update { it.copy(pendingAction = null) }
    }

    fun confirmAndExecutePending() {
        val action = _uiState.value.pendingAction ?: return
        _uiState.update { it.copy(pendingAction = null) }
        executeAction(action)
    }

    private fun executeAction(action: PowerAction) {
        if (_uiState.value.executingAction != null) return
        val app = getApplication<Application>()
        val actionTitle = app.getString(action.titleRes)

        _uiState.update { it.copy(executingAction = action) }
        viewModelScope.launch {
            val result = rootExecutor.executePowerCommand(action.command)
            _uiState.update { it.copy(executingAction = null) }
            if (result.success) {
                _messages.tryEmit(app.getString(R.string.msg_command_success, actionTitle))
            } else {
                val detail = result.error
                    .ifBlank { result.output }
                    .ifBlank { "Akses root tidak tersedia (kode ${result.exitCode})." }
                _messages.tryEmit(app.getString(R.string.msg_command_failed, actionTitle, detail))
            }
        }
    }

    fun setBaseTheme(themeId: String) {
        viewModelScope.launch { repository.setBaseTheme(themeId) }
    }

    fun setAccentColor(accentId: String) {
        viewModelScope.launch { repository.setAccentColor(accentId) }
    }

    fun setBackgroundPreset(presetId: String) {
        viewModelScope.launch { repository.setBackgroundPreset(presetId) }
    }

    fun setCardOpacity(opacity: Float) {
        viewModelScope.launch { repository.setCardOpacity(opacity) }
    }

    fun setBgDimAlpha(alpha: Float) {
        viewModelScope.launch { repository.setBgDimAlpha(alpha) }
    }

    fun setActionVisible(actionId: String, visible: Boolean) {
        viewModelScope.launch { repository.setActionVisible(actionId, visible) }
    }

    fun showAllActions() {
        viewModelScope.launch { repository.setHiddenActions(emptySet()) }
    }

    fun applyMinimalActions() {
        viewModelScope.launch { repository.setHiddenActions(PowerAction.minimalHiddenIds) }
    }

    fun setConfirmBeforeAction(enabled: Boolean) {
        viewModelScope.launch { repository.setConfirmBeforeAction(enabled) }
    }

    fun setShowCommandPreview(enabled: Boolean) {
        viewModelScope.launch { repository.setShowCommandPreview(enabled) }
    }

    fun setShowClockHeader(enabled: Boolean) {
        viewModelScope.launch { repository.setShowClockHeader(enabled) }
    }

    fun importCustomBackground(uri: Uri) {
        val app = getApplication<Application>()
        viewModelScope.launch {
            val result = repository.saveCustomBackground(uri)
            result.onSuccess {
                _messages.tryEmit(app.getString(R.string.msg_bg_saved))
            }.onFailure {
                _messages.tryEmit(app.getString(R.string.msg_bg_error))
            }
        }
    }

    fun removeCustomBackground() {
        val app = getApplication<Application>()
        viewModelScope.launch {
            repository.removeCustomBackground()
            _messages.tryEmit(app.getString(R.string.msg_bg_removed))
        }
    }

    fun requestResetDialog() {
        _uiState.update { it.copy(showResetDialog = true) }
    }

    fun dismissResetDialog() {
        _uiState.update { it.copy(showResetDialog = false) }
    }

    fun confirmResetDefaults() {
        val app = getApplication<Application>()
        _uiState.update { it.copy(showResetDialog = false) }
        viewModelScope.launch {
            repository.resetDefaults()
            _messages.tryEmit(app.getString(R.string.msg_reset_done))
        }
    }
}
