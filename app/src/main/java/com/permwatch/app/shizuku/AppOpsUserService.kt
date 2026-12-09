package com.permwatch.app.shizuku

import android.content.Context
import androidx.annotation.Keep
import com.permwatch.app.model.SensitiveOps
import java.io.BufferedReader
import java.io.InputStreamReader
import kotlin.system.exitProcess

@Keep
class AppOpsUserService : IAppOpsMonitorService.Stub {

    @Keep
    constructor()

    @Keep
    constructor(@Suppress("UNUSED_PARAMETER") context: Context)

    override fun destroy() {
        exitProcess(0)
    }

    override fun ping(): Boolean = true

    override fun dumpWatchedAppOps(): String {
        val process = Runtime.getRuntime().exec(arrayOf("dumpsys", "appops"))
        val out = StringBuilder(32 * 1024)
        var currentPkgLine: String? = null
        var pkgEmitted = false
        var inWatchedOp = false

        try {
            BufferedReader(InputStreamReader(process.inputStream), 16 * 1024).use { reader ->
                var line: String?
                while (reader.readLine().also { line = it } != null) {
                    val raw = line ?: continue
                    val trimmed = raw.trim()
                    if (trimmed.isEmpty()) continue

                    if (trimmed.startsWith("Package ") && trimmed.endsWith(":")) {
                        currentPkgLine = trimmed
                        pkgEmitted = false
                        inWatchedOp = false
                        continue
                    }

                    if (trimmed.startsWith("Uid ")) {
                        currentPkgLine = null
                        pkgEmitted = false
                        inWatchedOp = false
                        continue
                    }

                    if (currentPkgLine == null) continue

                    // Op header lines look like: "CAMERA (allow):" or "READ_CLIPBOARD (allow/ignore):"
                    val colonIdx = trimmed.indexOf(':')
                    if (colonIdx > 0 && !trimmed.startsWith("Access:") && !trimmed.startsWith("Reject:")) {
                        val firstToken = trimmed.substringBefore(' ').substringBefore(':')
                        if (firstToken in SensitiveOps.WATCHED_NAMES) {
                            if (!pkgEmitted) {
                                out.append(currentPkgLine).append('\n')
                                pkgEmitted = true
                            }
                            out.append("  ").append(trimmed).append('\n')
                            inWatchedOp = true
                        } else {
                            inWatchedOp = false
                        }
                        continue
                    }

                    if (inWatchedOp && (trimmed.startsWith("Access:") || trimmed.startsWith("Reject:"))) {
                        out.append("    ").append(trimmed).append('\n')
                    }
                }
            }
            process.waitFor()
        } catch (e: Exception) {
            return "ERROR:${e.message}"
        } finally {
            process.destroy()
        }
        return out.toString()
    }

    override fun getNetworkBlockedUids(): String {
        val process = Runtime.getRuntime().exec(arrayOf("dumpsys", "connectivity", "trafficcontroller"))
        val blockedUids = LinkedHashSet<String>()
        var chain3Enabled = false
        var inUidOwnerMap = false

        try {
            BufferedReader(InputStreamReader(process.inputStream), 16 * 1024).use { reader ->
                var line: String?
                while (reader.readLine().also { line = it } != null) {
                    val trimmed = line?.trim() ?: continue
                    if (trimmed.startsWith("current ownerMatch configuration:")) {
                        chain3Enabled = trimmed.contains("OEM_DENY_3_MATCH")
                        continue
                    }
                    if (trimmed == "sUidOwnerMap:" || trimmed == "mUidOwnerMap:") {
                        inUidOwnerMap = true
                        continue
                    }
                    if (inUidOwnerMap) {
                        if (trimmed.isEmpty() || trimmed.endsWith(":")) {
                            inUidOwnerMap = false
                            continue
                        }
                        if (trimmed.contains("OEM_DENY_3_MATCH")) {
                            val uidToken = trimmed.substringBefore(' ')
                            if (uidToken.all { it.isDigit() } && uidToken.isNotEmpty()) {
                                blockedUids.add(uidToken)
                            }
                        }
                    }
                }
            }
            process.waitFor()
        } catch (e: Exception) {
            return "ERROR:${e.message}"
        } finally {
            process.destroy()
        }

        if (!chain3Enabled) return ""
        return blockedUids.joinToString(",")
    }

    override fun setPackageNetworkingEnabled(packageName: String, enabled: Boolean): String {
        if (packageName.isBlank() || !packageName.matches(Regex("^[a-zA-Z0-9._-]+$"))) {
            return "ERROR:Invalid package name"
        }
        return try {
            if (!enabled) {
                val enableChain = runCmd(arrayOf("cmd", "connectivity", "set-chain3-enabled", "true"))
                if (enableChain.first != 0) {
                    return "ERROR:开启防火墙链失败(${enableChain.second})"
                }
            }
            val result = runCmd(
                arrayOf(
                    "cmd",
                    "connectivity",
                    "set-package-networking-enabled",
                    if (enabled) "true" else "false",
                    packageName
                )
            )
            if (result.first == 0) {
                "OK"
            } else {
                "ERROR:${result.second.ifBlank { "exit=${result.first}" }}"
            }
        } catch (e: Exception) {
            "ERROR:${e.message}"
        }
    }

    override fun getPackageAppOps(packageName: String): String {
        if (packageName.isBlank() || !packageName.matches(Regex("^[a-zA-Z0-9._-]+$"))) {
            return "ERROR:Invalid package name"
        }
        return try {
            val modes = readEffectiveAppOps(packageName, null)
            modes.entries.joinToString(",") { "${it.key}=${it.value}" }
        } catch (e: Exception) {
            "ERROR:${e.message}"
        }
    }

    override fun setPackageAppOpMode(packageName: String, opName: String, mode: String): String {
        if (packageName.isBlank() || !packageName.matches(Regex("^[a-zA-Z0-9._-]+$"))) {
            return "ERROR:Invalid package name"
        }
        if (opName.isBlank() || !opName.matches(Regex("^[A-Z0-9_]+$"))) {
            return "ERROR:Invalid op name"
        }
        if (mode !in setOf("allow", "ignore", "deny", "foreground", "default")) {
            return "ERROR:Invalid mode"
        }
        return try {
            val userIds = getRunningUserIds()
            var anySuccess = false
            var lastErr = ""
            for (userId in userIds) {
                val u = userId.toString()
                val uidRes = runCmd(arrayOf("cmd", "appops", "set", "--user", u, "--uid", packageName, opName, mode))
                val pkgRes = runCmd(arrayOf("cmd", "appops", "set", "--user", u, packageName, opName, mode))
                if (uidRes.first == 0 || pkgRes.first == 0) {
                    anySuccess = true
                } else {
                    lastErr = pkgRes.second.ifBlank { uidRes.second }.ifBlank { "exit=${pkgRes.first}" }
                }
            }
            if (!anySuccess) {
                return "ERROR:$lastErr"
            }
            val actualMode = readEffectiveAppOps(packageName, opName)[opName] ?: "default"
            if (mode == "default" || actualMode == mode) {
                "OK:$actualMode"
            } else {
                "UNSUPPORTED:$actualMode"
            }
        } catch (e: Exception) {
            "ERROR:${e.message}"
        }
    }

    private fun getRunningUserIds(): List<Int> {
        val ids = ArrayList<Int>(2)
        val res = runCatching { runCmd(arrayOf("pm", "list", "users")) }.getOrNull()
        if (res != null && res.first == 0) {
            val regex = Regex("""UserInfo\{(\d+):""")
            for (m in regex.findAll(res.second)) {
                m.groupValues[1].toIntOrNull()?.let { ids.add(it) }
            }
        }
        if (ids.isEmpty()) ids.add(0)
        return ids.distinct()
    }

    private fun readEffectiveAppOps(packageName: String, singleOp: String?): Map<String, String> {
        val cmd = if (singleOp != null) {
            arrayOf("cmd", "appops", "get", packageName, singleOp)
        } else {
            arrayOf("cmd", "appops", "get", packageName)
        }
        val process = Runtime.getRuntime().exec(cmd)
        val modes = LinkedHashMap<String, String>()
        try {
            BufferedReader(InputStreamReader(process.inputStream), 8 * 1024).use { reader ->
                var line: String?
                while (reader.readLine().also { line = it } != null) {
                    val raw = line?.trim() ?: continue
                    if (raw.isEmpty() || raw.startsWith("No operations")) continue
                    val cleaned = if (raw.startsWith("Uid mode:")) {
                        raw.removePrefix("Uid mode:").trim()
                    } else {
                        raw
                    }
                    val colonIdx = cleaned.indexOf(':')
                    if (colonIdx <= 0) continue
                    val opName = cleaned.substring(0, colonIdx).trim()
                    if (singleOp != null) {
                        if (opName != singleOp) continue
                    } else if (opName !in SensitiveOps.WATCHED_NAMES) {
                        continue
                    }
                    val modePart = cleaned.substring(colonIdx + 1)
                        .trim()
                        .substringBefore(';')
                        .substringBefore(' ')
                        .trim()
                        .lowercase()
                    if (modePart.isNotEmpty()) {
                        val existing = modes[opName]
                        if (existing == null || modeRestrictiveness(modePart) > modeRestrictiveness(existing)) {
                            modes[opName] = modePart
                        }
                    }
                }
            }
            process.waitFor()
        } finally {
            process.destroy()
        }
        return modes
    }

    private fun modeRestrictiveness(mode: String): Int = when (mode) {
        "deny", "errored" -> 4
        "ignore" -> 3
        "foreground" -> 2
        "allow" -> 1
        else -> 0
    }

    private fun runCmd(cmd: Array<String>): Pair<Int, String> {
        val process = Runtime.getRuntime().exec(cmd)
        val output = StringBuilder()
        try {
            BufferedReader(InputStreamReader(process.inputStream)).use { reader ->
                var line: String?
                while (reader.readLine().also { line = it } != null) {
                    if (output.isNotEmpty()) output.append(' ')
                    output.append(line)
                }
            }
            BufferedReader(InputStreamReader(process.errorStream)).use { reader ->
                var line: String?
                while (reader.readLine().also { line = it } != null) {
                    if (output.isNotEmpty()) output.append(' ')
                    output.append(line)
                }
            }
            val code = process.waitFor()
            return code to output.toString().trim()
        } finally {
            process.destroy()
        }
    }
}
