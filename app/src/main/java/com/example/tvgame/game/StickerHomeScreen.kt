package com.example.tvgame.game

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.tvgame.audio.KidsAudioManager
import com.example.tvgame.data.KidsProgress
import com.example.tvgame.data.StickerId
import com.example.tvgame.i18n.AppStringsProvider
import com.example.tvgame.plugin.music.CuteDrumIllustration
import com.example.tvgame.ui.components.CuteBearDollIllustration
import com.example.tvgame.ui.components.CuteSheepIllustration
import com.example.tvgame.ui.components.FloatingJoyBox
import com.example.tvgame.ui.components.KidsLevelTopBar
import com.example.tvgame.ui.components.MagicCauldronIllustration
import com.example.tvgame.ui.components.MascotPromptBubble
import com.example.tvgame.ui.components.RainbowBasketIllustration
import com.example.tvgame.ui.components.RemoteGuideBar
import com.example.tvgame.ui.components.RotatingSunburst
import com.example.tvgame.ui.components.StorybookTvScaffold
import com.example.tvgame.ui.components.ToyFocusCard
import com.example.tvgame.ui.theme.CreamBorder
import com.example.tvgame.ui.theme.CreamCard
import com.example.tvgame.ui.theme.FocusRingGold
import com.example.tvgame.ui.theme.IslandColorMain
import com.example.tvgame.ui.theme.IslandHomeMain
import com.example.tvgame.ui.theme.IslandLogicMain
import com.example.tvgame.ui.theme.IslandNumberMain
import com.example.tvgame.ui.theme.StarGold
import com.example.tvgame.ui.theme.TextWarmDark
import com.example.tvgame.ui.theme.TextWarmMuted
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * 绘本贴纸收集册（贴纸家园）：
 * - 已解锁贴纸：专属主题柔和渐变舞台 + 旋转阳光光环 + 立体白色模切贴纸底座 + 点击跳跃摇摆欢呼与星星烟花动效
 * - 未解锁贴纸：金色虚线贴纸册空位 + 神秘剪影 + 探索解锁提示
 */
@Composable
fun StickerHomeScreen(
    progress: KidsProgress,
    audioManager: KidsAudioManager,
    onBackToHome: () -> Unit
) {
    val lang = progress.language
    val strings = AppStringsProvider.get(lang)
    val firstFocus = remember { FocusRequester() }
    var dancingSticker by remember { mutableStateOf<StickerId?>(null) }
    var bubbleText by remember(lang) { mutableStateOf(strings.stickerDefaultBubble) }
    val scope = rememberCoroutineScope()

    BackHandler {
        audioManager.speak(strings.backToHomeVoice)
        onBackToHome()
    }

    LaunchedEffect(lang) {
        val count = progress.unlockedStickers.size
        val intro = if (count == 0) strings.stickerIntroEmpty else strings.stickerIntroHas(count)
        audioManager.speak(intro)
        delay(120L)
        runCatching { firstFocus.requestFocus() }
    }

    StorybookTvScaffold {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            KidsLevelTopBar(
                islandTitle = strings.stickerHomeTitle,
                accentColor = IslandHomeMain,
                earnedStars = progress.unlockedStickers.size,
                totalStars = StickerId.entries.size
            )

            MascotPromptBubble(
                title = strings.stickerSummary(
                    progress.unlockedStickers.size,
                    StickerId.entries.size,
                    progress.totalStars
                ),
                subtitle = bubbleText,
                accentColor = IslandHomeMain
            )

            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 42.dp, vertical = 26.dp),
                horizontalArrangement = Arrangement.spacedBy(24.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically
            ) {
                itemsIndexed(StickerId.entries, key = { _, s -> s.name }) { idx, sticker ->
                    val unlocked = sticker in progress.unlockedStickers
                    val isDancing = dancingSticker == sticker
                    val themeAccent = stickerThemeColor(sticker)

                    StickerShowcaseCard(
                        sticker = sticker,
                        unlocked = unlocked,
                        isDancing = isDancing,
                        accentColor = themeAccent,
                        title = sticker.title(lang),
                        subtitle = if (unlocked) strings.stickerTapHint else sticker.unlockHint(lang),
                        badgeText = if (unlocked) strings.unlockedBadge else "🔒 ${strings.lockedBadge}",
                        modifier = if (idx == 0) Modifier.focusRequester(firstFocus) else Modifier,
                        onFocused = {
                            audioManager.playFocusTick()
                            if (unlocked) {
                                bubbleText = "${sticker.title(lang)} · ${strings.stickerTapHint}"
                                audioManager.speak(sticker.title(lang))
                            } else {
                                bubbleText = sticker.unlockHint(lang)
                                audioManager.speak(sticker.unlockHint(lang))
                            }
                        },
                        onSelected = {
                            if (unlocked) {
                                dancingSticker = sticker
                                bubbleText = sticker.voiceLine(lang)
                                audioManager.playSuccessChime()
                                audioManager.speak(sticker.voiceLine(lang))
                                scope.launch {
                                    delay(1050L)
                                    if (dancingSticker == sticker) dancingSticker = null
                                }
                            } else {
                                audioManager.playGentleRetry()
                                audioManager.speak(strings.stickerLockedVoice(sticker.islandName(lang)))
                            }
                        }
                    )
                }
            }

            RemoteGuideBar(hints = strings.guideSticker)
        }
    }
}

@Composable
private fun StickerShowcaseCard(
    sticker: StickerId,
    unlocked: Boolean,
    isDancing: Boolean,
    accentColor: Color,
    title: String,
    subtitle: String,
    badgeText: String,
    modifier: Modifier = Modifier,
    onFocused: () -> Unit,
    onSelected: () -> Unit
) {
    val danceWiggle = remember { Animatable(0f) }
    LaunchedEffect(isDancing) {
        if (isDancing) {
            listOf(-12f, 12f, -9f, 9f, -4f, 0f).forEach { angle ->
                danceWiggle.animateTo(angle, animationSpec = tween(110))
            }
        } else {
            danceWiggle.snapTo(0f)
        }
    }

    val danceScale by animateFloatAsState(
        targetValue = if (isDancing) 1.24f else 1.0f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy),
        label = "sticker_dance_scale"
    )
    val danceJumpY by animateDpAsState(
        targetValue = if (isDancing) (-16).dp else 0.dp,
        animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy),
        label = "sticker_dance_jump"
    )

    ToyFocusCard(
        modifier = modifier
            .width(214.dp)
            .height(276.dp),
        baseColor = if (unlocked) CreamCard else Color(0xFFF3ECE0),
        depthColor = if (unlocked) accentColor.copy(alpha = 0.52f) else CreamBorder,
        cornerRadius = 36.dp,
        focusedScale = 1.11f,
        onFocused = onFocused,
        onSelected = onSelected
    ) { isFocused ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    if (unlocked) {
                        Brush.verticalGradient(
                            colors = listOf(
                                accentColor.copy(alpha = if (isFocused) 0.28f else 0.16f),
                                Color(0xFFFFFDF7),
                                accentColor.copy(alpha = 0.10f)
                            )
                        )
                    } else {
                        Brush.verticalGradient(
                            colors = listOf(Color(0xFFF6F0E4), Color(0xFFECE3D3))
                        )
                    }
                )
        ) {
            // 未解锁时绘制精致的绘本贴纸册虚线框
            if (!unlocked) {
                Canvas(modifier = Modifier.fillMaxSize().padding(12.dp)) {
                    drawRoundRect(
                        color = CreamBorder,
                        cornerRadius = CornerRadius(26.dp.toPx(), 26.dp.toPx()),
                        style = Stroke(
                            width = 3.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 10f), 0f)
                        )
                    )
                }
            }

            // 已解锁贴纸聚焦或互动时，背后亮起旋转金色光芒
            if (unlocked && (isFocused || isDancing)) {
                RotatingSunburst(
                    color = if (isDancing) StarGold else accentColor.copy(alpha = 0.55f),
                    modifier = Modifier
                        .size(174.dp)
                        .align(Alignment.Center)
                        .offset(y = (-12).dp)
                )
            }

            // 互动庆祝星星粒子
            if (isDancing) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    listOf(
                        Offset(w * 0.18f, h * 0.24f) to StarGold,
                        Offset(w * 0.82f, h * 0.22f) to accentColor,
                        Offset(w * 0.15f, h * 0.56f) to accentColor,
                        Offset(w * 0.86f, h * 0.54f) to StarGold
                    ).forEach { (pt, c) ->
                        drawCircle(color = c, radius = 9f, center = pt)
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 14.dp, vertical = 14.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // 顶部状态胶囊
                Text(
                    text = badgeText,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (unlocked) Color.White else TextWarmMuted,
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (unlocked) StarGold else Color(0xFFDCD2BF))
                        .padding(horizontal = 12.dp, vertical = 4.dp)
                )

                // 中央模切贴纸圆盘舞台（白色粗边 + 轻盈浮动 + 点击跳跃摇摆）
                FloatingJoyBox(
                    active = unlocked && isFocused && !isDancing,
                    modifier = Modifier
                        .offset(y = danceJumpY)
                        .scale(danceScale)
                        .rotate(danceWiggle.value)
                ) {
                    Box(
                        modifier = Modifier
                            .size(132.dp)
                            .clip(CircleShape)
                            .background(if (unlocked) Color.White else Color(0xFFE6DEC8).copy(alpha = 0.7f))
                            .border(
                                width = if (unlocked) 5.dp else 2.dp,
                                color = if (unlocked) accentColor.copy(alpha = 0.65f) else CreamBorder,
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(modifier = Modifier.alpha(if (unlocked) 1f else 0.22f)) {
                            when (sticker) {
                                StickerId.RAINBOW_BASKET -> RainbowBasketIllustration(modifier = Modifier.size(106.dp))
                                StickerId.MAGIC_CAULDRON -> MagicCauldronIllustration(
                                    liquidColor = Color(0xFFFF8C42),
                                    bubbleLift = 6f,
                                    modifier = Modifier.size(108.dp)
                                )
                                StickerId.FLUFFY_SHEEP -> CuteSheepIllustration(modifier = Modifier.size(108.dp))
                                StickerId.BEAR_TRIO -> CuteBearDollIllustration(
                                    bodyColor = Color(0xFF8C6FD1),
                                    bellyColor = Color(0xFFF0E9FF),
                                    modifier = Modifier.size(104.dp)
                                )
                                StickerId.MUSIC_DRUM -> CuteDrumIllustration(modifier = Modifier.size(106.dp))
                            }
                        }
                    }
                }

                // 底部主题铭牌绶带
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(
                            when {
                                unlocked && isFocused -> accentColor
                                unlocked -> accentColor.copy(alpha = 0.14f)
                                else -> Color(0xFFE5DCC9)
                            }
                        )
                        .padding(horizontal = 10.dp, vertical = 7.dp)
                ) {
                    Text(
                        text = title,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (unlocked && isFocused) Color.White else TextWarmDark
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = subtitle,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (unlocked && isFocused) Color.White.copy(alpha = 0.92f) else TextWarmMuted
                    )
                }
            }
        }
    }
}

private fun stickerThemeColor(sticker: StickerId): Color = when (sticker) {
    StickerId.RAINBOW_BASKET -> IslandColorMain
    StickerId.MAGIC_CAULDRON -> Color(0xFFFF8C42)
    StickerId.FLUFFY_SHEEP -> IslandNumberMain
    StickerId.BEAR_TRIO -> IslandLogicMain
    StickerId.MUSIC_DRUM -> Color(0xFFF08A5D)
}
