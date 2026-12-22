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
}
