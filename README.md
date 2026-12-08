# PermWatch

Android 敏感权限实时监控应用（基于 Shizuku + AppOps）。

## 功能特性
- 通过 Shizuku 特权 `UserService` 读取系统 `AppOps`，免 Root 监控其他应用运行时敏感权限调用
- 实时高危隐私通知提醒（相机、麦克风、定位、剪贴板、通讯录、短信、通话记录），通知栏支持一键「管理权限」
- 实时动态时间线（支持搜索、按权限分类筛选、过滤系统核心应用、隐藏已拒绝试探记录）
- 按应用汇总统计与独立应用详情页，点击直达对应应用的权限管理页

## 构建与安装
```bash
./gradlew assembleDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
```
