package com.example.tvgame.game

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.tvgame.audio.KidsAudioManager
import com.example.tvgame.data.StickerId
import com.example.tvgame.i18n.AppLanguage
import com.example.tvgame.i18n.AppStringsProvider
import com.example.tvgame.i18n.LocalizedText
import com.example.tvgame.ui.components.CelebrationConfettiOverlay
import com.example.tvgame.ui.components.CuteFruitIllustration
import com.example.tvgame.ui.components.FloatingJoyBox
import com.example.tvgame.ui.components.GuidedCardPointer
import com.example.tvgame.ui.components.GuidedPointerMode
import com.example.tvgame.ui.components.KidsLevelTopBar
import com.example.tvgame.ui.components.LittleBearAvatar
import com.example.tvgame.ui.components.MascotPromptBubble
import com.example.tvgame.ui.components.RemoteGuideBar
import com.example.tvgame.ui.components.RotatingSunburst
import com.example.tvgame.ui.components.StickerRewardStage
import com.example.tvgame.ui.components.StorybookTvScaffold
import com.example.tvgame.ui.components.TeachStageStep
import com.example.tvgame.ui.components.TeachStageStrip
import com.example.tvgame.ui.components.ToyActionButton
import com.example.tvgame.ui.components.ToyFocusCard
import com.example.tvgame.ui.components.drawClaySphere
import com.example.tvgame.ui.theme.CreamBorder
import com.example.tvgame.ui.theme.CreamCard
import com.example.tvgame.ui.theme.FocusRingGold
import com.example.tvgame.ui.theme.IslandColorMain
import com.example.tvgame.ui.theme.LocalTvPerformanceProfile
import com.example.tvgame.ui.theme.StarGold
import com.example.tvgame.ui.theme.TextWarmDark
import com.example.tvgame.ui.theme.TextWarmMuted
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

private enum class GuideBadgeStyle {
    NONE,
    SOFT_DOT,
    FULL_BOUNCE
}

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
    val alreadyFinishedLevel = false
    var skipIntro by remember { mutableStateOf(alreadyFinishedLevel) }
    val questions = remember(pack, skipIntro) { pack.playableQuestions(skipIntro) }
    val totalStars = remember(pack) { pack.scoredQuestionCount.coerceAtLeast(1) }
    var currentIndex by remember { mutableIntStateOf(0) }
    val questionIndex = currentIndex.coerceIn(0, questions.lastIndex.coerceAtLeast(0))
    LaunchedEffect(questions.size, skipIntro) {
        if (currentIndex > questions.lastIndex) currentIndex = 0
    }
    var earnedStars by remember { mutableIntStateOf(0) }
    var isLevelComplete by remember { mutableStateOf(false) }
    var isTransitioning by remember { mutableStateOf(false) }
    var celebratingOptionId by remember { mutableStateOf<String?>(null) }
    var wrongShakeOptionId by remember { mutableStateOf<String?>(null) }
    var wrongTriedIds by remember { mutableStateOf<Set<String>>(emptySet()) }
    var wrongAttemptsOnCurrent by remember { mutableIntStateOf(0) }

    val scope = rememberCoroutineScope()
    val currentQuestion = questions[questionIndex]
    val currentChapter = remember(pack, currentQuestion) { pack.chapterForQuestion(currentQuestion) }
    val chapterTitle = currentChapter?.title
    val topBarTitle = if (pack.chapters.size > 1 && chapterTitle != null) {
        chapterTitle.get(language)
    } else {
        levelTitle.get(language)
    }

    val currentScaffold = remember(questions, questionIndex) {
        practiceScaffoldFor(questions, questionIndex)
    }
    val showRescueGuide = shouldShowRescueHint(currentScaffold, wrongAttemptsOnCurrent)

    val stageBadge: (@Composable () -> Unit)? = if (pack.hasTutorialStages) {
        {
            TeachStageStrip(
                current = when (currentQuestion.mode) {
                    ColorQuestionMode.INTRO -> TeachStageStep.WATCH
                    ColorQuestionMode.PRACTICE -> TeachStageStep.FOLLOW
                    ColorQuestionMode.QUIZ -> TeachStageStep.QUIZ
                },
                accentColor = currentQuestion.targetColor,
                watchLabel = LocalizedText("认", "Meet", "みる", "보기", "Ver", "Voir", "認", "Xem", "Ver").get(language),
                followLabel = LocalizedText("跟", "Try", "まね", "따라", "Seguir", "Suivre", "跟", "Theo", "Seguir").get(language),
                quizLabel = LocalizedText("测", "Quiz", "テスト", "퀴즈", "Quiz", "Quiz", "測", "Đố", "Quiz").get(language),
                showWatchStep = !skipIntro
            )
        }
    } else {
        null
    }

    BackHandler {
        audioManager.speak(strings.backToHomeVoice)
        onBackToHome()
    }

    LaunchedEffect(currentIndex, isLevelComplete, language, currentQuestion.id) {
        if (!isLevelComplete) {
            wrongShakeOptionId = null
            celebratingOptionId = null
            wrongTriedIds = emptySet()
            wrongAttemptsOnCurrent = 0
            val previousChapterId = questions.getOrNull(questionIndex - 1)?.let {
                pack.chapterForQuestion(it)?.id
            }
            val isChapterStart = questionIndex == 0 || previousChapterId != currentChapter?.id
            if (isChapterStart && chapterTitle != null && questionIndex > 0) {
                audioManager.speak(chapterTitle.get(language))
                delay(420L)
            }
            audioManager.speakByKey(
                fallbackText = currentQuestion.spokenPrompt.get(language),
                rawKey = currentQuestion.promptAudioKey
            )
        }
    }

    StorybookTvScaffold {
        if (isLevelComplete) {
            StickerRewardStage(
                language = language,
                audioManager = audioManager,
                sticker = StickerId.RAINBOW_BASKET,
                earnedStars = totalStars,
                accentColor = IslandColorMain,
                onGrantReward = { onLevelCompleted(totalStars) },
                onBackToHome = onBackToHome,
                onReplay = {
                    skipIntro = false
                    currentIndex = 0
                    earnedStars = 0
                    isLevelComplete = false
                    isTransitioning = false
                    celebratingOptionId = null
                    wrongTriedIds = emptySet()
                    wrongAttemptsOnCurrent = 0
                }
            )
        } else if (currentQuestion.mode == ColorQuestionMode.INTRO) {
            val introFruit = currentQuestion.options.firstOrNull {
                it.id == currentQuestion.correctOptionId
            } ?: currentQuestion.options.first()
            val lookKind = introLookKind(questions, questionIndex)
            key(questionIndex, currentQuestion.id) {
                ColorIntroStage(
                    language = language,
                    audioManager = audioManager,
                    title = topBarTitle,
                    earnedStars = earnedStars,
                    totalStars = totalStars,
                    stageBadge = stageBadge,
                    question = currentQuestion,
                    fruit = introFruit,
                    lookKind = lookKind,
                    isInputLocked = isTransitioning,
                    onReplayVoice = {
                        audioManager.speakByKey(
                            fallbackText = currentQuestion.spokenPrompt.get(language),
                            rawKey = currentQuestion.promptAudioKey
                        )
                    },
                    onNext = {
                        if (isTransitioning) return@ColorIntroStage
                        isTransitioning = true
                        audioManager.playSuccessChime()
                        scope.launch {
                            delay(340L)
                            if (currentIndex + 1 < questions.size) {
                                currentIndex += 1
                            } else {
                                isLevelComplete = true
                            }
                            isTransitioning = false
                        }
                    }
                )
            }
        } else {
            val pickedCorrectFruit = remember(celebratingOptionId, currentQuestion) {
                currentQuestion.options.firstOrNull { it.id == celebratingOptionId }
            }

            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                KidsLevelTopBar(
                    islandTitle = topBarTitle,
                    accentColor = currentQuestion.targetColor,
                    earnedStars = earnedStars,
                    totalStars = totalStars,
                    centerContent = stageBadge
                )

                MascotPromptBubble(
                    title = currentQuestion.promptText.get(language),
                    subtitle = null,
                    accentColor = currentQuestion.targetColor,
                    leadingContent = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            LittleBearAvatar(
                                cheer = pickedCorrectFruit != null,
                                modifier = Modifier.size(54.dp)
                            )
                            Box(
                                modifier = Modifier.size(52.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Canvas(modifier = Modifier.size(48.dp)) {
                                    val c = Offset(size.width / 2f, size.height / 2f)
                                    val r = size.minDimension * 0.44f
                                    drawClaySphere(center = c, radius = r, baseColor = currentQuestion.targetColor)
                                    drawCircle(
                                        color = Color.White,
                                        radius = r,
                                        style = Stroke(width = 4.5f)
                                    )
                                }
                                if (pickedCorrectFruit != null) {
                                    CuteFruitIllustration(
                                        fruitType = pickedCorrectFruit.fruitType,
                                        color = pickedCorrectFruit.color,
                                        modifier = Modifier.size(42.dp)
                                    )
                                }
                            }
                        }
                    }
                )

                key(questionIndex, currentQuestion.id) {
                    OptionCardsRow(
                        question = currentQuestion,
                        scaffold = currentScaffold,
                        showRescueGuide = showRescueGuide,
                        celebratingOptionId = celebratingOptionId,
                        wrongShakeOptionId = wrongShakeOptionId,
                        wrongTriedIds = wrongTriedIds,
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
                                val awardsStar = currentQuestion.awardsStar
                                isTransitioning = true
                                celebratingOptionId = option.id
                                audioManager.playSuccessChime()
                                if (awardsStar) {
                                    earnedStars = (earnedStars + 1).coerceAtMost(totalStars)
                                    audioManager.speakEncouragement(language)
                                }
                                scope.launch {
                                    delay(1220L)
                                    if (currentIndex + 1 < questions.size) {
                                        currentIndex += 1
                                    } else {
                                        isLevelComplete = true
                                    }
                                    celebratingOptionId = null
                                    isTransitioning = false
                                }
                            } else {
                                wrongShakeOptionId = option.id
                                wrongAttemptsOnCurrent += 1
                                val retryMsg = buildGentleColorRetryMessage(
                                    language = language,
                                    pickedOption = option,
                                    targetColorName = currentQuestion.targetColorName
                                )
                                audioManager.speakWrongThenReplayQuestion(
                                    scope = scope,
                                    language = language,
                                    questionFallback = currentQuestion.spokenPrompt.get(language),
                                    questionRawKey = currentQuestion.promptAudioKey,
                                    extraGentleHint = retryMsg
                                )
                                scope.launch {
                                    delay(620L)
                                    wrongShakeOptionId = null
                                    wrongTriedIds = wrongTriedIds + option.id
                                }
                            }
                        }
                    )
                }

                RemoteGuideBar(hints = strings.guidePlayCompact)
            }
        }

        if (!isLevelComplete) {
            CelebrationConfettiOverlay(burstKey = earnedStars)
        }
    }
}

/**
 * 蒙氏第一段「看一看」零干扰绘本舞台：
 * - [IntroLookKind.FIRST_MEET]：左侧纯色立体圆球 → 右侧大号代表水果，去除冗余标注文字，由语音陪伴感知色彩
 * - [IntroLookKind.CONTRAST_LOOK]：左侧淡化异色果配圆章 ✕，右侧主角果聚光配圆章 ✓，纯图形正反对比
 */
@Composable
private fun ColorIntroStage(
    language: AppLanguage,
    audioManager: KidsAudioManager,
    title: String,
    earnedStars: Int,
    totalStars: Int,
    stageBadge: (@Composable () -> Unit)?,
    question: ColorQuestion,
    fruit: ColorOption,
    lookKind: IntroLookKind,
    isInputLocked: Boolean,
    onReplayVoice: () -> Unit,
    onNext: () -> Unit
) {
    val strings = AppStringsProvider.get(language)
    val perf = LocalTvPerformanceProfile.current
    val nextFocus = remember { FocusRequester() }
    val swatchScale = remember { Animatable(0.55f) }
    val fruitScale = remember { Animatable(0.45f) }
    val spotlightScale = remember { Animatable(0.35f) }
    val bridgeAlpha = remember { Animatable(0f) }
    val hopY = remember { Animatable(0f) }
    var cheerBear by remember { mutableStateOf(false) }
    var leaving by remember { mutableStateOf(false) }
    var replayCount by remember { mutableIntStateOf(0) }
    val scope = rememberCoroutineScope()

    val contrastOther = remember(question.correctOptionId, fruit.id, question.options) {
        question.options.firstOrNull { it.id != fruit.id }
    }

    LaunchedEffect(Unit) {
        delay(80L)
        runCatching { nextFocus.requestFocus() }
    }

    LaunchedEffect(replayCount) {
        val popSpec = if (perf.isLowPowerDevice) {
            tween<Float>(260, easing = FastOutSlowInEasing)
        } else {
            spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMediumLow)
        }
        swatchScale.snapTo(0.55f)
        fruitScale.snapTo(if (lookKind == IntroLookKind.FIRST_MEET) 0.35f else 0.68f)
        spotlightScale.snapTo(0.4f)
        bridgeAlpha.snapTo(0f)

        swatchScale.animateTo(1f, popSpec)
        if (lookKind == IntroLookKind.FIRST_MEET) {
            delay(380L)
            bridgeAlpha.animateTo(1f, tween(220))
            audioManager.playFocusTick()
            fruitScale.animateTo(1f, popSpec)
            spotlightScale.animateTo(1f, popSpec)
        } else {
            fruitScale.animateTo(1f, popSpec)
            spotlightScale.animateTo(1f, popSpec)
            delay(460L)
            bridgeAlpha.animateTo(1f, tween(220))
            hopY.animateTo(-14f, tween(150))
            hopY.animateTo(0f, tween(190))
        }
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        KidsLevelTopBar(
            islandTitle = title,
            accentColor = question.targetColor,
            earnedStars = earnedStars,
            totalStars = totalStars,
            centerContent = stageBadge
        )

        MascotPromptBubble(
            title = question.promptText.get(language),
            subtitle = null,
            accentColor = question.targetColor,
            leadingContent = {
                LittleBearAvatar(
                    cheer = cheerBear || bridgeAlpha.value > 0.8f,
                    modifier = Modifier.size(54.dp)
                )
            }
        )

        Surface(
            color = CreamCard,
            shape = RoundedCornerShape(34.dp),
            shadowElevation = if (perf.enableRichShadows) 7.dp else 2.dp,
            modifier = Modifier
                .width(620.dp)
                .height(208.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxSize()
                    .border(3.5.dp, question.targetColor.copy(alpha = 0.65f), RoundedCornerShape(34.dp))
                    .padding(horizontal = 28.dp, vertical = 12.dp)
            ) {
                if (lookKind == IntroLookKind.FIRST_MEET || contrastOther == null) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(38.dp, Alignment.CenterHorizontally)
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(116.dp)
                                .graphicsLayer {
                                    scaleX = swatchScale.value
                                    scaleY = swatchScale.value
                                }
                                .clip(CircleShape)
                                .background(question.targetColor.copy(alpha = 0.18f))
                        ) {
                            Canvas(modifier = Modifier.size(96.dp)) {
                                drawClaySphere(
                                    center = Offset(size.width / 2f, size.height / 2f),
                                    radius = size.minDimension * 0.45f,
                                    baseColor = question.targetColor
                                )
                                drawCircle(
                                    color = Color.White,
                                    radius = size.minDimension * 0.45f,
                                    style = Stroke(width = 5.5f)
                                )
                            }
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.graphicsLayer { alpha = bridgeAlpha.value }
                        ) {
                            repeat(2) {
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .clip(CircleShape)
                                        .background(question.targetColor.copy(alpha = 0.55f))
                                )
                            }
                            Text(
                                text = "▶",
                                fontSize = 22.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = question.targetColor
                            )
                        }

                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(164.dp)
                                .graphicsLayer {
                                    scaleX = fruitScale.value
                                    scaleY = fruitScale.value
                                }
                        ) {
                            RotatingSunburst(
                                color = question.targetColor,
                                modifier = Modifier
                                    .size(164.dp)
                                    .graphicsLayer {
                                        scaleX = spotlightScale.value
                                        scaleY = spotlightScale.value
                                    }
                            )
                            Box(
                                modifier = Modifier
                                    .size(128.dp)
                                    .clip(CircleShape)
                                    .background(question.targetColor.copy(alpha = 0.20f))
                            )
                            FloatingJoyBox(active = !perf.isLowPowerDevice) {
                                CuteFruitIllustration(
                                    fruitType = fruit.fruitType,
                                    color = fruit.color,
                                    modifier = Modifier
                                        .size(134.dp)
                                        .graphicsLayer { translationY = hopY.value }
                                )
                            }
                        }
                    }
                } else {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(58.dp, Alignment.CenterHorizontally)
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(124.dp)
                                .graphicsLayer {
                                    scaleX = swatchScale.value
                                    scaleY = swatchScale.value
                                }
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(110.dp)
                                    .clip(CircleShape)
                                    .background(CreamBorder.copy(alpha = 0.35f))
                            ) {
                                CuteFruitIllustration(
                                    fruitType = contrastOther.fruitType,
                                    color = contrastOther.color,
                                    modifier = Modifier
                                        .size(84.dp)
                                        .graphicsLayer { alpha = 0.42f }
                                )
                            }
                            ContrastMarkCircle(
                                isCheck = false,
                                bgColor = TextWarmMuted.copy(alpha = 0.68f),
                                modifier = Modifier
                                    .size(32.dp)
                                    .align(Alignment.BottomEnd)
                            )
                        }

                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(164.dp)
                                .graphicsLayer {
                                    scaleX = fruitScale.value
                                    scaleY = fruitScale.value
                                }
                        ) {
                            RotatingSunburst(
                                color = question.targetColor,
                                modifier = Modifier
                                    .size(164.dp)
                                    .graphicsLayer {
                                        scaleX = spotlightScale.value
                                        scaleY = spotlightScale.value
                                    }
                            )
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(128.dp)
                                    .clip(CircleShape)
                                    .background(question.targetColor.copy(alpha = 0.22f))
                            ) {
                                FloatingJoyBox(active = !perf.isLowPowerDevice) {
                                    CuteFruitIllustration(
                                        fruitType = fruit.fruitType,
                                        color = fruit.color,
                                        modifier = Modifier
                                            .size(132.dp)
                                            .graphicsLayer { translationY = hopY.value }
                                    )
                                }
                            }
                            ContrastMarkCircle(
                                isCheck = true,
                                bgColor = question.targetColor,
                                modifier = Modifier
                                    .size(36.dp)
                                    .align(Alignment.BottomEnd)
                            )
                        }
                    }
                }
            }
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(18.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ToyActionButton(
                    text = "🔊 ↻",
                    containerColor = CreamCard,
                    contentColor = TextWarmDark,
                    fontSize = 20.sp,
                    onFocused = { audioManager.playFocusTick() },
                    onClick = {
                        if (isInputLocked || leaving) return@ToyActionButton
                        replayCount += 1
                        onReplayVoice()
                    },
                    modifier = Modifier
                        .height(54.dp)
                        .width(124.dp)
                )
                ToyActionButton(
                    text = "▶",
                    containerColor = question.targetColor,
                    fontSize = 25.sp,
                    onFocused = { audioManager.playFocusTick() },
                    onClick = {
                        if (isInputLocked || leaving) return@ToyActionButton
                        leaving = true
                        cheerBear = true
                        scope.launch {
                            hopY.animateTo(-16f, tween(110))
                            hopY.animateTo(0f, tween(140))
                            onNext()
                        }
                    },
                    modifier = Modifier
                        .focusRequester(nextFocus)
                        .height(54.dp)
                        .width(164.dp)
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            RemoteGuideBar(hints = strings.guideIntroCompact)
        }
    }
}

@Composable
private fun ContrastMarkCircle(
    isCheck: Boolean,
    bgColor: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val c = Offset(size.width / 2f, size.height / 2f)
        val r = size.minDimension * 0.44f
        drawCircle(color = Color.White, radius = r + 3.5f, center = c)
        drawCircle(color = bgColor, radius = r, center = c)
        if (isCheck) {
            val check = Path().apply {
                moveTo(size.width * 0.29f, size.height * 0.52f)
                lineTo(size.width * 0.45f, size.height * 0.68f)
                lineTo(size.width * 0.72f, size.height * 0.35f)
            }
            drawPath(
                path = check,
                color = Color.White,
                style = Stroke(width = 4.2f, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
        } else {
            drawLine(
                color = Color.White,
                start = Offset(size.width * 0.34f, size.height * 0.34f),
                end = Offset(size.width * 0.66f, size.height * 0.66f),
                strokeWidth = 4f,
                cap = StrokeCap.Round
            )
            drawLine(
                color = Color.White,
                start = Offset(size.width * 0.66f, size.height * 0.34f),
                end = Offset(size.width * 0.34f, size.height * 0.66f),
                strokeWidth = 4f,
                cap = StrokeCap.Round
            )
        }
    }
}

@Composable
private fun OptionCardsRow(
    question: ColorQuestion,
    scaffold: PracticeScaffold,
    showRescueGuide: Boolean,
    celebratingOptionId: String?,
    wrongShakeOptionId: String?,
    wrongTriedIds: Set<String>,
    isInputLocked: Boolean,
    onOptionFocused: (ColorOption) -> Unit,
    onOptionSelected: (ColorOption) -> Unit
) {
    val firstFocusRequester = remember { FocusRequester() }
    var suppressInitialFocusSpeech by remember { mutableStateOf(true) }
    var isInitialFocusReady by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        delay(120L)
        isInitialFocusReady = true
        runCatching { firstFocusRequester.requestFocus() }
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(28.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically
    ) {
        question.options.forEachIndexed { index, option ->
            val cardModifier = if (index == 0) {
                Modifier.focusRequester(firstFocusRequester)
            } else {
                Modifier
            }
            val isTarget = option.id == question.correctOptionId
            val guideStyle = when {
                !isTarget -> GuideBadgeStyle.NONE
                scaffold == PracticeScaffold.FULL_GUIDE || showRescueGuide -> GuideBadgeStyle.FULL_BOUNCE
                scaffold == PracticeScaffold.FADING_GUIDE -> GuideBadgeStyle.SOFT_DOT
                else -> GuideBadgeStyle.NONE
            }
            val dimDistractor = !isTarget && (
                scaffold == PracticeScaffold.FULL_GUIDE ||
                    option.id in wrongTriedIds ||
                    (celebratingOptionId != null && celebratingOptionId != option.id)
                )

            FruitToyCard(
                option = option,
                accentColor = question.targetColor,
                guideStyle = guideStyle,
                isCelebrating = celebratingOptionId == option.id,
                dimmed = dimDistractor,
                isShaking = wrongShakeOptionId == option.id,
                modifier = cardModifier,
                onFocused = {
                    if (index == 0 && suppressInitialFocusSpeech) {
                        suppressInitialFocusSpeech = false
                    } else if (isInitialFocusReady) {
                        suppressInitialFocusSpeech = false
                        if (!isInputLocked) onOptionFocused(option)
                    }
                },
                onSelected = { if (isInitialFocusReady && !isInputLocked) onOptionSelected(option) }
            )
        }
    }
}

@Composable
private fun FruitToyCard(
    option: ColorOption,
    accentColor: Color,
    guideStyle: GuideBadgeStyle,
    isCelebrating: Boolean,
    dimmed: Boolean,
    isShaking: Boolean,
    modifier: Modifier = Modifier,
    onFocused: () -> Unit,
    onSelected: () -> Unit
) {
    var isCardFocused by remember { mutableStateOf(false) }
    val shakeOffset = remember { Animatable(0f) }
    val celebrateHop = remember { Animatable(0f) }

    LaunchedEffect(isShaking) {
        if (isShaking) {
            listOf(-18f, 18f, -12f, 12f, 0f).forEach { target ->
                shakeOffset.animateTo(target, animationSpec = tween(72))
            }
        }
    }

    LaunchedEffect(isCelebrating) {
        if (isCelebrating) {
            celebrateHop.animateTo(-16f, tween(140))
            celebrateHop.animateTo(0f, spring(dampingRatio = Spring.DampingRatioMediumBouncy))
        } else {
            celebrateHop.snapTo(0f)
        }
    }

    val contentAlpha by animateFloatAsState(
        targetValue = if (dimmed) 0.46f else 1f,
        animationSpec = tween(220),
        label = "card_dim_alpha"
    )

    val ringColor = when {
        isCelebrating -> StarGold
        guideStyle == GuideBadgeStyle.FULL_BOUNCE -> accentColor.copy(alpha = 0.88f)
        else -> null
    }

    val pointerMode = when {
        isCelebrating -> GuidedPointerMode.CELEBRATE
        guideStyle == GuideBadgeStyle.FULL_BOUNCE -> GuidedPointerMode.FULL_BOUNCE
        guideStyle == GuideBadgeStyle.SOFT_DOT -> GuidedPointerMode.SOFT_DOT
        else -> GuidedPointerMode.NONE
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        GuidedCardPointer(
            mode = pointerMode,
            accentColor = accentColor,
            isCardFocused = isCardFocused
        )

        ToyFocusCard(
            modifier = modifier
                .width(196.dp)
                .height(194.dp)
                .offset { IntOffset(shakeOffset.value.roundToInt(), celebrateHop.value.roundToInt()) },
            baseColor = if (isCelebrating) Color(0xFFFFF8DC) else CreamCard,
            depthColor = if (isCelebrating) FocusRingGold else CreamBorder,
            cornerRadius = 34.dp,
            focusedScale = 1.11f,
            selectedRingColor = ringColor,
            onFocusStateChanged = { isCardFocused = it },
            onFocused = onFocused,
            onSelected = onSelected
        ) { isFocused ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(14.dp)
                    .graphicsLayer {
                        alpha = if (isFocused && dimmed) 0.78f else contentAlpha
                    },
                contentAlignment = Alignment.Center
            ) {
                CuteFruitIllustration(
                    fruitType = option.fruitType,
                    color = option.color,
                    modifier = Modifier.size(138.dp)
                )
            }
        }
    }
}
