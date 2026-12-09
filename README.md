# PermWatch

Android 敏感权限实时监控与管控工具（基于 Shizuku + AppOps + 系统防火墙链，免 Root / 免 VPN）。

## 功能特性

### 1. 敏感权限实时监控与防打扰
- 通过 Shizuku 特权 `UserService` 读取系统 `AppOps`，免 Root 持续监听其他应用在前台与后台调用敏感权限的行为。
- 默认开启 **仅后台调用时弹窗提醒**：前台正常使用相机、定位等仅记录到时间线，不弹窗打扰；后台/服务静默调用高危权限时实时通知提醒。
- 支持 **开机及打开应用时自动启动监控**（`BOOT_COMPLETED` / Shizuku 就绪自动拉起），并支持下拉控制中心 **「PermWatch 监控」快捷磁贴（Quick Settings Tile）** 一键开关。

### 2. AppOps 单项权限直接拦截与智能推荐
- 在 **实时动态**、**统计二级页** 点击任意记录，或在 **应用详情页 → AppOps 单项拦截** 中，可直接通过 Shizuku 对 28 项敏感权限单独设置模式：
  - **静默拦截（`ignore`）**：拒绝并返回空数据，避免应用闪退
  - **仅前台允许（`foreground`）**：仅前台使用时放行，自动拦截后台静默调用（自动隐藏系统不支持前台模式的权限选项）
  - **始终允许（`allow`）**：前后台均放行
  - **恢复默认（`default`）**：重置回系统默认策略，并回读展示当前实际生效状态
- 内置 **按应用类型智能推荐策略**（地图导航、社交聊天、输入法、运动健康、购物外卖、金融支付、影像拍摄等），为每个权限自动标注推荐模式与理由。

### 3. 应用联网管控与重启恢复
- **联网管控** 标签页自动扫描所有声明了 `INTERNET` 权限的已安装应用，支持搜索、筛选与图标异步流畅加载。
- 通过 Android 原生 `cmd connectivity`（`FIREWALL_CHAIN_OEM_DENY_3` 内核级防火墙链）一键关闭或恢复单个应用的联网权限（Wi-Fi 与移动数据同时生效），无需 Root 或占用 VPN 通道。
- **禁网规则持久化**：本地保存已禁网应用列表，设备重启导致系统防火墙链重置后，进入页面自动提示并支持 **一键恢复**。

### 4. 隐私审计、导出与独立设置
- **隐私审计与统计**：支持按 **今天 / 近 7 天 / 全部** 查看后台偷跑 Top 应用排行与权限类别分布，支持一键导出 **CSV（Excel 兼容）** 与 **JSON** 审计日志。
- **独立设置页**：集中管理过滤系统核心应用、隐藏已拒绝试探记录、仅后台弹窗提醒、自动启动监控（全部持久化保存）及清空记录，首页顶部监控卡片更精简并支持全区域跟手滑动自动收起/展开。
- **自动日志清理**：后台每小时自动清理 14 天前旧记录并将总量控制在最新 5000 条以内，防止数据库膨胀。
- 针对小米 / HyperOS 适配：第三方应用优先直达权限编辑页，Google Play 服务等系统应用自动回退到系统标准应用详情页。

## 使用前提
1. Android 8.0+（`minSdk 26`，联网管控防火墙链需 Android 13+ / 支持 `cmd connectivity set-chain3-enabled` 的系统）。
2. 已安装并启动 [Shizuku](https://shizuku.rikka.app/)，并在 PermWatch 中授予 Shizuku 权限。
3. 建议开启通知权限以接收实时高危权限提醒；如需开机自启，建议同时在系统应用管理中允许自启动。

## 构建与安装

```bash
# 构建 Debug 包并安装到设备
./gradlew assembleDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk

# 构建 Release 包
./gradlew assembleRelease
```

最新预编译 APK 可在 [GitHub Releases](https://github.com/xiaolong125/PermWatch/releases) 下载。
