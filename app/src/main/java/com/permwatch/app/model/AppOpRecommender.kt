package com.permwatch.app.model

import android.content.Context
import android.content.pm.ApplicationInfo
import android.os.Build
import com.permwatch.app.shizuku.AppOpMode

data class AppOpRecommendation(
    val mode: AppOpMode,
    val reason: String
)

object AppOpRecommender {

    private enum class AppKind {
        MAPS_TRAVEL,
        SOCIAL_IM,
        CAMERA_MEDIA,
        IME_CLIPBOARD,
        TELEPHONY_CONTACTS,
        FITNESS_HEALTH,
        SHOPPING_LOCAL,
        FINANCE_PAY,
        GENERAL
    }

    fun recommend(
        context: Context,
        packageName: String,
        appName: String,
        opName: String,
        availableModes: List<AppOpMode> = AppOpMode.entries
    ): AppOpRecommendation {
        val kind = classifyApp(context, packageName, appName)
        val opInfo = SensitiveOps.BY_NAME[opName]
        val cat = opInfo?.category ?: PermCategory.OTHER

        val raw = when (kind) {
            AppKind.MAPS_TRAVEL -> when (cat) {
                PermCategory.LOCATION -> AppOpRecommendation(
                    AppOpMode.FOREGROUND,
                    "地图与出行类应用在前台需要定位才能正常导航"
                )
                PermCategory.CAMERA, PermCategory.MICROPHONE -> AppOpRecommendation(
                    AppOpMode.FOREGROUND,
                    "实景导航或语音搜索仅在前台使用时需要"
                )
                PermCategory.CLIPBOARD, PermCategory.CONTACTS, PermCategory.SMS -> AppOpRecommendation(
                    AppOpMode.IGNORE,
                    "地图出行类应用通常无需读取剪贴板、通讯录或短信"
                )
                else -> defaultForCategory(cat)
            }

            AppKind.SOCIAL_IM -> when (cat) {
                PermCategory.CAMERA, PermCategory.MICROPHONE, PermCategory.LOCATION ->
                    AppOpRecommendation(
                        AppOpMode.FOREGROUND,
                        "社交聊天应用在扫码、语音、发位置时仅前台需要"
                    )
                PermCategory.STORAGE -> AppOpRecommendation(
                    AppOpMode.ALLOW,
                    "社交聊天应用发送或保存图片视频时需要读取相册/存储"
                )
                PermCategory.CLIPBOARD -> AppOpRecommendation(
                    AppOpMode.FOREGROUND,
                    "仅前台粘贴内容时需要，可拦截后台静默读取"
                )
                PermCategory.SMS, PermCategory.CALL_PHONE -> AppOpRecommendation(
                    AppOpMode.IGNORE,
                    "社交应用一般无需读取短信或通话记录"
                )
                else -> defaultForCategory(cat)
            }

            AppKind.CAMERA_MEDIA -> when (cat) {
                PermCategory.CAMERA, PermCategory.MICROPHONE -> AppOpRecommendation(
                    AppOpMode.FOREGROUND,
                    "拍摄与影像类应用在前台拍摄或录音时需要"
                )
                PermCategory.STORAGE -> AppOpRecommendation(
                    AppOpMode.ALLOW,
                    "影像与相册类应用需要读写相册文件以保存作品"
                )
                PermCategory.LOCATION, PermCategory.CLIPBOARD, PermCategory.CONTACTS, PermCategory.SMS ->
                    AppOpRecommendation(
                        AppOpMode.IGNORE,
                        "影像类应用通常无需定位、剪贴板或通讯录"
                    )
                else -> defaultForCategory(cat)
            }

            AppKind.IME_CLIPBOARD -> when (cat) {
                PermCategory.CLIPBOARD -> AppOpRecommendation(
                    AppOpMode.ALLOW,
                    "输入法/剪贴板工具需要读取剪贴板以提供快捷粘贴"
                )
                PermCategory.MICROPHONE -> AppOpRecommendation(
                    AppOpMode.FOREGROUND,
                    "语音输入仅在前台打字时需要"
                )
                PermCategory.LOCATION, PermCategory.CAMERA, PermCategory.CONTACTS, PermCategory.SMS ->
                    AppOpRecommendation(
                        AppOpMode.IGNORE,
                        "输入法通常无需定位、相机或通讯录权限"
                    )
                else -> defaultForCategory(cat)
            }

            AppKind.TELEPHONY_CONTACTS -> when (cat) {
                PermCategory.CALL_PHONE, PermCategory.CONTACTS, PermCategory.SMS -> AppOpRecommendation(
                    AppOpMode.ALLOW,
                    "电话/短信/通讯录核心应用需要该权限维持正常通讯"
                )
                else -> defaultForCategory(cat)
            }

            AppKind.FITNESS_HEALTH -> when (cat) {
                PermCategory.SENSORS, PermCategory.LOCATION -> AppOpRecommendation(
                    AppOpMode.ALLOW,
                    "运动健康类应用在息屏/后台记录轨迹和步数时需要"
                )
                PermCategory.CLIPBOARD, PermCategory.CONTACTS, PermCategory.SMS -> AppOpRecommendation(
                    AppOpMode.IGNORE,
                    "运动健康类应用通常无需读取剪贴板或通讯录"
                )
                else -> defaultForCategory(cat)
            }

            AppKind.SHOPPING_LOCAL -> when (cat) {
                PermCategory.LOCATION, PermCategory.CAMERA -> AppOpRecommendation(
                    AppOpMode.FOREGROUND,
                    "外卖与购物应用在定位收货地址或扫码时仅前台需要"
                )
                PermCategory.CLIPBOARD -> AppOpRecommendation(
                    AppOpMode.IGNORE,
                    "建议拦截，避免静默读取剪贴板淘口令/链接"
                )
                PermCategory.MICROPHONE, PermCategory.CONTACTS, PermCategory.SMS -> AppOpRecommendation(
                    AppOpMode.IGNORE,
                    "购物/生活服务应用通常无需麦克风、通讯录或短信"
                )
                else -> defaultForCategory(cat)
            }

            AppKind.FINANCE_PAY -> when (cat) {
                PermCategory.CAMERA, PermCategory.LOCATION -> AppOpRecommendation(
                    AppOpMode.FOREGROUND,
                    "支付与金融应用在扫码或定位网点时仅前台需要"
                )
                PermCategory.CLIPBOARD, PermCategory.CONTACTS -> AppOpRecommendation(
                    AppOpMode.IGNORE,
                    "非必要情况下建议拦截剪贴板与通讯录读取"
                )
                else -> defaultForCategory(cat)
            }

            AppKind.GENERAL -> defaultForCategory(cat)
        }

        if (raw.mode in availableModes) return raw
        return when {
            raw.mode == AppOpMode.FOREGROUND && AppOpMode.ALLOW in availableModes ->
                raw.copy(mode = AppOpMode.ALLOW)
            AppOpMode.IGNORE in availableModes ->
                raw.copy(mode = AppOpMode.IGNORE)
            else ->
                raw.copy(mode = availableModes.firstOrNull() ?: AppOpMode.DEFAULT)
        }
    }

    private fun defaultForCategory(cat: PermCategory): AppOpRecommendation = when (cat) {
        PermCategory.CAMERA, PermCategory.MICROPHONE, PermCategory.LOCATION -> AppOpRecommendation(
            AppOpMode.FOREGROUND,
            "敏感硬件权限建议仅前台允许，防止后台偷跑"
        )
        PermCategory.CLIPBOARD, PermCategory.CONTACTS, PermCategory.SMS, PermCategory.CALL_PHONE ->
            AppOpRecommendation(
                AppOpMode.IGNORE,
                "高敏隐私数据，非必要建议静默拦截"
            )
        PermCategory.STORAGE -> AppOpRecommendation(
            AppOpMode.DEFAULT,
            "存储/相册权限按实际使用需要保持系统默认即可"
        )
        else -> AppOpRecommendation(
            AppOpMode.IGNORE,
            "非核心需求建议静默拦截以减少隐私暴露"
        )
    }

    private fun classifyApp(context: Context, packageName: String, appName: String): AppKind {
        val pkg = packageName.lowercase()
        val name = appName.lowercase()

        // 1. Package & app name heuristics (covers popular Chinese & global apps)
        if (pkg.contains("autonavi") || pkg.contains("baidumap") || pkg.contains("tencent.map") ||
            pkg.contains("maps") || pkg.contains("didi") || pkg.contains("gaode") ||
            pkg.contains("amap") || pkg.contains("waze") || pkg.contains("uber") ||
            pkg.contains("caocao") || pkg.contains("t3go") || pkg.contains("12306") ||
            pkg.contains("ctrip") || pkg.contains("qunar") || pkg.contains("fliggy") ||
            name.contains("地图") || name.contains("导航") || name.contains("出行") || name.contains("打车")
        ) {
            return AppKind.MAPS_TRAVEL
        }

        if (pkg.contains("inputmethod") || pkg.contains("ime") || pkg.contains("gboard") ||
            pkg.contains("sogou") || pkg.contains("wetype") || pkg.contains("iflytek") ||
            name.contains("输入法") || name.contains("剪贴板")
        ) {
            return AppKind.IME_CLIPBOARD
        }

        if (pkg.contains("telecom") || pkg.contains("dialer") || pkg.contains("contacts") ||
            pkg.contains("mms") || pkg.contains("messaging") ||
            name == "电话" || name == "短信" || name == "信息" || name == "联系人" || name == "通讯录"
        ) {
            return AppKind.TELEPHONY_CONTACTS
        }

        if (pkg.contains("keep") || pkg.contains("health") || pkg.contains("fitness") ||
            pkg.contains("wearable") || pkg.contains("strava") || pkg.contains("codoon") ||
            pkg.contains("zepp") || pkg.contains("mi.health") ||
            name.contains("运动") || name.contains("健康") || name.contains("计步") || name.contains("跑步")
        ) {
            return AppKind.FITNESS_HEALTH
        }

        if (pkg.contains("tencent.mm") || pkg.contains("mobileqq") || pkg.contains("tim") ||
            pkg.contains("telegram") || pkg.contains("whatsapp") || pkg.contains("dingtalk") ||
            pkg.contains("lark") || pkg.contains("feishu") || pkg.contains("wework") ||
            pkg.contains("weibo") || pkg.contains("xingin.xhs") || pkg.contains("discord") ||
            name.contains("微信") || name.contains("钉钉") || name.contains("飞书") || name.contains("小红书")
        ) {
            return AppKind.SOCIAL_IM
        }

        if (pkg.contains("camera") || pkg.contains("meitu") || pkg.contains("aweme") ||
            pkg.contains("kuaishou") || pkg.contains("bilibili") || pkg.contains("gallery") ||
            pkg.contains("photo") || pkg.contains("retouch") ||
            name.contains("相机") || name.contains("相册") || name.contains("修图") ||
            name.contains("抖音") || name.contains("快手")
        ) {
            return AppKind.CAMERA_MEDIA
        }

        if (pkg.contains("alipay") || pkg.contains("unionpay") || pkg.contains("bank") ||
            pkg.contains("icbc") || pkg.contains("ccb") || pkg.contains("boc") ||
            pkg.contains("cmb") || pkg.contains("abc") ||
            name.contains("银行") || name.contains("支付宝") || name.contains("云闪付")
        ) {
            return AppKind.FINANCE_PAY
        }

        if (pkg.contains("meituan") || pkg.contains("ele") || pkg.contains("taobao") ||
            pkg.contains("jingdong") || pkg.contains("pinduoduo") || pkg.contains("dianping") ||
            pkg.contains("samsclub") || pkg.contains("hema") || pkg.contains("tmall") ||
            name.contains("美团") || name.contains("饿了么") || name.contains("淘宝") ||
            name.contains("京东") || name.contains("拼多多") || name.contains("山姆") || name.contains("盒马")
        ) {
            return AppKind.SHOPPING_LOCAL
        }

        // 2. Fallback to Android ApplicationInfo.category
        val category = runCatching {
            val ai = context.packageManager.getApplicationInfo(packageName, 0)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) ai.category else ApplicationInfo.CATEGORY_UNDEFINED
        }.getOrDefault(ApplicationInfo.CATEGORY_UNDEFINED)

        return when (category) {
            ApplicationInfo.CATEGORY_MAPS -> AppKind.MAPS_TRAVEL
            ApplicationInfo.CATEGORY_SOCIAL -> AppKind.SOCIAL_IM
            ApplicationInfo.CATEGORY_IMAGE, ApplicationInfo.CATEGORY_VIDEO -> AppKind.CAMERA_MEDIA
            else -> AppKind.GENERAL
        }
    }
}
