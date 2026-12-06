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
import com.example.tvgame.plugin.music.CuteDrumIllustration
import com.example.tvgame.ui.theme.CreamBorder
import com.example.tvgame.ui.theme.CreamCard
import com.example.tvgame.ui.theme.IslandHomeMain
import com.example.tvgame.ui.theme.LocalTvPerformanceProfile
import com.example.tvgame.ui.theme.StarGold
import com.example.tvgame.ui.theme.TextWarmDark
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * 统一的关卡完成「立体模切贴纸诞生秀」奖励舞台：
 * 1. 进入完成页即刻落库保存星星与贴纸（防止幼儿按返回键丢失通关奖励）
 * 2. 无需额外点击盲盒，自动上演：双层旋转光环 + 16 瓣立体模切白边贴纸 Q 弹破壳弹出 + 左右欢跳摇摆 + 斜向闪卡流光扫过 + 环绕闪烁四角星芒 + 双波次全屏礼花
 * 3. 支持点击「🔊 听贴纸说话」再次触发贴纸欢舞与礼花，或一键「回小岛首页 / 再玩一次」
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
            audioManager.speak(sticker.voiceLine(language))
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

    val rewardBannerTitle = remember(language, sticker) {
        "★ ${sticker.title(language)}"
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
            // 1. 顶部星星勋章 + 金色丝带标题
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.graphicsLayer { alpha = bannerAlpha.value }
            ) {
                if (earnedStars > 0) {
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

                    // 柔和暖金放射底光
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

                    // 外圈暖金旋转光芒 + 内圈主题色反向光芒
                    rotate(degrees = ambientSpin, pivot = c) {
                        drawSunburstRays(c, maxR * 0.96f, 12, StarGold.copy(alpha = 0.38f))
                    }
                    rotate(degrees = -ambientSpin * 0.7f, pivot = c) {
                        drawSunburstRays(c, maxR * 0.80f, 8, accentColor.copy(alpha = 0.24f))
                    }

                    // 环绕闪烁四角星芒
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

                // 立体模切贴纸奖章主体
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
                    // 16 瓣模切白边花朵贴纸底座 + 贴地柔影
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawScallopedStickerSeal(accentColor = accentColor)
                    }

                    // 内层绘本柔和渐变圆盘 + 贴纸插画 + 闪卡流光扫光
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
                            sticker = sticker,
                            modifier = Modifier.size(116.dp)
                        )

                        // 斜向珍珠闪膜扫光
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

                // 右下角欢呼小熊陪宝宝一起庆祝
                LittleBearAvatar(
                    cheer = true,
                    modifier = Modifier
                        .size(58.dp)
                        .align(Alignment.BottomEnd)
                        .offset(x = 8.dp, y = (-4).dp)
                        .graphicsLayer { alpha = bannerAlpha.value }
                )
            }

            // 3. 底部清爽遥控器操作栏（去除幼儿看不懂的冗长说明文字）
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
                    text = strings.btnBackHome,
                    containerColor = IslandHomeMain,
                    fontSize = 20.sp,
                    onFocused = { audioManager.playFocusTick() },
                    onClick = onBackToHome,
                    modifier = Modifier
                        .focusRequester(primaryFocus)
                        .height(60.dp)
                        .width(210.dp)
                )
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

        // 顶层双礼炮盛大星星彩带礼花（不拦截焦点）
        CelebrationConfettiOverlay(
            burstKey = fireworkBurstKey,
            grandCelebration = true
        )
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

    // 底部柔和立体贴纸阴影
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

    // 纯净暖白模切花边层
    val dieCutWhite = Color(0xFFFFFEFA)
    drawCircle(color = dieCutWhite, radius = baseR + lobeR * 0.35f, center = Offset(cx, cy))
    for (i in 0 until count) {
        val a = (i * 360.0 / count) * PI / 180.0
        val lx = cx + (baseR * cos(a)).toFloat()
        val ly = cy + (baseR * sin(a)).toFloat()
        drawCircle(color = dieCutWhite, radius = lobeR, center = Offset(lx, ly))
    }

    // 微弱金色内衬环，突显奖章感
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
