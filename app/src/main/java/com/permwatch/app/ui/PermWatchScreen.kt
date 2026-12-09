package com.permwatch.app.ui

import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.net.Uri
import android.provider.Settings
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Android
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Contacts
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Sensors
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Sms
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp
import androidx.compose.ui.unit.sp
import com.permwatch.app.data.AppPermSummary
import com.permwatch.app.data.PermEventEntity
import com.permwatch.app.model.AppOpRecommender
import com.permwatch.app.model.PermCategory
import com.permwatch.app.model.SensitiveOpInfo
import com.permwatch.app.model.SensitiveOps
import com.permwatch.app.service.MonitorStatus
import com.permwatch.app.shizuku.AppOpMode
import com.permwatch.app.shizuku.AppOpsController
import com.permwatch.app.shizuku.NetworkAppInfo
import com.permwatch.app.shizuku.NetworkPermissionManager
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt

private val SurfaceBg = Color(0xFFF4F6FA)
private val CardBorder = Color(0xFFE6EAF2)
private val TextPrimary = Color(0xFF0F172A)
private val TextSecondary = Color(0xFF64748B)
private val TextMuted = Color(0xFF94A3B8)

private data class CategoryStyle(
    val icon: ImageVector,
    val bg: Color,
    val fg: Color
)

private enum class MetricDetailType(val title: String) {
    TOTAL_CALLS("总调用记录"),
    BACKGROUND_CALLS("后台触发记录"),
    INVOLVED_APPS("涉及应用")
}

private fun styleForCategory(category: String): CategoryStyle = when (category) {
    PermCategory.CAMERA.label -> CategoryStyle(Icons.Rounded.CameraAlt, Color(0xFFF3E8FF), Color(0xFF7E22CE))
    PermCategory.MICROPHONE.label -> CategoryStyle(Icons.Rounded.Mic, Color(0xFFFEE2E2), Color(0xFFDC2626))
    PermCategory.LOCATION.label -> CategoryStyle(Icons.Rounded.LocationOn, Color(0xFFDBEAFE), Color(0xFF1D4ED8))
    PermCategory.CLIPBOARD.label -> CategoryStyle(Icons.Rounded.ContentPaste, Color(0xFFFFEDD5), Color(0xFFC2410C))
    PermCategory.CONTACTS.label -> CategoryStyle(Icons.Rounded.Contacts, Color(0xFFCCFBF1), Color(0xFF0F766E))
    PermCategory.SMS.label -> CategoryStyle(Icons.Rounded.Sms, Color(0xFFFEF3C7), Color(0xFFB45309))
    PermCategory.CALL_PHONE.label -> CategoryStyle(Icons.Rounded.Call, Color(0xFFDCFCE7), Color(0xFF15803D))
    PermCategory.STORAGE.label -> CategoryStyle(Icons.Rounded.Folder, Color(0xFFE0E7FF), Color(0xFF4338CA))
    PermCategory.SENSORS.label -> CategoryStyle(Icons.Rounded.Sensors, Color(0xFFFCE7F3), Color(0xFFBE185D))
    else -> CategoryStyle(Icons.Rounded.Security, Color(0xFFF1F5F9), Color(0xFF475569))
}

@Composable
fun PermWatchScreen(
    monitorStatus: MonitorStatus,
    shizukuReady: Boolean,
    shizukuGranted: Boolean,
    notifGranted: Boolean,
    events: List<PermEventEntity>,
    summaries: List<AppPermSummary>,
    onRequestShizuku: () -> Unit,
    onRequestNotification: () -> Unit,
    onToggleMonitor: () -> Unit,
    onToggleIgnoreSystem: (Boolean) -> Unit,
    onToggleHideRejected: (Boolean) -> Unit,
    onToggleNotifyBgOnly: (Boolean) -> Unit,
    onToggleAutoStart: (Boolean) -> Unit,
    onClearAll: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var selectedCategory by remember { mutableStateOf<String?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    var showClearDialog by remember { mutableStateOf(false) }
    var showAuditScreen by remember { mutableStateOf(false) }
    var showSettingsScreen by remember { mutableStateOf(false) }
    var detailPackage by remember { mutableStateOf<AppPermSummary?>(null) }
    var activeMetricDetail by remember { mutableStateOf<MetricDetailType?>(null) }
    var inspectingEvent by remember { mutableStateOf<PermEventEntity?>(null) }
    var inspectingEventMode by remember { mutableStateOf<String?>(null) }
    var inspectingEventLoading by remember { mutableStateOf(false) }

    val shizukuAvailable = shizukuReady && shizukuGranted

    val timelineListState = rememberLazyListState()
    val appListState = rememberLazyListState()
    val networkListState = rememberLazyListState()
    val pagerState = rememberPagerState(initialPage = selectedTab, pageCount = { 3 })
    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current

    var networkApps by remember { mutableStateOf<List<NetworkAppInfo>>(emptyList()) }
    var pendingRestorePackages by remember { mutableStateOf<List<String>>(emptyList()) }
    var restoringRules by remember { mutableStateOf(false) }
    var networkLoading by remember { mutableStateOf(false) }
    var networkQuery by remember { mutableStateOf("") }
    var networkOnlyBlocked by remember { mutableStateOf(false) }
    var networkShowSystem by remember { mutableStateOf(false) }
    var togglingPackages by remember { mutableStateOf<Set<String>>(emptySet()) }
    var selectedNetworkApp by remember { mutableStateOf<NetworkAppInfo?>(null) }

    fun refreshNetworkApps() {
        if (networkLoading) return
        coroutineScope.launch {
            networkLoading = true
            val snapshot = NetworkPermissionManager.loadInternetApps(
                context = context,
                shizukuAvailable = shizukuReady && shizukuGranted
            )
            networkApps = snapshot.apps
            pendingRestorePackages = snapshot.pendingRestorePackages
            networkLoading = false
            if (snapshot.errorMsg != null && shizukuReady && shizukuGranted) {
                Toast.makeText(context, "读取联网状态失败: ${snapshot.errorMsg}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    fun restoreSavedNetworkRules() {
        val targets = pendingRestorePackages
        if (targets.isEmpty() || restoringRules) return
        restoringRules = true
        coroutineScope.launch {
            val res = NetworkPermissionManager.restoreBlockedPackages(targets)
            restoringRules = false
            res.onSuccess { (ok, fail) ->
                val msg = if (fail == 0) {
                    "已恢复 $ok 个应用的禁网规则"
                } else {
                    "已恢复 $ok 个，$fail 个失败"
                }
                Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                refreshNetworkApps()
            }.onFailure { e ->
                Toast.makeText(context, "恢复失败: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    fun toggleAppNetwork(app: NetworkAppInfo, enableNetwork: Boolean) {
        if (!shizukuReady || !shizukuGranted) {
            Toast.makeText(context, "需要 Shizuku 授权才能直接开关联网权限，可点击「跳转设置页面」手动调整", Toast.LENGTH_SHORT).show()
            return
        }
        if (app.packageName in togglingPackages) return
        togglingPackages = togglingPackages + app.packageName
        coroutineScope.launch {
            val result = NetworkPermissionManager.setAppNetworking(context, app.packageName, enableNetwork)
            togglingPackages = togglingPackages - app.packageName
            result.onSuccess {
                networkApps = networkApps.map {
                    if (it.packageName == app.packageName) {
                        it.copy(isNetworkBlocked = !enableNetwork, isSavedBlocked = !enableNetwork)
                    } else {
                        it
                    }
                }
                pendingRestorePackages = pendingRestorePackages.filterNot { it == app.packageName }
                Toast.makeText(
                    context,
                    if (enableNetwork) "已恢复「${app.appName}」联网权限" else "已关闭「${app.appName}」联网权限",
                    Toast.LENGTH_SHORT
                ).show()
            }.onFailure { e ->
                Toast.makeText(context, "操作失败: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    LaunchedEffect(selectedTab) {
        if (pagerState.currentPage != selectedTab) {
            pagerState.scrollToPage(selectedTab)
        }
        if (selectedTab == 2 && networkApps.isEmpty()) {
            refreshNetworkApps()
        }
    }

    LaunchedEffect(shizukuReady, shizukuGranted) {
        if (selectedTab == 2 && shizukuReady && shizukuGranted) {
            refreshNetworkApps()
        }
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    val windowInfo = LocalWindowInfo.current
    var wasWindowFocused by remember { mutableStateOf(windowInfo.isWindowFocused) }
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME && selectedTab == 2) {
                refreshNetworkApps()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }
    LaunchedEffect(windowInfo.isWindowFocused) {
        val focused = windowInfo.isWindowFocused
        if (focused && !wasWindowFocused && selectedTab == 2) {
            refreshNetworkApps()
        }
        wasWindowFocused = focused
    }

    val filteredNetworkApps = remember(networkApps, networkQuery, networkOnlyBlocked, networkShowSystem) {
        val q = networkQuery.trim()
        networkApps.filter { app ->
            val sysOk = networkShowSystem || !app.isSystemApp || app.isNetworkBlocked
            val blockedOk = !networkOnlyBlocked || app.isNetworkBlocked
            val queryOk = q.isEmpty() ||
                app.appName.contains(q, ignoreCase = true) ||
                app.packageName.contains(q, ignoreCase = true)
            sysOk && blockedOk && queryOk
        }
    }
    val blockedNetworkCount = remember(networkApps) { networkApps.count { it.isNetworkBlocked } }

    var topBarFullHeightPx by remember { mutableIntStateOf(0) }
    var heroBodyFullHeightPx by remember { mutableIntStateOf(0) }
    var collapseOffsetPx by remember { mutableFloatStateOf(0f) }
    var snapJob by remember { mutableStateOf<Job?>(null) }

    fun currentMaxCollapsePx(): Float = (topBarFullHeightPx + heroBodyFullHeightPx).toFloat()

    val maxCollapsePx = currentMaxCollapsePx()
    val collapseProgress = if (maxCollapsePx > 1f) {
        (collapseOffsetPx / maxCollapsePx).coerceIn(0f, 1f)
    } else {
        0f
    }

    fun consumeCollapseDelta(deltaY: Float): Float {
        val maxPx = currentMaxCollapsePx()
        if (maxPx <= 1f) return 0f
        snapJob?.cancel()
        val old = collapseOffsetPx.coerceIn(0f, maxPx)
        val next = (old - deltaY).coerceIn(0f, maxPx)
        collapseOffsetPx = next
        return old - next
    }

    fun animateCollapseTo(target: Float) {
        val maxPx = currentMaxCollapsePx()
        if (maxPx <= 1f) return
        val clamped = target.coerceIn(0f, maxPx)
        snapJob?.cancel()
        val start = collapseOffsetPx.coerceIn(0f, maxPx)
        if (abs(start - clamped) < 0.5f) {
            collapseOffsetPx = clamped
            return
        }
        snapJob = coroutineScope.launch {
            animate(
                initialValue = start,
                targetValue = clamped,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioNoBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            ) { value, _ ->
                collapseOffsetPx = value
            }
        }
    }

    fun snapHeader(velocityY: Float = 0f) {
        val maxPx = currentMaxCollapsePx()
        if (maxPx <= 1f) return
        val target = when {
            velocityY < -400f -> maxPx
            velocityY > 400f -> 0f
            collapseOffsetPx > maxPx * 0.35f -> maxPx
            else -> 0f
        }
        animateCollapseTo(target)
    }

    val headerDragState = rememberDraggableState { delta ->
        consumeCollapseDelta(delta)
    }

    val nestedScrollConnection = remember {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                val maxPx = currentMaxCollapsePx()
                if (available.y < 0f && maxPx > 1f && collapseOffsetPx < maxPx) {
                    val consumedY = consumeCollapseDelta(available.y)
                    return Offset(0f, consumedY)
                }
                return Offset.Zero
            }

            override fun onPostScroll(
                consumed: Offset,
                available: Offset,
                source: NestedScrollSource
            ): Offset {
                val maxPx = currentMaxCollapsePx()
                if (available.y > 0f && maxPx > 1f && collapseOffsetPx > 0f) {
                    val consumedY = consumeCollapseDelta(available.y)
                    return Offset(0f, consumedY)
                }
                return Offset.Zero
            }

            override suspend fun onPreFling(available: Velocity): Velocity {
                val maxPx = currentMaxCollapsePx()
                if (maxPx > 1f && collapseOffsetPx > 0f && collapseOffsetPx < maxPx) {
                    snapHeader(available.y)
                }
                return Velocity.Zero
            }

            override suspend fun onPostFling(consumed: Velocity, available: Velocity): Velocity {
                val maxPx = currentMaxCollapsePx()
                if (maxPx > 1f) {
                    if (collapseOffsetPx > 0f && collapseOffsetPx < maxPx) {
                        snapHeader(available.y)
                    } else if (available.y > 300f && collapseOffsetPx > 0f) {
                        animateCollapseTo(0f)
                    }
                }
                return Velocity.Zero
            }
        }
    }

    val visibleEvents = remember(events, monitorStatus.hideRejected) {
        if (monitorStatus.hideRejected) events.filter { !it.isRejected } else events
    }

    val currentDetail = detailPackage
    if (currentDetail != null) {
        val appEvents = remember(visibleEvents, currentDetail.packageName) {
            visibleEvents.filter { it.packageName == currentDetail.packageName }
        }
        BackHandler { detailPackage = null }
        AppDetailScreen(
            summary = currentDetail,
            events = appEvents,
            shizukuEnabled = shizukuAvailable,
            onBack = { detailPackage = null }
        )
        return
    }

    val visibleSummaries = remember(visibleEvents) {
        visibleEvents
            .groupBy { it.packageName }
            .map { (pkg, list) ->
                AppPermSummary(
                    packageName = pkg,
                    appName = list.first().appName,
                    totalCount = list.size,
                    latestTime = list.maxOf { it.accessTime }
                )
            }
            .sortedByDescending { it.latestTime }
    }

    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            title = { Text("清空监控记录", fontWeight = FontWeight.SemiBold) },
            text = { Text("确定要清空当前已保存的 ${events.size} 条敏感权限调用记录吗？") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showClearDialog = false
                        onClearAll()
                    }
                ) {
                    Text("清空", color = Color(0xFFDC2626), fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearDialog = false }) {
                    Text("取消")
                }
            }
        )
    }

    if (showSettingsScreen) {
        BackHandler { showSettingsScreen = false }
        SettingsScreen(
            monitorStatus = monitorStatus,
            shizukuReady = shizukuReady,
            shizukuGranted = shizukuGranted,
            totalSavedEvents = events.size,
            onBack = { showSettingsScreen = false },
            onToggleIgnoreSystem = onToggleIgnoreSystem,
            onToggleHideRejected = onToggleHideRejected,
            onToggleNotifyBgOnly = onToggleNotifyBgOnly,
            onToggleAutoStart = onToggleAutoStart,
            onRequestClearAll = { showClearDialog = true }
        )
        return
    }

    if (showAuditScreen) {
        BackHandler { showAuditScreen = false }
        PrivacyAuditScreen(
            events = visibleEvents,
            onBack = { showAuditScreen = false },
            onSelectApp = { detailPackage = it }
        )
        return
    }

    val currentMetricDetail = activeMetricDetail
    if (currentMetricDetail != null) {
        BackHandler { activeMetricDetail = null }
        MetricDetailScreen(
            type = currentMetricDetail,
            events = visibleEvents,
            summaries = visibleSummaries,
            shizukuEnabled = shizukuAvailable,
            onBack = { activeMetricDetail = null },
            onSelectApp = { detailPackage = it }
        )
        return
    }

    val bgCount = remember(visibleEvents) {
        visibleEvents.count { it.procState.startsWith("后台") }
    }

    val filteredEvents = remember(visibleEvents, selectedCategory, searchQuery) {
        visibleEvents.filter { ev ->
            val catOk = selectedCategory == null || ev.category == selectedCategory
            val q = searchQuery.trim()
            val queryOk = q.isEmpty() ||
                ev.appName.contains(q, ignoreCase = true) ||
                ev.packageName.contains(q, ignoreCase = true) ||
                ev.opLabel.contains(q, ignoreCase = true)
            catOk && queryOk
        }
    }

    val isCurrentListEmpty = when (selectedTab) {
        0 -> filteredEvents.isEmpty()
        1 -> visibleSummaries.isEmpty()
        else -> !networkLoading && filteredNetworkApps.isEmpty()
    }
    LaunchedEffect(isCurrentListEmpty) {
        if (isCurrentListEmpty && collapseOffsetPx > 0f) {
            animateCollapseTo(0f)
        }
    }

    val targetEvent = inspectingEvent
    LaunchedEffect(targetEvent?.id, shizukuAvailable) {
        if (targetEvent != null && shizukuAvailable) {
            val fresh = AppOpsController.getPackageOps(targetEvent.packageName)
                .getOrNull()?.get(targetEvent.opName)
            inspectingEventMode = fresh ?: "default"
            inspectingEventLoading = false
        } else {
            inspectingEventMode = null
            inspectingEventLoading = false
        }
    }

    fun openEventOpDialog(item: PermEventEntity) {
        if (!shizukuAvailable) {
            inspectingEventMode = null
            inspectingEventLoading = false
            inspectingEvent = item
            return
        }
        val cachedOps = AppOpsController.getCachedOps(item.packageName)
        if (cachedOps != null) {
            inspectingEventMode = cachedOps[item.opName] ?: "default"
            inspectingEventLoading = false
            inspectingEvent = item
        } else {
            coroutineScope.launch {
                val fetched = withTimeoutOrNull(300L) {
                    AppOpsController.getPackageOps(item.packageName).getOrNull()
                }
                inspectingEventMode = if (fetched != null) fetched[item.opName] ?: "default" else null
                inspectingEventLoading = fetched == null
                inspectingEvent = item
            }
        }
    }

    if (targetEvent != null) {
        AppOpModeDialog(
            appName = targetEvent.appName,
            packageName = targetEvent.packageName,
            opName = targetEvent.opName,
            opLabel = targetEvent.opLabel,
            currentModeRaw = inspectingEventMode,
            isLoadingMode = inspectingEventLoading,
            shizukuEnabled = shizukuAvailable,
            onDismiss = { inspectingEvent = null },
            onSelectMode = { mode ->
                val ev = targetEvent
                inspectingEvent = null
                coroutineScope.launch {
                    val res = AppOpsController.setPackageOpMode(ev.packageName, ev.opName, mode)
                    res.onSuccess { outcome ->
                        val actualLabel = AppOpMode.fromRaw(outcome.actualModeRaw).label
                        val msg = when {
                            !outcome.applied ->
                                "系统不支持将「${ev.opLabel}」设为「${mode.label}」，当前仍为「$actualLabel」，可改用静默拦截或前往系统设置"
                            mode == AppOpMode.DEFAULT ->
                                "已恢复「${ev.opLabel}」为系统默认（当前生效：$actualLabel）"
                            else ->
                                "已将「${ev.appName}」的「${ev.opLabel}」设为：${mode.label}"
                        }
                        Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
                    }.onFailure { e ->
                        Toast.makeText(context, "设置失败: ${e.message}", Toast.LENGTH_SHORT).show()
                    }
                }
            },
            onOpenSystemSettings = {
                val pkg = targetEvent.packageName
                inspectingEvent = null
                openAppPermissionSettings(context, pkg)
            }
        )
    }

    val actionNetworkApp = selectedNetworkApp
    if (actionNetworkApp != null) {
        val latestApp = networkApps.find { it.packageName == actionNetworkApp.packageName } ?: actionNetworkApp
        AlertDialog(
            onDismissRequest = { selectedNetworkApp = null },
            title = {
                Text(
                    text = latestApp.appName,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = latestApp.packageName,
                        fontSize = 12.sp,
                        color = TextMuted
                    )
                    Text(
                        text = if (latestApp.isNetworkBlocked) {
                            "当前状态：已禁止联网（Wi-Fi 与移动数据均已拦截）"
                        } else {
                            "当前状态：允许联网"
                        },
                        fontSize = 13.sp,
                        color = if (latestApp.isNetworkBlocked) Color(0xFFDC2626) else Color(0xFF047857),
                        fontWeight = FontWeight.Medium
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        selectedNetworkApp = null
                        toggleAppNetwork(latestApp, enableNetwork = latestApp.isNetworkBlocked)
                    }
                ) {
                    Text(
                        text = if (latestApp.isNetworkBlocked) "恢复联网权限" else "关闭联网权限",
                        color = if (latestApp.isNetworkBlocked) Color(0xFF047857) else Color(0xFFDC2626),
                        fontWeight = FontWeight.SemiBold
                    )
                }
            },
            dismissButton = {
                Row {
                    TextButton(
                        onClick = {
                            selectedNetworkApp = null
                            openAppPermissionSettings(context, latestApp.packageName)
                        }
                    ) {
                        Text("跳转权限设置", color = Color(0xFF1E3A8A), fontWeight = FontWeight.Medium)
                    }
                    TextButton(onClick = { selectedNetworkApp = null }) {
                        Text("取消", color = TextSecondary)
                    }
                }
            }
        )
    }

    val collapsedTopGap = lerp(0.dp, 8.dp, collapseProgress)

    Scaffold(
        containerColor = SurfaceBg
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(bottom = innerPadding.calculateBottomPadding())
                .nestedScroll(nestedScrollConnection)
        ) {
            // Draggable top chrome: users can swipe up/down directly on the header, card, or tabs
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .draggable(
                        orientation = Orientation.Vertical,
                        state = headerDragState,
                        onDragStopped = { velocity -> snapHeader(velocity) }
                    )
            ) {
                // Minimal modern header (collapses smoothly 1:1 with finger)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .collapsibleHeight(
                            progress = { collapseProgress },
                            onFullHeight = { if (topBarFullHeightPx != it) topBarFullHeightPx = it }
                        )
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(0xFF1E3A8A)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Shield,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "PermWatch",
                                fontSize = 19.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                            Text(
                                text = "敏感权限实时守护",
                                fontSize = 11.sp,
                                color = TextSecondary
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Surface(
                            shape = CircleShape,
                            color = Color.White,
                            border = BorderStroke(1.dp, CardBorder),
                            modifier = Modifier.size(38.dp)
                        ) {
                            IconButton(onClick = { showAuditScreen = true }) {
                                Icon(
                                    imageVector = Icons.Rounded.BarChart,
                                    contentDescription = "隐私审计与统计",
                                    tint = Color(0xFF1E3A8A),
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }

                        Surface(
                            shape = CircleShape,
                            color = Color.White,
                            border = BorderStroke(1.dp, CardBorder),
                            modifier = Modifier.size(38.dp)
                        ) {
                            IconButton(onClick = { showSettingsScreen = true }) {
                                Icon(
                                    imageVector = Icons.Rounded.Settings,
                                    contentDescription = "设置",
                                    tint = TextSecondary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }

                if (collapsedTopGap > 0.dp) {
                    Spacer(Modifier.height(collapsedTopGap))
                }

                // Hero status dashboard (collapses smoothly to compact summary bar)
                HeroMonitorCard(
                    monitorStatus = monitorStatus,
                    shizukuReady = shizukuReady,
                    shizukuGranted = shizukuGranted,
                    totalCount = visibleEvents.size,
                    bgCount = bgCount,
                    appCount = visibleSummaries.size,
                    collapseProgress = collapseProgress,
                    onBodyFullHeight = { if (heroBodyFullHeightPx != it) heroBodyFullHeightPx = it },
                    onToggleCollapse = {
                        val target = if (collapseProgress > 0.5f) 0f else maxCollapsePx
                        animateCollapseTo(target)
                    },
                    onMetricClick = { activeMetricDetail = it },
                    onToggleMonitor = onToggleMonitor
                )

                // Actionable warning banner if permissions are missing
                if (!shizukuReady || !shizukuGranted || !notifGranted) {
                    SetupBanner(
                        shizukuReady = shizukuReady,
                        shizukuGranted = shizukuGranted,
                        notifGranted = notifGranted,
                        onRequestShizuku = onRequestShizuku,
                        onRequestNotification = onRequestNotification
                    )
                }

                // Pill segmented switcher
                SegmentedTabBar(
                    selectedTab = selectedTab,
                    timelineCount = filteredEvents.size,
                    appCount = visibleSummaries.size,
                    blockedNetCount = blockedNetworkCount,
                    collapseProgress = collapseProgress,
                    onSelect = { selectedTab = it }
                )
            }

            HorizontalPager(
                state = pagerState,
                beyondViewportPageCount = 2,
                userScrollEnabled = false,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) { page ->
                when (page) {
                    0 -> Column(modifier = Modifier.fillMaxSize()) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .draggable(
                                    orientation = Orientation.Vertical,
                                    state = headerDragState,
                                    onDragStopped = { velocity -> snapHeader(velocity) }
                                )
                        ) {
                            // Compact pill search bar
                            SearchBarField(
                                query = searchQuery,
                                onQueryChange = { searchQuery = it }
                            )

                            // Category filter pills
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState())
                                    .padding(horizontal = 16.dp, vertical = 4.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                CategoryPill(
                                    label = "全部",
                                    icon = null,
                                    selected = selectedCategory == null,
                                    onClick = { selectedCategory = null }
                                )
                                PermCategory.entries.forEach { cat ->
                                    val style = styleForCategory(cat.label)
                                    CategoryPill(
                                        label = cat.label,
                                        icon = style.icon,
                                        selected = selectedCategory == cat.label,
                                        onClick = {
                                            selectedCategory = if (selectedCategory == cat.label) null else cat.label
                                        }
                                    )
                                }
                            }

                            Spacer(Modifier.height(4.dp))

                            if (pendingRestorePackages.isNotEmpty()) {
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 4.dp),
                                    shape = RoundedCornerShape(14.dp),
                                    color = Color(0xFFFFFBEB),
                                    border = BorderStroke(1.dp, Color(0xFFFDE68A))
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 12.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "有 ${pendingRestorePackages.size} 个禁网规则未生效",
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = Color(0xFF92400E)
                                            )
                                            Text(
                                                text = "设备重启后系统防火墙链会重置，可一键恢复",
                                                fontSize = 11.sp,
                                                color = Color(0xFFB45309)
                                            )
                                        }
                                        TextButton(
                                            onClick = { restoreSavedNetworkRules() },
                                            enabled = !restoringRules
                                        ) {
                                            Text(
                                                text = if (restoringRules) "恢复中…" else "一键恢复",
                                                color = Color(0xFFB45309),
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 12.sp
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        if (filteredEvents.isEmpty()) {
                            EmptyStateCard(
                                title = if (monitorStatus.isRunning) "实时监听中" else "尚未开始监控",
                                subtitle = if (monitorStatus.isRunning) {
                                    "当其他应用调用敏感权限时，这里和通知栏都会立刻显示"
                                } else {
                                    "点击上方「开始监控」，实时捕获后台与前台敏感权限调用"
                                }
                            )
                        } else {
                            LazyColumn(
                                state = timelineListState,
                                modifier = Modifier.weight(1f),
                                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                items(filteredEvents, key = { it.id }) { item ->
                                    TimelineEventCard(
                                        event = item,
                                        onClick = { openEventOpDialog(item) }
                                    )
                                }
                            }
                        }
                    }

                    1 -> Column(modifier = Modifier.fillMaxSize()) {
                        if (visibleSummaries.isEmpty()) {
                            EmptyStateCard(
                                title = "暂无应用记录",
                                subtitle = "开始监控后，这里会按应用汇总敏感权限调用频次"
                            )
                        } else {
                            LazyColumn(
                                state = appListState,
                                modifier = Modifier.weight(1f),
                                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                items(visibleSummaries, key = { it.packageName }) { summary ->
                                    AppSummaryCard(
                                        summary = summary,
                                        onClick = {
                                            detailPackage = summary
                                        }
                                    )
                                }
                            }
                        }
                    }

                    else -> Column(modifier = Modifier.fillMaxSize()) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .draggable(
                                    orientation = Orientation.Vertical,
                                    state = headerDragState,
                                    onDragStopped = { velocity -> snapHeader(velocity) }
                                )
                        ) {
                            SearchBarField(
                                query = networkQuery,
                                onQueryChange = { networkQuery = it },
                                placeholder = "搜索拥有联网权限的应用名或包名…"
                            )

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState())
                                    .padding(horizontal = 16.dp, vertical = 4.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                CategoryPill(
                                    label = "全部 (${networkApps.count { networkShowSystem || !it.isSystemApp || it.isNetworkBlocked }})",
                                    icon = null,
                                    selected = !networkOnlyBlocked,
                                    onClick = { networkOnlyBlocked = false }
                                )
                                CategoryPill(
                                    label = "已禁网 ($blockedNetworkCount)",
                                    icon = null,
                                    selected = networkOnlyBlocked,
                                    onClick = { networkOnlyBlocked = !networkOnlyBlocked }
                                )
                                CategoryPill(
                                    label = if (networkShowSystem) "含系统应用" else "仅用户应用",
                                    icon = null,
                                    selected = networkShowSystem,
                                    onClick = { networkShowSystem = !networkShowSystem }
                                )
                                CategoryPill(
                                    label = "刷新",
                                    icon = Icons.Rounded.Refresh,
                                    selected = false,
                                    onClick = { refreshNetworkApps() }
                                )
                            }

                            Spacer(Modifier.height(4.dp))

                            if (pendingRestorePackages.isNotEmpty()) {
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 4.dp),
                                    shape = RoundedCornerShape(14.dp),
                                    color = Color(0xFFFFFBEB),
                                    border = BorderStroke(1.dp, Color(0xFFFDE68A))
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 12.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "有 ${pendingRestorePackages.size} 个禁网规则未生效",
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = Color(0xFF92400E)
                                            )
                                            Text(
                                                text = "设备重启后系统防火墙链会重置，可一键恢复",
                                                fontSize = 11.sp,
                                                color = Color(0xFFB45309)
                                            )
                                        }
                                        TextButton(
                                            onClick = { restoreSavedNetworkRules() },
                                            enabled = !restoringRules
                                        ) {
                                            Text(
                                                text = if (restoringRules) "恢复中…" else "一键恢复",
                                                color = Color(0xFFB45309),
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 12.sp
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        if (networkLoading && networkApps.isEmpty()) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth(),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    CircularProgressIndicator(
                                        color = Color(0xFF1E3A8A),
                                        strokeWidth = 3.dp,
                                        modifier = Modifier.size(32.dp)
                                    )
                                    Spacer(Modifier.height(10.dp))
                                    Text("正在扫描已安装联网应用…", fontSize = 13.sp, color = TextSecondary)
                                }
                            }
                        } else if (filteredNetworkApps.isEmpty()) {
                            EmptyStateCard(
                                title = if (networkOnlyBlocked) "暂无已禁网应用" else "未找到匹配应用",
                                subtitle = if (networkOnlyBlocked) {
                                    "点击应用右侧开关或应用卡片即可关闭其联网权限"
                                } else {
                                    "尝试修改搜索关键词或开启「含系统应用」"
                                }
                            )
                        } else {
                            LazyColumn(
                                state = networkListState,
                                modifier = Modifier.weight(1f),
                                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                items(filteredNetworkApps, key = { it.packageName }) { app ->
                                    NetworkAppCard(
                                        app = app,
                                        isBusy = app.packageName in togglingPackages,
                                        shizukuEnabled = shizukuReady && shizukuGranted,
                                        onToggleNetwork = { enable -> toggleAppNetwork(app, enable) },
                                        onClick = { selectedNetworkApp = app }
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

private fun Modifier.collapsibleHeight(
    progress: () -> Float,
    onFullHeight: (Int) -> Unit
): Modifier = this
    .clipToBounds()
    .layout { measurable, constraints ->
        val placeable = measurable.measure(constraints)
        onFullHeight(placeable.height)
        val p = progress().coerceIn(0f, 1f)
        val visibleHeight = (placeable.height * (1f - p)).roundToInt()
        layout(placeable.width, visibleHeight) {
            placeable.placeRelativeWithLayer(0, 0) {
                alpha = (1f - p * 1.35f).coerceIn(0f, 1f)
            }
        }
    }

@Composable
private fun HeroMonitorCard(
    monitorStatus: MonitorStatus,
    shizukuReady: Boolean,
    shizukuGranted: Boolean,
    totalCount: Int,
    bgCount: Int,
    appCount: Int,
    collapseProgress: Float,
    onBodyFullHeight: (Int) -> Unit,
    onToggleCollapse: () -> Unit,
    onMetricClick: (MetricDetailType) -> Unit,
    onToggleMonitor: () -> Unit
) {
    val isActive = monitorStatus.isRunning
    val isMostlyCollapsed = collapseProgress > 0.5f
    val gradient = if (isActive) {
        Brush.linearGradient(listOf(Color(0xFF065F46), Color(0xFF0D9488)))
    } else {
        Brush.linearGradient(listOf(Color(0xFF1E293B), Color(0xFF334155)))
    }

    val pulseAlpha = if (isActive) {
        val transition = rememberInfiniteTransition(label = "pulse")
        transition.animateFloat(
            initialValue = 0.35f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(900),
                repeatMode = RepeatMode.Reverse
            ),
            label = "alpha"
        ).value
    } else {
        0.5f
    }

    val cornerRadius = lerp(22.dp, 16.dp, collapseProgress)
    val verticalPadding = lerp(18.dp, 10.dp, collapseProgress)
    val horizontalPadding = lerp(18.dp, 14.dp, collapseProgress)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clip(RoundedCornerShape(cornerRadius))
            .background(gradient)
            .clickable(onClick = onToggleCollapse)
            .padding(horizontal = horizontalPadding, vertical = verticalPadding)
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(lerp(9.dp, 8.dp, collapseProgress))
                                .alpha(pulseAlpha)
                                .clip(CircleShape)
                                .background(if (isActive) Color(0xFF6EE7B7) else Color(0xFF94A3B8))
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = when {
                                isActive && monitorStatus.isShizukuBound -> "实时监控运行中"
                                isActive -> "正在连接 Shizuku…"
                                else -> "监控已暂停"
                            },
                            color = Color.White,
                            fontSize = (17f - 3f * collapseProgress).sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.Rounded.KeyboardArrowUp,
                            contentDescription = if (isMostlyCollapsed) "展开详情" else "收起详情",
                            tint = Color.White.copy(alpha = 0.75f),
                            modifier = Modifier
                                .size(18.dp)
                                .graphicsLayer { rotationZ = 180f * collapseProgress }
                        )
                    }
                    Spacer(Modifier.height(lerp(4.dp, 2.dp, collapseProgress)))
                    if (isMostlyCollapsed) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "总调用 $totalCount",
                                color = Color.White.copy(alpha = 0.85f),
                                fontSize = 11.sp,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .clickable { onMetricClick(MetricDetailType.TOTAL_CALLS) }
                                    .padding(vertical = 1.dp)
                            )
                            Text(
                                text = "后台 $bgCount",
                                color = if (bgCount > 0) Color(0xFFFDE68A) else Color.White.copy(alpha = 0.85f),
                                fontSize = 11.sp,
                                fontWeight = if (bgCount > 0) FontWeight.SemiBold else FontWeight.Normal,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .clickable { onMetricClick(MetricDetailType.BACKGROUND_CALLS) }
                                    .padding(vertical = 1.dp)
                            )
                            Text(
                                text = "应用 $appCount",
                                color = Color.White.copy(alpha = 0.85f),
                                fontSize = 11.sp,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .clickable { onMetricClick(MetricDetailType.INVOLVED_APPS) }
                                    .padding(vertical = 1.dp)
                            )
                        }
                    } else {
                        Text(
                            text = monitorStatus.lastError ?: when {
                                !shizukuReady -> "请先打开 Shizuku 并启动服务"
                                !shizukuGranted -> "需要授予 Shizuku 权限"
                                isActive && monitorStatus.notifyBackgroundOnly -> "仅后台敏感调用弹窗提醒，前台正常使用仅记录"
                                isActive -> "新触发的敏感权限将实时推送通知"
                                else -> "Shizuku 已就绪，点击右侧启动"
                            },
                            color = Color.White.copy(alpha = 0.8f),
                            fontSize = 12.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(Modifier.width(10.dp))

                Button(
                    onClick = onToggleMonitor,
                    enabled = shizukuReady && shizukuGranted,
                    shape = RoundedCornerShape(lerp(14.dp, 11.dp, collapseProgress)),
                    contentPadding = PaddingValues(
                        horizontal = lerp(14.dp, 10.dp, collapseProgress),
                        vertical = lerp(10.dp, 6.dp, collapseProgress)
                    ),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isActive) Color.White.copy(alpha = 0.2f) else Color.White,
                        contentColor = if (isActive) Color.White else Color(0xFF0F172A),
                        disabledContainerColor = Color.White.copy(alpha = 0.25f),
                        disabledContentColor = Color.White.copy(alpha = 0.6f)
                    )
                ) {
                    Icon(
                        imageVector = if (isActive) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(lerp(18.dp, 15.dp, collapseProgress))
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = if (isActive) "停止" else "开始",
                        fontWeight = FontWeight.SemiBold,
                        fontSize = (13f - 1f * collapseProgress).sp
                    )
                }
            }

            Column(
                modifier = Modifier.collapsibleHeight(
                    progress = { collapseProgress },
                    onFullHeight = onBodyFullHeight
                )
            ) {
                Spacer(Modifier.height(14.dp))

                // 3 compact metric pills
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MetricTile(
                        label = "总调用",
                        value = totalCount.toString(),
                        modifier = Modifier.weight(1f),
                        onClick = { onMetricClick(MetricDetailType.TOTAL_CALLS) }
                    )
                    MetricTile(
                        label = "后台触发",
                        value = bgCount.toString(),
                        modifier = Modifier.weight(1f),
                        highlight = bgCount > 0,
                        onClick = { onMetricClick(MetricDetailType.BACKGROUND_CALLS) }
                    )
                    MetricTile(
                        label = "涉及应用",
                        value = appCount.toString(),
                        modifier = Modifier.weight(1f),
                        onClick = { onMetricClick(MetricDetailType.INVOLVED_APPS) }
                    )
                }
            }
        }
    }
}

@Composable
private fun MetricTile(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    highlight: Boolean = false,
    onClick: () -> Unit = {}
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(Color.White.copy(alpha = 0.12f))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        Text(
            text = value,
            color = if (highlight) Color(0xFFFDE68A) else Color.White,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                color = Color.White.copy(alpha = 0.72f),
                fontSize = 11.sp
            )
            Icon(
                imageVector = Icons.Rounded.ChevronRight,
                contentDescription = null,
                tint = Color.White.copy(alpha = 0.55f),
                modifier = Modifier.size(14.dp)
            )
        }
    }
}

@Composable
private fun SetupBanner(
    shizukuReady: Boolean,
    shizukuGranted: Boolean,
    notifGranted: Boolean,
    onRequestShizuku: () -> Unit,
    onRequestNotification: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        shape = RoundedCornerShape(14.dp),
        color = Color(0xFFFFFBEB),
        border = BorderStroke(1.dp, Color(0xFFFDE68A))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Rounded.WarningAmber,
                contentDescription = null,
                tint = Color(0xFFD97706),
                modifier = Modifier.size(20.dp)
            )
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = when {
                        !shizukuReady -> "请先启动 Shizuku"
                        !shizukuGranted -> "需要 Shizuku 授权"
                        else -> "建议开启通知权限以接收实时提醒"
                    },
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF92400E)
                )
            }
            if (shizukuReady && !shizukuGranted) {
                TextButton(onClick = onRequestShizuku) {
                    Text("去授权", color = Color(0xFFB45309), fontWeight = FontWeight.Bold)
                }
            } else if (!notifGranted) {
                TextButton(onClick = onRequestNotification) {
                    Icon(
                        Icons.Rounded.NotificationsActive,
                        contentDescription = null,
                        tint = Color(0xFFB45309),
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text("开启", color = Color(0xFFB45309), fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun SegmentedTabBar(
    selectedTab: Int,
    timelineCount: Int,
    appCount: Int,
    blockedNetCount: Int = 0,
    collapseProgress: Float = 0f,
    onSelect: (Int) -> Unit
) {
    val verticalPadding = lerp(12.dp, 8.dp, collapseProgress)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = verticalPadding)
            .clip(RoundedCornerShape(14.dp))
            .background(Color(0xFFE8ECF4))
            .padding(4.dp)
    ) {
        SegmentedItem(
            title = "实时动态 ($timelineCount)",
            selected = selectedTab == 0,
            onClick = { onSelect(0) },
            modifier = Modifier.weight(1f)
        )
        SegmentedItem(
            title = "按应用 ($appCount)",
            selected = selectedTab == 1,
            onClick = { onSelect(1) },
            modifier = Modifier.weight(1f)
        )
        SegmentedItem(
            title = if (blockedNetCount > 0) "联网 ($blockedNetCount)" else "联网管控",
            selected = selectedTab == 2,
            onClick = { onSelect(2) },
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun SegmentedItem(
    title: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bg by animateColorAsState(
        targetValue = if (selected) Color.White else Color.White.copy(alpha = 0f),
        animationSpec = tween(120),
        label = "segBg"
    )
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(bg)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            )
            .padding(vertical = 9.dp, horizontal = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = title,
            fontSize = 12.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            color = if (selected) TextPrimary else TextSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun SearchBarField(
    query: String,
    onQueryChange: (String) -> Unit,
    placeholder: String = "搜索应用名、包名或敏感权限…"
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(Color.White)
            .border(1.dp, CardBorder, RoundedCornerShape(14.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Rounded.Search,
            contentDescription = null,
            tint = TextMuted,
            modifier = Modifier.size(18.dp)
        )
        Spacer(Modifier.width(8.dp))
        Box(modifier = Modifier.weight(1f)) {
            if (query.isEmpty()) {
                Text(
                    text = placeholder,
                    fontSize = 13.sp,
                    color = TextMuted
                )
            }
            BasicTextField(
                value = query,
                onValueChange = onQueryChange,
                singleLine = true,
                textStyle = TextStyle(color = TextPrimary, fontSize = 13.sp),
                cursorBrush = SolidColor(Color(0xFF1E3A8A)),
                modifier = Modifier.fillMaxWidth()
            )
        }
        if (query.isNotEmpty()) {
            Icon(
                imageVector = Icons.Rounded.Close,
                contentDescription = "清除",
                tint = TextMuted,
                modifier = Modifier
                    .size(18.dp)
                    .clickable { onQueryChange("") }
            )
        }
    }
}

@Composable
private fun CategoryPill(
    label: String,
    icon: ImageVector?,
    selected: Boolean,
    onClick: () -> Unit
) {
    val bg = if (selected) Color(0xFF1E3A8A) else Color.White
    val fg = if (selected) Color.White else TextSecondary
    val borderColor = if (selected) Color(0xFF1E3A8A) else CardBorder

    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(bg)
            .border(1.dp, borderColor, RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = fg,
                modifier = Modifier.size(14.dp)
            )
            Spacer(Modifier.width(5.dp))
        }
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            color = fg
        )
    }
}

@Composable
private fun TimelineEventCard(
    event: PermEventEntity,
    onClick: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val appIcon = rememberAppIcon(event.packageName)
    val catStyle = remember(event.category) { styleForCategory(event.category) }
    val isBackground = event.procState.startsWith("后台")
    val timeLabel = remember(event.accessTime) { formatRelativeTime(event.accessTime) }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable {
                if (onClick != null) {
                    onClick()
                } else {
                    openAppPermissionSettings(context, event.packageName)
                }
            },
        shape = RoundedCornerShape(16.dp),
        color = Color.White,
        border = BorderStroke(
            width = 1.dp,
            color = if (isBackground) Color(0xFFFECACA) else CardBorder
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // App icon with subtle background indicator dot
            Box(modifier = Modifier.size(44.dp)) {
                if (appIcon != null) {
                    Image(
                        bitmap = appIcon,
                        contentDescription = event.appName,
                        modifier = Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(12.dp))
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFFF1F5F9)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Android,
                            contentDescription = null,
                            tint = TextMuted,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }

                if (isBackground) {
                    Box(
                        modifier = Modifier
                            .size(12.dp)
                            .align(Alignment.TopEnd)
                            .clip(CircleShape)
                            .background(Color.White)
                            .padding(2.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFEF4444))
                    )
                }
            }

            Spacer(Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = event.appName,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = timeLabel,
                        fontSize = 11.sp,
                        color = TextMuted
                    )
                }

                Spacer(Modifier.height(6.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    // Permission pill with category icon
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(catStyle.bg)
                            .padding(horizontal = 8.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = catStyle.icon,
                            contentDescription = null,
                            tint = catStyle.fg,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = event.opLabel,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = catStyle.fg
                        )
                    }

                    StatusBadge(
                        text = event.procState,
                        bg = if (isBackground) Color(0xFFFEE2E2) else Color(0xFFF1F5F9),
                        fg = if (isBackground) Color(0xFFDC2626) else TextSecondary
                    )

                    if (event.isRejected) {
                        StatusBadge("已拒绝", Color(0xFFFEF3C7), Color(0xFFB45309))
                    }
                    if (event.isRunning) {
                        StatusBadge("使用中", Color(0xFFD1FAE5), Color(0xFF047857))
                    }
                }

                Spacer(Modifier.height(4.dp))

                Text(
                    text = event.packageName,
                    fontSize = 11.sp,
                    color = TextMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(Modifier.width(4.dp))
            Icon(
                imageVector = Icons.Rounded.ChevronRight,
                contentDescription = "打开权限设置",
                tint = TextMuted,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
private fun NetworkAppCard(
    app: NetworkAppInfo,
    isBusy: Boolean,
    shizukuEnabled: Boolean,
    onToggleNetwork: (Boolean) -> Unit,
    onClick: () -> Unit
) {
    val appIcon = rememberAppIcon(app.packageName)

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = Color.White,
        border = BorderStroke(
            width = 1.dp,
            color = if (app.isNetworkBlocked) Color(0xFFFECACA) else CardBorder
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (appIcon != null) {
                Image(
                    bitmap = appIcon,
                    contentDescription = app.appName,
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(12.dp))
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFFF1F5F9)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Public,
                        contentDescription = null,
                        tint = TextMuted,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            Spacer(Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = app.appName,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (app.isSystemApp) {
                        StatusBadge("系统", Color(0xFFF1F5F9), TextSecondary)
                    }
                }
                Spacer(Modifier.height(2.dp))
                Text(
                    text = app.packageName,
                    fontSize = 11.sp,
                    color = TextMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(4.dp))
                StatusBadge(
                    text = if (app.isNetworkBlocked) "已禁止联网" else "允许联网",
                    bg = if (app.isNetworkBlocked) Color(0xFFFEE2E2) else Color(0xFFD1FAE5),
                    fg = if (app.isNetworkBlocked) Color(0xFFDC2626) else Color(0xFF047857)
                )
            }

            Spacer(Modifier.width(8.dp))

            if (isBusy) {
                CircularProgressIndicator(
                    color = Color(0xFF1E3A8A),
                    strokeWidth = 2.dp,
                    modifier = Modifier
                        .padding(horizontal = 12.dp)
                        .size(20.dp)
                )
            } else {
                Switch(
                    checked = !app.isNetworkBlocked,
                    enabled = shizukuEnabled,
                    onCheckedChange = onToggleNetwork,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = Color(0xFF10B981),
                        uncheckedThumbColor = Color.White,
                        uncheckedTrackColor = Color(0xFFEF4444).copy(alpha = 0.75f),
                        uncheckedBorderColor = Color.Transparent
                    )
                )
            }
        }
    }
}

@Composable
private fun AppSummaryCard(
    summary: AppPermSummary,
    onClick: () -> Unit
) {
    val appIcon = rememberAppIcon(summary.packageName)
    val timeLabel = remember(summary.latestTime) { formatRelativeTime(summary.latestTime) }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = Color.White,
        border = BorderStroke(1.dp, CardBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (appIcon != null) {
                Image(
                    bitmap = appIcon,
                    contentDescription = summary.appName,
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(12.dp))
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFFF1F5F9)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Android,
                        contentDescription = null,
                        tint = TextMuted,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            Spacer(Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = summary.appName,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = summary.packageName,
                    fontSize = 11.sp,
                    color = TextMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "最近活跃：$timeLabel",
                    fontSize = 11.sp,
                    color = TextSecondary
                )
            }

            Surface(
                shape = RoundedCornerShape(10.dp),
                color = Color(0xFFEFF6FF)
            ) {
                Text(
                    text = "${summary.totalCount} 次",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1D4ED8),
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                )
            }
            Spacer(Modifier.width(4.dp))
            Icon(
                imageVector = Icons.Rounded.ChevronRight,
                contentDescription = null,
                tint = TextMuted,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
private fun StatusBadge(text: String, bg: Color, fg: Color) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(bg)
            .padding(horizontal = 6.dp, vertical = 2.dp)
    ) {
        Text(
            text = text,
            fontSize = 10.sp,
            fontWeight = FontWeight.Medium,
            color = fg
        )
    }
}

@Composable
private fun EmptyStateCard(title: String, subtitle: String) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFE8ECF4)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Shield,
                    contentDescription = null,
                    tint = TextMuted,
                    modifier = Modifier.size(28.dp)
                )
            }
            Spacer(Modifier.height(12.dp))
            Text(
                text = title,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                color = TextPrimary
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = subtitle,
                fontSize = 12.sp,
                color = TextSecondary
            )
        }
    }
}

@Composable
private fun MetricDetailScreen(
    type: MetricDetailType,
    events: List<PermEventEntity>,
    summaries: List<AppPermSummary>,
    shizukuEnabled: Boolean,
    onBack: () -> Unit,
    onSelectApp: (AppPermSummary) -> Unit
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    var selectedCategory by remember(type) { mutableStateOf<String?>(null) }
    var sortByCount by remember(type) { mutableStateOf(true) }
    var inspectingEvent by remember { mutableStateOf<PermEventEntity?>(null) }
    var inspectingEventMode by remember { mutableStateOf<String?>(null) }
    var inspectingEventLoading by remember { mutableStateOf(false) }

    val targetEvent = inspectingEvent
    LaunchedEffect(targetEvent?.id, shizukuEnabled) {
        if (targetEvent != null && shizukuEnabled) {
            val fresh = AppOpsController.getPackageOps(targetEvent.packageName)
                .getOrNull()?.get(targetEvent.opName)
            inspectingEventMode = fresh ?: "default"
            inspectingEventLoading = false
        } else {
            inspectingEventMode = null
            inspectingEventLoading = false
        }
    }

    fun openEventOpDialog(item: PermEventEntity) {
        if (!shizukuEnabled) {
            inspectingEventMode = null
            inspectingEventLoading = false
            inspectingEvent = item
            return
        }
        val cachedOps = AppOpsController.getCachedOps(item.packageName)
        if (cachedOps != null) {
            inspectingEventMode = cachedOps[item.opName] ?: "default"
            inspectingEventLoading = false
            inspectingEvent = item
        } else {
            coroutineScope.launch {
                val fetched = withTimeoutOrNull(300L) {
                    AppOpsController.getPackageOps(item.packageName).getOrNull()
                }
                inspectingEventMode = if (fetched != null) fetched[item.opName] ?: "default" else null
                inspectingEventLoading = fetched == null
                inspectingEvent = item
            }
        }
    }

    if (targetEvent != null) {
        AppOpModeDialog(
            appName = targetEvent.appName,
            packageName = targetEvent.packageName,
            opName = targetEvent.opName,
            opLabel = targetEvent.opLabel,
            currentModeRaw = inspectingEventMode,
            isLoadingMode = inspectingEventLoading,
            shizukuEnabled = shizukuEnabled,
            onDismiss = { inspectingEvent = null },
            onSelectMode = { mode ->
                val ev = targetEvent
                inspectingEvent = null
                coroutineScope.launch {
                    val res = AppOpsController.setPackageOpMode(ev.packageName, ev.opName, mode)
                    res.onSuccess { outcome ->
                        val actualLabel = AppOpMode.fromRaw(outcome.actualModeRaw).label
                        val msg = when {
                            !outcome.applied ->
                                "系统不支持将「${ev.opLabel}」设为「${mode.label}」，当前仍为「$actualLabel」，可改用静默拦截或前往系统设置"
                            mode == AppOpMode.DEFAULT ->
                                "已恢复「${ev.opLabel}」为系统默认（当前生效：$actualLabel）"
                            else ->
                                "已将「${ev.appName}」的「${ev.opLabel}」设为：${mode.label}"
                        }
                        Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
                    }.onFailure { e ->
                        Toast.makeText(context, "设置失败: ${e.message}", Toast.LENGTH_SHORT).show()
                    }
                }
            },
            onOpenSystemSettings = {
                val pkg = targetEvent.packageName
                inspectingEvent = null
                openAppPermissionSettings(context, pkg)
            }
        )
    }

    val scopedEvents = remember(type, events) {
        when (type) {
            MetricDetailType.BACKGROUND_CALLS -> events.filter { it.procState.startsWith("后台") }
            else -> events
        }
    }

    val filteredEvents = remember(scopedEvents, selectedCategory) {
        if (selectedCategory == null) scopedEvents
        else scopedEvents.filter { it.category == selectedCategory }
    }

    val categoryCounts = remember(scopedEvents) {
        scopedEvents.groupBy { it.category }
            .map { (cat, list) -> cat to list.size }
            .sortedByDescending { it.second }
    }

    val bgCount = remember(events) { events.count { it.procState.startsWith("后台") } }
    val bgAppCount = remember(scopedEvents) { scopedEvents.map { it.packageName }.distinct().size }

    val sortedSummaries = remember(summaries, sortByCount) {
        if (sortByCount) {
            summaries.sortedWith(compareByDescending<AppPermSummary> { it.totalCount }.thenByDescending { it.latestTime })
        } else {
            summaries.sortedByDescending { it.latestTime }
        }
    }

    Scaffold(containerColor = SurfaceBg) { innerPadding ->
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
                        tint = TextPrimary
                    )
                }
                Spacer(Modifier.width(4.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = type.title,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Text(
                        text = when (type) {
                            MetricDetailType.TOTAL_CALLS -> "共 ${events.size} 条敏感权限调用记录"
                            MetricDetailType.BACKGROUND_CALLS -> "共 ${scopedEvents.size} 条后台敏感权限调用"
                            MetricDetailType.INVOLVED_APPS -> "共 ${summaries.size} 个应用触发敏感权限"
                        },
                        fontSize = 11.sp,
                        color = TextSecondary
                    )
                }
            }

            // Overview card
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                shape = RoundedCornerShape(18.dp),
                color = Color.White,
                border = BorderStroke(1.dp, CardBorder)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        when (type) {
                            MetricDetailType.TOTAL_CALLS -> {
                                DetailMetric("总调用", "${events.size} 次", Modifier.weight(1f), Color(0xFF1E3A8A))
                                DetailMetric(
                                    "后台触发",
                                    "$bgCount 次",
                                    Modifier.weight(1f),
                                    if (bgCount > 0) Color(0xFFDC2626) else TextPrimary
                                )
                                DetailMetric("涉及应用", "${summaries.size} 个", Modifier.weight(1f), Color(0xFF0F766E))
                            }
                            MetricDetailType.BACKGROUND_CALLS -> {
                                DetailMetric(
                                    "后台触发",
                                    "${scopedEvents.size} 次",
                                    Modifier.weight(1f),
                                    if (scopedEvents.isNotEmpty()) Color(0xFFDC2626) else TextPrimary
                                )
                                DetailMetric("涉及应用", "$bgAppCount 个", Modifier.weight(1f), Color(0xFF1E3A8A))
                                DetailMetric("权限类别", "${categoryCounts.size} 类", Modifier.weight(1f), Color(0xFF0F766E))
                            }
                            MetricDetailType.INVOLVED_APPS -> {
                                DetailMetric("涉及应用", "${summaries.size} 个", Modifier.weight(1f), Color(0xFF0F766E))
                                DetailMetric("总调用", "${events.size} 次", Modifier.weight(1f), Color(0xFF1E3A8A))
                                DetailMetric(
                                    "后台触发",
                                    "$bgCount 次",
                                    Modifier.weight(1f),
                                    if (bgCount > 0) Color(0xFFDC2626) else TextPrimary
                                )
                            }
                        }
                    }

                    if (type != MetricDetailType.INVOLVED_APPS && categoryCounts.isNotEmpty()) {
                        Spacer(Modifier.height(10.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            CategoryPill(
                                label = "全部 (${scopedEvents.size})",
                                icon = null,
                                selected = selectedCategory == null,
                                onClick = { selectedCategory = null }
                            )
                            categoryCounts.forEach { (cat, count) ->
                                val style = styleForCategory(cat)
                                CategoryPill(
                                    label = "$cat ×$count",
                                    icon = style.icon,
                                    selected = selectedCategory == cat,
                                    onClick = {
                                        selectedCategory = if (selectedCategory == cat) null else cat
                                    }
                                )
                            }
                        }
                    } else if (type == MetricDetailType.INVOLVED_APPS && summaries.isNotEmpty()) {
                        Spacer(Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            CategoryPill(
                                label = "按调用次数排序",
                                icon = null,
                                selected = sortByCount,
                                onClick = { sortByCount = true }
                            )
                            CategoryPill(
                                label = "按最近活跃排序",
                                icon = null,
                                selected = !sortByCount,
                                onClick = { sortByCount = false }
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(6.dp))

            if (type == MetricDetailType.INVOLVED_APPS) {
                if (sortedSummaries.isEmpty()) {
                    EmptyStateCard(
                        title = "暂无涉及应用",
                        subtitle = "开始监控后，触发敏感权限的应用会显示在这里"
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(sortedSummaries, key = { it.packageName }) { summary ->
                            AppSummaryCard(
                                summary = summary,
                                onClick = { onSelectApp(summary) }
                            )
                        }
                    }
                }
            } else {
                if (filteredEvents.isEmpty()) {
                    EmptyStateCard(
                        title = if (type == MetricDetailType.BACKGROUND_CALLS) "暂无后台触发记录" else "暂无调用记录",
                        subtitle = if (type == MetricDetailType.BACKGROUND_CALLS) {
                            "当前没有应用在后台触发敏感权限"
                        } else {
                            "开始监控后，敏感权限调用记录会实时显示在这里"
                        }
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(filteredEvents, key = { it.id }) { item ->
                            TimelineEventCard(
                                event = item,
                                onClick = { openEventOpDialog(item) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AppDetailScreen(
    summary: AppPermSummary,
    events: List<PermEventEntity>,
    shizukuEnabled: Boolean,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val appIcon = rememberAppIcon(summary.packageName)
    val bgCount = remember(events) { events.count { it.procState.startsWith("后台") } }
    val triggerCountByOp = remember(events) {
        events.groupingBy { it.opName }.eachCount()
    }
    val opCounts = remember(events) {
        events.groupBy { it.opName }
            .map { (opName, list) ->
                val first = list.first()
                Triple(opName, first.opLabel to first.category, list.size)
            }
            .sortedByDescending { it.third }
    }

    var detailTab by remember(summary.packageName) { mutableIntStateOf(0) }
    var opModes by remember(summary.packageName) {
        mutableStateOf(AppOpsController.getCachedOps(summary.packageName) ?: emptyMap())
    }
    var opsLoading by remember(summary.packageName) { mutableStateOf(false) }
    var busyOpName by remember(summary.packageName) { mutableStateOf<String?>(null) }
    var editingOp by remember(summary.packageName) { mutableStateOf<SensitiveOpInfo?>(null) }

    fun refreshPackageOps() {
        if (!shizukuEnabled) return
        coroutineScope.launch {
            opsLoading = true
            AppOpsController.getPackageOps(summary.packageName).onSuccess { map ->
                opModes = map
            }
            opsLoading = false
        }
    }

    LaunchedEffect(summary.packageName, shizukuEnabled) {
        if (shizukuEnabled) {
            refreshPackageOps()
        }
    }

    val sortedOps = remember(triggerCountByOp, opModes) {
        SensitiveOps.ALL.sortedWith(
            compareByDescending<SensitiveOpInfo> { triggerCountByOp[it.opName] ?: 0 }
                .thenByDescending {
                    when (opModes[it.opName]?.lowercase()) {
                        "ignore", "deny" -> 2
                        "foreground", "allow" -> 1
                        else -> 0
                    }
                }
        )
    }

    val currentEditOp = editingOp
    if (currentEditOp != null) {
        AppOpModeDialog(
            appName = summary.appName,
            packageName = summary.packageName,
            opName = currentEditOp.opName,
            opLabel = currentEditOp.label,
            currentModeRaw = opModes[currentEditOp.opName],
            isLoadingMode = opsLoading && opModes.isEmpty(),
            shizukuEnabled = shizukuEnabled,
            onDismiss = { editingOp = null },
            onSelectMode = { mode ->
                val op = currentEditOp
                editingOp = null
                busyOpName = op.opName
                coroutineScope.launch {
                    val res = AppOpsController.setPackageOpMode(summary.packageName, op.opName, mode)
                    busyOpName = null
                    res.onSuccess { outcome ->
                        opModes = opModes.toMutableMap().apply {
                            if (outcome.actualModeRaw == "default") remove(op.opName) else put(op.opName, outcome.actualModeRaw)
                        }
                        val actualLabel = AppOpMode.fromRaw(outcome.actualModeRaw).label
                        val msg = when {
                            !outcome.applied ->
                                "系统不支持将「${op.label}」设为「${mode.label}」，当前仍为「$actualLabel」，可改用静默拦截或前往系统设置"
                            mode == AppOpMode.DEFAULT ->
                                "已恢复「${op.label}」为系统默认（当前生效：$actualLabel）"
                            else ->
                                "已将「${op.label}」设为：${mode.label}"
                        }
                        Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
                    }.onFailure { e ->
                        Toast.makeText(context, "设置失败: ${e.message}", Toast.LENGTH_SHORT).show()
                    }
                }
            },
            onOpenSystemSettings = {
                editingOp = null
                openAppPermissionSettings(context, summary.packageName)
            }
        )
    }

    Scaffold(containerColor = SurfaceBg) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(bottom = innerPadding.calculateBottomPadding())
        ) {
            // Top bar with Back + App Info + Open Permission Settings button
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
                        tint = TextPrimary
                    )
                }

                if (appIcon != null) {
                    Image(
                        bitmap = appIcon,
                        contentDescription = summary.appName,
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(10.dp))
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xFFE8ECF4)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Android,
                            contentDescription = null,
                            tint = TextMuted,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Spacer(Modifier.width(10.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = summary.appName,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = summary.packageName,
                        fontSize = 11.sp,
                        color = TextMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(Modifier.width(8.dp))

                Button(
                    onClick = { openAppPermissionSettings(context, summary.packageName) },
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF1E3A8A),
                        contentColor = Color.White
                    )
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Settings,
                        contentDescription = null,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text("系统设置", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }
            }

            // App summary overview card
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                shape = RoundedCornerShape(18.dp),
                color = Color.White,
                border = BorderStroke(1.dp, CardBorder)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        DetailMetric("总调用", "${events.size} 次", Modifier.weight(1f), Color(0xFF1E3A8A))
                        DetailMetric(
                            "后台调用",
                            "$bgCount 次",
                            Modifier.weight(1f),
                            if (bgCount > 0) Color(0xFFDC2626) else TextPrimary
                        )
                        DetailMetric("涉及权限", "${opCounts.size} 项", Modifier.weight(1f), Color(0xFF0F766E))
                    }

                    if (opCounts.isNotEmpty()) {
                        Spacer(Modifier.height(10.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            opCounts.forEach { (opName, labelAndCat, count) ->
                                val (opLabel, category) = labelAndCat
                                val style = styleForCategory(category)
                                val opInfo = SensitiveOps.BY_NAME[opName]
                                Row(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(style.bg)
                                        .clickable(enabled = opInfo != null) {
                                            if (opInfo != null) editingOp = opInfo
                                        }
                                        .padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = style.icon,
                                        contentDescription = null,
                                        tint = style.fg,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text(
                                        text = "$opLabel ×$count",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = style.fg
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Detail sub-tab switcher: 调用记录 vs 单项拦截
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xFFE8ECF4))
                    .padding(4.dp)
            ) {
                SegmentedItem(
                    title = "调用记录 (${events.size})",
                    selected = detailTab == 0,
                    onClick = { detailTab = 0 },
                    modifier = Modifier.weight(1f)
                )
                SegmentedItem(
                    title = "AppOps 单项拦截",
                    selected = detailTab == 1,
                    onClick = { detailTab = 1 },
                    modifier = Modifier.weight(1f)
                )
            }

            if (detailTab == 0) {
                if (events.isEmpty()) {
                    EmptyStateCard(
                        title = "暂无可见记录",
                        subtitle = "该应用当前没有符合筛选条件的敏感权限调用记录"
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(events, key = { it.id }) { item ->
                            TimelineEventCard(
                                event = item,
                                onClick = {
                                    val opInfo = SensitiveOps.BY_NAME[item.opName]
                                    if (opInfo != null) {
                                        editingOp = opInfo
                                    } else {
                                        openAppPermissionSettings(context, item.packageName)
                                    }
                                }
                            )
                        }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (!shizukuEnabled) {
                        item(key = "shizuku_hint") {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = Color(0xFFFFFBEB),
                                border = BorderStroke(1.dp, Color(0xFFFDE68A)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "需要 Shizuku 授权后才能直接修改 AppOps 拦截模式",
                                    fontSize = 12.sp,
                                    color = Color(0xFF92400E),
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                                )
                            }
                        }
                    }
                    items(sortedOps, key = { it.opName }) { opInfo ->
                        val triggerCount = triggerCountByOp[opInfo.opName] ?: 0
                        val modeRaw = opModes[opInfo.opName]
                        AppOpControlRow(
                            opInfo = opInfo,
                            triggerCount = triggerCount,
                            modeRaw = modeRaw,
                            isBusy = busyOpName == opInfo.opName,
                            onClick = { editingOp = opInfo }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AppOpControlRow(
    opInfo: SensitiveOpInfo,
    triggerCount: Int,
    modeRaw: String?,
    isBusy: Boolean,
    onClick: () -> Unit
) {
    val style = remember(opInfo.category) { styleForCategory(opInfo.category.label) }
    val mode = AppOpMode.fromRaw(modeRaw)
    val (modeText, modeBg, modeFg) = when (mode) {
        AppOpMode.IGNORE -> Triple("已拦截", Color(0xFFFEE2E2), Color(0xFFDC2626))
        AppOpMode.FOREGROUND -> Triple("仅前台", Color(0xFFDBEAFE), Color(0xFF1D4ED8))
        AppOpMode.ALLOW -> Triple("已允许", Color(0xFFD1FAE5), Color(0xFF047857))
        AppOpMode.DEFAULT -> Triple("系统默认", Color(0xFFF1F5F9), TextSecondary)
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = Color.White,
        border = BorderStroke(
            width = 1.dp,
            color = if (mode == AppOpMode.IGNORE) Color(0xFFFECACA) else CardBorder
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(style.bg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = style.icon,
                    contentDescription = null,
                    tint = style.fg,
                    modifier = Modifier.size(18.dp)
                )
            }

            Spacer(Modifier.width(10.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = opInfo.label,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (triggerCount > 0) {
                        StatusBadge("触发 $triggerCount 次", Color(0xFFEFF6FF), Color(0xFF1D4ED8))
                    }
                }
                Spacer(Modifier.height(2.dp))
                Text(
                    text = opInfo.opName,
                    fontSize = 11.sp,
                    color = TextMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(Modifier.width(8.dp))

            if (isBusy) {
                CircularProgressIndicator(
                    color = Color(0xFF1E3A8A),
                    strokeWidth = 2.dp,
                    modifier = Modifier
                        .padding(horizontal = 10.dp)
                        .size(18.dp)
                )
            } else {
                StatusBadge(modeText, modeBg, modeFg)
                Spacer(Modifier.width(4.dp))
                Icon(
                    imageVector = Icons.Rounded.ChevronRight,
                    contentDescription = null,
                    tint = TextMuted,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun AppOpModeDialog(
    appName: String,
    packageName: String,
    opName: String,
    opLabel: String,
    currentModeRaw: String?,
    isLoadingMode: Boolean,
    shizukuEnabled: Boolean,
    onDismiss: () -> Unit,
    onSelectMode: (AppOpMode) -> Unit,
    onOpenSystemSettings: () -> Unit
) {
    val context = LocalContext.current
    val currentMode = AppOpMode.fromRaw(currentModeRaw)
    val availableModes = remember(opName, currentModeRaw) {
        AppOpsController.availableModesFor(opName, currentModeRaw)
    }
    val recommendation = remember(packageName, appName, opName, availableModes) {
        AppOpRecommender.recommend(context, packageName, appName, opName, availableModes)
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text(
                    text = opLabel,
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp,
                    color = TextPrimary
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "$appName · $opName",
                    fontSize = 11.sp,
                    color = TextMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Color(0xFFF0FDF4),
                    border = BorderStroke(1.dp, Color(0xFFBBF7D0)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "推荐「${recommendation.mode.label}」：${recommendation.reason}",
                        fontSize = 11.sp,
                        color = Color(0xFF166534),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                    )
                }

                if (!shizukuEnabled) {
                    Text(
                        text = "未连接 Shizuku，无法直接修改 AppOps；你可以点击下方按钮前往系统设置调整。",
                        fontSize = 12.sp,
                        color = Color(0xFF92400E)
                    )
                }

                availableModes.forEach { mode ->
                    val isSelected = !isLoadingMode && currentModeRaw != null && currentMode == mode
                    val isRecommended = recommendation.mode == mode
                    val accent = when (mode) {
                        AppOpMode.IGNORE -> Color(0xFFDC2626)
                        AppOpMode.FOREGROUND -> Color(0xFF1D4ED8)
                        AppOpMode.ALLOW -> Color(0xFF047857)
                        AppOpMode.DEFAULT -> TextSecondary
                    }
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(enabled = shizukuEnabled) { onSelectMode(mode) },
                        shape = RoundedCornerShape(12.dp),
                        color = if (isSelected) accent.copy(alpha = 0.08f) else SurfaceBg,
                        border = BorderStroke(
                            width = if (isSelected) 1.5.dp else 1.dp,
                            color = if (isSelected) accent else CardBorder
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = mode.label,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (shizukuEnabled) accent else TextMuted
                                    )
                                    if (isRecommended) {
                                        StatusBadge("推荐", Color(0xFFDCFCE7), Color(0xFF15803D))
                                    }
                                    if (isSelected) {
                                        StatusBadge("当前", accent.copy(alpha = 0.14f), accent)
                                    }
                                }
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = mode.description,
                                    fontSize = 11.sp,
                                    color = TextSecondary
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onOpenSystemSettings) {
                Text("系统设置", color = Color(0xFF1E3A8A), fontWeight = FontWeight.SemiBold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("取消", color = TextSecondary)
            }
        }
    )
}

@Composable
private fun DetailMetric(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    valueColor: Color
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(SurfaceBg)
            .padding(horizontal = 10.dp, vertical = 8.dp)
    ) {
        Text(
            text = value,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            color = valueColor
        )
        Text(
            text = label,
            fontSize = 11.sp,
            color = TextSecondary
        )
    }
}

private fun openAppPermissionSettings(context: Context, packageName: String) {
    val isSystemApp = runCatching {
        val flags = context.packageManager.getApplicationInfo(packageName, 0).flags
        (flags and (ApplicationInfo.FLAG_SYSTEM or ApplicationInfo.FLAG_UPDATED_SYSTEM_APP)) != 0
    }.getOrDefault(false)

    val fallbackIntent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
        data = Uri.fromParts("package", packageName, null)
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }

    if (isSystemApp) {
        runCatching { context.startActivity(fallbackIntent) }
        return
    }

    val miuiIntent = Intent("miui.intent.action.APP_PERM_EDITOR").apply {
        putExtra("extra_pkgname", packageName)
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    runCatching {
        context.startActivity(miuiIntent)
    }.onFailure {
        runCatching { context.startActivity(fallbackIntent) }
    }
}

private fun formatRelativeTime(timestamp: Long): String {
    val diff = System.currentTimeMillis() - timestamp
    return when {
        diff < 0 -> SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date(timestamp))
        diff < 15_000L -> "刚刚"
        diff < 60_000L -> "${diff / 1000}秒前"
        diff < 3_600_000L -> "${diff / 60_000}分钟前"
        diff < 86_400_000L -> SimpleDateFormat("今天 HH:mm", Locale.getDefault()).format(Date(timestamp))
        else -> SimpleDateFormat("MM-dd HH:mm", Locale.getDefault()).format(Date(timestamp))
    }
}
