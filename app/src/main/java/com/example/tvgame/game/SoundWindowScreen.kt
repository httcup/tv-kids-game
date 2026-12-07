package com.example.tvgame.game

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioTrack
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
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
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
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
import com.example.tvgame.ui.components.GuidedCardPointer
import com.example.tvgame.ui.components.GuidedPointerMode
import com.example.tvgame.ui.components.KidsLevelTopBar
import com.example.tvgame.ui.components.LocalDailySessionContext
import com.example.tvgame.ui.components.MascotPromptBubble
import com.example.tvgame.ui.components.RemoteGuideBar
import com.example.tvgame.ui.components.RotatingSunburst
import com.example.tvgame.ui.components.StickerRewardStage
import com.example.tvgame.ui.components.StorybookTvScaffold
import com.example.tvgame.ui.components.TeachStageStep
import com.example.tvgame.ui.components.TeachStageStrip
import com.example.tvgame.ui.components.ToyFocusCard
import com.example.tvgame.ui.components.drawClaySphere
import com.example.tvgame.ui.theme.CreamBorder
import com.example.tvgame.ui.theme.CreamCard
import com.example.tvgame.ui.theme.FocusRingGold
import com.example.tvgame.ui.theme.OutlineWarm
import com.example.tvgame.ui.theme.StarGold
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random
import com.example.tvgame.ui.components.drawClayOval
import com.example.tvgame.ui.components.drawClayRoundBlock
import com.example.tvgame.ui.components.drawPictureBookGroundShadow
import com.example.tvgame.ui.components.drawProportionalCuteFace

enum class SoundWindowTheme {
    /** 2岁 D11 主课 & 动物听音屋：谁在敲门汪汪叫（小狗/小猫/小鸭/小羊/小青蛙） */
    ANIMAL_KNOCK,
    /** 2岁 自然天气听音甜点（淅沥小雨 / 轰隆雷声 / 呼呼微风） */
    NATURE_WEATHER,
    /** 2岁 交通工具听音甜点（呜呜火车 / 嘀嘀汽车 / 哔呜消防车 / 嘟嘟轮船） */
    VEHICLES,
    /** 3岁 快慢鼓点律动甜点（快快跑的小兔鼓 vs 慢慢爬的乌龟鼓） */
    TEMPO_FAST_SLOW,
    /** 3岁 高低音阶辨音甜点（高音清脆小鸟 vs 低音浑厚大熊） */
    PITCH_HIGH_LOW,
    /** 4岁 短节奏型回声模仿甜点（短-短-长 / 长-短-短 / 短-长-短 节奏图谱匹配） */
    RHYTHM_ECHO
}

enum class SoundCueToken(
    val spokenName: LocalizedText,
    val soundClueVoice: LocalizedText,
    val clueRawKey: String? = null
) {
    PUPPY_BARK(
        LocalizedText("小花狗", "Puppy", "こいぬ", "강아지"),
        LocalizedText("汪！汪汪！是谁在门后叫呀？", "Woof! Woof woof! Who is knocking at the door?"),
        clueRawKey = "sound_clue_puppy"
    ),
    KITTEN_MEOW(
        LocalizedText("小花猫", "Kitten", "こねこ", "아기고양이"),
        LocalizedText("喵，喵，是谁在窗边唱歌呀？", "Meow, meow! Who is singing by the window?"),
        clueRawKey = "sound_clue_kitten"
    ),
    DUCK_QUACK(
        LocalizedText("小黄鸭", "Duckling", "あひる", "오리"),
        LocalizedText("嘎、嘎、嘎！是谁摇摇摆摆走过来啦？", "Quack, quack, quack! Who is waddling over?"),
        clueRawKey = "sound_clue_duck"
    ),
    SHEEP_BAA(
        LocalizedText("小绵羊", "Fluffy Sheep", "ひつじ", "아기 양"),
        LocalizedText("咩——咩——是谁在草地上叫呀？", "Baa, baa! Who is calling on the meadow?"),
        clueRawKey = "sound_clue_sheep"
    ),
    FROG_RIBBIT(
        LocalizedText("小青蛙", "Green Frog", "かえる", "청개구리"),
        LocalizedText("呱呱、呱呱！荷叶上是谁在唱歌呀？", "Ribbit, ribbit! Who is singing on the lily pad?"),
        clueRawKey = "sound_clue_frog"
    ),

    RAIN_DROP(
        LocalizedText("淅沥小雨", "Gentle Rain", "あめ", "보슬비"),
        LocalizedText("滴答、滴答、哗啦啦！听，窗外下小雨啦！", "Pitter patter, drip drop! Listen to the gentle rain!"),
        clueRawKey = "sound_clue_rain"
    ),
    THUNDER_CLOUD(
        LocalizedText("轰隆雷云", "Thunder Cloud", "かみなり", "천둥구름"),
        LocalizedText("轰隆隆！是谁在天上打大鼓呀？", "Rumble boom! Hear the big thunder cloud in the sky!"),
        clueRawKey = "sound_clue_thunder"
    ),
    WIND_BREEZE(
        LocalizedText("呼呼微风", "Gentle Breeze", "そよかぜ", "산들바람"),
        LocalizedText("呼——沙沙沙！是谁吹动了小树叶呀？", "Whoosh, rustle! Hear the gentle wind blowing!"),
        clueRawKey = "sound_clue_wind"
    ),

    TRAIN_WHISTLE(
        LocalizedText("蒸汽小火车", "Choo-Choo Train", "きしゃ", "기차"),
        LocalizedText("呜，呜，咔嚓咔嚓！是谁开过来啦？", "Choo choo! Chugga chugga! Which vehicle is coming?"),
        clueRawKey = "sound_clue_train"
    ),
    CAR_BEEP(
        LocalizedText("红色小汽车", "Little Red Car", "くるま", "자동차"),
        LocalizedText("嘀嘀！嘀嘀！马路上是谁在按小喇叭呀？", "Beep beep! Beep beep! Who is honking on the road?"),
        clueRawKey = "sound_clue_car"
    ),
    FIRE_TRUCK_SIREN(
        LocalizedText("消防车", "Fire Truck", "しょうぼうしゃ", "소방차"),
        LocalizedText("哔呜——哔呜——是谁拉响警笛出发去帮忙啦？", "Wee-woo, wee-woo! Which rescue truck is rushing out?"),
        clueRawKey = "sound_clue_firetruck"
    ),
    BOAT_HORN(
        LocalizedText("大轮船", "Big Steamboat", "おおきなふね", "증기선"),
        LocalizedText("嘟——嘟——水面上是谁吹响低沉的汽笛呀？", "Toot, toot! Which boat is blowing its deep horn on the water?"),
        clueRawKey = "sound_clue_boat"
    ),

    FAST_BUNNY_DRUM(
        LocalizedText("快快小兔鼓", "Fast Bunny Beats", "はやいリズム", "빠른 토끼 북"),
        LocalizedText("咚咚咚咚！敲得又快又欢快，选快快小兔鼓！", "Fast drumbeats! Pick Fast Bunny!"),
        clueRawKey = "sound_clue_fast_drum"
    ),
    SLOW_TURTLE_DRUM(
        LocalizedText("慢慢乌龟鼓", "Slow Turtle Beats", "ゆっくりリズム", "느린 거북이 북"),
        LocalizedText("咚……咚……一步一步慢慢敲，选慢慢乌龟鼓！", "Slow, steady beats! Pick Slow Turtle!"),
        clueRawKey = "sound_clue_slow_drum"
    ),

    HIGH_BIRD_NOTE(
        LocalizedText("高音小鸟", "High Bird Song", "たかい音", "높은 새소리"),
        LocalizedText("啾啾啾！尖尖细细的高音，是树梢的小鸟！", "High, bright notes! Is it Bird or Bear?"),
        clueRawKey = "sound_clue_high_bird"
    ),
    LOW_BEAR_NOTE(
        LocalizedText("低音大熊", "Low Bear Tuba", "ひくい音", "낮은 곰소리"),
        LocalizedText("嗡——嗡——粗粗厚厚的低音，是大熊的低音号！", "Deep, low notes! Is it Bird or Bear?"),
        clueRawKey = "sound_clue_low_bear"
    ),

    RHYTHM_SHORT_SHORT_LONG(
        LocalizedText("哒·哒·嗒—", "Ta-Ta-Taaa", "タン・タン・ター", "단·단·장"),
        LocalizedText("听节奏：两下短、一下长——哒、哒、嗒——！", "Listen: short, short, loooong!"),
        clueRawKey = "sound_clue_rhythm_ssl"
    ),
    RHYTHM_LONG_SHORT_SHORT(
        LocalizedText("嗒—·哒·哒", "Taaa-Ta-Ta", "ター・タン・タン", "장·단·단"),
        LocalizedText("听节奏：一下长、两下短——嗒——哒、哒！", "Listen: loooong, short, short!"),
        clueRawKey = "sound_clue_rhythm_lss"
    ),
    RHYTHM_SHORT_LONG_SHORT(
        LocalizedText("哒·嗒—·哒", "Ta-Taaa-Ta", "タン・ター・タン", "단·장·단"),
        LocalizedText("听节奏：短、长、短，哒、嗒——哒！", "Listen: short, loooong, short!"),
        clueRawKey = "sound_clue_rhythm_sls"
    );

    val optionRawKey: String
        get() = "sound_opt_${name.lowercase()}"

    val introOpenRawKey: String
        get() = "sound_open_${name.lowercase()}"
}

internal data class SoundWindowRound(
    val id: String,
    val isGuided: Boolean,
    val target: SoundCueToken,
    val options: List<SoundCueToken>,
    val promptTitle: LocalizedText
)

private val SoundWindowAccent = Color(0xFFF08A5D)

/**
 * 2–4 岁核心听觉专注与声源剧场引擎 `SOUND_WINDOW`（奇妙木窗听音屋 & 快慢高低律动）
 * - 支持多声源变式池按 `sessionSeed` 随机抽题与选项洗牌；按方向键 `▲` 随时重听。
 */
@Composable
fun SoundWindowScreen(
    language: AppLanguage,
    audioManager: KidsAudioManager,
    theme: SoundWindowTheme,
    levelTitle: LocalizedText,
    onLevelCompleted: (stars: Int) -> Unit,
    onBackToHome: () -> Unit
) {
    val dailyCtx = LocalDailySessionContext.current
    val isQuickReview = dailyCtx?.quickReview == true
    val strings = AppStringsProvider.get(language)
    var sessionSeed by remember(theme) { mutableIntStateOf(Random.nextInt()) }
    val rounds = remember(theme, isQuickReview, sessionSeed) {
        buildSoundWindowRounds(theme, seed = sessionSeed, isQuickReview = isQuickReview)
    }
    val totalStars = remember(rounds) { rounds.count { !it.isGuided }.coerceAtLeast(1) }
    val scope = rememberCoroutineScope()

    var inIntro by remember(isQuickReview, theme) {
        mutableStateOf(!isQuickReview)
    }
    var introOpened by remember(theme, sessionSeed) { mutableStateOf(false) }
    var roundIdx by remember(theme, isQuickReview, sessionSeed) { mutableIntStateOf(0) }
    var earnedStars by remember(theme, sessionSeed) { mutableIntStateOf(0) }
    var isComplete by remember(theme, sessionSeed) { mutableStateOf(false) }
    var isTransitioning by remember { mutableStateOf(false) }
    var windowRevealed by remember { mutableStateOf(false) }
    var wrongToken by remember { mutableStateOf<SoundCueToken?>(null) }
    var wrongAttempts by remember { mutableIntStateOf(0) }

    val currentRound = rounds[roundIdx.coerceIn(0, rounds.lastIndex)]
    val showRescue = !currentRound.isGuided && wrongAttempts >= 2

    val stageStrip: @Composable () -> Unit = {
        TeachStageStrip(
            current = when {
                inIntro -> TeachStageStep.WATCH
                currentRound.isGuided -> TeachStageStep.FOLLOW
                else -> TeachStageStep.QUIZ
            },
            watchLabel = LocalizedText("认", "Meet", "みる", "보기").get(language),
            followLabel = LocalizedText("跟", "Try", "まね", "따라").get(language),
            quizLabel = LocalizedText("测", "Quiz", "テスト", "퀴즈").get(language),
            accentColor = SoundWindowAccent,
            showWatchStep = !isQuickReview
        )
    }

    fun playCueMotifAndVoice(token: SoundCueToken) {
        playSynthesizedSoundMotif(scope, token)
        audioManager.speakByKey(token.soundClueVoice.get(language), token.clueRawKey)
    }

    BackHandler {
        audioManager.speakByKey(strings.backToHomeVoice, "back_to_home")
        onBackToHome()
    }

    LaunchedEffect(inIntro, roundIdx, isComplete, language, sessionSeed) {
        if (!isComplete) {
            if (inIntro) {
                val firstTok = rounds.first().target
                playSynthesizedSoundMotif(scope, firstTok)
                audioManager.speakByKey(
                    LocalizedText(
                        "竖起小耳朵仔细听！木窗后面是谁在发声呀？按确认键推开窗户看看吧！",
                        "Listen closely! Who is making sounds behind the wooden window? Press OK to open it!"
                    ).get(language),
                    "sound_window_intro"
                )
            } else {
                windowRevealed = false
                wrongToken = null
                wrongAttempts = 0
                playCueMotifAndVoice(currentRound.target)
            }
        }
    }

    StorybookTvScaffold {
        if (isComplete) {
            StickerRewardStage(
                language = language,
                audioManager = audioManager,
                sticker = StickerId.MUSIC_DRUM,
                earnedStars = totalStars,
                accentColor = SoundWindowAccent,
                onGrantReward = { onLevelCompleted(totalStars) },
                onBackToHome = onBackToHome,
                onReplay = {
                    sessionSeed += 1
                    inIntro = !isQuickReview
                    introOpened = false
                    roundIdx = 0
                    earnedStars = 0
                    isComplete = false
                    isTransitioning = false
                }
            )
        } else if (inIntro) {
            val introFocus = remember(sessionSeed) { FocusRequester() }
            val introToken = rounds.first().target
            LaunchedEffect(sessionSeed) {
                delay(80L)
                runCatching { introFocus.requestFocus() }
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .onPreviewKeyEvent { ev ->
                        if (ev.type == KeyEventType.KeyUp && ev.key == Key.DirectionUp) {
                            playCueMotifAndVoice(introToken)
                            true
                        } else {
                            false
                        }
                    },
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                KidsLevelTopBar(
                    islandTitle = levelTitle.get(language),
                    accentColor = SoundWindowAccent,
                    earnedStars = earnedStars,
                    totalStars = totalStars,
                    centerContent = stageStrip
                )

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    GuidedCardPointer(
                        mode = if (!introOpened) GuidedPointerMode.FULL_BOUNCE else GuidedPointerMode.CELEBRATE,
                        accentColor = SoundWindowAccent,
                        isCardFocused = false
                    )
                    ToyFocusCard(
                        modifier = Modifier
                            .focusRequester(introFocus)
                            .width(736.dp)
                            .height(304.dp),
                        baseColor = CreamCard,
                        depthColor = SoundWindowAccent,
                        cornerRadius = 38.dp,
                        focusedScale = 1.03f,
                        selectedRingColor = SoundWindowAccent,
                        onSelected = {
                            if (!introOpened) {
                                introOpened = true
                                audioManager.playSuccessChime()
                                audioManager.speakByKey(
                                    LocalizedText(
                                        "咔嚓推开窗，原来是${introToken.spokenName.get(language)}！再按一次确认键开始听音闯关吧！",
                                        "Open the shutters—it's ${introToken.spokenName.get(language)}! Press OK to play!"
                                    ).get(language),
                                    introToken.introOpenRawKey
                                )
                            } else {
                                audioManager.playSuccessChime()
                                inIntro = false
                            }
                        }
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(Color(0xFFFFF4E6), Color(0xFFFFE5CC))
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            if (introOpened) {
                                RotatingSunburst(color = StarGold, modifier = Modifier.size(228.dp))
                            }
                            MysteryShutterWindowCanvas(
                                token = introToken,
                                isOpen = introOpened,
                                modifier = Modifier.size(216.dp)
                            )
                        }
                    }
                }

                RemoteGuideBar(hints = listOf("● OK", "▲ 🔊", "↩"))
            }
        } else {
            val firstFocus = remember(roundIdx, sessionSeed) { FocusRequester() }
            var suppressFirstVoice by remember(roundIdx, sessionSeed) { mutableStateOf(true) }
            LaunchedEffect(roundIdx, sessionSeed) {
                delay(110L)
                runCatching { firstFocus.requestFocus() }
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .onPreviewKeyEvent { ev ->
                        if (ev.type == KeyEventType.KeyUp && ev.key == Key.DirectionUp && !isTransitioning) {
                            playCueMotifAndVoice(currentRound.target)
                            true
                        } else {
                            false
                        }
                    },
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                KidsLevelTopBar(
                    islandTitle = levelTitle.get(language),
                    accentColor = SoundWindowAccent,
                    earnedStars = earnedStars,
                    totalStars = totalStars,
                    centerContent = stageStrip
                )

                MascotPromptBubble(
                    title = currentRound.promptTitle.get(language),
                    subtitle = null,
                    accentColor = SoundWindowAccent
                )

                MysteryShutterWindowCanvas(
                    token = currentRound.target,
                    isOpen = windowRevealed,
                    modifier = Modifier.size(138.dp)
                )

                key(sessionSeed, roundIdx, currentRound.id) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(28.dp, Alignment.CenterHorizontally),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        currentRound.options.forEachIndexed { idx, opt ->
                            val isTarget = opt == currentRound.target
                            val isCelebrating = windowRevealed && isTarget
                            val isShaking = wrongToken == opt
                            var cardFocused by remember { mutableStateOf(false) }

                            val shakeX = remember { Animatable(0f) }
                            val dimmed = !isTarget && (currentRound.isGuided || windowRevealed)
                            val alphaAnim by animateFloatAsState(
                                targetValue = if (dimmed) 0.45f else 1f,
                                animationSpec = tween(220),
                                label = "sw_opt_dim"
                            )

                            LaunchedEffect(isShaking) {
                                if (isShaking) {
                                    listOf(-15f, 15f, -9f, 9f, 0f).forEach { shakeX.animateTo(it, tween(68)) }
                                }
                            }

                            val pointerMode = when {
                                isCelebrating -> GuidedPointerMode.CELEBRATE
                                isTarget && (currentRound.isGuided || showRescue) -> GuidedPointerMode.FULL_BOUNCE
                                else -> GuidedPointerMode.NONE
                            }

                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                GuidedCardPointer(
                                    mode = pointerMode,
                                    accentColor = SoundWindowAccent,
                                    isCardFocused = cardFocused
                                )
                                ToyFocusCard(
                                    modifier = (if (idx == 0) Modifier.focusRequester(firstFocus) else Modifier)
                                        .width(196.dp)
                                        .height(134.dp)
                                        .offset { IntOffset(shakeX.value.roundToInt(), 0) },
                                    baseColor = if (isCelebrating) Color(0xFFFFF8DC) else CreamCard,
                                    depthColor = if (isCelebrating) FocusRingGold else CreamBorder,
                                    cornerRadius = 28.dp,
                                    focusedScale = 1.10f,
                                    selectedRingColor = when {
                                        isCelebrating -> StarGold
                                        pointerMode == GuidedPointerMode.FULL_BOUNCE -> SoundWindowAccent
                                        else -> null
                                    },
                                    onFocusStateChanged = { cardFocused = it },
                                    onFocused = {
                                        if (idx == 0 && suppressFirstVoice) {
                                            suppressFirstVoice = false
                                        } else if (!isTransitioning) {
                                            audioManager.playFocusTick()
                                            audioManager.speakByKey(opt.spokenName.get(language), opt.optionRawKey)
                                        }
                                    },
                                    onSelected = {
                                        if (isTransitioning) return@ToyFocusCard
                                        if (isTarget) {
                                            isTransitioning = true
                                            windowRevealed = true
                                            if (!currentRound.isGuided) {
                                                earnedStars = (earnedStars + 1).coerceAtMost(totalStars)
                                            }
                                            audioManager.playSuccessChime()
                                            audioManager.speakEncouragement(language)
                                            scope.launch {
                                                delay(1180L)
                                                if (roundIdx + 1 < rounds.size) {
                                                    roundIdx += 1
                                                } else {
                                                    isComplete = true
                                                }
                                                isTransitioning = false
                                            }
                                        } else {
                                            wrongToken = opt
                                            wrongAttempts += 1
                                            audioManager.speakWrongThenReplayQuestion(
                                                scope = scope,
                                                language = language,
                                                questionFallback = currentRound.target.soundClueVoice.get(language),
                                                questionRawKey = currentRound.target.clueRawKey,
                                                replayAction = { playCueMotifAndVoice(currentRound.target) }
                                            )
                                            scope.launch {
                                                delay(620L)
                                                wrongToken = null
                                            }
                                        }
                                    }
                                ) { focusedNow ->
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(12.dp)
                                            .graphicsLayer {
                                                alpha = if (focusedNow && dimmed) 0.78f else alphaAnim
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        SoundTokenArtworkCanvas(
                                            token = opt,
                                            modifier = Modifier.size(102.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                RemoteGuideBar(hints = listOf("▲ 🔊 重听", "◀ ▶", "● OK", "↩"))
            }

            CelebrationConfettiOverlay(burstKey = earnedStars)
        }
    }
}

@Composable
fun SoundWindowIcon(
    theme: SoundWindowTheme,
    modifier: Modifier = Modifier
) {
    val tok = when (theme) {
        SoundWindowTheme.ANIMAL_KNOCK -> SoundCueToken.PUPPY_BARK
        SoundWindowTheme.NATURE_WEATHER -> SoundCueToken.RAIN_DROP
        SoundWindowTheme.VEHICLES -> SoundCueToken.TRAIN_WHISTLE
        SoundWindowTheme.TEMPO_FAST_SLOW -> SoundCueToken.FAST_BUNNY_DRUM
        SoundWindowTheme.PITCH_HIGH_LOW -> SoundCueToken.HIGH_BIRD_NOTE
        SoundWindowTheme.RHYTHM_ECHO -> SoundCueToken.RHYTHM_SHORT_SHORT_LONG
    }
    SoundTokenArtworkCanvas(token = tok, modifier = modifier)
}

@Composable
private fun MysteryShutterWindowCanvas(
    token: SoundCueToken,
    isOpen: Boolean,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            drawPictureBookGroundShadow(
                centerX = w * 0.50f,
                baseY = h * 0.94f,
                width = w * 0.86f,
                height = h * 0.09f,
                alpha = 0.18f
            )
            drawClayRoundBlock(
                topLeft = Offset(w * 0.08f, h * 0.08f),
                blockSize = Size(w * 0.84f, h * 0.82f),
                baseColor = Color(0xFF9C6644),
                cornerRadius = w * 0.11f
            )
            drawRoundRect(
                brush = Brush.verticalGradient(listOf(Color(0xFFFFFBF2), Color(0xFFFFF0D4))),
                topLeft = Offset(w * 0.14f, h * 0.14f),
                size = Size(w * 0.72f, h * 0.69f),
                cornerRadius = CornerRadius(w * 0.08f, w * 0.08f)
            )
            if (!isOpen) {
                drawClayRoundBlock(
                    topLeft = Offset(w * 0.15f, h * 0.15f),
                    blockSize = Size(w * 0.34f, h * 0.67f),
                    baseColor = Color(0xFFD99B66),
                    cornerRadius = w * 0.05f
                )
                drawClayRoundBlock(
                    topLeft = Offset(w * 0.51f, h * 0.15f),
                    blockSize = Size(w * 0.34f, h * 0.67f),
                    baseColor = Color(0xFFD99B66),
                    cornerRadius = w * 0.05f
                )
                val slatStroke = (h * 0.022f).coerceAtLeast(1.2f)
                for (row in 0..3) {
                    val sy = h * (0.26f + row * 0.12f)
                    drawLine(Color(0xFFAD6E3B).copy(alpha = 0.55f), Offset(w * 0.20f, sy), Offset(w * 0.43f, sy), slatStroke, StrokeCap.Round)
                    drawLine(Color(0xFFAD6E3B).copy(alpha = 0.55f), Offset(w * 0.57f, sy), Offset(w * 0.80f, sy), slatStroke, StrokeCap.Round)
                }
                drawClaySphere(Offset(w * 0.44f, h * 0.49f), w * 0.038f, StarGold)
                drawClaySphere(Offset(w * 0.56f, h * 0.49f), w * 0.038f, StarGold)
            }
            drawClayRoundBlock(
                topLeft = Offset(w * 0.05f, h * 0.84f),
                blockSize = Size(w * 0.90f, h * 0.09f),
                baseColor = Color(0xFFB57B4C),
                cornerRadius = w * 0.045f
            )
        }
        if (isOpen) {
            SoundTokenArtworkCanvas(token = token, modifier = Modifier.fillMaxSize(0.68f))
        } else {
            Text(
                text = "♪ 🔊",
                fontSize = 26.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White
            )
        }
    }
}

@Composable
fun SoundTokenArtworkCanvas(
    token: SoundCueToken,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w * 0.5f
        val cy = h * 0.54f
        val r = size.minDimension * 0.30f

        drawPictureBookGroundShadow(
            centerX = cx,
            baseY = h * 0.91f,
            width = w * 0.62f,
            height = h * 0.09f,
            alpha = 0.16f
        )

        when (token) {
            SoundCueToken.PUPPY_BARK -> {
                drawClayOval(
                    topLeft = Offset(cx - r * 1.25f, cy - r * 0.52f),
                    ovalSize = Size(r * 0.62f, r * 1.18f),
                    baseColor = Color(0xFF8D5B38),
                    highlightAlpha = 0.22f
                )
                drawClayOval(
                    topLeft = Offset(cx + r * 0.63f, cy - r * 0.52f),
                    ovalSize = Size(r * 0.62f, r * 1.18f),
                    baseColor = Color(0xFF8D5B38),
                    highlightAlpha = 0.22f
                )
                drawClaySphere(Offset(cx, cy), r, Color(0xFFE6B88A))
                drawClayOval(
                    topLeft = Offset(cx - r * 0.48f, cy - r * 0.02f),
                    ovalSize = Size(r * 0.96f, r * 0.64f),
                    baseColor = Color(0xFFFFF5EB),
                    highlightAlpha = 0.28f
                )
                drawProportionalCuteFace(Offset(cx, cy - r * 0.04f), r * 0.48f)
                drawClaySphere(Offset(cx, cy + r * 0.14f), r * 0.17f, Color(0xFF4A3B32))
            }

            SoundCueToken.KITTEN_MEOW -> {
                val fur = Color(0xFFFFA94D)
                val pink = Color(0xFFFF9EBB)
                val ears = Path().apply {
                    moveTo(cx - r * 0.88f, cy - r * 0.22f)
                    lineTo(cx - r * 0.70f, cy - r * 1.16f)
                    lineTo(cx - r * 0.14f, cy - r * 0.72f)
                    close()
                    moveTo(cx + r * 0.88f, cy - r * 0.22f)
                    lineTo(cx + r * 0.70f, cy - r * 1.16f)
                    lineTo(cx + r * 0.14f, cy - r * 0.72f)
                    close()
                }
                drawPath(ears, fur)
                val innerEars = Path().apply {
                    moveTo(cx - r * 0.72f, cy - r * 0.36f)
                    lineTo(cx - r * 0.64f, cy - r * 0.92f)
                    lineTo(cx - r * 0.28f, cy - r * 0.66f)
                    close()
                    moveTo(cx + r * 0.72f, cy - r * 0.36f)
                    lineTo(cx + r * 0.64f, cy - r * 0.92f)
                    lineTo(cx + r * 0.28f, cy - r * 0.66f)
                    close()
                }
                drawPath(innerEars, pink)
                drawClaySphere(Offset(cx, cy), r, Color(0xFFFFB86C))
                val whW = (w * 0.018f).coerceAtLeast(1f)
                drawLine(OutlineWarm.copy(alpha = 0.6f), Offset(cx - r * 1.12f, cy + r * 0.05f), Offset(cx - r * 0.62f, cy + r * 0.08f), whW, StrokeCap.Round)
                drawLine(OutlineWarm.copy(alpha = 0.6f), Offset(cx - r * 1.08f, cy + r * 0.24f), Offset(cx - r * 0.62f, cy + r * 0.20f), whW, StrokeCap.Round)
                drawLine(OutlineWarm.copy(alpha = 0.6f), Offset(cx + r * 1.12f, cy + r * 0.05f), Offset(cx + r * 0.62f, cy + r * 0.08f), whW, StrokeCap.Round)
                drawLine(OutlineWarm.copy(alpha = 0.6f), Offset(cx + r * 1.08f, cy + r * 0.24f), Offset(cx + r * 0.62f, cy + r * 0.20f), whW, StrokeCap.Round)
                drawProportionalCuteFace(Offset(cx, cy), r * 0.48f)
                drawCircle(pink, radius = r * 0.12f, center = Offset(cx, cy + r * 0.06f))
            }

            SoundCueToken.DUCK_QUACK -> {
                drawOval(Color(0xFFFFD166), Offset(cx - r * 0.14f, cy - r * 1.24f), Size(r * 0.28f, r * 0.38f))
                drawClaySphere(Offset(cx, cy), r, Color(0xFFFFD166))
                drawProportionalCuteFace(Offset(cx, cy - r * 0.08f), r * 0.48f, showSmile = false)
                drawClayOval(
                    topLeft = Offset(cx - r * 0.46f, cy + r * 0.04f),
                    ovalSize = Size(r * 0.92f, r * 0.44f),
                    baseColor = Color(0xFFFF7A2F),
                    highlightAlpha = 0.38f
                )
            }

            SoundCueToken.SHEEP_BAA -> {
                val wool = Color(0xFFFFFAF2)
                drawClayOval(Offset(cx - r * 1.22f, cy - r * 0.22f), Size(r * 0.52f, r * 0.36f), Color(0xFFE8B4A0), highlightAlpha = 0.2f)
                drawClayOval(Offset(cx + r * 0.70f, cy - r * 0.22f), Size(r * 0.52f, r * 0.36f), Color(0xFFE8B4A0), highlightAlpha = 0.2f)
                drawClaySphere(Offset(cx - r * 0.62f, cy - r * 0.28f), r * 0.52f, wool)
                drawClaySphere(Offset(cx + r * 0.62f, cy - r * 0.28f), r * 0.52f, wool)
                drawClaySphere(Offset(cx, cy - r * 0.68f), r * 0.58f, wool)
                drawClaySphere(Offset(cx, cy + r * 0.10f), r * 0.80f, Color(0xFFFFE5D0))
                drawClaySphere(Offset(cx - r * 0.25f, cy - r * 0.48f), r * 0.26f, wool)
                drawClaySphere(Offset(cx + r * 0.25f, cy - r * 0.48f), r * 0.26f, wool)
                drawProportionalCuteFace(Offset(cx, cy + r * 0.14f), r * 0.42f)
            }

            SoundCueToken.FROG_RIBBIT -> {
                val green = Color(0xFF57B868)
                val belly = Color(0xFFD8F3DC)
                drawClaySphere(Offset(cx - r * 0.54f, cy - r * 0.72f), r * 0.44f, green)
                drawClaySphere(Offset(cx + r * 0.54f, cy - r * 0.72f), r * 0.44f, green)
                drawClaySphere(Offset(cx, cy + r * 0.04f), r, green)
                drawClayOval(
                    topLeft = Offset(cx - r * 0.65f, cy + r * 0.18f),
                    ovalSize = Size(r * 1.30f, r * 0.62f),
                    baseColor = belly,
                    highlightAlpha = 0.22f
                )
                listOf(-0.54f, 0.54f).forEach { side ->
                    val ex = cx + r * side
                    val ey = cy - r * 0.72f
                    drawCircle(Color.White, radius = r * 0.24f, center = Offset(ex, ey))
                    drawCircle(OutlineWarm, radius = r * 0.14f, center = Offset(ex, ey))
                    drawCircle(Color.White, radius = r * 0.055f, center = Offset(ex - r * 0.04f, ey - r * 0.04f))
                }
                drawCircle(Color(0xFFFF9EBB).copy(alpha = 0.7f), radius = r * 0.15f, center = Offset(cx - r * 0.62f, cy + r * 0.04f))
                drawCircle(Color(0xFFFF9EBB).copy(alpha = 0.7f), radius = r * 0.15f, center = Offset(cx + r * 0.62f, cy + r * 0.04f))
                drawArc(
                    color = OutlineWarm,
                    startAngle = 18f,
                    sweepAngle = 144f,
                    useCenter = false,
                    topLeft = Offset(cx - r * 0.42f, cy - r * 0.08f),
                    size = Size(r * 0.84f, r * 0.44f),
                    style = Stroke(width = (r * 0.11f).coerceAtLeast(1.4f), cap = StrokeCap.Round)
                )
            }

            SoundCueToken.RAIN_DROP -> {
                val cloudBlue = Color(0xFF7AC6FF)
                drawClaySphere(Offset(cx - r * 0.66f, h * 0.40f), r * 0.54f, cloudBlue)
                drawClaySphere(Offset(cx + r * 0.66f, h * 0.40f), r * 0.52f, cloudBlue)
                drawClaySphere(Offset(cx, h * 0.31f), r * 0.70f, Color(0xFF99D6FF))
                val dropStroke = (w * 0.048f).coerceAtLeast(1.8f)
                listOf(-0.62f to 0.0f, 0.0f to 0.06f, 0.62f to 0.0f).forEach { (dx, dy) ->
                    val sx = cx + dx * r
                    val sy = h * (0.60f + dy)
                    drawLine(Color(0xFF3CAED8), Offset(sx, sy), Offset(sx - w * 0.04f, sy + h * 0.18f), dropStroke, StrokeCap.Round)
                }
            }

            SoundCueToken.THUNDER_CLOUD -> {
                val stormMid = Color(0xFF5C677D)
                val stormDark = Color(0xFF424B5E)
                drawClaySphere(Offset(cx - r * 0.66f, h * 0.38f), r * 0.54f, stormDark)
                drawClaySphere(Offset(cx + r * 0.66f, h * 0.38f), r * 0.52f, stormDark)
                drawClaySphere(Offset(cx, h * 0.29f), r * 0.70f, stormMid)
                val bolt = Path().apply {
                    moveTo(cx + r * 0.18f, h * 0.50f)
                    lineTo(cx - r * 0.36f, h * 0.71f)
                    lineTo(cx + r * 0.04f, h * 0.71f)
                    lineTo(cx - r * 0.22f, h * 0.93f)
                    lineTo(cx + r * 0.42f, h * 0.66f)
                    lineTo(cx + r * 0.04f, h * 0.66f)
                    close()
                }
                drawPath(
                    bolt,
                    brush = Brush.verticalGradient(listOf(Color(0xFFFFF099), Color(0xFFFFB703)))
                )
            }

            SoundCueToken.WIND_BREEZE -> {
                val swirl = Color(0xFF4CC9F0)
                val strokeW = (w * 0.052f).coerceAtLeast(1.8f)
                for (row in 0..2) {
                    val y = h * (0.30f + row * 0.20f)
                    val endX = w * (0.68f - (row % 2) * 0.08f)
                    drawLine(swirl, Offset(w * 0.14f, y), Offset(endX, y), strokeWidth = strokeW, cap = StrokeCap.Round)
                    drawArc(
                        color = swirl,
                        startAngle = -90f,
                        sweepAngle = 225f,
                        useCenter = false,
                        topLeft = Offset(endX - w * 0.06f, y - h * 0.14f),
                        size = Size(w * 0.18f, h * 0.15f),
                        style = Stroke(width = strokeW * 0.85f, cap = StrokeCap.Round)
                    )
                }
                drawClayOval(
                    topLeft = Offset(w * 0.72f, h * 0.38f),
                    ovalSize = Size(w * 0.18f, h * 0.11f),
                    baseColor = Color(0xFF57C478)
                )
                drawClayOval(
                    topLeft = Offset(w * 0.66f, h * 0.64f),
                    ovalSize = Size(w * 0.15f, h * 0.09f),
                    baseColor = Color(0xFF74C69D)
                )
            }

            SoundCueToken.TRAIN_WHISTLE -> {
                drawClaySphere(Offset(w * 0.28f, h * 0.15f), w * 0.085f, Color.White)
                drawClaySphere(Offset(w * 0.42f, h * 0.09f), w * 0.065f, Color.White.copy(alpha = 0.88f))
                drawClayRoundBlock(Offset(w * 0.22f, h * 0.24f), Size(w * 0.13f, h * 0.22f), Color(0xFF3D405B), w * 0.03f)
                drawRoundRect(StarGold, Offset(w * 0.20f, h * 0.22f), Size(w * 0.17f, h * 0.05f), CornerRadius(w * 0.025f, w * 0.025f))
                drawClayRoundBlock(Offset(w * 0.48f, h * 0.26f), Size(w * 0.38f, h * 0.46f), Color(0xFFE76F51), w * 0.09f)
                drawClayRoundBlock(Offset(w * 0.16f, h * 0.42f), Size(w * 0.42f, h * 0.30f), Color(0xFFF4A261), w * 0.10f)
                drawRoundRect(Color(0xFFD8F3FA), Offset(w * 0.55f, h * 0.34f), Size(w * 0.22f, h * 0.17f), CornerRadius(w * 0.04f, w * 0.04f))
                val cowcatcher = Path().apply {
                    moveTo(w * 0.16f, h * 0.58f)
                    lineTo(w * 0.07f, h * 0.74f)
                    lineTo(w * 0.18f, h * 0.74f)
                    close()
                }
                drawPath(cowcatcher, StarGold)
                drawClaySphere(Offset(w * 0.30f, h * 0.77f), r * 0.38f, Color(0xFF3D405B))
                drawCircle(StarGold, radius = r * 0.15f, center = Offset(w * 0.30f, h * 0.77f))
                drawClaySphere(Offset(w * 0.68f, h * 0.77f), r * 0.40f, Color(0xFF3D405B))
                drawCircle(StarGold, radius = r * 0.16f, center = Offset(w * 0.68f, h * 0.77f))
            }

            SoundCueToken.CAR_BEEP -> {
                drawClayRoundBlock(Offset(w * 0.25f, h * 0.25f), Size(w * 0.48f, h * 0.26f), Color(0xFFEF5B5B), w * 0.11f)
                drawRoundRect(Color(0xFFD8F3FA), Offset(w * 0.30f, h * 0.29f), Size(w * 0.17f, h * 0.16f), CornerRadius(w * 0.04f, w * 0.04f))
                drawRoundRect(Color(0xFFD8F3FA), Offset(w * 0.51f, h * 0.29f), Size(w * 0.17f, h * 0.16f), CornerRadius(w * 0.04f, w * 0.04f))
                drawClayRoundBlock(Offset(w * 0.12f, h * 0.43f), Size(w * 0.76f, h * 0.29f), Color(0xFFEF5B5B), w * 0.12f)
                drawClaySphere(Offset(w * 0.16f, h * 0.54f), w * 0.048f, Color(0xFFFFE169))
                drawClaySphere(Offset(w * 0.30f, h * 0.76f), r * 0.38f, Color(0xFF3D405B))
                drawCircle(Color(0xFFE9ECEF), radius = r * 0.16f, center = Offset(w * 0.30f, h * 0.76f))
                drawClaySphere(Offset(w * 0.70f, h * 0.76f), r * 0.38f, Color(0xFF3D405B))
                drawCircle(Color(0xFFE9ECEF), radius = r * 0.16f, center = Offset(w * 0.70f, h * 0.76f))
            }

            SoundCueToken.FIRE_TRUCK_SIREN -> {
                drawCircle(Color(0xFF4CC9F0).copy(alpha = 0.35f), radius = r * 0.42f, center = Offset(w * 0.72f, h * 0.24f))
                drawClaySphere(Offset(w * 0.72f, h * 0.25f), r * 0.24f, Color(0xFF3CAED8))
                drawClayRoundBlock(Offset(w * 0.14f, h * 0.26f), Size(w * 0.48f, h * 0.09f), Color(0xFFF8F9FA), w * 0.03f)
                drawClayRoundBlock(Offset(w * 0.11f, h * 0.36f), Size(w * 0.78f, h * 0.36f), Color(0xFFD62828), w * 0.09f)
                drawRoundRect(Color(0xFFD8F3FA), Offset(w * 0.65f, h * 0.41f), Size(w * 0.18f, h * 0.16f), CornerRadius(w * 0.04f, w * 0.04f))
                drawRoundRect(Color(0xFFFFE169), Offset(w * 0.15f, h * 0.56f), Size(w * 0.46f, h * 0.05f), CornerRadius(w * 0.02f, w * 0.02f))
                drawClaySphere(Offset(w * 0.28f, h * 0.76f), r * 0.38f, Color(0xFF3D405B))
                drawCircle(Color(0xFFE9ECEF), radius = r * 0.15f, center = Offset(w * 0.28f, h * 0.76f))
                drawClaySphere(Offset(w * 0.72f, h * 0.76f), r * 0.38f, Color(0xFF3D405B))
                drawCircle(Color(0xFFE9ECEF), radius = r * 0.15f, center = Offset(w * 0.72f, h * 0.76f))
            }

            SoundCueToken.BOAT_HORN -> {
                drawClaySphere(Offset(w * 0.44f, h * 0.12f), w * 0.06f, Color.White.copy(alpha = 0.85f))
                drawClayRoundBlock(Offset(w * 0.43f, h * 0.18f), Size(w * 0.14f, h * 0.19f), Color(0xFFE76F51), w * 0.03f)
                drawClayRoundBlock(Offset(w * 0.28f, h * 0.35f), Size(w * 0.44f, h * 0.22f), Color(0xFFFFFAF2), w * 0.06f)
                drawClaySphere(Offset(w * 0.40f, h * 0.45f), w * 0.045f, Color(0xFF4CC9F0))
                drawClaySphere(Offset(w * 0.60f, h * 0.45f), w * 0.045f, Color(0xFF4CC9F0))
                val hull = Path().apply {
                    moveTo(w * 0.10f, h * 0.54f)
                    lineTo(w * 0.90f, h * 0.54f)
                    lineTo(w * 0.75f, h * 0.80f)
                    lineTo(w * 0.25f, h * 0.80f)
                    close()
                }
                drawPath(hull, Brush.verticalGradient(listOf(Color(0xFF38B2A3), Color(0xFF1F7A6E))))
                drawRoundRect(Color(0xFF74C0FC), Offset(w * 0.14f, h * 0.78f), Size(w * 0.72f, h * 0.08f), CornerRadius(w * 0.04f, w * 0.04f))
            }

            SoundCueToken.FAST_BUNNY_DRUM -> {
                val whiteFur = Color(0xFFFFFAF5)
                val pink = Color(0xFFFF9EBB)
                drawClayOval(Offset(w * 0.31f, h * 0.08f), Size(w * 0.14f, h * 0.34f), whiteFur, highlightAlpha = 0.28f)
                drawOval(pink, Offset(w * 0.35f, h * 0.14f), Size(w * 0.06f, h * 0.21f))
                drawClayOval(Offset(w * 0.55f, h * 0.08f), Size(w * 0.14f, h * 0.34f), whiteFur, highlightAlpha = 0.28f)
                drawOval(pink, Offset(w * 0.59f, h * 0.14f), Size(w * 0.06f, h * 0.21f))
                val spdW = (w * 0.030f).coerceAtLeast(1.2f)
                drawLine(StarGold, Offset(w * 0.08f, h * 0.48f), Offset(w * 0.20f, h * 0.48f), spdW, StrokeCap.Round)
                drawLine(StarGold, Offset(w * 0.05f, h * 0.60f), Offset(w * 0.19f, h * 0.60f), spdW, StrokeCap.Round)
                drawLine(StarGold, Offset(w * 0.10f, h * 0.72f), Offset(w * 0.20f, h * 0.72f), spdW, StrokeCap.Round)
                drawClayRoundBlock(Offset(w * 0.24f, h * 0.44f), Size(w * 0.56f, h * 0.38f), Color(0xFFEF5B5B), w * 0.11f)
                drawOval(Color(0xFFFFF8EC), Offset(w * 0.24f, h * 0.38f), Size(w * 0.56f, h * 0.15f))
                drawOval(StarGold, Offset(w * 0.24f, h * 0.38f), Size(w * 0.56f, h * 0.15f), style = Stroke((w * 0.028f).coerceAtLeast(1.2f)))
                drawClaySphere(Offset(w * 0.43f, h * 0.44f), w * 0.055f, StarGold)
                drawClaySphere(Offset(w * 0.61f, h * 0.44f), w * 0.055f, StarGold)
                drawProportionalCuteFace(Offset(w * 0.52f, h * 0.66f), w * 0.095f, eyeColor = Color.White)
            }

            SoundCueToken.SLOW_TURTLE_DRUM -> {
                val shellGreen = Color(0xFF40916C)
                val bodyGreen = Color(0xFF74C69D)
                drawClaySphere(Offset(w * 0.26f, h * 0.74f), w * 0.09f, bodyGreen)
                drawClaySphere(Offset(w * 0.64f, h * 0.74f), w * 0.09f, bodyGreen)
                drawClaySphere(Offset(w * 0.80f, h * 0.58f), w * 0.135f, bodyGreen)
                drawCircle(OutlineWarm, radius = w * 0.028f, center = Offset(w * 0.83f, h * 0.55f))
                drawCircle(Color.White, radius = w * 0.011f, center = Offset(w * 0.82f, h * 0.54f))
                drawArc(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFF74C69D), shellGreen, Color(0xFF2D6A4F)),
                        center = Offset(w * 0.38f, h * 0.46f),
                        radius = (w * 0.44f).coerceAtLeast(1f)
                    ),
                    startAngle = 180f,
                    sweepAngle = 180f,
                    useCenter = true,
                    topLeft = Offset(w * 0.14f, h * 0.30f),
                    size = Size(w * 0.62f, h * 0.74f)
                )
                drawRoundRect(Color(0xFFFFE599), Offset(w * 0.13f, h * 0.64f), Size(w * 0.64f, h * 0.08f), CornerRadius(w * 0.04f, w * 0.04f))
                drawLine(Color(0xFF8D5B38), Offset(w * 0.24f, h * 0.18f), Offset(w * 0.44f, h * 0.34f), (w * 0.040f).coerceAtLeast(1.4f), StrokeCap.Round)
                drawClaySphere(Offset(w * 0.45f, h * 0.35f), w * 0.062f, StarGold)
            }

            SoundCueToken.HIGH_BIRD_NOTE -> {
                drawLine(Color(0xFFB57B4C), Offset(w * 0.16f, h * 0.78f), Offset(w * 0.84f, h * 0.78f), (w * 0.055f).coerceAtLeast(2f), StrokeCap.Round)
                val birdBlue = Color(0xFF4CC9F0)
                val wingBlue = Color(0xFF219EBC)
                val tail = Path().apply {
                    moveTo(w * 0.30f, h * 0.52f)
                    lineTo(w * 0.14f, h * 0.40f)
                    lineTo(w * 0.26f, h * 0.60f)
                    close()
                }
                drawPath(tail, wingBlue)
                drawClaySphere(Offset(w * 0.46f, h * 0.52f), r * 0.78f, birdBlue)
                drawClayOval(
                    topLeft = Offset(w * 0.32f, h * 0.48f),
                    ovalSize = Size(w * 0.22f, h * 0.15f),
                    baseColor = wingBlue,
                    highlightAlpha = 0.25f
                )
                val beak = Path().apply {
                    moveTo(w * 0.66f, h * 0.44f)
                    lineTo(w * 0.80f, h * 0.49f)
                    lineTo(w * 0.66f, h * 0.55f)
                    close()
                }
                drawPath(beak, Color(0xFFFFB703))
                drawCircle(OutlineWarm, radius = w * 0.032f, center = Offset(w * 0.56f, h * 0.45f))
                drawCircle(Color.White, radius = w * 0.012f, center = Offset(w * 0.55f, h * 0.44f))
                drawClaySphere(Offset(w * 0.78f, h * 0.27f), w * 0.055f, StarGold)
                drawLine(StarGold, Offset(w * 0.82f, h * 0.27f), Offset(w * 0.82f, h * 0.11f), (w * 0.030f).coerceAtLeast(1.2f), StrokeCap.Round)
                drawLine(StarGold, Offset(w * 0.82f, h * 0.11f), Offset(w * 0.90f, h * 0.16f), (w * 0.030f).coerceAtLeast(1.2f), StrokeCap.Round)
            }

            SoundCueToken.LOW_BEAR_NOTE -> {
                val fur = Color(0xFF8D5B38)
                drawClaySphere(Offset(w * 0.22f, h * 0.36f), w * 0.11f, fur)
                drawCircle(Color(0xFFFFD8BE), radius = w * 0.055f, center = Offset(w * 0.22f, h * 0.36f))
                drawClaySphere(Offset(w * 0.58f, h * 0.36f), w * 0.11f, fur)
                drawCircle(Color(0xFFFFD8BE), radius = w * 0.055f, center = Offset(w * 0.58f, h * 0.36f))
                drawClaySphere(Offset(w * 0.40f, h * 0.60f), r * 0.88f, fur)
                drawClayOval(Offset(w * 0.28f, h * 0.60f), Size(w * 0.24f, h * 0.16f), Color(0xFFFFEBD2), highlightAlpha = 0.28f)
                drawProportionalCuteFace(Offset(w * 0.40f, h * 0.58f), w * 0.12f)
                drawOval(OutlineWarm, Offset(w * 0.365f, h * 0.61f), Size(w * 0.07f, h * 0.045f))
                val brass = Color(0xFFF4B942)
                val brassDeep = Color(0xFFB87D18)
                drawArc(
                    color = brass,
                    startAngle = -20f,
                    sweepAngle = 200f,
                    useCenter = false,
                    topLeft = Offset(w * 0.54f, h * 0.46f),
                    size = Size(w * 0.32f, h * 0.36f),
                    style = Stroke(width = (w * 0.075f).coerceAtLeast(2.2f), cap = StrokeCap.Round)
                )
                drawClayOval(Offset(w * 0.64f, h * 0.24f), Size(w * 0.28f, h * 0.16f), brass)
                drawOval(brassDeep, Offset(w * 0.69f, h * 0.27f), Size(w * 0.18f, h * 0.09f))
            }

            SoundCueToken.RHYTHM_SHORT_SHORT_LONG -> {
                drawClaySphere(Offset(w * 0.20f, cy), r * 0.35f, SoundWindowAccent)
                drawClaySphere(Offset(w * 0.43f, cy), r * 0.35f, SoundWindowAccent)
                drawClayRoundBlock(
                    topLeft = Offset(w * 0.59f, cy - r * 0.34f),
                    blockSize = Size(w * 0.31f, r * 0.68f),
                    baseColor = SoundWindowAccent,
                    cornerRadius = r * 0.34f
                )
            }

            SoundCueToken.RHYTHM_LONG_SHORT_SHORT -> {
                val blue = Color(0xFF3CAED8)
                drawClayRoundBlock(
                    topLeft = Offset(w * 0.10f, cy - r * 0.34f),
                    blockSize = Size(w * 0.31f, r * 0.68f),
                    baseColor = blue,
                    cornerRadius = r * 0.34f
                )
                drawClaySphere(Offset(w * 0.57f, cy), r * 0.35f, blue)
                drawClaySphere(Offset(w * 0.80f, cy), r * 0.35f, blue)
            }

            SoundCueToken.RHYTHM_SHORT_LONG_SHORT -> {
                val green = Color(0xFF57B868)
                drawClaySphere(Offset(w * 0.17f, cy), r * 0.35f, green)
                drawClayRoundBlock(
                    topLeft = Offset(w * 0.345f, cy - r * 0.34f),
                    blockSize = Size(w * 0.31f, r * 0.68f),
                    baseColor = green,
                    cornerRadius = r * 0.34f
                )
                drawClaySphere(Offset(w * 0.83f, cy), r * 0.35f, green)
            }
        }
    }
}

private fun playSynthesizedSoundMotif(scope: CoroutineScope, token: SoundCueToken) {
    val notes: List<Triple<Double, Int, Long>> = when (token) {
        SoundCueToken.PUPPY_BARK -> listOf(Triple(420.0, 110, 130L), Triple(520.0, 140, 0L))
        SoundCueToken.KITTEN_MEOW -> listOf(Triple(740.0, 220, 90L), Triple(620.0, 240, 0L))
        SoundCueToken.DUCK_QUACK -> listOf(Triple(350.0, 95, 95L), Triple(350.0, 95, 95L), Triple(350.0, 95, 0L))
        SoundCueToken.SHEEP_BAA -> listOf(Triple(494.0, 240, 110L), Triple(440.0, 260, 0L))
        SoundCueToken.FROG_RIBBIT -> listOf(Triple(280.0, 85, 70L), Triple(390.0, 110, 120L), Triple(280.0, 85, 0L))
        SoundCueToken.RAIN_DROP -> listOf(Triple(980.0, 70, 80L), Triple(1180.0, 70, 80L), Triple(880.0, 70, 0L))
        SoundCueToken.THUNDER_CLOUD -> listOf(Triple(130.0, 320, 0L))
        SoundCueToken.WIND_BREEZE -> listOf(Triple(660.0, 180, 70L), Triple(587.0, 220, 0L))
        SoundCueToken.TRAIN_WHISTLE -> listOf(Triple(587.0, 220, 100L), Triple(587.0, 280, 0L))
        SoundCueToken.CAR_BEEP -> listOf(Triple(698.0, 110, 90L), Triple(698.0, 110, 0L))
        SoundCueToken.FIRE_TRUCK_SIREN -> listOf(Triple(659.0, 160, 60L), Triple(880.0, 160, 60L), Triple(659.0, 160, 0L))
        SoundCueToken.BOAT_HORN -> listOf(Triple(196.0, 280, 110L), Triple(196.0, 320, 0L))
        SoundCueToken.FAST_BUNNY_DRUM -> listOf(
            Triple(320.0, 80, 95L), Triple(320.0, 80, 95L), Triple(320.0, 80, 95L), Triple(320.0, 80, 0L)
        )
        SoundCueToken.SLOW_TURTLE_DRUM -> listOf(
            Triple(220.0, 210, 380L), Triple(220.0, 210, 0L)
        )
        SoundCueToken.HIGH_BIRD_NOTE -> listOf(Triple(988.0, 130, 90L), Triple(1174.0, 170, 0L))
        SoundCueToken.LOW_BEAR_NOTE -> listOf(Triple(174.0, 260, 140L), Triple(146.0, 300, 0L))
        SoundCueToken.RHYTHM_SHORT_SHORT_LONG -> listOf(
            Triple(523.0, 90, 120L), Triple(523.0, 90, 120L), Triple(659.0, 340, 0L)
        )
        SoundCueToken.RHYTHM_LONG_SHORT_SHORT -> listOf(
            Triple(659.0, 340, 140L), Triple(523.0, 90, 120L), Triple(523.0, 90, 0L)
        )
        SoundCueToken.RHYTHM_SHORT_LONG_SHORT -> listOf(
            Triple(523.0, 90, 120L), Triple(659.0, 340, 140L), Triple(523.0, 90, 0L)
        )
    }
    scope.launch {
        for ((freq, durMs, gapMs) in notes) {
            playSinglePcmNote(freq, durMs)
            if (gapMs > 0) delay(gapMs + durMs)
        }
    }
}

private fun playSinglePcmNote(frequencyHz: Double, durationMs: Int) {
    val sampleRate = 22050
    val count = (sampleRate * durationMs / 1000.0).toInt().coerceAtLeast(1)
    val pcm = ShortArray(count)
    for (i in 0 until count) {
        val t = i.toDouble() / sampleRate
        val env = exp(-5.5 * t)
        pcm[i] = (sin(2.0 * PI * frequencyHz * t) * env * Short.MAX_VALUE * 0.38).toInt().toShort()
    }
    runCatching {
        val attrs = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_MEDIA)
            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
            .build()
        val format = AudioFormat.Builder()
            .setSampleRate(sampleRate)
            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
            .build()
        val minBuf = AudioTrack.getMinBufferSize(
            sampleRate,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        ).coerceAtLeast(pcm.size * 2)
        val track = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            AudioTrack.Builder()
                .setAudioAttributes(attrs)
                .setAudioFormat(format)
                .setBufferSizeInBytes(minBuf)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()
        } else {
            @Suppress("DEPRECATION")
            AudioTrack(attrs, format, minBuf, AudioTrack.MODE_STATIC, AudioManager.AUDIO_SESSION_ID_GENERATE)
        }
        if (track.state == AudioTrack.STATE_INITIALIZED) {
            track.write(pcm, 0, pcm.size)
            track.play()
            android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
                runCatching {
                    if (track.playState == AudioTrack.PLAYSTATE_PLAYING) track.stop()
                    track.release()
                }
            }, durationMs.toLong() + 90L)
        } else {
            track.release()
        }
    }
}

internal fun buildSoundWindowRounds(
    theme: SoundWindowTheme,
    seed: Int = 0,
    isQuickReview: Boolean = false
): List<SoundWindowRound> {
    val rng = Random(seed xor theme.ordinal * 27751)

    fun optionsAround(target: SoundCueToken, pool: List<SoundCueToken>, count: Int): List<SoundCueToken> {
        val distractors = pool.filter { it != target }.shuffled(rng).take((count - 1).coerceAtLeast(1))
        return (listOf(target) + distractors).shuffled(rng)
    }

    val fullRounds = when (theme) {
        SoundWindowTheme.ANIMAL_KNOCK -> {
            val pool = listOf(
                SoundCueToken.PUPPY_BARK to LocalizedText("听！汪汪叫的是哪只小动物？", "Who goes Woof-Woof at the door?"),
                SoundCueToken.KITTEN_MEOW to LocalizedText("听！喵喵唱歌的是谁呀？", "Who goes Meow by the window?"),
                SoundCueToken.DUCK_QUACK to LocalizedText("听！嘎嘎嘎走过来的是谁？", "Who goes Quack-Quack?"),
                SoundCueToken.SHEEP_BAA to LocalizedText("听！咩咩叫的是哪只小动物？", "Who goes Baa-Baa on the meadow?"),
                SoundCueToken.FROG_RIBBIT to LocalizedText("听！呱呱唱歌的是哪只小动物？", "Who goes Ribbit on the lily pad?")
            )
            val allTokens = pool.map { it.first }
            val chosen = pool.shuffled(rng).take(3)
            chosen.mapIndexed { idx, (tok, title) ->
                SoundWindowRound(
                    id = "an_$idx",
                    isGuided = idx == 0,
                    target = tok,
                    options = optionsAround(tok, allTokens, count = 3),
                    promptTitle = title
                )
            }
        }
        SoundWindowTheme.NATURE_WEATHER -> {
            val pool = listOf(
                SoundCueToken.RAIN_DROP to LocalizedText("滴答滴答，窗外是什么声音？", "Drip-drop! What weather sound is it?"),
                SoundCueToken.THUNDER_CLOUD to LocalizedText("轰隆隆！是谁在天上发声？", "Rumble-boom! What sound is that?"),
                SoundCueToken.WIND_BREEZE to LocalizedText("呼——沙沙沙！是什么自然声音？", "Whoosh-rustle! What sound is blowing?")
            )
            val allTokens = pool.map { it.first }
            val chosen = pool.shuffled(rng)
            chosen.mapIndexed { idx, (tok, title) ->
                SoundWindowRound(
                    id = "wt_$idx",
                    isGuided = idx == 0,
                    target = tok,
                    options = optionsAround(tok, allTokens, count = 3),
                    promptTitle = title
                )
            }
        }
        SoundWindowTheme.VEHICLES -> {
            val pool = listOf(
                SoundCueToken.TRAIN_WHISTLE to LocalizedText("呜——呜——是谁开过来啦？", "Choo-choo! Which vehicle is coming?"),
                SoundCueToken.CAR_BEEP to LocalizedText("嘀嘀！是谁在按小喇叭？", "Beep-beep! Who is honking?"),
                SoundCueToken.FIRE_TRUCK_SIREN to LocalizedText("哔呜——哔呜——哪辆救援车出发啦？", "Wee-woo! Which rescue truck is coming?"),
                SoundCueToken.BOAT_HORN to LocalizedText("嘟——嘟——水面上是谁在鸣笛？", "Toot-toot! Which boat is on the water?")
            )
            val allTokens = pool.map { it.first }
            val chosen = pool.shuffled(rng).take(3)
            chosen.mapIndexed { idx, (tok, title) ->
                SoundWindowRound(
                    id = "vh_$idx",
                    isGuided = idx == 0,
                    target = tok,
                    options = optionsAround(tok, allTokens, count = 3),
                    promptTitle = title
                )
            }
        }
        SoundWindowTheme.TEMPO_FAST_SLOW -> {
            val pair = listOf(SoundCueToken.FAST_BUNNY_DRUM, SoundCueToken.SLOW_TURTLE_DRUM)
            val qFirst = pair.random(rng)
            val qSecond = pair.first { it != qFirst }
            listOf(
                SoundWindowRound("tp_g1", true, pair.random(rng), pair.shuffled(rng), LocalizedText("听鼓点：是快快跑，还是慢慢爬？", "Fast beats or slow beats?")),
                SoundWindowRound("tp_q1", false, qFirst, pair.shuffled(rng), LocalizedText("仔细听鼓点的速度，选对小鼓吧！", "Listen to the tempo—fast or slow?")),
                SoundWindowRound("tp_q2", false, qSecond, pair.shuffled(rng), LocalizedText("再听一次鼓点：这次是快还是慢？", "Listen again—fast or slow?"))
            )
        }
        SoundWindowTheme.PITCH_HIGH_LOW -> {
            val pair = listOf(SoundCueToken.HIGH_BIRD_NOTE, SoundCueToken.LOW_BEAR_NOTE)
            val qFirst = pair.random(rng)
            val qSecond = pair.first { it != qFirst }
            listOf(
                SoundWindowRound("pt_g1", true, pair.random(rng), pair.shuffled(rng), LocalizedText("听音高：尖尖的高音，还是粗粗的低音？", "High bird note or low bear note?")),
                SoundWindowRound("pt_q1", false, qFirst, pair.shuffled(rng), LocalizedText("仔细听音高，是谁发出来的声音？", "Listen to the pitch—Bird or Bear?")),
                SoundWindowRound("pt_q2", false, qSecond, pair.shuffled(rng), LocalizedText("再辨一辨高低音：这次是谁在唱歌？", "High or low note—who is playing?"))
            )
        }
        SoundWindowTheme.RHYTHM_ECHO -> {
            val pool = listOf(
                SoundCueToken.RHYTHM_SHORT_SHORT_LONG to LocalizedText("听节奏选图谱：两短一长", "Match the rhythm: Short-Short-Long!"),
                SoundCueToken.RHYTHM_LONG_SHORT_SHORT to LocalizedText("听节奏选图谱：一长两短", "Match the rhythm: Long-Short-Short!"),
                SoundCueToken.RHYTHM_SHORT_LONG_SHORT to LocalizedText("听节奏选图谱：短·长·短", "Match the rhythm: Short-Long-Short!")
            )
            val allTokens = pool.map { it.first }
            val chosen = pool.shuffled(rng)
            chosen.mapIndexed { idx, (tok, title) ->
                SoundWindowRound(
                    id = "rh_$idx",
                    isGuided = idx == 0,
                    target = tok,
                    options = optionsAround(tok, allTokens, count = 3),
                    promptTitle = title
                )
            }
        }
    }

    return if (isQuickReview) {
        fullRounds.filter { !it.isGuided }.ifEmpty { fullRounds }
    } else {
        fullRounds
    }
}
