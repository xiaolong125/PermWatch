package com.permwatch.app.ui

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.permwatch.app.data.AppPermSummary
import com.permwatch.app.data.PermEventEntity
import com.permwatch.app.data.PrivacyAuditExport
import com.permwatch.app.ui.theme.SlackWaterColors
import com.permwatch.app.ui.theme.SlackWaterRadii
import com.permwatch.app.ui.theme.SlackWaterSpacing
import com.permwatch.app.ui.theme.SlackWaterType
import java.util.Calendar

private data class AuditAppRank(
    val packageName: String,
    val appName: String,
    val totalCount: Int,
    val bgCount: Int,
    val latestTime: Long
)

@Composable
fun PrivacyAuditScreen(
    events: List<PermEventEntity>,
    onBack: (() -> Unit)?,
    onSelectApp: (AppPermSummary) -> Unit
) {
    val context = LocalContext.current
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

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SlackWaterColors.Canvas)
            .statusBarsPadding()
    ) {
        // 48dp Slack Water Top Bar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(SlackWaterSpacing.TopBar)
                .padding(horizontal = 4.dp)
        ) {
            if (onBack != null) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.align(Alignment.CenterStart)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "返回",
                        tint = SlackWaterColors.Blue
                    )
                }
            }
            Text(
                text = "隐私审计",
                fontSize = 17.sp,
                fontWeight = FontWeight.SemiBold,
                color = SlackWaterColors.Ink,
                modifier = Modifier.align(Alignment.Center)
            )
        }
        HorizontalDivider(thickness = SlackWaterSpacing.HairlineWidth, color = SlackWaterColors.Hairline)

        // Time range filter chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = SlackWaterSpacing.Margin, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("今天", "近 7 天", "全部").forEachIndexed { idx, label ->
                val selected = selectedRange == idx
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(SlackWaterRadii.Chip))
                        .background(if (selected) SlackWaterColors.BlueTint else SlackWaterColors.Surface)
                        .border(
                            SlackWaterSpacing.HairlineWidth,
                            if (selected) Color.Transparent else SlackWaterColors.Hairline,
                            RoundedCornerShape(SlackWaterRadii.Chip)
                        )
                        .clickable { selectedRange = idx }
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = label,
                        fontSize = 12.5.sp,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                        color = if (selected) SlackWaterColors.Blue else SlackWaterColors.Secondary
                    )
                }
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(
                start = SlackWaterSpacing.Margin,
                end = SlackWaterSpacing.Margin,
                top = 2.dp,
                bottom = 20.dp
            ),
            verticalArrangement = Arrangement.spacedBy(SlackWaterSpacing.CardGap)
        ) {
            // Signature Slack Water Navy live-conditions slab (the one dark anchor in the app)
            item(key = "navy_overview") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(SlackWaterRadii.Card))
                        .background(
                            Brush.verticalGradient(
                                listOf(SlackWaterColors.Navy, SlackWaterColors.NavyDeep)
                            )
                        )
                        .padding(SlackWaterSpacing.CardPadding)
                ) {
                    Column {
                        Text(
                            text = "$rangeLabel · 隐私概览",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color.White.copy(alpha = 0.62f)
                        )
                        Spacer(Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.Bottom
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = totalCount.toString(),
                                    style = TextStyle(
                                        fontSize = 36.sp,
                                        fontWeight = FontWeight.Normal,
                                        color = Color.White,
                                        fontFeatureSettings = "tnum"
                                    )
                                )
                                Text(
                                    text = "总调用次数",
                                    fontSize = 11.5.sp,
                                    color = Color.White.copy(alpha = 0.62f)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "$bgCount",
                                    style = TextStyle(
                                        fontSize = 26.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = if (bgCount > 0) SlackWaterColors.NavyGlyph else Color.White,
                                        fontFeatureSettings = "tnum"
                                    )
                                )
                                Text(
                                    text = "后台触发 ($bgPercent%)",
                                    fontSize = 11.5.sp,
                                    color = Color.White.copy(alpha = 0.62f)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${appRanks.size}",
                                    style = TextStyle(
                                        fontSize = 26.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = Color.White,
                                        fontFeatureSettings = "tnum"
                                    )
                                )
                                Text(
                                    text = "涉及应用",
                                    fontSize = 11.5.sp,
                                    color = Color.White.copy(alpha = 0.62f)
                                )
                            }
                        }
                    }
                }
            }

            // Top apps white card
            item(key = "top_apps") {
                Surface(
                    shape = RoundedCornerShape(SlackWaterRadii.Card),
                    color = SlackWaterColors.Surface,
                    border = BorderStroke(SlackWaterSpacing.HairlineWidth, SlackWaterColors.CardEdge),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(SlackWaterSpacing.CardPadding)) {
                        Text(
                            text = if (bgCount > 0) "后台触发排行" else "高频调用排行",
                            style = SlackWaterType.CardTitle
                        )
                        Spacer(Modifier.height(12.dp))

                        if (topApps.isEmpty()) {
                            Text(
                                text = "该时间范围内暂无调用记录",
                                style = SlackWaterType.Meta,
                                modifier = Modifier.padding(vertical = 6.dp)
                            )
                        } else {
                            Column {
                                topApps.forEachIndexed { idx, app ->
                                    val icon = rememberAppIcon(app.packageName)
                                    val metricValue = if (bgCount > 0) app.bgCount else app.totalCount
                                    val fraction = (metricValue.toFloat() / maxAppMetric.toFloat()).coerceIn(0.05f, 1f)
                                    val barColor = if (app.bgCount > 0) SlackWaterColors.LowRed else SlackWaterColors.Curve

                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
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
                                            .padding(vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        if (icon != null) {
                                            Image(
                                                bitmap = icon,
                                                contentDescription = app.appName,
                                                modifier = Modifier
                                                    .size(32.dp)
                                                    .clip(RoundedCornerShape(8.dp))
                                            )
                                        } else {
                                            Box(
                                                modifier = Modifier
                                                    .size(32.dp)
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(SlackWaterColors.Canvas),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Android,
                                                    contentDescription = null,
                                                    tint = SlackWaterColors.Tertiary,
                                                    modifier = Modifier.size(16.dp)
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
                                                    style = SlackWaterType.Cell,
                                                    color = SlackWaterColors.Ink,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                    modifier = Modifier.weight(1f)
                                                )
                                                Spacer(Modifier.width(8.dp))
                                                Text(
                                                    text = if (app.bgCount > 0) {
                                                        "后台 ${app.bgCount} / ${app.totalCount}"
                                                    } else {
                                                        "${app.totalCount} 次"
                                                    },
                                                    style = SlackWaterType.Meta.copy(fontFeatureSettings = "tnum")
                                                )
                                            }
                                            Spacer(Modifier.height(5.dp))
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(4.dp)
                                                    .clip(RoundedCornerShape(2.dp))
                                                    .background(SlackWaterColors.Canvas)
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .fillMaxWidth(fraction)
                                                        .height(4.dp)
                                                        .clip(RoundedCornerShape(2.dp))
                                                        .background(barColor)
                                                )
                                            }
                                        }
                                        Spacer(Modifier.width(4.dp))
                                        Icon(
                                            imageVector = Icons.Rounded.ChevronRight,
                                            contentDescription = null,
                                            tint = SlackWaterColors.Tertiary,
                                            modifier = Modifier.size(15.dp)
                                        )
                                    }
                                    if (idx < topApps.lastIndex) {
                                        HorizontalDivider(
                                            modifier = Modifier.padding(start = 42.dp),
                                            thickness = SlackWaterSpacing.HairlineWidth,
                                            color = SlackWaterColors.Hairline
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Category distribution white card
            item(key = "categories") {
                Surface(
                    shape = RoundedCornerShape(SlackWaterRadii.Card),
                    color = SlackWaterColors.Surface,
                    border = BorderStroke(SlackWaterSpacing.HairlineWidth, SlackWaterColors.CardEdge),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(SlackWaterSpacing.CardPadding)) {
                        Text(text = "权限类别分布", style = SlackWaterType.CardTitle)
                        Spacer(Modifier.height(12.dp))

                        if (categoryStats.isEmpty()) {
                            Text(
                                text = "暂无权限分类数据",
                                style = SlackWaterType.Meta,
                                modifier = Modifier.padding(vertical = 6.dp)
                            )
                        } else {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                categoryStats.forEach { (cat, count) ->
                                    val pct = if (totalCount > 0) (count * 100 / totalCount) else 0
                                    val fraction = (count.toFloat() / maxCatCount.toFloat()).coerceIn(0.05f, 1f)

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = iconForCategory(cat),
                                            contentDescription = null,
                                            tint = SlackWaterColors.Secondary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(Modifier.width(10.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Text(text = cat, style = SlackWaterType.Cell, color = SlackWaterColors.Ink)
                                                Text(
                                                    text = "$count 次 · $pct%",
                                                    style = SlackWaterType.Meta.copy(fontFeatureSettings = "tnum")
                                                )
                                            }
                                            Spacer(Modifier.height(5.dp))
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(4.dp)
                                                    .clip(RoundedCornerShape(2.dp))
                                                    .background(SlackWaterColors.Canvas)
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .fillMaxWidth(fraction)
                                                        .height(4.dp)
                                                        .clip(RoundedCornerShape(2.dp))
                                                        .background(SlackWaterColors.Curve)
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

            // Export banner (Slack Water pale-blue banner style)
            item(key = "export") {
                Surface(
                    shape = RoundedCornerShape(SlackWaterRadii.Banner),
                    color = SlackWaterColors.BannerTint,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(SlackWaterSpacing.CardPadding)) {
                        Text(text = "导出审计日志", style = SlackWaterType.CardTitle)
                        Spacer(Modifier.height(3.dp))
                        Text(
                            text = "导出当前「$rangeLabel」的 $totalCount 条记录，支持分享或本地留档",
                            style = SlackWaterType.Meta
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
                                    PrivacyAuditExport.exportAndShareCsv(context, scopedEvents).onFailure {
                                        Toast.makeText(context, "导出失败: ${it.message}", Toast.LENGTH_SHORT).show()
                                    }
                                },
                                enabled = scopedEvents.isNotEmpty(),
                                shape = RoundedCornerShape(SlackWaterRadii.Button),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = SlackWaterColors.Blue,
                                    contentColor = Color.White
                                ),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("导出 CSV", style = SlackWaterType.Button)
                            }

                            OutlinedButton(
                                onClick = {
                                    if (scopedEvents.isEmpty()) {
                                        Toast.makeText(context, "当前范围没有可导出的记录", Toast.LENGTH_SHORT).show()
                                        return@OutlinedButton
                                    }
                                    PrivacyAuditExport.exportAndShareJson(context, scopedEvents).onFailure {
                                        Toast.makeText(context, "导出失败: ${it.message}", Toast.LENGTH_SHORT).show()
                                    }
                                },
                                enabled = scopedEvents.isNotEmpty(),
                                shape = RoundedCornerShape(SlackWaterRadii.Button),
                                border = BorderStroke(1.dp, SlackWaterColors.Blue),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    Icons.Rounded.Download,
                                    contentDescription = null,
                                    tint = SlackWaterColors.Blue,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text("导出 JSON", style = SlackWaterType.Button, color = SlackWaterColors.Blue)
                            }
                        }
                    }
                }
            }
        }
    }
}
