package com.example.tvgame.game

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.sp
import com.example.tvgame.audio.KidsAudioManager
import com.example.tvgame.audio.VoiceCue
import com.example.tvgame.i18n.AppLanguage
import com.example.tvgame.i18n.AppStringsProvider
import com.example.tvgame.ui.components.KidsLevelTopBar
import com.example.tvgame.ui.components.MagicCauldronIllustration
import com.example.tvgame.ui.components.MascotPromptBubble
import com.example.tvgame.ui.components.PaintBottleIllustration
import com.example.tvgame.ui.components.RemoteGuideBar
import com.example.tvgame.ui.components.RotatingSunburst
import com.example.tvgame.ui.components.StorybookTvScaffold
import com.example.tvgame.ui.components.ToyActionButton
import com.example.tvgame.ui.components.ToyFocusCard
import com.example.tvgame.ui.theme.LocalTvPerformanceProfile
import com.example.tvgame.ui.theme.CreamBorder
import com.example.tvgame.ui.theme.CreamCard
import com.example.tvgame.ui.theme.FocusRingGold
import com.example.tvgame.ui.theme.IslandColorMain
import com.example.tvgame.ui.theme.IslandHomeMain
import com.example.tvgame.ui.theme.TextWarmDark
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

/**
 * 颜色岛第 3 关：颜料魔法锅（红+黄=橙、蓝+黄=绿、红+蓝=紫）
 */
@Composable
fun ColorMixCauldronScreen(
    language: AppLanguage,
    audioManager: KidsAudioManager,
    onLevelCompleted: (stars: Int) -> Unit,
    onBack: () -> Unit,
    contentManifest: String = GameContentIds.COLOR_MIX
) {
    val context = LocalContext.current
    val colorMixRounds = remember(contentManifest) {
        GameContentJsonLoader.loadColorMix(context, contentManifest)
    }
    val strings = AppStringsProvider.get(language)
    var roundIndex by remember { mutableIntStateOf(0) }
    var earnedStars by remember { mutableIntStateOf(0) }
    var isComplete by remember { mutableStateOf(false) }
    var stickerOpened by remember { mutableStateOf(false) }
    var isMixedSuccess by remember { mutableStateOf(false) }
    var isTransitioning by remember { mutableStateOf(false) }
    var wrongShakeId by remember { mutableStateOf<String?>(null) }
    var feedbackText by remember { mutableStateOf<String?>(null) }

    val scope = rememberCoroutineScope()
    val currentRound = colorMixRounds[roundIndex]
    val firstFocus = remember(currentRound.id) { FocusRequester() }

    val enableAmbient = LocalTvPerformanceProfile.current.enableAmbientAnimations
    val bubbleLift = if (enableAmbient) {
        val bubbleTransition = rememberInfiniteTransition(label = "cauldron_bubble")
        val anim by bubbleTransition.animateFloat(
            initialValue = 0f,
            targetValue = 16f,
            animationSpec = infiniteRepeatable(
                animation = tween(1100, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "bubble_y"
        )
        anim
    } else {
        8f
    }

    val animatedPotColor by animateColorAsState(
        targetValue = if (isMixedSuccess) currentRound.resultColor else Color(0xFFCFD8DC),
        animationSpec = tween(durationMillis = 550),
        label = "pot_liquid_color"
    )

    BackHandler {
        audioManager.speak(strings.backToHomeVoice)
        onBack()
    }

    LaunchedEffect(roundIndex, isComplete, language) {
        if (!isComplete) {
            isMixedSuccess = false
            feedbackText = null
            wrongShakeId = null
            audioManager.speak(
                strings.mixVoice(currentRound.leftName(language), currentRound.rightName(language)),
                currentRound.voiceCue
            )
            delay(120L)
            runCatching { firstFocus.requestFocus() }
        } else {
            audioManager.speak(strings.mixRewardVoice)
        }
    }

    StorybookTvScaffold {
        if (isComplete) {
            ColorMixRewardView(
                language = language,
                audioManager = audioManager,
                stickerOpened = stickerOpened,
                onOpenSticker = {
                    stickerOpened = true
                    onLevelCompleted(colorMixRounds.size)
                    audioManager.playSuccessChime()
                    audioManager.speak(strings.mixStickerOpenedVoice)
                },
                onBackToHome = onBack,
                onReplay = {
                    roundIndex = 0
                    earnedStars = 0
                    isComplete = false
                    stickerOpened = false
                    isMixedSuccess = false
                    isTransitioning = false
                }
            )
        } else {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                KidsLevelTopBar(
                    islandTitle = strings.mixTitle,
                    accentColor = IslandColorMain,
                    earnedStars = earnedStars,
                    totalStars = colorMixRounds.size
                )

                MascotPromptBubble(
                    title = strings.mixPrompt(
                        currentRound.leftName(language),
                        currentRound.rightName(language)
                    ),
                    subtitle = feedbackText ?: strings.mixSubDefault,
                    accentColor = IslandColorMain
                )

                // 魔法混色公式 + 冒泡魔法锅展示区
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(24.dp)
                ) {
                    ColorDropletBadge(
                        color = currentRound.leftColor,
                        label = currentRound.leftName(language)
                    )
                    Text(
                        text = "+",
                        fontSize = 36.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = TextWarmDark
                    )
                    ColorDropletBadge(
                        color = currentRound.rightColor,
                        label = currentRound.rightName(language)
                    )
                    Text(
                        text = "=",
                        fontSize = 36.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = TextWarmDark
                    )
                    MagicCauldronIllustration(
                        liquidColor = animatedPotColor,
                        bubbleLift = bubbleLift,
                        modifier = Modifier.size(146.dp)
                    )
                }

                // 底部 3 个颜料瓶选项
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(28.dp, Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    currentRound.options.forEachIndexed { idx, choice ->
                        val shakeOffset = remember(currentRound.id, choice.id) { Animatable(0f) }
                        val isShaking = wrongShakeId == choice.id
                        LaunchedEffect(isShaking) {
                            if (isShaking) {
                                listOf(-16f, 16f, -10f, 10f, 0f).forEach { target ->
                                    shakeOffset.animateTo(target, animationSpec = tween(75))
                                }
                            }
                        }

                        ToyFocusCard(
                            modifier = (if (idx == 0) Modifier.focusRequester(firstFocus) else Modifier)
                                .width(196.dp)
                                .height(164.dp)
                                .offset { IntOffset(shakeOffset.value.roundToInt(), 0) },
                            baseColor = CreamCard,
                            depthColor = CreamBorder,
                            cornerRadius = 32.dp,
                            focusedScale = 1.12f,
                            onFocused = {
                                if (!isTransitioning) {
                                    audioManager.playFocusTick()
                                    audioManager.speak(choice.name(language))
                                }
                            },
                            onSelected = {
                                if (isTransitioning) return@ToyFocusCard
                                if (choice.id == currentRound.resultId) {
                                    isTransitioning = true
                                    isMixedSuccess = true
                                    earnedStars = (roundIndex + 1).coerceAtMost(colorMixRounds.size)
                                    feedbackText = strings.mixSuccess(choice.name(language))
                                    audioManager.playSuccessChime()
                                    audioManager.speakEncouragement(language)
                                    scope.launch {
                                        delay(1500L)
                                        if (roundIndex + 1 < colorMixRounds.size) {
                                            roundIndex += 1
                                        } else {
                                            isComplete = true
                                        }
                                        isTransitioning = false
                                    }
                                } else {
                                    wrongShakeId = choice.id
                                    feedbackText = strings.mixRetry(choice.name(language))
                                    val mixVoice = strings.mixVoice(
                                        currentRound.leftName(language),
                                        currentRound.rightName(language)
                                    )
                                    audioManager.speakWrongThenReplayQuestion(
                                        scope = scope,
                                        language = language,
                                        questionFallback = mixVoice,
                                        questionRawKey = currentRound.voiceCue.rawKey
                                    )
                                    scope.launch {
                                        delay(650L)
                                        wrongShakeId = null
                                    }
                                }
                            }
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                PaintBottleIllustration(
                                    paintColor = choice.color,
                                    modifier = Modifier.size(92.dp)
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = choice.name(language),
                                    fontSize = 21.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = TextWarmDark
                                )
                            }
                        }
                    }
                }

                RemoteGuideBar(hints = strings.guideMix)
            }
        }

        com.example.tvgame.ui.components.CelebrationConfettiOverlay(
            burstKey = earnedStars + if (stickerOpened) 100 else 0
        )
    }
}

@Composable
private fun ColorDropletBadge(color: Color, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(72.dp)
                .clip(CircleShape)
                .background(color)
                .border(4.dp, Color.White, CircleShape)
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = label,
            fontSize = 18.sp,
            fontWeight = FontWeight.ExtraBold,
            color = TextWarmDark
        )
    }
}

@Composable
private fun ColorMixRewardView(
    language: AppLanguage,
    audioManager: KidsAudioManager,
    stickerOpened: Boolean,
    onOpenSticker: () -> Unit,
    onBackToHome: () -> Unit,
    onReplay: () -> Unit
) {
    val strings = AppStringsProvider.get(language)
    val primaryFocus = remember { FocusRequester() }
    LaunchedEffect(stickerOpened) {
        delay(100L)
        runCatching { primaryFocus.requestFocus() }
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = if (stickerOpened) strings.mixRewardTitleOpened else strings.mixRewardTitleLocked,
            fontSize = 36.sp,
            fontWeight = FontWeight.ExtraBold,
            color = TextWarmDark
        )
        Spacer(modifier = Modifier.height(18.dp))

        Box(contentAlignment = Alignment.Center) {
            if (stickerOpened) { RotatingSunburst(modifier = Modifier.size(230.dp)) }
            Box(
                modifier = Modifier
                    .size(176.dp)
                    .clip(CircleShape)
                    .background(if (stickerOpened) Color(0xFFFFF1C1) else Color(0xFFFFE082))
                    .border(6.dp, FocusRingGold, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                if (stickerOpened) {
                    MagicCauldronIllustration(
                        liquidColor = Color(0xFFFF8C42),
                        bubbleLift = 8f,
                        modifier = Modifier.size(130.dp)
                    )
                } else {
                    Text(text = "🎁", fontSize = 68.sp)
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        if (!stickerOpened) {
            ToyActionButton(
                text = strings.btnOpenBox,
                containerColor = IslandColorMain,
                fontSize = 22.sp,
                onFocused = { audioManager.playFocusTick() },
                onClick = onOpenSticker,
                modifier = Modifier
                    .focusRequester(primaryFocus)
                    .height(66.dp)
                    .width(290.dp)
            )
        } else {
            Row(horizontalArrangement = Arrangement.spacedBy(22.dp)) {
                ToyActionButton(
                    text = strings.btnBackHome,
                    containerColor = IslandHomeMain,
                    fontSize = 21.sp,
                    onFocused = { audioManager.playFocusTick() },
                    onClick = onBackToHome,
                    modifier = Modifier
                        .focusRequester(primaryFocus)
                        .height(64.dp)
                        .width(230.dp)
                )
                ToyActionButton(
                    text = strings.btnReplay,
                    containerColor = IslandColorMain,
                    fontSize = 21.sp,
                    onFocused = { audioManager.playFocusTick() },
                    onClick = onReplay,
                    modifier = Modifier
                        .height(64.dp)
                        .width(210.dp)
                )
            }
        }
    }
}
