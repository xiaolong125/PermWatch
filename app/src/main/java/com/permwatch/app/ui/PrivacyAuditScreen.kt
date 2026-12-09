package com.permwatch.app.ui

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Android
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Contacts
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Sensors
import androidx.compose.material.icons.rounded.Sms
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.permwatch.app.data.AppPermSummary
import com.permwatch.app.data.PermEventEntity
import com.permwatch.app.data.PrivacyAuditExport
import com.permwatch.app.model.PermCategory
import java.util.Calendar

private val AuditSurfaceBg = Color(0xFFF4F6FA)
private val AuditCardBorder = Color(0xFFE6EAF2)
private val AuditTextPrimary = Color(0xFF0F172A)
private val AuditTextSecondary = Color(0xFF64748B)
private val AuditTextMuted = Color(0xFF94A3B8)

private data class AuditAppRank(
    val packageName: String,
    val appName: String,
    val totalCount: Int,
    val bgCount: Int,
    val latestTime: Long
)

private data class AuditCatVisual(
    val icon: ImageVector,
    val bg: Color,
    val fg: Color
)

private fun auditVisualForCategory(category: String): AuditCatVisual = when (category) {
    PermCategory.CAMERA.label -> AuditCatVisual(Icons.Rounded.CameraAlt, Color(0xFFF3E8FF), Color(0xFF7E22CE))
    PermCategory.MICROPHONE.label -> AuditCatVisual(Icons.Rounded.Mic, Color(0xFFFEE2E2), Color(0xFFDC2626))
    PermCategory.LOCATION.label -> AuditCatVisual(Icons.Rounded.LocationOn, Color(0xFFDBEAFE), Color(0xFF1D4ED8))
    PermCategory.CLIPBOARD.label -> AuditCatVisual(Icons.Rounded.ContentPaste, Color(0xFFFFEDD5), Color(0xFFC2410C))
    PermCategory.CONTACTS.label -> AuditCatVisual(Icons.Rounded.Contacts, Color(0xFFCCFBF1), Color(0xFF0F766E))
    PermCategory.SMS.label -> AuditCatVisual(Icons.Rounded.Sms, Color(0xFFFEF3C7), Color(0xFFB45309))
    PermCategory.CALL_PHONE.label -> AuditCatVisual(Icons.Rounded.Call, Color(0xFFDCFCE7), Color(0xFF15803D))
    PermCategory.STORAGE.label -> AuditCatVisual(Icons.Rounded.Folder, Color(0xFFE0E7FF), Color(0xFF4338CA))
    PermCategory.SENSORS.label -> AuditCatVisual(Icons.Rounded.Sensors, Color(0xFFFCE7F3), Color(0xFFBE185D))
    else -> AuditCatVisual(Icons.Rounded.Security, Color(0xFFF1F5F9), Color(0xFF475569))
}

@Composable
fun PrivacyAuditScreen(
    events: List<PermEventEntity>,
    onBack: () -> Unit,
    onSelectApp: (AppPermSummary) -> Unit
) {
    val context = LocalContext.current
    // 0 = 今天, 1 = 近 7 天, 2 = 全部
    var selectedRange by remember { mutableIntStateOf(0) }

    val rangeCutoffMs = remember(selectedRange) {
        when (selectedRange) {
            0 -> Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }.timeInMillis
            1 -> System.currentTimeMillis() - 7L * 24 * 60 * 60 * 1000
            else -> 0L
        }
    }

    val scopedEvents = remember(events, rangeCutoffMs) {
        if (rangeCutoffMs == 0L) events else events.filter { it.accessTime >= rangeCutoffMs }
    }

    val totalCount = scopedEvents.size
    val bgCount = remember(scopedEvents) { scopedEvents.count { it.procState.startsWith("后台") } }
    val bgPercent = if (totalCount > 0) (bgCount * 100 / totalCount) else 0

    val appRanks = remember(scopedEvents) {
        scopedEvents.groupBy { it.packageName }
            .map { (pkg, list) ->
                AuditAppRank(
                    packageName = pkg,
                    appName = list.first().appName,
                    totalCount = list.size,
                    bgCount = list.count { it.procState.startsWith("后台") },
                    latestTime = list.maxOf { it.accessTime }
                )
            }
            .sortedWith(compareByDescending<AuditAppRank> { it.bgCount }.thenByDescending { it.totalCount })
    }

    val topApps = remember(appRanks) { appRanks.take(8) }
    val maxAppMetric = remember(topApps) {
        topApps.maxOfOrNull { if (bgCount > 0) it.bgCount else it.totalCount }?.coerceAtLeast(1) ?: 1
    }

    val categoryStats = remember(scopedEvents) {
        scopedEvents.groupBy { it.category }
            .map { (cat, list) -> cat to list.size }
            .sortedByDescending { it.second }
    }
    val maxCatCount = remember(categoryStats) {
        categoryStats.firstOrNull()?.second?.coerceAtLeast(1) ?: 1
    }

    val rangeLabel = when (selectedRange) {
        0 -> "今天"
        1 -> "近 7 天"
        else -> "全部记录"
    }

    Scaffold(containerColor = AuditSurfaceBg) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(bottom = innerPadding.calculateBottomPadding())
        ) {
            // Top Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "返回",
                        tint = AuditTextPrimary
                    )
                }
                Spacer(Modifier.width(4.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "隐私审计与统计",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = AuditTextPrimary
                    )
                    Text(
                        text = "$rangeLabel · 共 $totalCount 条敏感调用记录",
                        fontSize = 11.sp,
                        color = AuditTextSecondary
                    )
                }
            }

            // Time range selector
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xFFE8ECF4))
                    .padding(4.dp)
            ) {
                listOf("今天", "近 7 天", "全部").forEachIndexed { idx, label ->
                    val selected = selectedRange == idx
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (selected) Color.White else Color.Transparent)
                            .clickable { selectedRange = idx }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            fontSize = 12.sp,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                            color = if (selected) AuditTextPrimary else AuditTextSecondary
                        )
                    }
                }
            }

            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // 1. Summary card
                item(key = "summary") {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = Color.White,
                        border = BorderStroke(1.dp, AuditCardBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            AuditMetricBox(
                                label = "总调用",
                                value = "$totalCount 次",
                                valueColor = Color(0xFF1E3A8A),
                                modifier = Modifier.weight(1f)
                            )
                            AuditMetricBox(
                                label = "后台触发 ($bgPercent%)",
                                value = "$bgCount 次",
                                valueColor = if (bgCount > 0) Color(0xFFDC2626) else AuditTextPrimary,
                                modifier = Modifier.weight(1f)
                            )
                            AuditMetricBox(
                                label = "涉及应用",
                                value = "${appRanks.size} 个",
                                valueColor = Color(0xFF0F766E),
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                // 2. Top offending apps
                item(key = "top_apps") {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = Color.White,
                        border = BorderStroke(1.dp, AuditCardBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (bgCount > 0) "后台偷跑 Top 排行" else "高频调用 Top 应用",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = AuditTextPrimary
                                )
                                Text(
                                    text = "点击查看详情",
                                    fontSize = 11.sp,
                                    color = AuditTextMuted
                                )
                            }
                            Spacer(Modifier.height(10.dp))

                            if (topApps.isEmpty()) {
                                Text(
                                    text = "该时间范围内暂无调用记录",
                                    fontSize = 12.sp,
                                    color = AuditTextSecondary,
                                    modifier = Modifier.padding(vertical = 8.dp)
                                )
                            } else {
                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    topApps.forEach { app ->
                                        val icon = rememberAppIcon(app.packageName)
                                        val metricValue = if (bgCount > 0) app.bgCount else app.totalCount
                                        val fraction = (metricValue.toFloat() / maxAppMetric.toFloat()).coerceIn(0.06f, 1f)
                                        val barColor = if (app.bgCount > 0) Color(0xFFEF4444) else Color(0xFF3B82F6)

                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(12.dp))
                                                .clickable {
                                                    onSelectApp(
                                                        AppPermSummary(
                                                            packageName = app.packageName,
                                                            appName = app.appName,
                                                            totalCount = app.totalCount,
                                                            latestTime = app.latestTime
                                                        )
                                                    )
                                                }
                                                .padding(vertical = 4.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            if (icon != null) {
                                                Image(
                                                    bitmap = icon,
                                                    contentDescription = app.appName,
                                                    modifier = Modifier
                                                        .size(34.dp)
                                                        .clip(RoundedCornerShape(9.dp))
                                                )
                                            } else {
                                                Box(
                                                    modifier = Modifier
                                                        .size(34.dp)
                                                        .clip(RoundedCornerShape(9.dp))
                                                        .background(Color(0xFFF1F5F9)),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Rounded.Android,
                                                        contentDescription = null,
                                                        tint = AuditTextMuted,
                                                        modifier = Modifier.size(18.dp)
                                                    )
                                                }
                                            }
                                            Spacer(Modifier.width(10.dp))
                                            Column(modifier = Modifier.weight(1f)) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Text(
                                                        text = app.appName,
                                                        fontSize = 13.sp,
                                                        fontWeight = FontWeight.SemiBold,
                                                        color = AuditTextPrimary,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis,
                                                        modifier = Modifier.weight(1f)
                                                    )
                                                    Spacer(Modifier.width(8.dp))
                                                    Text(
                                                        text = if (app.bgCount > 0) {
                                                            "后台 ${app.bgCount} / 共 ${app.totalCount}"
                                                        } else {
                                                            "${app.totalCount} 次"
                                                        },
                                                        fontSize = 11.sp,
                                                        fontWeight = FontWeight.Medium,
                                                        color = if (app.bgCount > 0) Color(0xFFDC2626) else AuditTextSecondary
                                                    )
                                                }
                                                Spacer(Modifier.height(5.dp))
                                                Box(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .height(6.dp)
                                                        .clip(RoundedCornerShape(3.dp))
                                                        .background(Color(0xFFF1F5F9))
                                                ) {
                                                    Box(
                                                        modifier = Modifier
                                                            .fillMaxWidth(fraction)
                                                            .height(6.dp)
                                                            .clip(RoundedCornerShape(3.dp))
                                                            .background(barColor)
                                                    )
                                                }
                                            }
                                            Spacer(Modifier.width(4.dp))
                                            Icon(
                                                imageVector = Icons.Rounded.ChevronRight,
                                                contentDescription = null,
                                                tint = AuditTextMuted,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // 3. Permission category distribution
                item(key = "categories") {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = Color.White,
                        border = BorderStroke(1.dp, AuditCardBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                text = "权限类别分布",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = AuditTextPrimary
                            )
                            Spacer(Modifier.height(10.dp))

                            if (categoryStats.isEmpty()) {
                                Text(
                                    text = "暂无权限分类数据",
                                    fontSize = 12.sp,
                                    color = AuditTextSecondary,
                                    modifier = Modifier.padding(vertical = 8.dp)
                                )
                            } else {
                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    categoryStats.forEach { (cat, count) ->
                                        val visual = auditVisualForCategory(cat)
                                        val pct = if (totalCount > 0) (count * 100 / totalCount) else 0
                                        val fraction = (count.toFloat() / maxCatCount.toFloat()).coerceIn(0.06f, 1f)

                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(30.dp)
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(visual.bg),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = visual.icon,
                                                    contentDescription = null,
                                                    tint = visual.fg,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                            Spacer(Modifier.width(10.dp))
                                            Column(modifier = Modifier.weight(1f)) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween
                                                ) {
                                                    Text(
                                                        text = cat,
                                                        fontSize = 13.sp,
                                                        fontWeight = FontWeight.Medium,
                                                        color = AuditTextPrimary
                                                    )
                                                    Text(
                                                        text = "$count 次 ($pct%)",
                                                        fontSize = 11.sp,
                                                        color = AuditTextSecondary
                                                    )
                                                }
                                                Spacer(Modifier.height(5.dp))
                                                Box(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .height(6.dp)
                                                        .clip(RoundedCornerShape(3.dp))
                                                        .background(Color(0xFFF1F5F9))
                                                ) {
                                                    Box(
                                                        modifier = Modifier
                                                            .fillMaxWidth(fraction)
                                                            .height(6.dp)
                                                            .clip(RoundedCornerShape(3.dp))
                                                            .background(visual.fg)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // 4. Export audit logs (CSV / JSON)
                item(key = "export") {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = Color.White,
                        border = BorderStroke(1.dp, AuditCardBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                text = "导出审计日志",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = AuditTextPrimary
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "导出当前「$rangeLabel」的 $totalCount 条敏感权限调用记录，支持分享或保存到本地",
                                fontSize = 12.sp,
                                color = AuditTextSecondary
                            )
                            Spacer(Modifier.height(12.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Button(
                                    onClick = {
                                        if (scopedEvents.isEmpty()) {
                                            Toast.makeText(context, "当前范围没有可导出的记录", Toast.LENGTH_SHORT).show()
                                            return@Button
                                        }
                                        PrivacyAuditExport.exportAndShareCsv(context, scopedEvents)
                                            .onFailure {
                                                Toast.makeText(context, "导出失败: ${it.message}", Toast.LENGTH_SHORT).show()
                                            }
                                    },
                                    enabled = scopedEvents.isNotEmpty(),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Color(0xFF1E3A8A),
                                        contentColor = Color.White
                                    ),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Download,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text("导出 CSV", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                                }

                                OutlinedButton(
                                    onClick = {
                                        if (scopedEvents.isEmpty()) {
                                            Toast.makeText(context, "当前范围没有可导出的记录", Toast.LENGTH_SHORT).show()
                                            return@OutlinedButton
                                        }
                                        PrivacyAuditExport.exportAndShareJson(context, scopedEvents)
                                            .onFailure {
                                                Toast.makeText(context, "导出失败: ${it.message}", Toast.LENGTH_SHORT).show()
                                            }
                                    },
                                    enabled = scopedEvents.isNotEmpty(),
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, Color(0xFF1E3A8A)),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Download,
                                        contentDescription = null,
                                        tint = Color(0xFF1E3A8A),
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        "导出 JSON",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = Color(0xFF1E3A8A)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AuditMetricBox(
    label: String,
    value: String,
    valueColor: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(AuditSurfaceBg)
            .padding(horizontal = 10.dp, vertical = 9.dp)
    ) {
        Text(
            text = value,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = valueColor
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = label,
            fontSize = 11.sp,
            color = AuditTextSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
