package com.permwatch.app.model

enum class PermCategory(val label: String) {
    CAMERA("相机"),
    MICROPHONE("麦克风"),
    LOCATION("定位"),
    CLIPBOARD("剪贴板"),
    CONTACTS("通讯录"),
    SMS("短信"),
    CALL_PHONE("通话与电话"),
    STORAGE("存储与相册"),
    SENSORS("传感器"),
    OTHER("其他敏感")
}

data class SensitiveOpInfo(
    val opName: String,
    val label: String,
    val category: PermCategory,
    val highRisk: Boolean = false,
    val supportsForeground: Boolean = false
)

object SensitiveOps {
    val ALL: List<SensitiveOpInfo> = listOf(
        SensitiveOpInfo("CAMERA", "使用相机", PermCategory.CAMERA, highRisk = true, supportsForeground = true),
        SensitiveOpInfo("PHONE_CALL_CAMERA", "通话相机", PermCategory.CAMERA, highRisk = true, supportsForeground = true),

        SensitiveOpInfo("RECORD_AUDIO", "使用麦克风录音", PermCategory.MICROPHONE, highRisk = true, supportsForeground = true),
        SensitiveOpInfo("PHONE_CALL_MICROPHONE", "通话麦克风", PermCategory.MICROPHONE, highRisk = true, supportsForeground = true),

        SensitiveOpInfo("FINE_LOCATION", "获取精确定位", PermCategory.LOCATION, highRisk = true, supportsForeground = true),
        SensitiveOpInfo("COARSE_LOCATION", "获取大致定位", PermCategory.LOCATION, highRisk = true, supportsForeground = true),
        SensitiveOpInfo("MONITOR_LOCATION", "监听位置变化", PermCategory.LOCATION, highRisk = true, supportsForeground = true),
        SensitiveOpInfo("MONITOR_HIGH_POWER_LOCATION", "高精度定位监听", PermCategory.LOCATION, highRisk = true, supportsForeground = true),

        SensitiveOpInfo("READ_CLIPBOARD", "读取剪贴板", PermCategory.CLIPBOARD, highRisk = true, supportsForeground = true),

        SensitiveOpInfo("READ_CONTACTS", "读取通讯录", PermCategory.CONTACTS, highRisk = true),
        SensitiveOpInfo("WRITE_CONTACTS", "修改通讯录", PermCategory.CONTACTS, highRisk = true),

        SensitiveOpInfo("READ_SMS", "读取短信", PermCategory.SMS, highRisk = true),
        SensitiveOpInfo("RECEIVE_SMS", "接收短信", PermCategory.SMS, highRisk = true),
        SensitiveOpInfo("SEND_SMS", "发送短信", PermCategory.SMS, highRisk = true),

        SensitiveOpInfo("READ_CALL_LOG", "读取通话记录", PermCategory.CALL_PHONE, highRisk = true),
        SensitiveOpInfo("CALL_PHONE", "拨打电话", PermCategory.CALL_PHONE, highRisk = false),
        SensitiveOpInfo("READ_PHONE_STATE", "读取设备/通话状态", PermCategory.CALL_PHONE, highRisk = false),
        SensitiveOpInfo("READ_PHONE_NUMBERS", "读取本机号码", PermCategory.CALL_PHONE, highRisk = false),

        SensitiveOpInfo("READ_EXTERNAL_STORAGE", "读取存储文件", PermCategory.STORAGE, highRisk = false),
        SensitiveOpInfo("WRITE_EXTERNAL_STORAGE", "写入存储文件", PermCategory.STORAGE, highRisk = false),
        SensitiveOpInfo("READ_MEDIA_IMAGES", "读取相册图片", PermCategory.STORAGE, highRisk = false),
        SensitiveOpInfo("READ_MEDIA_VIDEO", "读取相册视频", PermCategory.STORAGE, highRisk = false),
        SensitiveOpInfo("READ_MEDIA_AUDIO", "读取音频文件", PermCategory.STORAGE, highRisk = false),
        SensitiveOpInfo("MANAGE_EXTERNAL_STORAGE", "访问所有文件", PermCategory.STORAGE, highRisk = false),

        SensitiveOpInfo("BODY_SENSORS", "读取身体传感器", PermCategory.SENSORS, highRisk = false, supportsForeground = true),
        SensitiveOpInfo("ACTIVITY_RECOGNITION", "识别健身运动", PermCategory.SENSORS, highRisk = false),

        SensitiveOpInfo("SYSTEM_ALERT_WINDOW", "显示悬浮窗", PermCategory.OTHER, highRisk = false),
        SensitiveOpInfo("GET_INSTALLED_APPS", "读取应用列表", PermCategory.OTHER, highRisk = false)
    )

    val BY_NAME: Map<String, SensitiveOpInfo> = ALL.associateBy { it.opName }
    val WATCHED_NAMES: Set<String> = BY_NAME.keys
}
