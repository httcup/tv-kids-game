package com.example.tvgame.game

import com.example.tvgame.ui.components.StorybookStarGlyph
import com.example.tvgame.ui.components.StorybookLockGlyph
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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.tvgame.audio.KidsAudioManager
import com.example.tvgame.data.KidsProgress
import com.example.tvgame.data.StickerId
import com.example.tvgame.i18n.AppStringsProvider
import com.example.tvgame.ui.components.CelebrationConfettiOverlay
import com.example.tvgame.ui.components.FloatingJoyBox
import com.example.tvgame.ui.components.KidsLevelTopBar
import com.example.tvgame.ui.components.LittleBearAvatar
import com.example.tvgame.ui.components.MascotPromptBubble
import com.example.tvgame.ui.components.RemoteGuideBar
import com.example.tvgame.ui.components.RotatingSunburst
import com.example.tvgame.ui.components.StickerRewardArtwork
import com.example.tvgame.ui.components.StorybookTvScaffold
import com.example.tvgame.ui.components.ToyFocusCard
import com.example.tvgame.ui.components.stickerThemeColor
import com.example.tvgame.ui.theme.CreamBorder
import com.example.tvgame.ui.theme.CreamCard
import com.example.tvgame.ui.theme.IslandHomeMain
import com.example.tvgame.ui.theme.StarGold
import com.example.tvgame.ui.theme.TextWarmDark
import com.example.tvgame.ui.theme.TextWarmMuted
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape

/**
 * 12 枚全主题绘本贴纸图鉴墙（贴纸家园 · 6×2 电视一屏全览网格）：
 * - 适配 960×540dp（864×488dp 安全区）非触屏 Android TV，两行六列一屏尽览 12 枚贴纸，零隐藏滚动；
 * - 支持遥控器 ▲ ▼ ◀ ▶ 二维方向键直达与首尾平滑换行，以及 100% 预生成 Piper 零延迟双语语音互动；
 * - 已解锁贴纸：专属主题渐变 + 旋转阳光光环 + 立体白色模切底座 + 按 OK 欢快弹跳摇摆与礼花庆祝；
 * - 未解锁贴纸：绘本虚线贴纸空位 + 神秘剪影 + 温柔百宝箱收集指引。
 */
@Composable
fun StickerHomeScreen(
    progress: KidsProgress,
    audioManager: KidsAudioManager,
    onBackToHome: () -> Unit
) {
    val lang = progress.language
    val strings = AppStringsProvider.get(lang)
    val allStickers = StickerId.entries
    val focusRequesters = remember(allStickers.size) { List(allStickers.size) { FocusRequester() } }

    var focusedSticker by remember { mutableStateOf(allStickers.first()) }
    var dancingSticker by remember { mutableStateOf<StickerId?>(null) }
    var confettiBurstKey by remember { mutableIntStateOf(0) }
    var bubbleText by remember(lang) { mutableStateOf(strings.stickerDefaultBubble) }
    var suppressInitialFocusVoice by remember(lang) { mutableStateOf(true) }
    val scope = rememberCoroutineScope()

    BackHandler {
        audioManager.speakByKey(strings.backToHomeVoice, "back_to_home")
        onBackToHome()
    }

    LaunchedEffect(lang) {
        val count = progress.unlockedStickers.size.coerceIn(0, allStickers.size)
        val introText = if (count == 0) strings.stickerIntroEmpty else strings.stickerIntroHas(count)
        audioManager.speakByKey(introText, "sticker_home_intro_$count")
        delay(110L)
        runCatching { focusRequesters.first().requestFocus() }
    }

    StorybookTvScaffold {
        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                KidsLevelTopBar(
                    islandTitle = strings.stickerHomeTitle,
                    accentColor = IslandHomeMain,
                    earnedStars = progress.unlockedStickers.size,
                    totalStars = allStickers.size
                )

                val focusedUnlocked = focusedSticker in progress.unlockedStickers
                MascotPromptBubble(
                    title = strings.stickerSummary(
                        progress.unlockedStickers.size,
                        allStickers.size,
                        progress.totalStars
                    ),
                    subtitle = bubbleText,
                    accentColor = stickerThemeColor(focusedSticker),
                    leadingContent = {
                        if (focusedUnlocked) {
                            Box(
                                modifier = Modifier
                                    .size(54.dp)
                                    .clip(CircleShape)
                                    .background(Color.White)
                                    .border(2.5.dp, stickerThemeColor(focusedSticker), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                StickerRewardArtwork(
                                    sticker = focusedSticker,
                                    modifier = Modifier.size(42.dp)
                                )
                            }
                        } else {
                            LittleBearAvatar(modifier = Modifier.size(54.dp))
                        }
                    }
                )

                // 9×2 绘本贴纸图鉴双排展示墙（一屏容纳全部 17 枚贴纸，零遮挡零溢出）
                val cols = when {
                    allStickers.size > 14 -> 9
                    allStickers.size > 12 -> 7
                    else -> 6
                }
                val compactGrid = cols >= 7
                val ultraCompact = cols >= 9
                val rows = (allStickers.size + cols - 1) / cols
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    for (rowIdx in 0 until rows) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(
                                when {
                                    ultraCompact -> 6.dp
                                    compactGrid -> 8.dp
                                    else -> 10.dp
                                },
                                Alignment.CenterHorizontally
                            ),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            for (colIdx in 0 until cols) {
                                val idx = rowIdx * cols + colIdx
                                if (idx >= allStickers.size) {
                                    androidx.compose.foundation.layout.Spacer(
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(144.dp)
                                    )
                                    continue
                                }
                                val sticker = allStickers[idx]
                                val unlocked = sticker in progress.unlockedStickers
                                val isDancing = dancingSticker == sticker
                                val themeAccent = stickerThemeColor(sticker)

                                StickerAlbumGridCard(
                                    sticker = sticker,
                                    unlocked = unlocked,
                                    isDancing = isDancing,
                                    compact = compactGrid,
                                    ultraCompact = ultraCompact,
                                    accentColor = themeAccent,
                                    title = sticker.title(lang),
                                    statusBadge = if (unlocked) "★" else "🔒",
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(144.dp)
                                        .focusRequester(focusRequesters[idx])
                                        .focusProperties {
                                            if (idx > 0) left = focusRequesters[idx - 1]
                                            if (idx + 1 < allStickers.size) right = focusRequesters[idx + 1]
                                            if (rowIdx > 0) up = focusRequesters[idx - cols]
                                            if (rowIdx + 1 < rows) {
                                                val downIdx = (idx + cols).coerceAtMost(allStickers.lastIndex)
                                                down = focusRequesters[downIdx]
                                            }
                                        },
                                    onFocused = {
                                        focusedSticker = sticker
                                        if (idx == 0 && suppressInitialFocusVoice) {
                                            suppressInitialFocusVoice = false
                                            bubbleText = if (unlocked) {
                                                "${sticker.title(lang)} · ${strings.stickerTapHint}"
                                            } else {
                                                "${sticker.title(lang)} · ${sticker.unlockHint(lang)}"
                                            }
                                        } else {
                                            audioManager.playFocusTick()
                                            if (unlocked) {
                                                bubbleText = "${sticker.title(lang)} · ${strings.stickerTapHint}"
                                                audioManager.speakByKey(sticker.title(lang), sticker.titleRawKey)
                                            } else {
                                                bubbleText = "${sticker.title(lang)} · ${sticker.unlockHint(lang)}"
                                                audioManager.speakByKey(sticker.unlockHint(lang), sticker.hintRawKey)
                                            }
                                        }
                                    },
                                    onSelected = {
                                        focusedSticker = sticker
                                        if (unlocked) {
                                            dancingSticker = sticker
                                            confettiBurstKey += 1
                                            bubbleText = sticker.voiceLine(lang)
                                            audioManager.playSuccessChime()
                                            audioManager.speakByKey(sticker.voiceLine(lang), sticker.voiceRawKey)
                                            scope.launch {
                                                delay(1050L)
                                                if (dancingSticker == sticker) dancingSticker = null
                                            }
                                        } else {
                                            bubbleText = sticker.lockedVoice(lang)
                                            audioManager.playGentleRetry()
                                            audioManager.speakByKey(sticker.lockedVoice(lang), sticker.lockedRawKey)
                                        }
                                    }
                                )
                            }
                        }
                    }
                }

                RemoteGuideBar(hints = strings.guideSticker)
            }

            CelebrationConfettiOverlay(
                burstKey = confettiBurstKey,
                grandCelebration = false
            )
        }
    }
}

@Composable
private fun StickerAlbumGridCard(
    sticker: StickerId,
    unlocked: Boolean,
    isDancing: Boolean,
    compact: Boolean = false,
    ultraCompact: Boolean = false,
    accentColor: Color,
    title: String,
    statusBadge: String,
    modifier: Modifier = Modifier,
    onFocused: () -> Unit,
    onSelected: () -> Unit
) {
    val danceWiggle = remember { Animatable(0f) }
    LaunchedEffect(isDancing) {
        if (isDancing) {
            listOf(-12f, 12f, -9f, 9f, -4f, 0f).forEach { angle ->
                danceWiggle.animateTo(angle, animationSpec = tween(100))
            }
        } else {
            danceWiggle.snapTo(0f)
        }
    }

    val danceScale by animateFloatAsState(
        targetValue = if (isDancing) 1.22f else 1.0f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy),
        label = "sticker_album_dance_scale"
    )
    val danceJumpY by animateDpAsState(
        targetValue = if (isDancing) (-10).dp else 0.dp,
        animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy),
        label = "sticker_album_dance_jump"
    )

    ToyFocusCard(
        modifier = modifier,
        baseColor = if (unlocked) CreamCard else Color(0xFFF3ECE0),
        depthColor = if (unlocked) accentColor.copy(alpha = 0.58f) else CreamBorder,
        cornerRadius = if (ultraCompact) 20.dp else 24.dp,
        focusedScale = 1.08f,
        selectedRingColor = if (isDancing) StarGold else null,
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
                                accentColor.copy(alpha = if (isFocused) 0.28f else 0.15f),
                                Color(0xFFFFFDF8),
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
            // 未解锁时绘制绘本贴纸册虚线空位框
            if (!unlocked) {
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(if (ultraCompact) 5.dp else 7.dp)
                ) {
                    drawRoundRect(
                        color = CreamBorder,
                        cornerRadius = CornerRadius(15.dp.toPx(), 15.dp.toPx()),
                        style = Stroke(
                            width = 2.0.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)
                        )
                    )
                }
            }

            // 已解锁贴纸聚焦或欢呼时亮起旋转阳光星芒
            if (unlocked && (isFocused || isDancing)) {
                RotatingSunburst(
                    color = if (isDancing) StarGold else accentColor.copy(alpha = 0.55f),
                    modifier = Modifier
                        .size(if (ultraCompact) 92.dp else 112.dp)
                        .align(Alignment.TopCenter)
                        .offset(y = 2.dp)
                )
            }

            // 右上角收集状态小徽章（使用自绘几何居中矢量星标/小圆锁，避免小圆内字体偏移）
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 5.dp, end = 5.dp)
                    .size(if (ultraCompact) 19.dp else 22.dp)
                    .clip(CircleShape)
                    .background(if (unlocked) StarGold else Color(0xFFDCD2BF)),
                contentAlignment = Alignment.Center
            ) {
                val glyphSize = if (ultraCompact) 11.dp else 12.5.dp
                if (unlocked) {
                    StorybookStarGlyph(
                        tint = Color.White,
                        modifier = Modifier.size(glyphSize)
                    )
                } else if (statusBadge.isNotEmpty()) {
                    StorybookLockGlyph(
                        tint = TextWarmMuted,
                        modifier = Modifier.size(glyphSize)
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = if (ultraCompact) 4.dp else 7.dp, vertical = if (ultraCompact) 6.dp else 7.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // 中央模切白边贴纸圆章
                val circleSize = when {
                    ultraCompact -> 66.dp
                    compact -> 78.dp
                    else -> 84.dp
                }
                val artSize = when {
                    ultraCompact -> 52.dp
                    compact -> 62.dp
                    else -> 68.dp
                }
                FloatingJoyBox(
                    active = unlocked && isFocused && !isDancing,
                    modifier = Modifier
                        .padding(top = if (ultraCompact) 6.dp else 4.dp)
                        .offset(y = danceJumpY)
                        .scale(danceScale)
                        .rotate(danceWiggle.value)
                ) {
                    Box(
                        modifier = Modifier
                            .size(circleSize)
                            .clip(CircleShape)
                            .background(if (unlocked) Color.White else Color(0xFFE6DEC8).copy(alpha = 0.72f))
                            .border(
                                width = if (unlocked) 3.2.dp else 1.8.dp,
                                color = if (unlocked) accentColor.copy(alpha = 0.72f) else CreamBorder,
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(modifier = Modifier.alpha(if (unlocked) 1f else 0.22f)) {
                            StickerRewardArtwork(
                                sticker = sticker,
                                modifier = Modifier.size(artSize)
                            )
                        }
                    }
                }

                // 底部单行紧凑主题铭牌
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(
                            when {
                                unlocked && isFocused -> accentColor
                                unlocked -> accentColor.copy(alpha = 0.15f)
                                else -> Color(0xFFE5DCC9)
                            }
                        )
                        .padding(horizontal = if (ultraCompact) 2.dp else if (compact) 4.dp else 6.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = title,
                        fontSize = when {
                            ultraCompact -> 11.sp
                            compact -> 12.sp
                            else -> 13.sp
                        },
                        fontWeight = FontWeight.ExtraBold,
                        color = if (unlocked && isFocused) Color.White else TextWarmDark,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}
