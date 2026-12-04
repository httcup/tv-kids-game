package com.example.tvgame.game

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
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
import com.example.tvgame.data.StickerId
import com.example.tvgame.i18n.AppLanguage
import com.example.tvgame.i18n.AppStringsProvider
import com.example.tvgame.i18n.LocalizedText
import com.example.tvgame.ui.components.CuteSheepIllustration
import com.example.tvgame.ui.components.KidsLevelTopBar
import com.example.tvgame.ui.components.MascotPromptBubble
import com.example.tvgame.ui.components.RemoteGuideBar
import com.example.tvgame.ui.components.RotatingSunburst
import com.example.tvgame.ui.components.StorybookTvScaffold
import com.example.tvgame.ui.components.ToyActionButton
import com.example.tvgame.ui.components.ToyFocusCard
import com.example.tvgame.ui.theme.CreamBorder
import com.example.tvgame.ui.theme.CreamCard
import com.example.tvgame.ui.theme.FocusRingGold
import com.example.tvgame.ui.theme.IslandHomeMain
import com.example.tvgame.ui.theme.IslandNumberMain
import com.example.tvgame.ui.theme.TextWarmDark
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

private fun numberChapterForIndex(chapters: List<NumberCountChapter>, index: Int): NumberCountChapter? {
    var cursor = 0
    for (ch in chapters) {
        val end = cursor + ch.questions.size
        if (index in cursor until end) return ch
        cursor = end
    }
    return chapters.lastOrNull()
}

@Composable
fun NumberCountScreen(
    language: AppLanguage,
    audioManager: KidsAudioManager,
    onLevelCompleted: (stars: Int) -> Unit,
    onBackToHome: () -> Unit,
    contentManifest: String = GameContentIds.NUMBER_COUNT,
    levelTitlePrefix: LocalizedText = LocalizedText(
        "数字岛 · 数数有几只",
        "Number Island · Count Sheep",
        "かずの島 · ひつじかぞえ",
        "숫자 섬 · 양 세기",
        "Isla Números",
        "Île Nombres"
    )
) {
    val context = LocalContext.current
    val numberChapters = remember(contentManifest) {
        GameContentJsonLoader.loadNumberCount(context, contentManifest)
    }
    val numberLevelQuestions = remember(numberChapters) { numberChapters.flatMap { it.questions } }
    val strings = AppStringsProvider.get(language)
    var currentIndex by remember { mutableIntStateOf(0) }
    var earnedStars by remember { mutableIntStateOf(0) }
    var isLevelComplete by remember { mutableStateOf(false) }
    var stickerOpened by remember { mutableStateOf(false) }
    var feedbackText by remember { mutableStateOf<String?>(null) }
    var isTransitioning by remember { mutableStateOf(false) }
    var wrongShakeNumber by remember { mutableStateOf<Int?>(null) }

    val scope = rememberCoroutineScope()
    val currentQuestion = numberLevelQuestions[currentIndex]
    val chapter = numberChapterForIndex(numberChapters, currentIndex)
    val countTopTitle = buildString {
        append(levelTitlePrefix.get(language))
        chapter?.let { append(" · ").append(it.title.get(language)) }
    }

    val promptTitle = LocalizedText(
        "草地上有几只小羊呀？",
        "How many sheep are on the grass?",
        "ひつじはなんびきいるかな？",
        "풀밭에 양이 몇 마리 있을까요?",
        "¿Cuántas ovejas hay?",
        "Combien de moutons vois-tu ?"
    ).get(language)

    BackHandler {
        audioManager.speak(strings.backToHomeVoice)
        onBackToHome()
    }

    LaunchedEffect(currentIndex, isLevelComplete, language) {
        if (!isLevelComplete) {
            feedbackText = null
            wrongShakeNumber = null
            val isChapterStart = currentIndex == 0 ||
                numberChapterForIndex(numberChapters, currentIndex - 1)?.title !=
                    numberChapterForIndex(numberChapters, currentIndex)?.title
            if (isChapterStart && currentIndex > 0 && chapter != null) {
                audioManager.speak(chapter.title.get(language))
                delay(400L)
            }
            audioManager.speak(promptTitle)
        } else {
            audioManager.speak(strings.btnOpenBox)
        }
    }

    StorybookTvScaffold {
        if (isLevelComplete) {
            NumberIslandRewardView(
                language = language,
                audioManager = audioManager,
                stickerOpened = stickerOpened,
                onOpenSticker = {
                    stickerOpened = true
                    onLevelCompleted(numberLevelQuestions.size)
                    audioManager.playSuccessChime()
                    audioManager.speak(StickerId.FLUFFY_SHEEP.voiceLine(language))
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
                    islandTitle = countTopTitle,
                    accentColor = IslandNumberMain,
                    earnedStars = earnedStars,
                    totalStars = numberLevelQuestions.size
                )

                MascotPromptBubble(
                    title = promptTitle,
                    subtitle = feedbackText ?: strings.categoryPickSub,
                    accentColor = IslandNumberMain
                )

                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.86f)
                        .height(148.dp)
                        .clip(RoundedCornerShape(34.dp))
                        .background(Color(0xFFCDEAC0))
                        .border(4.dp, Color(0xFF8CC084), RoundedCornerShape(34.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(20.dp, Alignment.CenterHorizontally),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        repeat(currentQuestion.sheepCount) {
                            CuteSheepIllustration(modifier = Modifier.size(112.dp))
                        }
                    }
                }

                NumberOptionRow(
                    question = currentQuestion,
                    wrongShakeNumber = wrongShakeNumber,
                    isInputLocked = isTransitioning,
                    onNumberFocused = { num ->
                        audioManager.playFocusTick()
                        audioManager.speak("$num")
                    },
                    onNumberSelected = { num ->
                        if (isTransitioning) return@NumberOptionRow
                        if (num == currentQuestion.sheepCount) {
                            isTransitioning = true
                            earnedStars = (currentIndex + 1).coerceAtMost(numberLevelQuestions.size)
                            feedbackText = "★ $num"
                            audioManager.playSuccessChime()
                            audioManager.speakEncouragement(language)
                            scope.launch {
                                delay(1350L)
                                if (currentIndex + 1 < numberLevelQuestions.size) {
                                    currentIndex += 1
                                } else {
                                    isLevelComplete = true
                                }
                                isTransitioning = false
                            }
                        } else {
                            wrongShakeNumber = num
                            val retry = LocalizedText("再数数看吧！", "Count again!", "もういちどかぞえてみよう！", "다시 세어보세요!", "¡Cuenta otra vez!", "Compte encore !").get(language)
                            feedbackText = retry
                            audioManager.speakWrongThenReplayQuestion(
                                scope = scope,
                                language = language,
                                questionFallback = promptTitle
                            )
                            scope.launch {
                                delay(650L)
                                wrongShakeNumber = null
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
private fun NumberOptionRow(
    question: NumberQuestion,
    wrongShakeNumber: Int?,
    isInputLocked: Boolean,
    onNumberFocused: (Int) -> Unit,
    onNumberSelected: (Int) -> Unit
) {
    val firstFocus = remember(question.id) { FocusRequester() }
    LaunchedEffect(question.id) {
        delay(120L)
        runCatching { firstFocus.requestFocus() }
    }

    val badgeColors = listOf(Color(0xFFEF6C6C), Color(0xFF3CAED8), Color(0xFF49A87B))

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(28.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically
    ) {
        question.options.forEachIndexed { idx, num ->
            val shakeOffset = remember(question.id, num) { Animatable(0f) }
            val isShaking = wrongShakeNumber == num
            LaunchedEffect(isShaking) {
                if (isShaking) {
                    listOf(-16f, 16f, -10f, 10f, 0f).forEach { target ->
                        shakeOffset.animateTo(target, animationSpec = tween(75))
                    }
                }
            }

            val cardAccent = badgeColors[idx % badgeColors.size]
            ToyFocusCard(
                modifier = (if (idx == 0) Modifier.focusRequester(firstFocus) else Modifier)
                    .width(184.dp)
                    .height(152.dp)
                    .offset { IntOffset(shakeOffset.value.roundToInt(), 0) },
                baseColor = CreamCard,
                depthColor = CreamBorder,
                cornerRadius = 30.dp,
                focusedScale = 1.12f,
                onFocused = { if (!isInputLocked) onNumberFocused(num) },
                onSelected = { if (!isInputLocked) onNumberSelected(num) }
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "$num",
                        fontSize = 58.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = cardAccent
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        repeat(num) {
                            Box(
                                modifier = Modifier
                                    .size(12.dp)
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

@Composable
private fun NumberIslandRewardView(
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
            text = if (stickerOpened) "★ ${StickerId.FLUFFY_SHEEP.title(language)}" else "★ ★ ★ ★",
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
                    .background(if (stickerOpened) Color(0xFFD8F3FF) else Color(0xFFFFE082))
                    .border(6.dp, FocusRingGold, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                if (stickerOpened) {
                    CuteSheepIllustration(modifier = Modifier.size(130.dp))
                } else {
                    Text(text = "🎁", fontSize = 68.sp)
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        if (!stickerOpened) {
            ToyActionButton(
                text = strings.btnOpenBox,
                containerColor = IslandNumberMain,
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
                    containerColor = IslandNumberMain,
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
