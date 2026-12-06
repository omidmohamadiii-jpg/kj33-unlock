package com.kj33unlock.app.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.kj33unlock.app.data.DeviceDetector
import com.kj33unlock.app.data.LogRepository
import com.kj33unlock.app.data.PreferencesRepository
import com.kj33unlock.app.data.ProbeService
import com.kj33unlock.app.data.unlock.AdbMethod
import com.kj33unlock.app.data.unlock.FirmwareMethod
import com.kj33unlock.app.data.unlock.UnlockMethod
import com.kj33unlock.app.data.unlock.UnlockParams
import com.kj33unlock.app.data.unlock.WebAdminMethod
import com.kj33unlock.app.model.DeviceInfo
import com.kj33unlock.app.model.LogEntry
import com.kj33unlock.app.model.ProbeResult
import com.kj33unlock.app.model.UnlockResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class MainUiState(
    val device: DeviceInfo? = null,
    val isDetecting: Boolean = false,
    val isProbing: Boolean = false,
    val probeResult: ProbeResult? = null,
    val selectedMethodIndex: Int = 0,
    val isUnlocking: Boolean = false,
    val unlockResult: UnlockResult? = null,
    val adminUser: String = "admin",
    val adminPass: String = "",
    val firmwareUriOrPath: String = "",
    val firmwareDisplayName: String = "",
    val toolPath: String = "",
    val backedUp: Boolean = false
)

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val prefsRepo = PreferencesRepository(application)
    val logRepo = LogRepository()
    private val detector = DeviceDetector(application, logRepo)
    private val probeService = ProbeService(detector, logRepo)

    val methods: List<UnlockMethod> = listOf(
        WebAdminMethod(detector, logRepo),
        FirmwareMethod(application, detector, logRepo),
        AdbMethod(detector, logRepo)
    )

    val localeCode: StateFlow<String> = prefsRepo.localeCode.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = "fa"
    )

    val darkTheme: StateFlow<Boolean> = prefsRepo.darkTheme.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = true
    )

    val logs: StateFlow<List<LogEntry>> = logRepo.entries

    private val _uiState = MutableStateFlow(MainUiState())
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    fun setLocale(code: String) {
        viewModelScope.launch {
            prefsRepo.setLocaleCode(code)
            logRepo.log("APP", "Language switched to $code")
        }
    }

    fun setDarkTheme(dark: Boolean) {
        viewModelScope.launch {
            prefsRepo.setDarkTheme(dark)
        }
    }

    fun detectDevice() {
        if (_uiState.value.isDetecting) return
        viewModelScope.launch {
            _uiState.update { it.copy(isDetecting = true) }
            try {
                val info = detector.detect()
                _uiState.update { it.copy(device = info) }
            } finally {
                _uiState.update { it.copy(isDetecting = false) }
            }
        }
    }

    fun runProbe() {
        if (_uiState.value.isProbing) return
        viewModelScope.launch {
            _uiState.update { it.copy(isProbing = true) }
            try {
                val result = probeService.run()
                _uiState.update {
                    it.copy(
                        probeResult = result,
                        device = result.device
                    )
                }
            } finally {
                _uiState.update { it.copy(isProbing = false) }
            }
        }
    }

    fun selectMethod(index: Int) {
        _uiState.update {
            it.copy(
                selectedMethodIndex = index.coerceIn(0, methods.lastIndex),
                unlockResult = null
            )
        }
    }

    fun updateAdminUser(v: String) = _uiState.update { it.copy(adminUser = v) }
    fun updateAdminPass(v: String) = _uiState.update { it.copy(adminPass = v) }
    fun updateFirmwarePath(uriOrPath: String, displayName: String = uriOrPath) {
        _uiState.update {
            it.copy(
                firmwareUriOrPath = uriOrPath,
                firmwareDisplayName = displayName
            )
        }
    }

    fun updateToolPath(v: String) = _uiState.update { it.copy(toolPath = v) }
    fun updateBackedUp(v: Boolean) = _uiState.update { it.copy(backedUp = v) }

    fun runSelectedUnlock(onDeviceMissing: () -> Unit) {
        val current = _uiState.value
        val device = current.device
        if (device == null) {
            onDeviceMissing()
            return
        }
        if (current.isUnlocking) return
        val method = methods[current.selectedMethodIndex]

        viewModelScope.launch {
            _uiState.update { it.copy(isUnlocking = true, unlockResult = null) }
            try {
                val params = UnlockParams(
                    username = current.adminUser,
                    password = current.adminPass,
                    firmwareUriOrPath = current.firmwareUriOrPath,
                    toolPath = current.toolPath,
                    backedUp = current.backedUp
                )
                val result = method.run(device, params)
                logRepo.log("UNLOCK", "Method ${method.id} finished: verified=${result.verifiedOnDevice}")
                _uiState.update { it.copy(unlockResult = result) }
            } finally {
                _uiState.update { it.copy(isUnlocking = false) }
            }
        }
    }

    fun formatLog(entry: LogEntry): String = logRepo.formatEntry(entry)
    fun exportLogsText(): String = logRepo.exportText()
    fun clearLogs() = logRepo.clear()
}
