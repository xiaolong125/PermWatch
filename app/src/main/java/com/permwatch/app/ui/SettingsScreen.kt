package com.permwatch.app.ui

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.permwatch.app.BuildConfig
import com.permwatch.app.service.MonitorStatus
import com.permwatch.app.ui.theme.SlackWaterColors
import com.permwatch.app.ui.theme.SlackWaterRadii
import com.permwatch.app.ui.theme.SlackWaterSpacing
import com.permwatch.app.ui.theme.SlackWaterType

@Composable
fun SettingsScreen(
    monitorStatus: MonitorStatus,
    shizukuReady: Boolean,
    shizukuGranted: Boolean,
    totalSavedEvents: Int,
    onBack: (() -> Unit)?,
    onToggleIgnoreSystem: (Boolean) -> Unit,
    onToggleHideRejected: (Boolean) -> Unit,
    onToggleNotifyBgOnly: (Boolean) -> Unit,
    onToggleAutoStart: (Boolean) -> Unit,
    onRequestClearAll: () -> Unit
) {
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
                text = "设置",
                fontSize = 17.sp,
                fontWeight = FontWeight.SemiBold,
                color = SlackWaterColors.Ink,
                modifier = Modifier.align(Alignment.Center)
            )
        }
        HorizontalDivider(thickness = SlackWaterSpacing.HairlineWidth, color = SlackWaterColors.Hairline)

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(
                horizontal = SlackWaterSpacing.Margin,
                vertical = 14.dp
            ),
            verticalArrangement = Arrangement.spacedBy(SlackWaterSpacing.CardGap)
        ) {
            item(key = "section_filter") {
                SettingsSection(title = "监控与过滤") {
                    SettingsSwitchItem(
                        title = "过滤系统应用",
                        subtitle = "隐藏系统预装及组件应用调用，聚焦第三方应用",
                        checked = monitorStatus.ignoreSystemApps,
                        onCheckedChange = onToggleIgnoreSystem
                    )
                    HorizontalDivider(
                        modifier = Modifier.padding(start = 16.dp),
                        thickness = SlackWaterSpacing.HairlineWidth,
                        color = SlackWaterColors.Hairline
                    )
                    SettingsSwitchItem(
                        title = "隐藏已被系统拒绝的试探记录",
                        subtitle = "仅展示实际放行的敏感权限调用",
                        checked = monitorStatus.hideRejected,
                        onCheckedChange = onToggleHideRejected
                    )
                }
            }

            item(key = "section_notify_boot") {
                SettingsSection(title = "通知与启动") {
                    SettingsSwitchItem(
                        title = "仅后台调用时弹窗提醒",
                        subtitle = "前台正常使用相机、定位等仅记录，不弹窗打扰",
                        checked = monitorStatus.notifyBackgroundOnly,
                        onCheckedChange = onToggleNotifyBgOnly
                    )
                    HorizontalDivider(
                        modifier = Modifier.padding(start = 16.dp),
                        thickness = SlackWaterSpacing.HairlineWidth,
                        color = SlackWaterColors.Hairline
                    )
                    SettingsSwitchItem(
                        title = "开机及打开应用时自动启动监控",
                        subtitle = "Shizuku 就绪后自动开始守护（建议同步开启系统自启动）",
                        checked = monitorStatus.autoStartMonitor,
                        onCheckedChange = onToggleAutoStart
                    )
                }
            }

            item(key = "section_data") {
                SettingsSection(title = "数据与关于") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(enabled = totalSavedEvents > 0, onClick = onRequestClearAll)
                            .padding(horizontal = 16.dp, vertical = 13.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "清空监控记录",
                                style = SlackWaterType.Row,
                                fontWeight = FontWeight.Medium,
                                color = if (totalSavedEvents > 0) SlackWaterColors.NowRed else SlackWaterColors.Tertiary
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = if (totalSavedEvents > 0) {
                                    "当前已保存 $totalSavedEvents 条（每小时自动清理 14 天前日志）"
                                } else {
                                    "当前暂无监控记录"
                                },
                                style = SlackWaterType.Meta
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = null,
                            tint = if (totalSavedEvents > 0) SlackWaterColors.NowRed else SlackWaterColors.Tertiary,
                            modifier = Modifier.size(19.dp)
                        )
                    }

                    HorizontalDivider(
                        modifier = Modifier.padding(start = 16.dp),
                        thickness = SlackWaterSpacing.HairlineWidth,
                        color = SlackWaterColors.Hairline
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 13.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "PermWatch v${BuildConfig.VERSION_NAME}",
                                style = SlackWaterType.Row,
                                fontWeight = FontWeight.Medium
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = when {
                                    shizukuReady && shizukuGranted -> "Shizuku 已连接并授权"
                                    shizukuReady -> "Shizuku 已运行，尚未授权"
                                    else -> "Shizuku 未运行"
                                },
                                style = SlackWaterType.Meta
                            )
                        }
                        Text(
                            text = "Build ${BuildConfig.VERSION_CODE}",
                            style = SlackWaterType.Meta.copy(
                                color = SlackWaterColors.Tertiary,
                                fontFeatureSettings = "tnum"
                            )
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsSection(
    title: String,
    content: @Composable () -> Unit
) {
    Column {
        Text(
            text = title,
            style = SlackWaterType.Meta,
            fontWeight = FontWeight.Medium,
            color = SlackWaterColors.Secondary,
            modifier = Modifier.padding(start = 6.dp, bottom = 6.dp)
        )
        Surface(
            shape = RoundedCornerShape(SlackWaterRadii.Card),
            color = SlackWaterColors.Surface,
            border = BorderStroke(SlackWaterSpacing.HairlineWidth, SlackWaterColors.CardEdge),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.background(SlackWaterColors.Surface)) {
                content()
            }
        }
    }
}

@Composable
private fun SettingsSwitchItem(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = SlackWaterType.Row,
                fontWeight = FontWeight.Medium
            )
            Spacer(Modifier.height(2.dp))
            Text(text = subtitle, style = SlackWaterType.Meta)
        }
        Spacer(Modifier.width(12.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = SlackWaterColors.Blue,
                uncheckedThumbColor = Color.White,
                uncheckedTrackColor = SlackWaterColors.Hairline,
                uncheckedBorderColor = Color.Transparent
            )
        )
    }
}
