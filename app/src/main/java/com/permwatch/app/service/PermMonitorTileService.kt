package com.permwatch.app.service

import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import android.widget.Toast
import rikka.shizuku.Shizuku

class PermMonitorTileService : TileService() {

    override fun onStartListening() {
        super.onStartListening()
        syncTileState()
    }

    override fun onClick() {
        super.onClick()
        val isRunning = PermMonitorService.status.value.isRunning
        if (isRunning) {
            PermMonitorService.stop(this)
            updateTile(active = false, subtitle = "已暂停")
            return
        }

        val shizukuReady = runCatching { Shizuku.pingBinder() }.getOrDefault(false)
        val shizukuGranted = shizukuReady &&
            runCatching { Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED }
                .getOrDefault(false)

        if (!shizukuReady || !shizukuGranted) {
            Toast.makeText(
                this,
                if (!shizukuReady) "请先启动 Shizuku 服务" else "请先在 PermWatch 中授予 Shizuku 权限",
                Toast.LENGTH_SHORT
            ).show()
            updateTile(active = false, subtitle = "需 Shizuku")
            return
        }

        PermMonitorService.start(this)
        updateTile(active = true, subtitle = "监控运行中")
    }

    private fun syncTileState() {
        val status = PermMonitorService.status.value
        val active = status.isRunning
        val subtitle = when {
            active && status.isShizukuBound -> "监控运行中"
            active -> "连接中…"
            else -> "已暂停"
        }
        updateTile(active = active, subtitle = subtitle)
    }

    private fun updateTile(active: Boolean, subtitle: String) {
        val tile = qsTile ?: return
        tile.label = "PermWatch"
        tile.state = if (active) Tile.STATE_ACTIVE else Tile.STATE_INACTIVE
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            tile.subtitle = subtitle
        }
        tile.updateTile()
    }

    companion object {
        fun requestTileUpdate(context: Context) {
            runCatching {
                requestListeningState(
                    context.applicationContext,
                    ComponentName(context.applicationContext, PermMonitorTileService::class.java)
                )
            }
        }
    }
}
