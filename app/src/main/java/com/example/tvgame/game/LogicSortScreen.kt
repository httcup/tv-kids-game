package com.example.tvgame.game

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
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
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.tvgame.audio.KidsAudioManager
import com.example.tvgame.audio.VoiceCue
import com.example.tvgame.data.StickerId
import com.example.tvgame.i18n.AppLanguage
import com.example.tvgame.i18n.AppStringsProvider
import com.example.tvgame.i18n.LocalizedText
import com.example.tvgame.ui.components.CuteBearDollIllustration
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
import com.example.tvgame.ui.theme.IslandLogicMain
import com.example.tvgame.ui.theme.TextWarmDark
import com.example.tvgame.ui.theme.TextWarmMuted
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

private enum class SortStep { PICK_DOLL, PLACE_SLOT }

private fun logicChapterTitle(
    roundIndex: Int,
    language: AppLanguage,
    base: LocalizedText,
    chapterTitles: List<LocalizedText>
): String {
    val title = base.get(language)
    val ch = chapterTitles.getOrNull(roundIndex / 2)?.get(language) ?: return title
    return "$title · $ch"
}

@Composable
fun LogicSortScreen(
    language: AppLanguage,
    audioManager: KidsAudioManager,
    onLevelCompleted: (stars: Int) -> Unit,
    onBackToHome: () -> Unit,
    contentManifest: String = GameContentIds.LOGIC_BEAR_SORT,
    levelTitle: LocalizedText = LocalizedText(
        "逻辑岛 · 大中小排排队",
        "Logic Island · Sort by Size",
        "パズルの島 · おおきさならべ",
        "논리 섬 · 크기 순서",
        "Isla Lógica",
        "Île Logique"
    )
) {
    val context = LocalContext.current
    val loaded = remember(contentManifest) {
        GameContentJsonLoader.loadLogicSort(context, contentManifest)
    }
    val logicRounds = loaded.first
    val logicChapterTitles = loaded.second
    val strings = AppStringsProvider.get(language)
    var roundIndex by remember { mutableIntStateOf(0) }
    var earnedStars by remember { mutableIntStateOf(0) }
    var isLevelComplete by remember { mutableStateOf(false) }
    var stickerOpened by remember { mutableStateOf(false) }

    var currentStep by remember { mutableStateOf(SortStep.PICK_DOLL) }
    var heldBear by remember { mutableStateOf<BearSize?>(null) }
    var placedBears by remember { mutableStateOf<Set<BearSize>>(emptySet()) }
    var wrongShakeSlot by remember { mutableStateOf<BearSize?>(null) }
    var feedbackText by remember { mutableStateOf<String?>(null) }
    var isTransitioning by remember { mutableStateOf(false) }

    val sortIntroPrompt = LocalizedText(
        "按大中小排排队吧！先选一只小熊按确认键拿起。",
        "Sort the bears from big to small! Pick a bear and press OK.",
        "おおきいじゅんにならべよう！くまをえらんで OK をおしてね。",
        "큰 곰부터 작은 곰 순서로 줄 세워봐요!"
    )

    val scope = rememberCoroutineScope()
    val currentRound = logicRounds[roundIndex]

    val dollRequesters = remember(roundIndex) { BearSize.entries.associateWith { FocusRequester() } }
    val slotRequesters = remember(roundIndex) { BearSize.entries.associateWith { FocusRequester() } }

    BackHandler {
        if (currentStep == SortStep.PLACE_SLOT && heldBear != null) {
            heldBear = null
            currentStep = SortStep.PICK_DOLL
            feedbackText = null
        } else {
            audioManager.speak(strings.backToHomeVoice)
            onBackToHome()
        }
    }

    LaunchedEffect(roundIndex, currentStep, placedBears, isLevelComplete) {
        if (isLevelComplete) {
            audioManager.speak(strings.btnOpenBox)
            return@LaunchedEffect
        }
        delay(110L)
        if (currentStep == SortStep.PICK_DOLL) {
            currentRound.initialOrder.firstOrNull { it !in placedBears }?.let {
                runCatching { dollRequesters[it]?.requestFocus() }
            }
        } else {
            BearSize.entries.firstOrNull { it !in placedBears }?.let {
                runCatching { slotRequesters[it]?.requestFocus() }
            }
        }
    }

    LaunchedEffect(roundIndex, isLevelComplete, language) {
        if (!isLevelComplete) {
            feedbackText = null
            val intro = sortIntroPrompt.get(language)
            audioManager.speak(intro)
        }
    }

    StorybookTvScaffold {
        if (isLevelComplete) {
            LogicIslandRewardView(
                language = language,
                audioManager = audioManager,
                stickerOpened = stickerOpened,
                onOpenSticker = {
                    stickerOpened = true
                    onLevelCompleted(logicRounds.size)
                    audioManager.playSuccessChime()
                    audioManager.speak(StickerId.BEAR_TRIO.voiceLine(language))
                },
                onBackToHome = onBackToHome,
                onReplay = {
                    roundIndex = 0
                    earnedStars = 0
                    isLevelComplete = false
                    stickerOpened = false
                    placedBears = emptySet()
                    heldBear = null
                    currentStep = SortStep.PICK_DOLL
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
                    islandTitle = logicChapterTitle(roundIndex, language, levelTitle, logicChapterTitles),
                    accentColor = IslandLogicMain,
                    earnedStars = earnedStars,
                    totalStars = logicRounds.size
                )

                val stepTitle = if (currentStep == SortStep.PICK_DOLL) {
                    LocalizedText("第 1 步：选一只小熊，按 OK 键拿起", "Step 1: Pick a bear (OK)", "ステップ1：くまをえらぼう", "1단계: 곰을 선택해 들어요", "Paso 1: Elige un oso", "Étape 1 : Choisis un ours").get(language)
                } else {
                    LocalizedText(
                        "第 2 步：把「${heldBear?.label?.get(language)}」放到对应位置",
                        "Step 2: Place ${heldBear?.label?.get(language)} on the matching spot",
                        "ステップ2：ただしいばしょにおこう",
                        "2단계: 맞는 자리에 놓아요",
                        "Paso 2: Coloca el oso en su sitio",
                        "Étape 2 : Pose l'ours au bon endroit"
                    ).get(language)
                }

                MascotPromptBubble(
                    title = stepTitle,
                    subtitle = feedbackText ?: "Big → Medium → Small",
                    accentColor = IslandLogicMain
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(26.dp, Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.Bottom
                ) {
                    BearSize.entries.forEach { slotSize ->
                        val isFilled = slotSize in placedBears
                        val shakeOffset = remember(roundIndex, slotSize) { Animatable(0f) }
                        val isShaking = wrongShakeSlot == slotSize
                        LaunchedEffect(isShaking) {
                            if (isShaking) {
                                listOf(-16f, 16f, -10f, 10f, 0f).forEach { target ->
                                    shakeOffset.animateTo(target, animationSpec = tween(75))
                                }
                            }
                        }

                        ToyFocusCard(
                            modifier = Modifier
                                .focusRequester(slotRequesters.getValue(slotSize))
                                .width(196.dp)
                                .height(152.dp)
                                .offset { IntOffset(shakeOffset.value.roundToInt(), 0) },
                            baseColor = if (isFilled) Color(0xFFEDF8F0) else CreamCard,
                            depthColor = if (isFilled) Color(0xFF9ED4B2) else CreamBorder,
                            cornerRadius = 30.dp,
                            focusedScale = if (currentStep == SortStep.PLACE_SLOT && !isFilled) 1.10f else 1.02f,
                            onFocused = {
                                if (currentStep == SortStep.PLACE_SLOT && !isTransitioning) {
                                    audioManager.playFocusTick()
                                    audioManager.speak(slotSize.slotLabel.get(language))
                                }
                            },
                            onSelected = {
                                if (currentStep != SortStep.PLACE_SLOT || isTransitioning || isFilled) return@ToyFocusCard
                                val picking = heldBear ?: return@ToyFocusCard
                                if (picking == slotSize) {
                                    val updatedPlaced = placedBears + slotSize
                                    placedBears = updatedPlaced
                                    heldBear = null
                                    audioManager.playSuccessChime()

                                    if (updatedPlaced.size == BearSize.entries.size) {
                                        isTransitioning = true
                                        earnedStars = (roundIndex + 1).coerceAtMost(logicRounds.size)
                                        feedbackText = "★ ★ ★"
                                        audioManager.speakEncouragement(language)
                                        scope.launch {
                                            delay(1450L)
                                            if (roundIndex + 1 < logicRounds.size) {
                                                roundIndex += 1
                                                placedBears = emptySet()
                                                currentStep = SortStep.PICK_DOLL
                                            } else {
                                                isLevelComplete = true
                                            }
                                            isTransitioning = false
                                        }
                                    } else {
                                        currentStep = SortStep.PICK_DOLL
                                        feedbackText = "★"
                                    }
                                } else {
                                    wrongShakeSlot = slotSize
                                    val retry = LocalizedText("比一比大小，换个位置试试吧", "Compare the size and try another spot!", "おおきさをくらべてみよう！", "크기를 다시 비교해봐요!").get(language)
                                    feedbackText = retry
                                    audioManager.speakWrongThenReplayQuestion(
                                        scope = scope,
                                        language = language,
                                        questionFallback = sortIntroPrompt.get(language)
                                    )
                                    scope.launch {
                                        delay(650L)
                                        wrongShakeSlot = null
                                    }
                                }
                            }
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Bottom
                            ) {
                                if (isFilled) {
                                    CuteBearDollIllustration(
                                        bodyColor = currentRound.bodyColor,
                                        bellyColor = currentRound.bellyColor,
                                        modifier = Modifier.size(slotSize.dollSize)
                                    )
                                } else {
                                    Box(
                                        modifier = Modifier
                                            .size(slotSize.dollSize)
                                            .clip(CircleShape)
                                            .background(IslandLogicMain.copy(alpha = 0.14f))
                                            .border(3.dp, IslandLogicMain.copy(alpha = 0.45f), CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(text = "?", fontSize = 26.sp, fontWeight = FontWeight.ExtraBold, color = IslandLogicMain)
                                    }
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = slotSize.slotLabel.get(language),
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = TextWarmDark
                                )
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(26.dp, Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.Bottom
                ) {
                    currentRound.initialOrder.forEach { bearSize ->
                        val isPlaced = bearSize in placedBears
                        val isHeld = heldBear == bearSize
                        val liftOffset by animateDpAsState(
                            targetValue = if (isHeld) (-14).dp else 0.dp,
                            animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                            label = "bear_lift"
                        )

                        ToyFocusCard(
                            modifier = Modifier
                                .focusRequester(dollRequesters.getValue(bearSize))
                                .width(196.dp)
                                .height(148.dp)
                                .offset(y = liftOffset)
                                .alpha(if (isPlaced) 0.28f else 1f),
                            baseColor = if (isHeld) Color(0xFFFFF4D1) else CreamCard,
                            depthColor = if (isHeld) FocusRingGold else CreamBorder,
                            cornerRadius = 30.dp,
                            focusedScale = if (!isPlaced && currentStep == SortStep.PICK_DOLL) 1.12f else 1.0f,
                            selectedRingColor = if (isHeld) FocusRingGold else null,
                            onFocused = {
                                if (!isPlaced && currentStep == SortStep.PICK_DOLL && !isTransitioning) {
                                    audioManager.playFocusTick()
                                    audioManager.speak(bearSize.label.get(language))
                                }
                            },
                            onSelected = {
                                if (isPlaced || isTransitioning) return@ToyFocusCard
                                heldBear = bearSize
                                currentStep = SortStep.PLACE_SLOT
                                audioManager.playFocusTick()
                                audioManager.speak(bearSize.label.get(language))
                            }
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Bottom
                            ) {
                                if (!isPlaced) {
                                    CuteBearDollIllustration(
                                        bodyColor = currentRound.bodyColor,
                                        bellyColor = currentRound.bellyColor,
                                        modifier = Modifier.size(bearSize.dollSize)
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = when {
                                        isPlaced -> "✓"
                                        isHeld -> "▲ ${bearSize.label.get(language)}"
                                        else -> bearSize.label.get(language)
                                    },
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (isHeld) FocusRingGold else TextWarmMuted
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
private fun LogicIslandRewardView(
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
            text = if (stickerOpened) "★ ${StickerId.BEAR_TRIO.title(language)}" else "★ ★ ★",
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
                    .background(if (stickerOpened) Color(0xFFEDE4FF) else Color(0xFFFFE082))
                    .border(6.dp, FocusRingGold, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                if (stickerOpened) {
                    CuteBearDollIllustration(
                        bodyColor = Color(0xFF8C6FD1),
                        bellyColor = Color(0xFFF0E9FF),
                        modifier = Modifier.size(126.dp)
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
                containerColor = IslandLogicMain,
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
                    containerColor = IslandLogicMain,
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
