package com.example.tvgame.plugin.music

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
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
import com.example.tvgame.ui.components.KidsLevelTopBar
import com.example.tvgame.ui.components.MascotPromptBubble
import com.example.tvgame.ui.components.RemoteGuideBar
import com.example.tvgame.ui.components.StickerRewardStage
import com.example.tvgame.ui.components.StorybookTvScaffold
import com.example.tvgame.ui.components.ToyFocusCard
import com.example.tvgame.ui.theme.CreamBorder
import com.example.tvgame.ui.theme.CreamCard
import com.example.tvgame.ui.theme.TextWarmDark
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt
import kotlin.random.Random

private val MusicAccent = Color(0xFFF08A5D)

private fun instrumentListenHint(type: InstrumentType, language: AppLanguage): String = when (type) {
    InstrumentType.DRUM -> LocalizedText(
        "仔细听：咚咚的鼓声",
        "Listen: boom-boom drum beats",
        "たいこのトントンという音",
        "북 두드리는 둥둥 소리"
    ).get(language)
    InstrumentType.PIANO -> LocalizedText(
        "仔细听：叮叮的钢琴声",
        "Listen: tinkling piano notes",
        "ピアノのポロンポロン",
        "피아노 딩동 소리"
    ).get(language)
    InstrumentType.BELL -> LocalizedText(
        "仔细听：叮铃铃的摇铃声",
        "Listen: jingling bell chimes",
        "すずのリンリン",
        "딸랑이 소리"
    ).get(language)
}

/**
 * 音乐岛：听音辨乐器。通关立即揭晓叮咚小鼓手贴纸奖励特效。
 */
@Composable
fun MusicListenScreen(
    language: AppLanguage,
    audioManager: KidsAudioManager,
    onLevelCompleted: (stars: Int) -> Unit,
    onBackToHome: () -> Unit,
    contentManifest: String = com.example.tvgame.game.GameContentIds.MUSIC_QUIZ
) {
    val strings = AppStringsProvider.get(language)
    var sessionSeed by remember(contentManifest) { mutableIntStateOf(Random.nextInt()) }
    var roundIndex by remember { mutableIntStateOf(0) }
    var earnedStars by remember { mutableIntStateOf(0) }
    var isComplete by remember { mutableStateOf(false) }
    var isTransitioning by remember { mutableStateOf(false) }
    var wrongShakeType by remember { mutableStateOf<InstrumentType?>(null) }
    var feedbackText by remember { mutableStateOf<String?>(null) }

    val context = LocalContext.current
    val rawCatalog = remember(contentManifest) {
        com.example.tvgame.game.GameContentJsonLoader.loadMusicRounds(context, contentManifest)
    }
    val instrumentCatalog = remember(rawCatalog, sessionSeed) {
        rawCatalog.shuffled(Random(sessionSeed))
    }
    val optionChoices = remember(rawCatalog, sessionSeed, roundIndex) {
        rawCatalog.distinctBy { it.type }.shuffled(Random(sessionSeed xor (roundIndex * 7919)))
    }
    val instrumentPlayer = remember { InstrumentSoundPlayer(context) }
    DisposableEffect(Unit) {
        onDispose { instrumentPlayer.release() }
    }

    val scope = rememberCoroutineScope()
    val targetInstrument = instrumentCatalog[roundIndex.coerceIn(0, instrumentCatalog.lastIndex.coerceAtLeast(0))]
    val firstOptionFocus = remember(roundIndex, sessionSeed) { FocusRequester() }

    BackHandler {
        audioManager.speakByKey(strings.backToHomeVoice, "back_to_home")
        onBackToHome()
    }

    LaunchedEffect(roundIndex, isComplete, language) {
        if (!isComplete) {
            feedbackText = null
            wrongShakeType = null
            delay(180L)
            instrumentPlayer.play(scope, targetInstrument.type)
            delay(130L)
            runCatching { firstOptionFocus.requestFocus() }
        }
    }

    StorybookTvScaffold {
        if (isComplete) {
            StickerRewardStage(
                language = language,
                audioManager = audioManager,
                sticker = StickerId.MUSIC_DRUM,
                earnedStars = instrumentCatalog.size,
                accentColor = MusicAccent,
                onGrantReward = { onLevelCompleted(instrumentCatalog.size) },
                onBackToHome = onBackToHome,
                onReplay = {
                    sessionSeed += 1
                    roundIndex = 0
                    earnedStars = 0
                    isComplete = false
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
                    islandTitle = LocalizedText("音乐岛 · 听音辨乐器", "Music Island · Guess the Sound", "おんがくの島", "음악 섬 · 악기 맞히기", "Isla Música", "Île Musique").get(language),
                    accentColor = MusicAccent,
                    earnedStars = earnedStars,
                    totalStars = instrumentCatalog.size
                )

                MascotPromptBubble(
                    title = LocalizedText("听一听，是哪种乐器在唱歌？", "Listen! Which instrument is singing?", "きいてね！どの楽器の音かな？", "들어보세요! 어떤 악기 소리일까요?", "¡Escucha! ¿Qué instrumento suena?", "Écoute ! Quel instrument chante ?").get(language),
                    subtitle = null,
                    accentColor = MusicAccent
                )

                // 可聚焦“再听一遍”喇叭按钮（按方向键上即可重听题目声音）
                ToyFocusCard(
                    modifier = Modifier
                        .width(248.dp)
                        .height(64.dp),
                    baseColor = Color(0xFFFFF4E0),
                    depthColor = MusicAccent.copy(alpha = 0.5f),
                    cornerRadius = 28.dp,
                    focusedScale = 1.08f,
                    onFocused = { audioManager.playFocusTick() },
                    onSelected = {
                        audioManager.playFocusTick()
                        instrumentPlayer.play(scope, targetInstrument.type)
                    }
                ) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(
                            text = "🔊 ↻",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = TextWarmDark
                        )
                    }
                }

                // 下方 3 张乐器积木卡
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(28.dp, Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    optionChoices.forEachIndexed { idx, option ->
                        val shakeOffset = remember(roundIndex, option.type) { Animatable(0f) }
                        val isShaking = wrongShakeType == option.type
                        LaunchedEffect(isShaking) {
                            if (isShaking) {
                                listOf(-16f, 16f, -10f, 10f, 0f).forEach { target ->
                                    shakeOffset.animateTo(target, animationSpec = tween(75))
                                }
                            }
                        }

                        ToyFocusCard(
                            modifier = (if (idx == 0) Modifier.focusRequester(firstOptionFocus) else Modifier)
                                .width(204.dp)
                                .height(194.dp)
                                .offset { IntOffset(shakeOffset.value.roundToInt(), 0) },
                            baseColor = CreamCard,
                            depthColor = CreamBorder,
                            cornerRadius = 32.dp,
                            focusedScale = 1.12f,
                            onFocused = {
                                if (!isTransitioning) {
                                    audioManager.playFocusTick()
                                    audioManager.speakByKey(option.name.get(language), option.audioKey)
                                }
                            },
                            onSelected = {
                                if (isTransitioning) return@ToyFocusCard
                                if (option.type == targetInstrument.type) {
                                    isTransitioning = true
                                    earnedStars = (roundIndex + 1).coerceAtMost(instrumentCatalog.size)
                                    feedbackText = "♪ ★ ${option.name.get(language)}"
                                    audioManager.playSuccessChime()
                                    audioManager.speakEncouragement(language)
                                    scope.launch {
                                        delay(1400L)
                                        if (roundIndex + 1 < instrumentCatalog.size) {
                                            roundIndex += 1
                                        } else {
                                            isComplete = true
                                        }
                                        isTransitioning = false
                                    }
                                } else {
                                    wrongShakeType = option.type
                                    val retry = LocalizedText("再仔细听一听，按上键可以重听哦", "Listen closely! Press Up to hear again.", "もういちどきいてみよう！", "다시 잘 들어보세요!").get(language)
                                    feedbackText = retry
                                    audioManager.speakWrongThenReplayQuestion(
                                        scope = scope,
                                        language = language,
                                        questionFallback = "",
                                        extraGentleHint = retry,
                                        replayAction = {
                                            instrumentPlayer.play(scope, targetInstrument.type)
                                        }
                                    )
                                    scope.launch {
                                        delay(650L)
                                        wrongShakeType = null
                                    }
                                }
                            }
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(14.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                when (option.type) {
                                    InstrumentType.DRUM -> CuteDrumIllustration(modifier = Modifier.size(108.dp))
                                    InstrumentType.PIANO -> CutePianoIllustration(modifier = Modifier.size(108.dp))
                                    InstrumentType.BELL -> CuteBellIllustration(modifier = Modifier.size(108.dp))
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = option.name.get(language),
                                    fontSize = 21.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = TextWarmDark
                                )
                            }
                        }
                    }
                }

                RemoteGuideBar(hints = listOf("▲ 🔊", "◀ ▶", "● OK", "↩"))
            }

            CelebrationConfettiOverlay(burstKey = earnedStars)
        }
    }
}
