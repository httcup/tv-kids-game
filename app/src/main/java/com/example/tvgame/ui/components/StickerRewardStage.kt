package com.example.tvgame.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.tvgame.audio.KidsAudioManager
import com.example.tvgame.data.StickerId
import com.example.tvgame.i18n.AppLanguage
import com.example.tvgame.i18n.AppStringsProvider
import com.example.tvgame.i18n.LocalizedText
import com.example.tvgame.plugin.music.CuteDrumIllustration
import com.example.tvgame.ui.theme.CreamBorder
import com.example.tvgame.ui.theme.CreamCard
import com.example.tvgame.ui.theme.IslandHomeMain
import com.example.tvgame.ui.theme.LocalTvPerformanceProfile
import com.example.tvgame.ui.theme.StarGold
import com.example.tvgame.ui.theme.TextWarmDark
import com.example.tvgame.ui.theme.TextWarmMuted
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private val StepBridgeOrange = Color(0xFFFF8C42)
private val StepBridgeGreen = Color(0xFF52B788)

/**
 * 统一的关卡完成舞台：
 * - 若处于「每日 3 小节连播包」的第 1 或第 2 节（`dailyCtx.stepNumber < dailyCtx.totalSteps`）：
 *   自动切换为轻快连贯的 **「过关驿站 · 下一节预告舞台」**，即刻落库本节奖励并展示下一节大图标，按 OK 直接进下一节；
 * - 若处于连播包最后 1 节或自由选岛单关：
 *   上演盛大 **「立体模切贴纸诞生秀」**（双层旋转光环 + 16 瓣模切白边贴纸 Q 弹破壳 + 斜向闪膜流光 + 双波次全屏礼花）。
 */
@Composable
fun StickerRewardStage(
    language: AppLanguage,
    audioManager: KidsAudioManager,
    sticker: StickerId,
    earnedStars: Int,
    accentColor: Color,
    onGrantReward: () -> Unit,
    onBackToHome: () -> Unit,
    onReplay: () -> Unit
) {
    val dailyCtx = LocalDailySessionContext.current
    if (dailyCtx != null && dailyCtx.stepNumber < dailyCtx.totalSteps) {
        DailyStepBridgeStage(
            language = language,
            audioManager = audioManager,
            dailyCtx = dailyCtx,
            accentColor = accentColor,
            onGrantReward = onGrantReward,
            onContinueNextStep = onBackToHome
        )
        return
    }

    val effectiveSticker = dailyCtx?.primaryRewardSticker ?: sticker
    val strings = AppStringsProvider.get(language)
    val perf = LocalTvPerformanceProfile.current
    val scope = rememberCoroutineScope()
    val primaryFocus = remember { FocusRequester() }

    var rewardGranted by remember { mutableStateOf(false) }
    var fireworkBurstKey by remember { mutableIntStateOf(0) }
    val medalScale = remember { Animatable(0.16f) }
    val medalRotation = remember { Animatable(-14f) }
    val shimmerProgress = remember { Animatable(0f) }
    val bannerAlpha = remember { Animatable(0f) }

    suspend fun playStickerShow(replayVoice: Boolean) {
        fireworkBurstKey += 1
        audioManager.playSuccessChime()
        if (replayVoice) {
            audioManager.speak(effectiveSticker.voiceLine(language))
        }
        shimmerProgress.snapTo(0f)
        if (perf.isLowPowerDevice) {
            medalScale.animateTo(1f, tween(260, easing = FastOutSlowInEasing))
            medalRotation.snapTo(0f)
            bannerAlpha.animateTo(1f, tween(200))
            shimmerProgress.animateTo(1f, tween(520))
        } else {
            scope.launch {
                bannerAlpha.animateTo(1f, tween(280))
            }
            medalScale.animateTo(
                targetValue = 1.08f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioLowBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
            fireworkBurstKey += 1
            scope.launch {
                shimmerProgress.animateTo(1f, tween(760, easing = FastOutSlowInEasing))
            }
            listOf(11f, -9f, 6f, -3f, 0f).forEach { deg ->
                medalRotation.animateTo(deg, tween(95))
            }
            medalScale.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy))
        }
    }

    LaunchedEffect(Unit) {
        if (!rewardGranted) {
            rewardGranted = true
            onGrantReward()
        }
        delay(90L)
        runCatching { primaryFocus.requestFocus() }
        playStickerShow(replayVoice = true)
    }

    val ambientSpin: Float
    val sparklePulse: Float
    if (perf.enableAmbientAnimations) {
        val infinite = rememberInfiniteTransition(label = "sticker_reward_ambient")
        val spin by infinite.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(tween(16000, easing = LinearEasing), RepeatMode.Restart),
            label = "outer_spin"
        )
        val pulse by infinite.animateFloat(
            initialValue = 0.45f,
            targetValue = 1.0f,
            animationSpec = infiniteRepeatable(tween(900, easing = FastOutSlowInEasing), RepeatMode.Reverse),
            label = "sparkle_twinkle"
        )
        ambientSpin = spin
        sparklePulse = pulse
    } else {
        ambientSpin = 18f
        sparklePulse = 0.88f
    }

    val rewardBannerTitle = remember(language, effectiveSticker) {
        "★ ${effectiveSticker.title(language)}"
    }

    val finishBtnText = if (dailyCtx != null) {
        LocalizedText(
            "✓ 完成今日课程",
            "✓ All Done!",
            "✓ きょう完了！",
            "✓ 오늘 수업 완료!",
            "✓ ¡Listo por hoy!",
            "✓ Terminé !",
            "✓ 完成今日課程",
            "✓ Hoàn thành!",
            "✓ Concluído!"
        ).get(language)
    } else {
        strings.btnBackHome
    }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // 1. 顶部连播满贯进度条（或单关星星勋章）+ 金色丝带标题
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.graphicsLayer { alpha = bannerAlpha.value }
            ) {
                if (dailyCtx != null) {
                    DailyStepTrainStrip(
                        completedCount = dailyCtx.totalSteps,
                        activeNextStep = null,
                        totalSteps = dailyCtx.totalSteps
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                } else if (earnedStars > 0) {
                    LevelStarBadge(
                        earnedStars = earnedStars,
                        totalStars = earnedStars,
                        lowPower = perf.isLowPowerDevice
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }
                Surface(
                    color = CreamCard,
                    shape = RoundedCornerShape(28.dp),
                    shadowElevation = if (perf.enableRichShadows) 6.dp else 2.dp
                ) {
                    Text(
                        text = rewardBannerTitle,
                        fontSize = 27.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = TextWarmDark,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .border(3.5.dp, StarGold, RoundedCornerShape(28.dp))
                            .padding(horizontal = 26.dp, vertical = 8.dp)
                    )
                }
            }

            // 2. 中央盛大「立体模切白边贴纸 + 双层星芒舞台」
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(238.dp)
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val c = Offset(size.width / 2f, size.height / 2f)
                    val maxR = size.minDimension * 0.50f

                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                StarGold.copy(alpha = 0.36f),
                                accentColor.copy(alpha = 0.16f),
                                Color.Transparent
                            ),
                            center = c,
                            radius = maxR
                        ),
                        radius = maxR,
                        center = c
                    )

                    rotate(degrees = ambientSpin, pivot = c) {
                        drawSunburstRays(c, maxR * 0.96f, 12, StarGold.copy(alpha = 0.38f))
                    }
                    rotate(degrees = -ambientSpin * 0.7f, pivot = c) {
                        drawSunburstRays(c, maxR * 0.80f, 8, accentColor.copy(alpha = 0.24f))
                    }

                    val sparkleAngles = listOf(-150f, -120f, -55f, -22f, 24f, 58f, 125f, 156f)
                    sparkleAngles.forEachIndexed { idx, deg ->
                        val rad = (deg * PI / 180.0).toFloat()
                        val dist = maxR * (if (idx % 2 == 0) 0.90f else 0.78f)
                        val pt = Offset(c.x + cos(rad) * dist, c.y + sin(rad) * dist)
                        val localPulse = if (idx % 2 == 0) sparklePulse else (1.35f - sparklePulse * 0.5f)
                        val starColor = if (idx % 2 == 0) StarGold else lerp(accentColor, Color.White, 0.25f)
                        drawFourPointSparkle(
                            center = pt,
                            radius = (if (idx % 3 == 0) 13f else 9.5f) * localPulse,
                            color = starColor.copy(alpha = (0.88f * localPulse).coerceIn(0.3f, 1f))
                        )
                    }
                }

                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(182.dp)
                        .graphicsLayer {
                            scaleX = medalScale.value
                            scaleY = medalScale.value
                            rotationZ = medalRotation.value
                        }
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawScallopedStickerSeal(accentColor = accentColor)
                    }

                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(146.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        lerp(accentColor, Color.White, 0.80f),
                                        Color(0xFFFFFDF8),
                                        lerp(accentColor, Color.White, 0.72f)
                                    )
                                )
                            )
                            .border(4.dp, accentColor.copy(alpha = 0.78f), CircleShape)
                    ) {
                        StickerRewardArtwork(
                            sticker = effectiveSticker,
                            modifier = Modifier.size(116.dp)
                        )

                        val s = shimmerProgress.value
                        if (s in 0.02f..0.98f) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val bandCenter = -size.width * 0.4f + s * size.width * 1.8f
                                drawRect(
                                    brush = Brush.linearGradient(
                                        colors = listOf(
                                            Color.Transparent,
                                            Color.White.copy(alpha = 0.58f),
                                            Color.Transparent
                                        ),
                                        start = Offset(bandCenter - 44f, 0f),
                                        end = Offset(bandCenter + 44f, size.height)
                                    )
                                )
                            }
                        }
                    }
                }

                LittleBearAvatar(
                    cheer = true,
                    modifier = Modifier
                        .size(58.dp)
                        .align(Alignment.BottomEnd)
                        .offset(x = 8.dp, y = (-4).dp)
                        .graphicsLayer { alpha = bannerAlpha.value }
                )
            }

            // 3. 底部清爽遥控器操作栏
            Row(
                horizontalArrangement = Arrangement.spacedBy(18.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ToyActionButton(
                    text = "🔊",
                    containerColor = CreamCard,
                    contentColor = TextWarmDark,
                    fontSize = 22.sp,
                    onFocused = { audioManager.playFocusTick() },
                    onClick = {
                        scope.launch {
                            medalScale.snapTo(0.84f)
                            playStickerShow(replayVoice = true)
                        }
                    },
                    modifier = Modifier
                        .height(58.dp)
                        .width(108.dp)
                )
                ToyActionButton(
                    text = finishBtnText,
                    containerColor = IslandHomeMain,
                    fontSize = 20.sp,
                    onFocused = { audioManager.playFocusTick() },
                    onClick = onBackToHome,
                    modifier = Modifier
                        .focusRequester(primaryFocus)
                        .height(60.dp)
                        .width(228.dp)
                )
                if (dailyCtx == null) {
                    ToyActionButton(
                        text = strings.btnReplay,
                        containerColor = accentColor,
                        fontSize = 20.sp,
                        onFocused = { audioManager.playFocusTick() },
                        onClick = onReplay,
                        modifier = Modifier
                            .height(60.dp)
                            .width(188.dp)
                    )
                }
            }
        }

        CelebrationConfettiOverlay(
            burstKey = fireworkBurstKey,
            grandCelebration = true
        )
    }
}

/**
 * 每日 3 小节连播包专用的「中场过关驿站」（第 1 节 → 第 2 节、第 2 节 → 第 3 节）：
 * - 自动点亮已完成小节打 ✓，大尺寸预告下一节插画，按一次 OK 立即无缝开玩下一节！
 */
@Composable
private fun DailyStepBridgeStage(
    language: AppLanguage,
    audioManager: KidsAudioManager,
    dailyCtx: DailySessionUiContext,
    accentColor: Color,
    onGrantReward: () -> Unit,
    onContinueNextStep: () -> Unit
) {
    val perf = LocalTvPerformanceProfile.current
    val nextBtnFocus = remember { FocusRequester() }
    var rewardGranted by remember { mutableStateOf(false) }
    var burstKey by remember { mutableIntStateOf(0) }
    val popScale = remember { Animatable(0.35f) }

    val nextTitle = dailyCtx.nextStepTitle?.get(language) ?: ""
    val bridgeVoice = remember(language, dailyCtx.stepNumber, nextTitle) {
        LocalizedText(
            "太棒啦！第 ${dailyCtx.stepNumber} 节完成！按确认键玩下一节：$nextTitle！",
            "Awesome! Part ${dailyCtx.stepNumber} done! Press OK for next: $nextTitle!",
            "やったね！つぎは「$nextTitle」！OK をおしてね！",
            "참 잘했어요! 다음은 $nextTitle! 확인 버튼을 눌러요!",
            "¡Genial! Pulsa OK para seguir con $nextTitle.",
            "Super ! Appuie sur OK pour la suite : $nextTitle !",
            "太棒啦！第 ${dailyCtx.stepNumber} 節完成！按確認鍵玩下一節：$nextTitle！",
            "Giỏi quá! Bấm OK sang phần tiếp: $nextTitle!",
            "Muito bem! Aperte OK para o próximo: $nextTitle!"
        ).get(language)
    }

    val nextBtnLabel = remember(language) {
        LocalizedText(
            "下一节 ▶",
            "Next ▶",
            "つぎへ ▶",
            "다음 ▶",
            "Siguiente ▶",
            "Suivant ▶",
            "下一節 ▶",
            "Tiếp ▶",
            "Próximo ▶"
        ).get(language)
    }

    LaunchedEffect(Unit) {
        if (!rewardGranted) {
            rewardGranted = true
            onGrantReward()
        }
        burstKey += 1
        audioManager.playSuccessChime()
        audioManager.speak(bridgeVoice)
        delay(80L)
        runCatching { nextBtnFocus.requestFocus() }
        popScale.animateTo(
            targetValue = 1f,
            animationSpec = if (perf.isLowPowerDevice) {
                tween(220, easing = FastOutSlowInEasing)
            } else {
                spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMediumLow)
            }
        )
    }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // 顶部：三节连播小火车进度条（① ✓ ── ② 发光 ── ③）
            DailyStepTrainStrip(
                completedCount = dailyCtx.stepNumber,
                activeNextStep = dailyCtx.stepNumber + 1,
                totalSteps = dailyCtx.totalSteps
            )

            // 中央：下一节大图标欢乐登场预告卡
            Surface(
                color = CreamCard,
                shape = RoundedCornerShape(36.dp),
                shadowElevation = if (perf.enableRichShadows) 8.dp else 2.dp,
                modifier = Modifier
                    .width(490.dp)
                    .height(252.dp)
                    .graphicsLayer {
                        scaleX = popScale.value
                        scaleY = popScale.value
                    }
                    .border(4.dp, StepBridgeOrange, RoundedCornerShape(36.dp))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color(0xFFFFF4DA), CreamCard)
                            )
                        )
                        .padding(horizontal = 28.dp, vertical = 18.dp)
                ) {
                    RotatingSunburst(
                        color = StarGold,
                        modifier = Modifier
                            .size(182.dp)
                            .align(Alignment.Center)
                    )

                    Row(
                        modifier = Modifier.fillMaxSize(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        LittleBearAvatar(
                            cheer = true,
                            modifier = Modifier.size(84.dp)
                        )

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            FloatingJoyBox(
                                active = true,
                                modifier = Modifier.size(124.dp)
                            ) {
                                Box(
                                    modifier = Modifier.fillMaxSize(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    val iconSlot = dailyCtx.nextStepIcon
                                    if (iconSlot != null) {
                                        iconSlot(Modifier.fillMaxSize(0.92f))
                                    } else {
                                        StickerRewardArtwork(
                                            sticker = dailyCtx.primaryRewardSticker,
                                            modifier = Modifier.size(108.dp)
                                        )
                                    }
                                }
                            }
                            if (nextTitle.isNotBlank()) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = nextTitle,
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = TextWarmDark,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }

            // 底部：默认聚焦的「下一节 ▶」大按钮 + 重听语音键
            Row(
                horizontalArrangement = Arrangement.spacedBy(18.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ToyActionButton(
                    text = "🔊",
                    containerColor = CreamCard,
                    contentColor = TextWarmDark,
                    fontSize = 22.sp,
                    onFocused = { audioManager.playFocusTick() },
                    onClick = { audioManager.speak(bridgeVoice) },
                    modifier = Modifier
                        .height(58.dp)
                        .width(104.dp)
                )
                ToyActionButton(
                    text = nextBtnLabel,
                    containerColor = StepBridgeOrange,
                    fontSize = 22.sp,
                    onFocused = { audioManager.playFocusTick() },
                    onClick = onContinueNextStep,
                    modifier = Modifier
                        .focusRequester(nextBtnFocus)
                        .height(64.dp)
                        .width(248.dp)
                )
            }
        }

        CelebrationConfettiOverlay(
            burstKey = burstKey,
            grandCelebration = false
        )
    }
}

/**
 * 直观零阅读门槛的「每日 3 节进度条」（① ✓ ── ② ── ③）
 */
@Composable
fun DailyStepTrainStrip(
    completedCount: Int,
    activeNextStep: Int?,
    totalSteps: Int,
    modifier: Modifier = Modifier
) {
    Surface(
        color = CreamCard,
        shape = RoundedCornerShape(28.dp),
        shadowElevation = 3.dp,
        modifier = modifier
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier
                .border(2.5.dp, CreamBorder, RoundedCornerShape(28.dp))
                .padding(horizontal = 18.dp, vertical = 8.dp)
        ) {
            for (step in 1..totalSteps) {
                val isDone = step <= completedCount
                val isNext = step == activeNextStep
                val circleBg = when {
                    isDone -> StepBridgeGreen
                    isNext -> StepBridgeOrange
                    else -> Color(0xFFEAE2D3)
                }
                val fg = if (isDone || isNext) Color.White else TextWarmMuted

                Box(
                    modifier = Modifier
                        .size(if (isNext) 38.dp else 34.dp)
                        .clip(CircleShape)
                        .background(circleBg)
                        .border(
                            width = if (isNext) 2.5.dp else 1.5.dp,
                            color = if (isNext) StarGold else Color.White,
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (isDone) "✓" else "$step",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = fg
                    )
                }

                if (step < totalSteps) {
                    Box(
                        modifier = Modifier
                            .width(24.dp)
                            .height(4.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(if (step < completedCount) StepBridgeGreen else CreamBorder)
                    )
                }
            }
        }
    }
}

@Composable
fun StickerRewardArtwork(
    sticker: StickerId,
    modifier: Modifier = Modifier
) {
    when (sticker) {
        StickerId.RAINBOW_BASKET -> RainbowBasketIllustration(modifier = modifier)
        StickerId.MAGIC_CAULDRON -> MagicCauldronIllustration(
            liquidColor = Color(0xFFFF8C42),
            bubbleLift = 8f,
            modifier = modifier
        )
        StickerId.FLUFFY_SHEEP -> CuteSheepIllustration(modifier = modifier)
        StickerId.BEAR_TRIO -> CuteBearDollIllustration(
            bodyColor = Color(0xFF8C6FD1),
            bellyColor = Color(0xFFF0E9FF),
            modifier = modifier
        )
        StickerId.MUSIC_DRUM -> CuteDrumIllustration(modifier = modifier)
    }
}

private fun DrawScope.drawScallopedStickerSeal(accentColor: Color) {
    val cx = size.width * 0.5f
    val cy = size.height * 0.5f
    val baseR = size.minDimension * 0.425f
    val lobeR = size.minDimension * 0.088f
    val count = 16

    drawCircle(
        color = Color(0xFF3A2A1E).copy(alpha = 0.18f),
        radius = baseR + lobeR * 0.55f,
        center = Offset(cx, cy + 6f)
    )
    for (i in 0 until count) {
        val a = (i * 360.0 / count) * PI / 180.0
        val lx = cx + (baseR * cos(a)).toFloat()
        val ly = cy + (baseR * sin(a)).toFloat()
        drawCircle(
            color = CreamBorder.copy(alpha = 0.85f),
            radius = lobeR + 1.8f,
            center = Offset(lx, ly + 3f)
        )
    }

    val dieCutWhite = Color(0xFFFFFEFA)
    drawCircle(color = dieCutWhite, radius = baseR + lobeR * 0.35f, center = Offset(cx, cy))
    for (i in 0 until count) {
        val a = (i * 360.0 / count) * PI / 180.0
        val lx = cx + (baseR * cos(a)).toFloat()
        val ly = cy + (baseR * sin(a)).toFloat()
        drawCircle(color = dieCutWhite, radius = lobeR, center = Offset(lx, ly))
    }

    drawCircle(
        color = lerp(accentColor, StarGold, 0.5f).copy(alpha = 0.35f),
        radius = baseR * 0.96f,
        center = Offset(cx, cy)
    )
}

private fun DrawScope.drawSunburstRays(
    center: Offset,
    radius: Float,
    rayCount: Int,
    color: Color
) {
    val stepDeg = 360.0 / rayCount
    val halfSweep = stepDeg * 0.22
    val path = Path().apply {
        for (i in 0 until rayCount) {
            val a1 = (i * stepDeg - halfSweep) * PI / 180.0
            val a2 = (i * stepDeg + halfSweep) * PI / 180.0
            moveTo(center.x, center.y)
            lineTo(center.x + (radius * cos(a1)).toFloat(), center.y + (radius * sin(a1)).toFloat())
            lineTo(center.x + (radius * cos(a2)).toFloat(), center.y + (radius * sin(a2)).toFloat())
            close()
        }
    }
    drawPath(path, color = color)
}

private fun DrawScope.drawFourPointSparkle(
    center: Offset,
    radius: Float,
    color: Color
) {
    val waist = radius * 0.26f
    val path = Path().apply {
        moveTo(center.x, center.y - radius)
        lineTo(center.x + waist, center.y - waist)
        lineTo(center.x + radius, center.y)
        lineTo(center.x + waist, center.y + waist)
        lineTo(center.x, center.y + radius)
        lineTo(center.x - waist, center.y + waist)
        lineTo(center.x - radius, center.y)
        lineTo(center.x - waist, center.y - waist)
        close()
    }
    drawPath(path, color = color)
}
