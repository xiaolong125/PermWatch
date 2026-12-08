# PermWatch

Android 敏感权限实时监控与管控工具（基于 Shizuku + AppOps + 系统防火墙链，免 Root / 免 VPN）。

## 功能特性

### 1. 敏感权限实时监控
- 通过 Shizuku 特权 `UserService` 读取系统 `AppOps`，免 Root 持续监听其他应用在前台与后台调用敏感权限的行为。
- 支持高危权限实时通知提醒（相机、麦克风、定位、剪贴板、通讯录、短信、通话记录等），通知栏支持一键直达权限管理。
- 支持 **过滤系统核心应用** 与 **隐藏已被系统拒绝的试探记录**。

### 2. AppOps 单项权限直接拦截与智能推荐
- 在 **实时动态**、**统计二级页** 点击任意记录，或在 **应用详情页 → AppOps 单项拦截** 中，可直接通过 Shizuku 对 28 项敏感权限单独设置模式：
  - **静默拦截（`ignore`）**：拒绝并返回空数据，避免应用闪退
  - **仅前台允许（`foreground`）**：仅前台使用时放行，自动拦截后台静默调用
  - **始终允许（`allow`）**：前后台均放行
  - **恢复默认（`default`）**：重置回系统默认策略，并回读展示当前实际生效状态
- 内置 **按应用类型智能推荐策略**（地图导航、社交聊天、输入法、运动健康、购物外卖、金融支付、影像拍摄等），为每个权限自动标注推荐模式与理由。

### 3. 应用联网管控
- **联网管控** 标签页自动扫描所有声明了 `INTERNET` 权限的已安装应用，支持搜索、按「全部 / 已禁网 / 仅用户或含系统应用」筛选。
- 通过 Android 原生 `cmd connectivity`（`FIREWALL_CHAIN_OEM_DENY_3` 内核级防火墙链）一键关闭或恢复单个应用的联网权限（Wi-Fi 与移动数据同时生效），无需 Root 或占用 VPN 通道。
- 点击应用卡片也可快速跳转至系统权限设置页。

### 4. 统计视图与交互体验
- 顶部监控卡片支持 **全区域跟手滑动自动收起 / 展开**，浏览列表时自动腾出更大可视面积，精简态保留核心监控状态与计数。
- 顶部 **总调用 / 后台触发 / 涉及应用** 三个指标卡片均支持点击进入二级详情页，提供按权限类别筛选与按调用次数/最近活跃排序。
- 针对小米 / HyperOS 适配：第三方应用优先直达权限编辑页，Google Play 服务等系统应用自动回退到系统标准应用详情页。

## 使用前提
1. Android 8.0+（`minSdk 26`，联网管控防火墙链需 Android 13+ / 支持 `cmd connectivity set-chain3-enabled` 的系统）。
2. 已安装并启动 [Shizuku](https://shizuku.rikka.app/)，并在 PermWatch 中授予 Shizuku 权限。
3. 建议开启通知权限以接收实时高危权限提醒。

## 构建与安装

```bash
# 构建 Debug 包并安装到设备
./gradlew assembleDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk

# 构建 Release 包
./gradlew assembleRelease
```

最新预编译 APK 可在 [GitHub Releases](https://github.com/xiaolong125/PermWatch/releases) 下载。
