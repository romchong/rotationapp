package com.example.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.graphics.PixelFormat
import android.os.Build
import android.os.IBinder
import android.os.PowerManager
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.RotateProApp
import com.example.data.PermissionHelper
import com.example.data.SystemOrientationHelper
import com.example.model.OrientationMode
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

data class ServiceRuntimeState(
    val isRunning: Boolean = false,
    val activeMode: OrientationMode = OrientationMode.AUTO_LANDSCAPE,
    val globalMode: OrientationMode = OrientationMode.AUTO_LANDSCAPE,
    val overlayAttached: Boolean = false,
    val currentForegroundPackage: String? = null,
    val usingCustomRule: Boolean = false,
    val pausedForHome: Boolean = false,
    val lastError: String? = null,
)

class RotationControlService : Service() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var monitorJob: Job? = null
    private var windowManager: WindowManager? = null
    private var overlayView: View? = null
    private var currentOverlayParams: WindowManager.LayoutParams? = null
    private var activeRulesCache: Map<String, OrientationMode> = emptyMap()
    private var homePackages: Set<String> = emptySet()
    private var ignoredPackages: Set<String> = emptySet()

    private var globalMode: OrientationMode = OrientationMode.AUTO_LANDSCAPE
    private var appliedMode: OrientationMode = OrientationMode.AUTO_LANDSCAPE
    private var perAppRulesEnabled: Boolean = true
    private var protectHomeScreen: Boolean = true
    private var showQuickNotification: Boolean = true
    private var isKhmer: Boolean = true
    private var currentForegroundPkg: String? = null

    private val app get() = application as RotateProApp

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        windowManager = getSystemService(Context.WINDOW_SERVICE) as? WindowManager
        refreshKnownPackages()
        createNotificationChannel()
        observeData()
    }

    private fun refreshKnownPackages() {
        homePackages = SystemOrientationHelper.getHomeLauncherPackages(this)
        ignoredPackages = SystemOrientationHelper.getKeyboardPackages(this) + setOf(
            "com.android.systemui",
            "android",
        )
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_STOP -> {
                serviceScope.launch {
                    app.preferencesRepository.setServiceEnabled(false)
                }
                stopOverlay()
                _runtimeState.value = _runtimeState.value.copy(
                    isRunning = false,
                    overlayAttached = false,
                    usingCustomRule = false,
                    pausedForHome = false,
                )
                RotationTileService.requestSync(this)
                stopForeground(STOP_FOREGROUND_REMOVE)
                stopSelf()
                return START_NOT_STICKY
            }
            ACTION_SET_MODE -> {
                val modeKey = intent.getStringExtra(EXTRA_MODE_KEY)
                val newMode = OrientationMode.fromKey(modeKey)
                globalMode = newMode
                serviceScope.launch {
                    app.preferencesRepository.setGlobalMode(newMode)
                    app.preferencesRepository.setServiceEnabled(true)
                }
                promoteForeground()
                _runtimeState.value = _runtimeState.value.copy(isRunning = true, globalMode = newMode)
                applyEffectiveMode(newMode, isCustomRule = false, pausedForHome = false)
                startForegroundMonitoring()
                return START_STICKY
            }
            else -> {
                val modeKey = intent?.getStringExtra(EXTRA_MODE_KEY)
                serviceScope.launch {
                    val prefs = app.preferencesRepository.getSnapshot()
                    isKhmer = prefs.isKhmer
                    perAppRulesEnabled = prefs.perAppRulesEnabled
                    protectHomeScreen = prefs.protectHomeScreen
                    showQuickNotification = prefs.showQuickNotification
                    globalMode = modeKey?.let { OrientationMode.fromKey(it) } ?: prefs.globalMode
                    if (modeKey != null) {
                        app.preferencesRepository.setGlobalMode(globalMode)
                    }
                    app.preferencesRepository.setServiceEnabled(true)
                    promoteForeground()
                    _runtimeState.value = _runtimeState.value.copy(isRunning = true, globalMode = globalMode)
                    refreshEffectiveModeForCurrentApp()
                    startForegroundMonitoring()
                }
                promoteForeground()
                return START_STICKY
            }
        }
    }

    private fun observeData() {
        serviceScope.launch {
            app.ruleRepository.allRules.collect { rules ->
                activeRulesCache = rules
                    .filter { it.isEnabled }
                    .associate { it.packageName to OrientationMode.fromKey(it.modeKey) }
                refreshEffectiveModeForCurrentApp()
            }
        }
        serviceScope.launch {
            app.preferencesRepository.preferencesFlow.collect { prefs ->
                isKhmer = prefs.isKhmer
                perAppRulesEnabled = prefs.perAppRulesEnabled
                protectHomeScreen = prefs.protectHomeScreen
                showQuickNotification = prefs.showQuickNotification
                globalMode = prefs.globalMode
                refreshEffectiveModeForCurrentApp()
                updateNotification()
            }
        }
    }

    private fun startForegroundMonitoring() {
        if (monitorJob?.isActive == true) return
        monitorJob = serviceScope.launch(Dispatchers.Default) {
            val usageStats = getSystemService(Context.USAGE_STATS_SERVICE) as? UsageStatsManager
            val powerManager = getSystemService(Context.POWER_SERVICE) as? PowerManager
            var tickCount = 0

            while (isActive) {
                delay(350L)
                if (powerManager?.isInteractive == false) continue
                if (!PermissionHelper.hasUsageStatsPermission(this@RotationControlService)) continue
                if (!perAppRulesEnabled && !protectHomeScreen) continue
                if (usageStats == null) continue

                tickCount++
                if (tickCount % 60 == 0) {
                    refreshKnownPackages()
                }

                val now = System.currentTimeMillis()
                val detected = try {
                    val events = usageStats.queryEvents(now - 6_000L, now)
                    val event = UsageEvents.Event()
                    var latestPkg: String? = null
                    var latestTs = 0L
                    while (events.hasNextEvent()) {
                        events.getNextEvent(event)
                        val isForegroundEvent =
                            event.eventType == UsageEvents.Event.ACTIVITY_RESUMED ||
                                @Suppress("DEPRECATION")
                                (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q &&
                                    event.eventType == UsageEvents.Event.MOVE_TO_FOREGROUND)
                        val pkg = event.packageName
                        if (isForegroundEvent && !pkg.isNullOrBlank() && pkg !in ignoredPackages) {
                            if (event.timeStamp >= latestTs) {
                                latestTs = event.timeStamp
                                latestPkg = pkg
                            }
                        }
                    }
                    latestPkg
                } catch (_: Exception) {
                    null
                }

                if (detected != null && detected != currentForegroundPkg) {
                    currentForegroundPkg = detected
                    serviceScope.launch(Dispatchers.Main.immediate) {
                        refreshEffectiveModeForCurrentApp()
                    }
                }
            }
        }
    }

    private fun refreshEffectiveModeForCurrentApp() {
        if (!_runtimeState.value.isRunning) return
        val pkg = currentForegroundPkg
        val ruleMode = if (perAppRulesEnabled && pkg != null && pkg != packageName) {
            activeRulesCache[pkg]
        } else {
            null
        }

        // Keep phone home launchers upright so icons never overlap or block taps
        val isHomeLauncher = pkg != null && pkg in homePackages
        val isTablet = resources.configuration.smallestScreenWidthDp >= 600
        if (isHomeLauncher && protectHomeScreen && ruleMode == null && !isTablet) {
            applyEffectiveMode(
                mode = OrientationMode.SYSTEM_DEFAULT,
                isCustomRule = false,
                pausedForHome = true,
            )
            return
        }

        val target = ruleMode ?: globalMode
        applyEffectiveMode(target, isCustomRule = ruleMode != null, pausedForHome = false)
    }

    private fun applyEffectiveMode(
        mode: OrientationMode,
        isCustomRule: Boolean,
        pausedForHome: Boolean,
    ) {
        appliedMode = mode
        if (pausedForHome) {
            stopOverlay()
            SystemOrientationHelper.restoreHomePortrait(this)
            _runtimeState.value = ServiceRuntimeState(
                isRunning = true,
                activeMode = mode,
                globalMode = globalMode,
                overlayAttached = false,
                currentForegroundPackage = currentForegroundPkg,
                usingCustomRule = false,
                pausedForHome = true,
                lastError = null,
            )
            updateNotification()
            return
        }

        // Only update system auto-rotate/rotation for explicit non-default modes
        // without fighting launcher portrait state when using sensor overlay
        if (mode != OrientationMode.SYSTEM_DEFAULT) {
            SystemOrientationHelper.applySystemSettings(this, mode)
        }

        var attached = false
        var errorMsg: String? = null

        if (!mode.requiresOverlay) {
            stopOverlay()
        } else if (PermissionHelper.canDrawOverlays(this)) {
            attached = attachOrUpdateOverlay(mode)
            if (!attached) {
                errorMsg = "overlay_failed"
            }
        } else {
            stopOverlay()
            errorMsg = "overlay_permission_missing"
        }

        _runtimeState.value = ServiceRuntimeState(
            isRunning = true,
            activeMode = mode,
            globalMode = globalMode,
            overlayAttached = attached,
            currentForegroundPackage = currentForegroundPkg,
            usingCustomRule = isCustomRule,
            pausedForHome = false,
            lastError = errorMsg,
        )
        RotationTileService.requestSync(this)
        updateNotification()
    }

    private fun attachOrUpdateOverlay(mode: OrientationMode): Boolean {
        val wm = windowManager ?: return false
        return try {
            val layoutType = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
            } else {
                @Suppress("DEPRECATION")
                WindowManager.LayoutParams.TYPE_PHONE
            }

            if (overlayView == null) {
                val view = View(this)
                // Strictly 0x0, zero alpha, non-focusable, non-touchable so Android 12-16
                // and OEM skins (Honor MagicOS, Xiaomi, Samsung) never block or misalign taps
                val params = WindowManager.LayoutParams(
                    0,
                    0,
                    0,
                    0,
                    layoutType,
                    WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                        WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or
                        WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or
                        WindowManager.LayoutParams.FLAG_HARDWARE_ACCELERATED,
                    PixelFormat.TRANSPARENT,
                ).apply {
                    gravity = Gravity.TOP or Gravity.START
                    alpha = 0f
                    screenOrientation = mode.activityOrientation
                }
                wm.addView(view, params)
                overlayView = view
                currentOverlayParams = params
            } else {
                val params = currentOverlayParams ?: return false
                if (params.screenOrientation != mode.activityOrientation) {
                    params.screenOrientation = mode.activityOrientation
                    wm.updateViewLayout(overlayView, params)
                }
            }
            true
        } catch (_: Exception) {
            false
        }
    }

    private fun stopOverlay() {
        val view = overlayView ?: return
        try {
            windowManager?.removeView(view)
        } catch (_: Exception) {
            // View may already be detached
        } finally {
            overlayView = null
            currentOverlayParams = null
        }
    }

    private fun promoteForeground() {
        val notification = buildNotification()
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                startForeground(
                    NOTIFICATION_ID,
                    notification,
                    ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE,
                )
            } else {
                startForeground(NOTIFICATION_ID, notification)
            }
        } catch (_: Exception) {
            try {
                startForeground(NOTIFICATION_ID, notification)
            } catch (_: Exception) {
                // Handled gracefully if restricted by OS
            }
        }
    }

    private fun updateNotification() {
        if (!_runtimeState.value.isRunning) return
        val nm = getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
        try {
            nm.notify(NOTIFICATION_ID, buildNotification())
        } catch (_: Exception) {
            // Ignore when notification permission not granted
        }
    }

    private fun buildNotification(): Notification {
        val openIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentPending = PendingIntent.getActivity(
            this,
            0,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val statusTitle = if (_runtimeState.value.pausedForHome) {
            "${getString(R.string.app_name)} • ${if (isKhmer) "ការពារអេក្រង់ដើម" else "Home Protected"}"
        } else {
            "${getString(R.string.app_name)} • ${appliedMode.label(isKhmer)}"
        }

        val builder = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_tile_rotate)
            .setContentTitle(statusTitle)
            .setContentText(appliedMode.description(isKhmer))
            .setContentIntent(contentPending)
            .setOngoing(true)
            .setSilent(true)
            .setOnlyAlertOnce(true)
            .setCategory(NotificationCompat.CATEGORY_SERVICE)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)

        if (showQuickNotification) {
            builder.addAction(
                0,
                OrientationMode.AUTO_LANDSCAPE.shortLabel(isKhmer),
                modePendingIntent(OrientationMode.AUTO_LANDSCAPE, 101),
            )
            builder.addAction(
                0,
                OrientationMode.PORTRAIT.shortLabel(isKhmer),
                modePendingIntent(OrientationMode.PORTRAIT, 102),
            )
            builder.addAction(
                0,
                if (isKhmer) "បិទ" else "Stop",
                stopPendingIntent(),
            )
        }

        return builder.build()
    }

    private fun modePendingIntent(mode: OrientationMode, requestCode: Int): PendingIntent {
        val intent = Intent(this, RotationControlService::class.java).apply {
            action = ACTION_SET_MODE
            putExtra(EXTRA_MODE_KEY, mode.key)
        }
        return PendingIntent.getService(
            this,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }

    private fun stopPendingIntent(): PendingIntent {
        val intent = Intent(this, RotationControlService::class.java).apply {
            action = ACTION_STOP
        }
        return PendingIntent.getService(
            this,
            199,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
            val channel = NotificationChannel(
                CHANNEL_ID,
                getString(R.string.notification_channel_name),
                NotificationManager.IMPORTANCE_LOW,
            ).apply {
                description = getString(R.string.notification_channel_desc)
                setShowBadge(false)
            }
            nm.createNotificationChannel(channel)
        }
    }

    override fun onDestroy() {
        monitorJob?.cancel()
        stopOverlay()
        _runtimeState.value = _runtimeState.value.copy(
            isRunning = false,
            overlayAttached = false,
            pausedForHome = false,
        )
        RotationTileService.requestSync(this)
        serviceScope.cancel()
        super.onDestroy()
    }

    companion object {
        private const val CHANNEL_ID = "rotate_pro_control_channel"
        private const val NOTIFICATION_ID = 4107

        const val ACTION_START = "com.example.action.ROTATION_START"
        const val ACTION_SET_MODE = "com.example.action.ROTATION_SET_MODE"
        const val ACTION_STOP = "com.example.action.ROTATION_STOP"
        const val EXTRA_MODE_KEY = "extra_mode_key"

        private val _runtimeState = MutableStateFlow(ServiceRuntimeState())
        val runtimeState: StateFlow<ServiceRuntimeState> = _runtimeState.asStateFlow()

        fun start(context: Context, mode: OrientationMode? = null) {
            val intent = Intent(context, RotationControlService::class.java).apply {
                action = if (mode != null) ACTION_SET_MODE else ACTION_START
                mode?.let { putExtra(EXTRA_MODE_KEY, it.key) }
            }
            ContextCompat.startForegroundService(context, intent)
        }

        fun stop(context: Context) {
            val intent = Intent(context, RotationControlService::class.java).apply {
                action = ACTION_STOP
            }
            context.startService(intent)
        }
    }
}
