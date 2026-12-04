package com.example.tvgame.game

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.tvgame.audio.KidsAudioManager
import com.example.tvgame.data.StickerId
import com.example.tvgame.i18n.AppLanguage
import com.example.tvgame.i18n.AppStringsProvider
import com.example.tvgame.i18n.LocalizedText
import com.example.tvgame.ui.components.CuteFruitIllustration
import com.example.tvgame.ui.components.KidsLevelTopBar
import com.example.tvgame.ui.components.MascotPromptBubble
import com.example.tvgame.ui.components.RainbowBasketIllustration
import com.example.tvgame.ui.components.RemoteGuideBar
import com.example.tvgame.ui.components.RotatingSunburst
import com.example.tvgame.ui.components.StorybookTvScaffold
import com.example.tvgame.ui.components.ToyActionButton
import com.example.tvgame.ui.components.ToyFocusCard
import com.example.tvgame.ui.theme.CreamBorder
import com.example.tvgame.ui.theme.CreamCard
import com.example.tvgame.ui.theme.FocusRingGold
import com.example.tvgame.ui.theme.IslandColorMain
import com.example.tvgame.ui.theme.IslandHomeMain
import com.example.tvgame.ui.theme.TextWarmDark
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@Composable
fun ColorMatchScreen(
    language: AppLanguage,
    audioManager: KidsAudioManager,
    onLevelCompleted: (stars: Int) -> Unit,
    onBackToHome: () -> Unit,
    assetFileName: String = ColorMatchJsonLoader.DEFAULT_ASSET_FILE,
    levelTitle: LocalizedText = LocalizedText(
        "颜色岛 · 第 1 关",
        "Color Island · Level 1",
        "いろの島 · レベル 1",
        "색깔 섬 · 1단계",
        "Isla Color · Nivel 1",
        "Île Couleurs · Niv. 1"
    )
) {
    val context = LocalContext.current
    val strings = AppStringsProvider.get(language)
    val pack = remember(context, assetFileName) {
        ColorMatchJsonLoader.loadPack(context, assetFileName)
    }
    val questions = pack.allQuestions
    var currentIndex by remember { mutableIntStateOf(0) }
    var earnedStars by remember { mutableIntStateOf(0) }
    var isLevelComplete by remember { mutableStateOf(false) }
    var stickerOpened by remember { mutableStateOf(false) }
    var feedbackBanner by remember { mutableStateOf<String?>(null) }
    var isTransitioning by remember { mutableStateOf(false) }
    var wrongShakeOptionId by remember { mutableStateOf<String?>(null) }

    val scope = rememberCoroutineScope()
    val currentQuestion = questions[currentIndex]
    val chapterTitle = pack.chapterTitleForQuestionIndex(currentIndex)
    val topBarTitle = buildString {
        append(levelTitle.get(language))
        chapterTitle?.let { append(" · ").append(it.get(language)) }
    }

    BackHandler {
        audioManager.speak(strings.backToHomeVoice)
        onBackToHome()
    }

    LaunchedEffect(currentIndex, isLevelComplete, language) {
        if (!isLevelComplete) {
            feedbackBanner = null
            wrongShakeOptionId = null
            val isChapterStart = currentIndex == 0 ||
                pack.chapterForQuestionIndex(currentIndex - 1)?.id !=
                    pack.chapterForQuestionIndex(currentIndex)?.id
            if (isChapterStart && chapterTitle != null && currentIndex > 0) {
                audioManager.speak(chapterTitle.get(language))
                delay(400L)
            }
            audioManager.speakByKey(
                fallbackText = currentQuestion.spokenPrompt.get(language),
                rawKey = currentQuestion.promptAudioKey
            )
        } else {
            val doneVoice = LocalizedText(
                "太棒啦！你集齐了四颗星星，按确认键打开彩虹小果篮贴纸吧！",
                "Awesome! You got 4 stars. Press OK to open your Rainbow Basket sticker!",
                "すごいね！OK をおしてシールをあけよう！",
                "잘했어요! OK 를 눌러 스티커를 열어보세요!"
            ).get(language)
            audioManager.speak(doneVoice)
        }
    }

    StorybookTvScaffold {
        if (isLevelComplete) {
            ColorIslandRewardView(
                language = language,
                audioManager = audioManager,
                stickerOpened = stickerOpened,
                onOpenSticker = {
                    stickerOpened = true
                    onLevelCompleted(questions.size)
                    audioManager.playSuccessChime()
                    audioManager.speak(StickerId.RAINBOW_BASKET.voiceLine(language))
                },
                onBackToHome = onBackToHome,
                onReplay = {
                    currentIndex = 0
                    earnedStars = 0
                    isLevelComplete = false
                    stickerOpened = false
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
                    islandTitle = topBarTitle,
                    accentColor = IslandColorMain,
                    earnedStars = earnedStars,
                    totalStars = questions.size
                )

                MascotPromptBubble(
                    title = currentQuestion.promptText.get(language),
                    subtitle = feedbackBanner ?: strings.categoryPickSub,
                    accentColor = currentQuestion.targetColor,
                    leadingContent = {
                        Box(modifier = Modifier.size(72.dp)) {
                            Canvas(modifier = Modifier.size(66.dp).align(Alignment.Center)) {
                                drawRoundRect(
                                    color = currentQuestion.targetColor,
                                    topLeft = Offset(6f, size.height * 0.40f),
                                    size = Size(size.width - 12f, size.height * 0.50f),
                                    cornerRadius = CornerRadius(16f, 16f)
                                )
                                drawArc(
                                    color = currentQuestion.targetColor,
                                    startAngle = 180f,
                                    sweepAngle = 180f,
                                    useCenter = false,
                                    topLeft = Offset(size.width * 0.2f, size.height * 0.08f),
                                    size = Size(size.width * 0.6f, size.height * 0.6f),
                                    style = Stroke(width = 9f)
                                )
                            }
                            if (feedbackBanner?.startsWith("★") == true) {
                                com.example.tvgame.ui.components.LittleBearAvatar(
                                    cheer = true,
                                    modifier = Modifier
                                        .size(38.dp)
                                        .align(Alignment.BottomEnd)
                                )
                            }
                        }
                    }
                )

                OptionCardsRow(
                    language = language,
                    tryMeBadge = strings.tryMeBadge,
                    question = currentQuestion,
                    wrongShakeOptionId = wrongShakeOptionId,
                    isInputLocked = isTransitioning,
                    onOptionFocused = { option ->
                        audioManager.playFocusTick()
                        audioManager.speakByKey(
                            fallbackText = option.spokenLabel.get(language),
                            rawKey = option.audioKey
                        )
                    },
                    onOptionSelected = { option ->
                        if (isTransitioning) return@OptionCardsRow
                        if (option.id == currentQuestion.correctOptionId) {
                            isTransitioning = true
                            earnedStars = (currentIndex + 1).coerceAtMost(questions.size)
                            feedbackBanner = "★ ${option.displayName(language)}"
                            audioManager.playSuccessChime()
                            audioManager.speakEncouragement(language)
                            scope.launch {
                                delay(1350L)
                                if (currentIndex + 1 < questions.size) {
                                    currentIndex += 1
                                } else {
                                    isLevelComplete = true
                                }
                                isTransitioning = false
                            }
                        } else {
                            wrongShakeOptionId = option.id
                            val retryMsg = LocalizedText(
                                "再找找${currentQuestion.targetColorName.get(language)}的果子吧",
                                "Try again! Find the ${currentQuestion.targetColorName.get(language)} fruit.",
                                "もういちどさがしてみよう！",
                                "다시 한 번 찾아보세요!"
                            ).get(language)
                            feedbackBanner = retryMsg
                            audioManager.speakWrongThenReplayQuestion(
                                scope = scope,
                                language = language,
                                questionFallback = currentQuestion.spokenPrompt.get(language),
                                questionRawKey = currentQuestion.promptAudioKey,
                                extraGentleHint = retryMsg
                            )
                            scope.launch {
                                delay(650L)
                                wrongShakeOptionId = null
                            }
                        }
                    }
                )

                RemoteGuideBar(hints = strings.guideMix)
            }
        }

        com.example.tvgame.ui.components.CelebrationConfettiOverlay(
            burstKey = earnedStars + if (stickerOpened) 100 else 0
        )
    }
}

@Composable
private fun OptionCardsRow(
    language: AppLanguage,
    tryMeBadge: String,
    question: ColorQuestion,
    wrongShakeOptionId: String?,
    isInputLocked: Boolean,
    onOptionFocused: (ColorOption) -> Unit,
    onOptionSelected: (ColorOption) -> Unit
) {
    val firstFocusRequester = remember(question.id) { FocusRequester() }

    LaunchedEffect(question.id) {
        delay(120L)
        runCatching { firstFocusRequester.requestFocus() }
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(26.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically
    ) {
        question.options.forEachIndexed { index, option ->
            val cardModifier = if (index == 0) {
                Modifier.focusRequester(firstFocusRequester)
            } else {
                Modifier
            }

            FruitToyCard(
                language = language,
                tryMeBadge = tryMeBadge,
                option = option,
                showGuideBadge = question.showGuideHint && option.id == question.correctOptionId,
                isShaking = wrongShakeOptionId == option.id,
                modifier = cardModifier,
                onFocused = { if (!isInputLocked) onOptionFocused(option) },
                onSelected = { if (!isInputLocked) onOptionSelected(option) }
            )
        }
    }
}

@Composable
private fun FruitToyCard(
    language: AppLanguage,
    tryMeBadge: String,
    option: ColorOption,
    showGuideBadge: Boolean,
    isShaking: Boolean,
    modifier: Modifier = Modifier,
    onFocused: () -> Unit,
    onSelected: () -> Unit
) {
    val shakeOffset = remember { Animatable(0f) }

    LaunchedEffect(isShaking) {
        if (isShaking) {
            listOf(-18f, 18f, -12f, 12f, 0f).forEach { target ->
                shakeOffset.animateTo(target, animationSpec = tween(75))
            }
        }
    }

    ToyFocusCard(
        modifier = modifier
            .width(192.dp)
            .height(226.dp)
            .offset { IntOffset(shakeOffset.value.roundToInt(), 0) },
        baseColor = CreamCard,
        depthColor = CreamBorder,
        cornerRadius = 34.dp,
        focusedScale = 1.13f,
        onFocused = onFocused,
        onSelected = onSelected
    ) { isFocused ->
        Box(modifier = Modifier.fillMaxSize()) {
            if (showGuideBadge) {
                Text(
                    text = tryMeBadge,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(12.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(FocusRingGold)
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                CuteFruitIllustration(
                    fruitType = option.fruitType,
                    color = option.color,
                    modifier = Modifier.size(116.dp)
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = option.displayName(language),
                    fontSize = 20.sp,
                    fontWeight = if (isFocused) FontWeight.ExtraBold else FontWeight.SemiBold,
                    color = TextWarmDark
                )
            }
        }
    }
}

@Composable
private fun ColorIslandRewardView(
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
            text = if (stickerOpened) "★ ${StickerId.RAINBOW_BASKET.title(language)}" else "★ ★ ★ ★",
            fontSize = 36.sp,
            fontWeight = FontWeight.ExtraBold,
            color = TextWarmDark
        )
        Spacer(modifier = Modifier.height(18.dp))

        Box(contentAlignment = Alignment.Center) {
            if (stickerOpened) { RotatingSunburst(modifier = Modifier.size(230.dp)) }
            Box(
                modifier = Modifier
                    .size(174.dp)
                    .clip(CircleShape)
                    .background(if (stickerOpened) Color(0xFFFFF1C1) else Color(0xFFFFE082))
                    .border(6.dp, FocusRingGold, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                if (stickerOpened) {
                    RainbowBasketIllustration(modifier = Modifier.size(124.dp))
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
