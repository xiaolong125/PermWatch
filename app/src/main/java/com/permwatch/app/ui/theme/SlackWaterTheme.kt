package com.permwatch.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Centralized visual tokens derived strictly from DESIGN.md (Slack Water).
 */
object SlackWaterColors {
    // Neutrals
    val Canvas = Color(0xFFF4F4F1)
    val Surface = Color(0xFFFFFFFF)
    val Sheet = Color(0xFFFAFAF8)
    val TabBar = Color(0xFFF8F8F5)
    val Ink = Color(0xFF0E0F11)
    val Text = Color(0xFF2A2C30)
    val Secondary = Color(0xFF74777D)
    val Tertiary = Color(0xFFA9ACB1)
    val TabInactive = Color(0xFF8C8F94)
    val Hairline = Color(0xFFE2E2DE)
    val CardEdge = Color(0x0D000000) // 5% black 0.5dp edge

    // Water & Instrument Curve
    val Blue = Color(0xFF2C86E0)
    val BlueTint = Color(0xFFDCE9F5)
    val BannerTint = Color(0xFFEAF1F8)
    val Curve = Color(0xFF1D4FA6)
    val CurvePast = Color(0xFF7098D4)
    val FillTop = Color(0xFFA8CDEA)
    val FillBottom = Color(0xFFCFE3F2)

    // Navy Live Panel (one dark anchor on audit overview)
    val Navy = Color(0xFF0D3B63)
    val NavyDeep = Color(0xFF092C4C)
    val NavyGlyph = Color(0xFF7CC4F4)

    // Accents & Status Chips
    val NowRed = Color(0xFFE4493B)
    val LowRed = Color(0xFFD9584C)
    val HighBlue = Color(0xFF5C8FD6)
    val WindViolet = Color(0xFF5A2E96)
    val WindChip = Color(0xFF8FDDB2)
    val SwellChip = Color(0xFFBDE3F8)
    val SunAmber = Color(0xFFF4A72A)

    // Restrained semantic chip tints (high contrast ink on pale tint)
    val AlertTint = Color(0xFFFCE8E6)
    val AlertInk = Color(0xFFB3261E)
    val MintTint = Color(0xFFE3F7EC)
    val MintInk = Color(0xFF13633A)
    val AmberTint = Color(0xFFFEF3DC)
    val AmberInk = Color(0xFF8A5300)
}

object SlackWaterRadii {
    val Chip = 5.dp
    val Button = 7.dp
    val Control = 9.dp
    val MapButton = 11.dp
    val Banner = 16.dp
    val Card = 18.dp
    val Sheet = 26.dp
}

object SlackWaterSpacing {
    val Margin = 16.dp
    val CardPadding = 16.dp
    val CardGap = 16.dp
    val RowHeight = 44.dp
    val TopBar = 48.dp
    val TabBarHeight = 58.dp
    val HairlineWidth = 0.5.dp
}

object SlackWaterType {
    val Figure = TextStyle(
        fontSize = 52.sp,
        fontWeight = FontWeight.Medium,
        lineHeight = 54.sp,
        letterSpacing = (-1.5).sp,
        color = SlackWaterColors.Ink,
        fontFeatureSettings = "tnum"
    )
    val BigStat = TextStyle(
        fontSize = 34.sp,
        fontWeight = FontWeight.Normal,
        lineHeight = 36.sp,
        color = SlackWaterColors.Ink,
        fontFeatureSettings = "tnum"
    )
    val Section = TextStyle(
        fontSize = 19.sp,
        fontWeight = FontWeight.SemiBold,
        lineHeight = 23.sp,
        color = SlackWaterColors.Ink
    )
    val CardTitle = TextStyle(
        fontSize = 16.sp,
        fontWeight = FontWeight.SemiBold,
        lineHeight = 20.sp,
        color = SlackWaterColors.Ink
    )
    val Time = TextStyle(
        fontSize = 15.sp,
        fontWeight = FontWeight.SemiBold,
        lineHeight = 18.sp,
        color = SlackWaterColors.Ink,
        fontFeatureSettings = "tnum"
    )
    val Row = TextStyle(
        fontSize = 15.sp,
        fontWeight = FontWeight.Normal,
        lineHeight = 20.sp,
        color = SlackWaterColors.Ink
    )
    val Cell = TextStyle(
        fontSize = 14.sp,
        fontWeight = FontWeight.Medium,
        lineHeight = 18.sp,
        color = SlackWaterColors.Text,
        fontFeatureSettings = "tnum"
    )
    val Meta = TextStyle(
        fontSize = 12.5.sp,
        fontWeight = FontWeight.Normal,
        lineHeight = 16.sp,
        color = SlackWaterColors.Secondary
    )
    val Button = TextStyle(
        fontSize = 13.sp,
        fontWeight = FontWeight.Bold,
        lineHeight = 15.sp,
        letterSpacing = 0.3.sp
    )
    val Tab = TextStyle(
        fontSize = 10.5.sp,
        fontWeight = FontWeight.Medium,
        lineHeight = 12.sp
    )
}

private val SlackWaterLightColorScheme = lightColorScheme(
    primary = SlackWaterColors.Blue,
    onPrimary = Color.White,
    secondary = SlackWaterColors.Curve,
    onSecondary = Color.White,
    background = SlackWaterColors.Canvas,
    onBackground = SlackWaterColors.Ink,
    surface = SlackWaterColors.Surface,
    onSurface = SlackWaterColors.Ink,
    surfaceVariant = SlackWaterColors.Sheet,
    onSurfaceVariant = SlackWaterColors.Secondary,
    outline = SlackWaterColors.Hairline,
    error = SlackWaterColors.NowRed,
    onError = Color.White
)

@Composable
fun SlackWaterTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = SlackWaterLightColorScheme,
        content = content
    )
}
