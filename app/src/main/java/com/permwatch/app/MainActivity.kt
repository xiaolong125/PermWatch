package com.permwatch.app

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.core.content.ContextCompat
import com.permwatch.app.data.PermWatchDatabase
import com.permwatch.app.service.PermMonitorService
import com.permwatch.app.ui.PermWatchScreen
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import rikka.shizuku.Shizuku

class MainActivity : ComponentActivity() {

    private val shizukuReady = mutableStateOf(false)
    private val shizukuGranted = mutableStateOf(false)
    private val notifGranted = mutableStateOf(true)
    private var manuallyStopped = false

    private val notifLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        notifGranted.value = granted
    }

    private val binderReceivedListener = Shizuku.OnBinderReceivedListener {
        refreshShizukuState()
    }

    private val binderDeadListener = Shizuku.OnBinderDeadListener {
        shizukuReady.value = false
        shizukuGranted.value = false
    }

    private val permResultListener = Shizuku.OnRequestPermissionResultListener { _, grantResult ->
        shizukuGranted.value = grantResult == PackageManager.PERMISSION_GRANTED
        maybeAutoStartMonitor()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
        )

        Shizuku.addBinderReceivedListenerSticky(binderReceivedListener)
        Shizuku.addBinderDeadListener(binderDeadListener)
        Shizuku.addRequestPermissionResultListener(permResultListener)

        refreshShizukuState()
        refreshNotificationPermission()

        val dao = PermWatchDatabase.getInstance(applicationContext).permEventDao()

        setContent {
            MaterialTheme(
                colorScheme = lightColorScheme(
                    primary = androidx.compose.ui.graphics.Color(0xFF1E3A8A),
                    secondary = androidx.compose.ui.graphics.Color(0xFF0D9488)
                )
            ) {
                val monitorStatus by PermMonitorService.status.collectAsState()
                val events by dao.observeRecentEvents(2000).collectAsState(initial = emptyList())
                val summaries by dao.observeAppSummaries().collectAsState(initial = emptyList())
                val scope = rememberCoroutineScope()

                PermWatchScreen(
                    monitorStatus = monitorStatus,
                    shizukuReady = shizukuReady.value,
                    shizukuGranted = shizukuGranted.value,
                    notifGranted = notifGranted.value,
                    events = events,
                    summaries = summaries,
                    onRequestShizuku = { requestShizukuPermission() },
                    onRequestNotification = { requestNotificationPermission() },
                    onToggleMonitor = {
                        if (monitorStatus.isRunning) {
                            manuallyStopped = true
                            PermMonitorService.stop(this)
                        } else {
                            manuallyStopped = false
                            PermMonitorService.start(this)
                        }
                    },
                    onToggleIgnoreSystem = { ignore ->
                        PermMonitorService.setIgnoreSystemApps(this, ignore)
                    },
                    onToggleHideRejected = { hide ->
                        PermMonitorService.setHideRejected(this, hide)
                    },
                    onToggleNotifyBgOnly = { bgOnly ->
                        PermMonitorService.setNotifyBackgroundOnly(this, bgOnly)
                    },
                    onToggleAutoStart = { enabled ->
                        PermMonitorService.setAutoStartMonitor(this, enabled)
                        if (enabled) {
                            manuallyStopped = false
                            maybeAutoStartMonitor()
                        }
                    },
                    onClearAll = {
                        PermMonitorService.markClearedNow(this)
                        scope.launch(Dispatchers.IO) { dao.clearAll() }
                    }
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        refreshShizukuState()
        refreshNotificationPermission()
    }

    override fun onDestroy() {
        Shizuku.removeBinderReceivedListener(binderReceivedListener)
        Shizuku.removeBinderDeadListener(binderDeadListener)
        Shizuku.removeRequestPermissionResultListener(permResultListener)
        super.onDestroy()
    }

    private fun refreshShizukuState() {
        val alive = runCatching { Shizuku.pingBinder() }.getOrDefault(false)
        shizukuReady.value = alive
        shizukuGranted.value = alive &&
            runCatching { Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED }
                .getOrDefault(false)
        maybeAutoStartMonitor()
    }

    private fun maybeAutoStartMonitor() {
        if (manuallyStopped) return
        val status = PermMonitorService.status.value
        if (!status.autoStartMonitor || status.isRunning) return
        if (shizukuReady.value && shizukuGranted.value) {
            runCatching { PermMonitorService.start(this) }
        }
    }

    private fun requestShizukuPermission() {
        if (!shizukuReady.value) return
        if (!Shizuku.isPreV11()) {
            Shizuku.requestPermission(100)
        }
    }

    private fun refreshNotificationPermission() {
        notifGranted.value = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    private fun requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }
}
