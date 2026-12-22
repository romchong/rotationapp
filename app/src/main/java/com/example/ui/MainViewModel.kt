package com.example.ui

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.RotateProApp
import com.example.data.AppRotationRule
import com.example.data.DeviceDisplayInfo
import com.example.data.InstalledAppInfo
import com.example.data.PermissionHelper
import com.example.data.PermissionStatusSnapshot
import com.example.data.SystemOrientationHelper
import com.example.data.ThemePreference
import com.example.data.UserPreferences
import com.example.data.stringsFor
import com.example.model.OrientationMode
import com.example.service.RotationControlService
import com.example.service.ServiceRuntimeState
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class AppTab {
    HOME,
    APPS,
    SETUP,
    SETTINGS,
}

enum class AppFilter {
    ALL,
    CUSTOM,
    USER,
    SYSTEM,
}

data class MainUiState(
    val preferences: UserPreferences = UserPreferences(),
    val runtime: ServiceRuntimeState = ServiceRuntimeState(),
    val permissions: PermissionStatusSnapshot = PermissionStatusSnapshot(),
    val deviceInfo: DeviceDisplayInfo = DeviceDisplayInfo(
        isTablet = false,
        currentRotationDegrees = 0,
        isSystemAutoRotateOn = false,
        smallestWidthDp = 360,
    ),
    val installedApps: List<InstalledAppInfo> = emptyList(),
    val rulesMap: Map<String, AppRotationRule> = emptyMap(),
    val isLoadingApps: Boolean = true,
    val searchQuery: String = "",
    val selectedFilter: AppFilter = AppFilter.ALL,
    val sensorAngle: Int = -1,
)

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val app = application as RotateProApp
    private val prefsRepo = app.preferencesRepository
    private val rulesRepo = app.ruleRepository
    private val appsRepo = app.installedAppsRepository

    private val _permissions = MutableStateFlow(PermissionHelper.snapshot(application))
    private val _deviceInfo = MutableStateFlow(SystemOrientationHelper.getDeviceDisplayInfo(application))
    private val _installedApps = MutableStateFlow<List<InstalledAppInfo>>(emptyList())
    private val _isLoadingApps = MutableStateFlow(true)
    private val _searchQuery = MutableStateFlow("")
    private val _selectedFilter = MutableStateFlow(AppFilter.ALL)
    private val _sensorAngle = MutableStateFlow(-1)

    private val _events = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val events: SharedFlow<String> = _events.asSharedFlow()

    val uiState: StateFlow<MainUiState> = combine(
        combine(
            prefsRepo.preferencesFlow,
            RotationControlService.runtimeState,
            _permissions,
            _deviceInfo,
        ) { prefs, runtime, perms, device ->
            Quad(prefs, runtime, perms, device)
        },
        combine(
            _installedApps,
            rulesRepo.allRules,
            _isLoadingApps,
            _searchQuery,
            _selectedFilter,
        ) { apps, rules, loading, query, filter ->
            Quin(apps, rules.associateBy { it.packageName }, loading, query, filter)
        },
        _sensorAngle,
    ) { left, right, angle ->
        MainUiState(
            preferences = left.first,
            runtime = left.second,
            permissions = left.third,
            deviceInfo = left.fourth,
            installedApps = right.first,
            rulesMap = right.second,
            isLoadingApps = right.third,
            searchQuery = right.fourth,
            selectedFilter = right.fifth,
            sensorAngle = angle,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = MainUiState(
            permissions = _permissions.value,
            deviceInfo = _deviceInfo.value,
        ),
    )

    init {
        loadInstalledApps()
    }

    fun refreshSystemState(context: Context) {
        _permissions.value = PermissionHelper.snapshot(context)
        _deviceInfo.value = SystemOrientationHelper.getDeviceDisplayInfo(context)
    }

    fun updateSensorAngle(degrees: Int) {
        _sensorAngle.value = degrees
    }

    fun loadInstalledApps() {
        viewModelScope.launch {
            _isLoadingApps.value = true
            _installedApps.value = appsRepo.loadLaunchableApps()
            _isLoadingApps.value = false
        }
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setFilter(filter: AppFilter) {
        _selectedFilter.value = filter
    }

    fun toggleMasterService(context: Context, onNeedsOverlay: () -> Unit) {
        val current = uiState.value
        val strings = stringsFor(current.preferences.isKhmer)
        if (current.runtime.isRunning) {
            RotationControlService.stop(context)
            viewModelScope.launch { prefsRepo.setServiceEnabled(false) }
        } else {
            val mode = current.preferences.globalMode
            if (mode.requiresOverlay && !PermissionHelper.canDrawOverlays(context)) {
                _events.tryEmit(strings.needOverlayToast)
                onNeedsOverlay()
                return
            }
            RotationControlService.start(context, mode)
            viewModelScope.launch { prefsRepo.setServiceEnabled(true) }
        }
    }

    fun selectGlobalMode(context: Context, mode: OrientationMode, onNeedsOverlay: () -> Unit) {
        val strings = stringsFor(uiState.value.preferences.isKhmer)
        viewModelScope.launch {
            prefsRepo.setGlobalMode(mode)
            if (mode.requiresOverlay && !PermissionHelper.canDrawOverlays(context)) {
                SystemOrientationHelper.applySystemSettings(context, mode)
                refreshSystemState(context)
                _events.tryEmit(strings.needOverlayToast)
                onNeedsOverlay()
            } else if (mode == OrientationMode.SYSTEM_DEFAULT) {
                SystemOrientationHelper.applySystemSettings(context, mode)
                if (uiState.value.runtime.isRunning) {
                    RotationControlService.start(context, mode)
                }
                refreshSystemState(context)
            } else {
                RotationControlService.start(context, mode)
                prefsRepo.setServiceEnabled(true)
                refreshSystemState(context)
            }
        }
    }

    fun toggleSystemAutoRotate(context: Context, enabled: Boolean, onNeedsWriteSettings: () -> Unit) {
        if (!PermissionHelper.canWriteSettings(context)) {
            onNeedsWriteSettings()
            return
        }
        SystemOrientationHelper.toggleSystemAutoRotate(context, enabled)
        refreshSystemState(context)
    }

    fun setAppRule(appInfo: InstalledAppInfo, mode: OrientationMode?) {
        viewModelScope.launch {
            if (mode == null) {
                rulesRepo.removeRule(appInfo.packageName)
            } else {
                rulesRepo.setRule(
                    packageName = appInfo.packageName,
                    appName = appInfo.label,
                    modeKey = mode.key,
                    isEnabled = true,
                )
            }
        }
    }

    fun applyAutoLandscapeToAllVisible(apps: List<InstalledAppInfo>) {
        val strings = stringsFor(uiState.value.preferences.isKhmer)
        viewModelScope.launch {
            val pairs = apps.map { it.packageName to it.label }
            rulesRepo.setBatchRules(pairs, OrientationMode.AUTO_LANDSCAPE.key)
            _events.tryEmit(strings.batchAppliedToast)
        }
    }

    fun clearAllRules() {
        val strings = stringsFor(uiState.value.preferences.isKhmer)
        viewModelScope.launch {
            rulesRepo.clearAllRules()
            _events.tryEmit(strings.batchClearedToast)
        }
    }

    fun setPerAppRulesEnabled(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setPerAppRulesEnabled(enabled) }
    }

    fun setProtectHomeScreen(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setProtectHomeScreen(enabled) }
    }

    fun setStartOnBoot(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setStartOnBoot(enabled) }
    }

    fun setShowQuickNotification(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setShowQuickNotification(enabled) }
    }

    fun setLanguage(code: String) {
        viewModelScope.launch { prefsRepo.setLanguageCode(code) }
    }

    fun setThemePreference(theme: ThemePreference) {
        viewModelScope.launch { prefsRepo.setThemePreference(theme) }
    }

    fun requestAddControlPanelTile(context: Context) {
        val strings = stringsFor(uiState.value.preferences.isKhmer)
        SystemOrientationHelper.requestAddTileToControlPanel(context) { added, alreadyAdded, manualNeeded ->
            when {
                added -> _events.tryEmit(strings.tileAddedToast)
                alreadyAdded -> _events.tryEmit(strings.tileAlreadyAddedToast)
                manualNeeded -> _events.tryEmit(strings.tileManualTipToast)
            }
        }
    }

    private data class Quad<A, B, C, D>(
        val first: A,
        val second: B,
        val third: C,
        val fourth: D,
    )

    private data class Quin<A, B, C, D, E>(
        val first: A,
        val second: B,
        val third: C,
        val fourth: D,
        val fifth: E,
    )
}
