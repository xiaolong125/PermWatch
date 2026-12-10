package com.permwatch.app.service

import android.app.Service
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationManagerCompat
import com.permwatch.app.BuildConfig
import com.permwatch.app.data.PermEventEntity
import com.permwatch.app.data.PermWatchDatabase
import com.permwatch.app.model.SensitiveOps
import com.permwatch.app.shizuku.AppOpsParser
import com.permwatch.app.shizuku.AppOpsUserService
import com.permwatch.app.shizuku.IAppOpsMonitorService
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
import rikka.shizuku.Shizuku
import java.util.concurrent.ConcurrentHashMap

data class MonitorStatus(
    val isRunning: Boolean = false,
    val isShizukuBound: Boolean = false,
    val ignoreSystemApps: Boolean = true,
    val hideRejected: Boolean = true,
    val notifyBackgroundOnly: Boolean = true,
    val autoStartMonitor: Boolean = true,
    val lastPollTime: Long = 0L,
    val lastError: String? = null
)

class PermMonitorService : Service() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var pollJob: Job? = null
    @Volatile
    private var remoteService: IAppOpsMonitorService? = null
    @Volatile
    private var isBound = false
    @Volatile
    private var lastBindAttemptMs = 0L
    private var monitorStartedAt = 0L

    private val appNameCache = ConcurrentHashMap<String, String>()
    private val systemAppCache = ConcurrentHashMap<String, Boolean>()
    private val recentNotifyThrottle = ConcurrentHashMap<String, Long>()

    private val userServiceArgs by lazy {
        Shizuku.UserServiceArgs(
            ComponentName(BuildConfig.APPLICATION_ID, AppOpsUserService::class.java.name)
        )
            .daemon(false)
            .processNameSuffix("appops_monitor")
            .debuggable(BuildConfig.DEBUG)
            .version(BuildConfig.VERSION_CODE)
    }

    private val connection = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName?, service: IBinder?) {
            if (service != null && service.pingBinder()) {
                remoteService = IAppOpsMonitorService.Stub.asInterface(service)
                activeRemoteService = remoteService
                isBound = true
                _status.value = _status.value.copy(isShizukuBound = true, lastError = null)
                PermMonitorTileService.requestTileUpdate(this@PermMonitorService)
                updateForegroundStatus("已连接 Shizuku，正在实时监控敏感权限")
                if (pollJob?.isActive != true) {
                    startPolling()
                }
            }
        }

        override fun onServiceDisconnected(name: ComponentName?) {
            remoteService = null
            activeRemoteService = null
            isBound = false
            lastBindAttemptMs = 0L
            _status.value = _status.value.copy(
                isShizukuBound = false,
                lastError = "Shizuku 服务已断开，正在自动重连…"
            )
            PermMonitorTileService.requestTileUpdate(this@PermMonitorService)
            updateForegroundStatus("Shizuku 服务已断开，正在自动重连…")
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        NotificationHelper.ensureChannels(this)
        initPrefs(this)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            stopSelf()
            return START_NOT_STICKY
        }

        monitorStartedAt = System.currentTimeMillis()
        startForeground(
            NotificationHelper.NOTIFICATION_ID_FOREGROUND,
            NotificationHelper.buildForegroundNotification(this, "正在连接 Shizuku 监控服务…")
        )
        _status.value = _status.value.copy(isRunning = true, lastError = null)
        PermMonitorTileService.requestTileUpdate(this)

        lastBindAttemptMs = System.currentTimeMillis()
        bindShizukuService(stopOnMissing = true)
        if (pollJob?.isActive != true) {
            startPolling()
        }
        return START_STICKY
    }

    private fun bindShizukuService(stopOnMissing: Boolean = false) {
        if (!runCatching { Shizuku.pingBinder() }.getOrDefault(false)) {
            _status.value = _status.value.copy(
                isShizukuBound = false,
                lastError = "Shizuku 未运行，请先启动 Shizuku"
            )
            if (stopOnMissing) {
                _status.value = _status.value.copy(isRunning = false)
                stopSelf()
            }
            return
        }
        if (runCatching { Shizuku.checkSelfPermission() != PackageManager.PERMISSION_GRANTED }.getOrDefault(true)) {
            _status.value = _status.value.copy(
                isShizukuBound = false,
                lastError = "未获得 Shizuku 授权"
            )
            if (stopOnMissing) {
                _status.value = _status.value.copy(isRunning = false)
                stopSelf()
            }
            return
        }
        if (!isBound) {
            runCatching {
                Shizuku.bindUserService(userServiceArgs, connection)
            }.onFailure { e ->
                _status.value = _status.value.copy(
                    isShizukuBound = false,
                    lastError = "绑定 Shizuku 失败: ${e.message}"
                )
            }
        }
    }

    private fun startPolling() {
        pollJob?.cancel()
        pollJob = scope.launch {
            val dao = PermWatchDatabase.getInstance(applicationContext).permEventDao()
            var isInitialSync = true
            var lastPruneTime = 0L

            while (isActive) {
                val nowPrune = System.currentTimeMillis()
                if (nowPrune - lastPruneTime >= PRUNE_INTERVAL_MS) {
                    runCatching {
                        dao.deleteOlderThan(nowPrune - RETENTION_MS)
                        dao.trimToLatest(MAX_STORED_EVENTS)
                    }
                    lastPruneTime = nowPrune
                }

                val svc = remoteService
                val binderAlive = svc != null && runCatching { svc.asBinder().pingBinder() }.getOrDefault(false)
                if (!binderAlive) {
                    remoteService = null
                    activeRemoteService = null
                    isBound = false
                    if (_status.value.isShizukuBound) {
                        _status.value = _status.value.copy(isShizukuBound = false)
                        PermMonitorTileService.requestTileUpdate(this@PermMonitorService)
                    }
                    val now = System.currentTimeMillis()
                    if (now - lastBindAttemptMs >= REBIND_INTERVAL_MS) {
                        lastBindAttemptMs = now
                        _status.value = _status.value.copy(
                            lastError = "正在重试连接 Shizuku（若持续超时，请打开一次 Shizuku 或关闭其后台限制）"
                        )
                        runCatching { Shizuku.unbindUserService(userServiceArgs, connection, true) }
                        bindShizukuService(stopOnMissing = false)
                    }
                    delay(1500)
                    continue
                }
                val activeSvc = svc ?: continue

                try {
                    val dump = activeSvc.dumpWatchedAppOps()
                    val parsed = AppOpsParser.parse(dump)
                    val ignoreSystem = _status.value.ignoreSystemApps

                    val entities = ArrayList<PermEventEntity>(parsed.size)
                    val minTime = clearedAtMs
                    for (item in parsed) {
                        if (item.packageName == packageName) continue
                        if (item.accessTime <= minTime) continue
                        if (ignoreSystem && isSystemApp(item.packageName)) continue

                        val opInfo = SensitiveOps.BY_NAME[item.opName] ?: continue
                        entities.add(
                            PermEventEntity(
                                packageName = item.packageName,
                                appName = resolveAppName(item.packageName),
                                opName = item.opName,
                                opLabel = opInfo.label,
                                category = opInfo.category.label,
                                accessTime = item.accessTime,
                                procState = item.procState,
                                isRejected = item.isRejected,
                                isRunning = item.isRunning
                            )
                        )
                    }

                    if (entities.isNotEmpty()) {
                        val rowIds = dao.insertAll(entities)
                        if (!isInitialSync) {
                            val now = System.currentTimeMillis()
                            var latestNotified: PermEventEntity? = null
                            for (i in entities.indices) {
                                if (rowIds[i] <= 0L) continue
                                val ev = entities[i]
                                if (ev.isRejected) continue
                                if (SensitiveOps.BY_NAME[ev.opName]?.highRisk != true) continue
                                if (_status.value.notifyBackgroundOnly && ev.procState == "前台") continue
                                if (ev.accessTime < monitorStartedAt - 10_000L) continue

                                val throttleKey = "${ev.packageName}:${ev.opName}"
                                val lastNotifiedAt = recentNotifyThrottle[throttleKey] ?: 0L
                                if (now - lastNotifiedAt >= 3_000L) {
                                    recentNotifyThrottle[throttleKey] = now
                                    NotificationHelper.notifyPermissionUsed(applicationContext, ev)
                                    latestNotified = ev
                                }
                            }
                            if (latestNotified != null) {
                                updateForegroundStatus(
                                    "最近：${latestNotified.appName} · ${latestNotified.opLabel}（${latestNotified.procState}）"
                                )
                            }
                        }
                    }

                    isInitialSync = false
                    _status.value = _status.value.copy(
                        lastPollTime = System.currentTimeMillis(),
                        lastError = null
                    )
                } catch (e: Exception) {
                    _status.value = _status.value.copy(lastError = "读取 AppOps 失败: ${e.message}")
                }

                delay(2000)
            }
        }
    }

    private fun resolveAppName(pkg: String): String {
        return appNameCache.getOrPut(pkg) {
            runCatching {
                val ai = packageManager.getApplicationInfo(pkg, 0)
                packageManager.getApplicationLabel(ai).toString()
            }.getOrDefault(pkg)
        }
    }

    private fun isSystemApp(pkg: String): Boolean {
        return systemAppCache.getOrPut(pkg) {
            if (pkg == "android" || pkg == "com.android.systemui") return@getOrPut true
            runCatching {
                val ai = packageManager.getApplicationInfo(pkg, 0)
                (ai.flags and (ApplicationInfo.FLAG_SYSTEM or ApplicationInfo.FLAG_UPDATED_SYSTEM_APP)) != 0
            }.getOrDefault(false)
        }
    }

    private fun updateForegroundStatus(text: String) {
        val notification = NotificationHelper.buildForegroundNotification(this, text)
        runCatching {
            NotificationManagerCompat.from(this)
                .notify(NotificationHelper.NOTIFICATION_ID_FOREGROUND, notification)
        }
    }

    override fun onDestroy() {
        pollJob?.cancel()
        scope.cancel()
        if (isBound) {
            runCatching { Shizuku.unbindUserService(userServiceArgs, connection, true) }
            isBound = false
        }
        remoteService = null
        activeRemoteService = null
        _status.value = _status.value.copy(isRunning = false, isShizukuBound = false)
        PermMonitorTileService.requestTileUpdate(this)
        super.onDestroy()
    }

    companion object {
        const val ACTION_STOP = "com.permwatch.app.ACTION_STOP"
        private const val PREFS_NAME = "perm_watch_prefs"
        private const val KEY_CLEARED_AT = "cleared_at_ms"
        private const val KEY_IGNORE_SYSTEM = "ignore_system_apps"
        private const val KEY_HIDE_REJECTED = "hide_rejected"
        private const val KEY_NOTIFY_BG_ONLY = "notify_bg_only"
        private const val KEY_AUTO_START = "auto_start_monitor"
        private const val RETENTION_MS = 14L * 24 * 60 * 60 * 1000
        private const val PRUNE_INTERVAL_MS = 60L * 60 * 1000
        private const val REBIND_INTERVAL_MS = 15_000L
        private const val MAX_STORED_EVENTS = 5000

        @Volatile
        private var clearedAtMs: Long = 0L

        @Volatile
        private var prefsInitialized: Boolean = false

        @Volatile
        private var activeRemoteService: IAppOpsMonitorService? = null

        fun getRemoteService(): IAppOpsMonitorService? = activeRemoteService

        private val _status = MutableStateFlow(MonitorStatus())
        val status: StateFlow<MonitorStatus> = _status.asStateFlow()

        private fun getPrefs(context: Context) =
            context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

        fun initPrefs(context: Context) {
            if (prefsInitialized) return
            val prefs = getPrefs(context)
            clearedAtMs = prefs.getLong(KEY_CLEARED_AT, 0L)
            _status.value = _status.value.copy(
                ignoreSystemApps = prefs.getBoolean(KEY_IGNORE_SYSTEM, true),
                hideRejected = prefs.getBoolean(KEY_HIDE_REJECTED, true),
                notifyBackgroundOnly = prefs.getBoolean(KEY_NOTIFY_BG_ONLY, true),
                autoStartMonitor = prefs.getBoolean(KEY_AUTO_START, true)
            )
            prefsInitialized = true
        }

        fun markClearedNow(context: Context) {
            val now = System.currentTimeMillis()
            clearedAtMs = now
            getPrefs(context).edit().putLong(KEY_CLEARED_AT, now).apply()
        }

        fun setIgnoreSystemApps(context: Context, ignore: Boolean) {
            _status.value = _status.value.copy(ignoreSystemApps = ignore)
            getPrefs(context).edit().putBoolean(KEY_IGNORE_SYSTEM, ignore).apply()
        }

        fun setHideRejected(context: Context, hide: Boolean) {
            _status.value = _status.value.copy(hideRejected = hide)
            getPrefs(context).edit().putBoolean(KEY_HIDE_REJECTED, hide).apply()
        }

        fun setNotifyBackgroundOnly(context: Context, bgOnly: Boolean) {
            _status.value = _status.value.copy(notifyBackgroundOnly = bgOnly)
            getPrefs(context).edit().putBoolean(KEY_NOTIFY_BG_ONLY, bgOnly).apply()
        }

        fun setAutoStartMonitor(context: Context, enabled: Boolean) {
            _status.value = _status.value.copy(autoStartMonitor = enabled)
            getPrefs(context).edit().putBoolean(KEY_AUTO_START, enabled).apply()
        }

        fun start(context: Context) {
            val intent = Intent(context, PermMonitorService::class.java)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        }

        fun stop(context: Context) {
            context.stopService(Intent(context, PermMonitorService::class.java))
        }
    }
}
