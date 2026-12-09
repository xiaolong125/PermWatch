package com.permwatch.app.shizuku

import com.permwatch.app.model.SensitiveOps
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Collections
import java.util.concurrent.ConcurrentHashMap

enum class AppOpMode(
    val cliValue: String,
    val label: String,
    val description: String
) {
    IGNORE("ignore", "静默拦截", "拒绝并返回空数据，避免应用闪退"),
    FOREGROUND("foreground", "仅前台允许", "仅应用在前台时允许，后台自动拦截"),
    ALLOW("allow", "始终允许", "前台与后台均允许调用"),
    DEFAULT("default", "恢复默认", "恢复为系统默认权限策略");

    companion object {
        fun fromRaw(raw: String?): AppOpMode = when (raw?.lowercase()) {
            "ignore", "deny", "errored" -> IGNORE
            "foreground" -> FOREGROUND
            "allow" -> ALLOW
            else -> DEFAULT
        }
    }
}

data class AppOpSetOutcome(
    val applied: Boolean,
    val actualModeRaw: String
)

object AppOpsController {

    private val cache = ConcurrentHashMap<String, Map<String, String>>()
    private val runtimeUnsupportedModes = Collections.newSetFromMap(ConcurrentHashMap<String, Boolean>())

    fun getCachedOps(packageName: String): Map<String, String>? = cache[packageName]

    fun getCachedMode(packageName: String, opName: String): String? = cache[packageName]?.get(opName)

    fun availableModesFor(opName: String, currentModeRaw: String?): List<AppOpMode> {
        val opInfo = SensitiveOps.BY_NAME[opName]
        val supportsForeground = opInfo?.supportsForeground ?: false
        val currentMode = if (currentModeRaw != null) AppOpMode.fromRaw(currentModeRaw) else null

        return AppOpMode.entries.filter { mode ->
            if (mode == currentMode) return@filter true
            if (mode == AppOpMode.FOREGROUND && !supportsForeground) return@filter false
            !runtimeUnsupportedModes.contains("$opName:${mode.cliValue}")
        }
    }

    suspend fun getPackageOps(packageName: String): Result<Map<String, String>> =
        withContext(Dispatchers.IO) {
            NetworkPermissionManager.withShizukuService { svc ->
                val raw = svc.getPackageAppOps(packageName)
                if (raw.startsWith("ERROR:")) {
                    Result.failure(IllegalStateException(raw.removePrefix("ERROR:")))
                } else if (raw.isBlank()) {
                    cache[packageName] = emptyMap()
                    Result.success(emptyMap())
                } else {
                    val map = LinkedHashMap<String, String>()
                    for (entry in raw.split(',')) {
                        val idx = entry.indexOf('=')
                        if (idx > 0) {
                            map[entry.substring(0, idx)] = entry.substring(idx + 1)
                        }
                    }
                    cache[packageName] = map
                    Result.success(map)
                }
            }
        }

    suspend fun setPackageOpMode(
        packageName: String,
        opName: String,
        mode: AppOpMode
    ): Result<AppOpSetOutcome> = withContext(Dispatchers.IO) {
        NetworkPermissionManager.withShizukuService { svc ->
            val resp = svc.setPackageAppOpMode(packageName, opName, mode.cliValue)
            when {
                resp == "OK" || resp.startsWith("OK:") -> {
                    val actual = resp.removePrefix("OK:").ifBlank { mode.cliValue }
                    updateCache(packageName, opName, actual)
                    Result.success(AppOpSetOutcome(applied = true, actualModeRaw = actual))
                }
                resp.startsWith("UNSUPPORTED:") -> {
                    val actual = resp.removePrefix("UNSUPPORTED:").ifBlank { "default" }
                    runtimeUnsupportedModes.add("$opName:${mode.cliValue}")
                    updateCache(packageName, opName, actual)
                    Result.success(AppOpSetOutcome(applied = false, actualModeRaw = actual))
                }
                else -> {
                    Result.failure(IllegalStateException(resp.removePrefix("ERROR:")))
                }
            }
        }
    }

    private fun updateCache(packageName: String, opName: String, actualModeRaw: String) {
        val updated = (cache[packageName] ?: emptyMap()).toMutableMap()
        if (actualModeRaw == "default") {
            updated.remove(opName)
        } else {
            updated[opName] = actualModeRaw
        }
        cache[packageName] = updated
    }
}
