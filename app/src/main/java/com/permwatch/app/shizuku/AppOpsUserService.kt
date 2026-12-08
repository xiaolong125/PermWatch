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
}
