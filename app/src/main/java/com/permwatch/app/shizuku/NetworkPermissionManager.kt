package com.permwatch.app.shizuku

import android.Manifest
import android.content.ComponentName
import android.content.Context
import android.content.ServiceConnection
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.os.IBinder
import com.permwatch.app.BuildConfig
import com.permwatch.app.service.PermMonitorService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import rikka.shizuku.Shizuku
import kotlin.coroutines.resume

data class NetworkAppInfo(
    val packageName: String,
    val appName: String,
    val uid: Int,
    val isSystemApp: Boolean,
    val isNetworkBlocked: Boolean,
    val isSavedBlocked: Boolean = false
)

data class NetworkAppsSnapshot(
    val apps: List<NetworkAppInfo>,
    val pendingRestorePackages: List<String>,
    val errorMsg: String?
)

object NetworkPermissionManager {

    private const val PREFS_NAME = "perm_watch_net_rules"
    private const val KEY_BLOCKED_PACKAGES = "blocked_packages"

    private fun getPrefs(context: Context) =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun getSavedBlockedPackages(context: Context): Set<String> {
        return getPrefs(context).getStringSet(KEY_BLOCKED_PACKAGES, emptySet())?.toSet() ?: emptySet()
    }

    private fun updateSavedBlockedPackage(context: Context, packageName: String, blocked: Boolean) {
        val current = getSavedBlockedPackages(context).toMutableSet()
        if (blocked) current.add(packageName) else current.remove(packageName)
        getPrefs(context).edit().putStringSet(KEY_BLOCKED_PACKAGES, current).apply()
    }

    fun clearSavedBlockedPackages(context: Context) {
        getPrefs(context).edit().remove(KEY_BLOCKED_PACKAGES).apply()
    }

    private val onDemandServiceArgs by lazy {
        Shizuku.UserServiceArgs(
            ComponentName(BuildConfig.APPLICATION_ID, AppOpsUserService::class.java.name)
        )
            .daemon(false)
            .processNameSuffix("net_control")
            .debuggable(BuildConfig.DEBUG)
            .version(BuildConfig.VERSION_CODE)
    }

    suspend fun loadInternetApps(
        context: Context,
        shizukuAvailable: Boolean
    ): NetworkAppsSnapshot = withContext(Dispatchers.IO) {
        val blockedUidsResult = if (shizukuAvailable) {
            fetchBlockedUids()
        } else {
            Result.success(emptySet())
        }

        val blockedUids = blockedUidsResult.getOrDefault(emptySet())
        val errorMsg = blockedUidsResult.exceptionOrNull()?.message
        val savedBlocked = getSavedBlockedPackages(context)

        val pm = context.packageManager
        val selfPkg = context.packageName
        val packages = runCatching {
            pm.getInstalledPackages(PackageManager.GET_PERMISSIONS)
        }.getOrDefault(emptyList())

        val result = ArrayList<NetworkAppInfo>(packages.size)
        val pendingRestore = ArrayList<String>()
        for (pkgInfo in packages) {
            val pkg = pkgInfo.packageName ?: continue
            if (pkg == selfPkg) continue
            val perms = pkgInfo.requestedPermissions ?: continue
            if (Manifest.permission.INTERNET !in perms) continue

            val appInfo = pkgInfo.applicationInfo ?: continue
            val label = runCatching { pm.getApplicationLabel(appInfo).toString() }.getOrDefault(pkg)
            val isSys = (appInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0
            val isUpdatedSys = (appInfo.flags and ApplicationInfo.FLAG_UPDATED_SYSTEM_APP) != 0
            val isCoreSystem = isSys && !isUpdatedSys
            val isCurrentlyBlocked = appInfo.uid in blockedUids
            val isSaved = pkg in savedBlocked

            if (shizukuAvailable && errorMsg == null && isSaved && !isCurrentlyBlocked) {
                pendingRestore.add(pkg)
            }

            result.add(
                NetworkAppInfo(
                    packageName = pkg,
                    appName = label,
                    uid = appInfo.uid,
                    isSystemApp = isCoreSystem,
                    isNetworkBlocked = isCurrentlyBlocked,
                    isSavedBlocked = isSaved
                )
            )
        }

        result.sortWith(
            compareByDescending<NetworkAppInfo> { it.isNetworkBlocked }
                .thenByDescending { it.isSavedBlocked }
                .thenBy { it.isSystemApp }
                .thenBy { it.appName.lowercase() }
        )

        NetworkAppsSnapshot(
            apps = result,
            pendingRestorePackages = pendingRestore,
            errorMsg = errorMsg
        )
    }

    suspend fun setAppNetworking(
        context: Context,
        packageName: String,
        enabled: Boolean
    ): Result<Unit> = withContext(Dispatchers.IO) {
        withShizukuService { svc ->
            val resp = svc.setPackageNetworkingEnabled(packageName, enabled)
            if (resp == "OK") {
                updateSavedBlockedPackage(context, packageName, blocked = !enabled)
                Result.success(Unit)
            } else {
                Result.failure(IllegalStateException(resp.removePrefix("ERROR:")))
            }
        }
    }

    suspend fun restoreBlockedPackages(
        packages: List<String>
    ): Result<Pair<Int, Int>> = withContext(Dispatchers.IO) {
        if (packages.isEmpty()) return@withContext Result.success(0 to 0)
        withShizukuService { svc ->
            var ok = 0
            var fail = 0
            for (pkg in packages) {
                val resp = svc.setPackageNetworkingEnabled(pkg, false)
                if (resp == "OK") ok++ else fail++
            }
            Result.success(ok to fail)
        }
    }

    private suspend fun fetchBlockedUids(): Result<Set<Int>> {
        return withShizukuService { svc ->
            val raw = svc.getNetworkBlockedUids()
            if (raw.startsWith("ERROR:")) {
                Result.failure(IllegalStateException(raw.removePrefix("ERROR:")))
            } else if (raw.isBlank()) {
                Result.success(emptySet())
            } else {
                val uids = raw.split(',')
                    .mapNotNull { it.trim().toIntOrNull() }
                    .toSet()
                Result.success(uids)
            }
        }
    }

    internal suspend fun <T> withShizukuService(
        block: (IAppOpsMonitorService) -> Result<T>
    ): Result<T> {
        val existing = PermMonitorService.getRemoteService()
        if (existing != null && runCatching { existing.asBinder().pingBinder() }.getOrDefault(false)) {
            return runCatching { block(existing) }.getOrElse { Result.failure(it) }
        }

        if (!runCatching { Shizuku.pingBinder() }.getOrDefault(false)) {
            return Result.failure(IllegalStateException("Shizuku 未运行"))
        }
        if (runCatching { Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED }.getOrDefault(false).not()) {
            return Result.failure(IllegalStateException("未授予 Shizuku 权限"))
        }

        var boundConnection: ServiceConnection? = null
        val service = withTimeoutOrNull(4_000L) {
            suspendCancellableCoroutine<IAppOpsMonitorService?> { cont ->
                val conn = object : ServiceConnection {
                    override fun onServiceConnected(name: ComponentName?, binder: IBinder?) {
                        val svc = if (binder != null && binder.pingBinder()) {
                            IAppOpsMonitorService.Stub.asInterface(binder)
                        } else {
                            null
                        }
                        if (cont.isActive) cont.resume(svc)
                    }

                    override fun onServiceDisconnected(name: ComponentName?) {
                        if (cont.isActive) cont.resume(null)
                    }
                }
                boundConnection = conn
                runCatching {
                    Shizuku.bindUserService(onDemandServiceArgs, conn)
                }.onFailure {
                    if (cont.isActive) cont.resume(null)
                }
                cont.invokeOnCancellation {
                    runCatching { Shizuku.unbindUserService(onDemandServiceArgs, conn, true) }
                }
            }
        }

        return try {
            if (service == null) {
                Result.failure(IllegalStateException("连接 Shizuku 服务超时"))
            } else {
                runCatching { block(service) }.getOrElse { Result.failure(it) }
            }
        } finally {
            boundConnection?.let { conn ->
                runCatching { Shizuku.unbindUserService(onDemandServiceArgs, conn, true) }
            }
        }
    }
}
