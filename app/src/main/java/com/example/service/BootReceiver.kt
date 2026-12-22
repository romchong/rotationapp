package com.example.service

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.RotateProApp
import com.example.data.PermissionHelper
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return
        if (action != Intent.ACTION_BOOT_COMPLETED && action != Intent.ACTION_MY_PACKAGE_REPLACED) {
            return
        }
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val app = context.applicationContext as? RotateProApp ?: return@launch
                val prefs = app.preferencesRepository.getSnapshot()
                if (prefs.startOnBoot && prefs.serviceEnabled && PermissionHelper.canDrawOverlays(context)) {
                    RotationControlService.start(context, prefs.globalMode)
                }
            } catch (_: Exception) {
                // Ignore if OS restricts background FGS launch on boot
            } finally {
                pendingResult.finish()
            }
        }
    }
}
