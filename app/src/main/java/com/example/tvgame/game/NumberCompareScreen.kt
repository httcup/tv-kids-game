package com.example.tvgame.game

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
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
import com.example.tvgame.ui.components.CelebrationConfettiOverlay
import com.example.tvgame.ui.components.CuteSheepIllustration
import com.example.tvgame.ui.components.KidsLevelTopBar
import com.example.tvgame.ui.components.MascotPromptBubble
import com.example.tvgame.ui.components.RemoteGuideBar
import com.example.tvgame.ui.components.StickerRewardStage
import com.example.tvgame.ui.components.StorybookTvScaffold
import com.example.tvgame.ui.components.ToyFocusCard
import com.example.tvgame.ui.theme.CreamBorder
import com.example.tvgame.ui.theme.CreamCard
import com.example.tvgame.ui.theme.IslandNumberMain
import com.example.tvgame.ui.theme.TextWarmDark
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt
import kotlin.random.Random

/**
 * 数字岛 · 哪边更多：左右两群小羊比较数量（平局选任意一边即可），通关立即揭晓咩咩小绵羊贴纸奖励特效。
 */
@Composable
fun NumberCompareScreen(
    language: AppLanguage,
    audioManager: KidsAudioManager,
    onStageCompleted: () -> Unit,
    onBackToHub: () -> Unit,
    contentManifest: String = GameContentIds.NUMBER_COMPARE,
    levelTitle: LocalizedText = LocalizedText(
        "数字岛 · 比多少",
        "Number Island · More or Less",
        "かずの島 · どちらがおおい",
        "숫자 섬 · 많고 적음",
        "Isla Números · Más o menos",
        "Île Nombres · Plus ou moins"
    )
) {
    val context = LocalContext.current
    var sessionSeed by remember(contentManifest) { mutableIntStateOf(Random.nextInt()) }
    val rawCompareRounds = remember(contentManifest) {
        GameContentJsonLoader.loadNumberCompare(context, contentManifest)
    }
    val compareRounds = remember(rawCompareRounds, sessionSeed) {
        val rng = Random(sessionSeed)
        rawCompareRounds.shuffled(rng).map { r ->
            if (rng.nextBoolean()) {
                NumberCompareRound(id = r.id, leftCount = r.rightCount, rightCount = r.leftCount)
            } else {
                r
            }
        }
    }
    val strings = AppStringsProvider.get(language)
    var roundIndex by remember { mutableIntStateOf(0) }
    var earnedStars by remember { mutableIntStateOf(0) }
    var isComplete by remember { mutableStateOf(false) }
    var feedbackText by remember { mutableStateOf<String?>(null) }
    var isTransitioning by remember { mutableStateOf(false) }
    var wrongShakeSide by remember { mutableStateOf<MoreSide?>(null) }

    val scope = rememberCoroutineScope()
    val currentRound = compareRounds[roundIndex.coerceIn(0, compareRounds.lastIndex.coerceAtLeast(0))]
    val promptTitle = LocalizedText(
        "哪一边的小羊更多呀？",
        "Which side has MORE sheep?",
        "どちらにひつじがおおい？",
        "어느 쪽에 양이 더 많을까요?",
        "¿Qué lado tiene MÁS ovejas?",
        "Quel côté a le PLUS de moutons ?"
    ).get(language)

    BackHandler {
        audioManager.speakByKey(strings.backToHomeVoice, "back_to_home")
        onBackToHub()
    }

    LaunchedEffect(roundIndex, isComplete, language) {
        if (!isComplete) {
            feedbackText = null
            wrongShakeSide = null
            audioManager.speakByKey(promptTitle, "number_compare_round_prompt")
        }
    }

    StorybookTvScaffold {
        if (isComplete) {
            StickerRewardStage(
                language = language,
                audioManager = audioManager,
                sticker = StickerId.FLUFFY_SHEEP,
                earnedStars = compareRounds.size,
                accentColor = IslandNumberMain,
                onGrantReward = onStageCompleted,
                onBackToHome = onBackToHub,
                onReplay = {
                    sessionSeed += 1
                    roundIndex = 0
                    earnedStars = 0
                    isComplete = false
                    isTransitioning = false
                    feedbackText = null
                    wrongShakeSide = null
                }
            )
        } else {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                KidsLevelTopBar(
                    islandTitle = levelTitle.get(language),
                    accentColor = IslandNumberMain,
                    earnedStars = earnedStars,
                    totalStars = compareRounds.size
                )

                MascotPromptBubble(
                    title = if (currentRound.leftCount == currentRound.rightCount) {
                        LocalizedText(
                            "两边一样多，选哪边都对！",
                            "Both sides match—either choice is OK!",
                            "おなじ数だよ！",
                            "양쪽이 같아요! 아무 쪽이나 골라요!",
                            "¡Iguales! Cualquier lado vale.",
                            "Même nombre des deux côtés !"
                        ).get(language)
                    } else {
                        promptTitle
                    },
                    subtitle = null,
                    accentColor = IslandNumberMain
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth(0.92f)
                        .height(158.dp),
                    horizontalArrangement = Arrangement.spacedBy(18.dp, Alignment.CenterHorizontally)
                ) {
                    CompareSidePanel(
                        modifier = Modifier.weight(1f),
                        language = language,
                        label = LocalizedText("左边", "Left", "ひだり", "왼쪽", "Izquierda", "Gauche").get(language),
                        count = currentRound.leftCount,
                        side = MoreSide.LEFT,
                        wrongShakeSide = wrongShakeSide,
                        isInputLocked = isTransitioning,
                        isFirstFocus = true,
                        onFocused = { audioManager.playFocusTick() },
                        onSelected = { chosen ->
                            handleCompareAnswer(
                                chosen = chosen,
                                round = currentRound,
                                language = language,
                                audioManager = audioManager,
                                scope = scope,
                                promptTitle = promptTitle,
                                isTransitioning = { isTransitioning },
                                setTransitioning = { isTransitioning = it },
                                setWrongShake = { wrongShakeSide = it },
                                setFeedback = { feedbackText = it },
                                setEarned = { earnedStars = it },
                                roundIndex = roundIndex,
                                roundCount = compareRounds.size,
                                onAdvanceRound = { roundIndex += 1 },
                                onAllDone = { isComplete = true }
                            )
                        }
                    )
                    CompareSidePanel(
                        modifier = Modifier.weight(1f),
                        language = language,
                        label = LocalizedText("右边", "Right", "みぎ", "오른쪽", "Derecha", "Droite").get(language),
                        count = currentRound.rightCount,
                        side = MoreSide.RIGHT,
                        wrongShakeSide = wrongShakeSide,
                        isInputLocked = isTransitioning,
                        isFirstFocus = false,
                        onFocused = { audioManager.playFocusTick() },
                        onSelected = { chosen ->
                            handleCompareAnswer(
                                chosen = chosen,
                                round = currentRound,
                                language = language,
                                audioManager = audioManager,
                                scope = scope,
                                promptTitle = promptTitle,
                                isTransitioning = { isTransitioning },
                                setTransitioning = { isTransitioning = it },
                                setWrongShake = { wrongShakeSide = it },
                                setFeedback = { feedbackText = it },
                                setEarned = { earnedStars = it },
                                roundIndex = roundIndex,
                                roundCount = compareRounds.size,
                                onAdvanceRound = { roundIndex += 1 },
                                onAllDone = { isComplete = true }
                            )
                        }
                    )
                }

                RemoteGuideBar(hints = strings.guidePlayCompact)
            }

            CelebrationConfettiOverlay(burstKey = earnedStars)
        }
    }
}

private fun handleCompareAnswer(
    chosen: MoreSide,
    round: NumberCompareRound,
    language: AppLanguage,
    audioManager: KidsAudioManager,
    scope: kotlinx.coroutines.CoroutineScope,
    promptTitle: String,
    isTransitioning: () -> Boolean,
    setTransitioning: (Boolean) -> Unit,
    setWrongShake: (MoreSide?) -> Unit,
    setFeedback: (String?) -> Unit,
    setEarned: (Int) -> Unit,
    roundIndex: Int,
    roundCount: Int,
    onAdvanceRound: () -> Unit,
    onAllDone: () -> Unit
) {
    if (isTransitioning()) return
    val tie = round.leftCount == round.rightCount
    val correct = tie || chosen == round.correctSide
    if (correct) {
        setTransitioning(true)
        setEarned((roundIndex + 1).coerceAtMost(roundCount))
        setFeedback("★")
        audioManager.playSuccessChime()
        audioManager.speakEncouragement(language)
        scope.launch {
            delay(1200L)
            if (roundIndex + 1 < roundCount) {
                onAdvanceRound()
            } else {
                onAllDone()
            }
            setTransitioning(false)
        }
    } else {
        setWrongShake(chosen)
        val retry = LocalizedText(
            "再比一比，哪边羊更多？",
            "Compare again—which side has more?",
            "もういちどくらべてみよう！",
            "다시 비교해보세요!",
            "¡Compara otra vez!",
            "Compare encore !"
        ).get(language)
        setFeedback(retry)
        audioManager.speakWrongThenReplayQuestion(
            scope = scope,
            language = language,
            questionFallback = promptTitle,
            questionRawKey = "number_compare_round_prompt"
        )
        scope.launch {
            delay(650L)
            setWrongShake(null)
        }
    }
}

@Composable
private fun CompareSidePanel(
    modifier: Modifier = Modifier,
    language: AppLanguage,
    label: String,
    count: Int,
    side: MoreSide,
    wrongShakeSide: MoreSide?,
    isInputLocked: Boolean,
    isFirstFocus: Boolean,
    onFocused: () -> Unit,
    onSelected: (MoreSide) -> Unit
) {
    val focus = remember(side) { FocusRequester() }
    LaunchedEffect(side) {
        if (isFirstFocus) {
            delay(120L)
            runCatching { focus.requestFocus() }
        }
    }
    val shakeOffset = remember(side) { Animatable(0f) }
    LaunchedEffect(wrongShakeSide == side) {
        if (wrongShakeSide == side) {
            listOf(-14f, 14f, -8f, 8f, 0f).forEach { target ->
                shakeOffset.animateTo(target, animationSpec = tween(75))
            }
        }
    }

    ToyFocusCard(
        modifier = (if (isFirstFocus) Modifier.focusRequester(focus) else Modifier)
            .then(modifier)
            .height(158.dp)
            .offset { IntOffset(shakeOffset.value.roundToInt(), 0) },
        baseColor = CreamCard,
        depthColor = CreamBorder,
        cornerRadius = 28.dp,
        focusedScale = 1.06f,
        onFocused = { if (!isInputLocked) onFocused() },
        onSelected = { if (!isInputLocked) onSelected(side) }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = label, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = TextWarmDark)
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                val iconSize = when {
                    count >= 5 -> 52.dp
                    count >= 3 -> 64.dp
                    else -> 76.dp
                }
                repeat(count) {
                    CuteSheepIllustration(modifier = Modifier.size(iconSize))
                }
            }
            Text(
                text = when (language) {
                    AppLanguage.ZH, AppLanguage.ZH_TW -> "${count} 只"
                    AppLanguage.JA -> "${count}ひき"
                    AppLanguage.KO -> "${count}마리"
                    else -> "$count"
                },
                fontSize = 22.sp,
                fontWeight = FontWeight.ExtraBold,
                color = IslandNumberMain
            )
        }
    }
}
