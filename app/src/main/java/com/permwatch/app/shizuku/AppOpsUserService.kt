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
