package com.permwatch.app.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material3.Scaffold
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

private val SettingsSurfaceBg = Color(0xFFF4F6FA)
private val SettingsCardBorder = Color(0xFFE6EAF2)
private val SettingsTextPrimary = Color(0xFF0F172A)
private val SettingsTextSecondary = Color(0xFF64748B)
private val SettingsTextMuted = Color(0xFF94A3B8)

@Composable
fun SettingsScreen(
    monitorStatus: MonitorStatus,
    shizukuReady: Boolean,
    shizukuGranted: Boolean,
    totalSavedEvents: Int,
    onBack: () -> Unit,
    onToggleIgnoreSystem: (Boolean) -> Unit,
    onToggleHideRejected: (Boolean) -> Unit,
    onToggleNotifyBgOnly: (Boolean) -> Unit,
    onToggleAutoStart: (Boolean) -> Unit,
    onRequestClearAll: () -> Unit
) {
    Scaffold(containerColor = SettingsSurfaceBg) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(bottom = innerPadding.calculateBottomPadding())
        ) {
            // Top bar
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
                        tint = SettingsTextPrimary
                    )
                }
                Spacer(Modifier.width(4.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "设置",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = SettingsTextPrimary
                    )
                    Text(
                        text = "监控过滤、通知与自启动偏好",
                        fontSize = 11.sp,
                        color = SettingsTextSecondary
                    )
                }
            }

            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item(key = "section_filter") {
                    SettingsSection(title = "监控与过滤") {
                        SettingsSwitchItem(
                            title = "过滤系统核心应用",
                            subtitle = "跳过未更新的系统核心组件调用，聚焦第三方与常见应用",
                            checked = monitorStatus.ignoreSystemApps,
                            onCheckedChange = onToggleIgnoreSystem
                        )
                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = 14.dp),
                            color = SettingsCardBorder
                        )
                        SettingsSwitchItem(
                            title = "隐藏已被系统拒绝的试探记录",
                            subtitle = "仅展示实际放行的敏感权限调用，减少无效干扰",
                            checked = monitorStatus.hideRejected,
                            onCheckedChange = onToggleHideRejected
                        )
                    }
                }

                item(key = "section_notify_boot") {
                    SettingsSection(title = "通知与自动启动") {
                        SettingsSwitchItem(
                            title = "仅后台调用时弹窗提醒",
                            subtitle = "前台正常使用相机、定位等仅记录到时间线，不弹窗打扰",
                            checked = monitorStatus.notifyBackgroundOnly,
                            onCheckedChange = onToggleNotifyBgOnly
                        )
                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = 14.dp),
                            color = SettingsCardBorder
                        )
                        SettingsSwitchItem(
                            title = "开机及打开应用时自动启动监控",
                            subtitle = "Shizuku 就绪后自动开启实时守护（建议同步开启系统自启动权限）",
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
                                .padding(horizontal = 14.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "清空监控记录",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = if (totalSavedEvents > 0) Color(0xFFDC2626) else SettingsTextMuted
                                )
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = if (totalSavedEvents > 0) {
                                        "当前已保存 $totalSavedEvents 条记录（系统每小时自动清理 14 天前日志）"
                                    } else {
                                        "当前暂无监控记录"
                                    },
                                    fontSize = 11.sp,
                                    color = SettingsTextSecondary
                                )
                            }
                            Spacer(Modifier.width(8.dp))
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = null,
                                tint = if (totalSavedEvents > 0) Color(0xFFDC2626) else SettingsTextMuted,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = 14.dp),
                            color = SettingsCardBorder
                        )

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 13.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "PermWatch v${BuildConfig.VERSION_NAME}",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = SettingsTextPrimary
                                )
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = when {
                                        shizukuReady && shizukuGranted -> "Shizuku 已连接并授权"
                                        shizukuReady -> "Shizuku 已运行，尚未授权"
                                        else -> "Shizuku 未运行"
                                    },
                                    fontSize = 11.sp,
                                    color = SettingsTextSecondary
                                )
                            }
                            Text(
                                text = "Build ${BuildConfig.VERSION_CODE}",
                                fontSize = 11.sp,
                                color = SettingsTextMuted
                            )
                        }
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
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = SettingsTextSecondary,
            modifier = Modifier.padding(start = 6.dp, bottom = 6.dp)
        )
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = Color.White,
            border = BorderStroke(1.dp, SettingsCardBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.background(Color.White)) {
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
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = SettingsTextPrimary
            )
            Spacer(Modifier.height(3.dp))
            Text(
                text = subtitle,
                fontSize = 11.sp,
                color = SettingsTextSecondary,
                lineHeight = 15.sp
            )
        }
        Spacer(Modifier.width(12.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = Color(0xFF0D9488),
                uncheckedThumbColor = Color.White,
                uncheckedTrackColor = Color(0xFFCBD5E1),
                uncheckedBorderColor = Color.Transparent
            )
        )
    }
}
