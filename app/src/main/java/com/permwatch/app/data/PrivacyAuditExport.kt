package com.permwatch.app.data

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object PrivacyAuditExport {

    private fun exportsDir(context: Context): File {
        val dir = File(context.cacheDir, "exports")
        if (!dir.exists()) dir.mkdirs()
        return dir
    }

    private fun timestampSlug(): String =
        SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())

    private fun formatTime(ts: Long): String =
        SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date(ts))

    fun exportAndShareJson(context: Context, events: List<PermEventEntity>): Result<File> =
        runCatching {
            val array = JSONArray()
            for (ev in events) {
                array.put(
                    JSONObject().apply {
                        put("appName", ev.appName)
                        put("packageName", ev.packageName)
                        put("opName", ev.opName)
                        put("opLabel", ev.opLabel)
                        put("category", ev.category)
                        put("procState", ev.procState)
                        put("isRejected", ev.isRejected)
                        put("isRunning", ev.isRunning)
                        put("accessTime", ev.accessTime)
                        put("accessTimeFormatted", formatTime(ev.accessTime))
                    }
                )
            }
            val file = File(exportsDir(context), "permwatch_${timestampSlug()}.json")
            file.writeText(array.toString(2), Charsets.UTF_8)
            shareFile(context, file, "application/json", "分享 PermWatch 隐私审计 JSON")
            file
        }

    fun exportAndShareCsv(context: Context, events: List<PermEventEntity>): Result<File> =
        runCatching {
            val sb = StringBuilder(events.size * 96 + 128)
            // UTF-8 BOM for Excel Chinese compatibility
            sb.append('\uFEFF')
            sb.append("时间,应用名,包名,权限名称,权限代码,类别,进程状态,是否被拒\n")
            for (ev in events) {
                sb.append(csvEscape(formatTime(ev.accessTime))).append(',')
                sb.append(csvEscape(ev.appName)).append(',')
                sb.append(csvEscape(ev.packageName)).append(',')
                sb.append(csvEscape(ev.opLabel)).append(',')
                sb.append(csvEscape(ev.opName)).append(',')
                sb.append(csvEscape(ev.category)).append(',')
                sb.append(csvEscape(ev.procState)).append(',')
                sb.append(if (ev.isRejected) "是" else "否").append('\n')
            }
            val file = File(exportsDir(context), "permwatch_${timestampSlug()}.csv")
            file.writeText(sb.toString(), Charsets.UTF_8)
            shareFile(context, file, "text/csv", "分享 PermWatch 隐私审计 CSV")
            file
        }

    private fun csvEscape(value: String): String {
        val needsQuotes = value.contains(',') || value.contains('"') || value.contains('\n') || value.contains('\r')
        return if (needsQuotes) {
            "\"" + value.replace("\"", "\"\"") + "\""
        } else {
            value
        }
    }

    private fun shareFile(context: Context, file: File, mimeType: String, chooserTitle: String) {
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, file.name)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(Intent.createChooser(intent, chooserTitle).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        })
    }
}
