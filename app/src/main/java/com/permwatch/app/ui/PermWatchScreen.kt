package com.permwatch.app.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.net.Uri
import android.provider.Settings
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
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
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Contacts
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Sensors
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Sms
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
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
import com.permwatch.app.ui.theme.SlackWaterColors
import com.permwatch.app.ui.theme.SlackWaterRadii
import com.permwatch.app.ui.theme.SlackWaterSpacing
import com.permwatch.app.ui.theme.SlackWaterType
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt

private enum class MetricDetailType(val title: String) {
    TOTAL_CALLS("总调用记录"),
    BACKGROUND_CALLS("后台触发记录"),
    INVOLVED_APPS("涉及应用")
}

internal fun iconForCategory(category: String): ImageVector = when (category) {
    PermCategory.CAMERA.label -> Icons.Rounded.CameraAlt
    PermCategory.MICROPHONE.label -> Icons.Rounded.Mic
    PermCategory.LOCATION.label -> Icons.Rounded.LocationOn
    PermCategory.CLIPBOARD.label -> Icons.Rounded.ContentPaste
    PermCategory.CONTACTS.label -> Icons.Rounded.Contacts
    PermCategory.SMS.label -> Icons.Rounded.Sms
    PermCategory.CALL_PHONE.label -> Icons.Rounded.Call
    PermCategory.STORAGE.label -> Icons.Rounded.Folder
    PermCategory.SENSORS.label -> Icons.Rounded.Sensors
    else -> Icons.Rounded.Security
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
    // 0 = 动态, 1 = 应用, 2 = 联网, 3 = 审计, 4 = 设置
    var selectedTab by remember { mutableIntStateOf(0) }
    var selectedCategory by remember { mutableStateOf<String?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    var showClearDialog by remember { mutableStateOf(false) }
    var detailPackage by remember { mutableStateOf<AppPermSummary?>(null) }
    var activeMetricDetail by remember { mutableStateOf<MetricDetailType?>(null) }
    var inspectingEvent by remember { mutableStateOf<PermEventEntity?>(null) }
    var inspectingEventMode by remember { mutableStateOf<String?>(null) }
    var inspectingEventLoading by remember { mutableStateOf(false) }

    val shizukuAvailable = shizukuReady && shizukuGranted
    val timelineListState = rememberLazyListState()
    val appListState = rememberLazyListState()
    val networkListState = rememberLazyListState()
    val pagerState = rememberPagerState(initialPage = selectedTab, pageCount = { 5 })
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
                shizukuAvailable = shizukuAvailable
            )
            networkApps = snapshot.apps
            pendingRestorePackages = snapshot.pendingRestorePackages
            networkLoading = false
            if (snapshot.errorMsg != null && shizukuAvailable) {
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
                val msg = if (fail == 0) "已恢复 $ok 个应用的禁网规则" else "已恢复 $ok 个，$fail 个失败"
                Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                refreshNetworkApps()
            }.onFailure { e ->
                Toast.makeText(context, "恢复失败: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    fun toggleAppNetwork(app: NetworkAppInfo, enableNetwork: Boolean) {
        if (!shizukuAvailable) {
            Toast.makeText(context, "需要 Shizuku 授权才能直接开关联网权限，可点击「跳转权限设置」手动调整", Toast.LENGTH_SHORT).show()
            return
        }
        if (app.packageName in togglingPackages) return
        val previousBlocked = app.isNetworkBlocked
        val previousSaved = app.isSavedBlocked
        togglingPackages = togglingPackages + app.packageName
        // Optimistic update so the Switch animates smoothly without layout jitter
        networkApps = networkApps.map {
            if (it.packageName == app.packageName) {
                it.copy(isNetworkBlocked = !enableNetwork, isSavedBlocked = !enableNetwork)
            } else {
                it
            }
        }
        coroutineScope.launch {
            val result = NetworkPermissionManager.setAppNetworking(context, app.packageName, enableNetwork)
            togglingPackages = togglingPackages - app.packageName
            result.onSuccess {
                pendingRestorePackages = pendingRestorePackages.filterNot { it == app.packageName }
                Toast.makeText(
                    context,
                    if (enableNetwork) "已恢复「${app.appName}」联网权限" else "已关闭「${app.appName}」联网权限",
                    Toast.LENGTH_SHORT
                ).show()
            }.onFailure { e ->
                // Revert optimistic state on failure
                networkApps = networkApps.map {
                    if (it.packageName == app.packageName) {
                        it.copy(isNetworkBlocked = previousBlocked, isSavedBlocked = previousSaved)
                    } else {
                        it
                    }
                }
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
        if (selectedTab == 2 && shizukuAvailable) {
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

    // Collapsible instrument header state (1:1 follow-finger)
    var instrumentFullHeightPx by remember { mutableIntStateOf(0) }
    var collapseOffsetPx by remember { mutableFloatStateOf(0f) }
    var snapJob by remember { mutableStateOf<Job?>(null) }

    fun currentMaxCollapsePx(): Float = instrumentFullHeightPx.toFloat()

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

    val systemPkgCache = remember { HashMap<String, Boolean>() }
    fun isSystemPackage(pkg: String): Boolean = systemPkgCache.getOrPut(pkg) {
        if (pkg == "android" || pkg == "com.android.systemui") return@getOrPut true
        runCatching {
            val flags = context.packageManager.getApplicationInfo(pkg, 0).flags
            (flags and (ApplicationInfo.FLAG_SYSTEM or ApplicationInfo.FLAG_UPDATED_SYSTEM_APP)) != 0
        }.getOrDefault(false)
    }

    val visibleEvents = remember(events, monitorStatus.hideRejected, monitorStatus.ignoreSystemApps) {
        events.filter { ev ->
            val rejectedOk = !monitorStatus.hideRejected || !ev.isRejected
            val systemOk = !monitorStatus.ignoreSystemApps || !isSystemPackage(ev.packageName)
            rejectedOk && systemOk
        }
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
            containerColor = SlackWaterColors.Surface,
            title = { Text("清空监控记录", style = SlackWaterType.CardTitle) },
            text = {
                Text(
                    "确定要清空当前已保存的 ${events.size} 条敏感权限调用记录吗？",
                    style = SlackWaterType.Meta,
                    color = SlackWaterColors.Text
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showClearDialog = false
                        onClearAll()
                    }
                ) {
                    Text("清空", color = SlackWaterColors.NowRed, fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearDialog = false }) {
                    Text("取消", color = SlackWaterColors.Secondary)
                }
            }
        )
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

    val hourlyBuckets = remember(visibleEvents) {
        computeTodayHourlyCounts(visibleEvents)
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
        2 -> !networkLoading && filteredNetworkApps.isEmpty()
        else -> false
    }
    LaunchedEffect(isCurrentListEmpty, selectedTab) {
        if (isCurrentListEmpty && selectedTab <= 2 && collapseOffsetPx > 0f) {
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
                                "系统不支持将「${ev.opLabel}」设为「${mode.label}」，当前仍为「$actualLabel」"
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
            containerColor = SlackWaterColors.Surface,
            title = {
                Text(
                    text = latestApp.appName,
                    style = SlackWaterType.CardTitle,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = latestApp.packageName,
                        style = SlackWaterType.Meta,
                        color = SlackWaterColors.Tertiary
                    )
                    Text(
                        text = if (latestApp.isNetworkBlocked) {
                            "当前状态：已禁止联网（Wi-Fi 与移动数据均已拦截）"
                        } else {
                            "当前状态：允许联网"
                        },
                        style = SlackWaterType.Meta,
                        color = if (latestApp.isNetworkBlocked) SlackWaterColors.AlertInk else SlackWaterColors.MintInk,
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
                        color = if (latestApp.isNetworkBlocked) SlackWaterColors.Blue else SlackWaterColors.NowRed,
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
                        Text("系统设置", color = SlackWaterColors.Blue, fontWeight = FontWeight.Medium)
                    }
                    TextButton(onClick = { selectedNetworkApp = null }) {
                        Text("取消", color = SlackWaterColors.Secondary)
                    }
                }
            }
        )
    }

    Scaffold(
        containerColor = SlackWaterColors.Canvas,
        bottomBar = {
            SlackWaterBottomTabBar(
                selectedTab = selectedTab,
                blockedNetCount = blockedNetworkCount,
                onSelect = { selectedTab = it }
            )
        }
    ) { innerPadding ->
        HorizontalPager(
            state = pagerState,
            beyondViewportPageCount = 2,
            userScrollEnabled = false,
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = innerPadding.calculateBottomPadding())
        ) { page ->
            when (page) {
                0, 1, 2 -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .statusBarsPadding()
                            .nestedScroll(nestedScrollConnection)
                    ) {
                        // Crisp 48dp Slack Water Top Bar
                        SlackWaterTopBar(
                            title = when (page) {
                                0 -> "PermWatch"
                                1 -> "应用权限"
                                else -> "联网管控"
                            },
                            isRunning = monitorStatus.isRunning,
                            showClear = page == 0 && events.isNotEmpty(),
                            showRefresh = page == 2,
                            onToggleCollapse = {
                                val target = if (collapseProgress > 0.5f) 0f else maxCollapsePx
                                animateCollapseTo(target)
                            },
                            collapseProgress = collapseProgress,
                            onClearClick = { showClearDialog = true },
                            onRefreshClick = { refreshNetworkApps() }
                        )

                        // Draggable harbour-instrument header (figure + telemetry strip + live activity curve)
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .draggable(
                                    orientation = Orientation.Vertical,
                                    state = headerDragState,
                                    onDragStopped = { velocity -> snapHeader(velocity) }
                                )
                        ) {
                            // Expanded instrument body (collapses 1:1 with finger)
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .collapsibleHeight(
                                        progress = { collapseProgress },
                                        onFullHeight = { if (instrumentFullHeightPx != it) instrumentFullHeightPx = it }
                                    )
                            ) {
                                InstrumentHeroSection(
                                    monitorStatus = monitorStatus,
                                    shizukuReady = shizukuReady,
                                    shizukuGranted = shizukuGranted,
                                    totalCount = visibleEvents.size,
                                    bgCount = bgCount,
                                    appCount = visibleSummaries.size,
                                    onToggleMonitor = onToggleMonitor,
                                    onMetricClick = { activeMetricDetail = it }
                                )

                                // Edge-to-edge 24h Slack Water activity curve (only on Timeline & Apps)
                                if (page != 2) {
                                    HourlyActivityCurve(
                                        hourlyCounts = hourlyBuckets,
                                        isRunning = monitorStatus.isRunning
                                    )
                                }
                            }

                            // Compact collapsed status strip (fades in when collapsed)
                            if (collapseProgress > 0.65f) {
                                CollapsedStatusStrip(
                                    monitorStatus = monitorStatus,
                                    shizukuEnabled = shizukuAvailable,
                                    totalCount = visibleEvents.size,
                                    bgCount = bgCount,
                                    appCount = visibleSummaries.size,
                                    onToggleMonitor = onToggleMonitor,
                                    onMetricClick = { activeMetricDetail = it },
                                    onExpand = { animateCollapseTo(0f) }
                                )
                            }

                            // Actionable setup banner when Shizuku / Notification missing
                            if (!shizukuReady || !shizukuGranted || !notifGranted) {
                                SetupBanner(
                                    shizukuReady = shizukuReady,
                                    shizukuGranted = shizukuGranted,
                                    notifGranted = notifGranted,
                                    onRequestShizuku = onRequestShizuku,
                                    onRequestNotification = onRequestNotification
                                )
                            }
                        }

                        // Sheet-like content area
                        when (page) {
                            0 -> Column(modifier = Modifier.weight(1f).fillMaxWidth()) {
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
                                        query = searchQuery,
                                        onQueryChange = { searchQuery = it }
                                    )
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .horizontalScroll(rememberScrollState())
                                            .padding(horizontal = SlackWaterSpacing.Margin, vertical = 4.dp),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        FilterChipPill(
                                            label = "全部",
                                            selected = selectedCategory == null,
                                            onClick = { selectedCategory = null }
                                        )
                                        PermCategory.entries.forEach { cat ->
                                            FilterChipPill(
                                                label = cat.label,
                                                selected = selectedCategory == cat.label,
                                                onClick = {
                                                    selectedCategory = if (selectedCategory == cat.label) null else cat.label
                                                }
                                            )
                                        }
                                    }
                                    Spacer(Modifier.height(4.dp))
                                }

                                if (filteredEvents.isEmpty()) {
                                    EmptyStateCard(
                                        title = if (monitorStatus.isRunning) "实时监听中" else "尚未开始监控",
                                        subtitle = if (monitorStatus.isRunning) {
                                            "应用调用敏感权限时会实时记录在此"
                                        } else {
                                            "点击上方播放按钮开启实时权限守护"
                                        }
                                    )
                                } else {
                                    LazyColumn(
                                        state = timelineListState,
                                        modifier = Modifier.weight(1f),
                                        contentPadding = PaddingValues(
                                            start = SlackWaterSpacing.Margin,
                                            end = SlackWaterSpacing.Margin,
                                            top = 4.dp,
                                            bottom = 16.dp
                                        )
                                    ) {
                                        itemsIndexed(filteredEvents, key = { _, it -> it.id }) { index, item ->
                                            val isFirst = index == 0
                                            val isLast = index == filteredEvents.lastIndex
                                            TimelineEventRow(
                                                event = item,
                                                isFirst = isFirst,
                                                isLast = isLast,
                                                onClick = { openEventOpDialog(item) }
                                            )
                                        }
                                    }
                                }
                            }

                            1 -> Column(modifier = Modifier.weight(1f).fillMaxWidth()) {
                                if (visibleSummaries.isEmpty()) {
                                    EmptyStateCard(
                                        title = "暂无应用记录",
                                        subtitle = "开始监控后，这里会按应用汇总敏感权限调用频次"
                                    )
                                } else {
                                    LazyColumn(
                                        state = appListState,
                                        modifier = Modifier.weight(1f),
                                        contentPadding = PaddingValues(
                                            start = SlackWaterSpacing.Margin,
                                            end = SlackWaterSpacing.Margin,
                                            top = 8.dp,
                                            bottom = 16.dp
                                        )
                                    ) {
                                        itemsIndexed(visibleSummaries, key = { _, it -> it.packageName }) { index, summary ->
                                            AppSummaryRow(
                                                summary = summary,
                                                isFirst = index == 0,
                                                isLast = index == visibleSummaries.lastIndex,
                                                onClick = { detailPackage = summary }
                                            )
                                        }
                                    }
                                }
                            }

                            else -> Column(modifier = Modifier.weight(1f).fillMaxWidth()) {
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
                                            .padding(horizontal = SlackWaterSpacing.Margin, vertical = 4.dp),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        FilterChipPill(
                                            label = "全部 (${networkApps.count { networkShowSystem || !it.isSystemApp || it.isNetworkBlocked }})",
                                            selected = !networkOnlyBlocked,
                                            onClick = { networkOnlyBlocked = false }
                                        )
                                        FilterChipPill(
                                            label = "已禁网 ($blockedNetworkCount)",
                                            selected = networkOnlyBlocked,
                                            onClick = { networkOnlyBlocked = !networkOnlyBlocked }
                                        )
                                        FilterChipPill(
                                            label = if (networkShowSystem) "含系统应用" else "仅用户应用",
                                            selected = networkShowSystem,
                                            onClick = { networkShowSystem = !networkShowSystem }
                                        )
                                    }

                                    if (pendingRestorePackages.isNotEmpty()) {
                                        Surface(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = SlackWaterSpacing.Margin, vertical = 6.dp),
                                            shape = RoundedCornerShape(SlackWaterRadii.Banner),
                                            color = SlackWaterColors.BannerTint
                                        ) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(
                                                        text = "有 ${pendingRestorePackages.size} 个禁网规则待恢复",
                                                        style = SlackWaterType.Cell,
                                                        color = SlackWaterColors.Ink
                                                    )
                                                    Text(
                                                        text = "设备重启后防火墙链重置，可一键重新拦截",
                                                        style = SlackWaterType.Meta
                                                    )
                                                }
                                                Spacer(Modifier.width(8.dp))
                                                Button(
                                                    onClick = { restoreSavedNetworkRules() },
                                                    enabled = !restoringRules,
                                                    shape = RoundedCornerShape(SlackWaterRadii.Button),
                                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                                    colors = ButtonDefaults.buttonColors(
                                                        containerColor = SlackWaterColors.Blue,
                                                        contentColor = Color.White
                                                    )
                                                ) {
                                                    Text(
                                                        text = if (restoringRules) "恢复中…" else "恢复",
                                                        style = SlackWaterType.Button
                                                    )
                                                }
                                            }
                                        }
                                    }
                                    Spacer(Modifier.height(4.dp))
                                }

                                if (networkLoading && networkApps.isEmpty()) {
                                    Box(
                                        modifier = Modifier.weight(1f).fillMaxWidth(),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            CircularProgressIndicator(
                                                color = SlackWaterColors.Blue,
                                                strokeWidth = 2.5.dp,
                                                modifier = Modifier.size(28.dp)
                                            )
                                            Spacer(Modifier.height(10.dp))
                                            Text("正在扫描已安装联网应用…", style = SlackWaterType.Meta)
                                        }
                                    }
                                } else if (filteredNetworkApps.isEmpty()) {
                                    EmptyStateCard(
                                        title = if (networkOnlyBlocked) "暂无已禁网应用" else "未找到匹配应用",
                                        subtitle = if (networkOnlyBlocked) {
                                            "点击应用右侧开关即可关闭其联网权限"
                                        } else {
                                            "尝试修改关键词或切换「含系统应用」"
                                        }
                                    )
                                } else {
                                    LazyColumn(
                                        state = networkListState,
                                        modifier = Modifier.weight(1f),
                                        contentPadding = PaddingValues(
                                            start = SlackWaterSpacing.Margin,
                                            end = SlackWaterSpacing.Margin,
                                            top = 4.dp,
                                            bottom = 16.dp
                                        )
                                    ) {
                                        itemsIndexed(filteredNetworkApps, key = { _, it -> it.packageName }) { index, app ->
                                            NetworkAppRow(
                                                app = app,
                                                isFirst = index == 0,
                                                isLast = index == filteredNetworkApps.lastIndex,
                                                isBusy = app.packageName in togglingPackages,
                                                shizukuEnabled = shizukuAvailable,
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

                3 -> PrivacyAuditScreen(
                    events = visibleEvents,
                    onBack = null,
                    onSelectApp = { detailPackage = it }
                )

                else -> SettingsScreen(
                    monitorStatus = monitorStatus,
                    shizukuReady = shizukuReady,
                    shizukuGranted = shizukuGranted,
                    totalSavedEvents = events.size,
                    onBack = null,
                    onToggleIgnoreSystem = onToggleIgnoreSystem,
                    onToggleHideRejected = onToggleHideRejected,
                    onToggleNotifyBgOnly = onToggleNotifyBgOnly,
                    onToggleAutoStart = onToggleAutoStart,
                    onRequestClearAll = { showClearDialog = true }
                )
            }
        }
    }
}

private fun computeTodayHourlyCounts(events: List<PermEventEntity>): List<Int> {
    val buckets = IntArray(24)
    val startOfDay = Calendar.getInstance().apply {
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }.timeInMillis
    val cal = Calendar.getInstance()
    for (ev in events) {
        if (ev.accessTime >= startOfDay) {
            cal.timeInMillis = ev.accessTime
            val h = cal.get(Calendar.HOUR_OF_DAY).coerceIn(0, 23)
            buckets[h]++
        }
    }
    return buckets.toList()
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
private fun SlackWaterTopBar(
    title: String,
    isRunning: Boolean,
    showClear: Boolean,
    showRefresh: Boolean,
    collapseProgress: Float,
    onToggleCollapse: () -> Unit,
    onClearClick: () -> Unit,
    onRefreshClick: () -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth().background(SlackWaterColors.Canvas)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(SlackWaterSpacing.TopBar)
                .padding(horizontal = 8.dp)
        ) {
            IconButton(
                onClick = onToggleCollapse,
                modifier = Modifier.align(Alignment.CenterStart)
            ) {
                Icon(
                    imageVector = Icons.Rounded.KeyboardArrowUp,
                    contentDescription = if (collapseProgress > 0.5f) "展开仪表盘" else "收起仪表盘",
                    tint = SlackWaterColors.Blue,
                    modifier = Modifier
                        .size(22.dp)
                        .graphicsLayer { rotationZ = 180f * collapseProgress }
                )
            }

            Text(
                text = title,
                fontSize = 17.sp,
                fontWeight = FontWeight.SemiBold,
                color = SlackWaterColors.Ink,
                modifier = Modifier
                    .align(Alignment.Center)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onToggleCollapse
                    )
            )

            if (showClear) {
                IconButton(
                    onClick = onClearClick,
                    modifier = Modifier.align(Alignment.CenterEnd)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = "清空记录",
                        tint = SlackWaterColors.Blue,
                        modifier = Modifier.size(20.dp)
                    )
                }
            } else if (showRefresh) {
                IconButton(
                    onClick = onRefreshClick,
                    modifier = Modifier.align(Alignment.CenterEnd)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = "刷新",
                        tint = SlackWaterColors.Blue,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
        HorizontalDivider(thickness = SlackWaterSpacing.HairlineWidth, color = SlackWaterColors.Hairline)
    }
}

@Composable
private fun InstrumentHeroSection(
    monitorStatus: MonitorStatus,
    shizukuReady: Boolean,
    shizukuGranted: Boolean,
    totalCount: Int,
    bgCount: Int,
    appCount: Int,
    onToggleMonitor: () -> Unit,
    onMetricClick: (MetricDetailType) -> Unit
) {
    val isActive = monitorStatus.isRunning
    val canToggle = shizukuReady && shizukuGranted
    val dateText = remember {
        SimpleDateFormat("今天 · M月d日", Locale.CHINA).format(Date())
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = SlackWaterSpacing.Margin, vertical = 10.dp)
    ) {
        // Subtle centered date line (Slack Water signature)
        Text(
            text = dateText,
            style = SlackWaterType.Meta,
            color = SlackWaterColors.Text,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )

        Spacer(Modifier.height(6.dp))

        // Giant neutral figure + 42dp pale-blue circle action + 2-line state
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = totalCount.toString(),
                style = SlackWaterType.Figure
            )

            Spacer(Modifier.width(12.dp))

            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(if (canToggle) SlackWaterColors.BlueTint else SlackWaterColors.Hairline)
                    .clickable(enabled = canToggle, onClick = onToggleMonitor),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isActive) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                    contentDescription = if (isActive) "停止监控" else "开始监控",
                    tint = if (canToggle) SlackWaterColors.Blue else SlackWaterColors.Tertiary,
                    modifier = Modifier.size(22.dp)
                )
            }

            Spacer(Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = when {
                        isActive && monitorStatus.isShizukuBound -> "实时监控运行中"
                        isActive -> "正在连接 Shizuku…"
                        else -> "监控已暂停"
                    },
                    style = SlackWaterType.CardTitle,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = monitorStatus.lastError ?: when {
                        !shizukuReady -> "请先启动 Shizuku 服务"
                        !shizukuGranted -> "需要授予 Shizuku 权限"
                        isActive && monitorStatus.notifyBackgroundOnly -> "后台静默提醒 · 前台仅记录"
                        isActive -> "高危敏感调用实时通知"
                        else -> "点击左侧按钮开始守护"
                    },
                    style = SlackWaterType.Meta,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Spacer(Modifier.height(10.dp))
        HorizontalDivider(
            modifier = Modifier.padding(horizontal = 4.dp),
            thickness = SlackWaterSpacing.HairlineWidth,
            color = SlackWaterColors.Hairline
        )
        Spacer(Modifier.height(8.dp))

        // 3-part horizontal telemetry strip separated by 16dp vertical hairlines
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TelemetryStripItem(
                dotColor = SlackWaterColors.Blue,
                label = "总调用",
                value = "$totalCount",
                onClick = { onMetricClick(MetricDetailType.TOTAL_CALLS) },
                modifier = Modifier.weight(1f)
            )
            Box(
                modifier = Modifier
                    .width(SlackWaterSpacing.HairlineWidth)
                    .height(16.dp)
                    .background(SlackWaterColors.Hairline)
            )
            TelemetryStripItem(
                dotColor = if (bgCount > 0) SlackWaterColors.NowRed else SlackWaterColors.Tertiary,
                label = "后台",
                value = "$bgCount",
                onClick = { onMetricClick(MetricDetailType.BACKGROUND_CALLS) },
                modifier = Modifier.weight(1f)
            )
            Box(
                modifier = Modifier
                    .width(SlackWaterSpacing.HairlineWidth)
                    .height(16.dp)
                    .background(SlackWaterColors.Hairline)
            )
            TelemetryStripItem(
                dotColor = SlackWaterColors.Curve,
                label = "应用",
                value = "$appCount",
                onClick = { onMetricClick(MetricDetailType.INVOLVED_APPS) },
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun TelemetryStripItem(
    dotColor: Color,
    label: String,
    value: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(SlackWaterRadii.Chip))
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp, horizontal = 6.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(7.dp)
                .clip(CircleShape)
                .background(dotColor)
        )
        Spacer(Modifier.width(6.dp))
        Text(text = value, style = SlackWaterType.Time)
        Spacer(Modifier.width(4.dp))
        Text(text = label, style = SlackWaterType.Meta)
    }
}

@Composable
private fun HourlyActivityCurve(
    hourlyCounts: List<Int>,
    isRunning: Boolean
) {
    val currentHour = remember { Calendar.getInstance().get(Calendar.HOUR_OF_DAY).coerceIn(0, 23) }
    val pulseAlpha = if (isRunning) {
        val transition = rememberInfiniteTransition(label = "nowDot")
        transition.animateFloat(
            initialValue = 0.65f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(1100), RepeatMode.Reverse),
            label = "nowAlpha"
        ).value
    } else {
        0.7f
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(92.dp)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val topPad = 14.dp.toPx()
            val bottomAxisY = h - 20.dp.toPx()
            val usableH = (bottomAxisY - topPad).coerceAtLeast(12f)
            val smoothed = List(24) { hr ->
                val prev = hourlyCounts.getOrElse((hr - 1).coerceAtLeast(0)) { 0 }.toFloat()
                val curr = hourlyCounts.getOrElse(hr) { 0 }.toFloat()
                val next = hourlyCounts.getOrElse((hr + 1).coerceAtMost(23)) { 0 }.toFloat()
                prev * 0.2f + curr * 0.6f + next * 0.2f
            }
            val maxVal = (smoothed.maxOrNull() ?: 0f).coerceAtLeast(2f)

            val points = List(24) { hr ->
                val x = (hr / 23f) * w
                val normalized = (smoothed[hr] / maxVal).coerceIn(0f, 1f)
                val y = bottomAxisY - (normalized * usableH * 0.72f + usableH * 0.24f)
                Offset(x, y)
            }

            fun buildSmoothPath(pts: List<Offset>): Path {
                val p = Path()
                if (pts.isEmpty()) return p
                p.moveTo(pts.first().x, pts.first().y)
                for (i in 0 until pts.size - 1) {
                    val p0 = pts[i]
                    val p1 = pts[i + 1]
                    val cx = (p0.x + p1.x) / 2f
                    p.cubicTo(cx, p0.y, cx, p1.y, p1.x, p1.y)
                }
                return p
            }

            val fullCurve = buildSmoothPath(points)
            val fillPath = Path().apply {
                addPath(fullCurve)
                lineTo(w, h)
                lineTo(0f, h)
                close()
            }

            // Sea-blue wash fill edge-to-edge fading cleanly into canvas
            drawPath(
                path = fillPath,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        SlackWaterColors.FillTop,
                        SlackWaterColors.FillBottom,
                        SlackWaterColors.Canvas
                    ),
                    startY = topPad,
                    endY = h
                )
            )

            // Past curve (lighter blue) + recent curve (deep marine blue)
            val pastPts = points.take((currentHour + 1).coerceIn(2, 24))
            val futurePts = points.drop(currentHour.coerceIn(0, 22))
            if (pastPts.size >= 2) {
                drawPath(
                    path = buildSmoothPath(pastPts),
                    color = SlackWaterColors.CurvePast,
                    style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                )
            }
            if (futurePts.size >= 2) {
                drawPath(
                    path = buildSmoothPath(futurePts),
                    color = SlackWaterColors.Curve,
                    style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                )
            }

            // Subtle dashed axis line
            drawLine(
                color = SlackWaterColors.CurvePast.copy(alpha = 0.45f),
                start = Offset(0f, bottomAxisY),
                end = Offset(w, bottomAxisY),
                strokeWidth = 1.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f))
            )

            // Single signature red "now" dot with crisp white ring
            val nowPt = points[currentHour]
            drawCircle(
                color = Color.White,
                radius = 6.5.dp.toPx(),
                center = nowPt
            )
            drawCircle(
                color = SlackWaterColors.NowRed.copy(alpha = pulseAlpha),
                radius = 4.5.dp.toPx(),
                center = nowPt
            )
        }

        // Minimal hour axis labels
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .padding(horizontal = 12.dp, vertical = 2.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            listOf("00:00", "06:00", "12:00", "18:00", "24:00").forEach { hrLabel ->
                Text(
                    text = hrLabel,
                    style = TextStyle(
                        fontSize = 10.sp,
                        color = SlackWaterColors.Curve.copy(alpha = 0.72f),
                        fontFeatureSettings = "tnum"
                    )
                )
            }
        }
    }
}

@Composable
private fun CollapsedStatusStrip(
    monitorStatus: MonitorStatus,
    shizukuEnabled: Boolean,
    totalCount: Int,
    bgCount: Int,
    appCount: Int,
    onToggleMonitor: () -> Unit,
    onMetricClick: (MetricDetailType) -> Unit,
    onExpand: () -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth().background(SlackWaterColors.Sheet)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onExpand)
                .padding(horizontal = SlackWaterSpacing.Margin, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(if (monitorStatus.isRunning) SlackWaterColors.NowRed else SlackWaterColors.Tertiary)
            )
            Spacer(Modifier.width(8.dp))
            Row(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "总 $totalCount",
                    style = SlackWaterType.Cell,
                    modifier = Modifier.clickable { onMetricClick(MetricDetailType.TOTAL_CALLS) }
                )
                Text(
                    text = "后台 $bgCount",
                    style = SlackWaterType.Cell,
                    color = if (bgCount > 0) SlackWaterColors.LowRed else SlackWaterColors.Secondary,
                    modifier = Modifier.clickable { onMetricClick(MetricDetailType.BACKGROUND_CALLS) }
                )
                Text(
                    text = "应用 $appCount",
                    style = SlackWaterType.Cell,
                    color = SlackWaterColors.Secondary,
                    modifier = Modifier.clickable { onMetricClick(MetricDetailType.INVOLVED_APPS) }
                )
            }
            Text(
                text = if (monitorStatus.isRunning) "停止" else "开始",
                style = SlackWaterType.Button,
                color = if (shizukuEnabled) SlackWaterColors.Blue else SlackWaterColors.Tertiary,
                modifier = Modifier
                    .clip(RoundedCornerShape(SlackWaterRadii.Chip))
                    .clickable(enabled = shizukuEnabled, onClick = onToggleMonitor)
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            )
        }
        HorizontalDivider(thickness = SlackWaterSpacing.HairlineWidth, color = SlackWaterColors.Hairline)
    }
}

@Composable
private fun SlackWaterBottomTabBar(
    selectedTab: Int,
    blockedNetCount: Int,
    onSelect: (Int) -> Unit
) {
    val tabs = listOf(
        Triple("动态", Icons.Rounded.Schedule, 0),
        Triple("应用", Icons.Rounded.Apps, 1),
        Triple(if (blockedNetCount > 0) "联网($blockedNetCount)" else "联网", Icons.Rounded.Public, 2),
        Triple("审计", Icons.Rounded.BarChart, 3),
        Triple("设置", Icons.Rounded.Settings, 4)
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(SlackWaterColors.TabBar)
            .navigationBarsPadding()
    ) {
        HorizontalDivider(thickness = SlackWaterSpacing.HairlineWidth, color = SlackWaterColors.Hairline)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(SlackWaterSpacing.TabBarHeight),
            verticalAlignment = Alignment.CenterVertically
        ) {
            tabs.forEach { (label, icon, index) ->
                val selected = selectedTab == index
                val tint = if (selected) SlackWaterColors.Blue else SlackWaterColors.TabInactive
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = { onSelect(index) }
                        )
                        .padding(vertical = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = label,
                        tint = tint,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(Modifier.height(3.dp))
                    Text(
                        text = label,
                        style = SlackWaterType.Tab,
                        color = tint,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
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
            .padding(horizontal = SlackWaterSpacing.Margin, vertical = 6.dp),
        shape = RoundedCornerShape(SlackWaterRadii.Banner),
        color = SlackWaterColors.BannerTint
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = when {
                        !shizukuReady -> "请先启动 Shizuku"
                        !shizukuGranted -> "需要 Shizuku 授权"
                        else -> "建议开启通知权限以接收后台提醒"
                    },
                    style = SlackWaterType.Cell,
                    color = SlackWaterColors.Ink
                )
            }
            if (shizukuReady && !shizukuGranted) {
                Button(
                    onClick = onRequestShizuku,
                    shape = RoundedCornerShape(SlackWaterRadii.Button),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SlackWaterColors.Blue,
                        contentColor = Color.White
                    )
                ) {
                    Text("授权", style = SlackWaterType.Button)
                }
            } else if (!notifGranted) {
                Button(
                    onClick = onRequestNotification,
                    shape = RoundedCornerShape(SlackWaterRadii.Button),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SlackWaterColors.Blue,
                        contentColor = Color.White
                    )
                ) {
                    Text("开启", style = SlackWaterType.Button)
                }
            }
        }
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
            .padding(horizontal = SlackWaterSpacing.Margin, vertical = 6.dp)
            .clip(RoundedCornerShape(SlackWaterRadii.Control))
            .background(SlackWaterColors.Surface)
            .border(SlackWaterSpacing.HairlineWidth, SlackWaterColors.Hairline, RoundedCornerShape(SlackWaterRadii.Control))
            .padding(horizontal = 12.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Rounded.Search,
            contentDescription = null,
            tint = SlackWaterColors.Tertiary,
            modifier = Modifier.size(17.dp)
        )
        Spacer(Modifier.width(8.dp))
        Box(modifier = Modifier.weight(1f)) {
            if (query.isEmpty()) {
                Text(
                    text = placeholder,
                    style = SlackWaterType.Meta,
                    color = SlackWaterColors.Tertiary
                )
            }
            BasicTextField(
                value = query,
                onValueChange = onQueryChange,
                singleLine = true,
                textStyle = TextStyle(color = SlackWaterColors.Ink, fontSize = 13.5.sp),
                cursorBrush = SolidColor(SlackWaterColors.Blue),
                modifier = Modifier.fillMaxWidth()
            )
        }
        if (query.isNotEmpty()) {
            Icon(
                imageVector = Icons.Rounded.Close,
                contentDescription = "清除",
                tint = SlackWaterColors.Tertiary,
                modifier = Modifier
                    .size(17.dp)
                    .clickable { onQueryChange("") }
            )
        }
    }
}

@Composable
private fun FilterChipPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val bg = if (selected) SlackWaterColors.BlueTint else SlackWaterColors.Surface
    val fg = if (selected) SlackWaterColors.Blue else SlackWaterColors.Secondary
    val borderColor = if (selected) Color.Transparent else SlackWaterColors.Hairline

    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(SlackWaterRadii.Chip))
            .background(bg)
            .border(SlackWaterSpacing.HairlineWidth, borderColor, RoundedCornerShape(SlackWaterRadii.Chip))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            color = fg
        )
    }
}

private fun groupedRowShape(isFirst: Boolean, isLast: Boolean): RoundedCornerShape {
    val r = SlackWaterRadii.Card
    return RoundedCornerShape(
        topStart = if (isFirst) r else 0.dp,
        topEnd = if (isFirst) r else 0.dp,
        bottomStart = if (isLast) r else 0.dp,
        bottomEnd = if (isLast) r else 0.dp
    )
}

@Composable
private fun TimelineEventRow(
    event: PermEventEntity,
    isFirst: Boolean,
    isLast: Boolean,
    onClick: () -> Unit
) {
    val appIcon = rememberAppIcon(event.packageName)
    val isBackground = event.procState.startsWith("后台")
    val timeLabel = remember(event.accessTime) { formatRelativeTime(event.accessTime) }
    val shape = groupedRowShape(isFirst, isLast)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(SlackWaterColors.Surface)
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Clean app icon without colored background box clichés
            if (appIcon != null) {
                Image(
                    bitmap = appIcon,
                    contentDescription = event.appName,
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(9.dp))
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(9.dp))
                        .background(SlackWaterColors.Canvas),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Android,
                        contentDescription = null,
                        tint = SlackWaterColors.Tertiary,
                        modifier = Modifier.size(18.dp)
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
                        style = SlackWaterType.Row,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = timeLabel,
                        style = SlackWaterType.Meta.copy(
                            color = SlackWaterColors.Tertiary,
                            fontFeatureSettings = "tnum"
                        )
                    )
                }

                Spacer(Modifier.height(3.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    // Slack Water signature tiny indicator dot: red for background, blue for foreground
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(if (isBackground) SlackWaterColors.LowRed else SlackWaterColors.HighBlue)
                    )
                    Text(
                        text = "${event.opLabel} · ${event.procState}",
                        style = SlackWaterType.Meta,
                        color = SlackWaterColors.Secondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (event.isRejected) {
                        StatusChip("已拒绝", SlackWaterColors.AmberTint, SlackWaterColors.AmberInk)
                    }
                    if (event.isRunning) {
                        StatusChip("使用中", SlackWaterColors.MintTint, SlackWaterColors.MintInk)
                    }
                }
            }

            Spacer(Modifier.width(4.dp))
            Icon(
                imageVector = Icons.Rounded.ChevronRight,
                contentDescription = null,
                tint = SlackWaterColors.Tertiary,
                modifier = Modifier.size(16.dp)
            )
        }

        if (!isLast) {
            HorizontalDivider(
                modifier = Modifier.padding(start = 62.dp),
                thickness = SlackWaterSpacing.HairlineWidth,
                color = SlackWaterColors.Hairline
            )
        }
    }
}

@Composable
private fun AppSummaryRow(
    summary: AppPermSummary,
    isFirst: Boolean,
    isLast: Boolean,
    onClick: () -> Unit
) {
    val appIcon = rememberAppIcon(summary.packageName)
    val timeLabel = remember(summary.latestTime) { formatRelativeTime(summary.latestTime) }
    val shape = groupedRowShape(isFirst, isLast)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(SlackWaterColors.Surface)
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (appIcon != null) {
                Image(
                    bitmap = appIcon,
                    contentDescription = summary.appName,
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(9.dp))
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(9.dp))
                        .background(SlackWaterColors.Canvas),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Android,
                        contentDescription = null,
                        tint = SlackWaterColors.Tertiary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Spacer(Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = summary.appName,
                    style = SlackWaterType.Row,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "最近活跃 $timeLabel",
                    style = SlackWaterType.Meta,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(Modifier.width(8.dp))
            Text(
                text = "${summary.totalCount} 次",
                style = SlackWaterType.Time,
                color = SlackWaterColors.Ink
            )
            Spacer(Modifier.width(4.dp))
            Icon(
                imageVector = Icons.Rounded.ChevronRight,
                contentDescription = null,
                tint = SlackWaterColors.Tertiary,
                modifier = Modifier.size(16.dp)
            )
        }

        if (!isLast) {
            HorizontalDivider(
                modifier = Modifier.padding(start = 62.dp),
                thickness = SlackWaterSpacing.HairlineWidth,
                color = SlackWaterColors.Hairline
            )
        }
    }
}

@Composable
private fun NetworkAppRow(
    app: NetworkAppInfo,
    isFirst: Boolean,
    isLast: Boolean,
    isBusy: Boolean,
    shizukuEnabled: Boolean,
    onToggleNetwork: (Boolean) -> Unit,
    onClick: () -> Unit
) {
    val appIcon = rememberAppIcon(app.packageName)
    val shape = groupedRowShape(isFirst, isLast)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(SlackWaterColors.Surface)
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (appIcon != null) {
                Image(
                    bitmap = appIcon,
                    contentDescription = app.appName,
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(9.dp))
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(9.dp))
                        .background(SlackWaterColors.Canvas),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Public,
                        contentDescription = null,
                        tint = SlackWaterColors.Tertiary,
                        modifier = Modifier.size(18.dp)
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
                        style = SlackWaterType.Row,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (app.isSystemApp) {
                        StatusChip("系统", SlackWaterColors.Canvas, SlackWaterColors.Secondary)
                    }
                    if (app.isNetworkBlocked) {
                        StatusChip("已禁网", SlackWaterColors.AlertTint, SlackWaterColors.AlertInk)
                    }
                }
                Spacer(Modifier.height(2.dp))
                Text(
                    text = app.packageName,
                    style = SlackWaterType.Meta,
                    color = SlackWaterColors.Tertiary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(Modifier.width(8.dp))

            Switch(
                checked = !app.isNetworkBlocked,
                enabled = shizukuEnabled && !isBusy,
                onCheckedChange = onToggleNetwork,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color.White,
                    checkedTrackColor = SlackWaterColors.Blue,
                    uncheckedThumbColor = Color.White,
                    uncheckedTrackColor = SlackWaterColors.Hairline,
                    uncheckedBorderColor = Color.Transparent,
                    disabledCheckedThumbColor = Color.White,
                    disabledCheckedTrackColor = SlackWaterColors.Blue.copy(alpha = 0.65f),
                    disabledUncheckedThumbColor = Color.White,
                    disabledUncheckedTrackColor = SlackWaterColors.Hairline.copy(alpha = 0.65f),
                    disabledUncheckedBorderColor = Color.Transparent
                )
            )
        }

        if (!isLast) {
            HorizontalDivider(
                modifier = Modifier.padding(start = 62.dp),
                thickness = SlackWaterSpacing.HairlineWidth,
                color = SlackWaterColors.Hairline
            )
        }
    }
}

@Composable
internal fun StatusChip(text: String, bg: Color, fg: Color) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(SlackWaterRadii.Chip))
            .background(bg)
            .padding(horizontal = 6.dp, vertical = 2.dp)
    ) {
        Text(
            text = text,
            fontSize = 10.5.sp,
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
            Icon(
                imageVector = Icons.Rounded.Shield,
                contentDescription = null,
                tint = SlackWaterColors.Tertiary,
                modifier = Modifier.size(32.dp)
            )
            Spacer(Modifier.height(10.dp))
            Text(text = title, style = SlackWaterType.CardTitle)
            Spacer(Modifier.height(4.dp))
            Text(text = subtitle, style = SlackWaterType.Meta)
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
                                "系统不支持将「${ev.opLabel}」设为「${mode.label}」，当前仍为「$actualLabel」"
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

    Scaffold(containerColor = SlackWaterColors.Canvas) { innerPadding ->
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
                    .height(SlackWaterSpacing.TopBar)
                    .padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "返回",
                        tint = SlackWaterColors.Blue
                    )
                }
                Text(text = type.title, style = SlackWaterType.CardTitle)
            }
            HorizontalDivider(thickness = SlackWaterSpacing.HairlineWidth, color = SlackWaterColors.Hairline)

            // Summary strip card
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = SlackWaterSpacing.Margin, vertical = 10.dp),
                shape = RoundedCornerShape(SlackWaterRadii.Card),
                color = SlackWaterColors.Surface,
                border = BorderStroke(SlackWaterSpacing.HairlineWidth, SlackWaterColors.CardEdge)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp, horizontal = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    when (type) {
                        MetricDetailType.TOTAL_CALLS -> {
                            DetailStatCell("总调用", "${events.size}", Modifier.weight(1f))
                            VerticalRule()
                            DetailStatCell("后台触发", "$bgCount", Modifier.weight(1f), alert = bgCount > 0)
                            VerticalRule()
                            DetailStatCell("涉及应用", "${summaries.size}", Modifier.weight(1f))
                        }
                        MetricDetailType.BACKGROUND_CALLS -> {
                            DetailStatCell("后台触发", "${scopedEvents.size}", Modifier.weight(1f), alert = scopedEvents.isNotEmpty())
                            VerticalRule()
                            DetailStatCell("涉及应用", "$bgAppCount", Modifier.weight(1f))
                            VerticalRule()
                            DetailStatCell("权限类别", "${categoryCounts.size}", Modifier.weight(1f))
                        }
                        MetricDetailType.INVOLVED_APPS -> {
                            DetailStatCell("涉及应用", "${summaries.size}", Modifier.weight(1f))
                            VerticalRule()
                            DetailStatCell("总调用", "${events.size}", Modifier.weight(1f))
                            VerticalRule()
                            DetailStatCell("后台触发", "$bgCount", Modifier.weight(1f), alert = bgCount > 0)
                        }
                    }
                }
            }

            if (type != MetricDetailType.INVOLVED_APPS && categoryCounts.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = SlackWaterSpacing.Margin, vertical = 2.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FilterChipPill(
                        label = "全部 (${scopedEvents.size})",
                        selected = selectedCategory == null,
                        onClick = { selectedCategory = null }
                    )
                    categoryCounts.forEach { (cat, count) ->
                        FilterChipPill(
                            label = "$cat · $count",
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = if (selectedCategory == cat) null else cat }
                        )
                    }
                }
            } else if (type == MetricDetailType.INVOLVED_APPS && summaries.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = SlackWaterSpacing.Margin, vertical = 2.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FilterChipPill("按调用次数", sortByCount) { sortByCount = true }
                    FilterChipPill("按最近活跃", !sortByCount) { sortByCount = false }
                }
            }

            Spacer(Modifier.height(6.dp))

            if (type == MetricDetailType.INVOLVED_APPS) {
                if (sortedSummaries.isEmpty()) {
                    EmptyStateCard("暂无涉及应用", "开始监控后，触发敏感权限的应用会显示在这里")
                } else {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(horizontal = SlackWaterSpacing.Margin, vertical = 6.dp)
                    ) {
                        itemsIndexed(sortedSummaries, key = { _, it -> it.packageName }) { index, summary ->
                            AppSummaryRow(
                                summary = summary,
                                isFirst = index == 0,
                                isLast = index == sortedSummaries.lastIndex,
                                onClick = { onSelectApp(summary) }
                            )
                        }
                    }
                }
            } else {
                if (filteredEvents.isEmpty()) {
                    EmptyStateCard(
                        title = if (type == MetricDetailType.BACKGROUND_CALLS) "暂无后台触发记录" else "暂无调用记录",
                        subtitle = if (type == MetricDetailType.BACKGROUND_CALLS) "当前没有后台敏感权限调用" else "敏感权限调用记录会实时显示在这里"
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(horizontal = SlackWaterSpacing.Margin, vertical = 6.dp)
                    ) {
                        itemsIndexed(filteredEvents, key = { _, it -> it.id }) { index, item ->
                            TimelineEventRow(
                                event = item,
                                isFirst = index == 0,
                                isLast = index == filteredEvents.lastIndex,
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
private fun VerticalRule() {
    Box(
        modifier = Modifier
            .width(SlackWaterSpacing.HairlineWidth)
            .height(24.dp)
            .background(SlackWaterColors.Hairline)
    )
}

@Composable
private fun DetailStatCell(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    alert: Boolean = false
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            style = SlackWaterType.Section.copy(
                color = if (alert) SlackWaterColors.NowRed else SlackWaterColors.Ink,
                fontFeatureSettings = "tnum"
            )
        )
        Spacer(Modifier.height(2.dp))
        Text(text = label, style = SlackWaterType.Meta)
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
    val triggerCountByOp = remember(events) { events.groupingBy { it.opName }.eachCount() }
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

    LaunchedEffect(summary.packageName, shizukuEnabled) {
        if (shizukuEnabled) {
            opsLoading = true
            AppOpsController.getPackageOps(summary.packageName).onSuccess { map ->
                opModes = map
            }
            opsLoading = false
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
                                "系统不支持将「${op.label}」设为「${mode.label}」，当前仍为「$actualLabel」"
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

    Scaffold(containerColor = SlackWaterColors.Canvas) { innerPadding ->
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
                    .height(SlackWaterSpacing.TopBar)
                    .padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "返回",
                        tint = SlackWaterColors.Blue
                    )
                }
                if (appIcon != null) {
                    Image(
                        bitmap = appIcon,
                        contentDescription = summary.appName,
                        modifier = Modifier
                            .size(28.dp)
                            .clip(RoundedCornerShape(7.dp))
                    )
                    Spacer(Modifier.width(8.dp))
                }
                Text(
                    text = summary.appName,
                    style = SlackWaterType.CardTitle,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                TextButton(onClick = { openAppPermissionSettings(context, summary.packageName) }) {
                    Text("系统设置", color = SlackWaterColors.Blue, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                }
            }
            HorizontalDivider(thickness = SlackWaterSpacing.HairlineWidth, color = SlackWaterColors.Hairline)

            // App overview card
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = SlackWaterSpacing.Margin, vertical = 10.dp),
                shape = RoundedCornerShape(SlackWaterRadii.Card),
                color = SlackWaterColors.Surface,
                border = BorderStroke(SlackWaterSpacing.HairlineWidth, SlackWaterColors.CardEdge)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        DetailStatCell("总调用", "${events.size}", Modifier.weight(1f))
                        VerticalRule()
                        DetailStatCell("后台调用", "$bgCount", Modifier.weight(1f), alert = bgCount > 0)
                        VerticalRule()
                        DetailStatCell("涉及权限", "${opCounts.size}", Modifier.weight(1f))
                    }

                    if (opCounts.isNotEmpty()) {
                        Spacer(Modifier.height(10.dp))
                        HorizontalDivider(thickness = SlackWaterSpacing.HairlineWidth, color = SlackWaterColors.Hairline)
                        Spacer(Modifier.height(10.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            opCounts.forEach { (opName, labelAndCat, count) ->
                                val (opLabel, _) = labelAndCat
                                val opInfo = SensitiveOps.BY_NAME[opName]
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(SlackWaterRadii.Chip))
                                        .background(SlackWaterColors.BlueTint)
                                        .clickable(enabled = opInfo != null) {
                                            if (opInfo != null) editingOp = opInfo
                                        }
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = "$opLabel ×$count",
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = SlackWaterColors.Curve
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Sub-tab selector
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = SlackWaterSpacing.Margin, vertical = 2.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                FilterChipPill("调用记录 (${events.size})", detailTab == 0) { detailTab = 0 }
                FilterChipPill("AppOps 单项拦截", detailTab == 1) { detailTab = 1 }
            }

            Spacer(Modifier.height(6.dp))

            if (detailTab == 0) {
                if (events.isEmpty()) {
                    EmptyStateCard("暂无可见记录", "该应用当前没有符合筛选条件的调用记录")
                } else {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(horizontal = SlackWaterSpacing.Margin, vertical = 6.dp)
                    ) {
                        itemsIndexed(events, key = { _, it -> it.id }) { index, item ->
                            TimelineEventRow(
                                event = item,
                                isFirst = index == 0,
                                isLast = index == events.lastIndex,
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
                    contentPadding = PaddingValues(horizontal = SlackWaterSpacing.Margin, vertical = 6.dp)
                ) {
                    if (!shizukuEnabled) {
                        item(key = "shizuku_hint") {
                            Surface(
                                shape = RoundedCornerShape(SlackWaterRadii.Banner),
                                color = SlackWaterColors.BannerTint,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 8.dp)
                            ) {
                                Text(
                                    text = "需要 Shizuku 授权后才能直接修改 AppOps 拦截模式",
                                    style = SlackWaterType.Meta,
                                    color = SlackWaterColors.Ink,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                                )
                            }
                        }
                    }
                    itemsIndexed(sortedOps, key = { _, it -> it.opName }) { index, opInfo ->
                        AppOpControlRow(
                            opInfo = opInfo,
                            triggerCount = triggerCountByOp[opInfo.opName] ?: 0,
                            modeRaw = opModes[opInfo.opName],
                            isFirst = index == 0,
                            isLast = index == sortedOps.lastIndex,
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
    isFirst: Boolean,
    isLast: Boolean,
    isBusy: Boolean,
    onClick: () -> Unit
) {
    val mode = AppOpMode.fromRaw(modeRaw)
    val (modeText, modeBg, modeFg) = when (mode) {
        AppOpMode.IGNORE -> Triple("已拦截", SlackWaterColors.AlertTint, SlackWaterColors.AlertInk)
        AppOpMode.FOREGROUND -> Triple("仅前台", SlackWaterColors.BlueTint, SlackWaterColors.Curve)
        AppOpMode.ALLOW -> Triple("已允许", SlackWaterColors.MintTint, SlackWaterColors.MintInk)
        AppOpMode.DEFAULT -> Triple("默认", SlackWaterColors.Canvas, SlackWaterColors.Secondary)
    }
    val shape = groupedRowShape(isFirst, isLast)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(SlackWaterColors.Surface)
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = iconForCategory(opInfo.category.label),
                contentDescription = null,
                tint = SlackWaterColors.Secondary,
                modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = opInfo.label,
                        style = SlackWaterType.Row,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (triggerCount > 0) {
                        StatusChip("×$triggerCount", SlackWaterColors.BlueTint, SlackWaterColors.Curve)
                    }
                }
                Text(
                    text = opInfo.opName,
                    fontSize = 11.sp,
                    color = SlackWaterColors.Tertiary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(Modifier.width(8.dp))
            if (isBusy) {
                CircularProgressIndicator(
                    color = SlackWaterColors.Blue,
                    strokeWidth = 2.dp,
                    modifier = Modifier.size(16.dp)
                )
            } else {
                StatusChip(modeText, modeBg, modeFg)
                Spacer(Modifier.width(4.dp))
                Icon(
                    imageVector = Icons.Rounded.ChevronRight,
                    contentDescription = null,
                    tint = SlackWaterColors.Tertiary,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
        if (!isLast) {
            HorizontalDivider(
                modifier = Modifier.padding(start = 44.dp),
                thickness = SlackWaterSpacing.HairlineWidth,
                color = SlackWaterColors.Hairline
            )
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
        containerColor = SlackWaterColors.Surface,
        title = {
            Column {
                Text(text = opLabel, style = SlackWaterType.CardTitle)
                Spacer(Modifier.height(3.dp))
                Text(
                    text = "$appName · $opName",
                    fontSize = 12.sp,
                    color = SlackWaterColors.Secondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(4.dp))
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(SlackWaterRadii.Chip))
                        .background(SlackWaterColors.Canvas)
                        .clickable {
                            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                            cm?.setPrimaryClip(ClipData.newPlainText("packageName", packageName))
                            Toast.makeText(context, "已复制包名：$packageName", Toast.LENGTH_SHORT).show()
                        }
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = packageName,
                        fontSize = 11.5.sp,
                        color = SlackWaterColors.Text,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    Spacer(Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.Rounded.ContentCopy,
                        contentDescription = "复制包名",
                        tint = SlackWaterColors.Blue,
                        modifier = Modifier.size(13.dp)
                    )
                }
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(SlackWaterRadii.Control))
                        .background(SlackWaterColors.BannerTint)
                        .padding(horizontal = 10.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = "推荐「${recommendation.mode.label}」· ${recommendation.reason}",
                        fontSize = 12.sp,
                        color = SlackWaterColors.Ink
                    )
                }

                if (!shizukuEnabled) {
                    Text(
                        text = "未连接 Shizuku，无法直接修改 AppOps；可前往系统设置调整。",
                        style = SlackWaterType.Meta,
                        color = SlackWaterColors.AmberInk
                    )
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(SlackWaterRadii.Control))
                        .border(SlackWaterSpacing.HairlineWidth, SlackWaterColors.Hairline, RoundedCornerShape(SlackWaterRadii.Control))
                ) {
                    availableModes.forEachIndexed { idx, mode ->
                        val isSelected = !isLoadingMode && currentModeRaw != null && currentMode == mode
                        val isRecommended = recommendation.mode == mode
                        val rowBg = if (isSelected) SlackWaterColors.BlueTint.copy(alpha = 0.55f) else SlackWaterColors.Surface

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(rowBg)
                                .clickable(enabled = shizukuEnabled) { onSelectMode(mode) }
                                .padding(horizontal = 12.dp, vertical = 10.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = mode.label,
                                    style = SlackWaterType.Cell,
                                    color = if (shizukuEnabled) SlackWaterColors.Ink else SlackWaterColors.Tertiary
                                )
                                if (isRecommended) {
                                    StatusChip("推荐", SlackWaterColors.MintTint, SlackWaterColors.MintInk)
                                }
                                if (isSelected) {
                                    StatusChip("当前", SlackWaterColors.BlueTint, SlackWaterColors.Blue)
                                }
                            }
                            Spacer(Modifier.height(2.dp))
                            Text(text = mode.description, style = SlackWaterType.Meta)
                        }
                        if (idx < availableModes.lastIndex) {
                            HorizontalDivider(
                                thickness = SlackWaterSpacing.HairlineWidth,
                                color = SlackWaterColors.Hairline
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onOpenSystemSettings) {
                Text("系统设置", color = SlackWaterColors.Blue, fontWeight = FontWeight.SemiBold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("取消", color = SlackWaterColors.Secondary)
            }
        }
    )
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
        diff < 0 -> SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(timestamp))
        diff < 15_000L -> "刚刚"
        diff < 60_000L -> "${diff / 1000}秒前"
        diff < 3_600_000L -> "${diff / 60_000}分钟前"
        diff < 86_400_000L -> SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(timestamp))
        else -> SimpleDateFormat("M/d HH:mm", Locale.getDefault()).format(Date(timestamp))
    }
}
