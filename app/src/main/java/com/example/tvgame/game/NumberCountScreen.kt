package com.example.tvgame.game

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.tvgame.audio.KidsAudioManager
import com.example.tvgame.data.StickerId
import com.example.tvgame.i18n.AppLanguage
import com.example.tvgame.i18n.AppStringsProvider
import com.example.tvgame.i18n.LocalizedText
import com.example.tvgame.ui.components.CelebrationConfettiOverlay
import com.example.tvgame.ui.components.CuteSheepIllustration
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
import com.example.tvgame.ui.theme.CreamBorder
import com.example.tvgame.ui.theme.CreamCard
import com.example.tvgame.ui.theme.FocusRingGold
import com.example.tvgame.ui.theme.IslandNumberMain
import com.example.tvgame.ui.theme.LocalTvPerformanceProfile
import com.example.tvgame.ui.theme.StarGold
import com.example.tvgame.ui.theme.TextWarmDark
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

private enum class NumberGuideBadge {
    NONE,
    SOFT_DOT,
    FULL_BOUNCE
}

@Composable
fun NumberCountScreen(
    language: AppLanguage,
    audioManager: KidsAudioManager,
    onLevelCompleted: (stars: Int) -> Unit,
    onBackToHome: () -> Unit,
    contentManifest: String = GameContentIds.NUMBER_COUNT,
    levelTitlePrefix: LocalizedText = LocalizedText(
        "数小羊",
        "Count Sheep",
        "ひつじかぞえ",
        "양 세기",
        "Contar",
        "Compter",
        "數小羊",
        "Đếm Cừu",
        "Contar"
    )
) {
    val context = LocalContext.current
    val pack = remember(context, contentManifest) {
        NumberCountLessonPack(GameContentJsonLoader.loadNumberCount(context, contentManifest))
    }
    val alreadyFinishedLevel = false
    var skipIntro by remember { mutableStateOf(alreadyFinishedLevel) }
    val questions = remember(pack, skipIntro) { pack.playableQuestions(skipIntro) }
    val totalStars = remember(pack) { pack.scoredQuestionCount.coerceAtLeast(1) }

    val strings = AppStringsProvider.get(language)
    var currentIndex by remember { mutableIntStateOf(0) }
    val questionIndex = currentIndex.coerceIn(0, questions.lastIndex.coerceAtLeast(0))
    LaunchedEffect(questions.size, skipIntro) {
        if (currentIndex > questions.lastIndex) currentIndex = 0
    }

    var earnedStars by remember { mutableIntStateOf(0) }
    var isLevelComplete by remember { mutableStateOf(false) }
    var isTransitioning by remember { mutableStateOf(false) }
    var celebratingNumber by remember { mutableStateOf<Int?>(null) }
    var wrongShakeNumber by remember { mutableStateOf<Int?>(null) }
    var wrongTriedNumbers by remember { mutableStateOf<Set<Int>>(emptySet()) }
    var wrongAttemptsOnCurrent by remember { mutableIntStateOf(0) }

    val scope = rememberCoroutineScope()
    val currentQuestion = questions[questionIndex]
    val chapter = remember(pack, currentQuestion) { pack.chapterForQuestion(currentQuestion) }
    val countTopTitle = chapter?.title?.get(language) ?: levelTitlePrefix.get(language)

    val defaultVisualQuizPrompt = LocalizedText(
        "几只小羊？",
        "How many?",
        "なんびき？",
        "몇 마리?",
        "¿Cuántas?",
        "Combien ?",
        "幾隻小羊？",
        "Mấy chú cừu?",
        "Quantas?"
    )
    val defaultSpokenQuizPrompt = LocalizedText(
        "数一数，草地上有几只小羊呀？",
        "How many sheep are on the grass?",
        "ひつじはなんびきいるかな？",
        "풀밭에 양이 몇 마리 있을까요?",
        "¿Cuántas ovejas hay?",
        "Combien de moutons vois-tu ?",
        "數一數，草地上有幾隻小羊呀？",
        "Trên bãi cỏ có mấy chú cừu nhỉ?",
        "Quantas ovelhas estão na grama?"
    )
    val activePromptTitle = (currentQuestion.promptText ?: defaultVisualQuizPrompt).get(language)
    val activeSpokenPrompt = (currentQuestion.spokenPrompt ?: currentQuestion.promptText ?: defaultSpokenQuizPrompt).get(language)

    val currentScaffold = remember(questions, questionIndex) {
        numberPracticeScaffoldFor(questions, questionIndex)
    }
    val showRescueGuide = shouldShowNumberRescue(currentScaffold, wrongAttemptsOnCurrent)

    val stageBadge: (@Composable () -> Unit)? = if (pack.hasTutorialStages) {
        {
            TeachStageStrip(
                current = when (currentQuestion.mode) {
                    NumberQuestionMode.INTRO -> TeachStageStep.WATCH
                    NumberQuestionMode.PRACTICE -> TeachStageStep.FOLLOW
                    NumberQuestionMode.QUIZ -> TeachStageStep.QUIZ
                },
                accentColor = IslandNumberMain,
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
            wrongShakeNumber = null
            celebratingNumber = null
            wrongTriedNumbers = emptySet()
            wrongAttemptsOnCurrent = 0
            val previousChapter = questions.getOrNull(questionIndex - 1)?.let {
                pack.chapterForQuestion(it)
            }
            val isChapterStart = questionIndex == 0 || previousChapter?.title != chapter?.title
            if (isChapterStart && questionIndex > 0 && chapter != null) {
                audioManager.speak(chapter.title.get(language))
                delay(420L)
            }
            audioManager.speak(activeSpokenPrompt)
        }
    }

    StorybookTvScaffold {
        if (isLevelComplete) {
            StickerRewardStage(
                language = language,
                audioManager = audioManager,
                sticker = StickerId.FLUFFY_SHEEP,
                earnedStars = totalStars,
                accentColor = IslandNumberMain,
                onGrantReward = { onLevelCompleted(totalStars) },
                onBackToHome = onBackToHome,
                onReplay = {
                    skipIntro = false
                    currentIndex = 0
                    earnedStars = 0
                    isLevelComplete = false
                    isTransitioning = false
                    celebratingNumber = null
                    wrongTriedNumbers = emptySet()
                    wrongAttemptsOnCurrent = 0
                }
            )
        } else if (currentQuestion.mode == NumberQuestionMode.INTRO) {
            key(questionIndex, currentQuestion.id) {
                NumberCountIntroStage(
                    language = language,
                    audioManager = audioManager,
                    topBarTitle = countTopTitle,
                    earnedStars = earnedStars,
                    totalStars = totalStars,
                    stageBadge = stageBadge,
                    promptTitle = activePromptTitle,
                    sheepCount = currentQuestion.sheepCount,
                    isInputLocked = isTransitioning,
                    onReplayVoice = {
                        audioManager.speak(activeSpokenPrompt)
                    },
                    onNext = {
                        if (isTransitioning) return@NumberCountIntroStage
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
            val showSheepTags = currentScaffold == PracticeScaffold.FULL_GUIDE ||
                showRescueGuide ||
                celebratingNumber != null

            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                KidsLevelTopBar(
                    islandTitle = countTopTitle,
                    accentColor = IslandNumberMain,
                    earnedStars = earnedStars,
                    totalStars = totalStars,
                    centerContent = stageBadge
                )

                MascotPromptBubble(
                    title = activePromptTitle,
                    subtitle = null,
                    accentColor = IslandNumberMain,
                    leadingContent = {
                        LittleBearAvatar(
                            cheer = celebratingNumber != null,
                            modifier = Modifier.size(54.dp)
                        )
                    }
                )

                SheepMeadowStage(
                    sheepCount = currentQuestion.sheepCount,
                    showNumberBadges = showSheepTags,
                    celebrating = celebratingNumber != null
                )

                key(questionIndex, currentQuestion.id) {
                    NumberOptionRow(
                        question = currentQuestion,
                        scaffold = currentScaffold,
                        showRescueGuide = showRescueGuide,
                        celebratingNumber = celebratingNumber,
                        wrongShakeNumber = wrongShakeNumber,
                        wrongTriedNumbers = wrongTriedNumbers,
                        isInputLocked = isTransitioning,
                        onNumberFocused = { num ->
                            audioManager.playFocusTick()
                            audioManager.speak("$num")
                        },
                        onNumberSelected = { num ->
                            if (isTransitioning) return@NumberOptionRow
                            if (num == currentQuestion.sheepCount) {
                                isTransitioning = true
                                celebratingNumber = num
                                if (currentQuestion.awardsStar) {
                                    earnedStars = (earnedStars + 1).coerceAtMost(totalStars)
                                }
                                audioManager.playSuccessChime()
                                audioManager.speakEncouragement(language)
                                scope.launch {
                                    delay(1240L)
                                    if (currentIndex + 1 < questions.size) {
                                        currentIndex += 1
                                    } else {
                                        isLevelComplete = true
                                    }
                                    celebratingNumber = null
                                    isTransitioning = false
                                }
                            } else {
                                wrongShakeNumber = num
                                wrongAttemptsOnCurrent += 1
                                val retryMsg = buildGentleNumberRetryMessage(
                                    language = language,
                                    pickedNumber = num,
                                    targetCount = currentQuestion.sheepCount
                                )
                                audioManager.speakWrongThenReplayQuestion(
                                    scope = scope,
                                    language = language,
                                    questionFallback = activeSpokenPrompt,
                                    extraGentleHint = retryMsg
                                )
                                scope.launch {
                                    delay(620L)
                                    wrongShakeNumber = null
                                    wrongTriedNumbers = wrongTriedNumbers + num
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
 * 蒙氏数感第一段「看一看 · 一一对应点数」舞台：
 * 小羊按 1..N 逐只弹跳点亮并挂上圆标 → 连接到右侧大号基数积木卡（数字 + 等量圆点），无多余说明文字。
 */
@Composable
private fun NumberCountIntroStage(
    language: AppLanguage,
    audioManager: KidsAudioManager,
    topBarTitle: String,
    earnedStars: Int,
    totalStars: Int,
    stageBadge: (@Composable () -> Unit)?,
    promptTitle: String,
    sheepCount: Int,
    isInputLocked: Boolean,
    onReplayVoice: () -> Unit,
    onNext: () -> Unit
) {
    val strings = AppStringsProvider.get(language)
    val perf = LocalTvPerformanceProfile.current
    val nextFocus = remember { FocusRequester() }
    var litCount by remember { mutableIntStateOf(0) }
    val cardScale = remember { Animatable(0.45f) }
    val hopY = remember { Animatable(0f) }
    var replayCount by remember { mutableIntStateOf(0) }
    var leaving by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        delay(80L)
        runCatching { nextFocus.requestFocus() }
    }

    LaunchedEffect(replayCount, sheepCount) {
        litCount = 0
        cardScale.snapTo(0.45f)
        delay(220L)
        for (i in 1..sheepCount) {
            litCount = i
            audioManager.playFocusTick()
            delay(520L)
        }
        val popSpec = if (perf.isLowPowerDevice) {
            tween<Float>(240, easing = FastOutSlowInEasing)
        } else {
            spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMediumLow)
        }
        cardScale.animateTo(1f, popSpec)
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        KidsLevelTopBar(
            islandTitle = topBarTitle,
            accentColor = IslandNumberMain,
            earnedStars = earnedStars,
            totalStars = totalStars,
            centerContent = stageBadge
        )

        MascotPromptBubble(
            title = promptTitle,
            subtitle = null,
            accentColor = IslandNumberMain,
            leadingContent = {
                LittleBearAvatar(
                    cheer = litCount >= sheepCount,
                    modifier = Modifier.size(54.dp)
                )
            }
        )

        Surface(
            color = Color(0xFFCDEAC0),
            shape = RoundedCornerShape(34.dp),
            shadowElevation = if (perf.enableRichShadows) 6.dp else 2.dp,
            modifier = Modifier
                .fillMaxWidth(0.88f)
                .height(206.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(26.dp, Alignment.CenterHorizontally),
                modifier = Modifier
                    .fillMaxSize()
                    .border(4.dp, Color(0xFF8CC084), RoundedCornerShape(34.dp))
                    .padding(horizontal = 26.dp, vertical = 12.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(18.dp, Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    for (idx in 1..sheepCount) {
                        val isLit = idx <= litCount
                        val isJustLit = idx == litCount
                        val scale by animateFloatAsState(
                            targetValue = when {
                                isJustLit -> 1.12f
                                isLit -> 1.0f
                                else -> 0.86f
                            },
                            animationSpec = tween(200),
                            label = "intro_sheep_scale"
                        )
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.graphicsLayer {
                                scaleX = scale
                                scaleY = scale
                                alpha = if (isLit) 1f else 0.42f
                            }
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(if (isLit) IslandNumberMain else CreamCard.copy(alpha = 0.6f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = if (isLit) "$idx" else "·",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (isLit) Color.White else TextWarmDark
                                )
                            }
                            CuteSheepIllustration(modifier = Modifier.size(96.dp))
                        }
                    }
                }

                Text(
                    text = "▶",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFF3E7B52),
                    modifier = Modifier.graphicsLayer {
                        alpha = if (litCount >= sheepCount) 1f else 0.25f
                    }
                )

                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.graphicsLayer {
                        scaleX = cardScale.value
                        scaleY = cardScale.value
                        translationY = hopY.value
                        alpha = if (litCount >= sheepCount) 1f else 0.25f
                    }
                ) {
                    if (litCount >= sheepCount) {
                        RotatingSunburst(
                            color = IslandNumberMain,
                            modifier = Modifier.size(164.dp)
                        )
                    }
                    Surface(
                        color = CreamCard,
                        shape = RoundedCornerShape(28.dp),
                        shadowElevation = 4.dp,
                        modifier = Modifier
                            .width(136.dp)
                            .height(142.dp)
                            .border(3.5.dp, IslandNumberMain, RoundedCornerShape(28.dp))
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                            modifier = Modifier.fillMaxSize()
                        ) {
                            Text(
                                text = "$sheepCount",
                                fontSize = 58.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = IslandNumberMain
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                                repeat(sheepCount) {
                                    Box(
                                        modifier = Modifier
                                            .size(13.dp)
                                            .clip(CircleShape)
                                            .background(IslandNumberMain)
                                    )
                                }
                            }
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
                    containerColor = IslandNumberMain,
                    fontSize = 25.sp,
                    onFocused = { audioManager.playFocusTick() },
                    onClick = {
                        if (isInputLocked || leaving) return@ToyActionButton
                        leaving = true
                        scope.launch {
                            hopY.animateTo(-14f, tween(110))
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
private fun SheepMeadowStage(
    sheepCount: Int,
    showNumberBadges: Boolean,
    celebrating: Boolean
) {
    val sheepSize: Dp = when {
        sheepCount <= 3 -> 96.dp
        sheepCount == 4 -> 88.dp
        else -> 82.dp
    }
    val hop = remember { Animatable(0f) }
    LaunchedEffect(celebrating) {
        if (celebrating) {
            hop.animateTo(-12f, tween(130))
            hop.animateTo(0f, spring(dampingRatio = Spring.DampingRatioMediumBouncy))
        } else {
            hop.snapTo(0f)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxWidth(0.86f)
            .height(134.dp)
            .clip(RoundedCornerShape(34.dp))
            .background(Color(0xFFCDEAC0))
            .border(4.dp, Color(0xFF8CC084), RoundedCornerShape(34.dp)),
        contentAlignment = Alignment.Center
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(18.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically
        ) {
            for (idx in 1..sheepCount) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.graphicsLayer { translationY = hop.value }
                ) {
                    if (showNumberBadges) {
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(if (celebrating) StarGold else IslandNumberMain),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "$idx",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            )
                        }
                    }
                    CuteSheepIllustration(modifier = Modifier.size(sheepSize))
                }
            }
        }
    }
}

@Composable
private fun NumberOptionRow(
    question: NumberQuestion,
    scaffold: PracticeScaffold,
    showRescueGuide: Boolean,
    celebratingNumber: Int?,
    wrongShakeNumber: Int?,
    wrongTriedNumbers: Set<Int>,
    isInputLocked: Boolean,
    onNumberFocused: (Int) -> Unit,
    onNumberSelected: (Int) -> Unit
) {
    val firstFocus = remember { FocusRequester() }
    var suppressInitialFocusSpeech by remember { mutableStateOf(true) }
    var isInitialFocusReady by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        delay(120L)
        isInitialFocusReady = true
        runCatching { firstFocus.requestFocus() }
    }

    val badgeColors = listOf(Color(0xFFEF6C6C), Color(0xFF3CAED8), Color(0xFF49A87B))

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(28.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically
    ) {
        question.options.forEachIndexed { idx, num ->
            val isTarget = num == question.sheepCount
            val isCelebrating = celebratingNumber == num
            val guideStyle = when {
                !isTarget -> NumberGuideBadge.NONE
                scaffold == PracticeScaffold.FULL_GUIDE || showRescueGuide -> NumberGuideBadge.FULL_BOUNCE
                scaffold == PracticeScaffold.FADING_GUIDE -> NumberGuideBadge.SOFT_DOT
                else -> NumberGuideBadge.NONE
            }
            val dimmed = !isTarget && (
                scaffold == PracticeScaffold.FULL_GUIDE ||
                    num in wrongTriedNumbers ||
                    (celebratingNumber != null && !isCelebrating)
                )

            var isCardFocused by remember(question.id, num) { mutableStateOf(false) }
            val shakeOffset = remember(question.id, num) { Animatable(0f) }
            val celebrateHop = remember(question.id, num) { Animatable(0f) }
            val isShaking = wrongShakeNumber == num
            LaunchedEffect(isShaking) {
                if (isShaking) {
                    listOf(-16f, 16f, -10f, 10f, 0f).forEach { target ->
                        shakeOffset.animateTo(target, animationSpec = tween(72))
                    }
                }
            }
            LaunchedEffect(isCelebrating) {
                if (isCelebrating) {
                    celebrateHop.animateTo(-14f, tween(130))
                    celebrateHop.animateTo(0f, spring(dampingRatio = Spring.DampingRatioMediumBouncy))
                } else {
                    celebrateHop.snapTo(0f)
                }
            }

            val contentAlpha by animateFloatAsState(
                targetValue = if (dimmed) 0.48f else 1f,
                animationSpec = tween(220),
                label = "num_card_dim"
            )

            val cardAccent = badgeColors[idx % badgeColors.size]
            val ringColor = when {
                isCelebrating -> StarGold
                guideStyle == NumberGuideBadge.FULL_BOUNCE -> IslandNumberMain
                else -> null
            }

            val pointerMode = when {
                isCelebrating -> GuidedPointerMode.CELEBRATE
                guideStyle == NumberGuideBadge.FULL_BOUNCE -> GuidedPointerMode.FULL_BOUNCE
                guideStyle == NumberGuideBadge.SOFT_DOT -> GuidedPointerMode.SOFT_DOT
                else -> GuidedPointerMode.NONE
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                GuidedCardPointer(
                    mode = pointerMode,
                    accentColor = IslandNumberMain,
                    isCardFocused = isCardFocused
                )

                ToyFocusCard(
                    modifier = (if (idx == 0) Modifier.focusRequester(firstFocus) else Modifier)
                        .width(184.dp)
                        .height(132.dp)
                        .offset { IntOffset(shakeOffset.value.roundToInt(), celebrateHop.value.roundToInt()) },
                    baseColor = if (isCelebrating) Color(0xFFFFF8DC) else CreamCard,
                    depthColor = if (isCelebrating) FocusRingGold else CreamBorder,
                    cornerRadius = 30.dp,
                    focusedScale = 1.11f,
                    selectedRingColor = ringColor,
                    onFocusStateChanged = { isCardFocused = it },
                    onFocused = {
                        if (idx == 0 && suppressInitialFocusSpeech) {
                            suppressInitialFocusSpeech = false
                        } else if (isInitialFocusReady) {
                            suppressInitialFocusSpeech = false
                            if (!isInputLocked) onNumberFocused(num)
                        }
                    },
                    onSelected = { if (isInitialFocusReady && !isInputLocked) onNumberSelected(num) }
                ) { isFocused ->
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer {
                                alpha = if (isFocused && dimmed) 0.78f else contentAlpha
                            },
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "$num",
                            fontSize = 52.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = cardAccent
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            repeat(num) {
                                Box(
                                    modifier = Modifier
                                        .size(11.dp)
                                        .clip(CircleShape)
                                        .background(cardAccent.copy(alpha = 0.85f))
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
