package com.permwatch.app.service

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import rikka.shizuku.Shizuku

class BootStartReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent?) {
        val action = intent?.action ?: return
        if (action != Intent.ACTION_BOOT_COMPLETED && action != Intent.ACTION_MY_PACKAGE_REPLACED) {
            return
        }

        PermMonitorService.initPrefs(context)
        if (!PermMonitorService.status.value.autoStartMonitor) return
        if (PermMonitorService.status.value.isRunning) return

        val shizukuReady = runCatching { Shizuku.pingBinder() }.getOrDefault(false)
        val shizukuGranted = shizukuReady &&
            runCatching { Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED }
                .getOrDefault(false)

        if (shizukuReady && shizukuGranted) {
            runCatching { PermMonitorService.start(context) }
        }
    }
}
