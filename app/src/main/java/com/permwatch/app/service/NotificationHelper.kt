package com.permwatch.app.service

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.permwatch.app.MainActivity
import com.permwatch.app.R
import com.permwatch.app.data.PermEventEntity
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object NotificationHelper {
    const val CHANNEL_STATUS = "perm_monitor_status"
    const val CHANNEL_ALERTS = "perm_sensitive_alerts"
    const val NOTIFICATION_ID_FOREGROUND = 1001
    private const val GROUP_KEY_ALERTS = "com.permwatch.app.PERM_ALERTS"

    fun ensureChannels(context: Context) {
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        val statusChannel = NotificationChannel(
            CHANNEL_STATUS,
            "监控运行状态",
            NotificationManager.IMPORTANCE_LOW
        ).apply {
            description = "保持敏感权限实时监控服务在后台运行"
            setShowBadge(false)
        }

        val alertChannel = NotificationChannel(
            CHANNEL_ALERTS,
            "敏感权限实时提醒",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "当其他应用调用相机、麦克风、定位、剪贴板等敏感权限时实时通知"
            enableVibration(true)
        }

        nm.createNotificationChannel(statusChannel)
        nm.createNotificationChannel(alertChannel)
    }

    fun buildForegroundNotification(
        context: Context,
        statusText: String
    ): Notification {
        val openIntent = PendingIntent.getActivity(
            context,
            0,
            Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val stopIntent = PendingIntent.getService(
            context,
            1,
            Intent(context, PermMonitorService::class.java).apply {
                action = PermMonitorService.ACTION_STOP
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        return NotificationCompat.Builder(context, CHANNEL_STATUS)
            .setSmallIcon(R.drawable.ic_shield)
            .setContentTitle("PermWatch 正在实时监控")
            .setContentText(statusText)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setContentIntent(openIntent)
            .addAction(0, "停止监控", stopIntent)
            .build()
    }

    fun notifyPermissionUsed(context: Context, event: PermEventEntity) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return
        }

        val openIntent = PendingIntent.getActivity(
            context,
            event.packageName.hashCode(),
            Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val timeText = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date(event.accessTime))
        val prefix = if (event.procState.startsWith("后台")) "[${event.procState}] " else ""
        val statusSuffix = if (event.isRejected) "（已拒绝）" else ""
        val title = "$prefix${event.appName} · ${event.opLabel}$statusSuffix"
        val body = "${event.category} · ${event.procState} · $timeText · ${event.packageName}"

        val isSystemApp = runCatching {
            val flags = context.packageManager.getApplicationInfo(event.packageName, 0).flags
            (flags and (ApplicationInfo.FLAG_SYSTEM or ApplicationInfo.FLAG_UPDATED_SYSTEM_APP)) != 0
        }.getOrDefault(false)

        val fallbackSettingsIntent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.fromParts("package", event.packageName, null)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }

        val settingsIntent = if (isSystemApp) {
            fallbackSettingsIntent
        } else {
            Intent("miui.intent.action.APP_PERM_EDITOR").apply {
                putExtra("extra_pkgname", event.packageName)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }.let { intent ->
                if (intent.resolveActivity(context.packageManager) != null) {
                    intent
                } else {
                    fallbackSettingsIntent
                }
            }
        }

        val settingsPendingIntent = PendingIntent.getActivity(
            context,
            (event.packageName.hashCode() * 31 + 7) and 0x7FFFFFFF,
            settingsIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ALERTS)
            .setSmallIcon(R.drawable.ic_shield)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setGroup(GROUP_KEY_ALERTS)
            .setContentIntent(openIntent)
            .addAction(0, "管理权限", settingsPendingIntent)
            .build()

        val notifId = ((event.packageName.hashCode() * 31) + event.opName.hashCode()) and 0x7FFFFFFF
        NotificationManagerCompat.from(context).notify(
            if (notifId == NOTIFICATION_ID_FOREGROUND) notifId + 1 else notifId,
            notification
        )
    }
}
