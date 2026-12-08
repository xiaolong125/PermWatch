package com.permwatch.app.shizuku

import com.permwatch.app.model.SensitiveOps
import java.text.SimpleDateFormat
import java.util.Locale

data class ParsedAppOpEvent(
    val packageName: String,
    val opName: String,
    val accessTime: Long,
    val procState: String,
    val isRejected: Boolean,
    val isRunning: Boolean
)

object AppOpsParser {
    private val DATE_REGEX = Regex("""(\d{4}-\d{2}-\d{2} \d{2}:\d{2}:\d{2}\.\d{3})""")
    private val STATE_REGEX = Regex("""\[([a-zA-Z0-9_-]+)]""")

    fun parse(filteredDump: String): List<ParsedAppOpEvent> {
        if (filteredDump.isBlank() || filteredDump.startsWith("ERROR:")) {
            return emptyList()
        }

        val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS", Locale.US)
        val result = ArrayList<ParsedAppOpEvent>(64)

        var currentPkg: String? = null
        var currentOp: String? = null

        for (rawLine in filteredDump.lineSequence()) {
            val line = rawLine.trim()
            if (line.isEmpty()) continue

            if (line.startsWith("Package ") && line.endsWith(":")) {
                currentPkg = line.removePrefix("Package ").removeSuffix(":").trim()
                currentOp = null
                continue
            }

            if (!line.startsWith("Access:") && !line.startsWith("Reject:")) {
                val token = line.substringBefore(' ').substringBefore(':')
                currentOp = if (token in SensitiveOps.WATCHED_NAMES) token else null
                continue
            }

            val pkg = currentPkg ?: continue
            val op = currentOp ?: continue

            val isRejected = line.startsWith("Reject:")
            val isRunning = line.contains("running")
            val hasDuration = line.contains("duration=")

            // SYSTEM_ALERT_WINDOW without duration/running is usually just Settings.canDrawOverlays() check
            if (op == "SYSTEM_ALERT_WINDOW" && !isRunning && !hasDuration) {
                continue
            }

            val dateMatch = DATE_REGEX.find(line) ?: continue
            val timestamp = runCatching { sdf.parse(dateMatch.groupValues[1])?.time }.getOrNull()
                ?: continue

            val stateRaw = STATE_REGEX.find(line)?.groupValues?.getOrNull(1).orEmpty().lowercase(Locale.US)
            val procState = when {
                stateRaw.startsWith("top") -> "前台"
                stateRaw.startsWith("fgsvc") || stateRaw.startsWith("fgs") -> "前台服务"
                stateRaw.startsWith("fg") -> "前台"
                stateRaw.startsWith("pers") -> "常驻"
                stateRaw.startsWith("cch") || stateRaw.startsWith("cached") -> "后台(缓存)"
                stateRaw.startsWith("bg") -> "后台"
                else -> "未知"
            }

            result.add(
                ParsedAppOpEvent(
                    packageName = pkg,
                    opName = op,
                    accessTime = timestamp,
                    procState = procState,
                    isRejected = isRejected,
                    isRunning = isRunning
                )
            )
        }

        return result
    }
}
