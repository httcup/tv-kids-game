package com.example.tvgame.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color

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

@Composable
fun TvKidsEduTheme(content: @Composable () -> Unit) {
    val perfProfile = rememberTvPerformanceProfile()
    CompositionLocalProvider(LocalTvPerformanceProfile provides perfProfile) {
        MaterialTheme(
            colorScheme = KidsTvColorScheme,
            content = content
        )
    }
}
