package com.example.data

import android.content.Context
import android.content.res.Configuration
import android.provider.Settings
import android.view.Surface
import android.view.WindowManager
import com.example.model.OrientationMode

data class DeviceDisplayInfo(
    val isTablet: Boolean,
    val currentRotationDegrees: Int,
    val isSystemAutoRotateOn: Boolean,
    val smallestWidthDp: Int,
)

object SystemOrientationHelper {
    fun getDeviceDisplayInfo(context: Context): DeviceDisplayInfo {
        val config = context.resources.configuration
        val sw = config.smallestScreenWidthDp
        val isTablet = sw >= 600
        val rotation = readDisplayRotationDegrees(context)
        val autoRotate = isSystemAutoRotateEnabled(context)
        return DeviceDisplayInfo(
            isTablet = isTablet,
            currentRotationDegrees = rotation,
            isSystemAutoRotateOn = autoRotate,
            smallestWidthDp = sw,
        )
    }

    fun isSystemAutoRotateEnabled(context: Context): Boolean = try {
        Settings.System.getInt(
            context.contentResolver,
            Settings.System.ACCELEROMETER_ROTATION,
            0,
        ) == 1
    } catch (_: Exception) {
        false
    }

    fun applySystemSettings(context: Context, mode: OrientationMode): Boolean {
        if (!PermissionHelper.canWriteSettings(context)) return false
        return try {
            mode.systemAutoRotate?.let { auto ->
                Settings.System.putInt(
                    context.contentResolver,
                    Settings.System.ACCELEROMETER_ROTATION,
                    auto,
                )
            }
            mode.systemUserRotation?.let { userRot ->
                Settings.System.putInt(
                    context.contentResolver,
                    Settings.System.USER_ROTATION,
                    userRot,
                )
            }
            true
        } catch (_: SecurityException) {
            false
        } catch (_: Exception) {
            false
        }
    }

    fun toggleSystemAutoRotate(context: Context, enabled: Boolean): Boolean {
        if (!PermissionHelper.canWriteSettings(context)) return false
        return try {
            Settings.System.putInt(
                context.contentResolver,
                Settings.System.ACCELEROMETER_ROTATION,
                if (enabled) 1 else 0,
            )
            true
        } catch (_: Exception) {
            false
        }
    }

    fun readDisplayRotationDegrees(context: Context): Int {
        val wm = context.getSystemService(Context.WINDOW_SERVICE) as? WindowManager
        @Suppress("DEPRECATION")
        val rot = try {
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.R) {
                context.display?.rotation ?: wm?.defaultDisplay?.rotation ?: Surface.ROTATION_0
            } else {
                wm?.defaultDisplay?.rotation ?: Surface.ROTATION_0
            }
        } catch (_: Exception) {
            if (context.resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE) {
                Surface.ROTATION_90
            } else {
                Surface.ROTATION_0
            }
        }
        return when (rot) {
            Surface.ROTATION_90 -> 90
            Surface.ROTATION_180 -> 180
            Surface.ROTATION_270 -> 270
            else -> 0
        }
    }

    fun getHomeLauncherPackages(context: Context): Set<String> {
        val pm = context.packageManager
        val intent = android.content.Intent(android.content.Intent.ACTION_MAIN).apply {
            addCategory(android.content.Intent.CATEGORY_HOME)
        }
        val pkgs = HashSet<String>()
        try {
            val resolveInfos = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
                pm.queryIntentActivities(intent, android.content.pm.PackageManager.ResolveInfoFlags.of(0))
            } else {
                @Suppress("DEPRECATION")
                pm.queryIntentActivities(intent, 0)
            }
            for (info in resolveInfos) {
                val pkg = info.activityInfo?.packageName
                if (!pkg.isNullOrBlank()) pkgs.add(pkg)
            }
        } catch (_: Exception) {
            // Fallback below
        }
        // Extra safety for common OEM phone launchers that may not respond to generic query
        pkgs.addAll(
            listOf(
                "com.hihonor.android.launcher",
                "com.huawei.android.launcher",
                "com.miui.home",
                "com.sec.android.app.launcher",
                "com.oppo.launcher",
                "com.coloros.launcher",
                "com.bbk.launcher2",
                "com.google.android.apps.nexuslauncher",
                "com.transsion.hilauncher",
                "com.transsion.XOSLauncher",
            ),
        )
        return pkgs
    }

    fun getKeyboardPackages(context: Context): Set<String> = try {
        val imm = context.getSystemService(Context.INPUT_METHOD_SERVICE) as? android.view.inputmethod.InputMethodManager
        imm?.enabledInputMethodList?.mapNotNull { it.packageName }?.toSet() ?: emptySet()
    } catch (_: Exception) {
        emptySet()
    }

    fun restoreHomePortrait(context: Context) {
        if (!PermissionHelper.canWriteSettings(context)) return
        try {
            Settings.System.putInt(
                context.contentResolver,
                Settings.System.USER_ROTATION,
                Surface.ROTATION_0,
            )
            Settings.System.putInt(
                context.contentResolver,
                Settings.System.ACCELEROMETER_ROTATION,
                0,
            )
        } catch (_: Exception) {
            // Ignore when restricted
        }
    }

    fun requestAddTileToControlPanel(
        context: Context,
        onResult: (added: Boolean, alreadyAdded: Boolean, manualNeeded: Boolean) -> Unit,
    ) {
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            try {
                val sbm = context.getSystemService(android.app.StatusBarManager::class.java)
                if (sbm == null) {
                    onResult(false, false, true)
                    return
                }
                sbm.requestAddTileService(
                    android.content.ComponentName(context, com.example.service.RotationTileService::class.java),
                    context.getString(com.example.R.string.tile_label),
                    android.graphics.drawable.Icon.createWithResource(
                        context,
                        com.example.R.drawable.ic_tile_rotate,
                    ),
                    androidx.core.content.ContextCompat.getMainExecutor(context),
                ) { resultCode ->
                    when (resultCode) {
                        android.app.StatusBarManager.TILE_ADD_REQUEST_RESULT_TILE_ADDED ->
                            onResult(true, false, false)
                        android.app.StatusBarManager.TILE_ADD_REQUEST_RESULT_TILE_ALREADY_ADDED ->
                            onResult(false, true, false)
                        android.app.StatusBarManager.TILE_ADD_REQUEST_RESULT_TILE_NOT_ADDED ->
                            onResult(false, false, false)
                        else ->
                            onResult(false, false, true)
                    }
                }
            } catch (_: Exception) {
                onResult(false, false, true)
            }
        } else {
            onResult(false, false, true)
        }
    }
}
