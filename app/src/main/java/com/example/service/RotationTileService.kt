package com.example.service

import android.app.PendingIntent
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import com.example.RotateProApp
import com.example.data.PermissionHelper
import com.example.model.OrientationMode
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

class RotationTileService : TileService() {

    private val tileScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    override fun onStartListening() {
        super.onStartListening()
        val state = RotationControlService.runtimeState.value
        renderTile(isRunning = state.isRunning, mode = state.activeMode)
    }

    override fun onClick() {
        super.onClick()
        val currentlyRunning = RotationControlService.runtimeState.value.isRunning

        if (currentlyRunning) {
            RotationControlService.stop(this)
            renderTile(isRunning = false, mode = RotationControlService.runtimeState.value.globalMode)
            return
        }

        if (!PermissionHelper.canDrawOverlays(this)) {
            val launchIntent = packageManager.getLaunchIntentForPackage(packageName)
            if (launchIntent != null) {
                launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                    val pi = PendingIntent.getActivity(
                        this,
                        0,
                        launchIntent,
                        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
                    )
                    startActivityAndCollapse(pi)
                } else {
                    @Suppress("DEPRECATION")
                    startActivityAndCollapse(launchIntent)
                }
            }
            return
        }

        // Optimistically update tile immediately so Control Centre responds crisply
        renderTile(isRunning = true, mode = RotationControlService.runtimeState.value.globalMode)
        tileScope.launch {
            val targetMode = try {
                val app = applicationContext as? RotateProApp
                val saved = app?.preferencesRepository?.getSnapshot()?.globalMode
                if (saved != null && saved != OrientationMode.SYSTEM_DEFAULT) {
                    saved
                } else {
                    OrientationMode.AUTO_LANDSCAPE
                }
            } catch (_: Exception) {
                OrientationMode.AUTO_LANDSCAPE
            }
            RotationControlService.start(this@RotationTileService, targetMode)
            renderTile(isRunning = true, mode = targetMode)
        }
    }

    private fun renderTile(isRunning: Boolean, mode: OrientationMode) {
        val tile = qsTile ?: return
        tile.state = if (isRunning) Tile.STATE_ACTIVE else Tile.STATE_INACTIVE
        tile.label = if (isRunning) mode.shortEn else "Auto Land"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            tile.subtitle = if (isRunning) "ON" else "OFF"
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            tile.stateDescription = if (isRunning) "Active: ${mode.labelEn}" else "Off"
        }
        tile.updateTile()
    }

    override fun onDestroy() {
        tileScope.cancel()
        super.onDestroy()
    }

    companion object {
        fun requestSync(context: Context) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                try {
                    requestListeningState(
                        context,
                        ComponentName(context, RotationTileService::class.java),
                    )
                } catch (_: Exception) {
                    // Ignore on restricted OEMs
                }
            }
        }
    }
}
