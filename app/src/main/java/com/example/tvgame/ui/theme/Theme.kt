package com.example.tvgame.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.TextUnit

// 绘本风低幼护眼分层配色（柔和暖调背景 + 温暖奶油载体 + 明快童趣主角）
val SkyTop = Color(0xFFCFEAF7)
val SkyMid = Color(0xFFE7F5F2)
val SkyBottom = Color(0xFFFBF3E2)

val HillFar = Color(0xFFC8E3CE)
val HillBack = Color(0xFFA9D8B8)
val HillFront = Color(0xFF88C9A1)
val SunYellow = Color(0xFFFFD166)
val SunGlow = Color(0x55FFE89E)

val CreamCard = Color(0xFFFFFBF2)
val CreamWarm = Color(0xFFF7EFE0)
val CreamBorder = Color(0xFFE2D3B8)
val FocusRingGold = Color(0xFFFFB703)
val FocusRingBright = Color(0xFFFFE066)
val FocusHalo = Color(0x66FFD166)

val IslandColorMain = Color(0xFFFF6B6B)
val IslandColorSoft = Color(0xFFFFECEA)
val IslandColorDepth = Color(0xFFD94A4A)

val IslandNumberMain = Color(0xFF38B6E8)
val IslandNumberSoft = Color(0xFFE5F6FD)
val IslandNumberDepth = Color(0xFF1F8BB8)

val IslandLogicMain = Color(0xFF9370DB)
val IslandLogicSoft = Color(0xFFF1EBFE)
val IslandLogicDepth = Color(0xFF6B4BB0)

val IslandHomeMain = Color(0xFF43B581)
val IslandHomeSoft = Color(0xFFE6F7EE)
val IslandHomeDepth = Color(0xFF2B875C)

val TextWarmDark = Color(0xFF3B2C24)
val TextWarmMuted = Color(0xFF776355)
val OutlineWarm = Color(0xFF5A4235)
val StarGold = Color(0xFFFFC300)
val StarEmpty = Color(0xFFE5D9C3)

// 兼容别名
val ForestSky = SkyTop
val ForestMeadow = SkyBottom
val CardSurface = CreamCard
val TextDark = TextWarmDark
val TextMuted = TextWarmMuted

private val KidsTvColorScheme = lightColorScheme(
    primary = IslandHomeMain,
    secondary = FocusRingGold,
    background = SkyBottom,
    surface = CreamCard,
    onPrimary = Color.White,
    onBackground = TextWarmDark,
    onSurface = TextWarmDark
)

private val CenteredPlatformTextStyle = PlatformTextStyle(includeFontPadding = false)
private val CenteredLineHeightStyle = LineHeightStyle(
    alignment = LineHeightStyle.Alignment.Center,
    trim = LineHeightStyle.Trim.None
)

private fun TextStyle.normalizedForTvUi(clearFixedLineHeight: Boolean = false): TextStyle = copy(
    lineHeight = if (clearFixedLineHeight) TextUnit.Unspecified else lineHeight,
    platformStyle = CenteredPlatformTextStyle,
    lineHeightStyle = CenteredLineHeightStyle
)

/**
 * 统一消除 Android 默认 `includeFontPadding` 上下不对称留白，并解除 `bodyLarge` 默认固定 `24.sp` 行高
 * 对紧凑胶囊/徽章/键帽（`8.sp–14.sp`）与大号标题（`26.sp–48.sp`）造成的垂直偏下或裁剪问题。
 */
private val KidsTvTypography: Typography = Typography().let { base ->
    base.copy(
        displayLarge = base.displayLarge.normalizedForTvUi(),
        displayMedium = base.displayMedium.normalizedForTvUi(),
        displaySmall = base.displaySmall.normalizedForTvUi(),
        headlineLarge = base.headlineLarge.normalizedForTvUi(),
        headlineMedium = base.headlineMedium.normalizedForTvUi(),
        headlineSmall = base.headlineSmall.normalizedForTvUi(),
        titleLarge = base.titleLarge.normalizedForTvUi(),
        titleMedium = base.titleMedium.normalizedForTvUi(),
        titleSmall = base.titleSmall.normalizedForTvUi(),
        bodyLarge = base.bodyLarge.normalizedForTvUi(clearFixedLineHeight = true),
        bodyMedium = base.bodyMedium.normalizedForTvUi(),
        bodySmall = base.bodySmall.normalizedForTvUi(),
        labelLarge = base.labelLarge.normalizedForTvUi(),
        labelMedium = base.labelMedium.normalizedForTvUi(),
        labelSmall = base.labelSmall.normalizedForTvUi()
    )
}

@Composable
fun TvKidsEduTheme(content: @Composable () -> Unit) {
    val perfProfile = rememberTvPerformanceProfile()
    val formFactor = rememberDeviceFormFactor()
    CompositionLocalProvider(
        LocalTvPerformanceProfile provides perfProfile,
        LocalDeviceFormFactor provides formFactor
    ) {
        MaterialTheme(
            colorScheme = KidsTvColorScheme,
            typography = KidsTvTypography,
            content = content
        )
    }
}
