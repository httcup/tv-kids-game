package com.example.tvgame.game

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.tvgame.audio.KidsAudioManager
import com.example.tvgame.audio.VoiceCue
import com.example.tvgame.i18n.AppLanguage
import com.example.tvgame.i18n.AppStringsProvider
import com.example.tvgame.ui.components.RemoteGuideBar
import com.example.tvgame.ui.components.ToyFocusCard
import com.example.tvgame.ui.theme.CreamCard
import com.example.tvgame.ui.theme.FocusRingGold
import com.example.tvgame.ui.theme.TextWarmDark
import kotlinx.coroutines.delay

/**
 * 家长护眼休息模式：
 * 累计完成 3 个关卡后自动进入温和的“星空晚安”界面，
 * 需要家长通过遥控器解答一道简单的两位加法题才能继续游玩。
 */
@Composable
fun EyeCareRestScreen(
    language: AppLanguage,
    audioManager: KidsAudioManager,
    onUnlocked: () -> Unit
) {
    val strings = AppStringsProvider.get(language)
    val a = remember { (6..9).random() }
    val b = remember { (4..8).random() }
    val answer = a + b
    val options = remember(a, b) {
        listOf(answer - 2, answer, answer + 3).shuffled()
    }

    var hintMessage by remember { mutableStateOf<String?>(null) }
    val firstFocus = remember { FocusRequester() }

    val enableAmbient = com.example.tvgame.ui.theme.LocalTvPerformanceProfile.current.enableAmbientAnimations
    val zzzFloat = if (enableAmbient) {
        val infiniteTransition = rememberInfiniteTransition(label = "sleep_anim")
        val anim by infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = -16f,
            animationSpec = infiniteRepeatable(
                animation = tween(1600, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "zzz_float"
        )
        anim
    } else {
        -6f
    }

    // 拦截返回键，防止孩子直接按返回跳过护眼提醒
    BackHandler {
        audioManager.playGentleRetry()
    }

    LaunchedEffect(Unit) {
        audioManager.speak(strings.eyeCareVoice, VoiceCue.EYE_CARE_SLEEP)
        delay(150L)
        runCatching { firstFocus.requestFocus() }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF1F2B4D), Color(0xFF2D3E68), Color(0xFF3E517A))
                )
            )
            .padding(horizontal = 48.dp, vertical = 28.dp)
    ) {
        // 温柔星空与弯月装饰
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            // 弯月
            drawCircle(Color(0xFFFBE79A), radius = 44f, center = Offset(w * 0.88f, h * 0.14f))
            drawCircle(Color(0xFF1F2B4D), radius = 38f, center = Offset(w * 0.895f, h * 0.125f))
            // 柔和星星
            listOf(
                Offset(w * 0.10f, h * 0.12f),
                Offset(w * 0.22f, h * 0.24f),
                Offset(w * 0.72f, h * 0.18f),
                Offset(w * 0.80f, h * 0.30f),
                Offset(w * 0.15f, h * 0.44f)
            ).forEach { pos ->
                drawCircle(Color(0xFFFFF3B0).copy(alpha = 0.8f), radius = 5f, center = pos)
            }
        }

        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Spacer(modifier = Modifier.height(6.dp))

            // 盖被子打瞌睡的小熊插画 + 漂浮 Zzz
            Box(contentAlignment = Alignment.TopEnd) {
                SleepingBearIllustration(modifier = Modifier.size(154.dp))
                Text(
                    text = "Zzz...",
                    fontSize = 26.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFFFBE79A),
                    modifier = Modifier.offset(x = 24.dp, y = zzzFloat.dp)
                )
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = strings.eyeCareTitle,
                    fontSize = 34.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFFFFF8E8)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = strings.eyeCareSub,
                    fontSize = 19.sp,
                    color = Color(0xFFD5E1F8)
                )
            }

            // 家长简单算式解锁区
            Surface(
                color = CreamCard.copy(alpha = 0.96f),
                shape = RoundedCornerShape(32.dp),
                modifier = Modifier
                    .fillMaxWidth(0.76f)
                    .border(4.dp, FocusRingGold.copy(alpha = 0.7f), RoundedCornerShape(32.dp))
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 28.dp, vertical = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = strings.eyeCareGatePrompt(a, b),
                        fontSize = 24.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = TextWarmDark
                    )
                    if (hintMessage != null) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = hintMessage.orEmpty(),
                            fontSize = 16.sp,
                            color = Color(0xFFD95353),
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                        options.forEachIndexed { idx, value ->
                            ToyFocusCard(
                                modifier = (if (idx == 0) Modifier.focusRequester(firstFocus) else Modifier)
                                    .width(132.dp)
                                    .height(74.dp),
                                baseColor = Color(0xFFF3EFE3),
                                depthColor = Color(0xFFD7CEB8),
                                cornerRadius = 22.dp,
                                focusedScale = 1.12f,
                                onFocused = { audioManager.playFocusTick() },
                                onSelected = {
                                    if (value == answer) {
                                        audioManager.playSuccessChime()
                                        audioManager.speak(strings.eyeCareUnlockedVoice)
                                        onUnlocked()
                                    } else {
                                        hintMessage = strings.eyeCareWrongHint
                                        audioManager.playGentleRetry()
                                    }
                                }
                            ) {
                                Box(
                                    modifier = Modifier.fillMaxSize(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "$value",
                                        fontSize = 30.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = TextWarmDark
                                    )
                                }
                            }
                        }
                    }
                }
            }

            RemoteGuideBar(hints = strings.eyeCareGuide)
        }
    }
}

@Composable
private fun SleepingBearIllustration(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val fur = Color(0xFFC68B59)
        val earInner = Color(0xFFFFD6BA)
        val blanket = Color(0xFF7CB9E8)
        val pillow = Color(0xFFFFF8E8)

        // 枕头
        drawRoundRect(
            color = pillow,
            topLeft = Offset(w * 0.10f, h * 0.24f),
            size = Size(w * 0.80f, h * 0.44f),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(32f, 32f)
        )
        // 小熊耳朵与头
        drawCircle(fur, radius = w * 0.12f, center = Offset(w * 0.30f, h * 0.28f))
        drawCircle(earInner, radius = w * 0.06f, center = Offset(w * 0.30f, h * 0.28f))
        drawCircle(fur, radius = w * 0.12f, center = Offset(w * 0.70f, h * 0.28f))
        drawCircle(earInner, radius = w * 0.06f, center = Offset(w * 0.70f, h * 0.28f))
        drawCircle(fur, radius = w * 0.26f, center = Offset(w * 0.50f, h * 0.48f))

        // 闭眼睡觉表情
        drawArc(
            color = TextWarmDark,
            startAngle = 15f,
            sweepAngle = 150f,
            useCenter = false,
            topLeft = Offset(w * 0.34f, h * 0.42f),
            size = Size(w * 0.12f, h * 0.08f),
            style = Stroke(width = 4f)
        )
        drawArc(
            color = TextWarmDark,
            startAngle = 15f,
            sweepAngle = 150f,
            useCenter = false,
            topLeft = Offset(w * 0.54f, h * 0.42f),
            size = Size(w * 0.12f, h * 0.08f),
            style = Stroke(width = 4f)
        )
        // 小被子
        drawRoundRect(
            color = blanket,
            topLeft = Offset(w * 0.14f, h * 0.60f),
            size = Size(w * 0.72f, h * 0.30f),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(28f, 28f)
        )
    }
}
