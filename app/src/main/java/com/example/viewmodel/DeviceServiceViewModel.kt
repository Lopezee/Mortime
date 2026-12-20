package com.example.viewmodel

import android.app.Application
import android.content.Intent
import androidx.core.content.ContextCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppItem
import com.example.data.AppRepository
import com.example.service.DeviceServiceForegroundService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class DeviceUiState(
    val apps: List<AppItem> = emptyList(),
    val isLoading: Boolean = true,
    val searchQuery: String = "",
    val selectedFilter: AppFilter = AppFilter.ALL,
    val isBackgroundServiceRunning: Boolean = true,
    val blockedAlertsCount: Int = 142,
    val isShieldActive: Boolean = true,
    val isStealthMasked: Boolean = false,
    val pinLockEnabled: Boolean = false,
    val pinCode: String = "1234"
)

enum class AppFilter {
    ALL, USER, SYSTEM, SHIELDED, POPUP_BLOCKED
}

class DeviceServiceViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = AppRepository(application)
    private val _uiState = MutableStateFlow(DeviceUiState())
    val uiState: StateFlow<DeviceUiState> = _uiState.asStateFlow()

    init {
        loadApps()
        startBackgroundServiceInternal()
    }

    fun loadApps() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val apps = repository.getInstalledApps()
            _uiState.update { it.copy(apps = apps, isLoading = false) }
        }
    }

    fun setSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun setFilter(filter: AppFilter) {
        _uiState.update { it.copy(selectedFilter = filter) }
    }

    fun toggleShield(packageName: String) {
        _uiState.update { state ->
            val updated = state.apps.map { app ->
                if (app.packageName == packageName) {
                    app.copy(isShielded = !app.isShielded)
                } else {
                    app
                }
            }
            state.copy(apps = updated)
        }
    }

    fun togglePopupBlock(packageName: String) {
        _uiState.update { state ->
            val updated = state.apps.map { app ->
                if (app.packageName == packageName) {
                    app.copy(isPopupBlocked = !app.isPopupBlocked, isShielded = (!app.isPopupBlocked || app.isShielded))
                } else {
                    app
                }
            }
            state.copy(apps = updated)
        }
    }

    fun toggleMasterShield() {
        _uiState.update { state ->
            val newActive = !state.isShieldActive
            val updated = state.apps.map { it.copy(isShielded = newActive, isPopupBlocked = newActive) }
            state.copy(isShieldActive = newActive, apps = updated)
        }
    }

    fun toggleStealthMask(enabled: Boolean) {
        _uiState.update { it.copy(isStealthMasked = enabled) }
    }

    fun setPinLock(enabled: Boolean, pin: String = "1234") {
        _uiState.update { it.copy(pinLockEnabled = enabled, pinCode = pin) }
    }

    fun toggleBackgroundService() {
        val running = _uiState.value.isBackgroundServiceRunning
        if (running) {
            stopBackgroundServiceInternal()
        } else {
            startBackgroundServiceInternal()
        }
    }

    private fun startBackgroundServiceInternal() {
        val context = getApplication<Application>()
        val intent = Intent(context, DeviceServiceForegroundService::class.java).apply {
            action = DeviceServiceForegroundService.ACTION_START
        }
        try {
            ContextCompat.startForegroundService(context, intent)
        } catch (e: Exception) {
            e.printStackTrace()
        }
        _uiState.update { it.copy(isBackgroundServiceRunning = true) }
    }

    private fun stopBackgroundServiceInternal() {
        val context = getApplication<Application>()
        val intent = Intent(context, DeviceServiceForegroundService::class.java).apply {
            action = DeviceServiceForegroundService.ACTION_STOP
        }
        try {
            context.startService(intent)
        } catch (e: Exception) {
            e.printStackTrace()
        }
        _uiState.update { it.copy(isBackgroundServiceRunning = false) }
    }

    fun incrementBlockedCount() {
        _uiState.update { it.copy(blockedAlertsCount = it.blockedAlertsCount + 1) }
    }
}
