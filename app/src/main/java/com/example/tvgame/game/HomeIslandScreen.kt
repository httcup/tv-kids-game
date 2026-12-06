package com.example.tvgame.game

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.FastOutSlowInEasing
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
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.tvgame.audio.KidsAudioManager
import com.example.tvgame.audio.VoiceCue
import com.example.tvgame.audio.tts.TtsVoicePackDownloader
import com.example.tvgame.data.DailyCurriculum
import com.example.tvgame.data.KidsProgress
import com.example.tvgame.data.StickerId
import com.example.tvgame.data.TodayLessonPlan
import com.example.tvgame.i18n.AppLanguage
import com.example.tvgame.i18n.AppStringsProvider
import com.example.tvgame.i18n.LocalizedText
import com.example.tvgame.plugin.GameCategory
import com.example.tvgame.plugin.GamePluginRegistry
import com.example.tvgame.plugin.MiniGamePlugin
import com.example.tvgame.ui.components.FloatingJoyBox
import com.example.tvgame.ui.components.LittleBearAvatar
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
import com.example.tvgame.ui.theme.LocalTvPerformanceProfile
import com.example.tvgame.ui.theme.StarGold
import com.example.tvgame.ui.theme.TextWarmDark
import com.example.tvgame.ui.theme.TextWarmMuted
import kotlinx.coroutines.delay

private val StageCurtainCoral = Color(0xFFF2735B)
private val StageCurtainDeep = Color(0xFFD6533D)
private val StageWarmAmber = Color(0xFFFF8C42)
private val StageWoodLight = Color(0xFFE9BA82)
private val StageWoodDark = Color(0xFFC88E55)
private val StageDoneGreen = Color(0xFF52B788)

@Composable
fun HomeIslandScreen(
    categories: List<GameCategory>,
    progress: KidsProgress,
    audioManager: KidsAudioManager,
    onStartTodayLesson: () -> Unit = {},
    onSelectCategory: (GameCategory) -> Unit,
    onOpenStickerHome: () -> Unit,
    onOpenProfilePicker: () -> Unit,
    onSwitchLanguage: (AppLanguage) -> Unit,
    onExitApp: () -> Unit
) {
    val context = LocalContext.current
    val voicePackDownloader = remember { TtsVoicePackDownloader(context) }
    val lang = progress.language
    val strings = AppStringsProvider.get(lang)

    val heroFocus = remember { FocusRequester() }
    val profileFocus = remember { FocusRequester() }
    val stickerFocus = remember { FocusRequester() }
    val langButtonFocus = remember { FocusRequester() }
    val islandFocuses = remember(categories.size) {
        List(categories.size.coerceAtLeast(1)) { FocusRequester() }
    }

    var showExitDialog by remember { mutableStateOf(false) }
    var showLanguageDropdown by remember { mutableStateOf(false) }
    var voicePackOverlay by remember { mutableStateOf<VoicePackOverlayState>(VoicePackOverlayState.Hidden) }
    var restoreFocusToLang by remember { mutableStateOf(false) }
    var suppressInitialHeroFocusVoice by remember(lang, progress.activeProfile.id) { mutableStateOf(true) }

    val todayPlan = remember(
        progress.completedPlugins,
        progress.lastDailyDate,
        progress.lastDailyPluginId,
        progress.lastDailyStepsDone
    ) {
        progress.todayLessonPlan()
    }
    val todayPlugin = remember(todayPlan.todayPluginId) {
        GamePluginRegistry.getPlugin(todayPlan.todayPluginId)
    }
    val tomorrowPlugin = remember(todayPlan.tomorrowPluginId) {
        GamePluginRegistry.getPlugin(todayPlan.tomorrowPluginId)
    }
    val stepPlugins = remember(todayPlan.steps) {
        todayPlan.steps.mapNotNull { step -> GamePluginRegistry.getPlugin(step.pluginId) }
    }

    val activeStepPlugin = remember(todayPlan, stepPlugins, todayPlugin) {
        if (!todayPlan.completedToday && todayPlan.completedStepsToday > 0) {
            stepPlugins.getOrNull(todayPlan.nextStepIndex) ?: todayPlugin
        } else {
            todayPlugin
        }
    }

    val heroFocusVoice = remember(lang, todayPlan, todayPlugin, activeStepPlugin) {
        when {
            todayPlugin == null -> strings.homeWelcomeVoice
            todayPlan.completedToday -> LocalizedText(
                "今天 3 节课都完成啦！认识了「${todayPlugin.title.get(lang)}」，按确认键可以再玩一遍。",
                "All 3 parts done today! You learned ${todayPlugin.title.get(lang)}. Press OK to play again.",
                "きょうの 3 ステージ完了！「${todayPlugin.title.get(lang)}」もういちどあそぶなら OK！",
                "오늘 3단계 모두 완료! ${todayPlugin.title.get(lang)}, 다시 놀려면 OK를 눌러요.",
                "¡Completaste las 3 partes de hoy! Pulsa OK para repetir.",
                "Les 3 étapes du jour sont finies ! Appuie sur OK pour rejouer.",
                "今天 3 節課都完成啦！認識了「${todayPlugin.title.get(lang)}」，按確認鍵可以再玩一遍。",
                "Bé đã xong cả 3 phần hôm nay! Bấm OK để chơi lại nhé.",
                "As 3 partes de hoje estão prontas! Aperte OK para jogar de novo."
            ).get(lang)
            todayPlan.completedStepsToday > 0 -> {
                val nextTitle = activeStepPlugin?.title?.get(lang) ?: todayPlugin.title.get(lang)
                LocalizedText(
                    "今天已完成 ${todayPlan.completedStepsToday} 节！按确认键继续第 ${todayPlan.nextStepIndex + 1} 节：$nextTitle！",
                    "Part ${todayPlan.completedStepsToday} done! Press OK for part ${todayPlan.nextStepIndex + 1}: $nextTitle!",
                    "つぎは ${todayPlan.nextStepIndex + 1} ばんめ「$nextTitle」！OK でつづけよう！",
                    "다음은 ${todayPlan.nextStepIndex + 1}단계 $nextTitle! OK를 눌러 이어서 해요!",
                    "¡Pulsa OK para seguir con $nextTitle!",
                    "Appuie sur OK pour continuer : $nextTitle !",
                    "今天已完成 ${todayPlan.completedStepsToday} 節！按確認鍵繼續第 ${todayPlan.nextStepIndex + 1} 節：$nextTitle！",
                    "Bấm OK để học tiếp phần ${todayPlan.nextStepIndex + 1}: $nextTitle!",
                    "Aperte OK para continuar: $nextTitle!"
                ).get(lang)
            }
            else -> LocalizedText(
                "今日小剧场：${todayPlugin.title.get(lang)}，一共 3 小节。按确认键开始吧！",
                "Today's stage: ${todayPlugin.title.get(lang)}, 3 fun parts! Press OK to start!",
                "きょうのステージ：${todayPlugin.title.get(lang)}。3つのあそびを OK ではじめよう！",
                "오늘의 극장: ${todayPlugin.title.get(lang)}, 재미있는 3단계! OK로 시작해요!",
                "Escenario de hoy: ${todayPlugin.title.get(lang)}. ¡Pulsa OK para empezar!",
                "Théâtre du jour : ${todayPlugin.title.get(lang)}. Appuie sur OK pour commencer !",
                "今日小劇場：${todayPlugin.title.get(lang)}，一共 3 小節。按確認鍵開始吧！",
                "Sân khấu hôm nay: ${todayPlugin.title.get(lang)}, gồm 3 phần vui! Bấm OK để bắt đầu!",
                "Palco de hoje: ${todayPlugin.title.get(lang)}, 3 partes divertidas! Aperte OK!"
            ).get(lang)
        }
    }

    BackHandler {
        when {
            voicePackOverlay !is VoicePackOverlayState.Hidden -> {
                if (voicePackOverlay !is VoicePackOverlayState.Downloading) {
                    val langToApply = when (val o = voicePackOverlay) {
                        is VoicePackOverlayState.OfferDownload -> o.language
                        is VoicePackOverlayState.Failed -> o.language
                        else -> null
                    }
                    if (langToApply != null) onSwitchLanguage(langToApply)
                    voicePackOverlay = VoicePackOverlayState.Hidden
                }
            }
            showLanguageDropdown -> {
                showLanguageDropdown = false
                restoreFocusToLang = true
            }
            showExitDialog -> {
                showExitDialog = false
            }
            else -> {
                showExitDialog = true
                audioManager.speak(strings.exitVoice, VoiceCue.EXIT_CONFIRM)
            }
        }
    }

    LaunchedEffect(lang, progress.activeProfile.id) {
        delay(240L)
        if (!showLanguageDropdown && !showExitDialog && voicePackOverlay is VoicePackOverlayState.Hidden) {
            val primaryTarget = if (todayPlugin != null) heroFocus else islandFocuses[0]
            runCatching { primaryTarget.requestFocus() }
        }
        delay(80L)
        suppressInitialHeroFocusVoice = false
        audioManager.speak(
            heroFocusVoice,
            if (todayPlugin == null) VoiceCue.HOME_WELCOME else null
        )
    }

    LaunchedEffect(showLanguageDropdown, showExitDialog) {
        if (!showLanguageDropdown && !showExitDialog && voicePackOverlay is VoicePackOverlayState.Hidden) {
            delay(80L)
            if (restoreFocusToLang) {
                restoreFocusToLang = false
                runCatching { langButtonFocus.requestFocus() }
            } else {
                val primaryTarget = if (todayPlugin != null) heroFocus else islandFocuses[0]
                runCatching { primaryTarget.requestFocus() }
            }
        }
    }

    val firstIslandRequester = islandFocuses[0]
    val primaryDownTarget = if (todayPlugin != null) heroFocus else firstIslandRequester

    StorybookTvScaffold {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // 顶部精简信息栏：左宝宝头像+年龄圆章 | 右纯图标星星+贴纸屋胶囊 + 语言切换
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                ToyFocusCard(
                    modifier = Modifier
                        .focusRequester(profileFocus)
                        .focusProperties {
                            down = primaryDownTarget
                            right = stickerFocus
                        }
                        .width(214.dp)
                        .height(58.dp),
                    baseColor = CreamCard,
                    depthColor = CreamBorder,
                    cornerRadius = 28.dp,
                    focusedScale = 1.06f,
                    onFocused = {
                        audioManager.playFocusTick()
                        audioManager.speak(
                            LocalizedText("切换宝宝档案", "Switch child profile").get(lang)
                        )
                    },
                    onSelected = onOpenProfilePicker
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            ProfileAvatarArt(progress.activeProfile.avatar, modifier = Modifier.size(38.dp))
                            Text(
                                text = progress.activeProfile.name,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = TextWarmDark,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(IslandHomeMain.copy(alpha = 0.18f))
                                .border(1.5.dp, IslandHomeMain.copy(alpha = 0.55f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "${progress.activeProfile.age}",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = IslandHomeMain
                            )
                        }
                    }
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ToyFocusCard(
                        modifier = Modifier
                            .focusRequester(stickerFocus)
                            .focusProperties {
                                left = profileFocus
                                right = langButtonFocus
                                down = if (categories.isNotEmpty()) firstIslandRequester else primaryDownTarget
                            }
                            .width(236.dp)
                            .height(58.dp),
                        baseColor = CreamCard,
                        depthColor = IslandHomeMain.copy(alpha = 0.45f),
                        cornerRadius = 28.dp,
                        focusedScale = 1.06f,
                        onFocused = {
                            audioManager.playFocusTick()
                            audioManager.speak(strings.islandHomeVoice, VoiceCue.ISLAND_HOME)
                        },
                        onSelected = onOpenStickerHome
                    ) { isFocused ->
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(26.dp)
                                        .clip(CircleShape)
                                        .background(StarGold),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(text = "★", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                }
                                Text(
                                    text = "${progress.totalStars}",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = TextWarmDark
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .width(1.5.dp)
                                    .height(20.dp)
                                    .background(CreamBorder)
                            )

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(26.dp)
                                        .clip(CircleShape)
                                        .background(IslandHomeMain),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(text = "♥", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                }
                                Text(
                                    text = "${progress.unlockedStickers.size}/${StickerId.entries.size} ▸",
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (isFocused) IslandHomeMain else TextWarmDark
                                )
                            }
                        }
                    }

                    ToyFocusCard(
                        modifier = Modifier
                            .focusRequester(langButtonFocus)
                            .focusProperties {
                                left = stickerFocus
                                down = if (categories.size >= 2) islandFocuses[1] else firstIslandRequester
                            }
                            .width(126.dp)
                            .height(58.dp),
                        baseColor = CreamCard,
                        depthColor = CreamBorder,
                        cornerRadius = 28.dp,
                        focusedScale = 1.07f,
                        onFocused = { audioManager.playFocusTick() },
                        onSelected = {
                            audioManager.playFocusTick()
                            showLanguageDropdown = true
                        }
                    ) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text(
                                text = "🌐 ${lang.badgeLabel} ▾",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = TextWarmDark
                            )
                        }
                    }
                }
            }

            // 中央双区同屏舞台：左「今日 3 节连播小剧场」 + 右「四岛 2×2 同屏网格」
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(24.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (todayPlugin != null) {
                    TodayStorybookStageCard(
                        todayPlan = todayPlan,
                        todayPlugin = todayPlugin,
                        spotlightPlugin = activeStepPlugin ?: todayPlugin,
                        stepPlugins = stepPlugins,
                        tomorrowPlugin = tomorrowPlugin,
                        language = lang,
                        modifier = Modifier
                            .focusRequester(heroFocus)
                            .focusProperties {
                                up = profileFocus
                                if (categories.isNotEmpty()) {
                                    right = firstIslandRequester
                                }
                            },
                        onFocused = {
                            if (!suppressInitialHeroFocusVoice) {
                                audioManager.playFocusTick()
                                audioManager.speak(heroFocusVoice)
                            }
                        },
                        onSelected = onStartTodayLesson
                    )
                }

                CompactIslandGrid(
                    categories = categories,
                    progress = progress,
                    language = lang,
                    islandFocuses = islandFocuses,
                    leftTargetFocus = if (todayPlugin != null) heroFocus else null,
                    topLeftHeaderFocus = stickerFocus,
                    topRightHeaderFocus = langButtonFocus,
                    audioManager = audioManager,
                    onSelectCategory = onSelectCategory
                )
            }

            RemoteGuideBar(hints = strings.guidePlayCompact)
        }

        if (showLanguageDropdown) {
            LanguageDropdownOverlay(
                currentLanguage = lang,
                audioManager = audioManager,
                onSelectLanguage = { picked ->
                    showLanguageDropdown = false
                    if (picked != lang) {
                        if (voicePackDownloader.needsDownload(picked)) {
                            voicePackOverlay = VoicePackOverlayState.OfferDownload(picked)
                        } else {
                            onSwitchLanguage(picked)
                        }
                    }
                }
            )
        }

        if (showExitDialog) {
            HomeExitDialog(
                language = lang,
                audioManager = audioManager,
                onContinue = { showExitDialog = false },
                onConfirmExit = onExitApp
            )
        }

        VoicePackDownloadOverlay(
            state = voicePackOverlay,
            downloader = voicePackDownloader,
            audioManager = audioManager,
            uiLanguage = lang,
            onDismiss = { voicePackOverlay = VoicePackOverlayState.Hidden },
            onLanguageApplied = onSwitchLanguage,
            onStateChange = { voicePackOverlay = it }
        )
    }
}

/**
 * 左侧主视觉：每日 3 小节连播「绘本交互小剧场」大舞台卡
 * - 中央聚光展示当前待学小节主角插画（默认展示今日主新知，中途续学时自动切到待续小节插画）；
 * - 底部自带纯图画 **「3 节小火车图标条」**（如 `[🍎] ▸ [🍌] ▸ [🧪]`），每完成 1 节自动亮绿钩 ✓！
 * - 右上角保留「明天主新知」迷你插画预告窗。
 */
@Composable
private fun TodayStorybookStageCard(
    todayPlan: TodayLessonPlan,
    todayPlugin: MiniGamePlugin,
    spotlightPlugin: MiniGamePlugin,
    stepPlugins: List<MiniGamePlugin>,
    tomorrowPlugin: MiniGamePlugin?,
    language: AppLanguage,
    modifier: Modifier = Modifier,
    onFocused: () -> Unit,
    onSelected: () -> Unit
) {
    val perf = LocalTvPerformanceProfile.current
    val playPulse = if (perf.enableAmbientAnimations) {
        val inf = rememberInfiniteTransition(label = "hero_play_pulse")
        val s by inf.animateFloat(
            initialValue = 0.96f,
            targetValue = 1.07f,
            animationSpec = infiniteRepeatable(tween(760, easing = FastOutSlowInEasing), RepeatMode.Reverse),
            label = "play_scale"
        )
        s
    } else {
        1f
    }

    val stageAccent = if (todayPlan.completedToday) StageDoneGreen else StageWarmAmber
    val todayPillText = when {
        todayPlan.completedToday -> LocalizedText(
            "✓ 今日 3/3",
            "✓ 3/3 Done",
            "✓ 3/3 完了",
            "✓ 3/3 완료",
            "✓ 3/3 Hoy",
            "✓ 3/3 Fait",
            "✓ 今日 3/3",
            "✓ 3/3 Xong",
            "✓ 3/3 Hoje"
        ).get(language)
        todayPlan.completedStepsToday > 0 -> LocalizedText(
            "▶ 继续 ${todayPlan.completedStepsToday}/${todayPlan.totalSteps}",
            "▶ ${todayPlan.completedStepsToday}/${todayPlan.totalSteps}",
            "▶ ${todayPlan.completedStepsToday}/${todayPlan.totalSteps}",
            "▶ ${todayPlan.completedStepsToday}/${todayPlan.totalSteps}",
            "▶ ${todayPlan.completedStepsToday}/${todayPlan.totalSteps}",
            "▶ ${todayPlan.completedStepsToday}/${todayPlan.totalSteps}",
            "▶ 繼續 ${todayPlan.completedStepsToday}/${todayPlan.totalSteps}",
            "▶ ${todayPlan.completedStepsToday}/${todayPlan.totalSteps}",
            "▶ ${todayPlan.completedStepsToday}/${todayPlan.totalSteps}"
        ).get(language)
        else -> LocalizedText(
            "★ 今日 · ${todayPlan.dayNumber}",
            "★ Day ${todayPlan.dayNumber}",
            "★ ${todayPlan.dayNumber}にちめ",
            "★ ${todayPlan.dayNumber}일째",
            "★ Día ${todayPlan.dayNumber}",
            "★ Jour ${todayPlan.dayNumber}",
            "★ 今日 · ${todayPlan.dayNumber}",
            "★ Ngày ${todayPlan.dayNumber}",
            "★ Dia ${todayPlan.dayNumber}"
        ).get(language)
    }

    val tomorrowHintLabel = LocalizedText(
        "明天",
        "Next",
        "あした",
        "내일",
        "Mañana",
        "Demain",
        "明天",
        "Mai",
        "Amanhã"
    ).get(language)

    ToyFocusCard(
        modifier = modifier
            .width(436.dp)
            .height(312.dp),
        baseColor = CreamCard,
        depthColor = if (todayPlan.completedToday) StageDoneGreen.copy(alpha = 0.65f) else FocusRingGold,
        cornerRadius = 36.dp,
        focusedScale = 1.05f,
        selectedRingColor = if (todayPlan.completedToday) StageDoneGreen else StarGold,
        onFocused = onFocused,
        onSelected = onSelected
    ) { isFocused ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(36.dp))
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFFFFF3D6),
                            Color(0xFFFFFBF2),
                            CreamCard
                        )
                    )
                )
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height

                drawOval(
                    brush = Brush.verticalGradient(
                        colors = listOf(StageWoodLight.copy(alpha = 0.55f), StageWoodDark.copy(alpha = 0.45f)),
                        startY = h * 0.62f,
                        endY = h * 0.90f
                    ),
                    topLeft = Offset(w * 0.08f, h * 0.62f),
                    size = Size(w * 0.84f, h * 0.24f)
                )
                drawOval(
                    color = Color.White.copy(alpha = 0.45f),
                    topLeft = Offset(w * 0.22f, h * 0.65f),
                    size = Size(w * 0.56f, h * 0.14f)
                )

                val scallopCount = 6
                val scallopW = w / scallopCount
                for (i in 0 until scallopCount) {
                    val cx = scallopW * (i + 0.5f)
                    drawCircle(
                        color = if (i % 2 == 0) StageCurtainCoral.copy(alpha = 0.86f) else StageCurtainDeep.copy(alpha = 0.82f),
                        radius = scallopW * 0.56f,
                        center = Offset(cx, -scallopW * 0.24f)
                    )
                }
            }

            RotatingSunburst(
                color = StarGold,
                modifier = Modifier
                    .size(190.dp)
                    .align(Alignment.Center)
                    .padding(bottom = 30.dp)
            )

            // 左上：今日进度胶囊（★ 今日 · 1 / ▶ 继续 1/3 / ✓ 今日 3/3）
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(start = 16.dp, top = 16.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(stageAccent)
                    .border(2.dp, Color.White, RoundedCornerShape(16.dp))
                    .padding(horizontal = 12.dp, vertical = 5.dp)
            ) {
                Text(
                    text = todayPillText,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White
                )
            }

            // 右上：可视化的「明日主新知预告小窗」
            if (tomorrowPlugin != null && tomorrowPlugin.id != todayPlugin.id) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(end = 14.dp, top = 14.dp)
                        .graphicsLayer { alpha = if (todayPlan.completedToday) 1f else 0.86f }
                        .clip(RoundedCornerShape(18.dp))
                        .background(Color.White.copy(alpha = 0.92f))
                        .border(
                            width = if (todayPlan.completedToday) 2.dp else 1.5.dp,
                            color = if (todayPlan.completedToday) StarGold else CreamBorder,
                            shape = RoundedCornerShape(18.dp)
                        )
                        .padding(horizontal = 9.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = tomorrowHintLabel,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = TextWarmMuted
                    )
                    Box(
                        modifier = Modifier.size(28.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        tomorrowPlugin.Icon(modifier = Modifier.fillMaxSize())
                    }
                }
            }

            // 舞台中央：左报幕小熊 + 中巨幅插画 + 右大号圆形 ▶ 启动键
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.Center)
                    .padding(horizontal = 22.dp)
                    .padding(bottom = 26.dp, top = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                LittleBearAvatar(
                    modifier = Modifier
                        .size(70.dp)
                        .padding(bottom = 4.dp),
                    cheer = isFocused || !todayPlan.completedToday
                )

                FloatingJoyBox(
                    active = true,
                    modifier = Modifier.size(134.dp)
                ) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        spotlightPlugin.Icon(modifier = Modifier.fillMaxSize(0.94f))
                    }
                }

                Box(
                    modifier = Modifier
                        .padding(bottom = 10.dp)
                        .size(58.dp)
                        .graphicsLayer {
                            val s = if (isFocused) playPulse else 1f
                            scaleX = s
                            scaleY = s
                        }
                        .clip(CircleShape)
                        .background(stageAccent)
                        .border(3.dp, Color.White, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    PlayTriangleGlyph(
                        tint = Color.White,
                        modifier = Modifier.size(25.dp)
                    )
                }
            }

            // 底部剧场铭牌：左今日主课名 + 右可视化「三节连播小火车图标条」（[主课] ▸ [闪回] ▸ [甜点]）
            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .background(if (isFocused) stageAccent else Color.White.copy(alpha = 0.92f))
                    .padding(horizontal = 16.dp, vertical = 9.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = spotlightPlugin.title.get(language),
                    fontSize = 21.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (isFocused) Color.White else TextWarmDark,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )

                Spacer(modifier = Modifier.width(8.dp))

                MiniPlaylistIconsStrip(
                    stepPlugins = stepPlugins,
                    completedSteps = todayPlan.completedStepsToday,
                    activeStepIdx = if (todayPlan.completedToday) -1 else todayPlan.nextStepIndex,
                    isHeroFocused = isFocused
                )
            }
        }
    }
}

/**
 * 纯图画「每日 3 小节连播预览条」：不识字的幼儿一眼看见今天要闯哪 3 个小游戏，以及已经点亮了几颗绿钩 ✓
 */
@Composable
private fun MiniPlaylistIconsStrip(
    stepPlugins: List<MiniGamePlugin>,
    completedSteps: Int,
    activeStepIdx: Int,
    isHeroFocused: Boolean
) {
    if (stepPlugins.isEmpty()) return

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        modifier = Modifier
            .clip(RoundedCornerShape(18.dp))
            .background(if (isHeroFocused) Color.White.copy(alpha = 0.22f) else Color(0xFFF6EFE2))
            .padding(horizontal = 7.dp, vertical = 4.dp)
    ) {
        stepPlugins.forEachIndexed { idx, plugin ->
            val isDone = idx < completedSteps
            val isCurrent = idx == activeStepIdx

            Box(
                modifier = Modifier.size(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = if (isDone || isCurrent) 0.98f else 0.72f))
                        .border(
                            width = if (isCurrent) 2.dp else 1.dp,
                            color = when {
                                isDone -> StageDoneGreen
                                isCurrent -> StarGold
                                else -> CreamBorder
                            },
                            shape = CircleShape
                        )
                        .padding(3.dp),
                    contentAlignment = Alignment.Center
                ) {
                    plugin.Icon(modifier = Modifier.fillMaxSize())
                }

                if (isDone) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .size(13.dp)
                            .clip(CircleShape)
                            .background(StageDoneGreen)
                            .border(1.dp, Color.White, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "✓",
                            fontSize = 8.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )
                    }
                }
            }

            if (idx < stepPlugins.lastIndex) {
                Text(
                    text = "▸",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (isHeroFocused) Color.White.copy(alpha = 0.85f) else TextWarmMuted
                )
            }
        }
    }
}

@Composable
private fun PlayTriangleGlyph(
    tint: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val path = Path().apply {
            moveTo(w * 0.26f, h * 0.16f)
            lineTo(w * 0.84f, h * 0.50f)
            lineTo(w * 0.26f, h * 0.84f)
            close()
        }
        drawPath(path = path, color = tint)
        drawPath(
            path = path,
            color = tint,
            style = Stroke(width = 3.5f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
    }
}

@Composable
private fun CompactIslandGrid(
    categories: List<GameCategory>,
    progress: KidsProgress,
    language: AppLanguage,
    islandFocuses: List<FocusRequester>,
    leftTargetFocus: FocusRequester?,
    topLeftHeaderFocus: FocusRequester,
    topRightHeaderFocus: FocusRequester,
    audioManager: KidsAudioManager,
    onSelectCategory: (GameCategory) -> Unit
) {
    if (categories.isEmpty()) return

    val columns = categories.chunked(2)
    val canonicalDone = remember(progress.completedPlugins) {
        progress.completedPlugins.map { DailyCurriculum.canonicalId(it) }.toSet()
    }

    Row(
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        columns.forEachIndexed { colIdx, colItems ->
            Column(
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                colItems.forEachIndexed { rowIdx, category ->
                    val flatIdx = colIdx * 2 + rowIdx
                    val catPlugins = GamePluginRegistry.getPluginsByCategory(category.id, language = language)
                    val doneCount = catPlugins.count {
                        DailyCurriculum.canonicalId(it.id) in canonicalDone
                    }
                    val totalCount = catPlugins.size
                    val isAllDone = totalCount > 0 && doneCount >= totalCount

                    CompactIslandTile(
                        category = category,
                        language = language,
                        doneCount = doneCount,
                        totalCount = totalCount,
                        isAllDone = isAllDone,
                        modifier = Modifier
                            .focusRequester(islandFocuses[flatIdx])
                            .focusProperties {
                                if (colIdx == 0 && leftTargetFocus != null) {
                                    left = leftTargetFocus
                                } else if (colIdx > 0) {
                                    val prevIdx = (colIdx - 1) * 2 + rowIdx
                                    if (prevIdx in islandFocuses.indices) {
                                        left = islandFocuses[prevIdx]
                                    }
                                }
                                if (colIdx + 1 < columns.size) {
                                    val nextIdx = ((colIdx + 1) * 2 + rowIdx).coerceAtMost(categories.lastIndex)
                                    right = islandFocuses[nextIdx]
                                }
                                if (rowIdx == 0) {
                                    up = if (colIdx == 0) topLeftHeaderFocus else topRightHeaderFocus
                                } else {
                                    up = islandFocuses[colIdx * 2]
                                }
                                if (rowIdx == 0 && colItems.size > 1) {
                                    down = islandFocuses[colIdx * 2 + 1]
                                }
                            },
                        onFocused = {
                            audioManager.playFocusTick()
                            audioManager.speak(category.voicePrompt.get(language), category.voiceCue)
                        },
                        onSelected = { onSelectCategory(category) }
                    )
                }
            }
        }
    }
}

@Composable
private fun CompactIslandTile(
    category: GameCategory,
    language: AppLanguage,
    doneCount: Int,
    totalCount: Int,
    isAllDone: Boolean,
    modifier: Modifier = Modifier,
    onFocused: () -> Unit,
    onSelected: () -> Unit
) {
    ToyFocusCard(
        modifier = modifier
            .width(190.dp)
            .height(148.dp),
        baseColor = CreamCard,
        depthColor = category.depthColor.copy(alpha = 0.52f),
        cornerRadius = 28.dp,
        focusedScale = 1.07f,
        onFocused = onFocused,
        onSelected = onSelected
    ) { isFocused ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(28.dp))
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            category.accentColor.copy(alpha = if (isFocused) 0.24f else 0.14f),
                            CreamCard
                        )
                    )
                )
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
                FloatingJoyBox(
                    active = isFocused,
                    modifier = Modifier
                        .align(Alignment.Center)
                        .size(76.dp)
                ) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        category.icon()
                    }
                }

                if (totalCount > 0) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp),
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .clip(RoundedCornerShape(11.dp))
                            .background(if (isAllDone) StarGold else Color.White.copy(alpha = 0.90f))
                            .border(
                                width = 1.dp,
                                color = if (isAllDone) Color.White else category.accentColor.copy(alpha = 0.35f),
                                shape = RoundedCornerShape(11.dp)
                            )
                            .padding(horizontal = 7.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = if (isAllDone) "★" else "★ $doneCount/$totalCount",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (isAllDone) Color.White else TextWarmDark
                        )
                    }
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(if (isFocused) category.accentColor else Color.White.copy(alpha = 0.88f))
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = category.title.get(language),
                    fontSize = 17.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (isFocused) Color.White else TextWarmDark,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun LanguageDropdownOverlay(
    currentLanguage: AppLanguage,
    audioManager: KidsAudioManager,
    onSelectLanguage: (AppLanguage) -> Unit
) {
    val activeFocus = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        delay(80L)
        runCatching { activeFocus.requestFocus() }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.28f))
            .padding(top = 74.dp),
        contentAlignment = Alignment.TopEnd
    ) {
        Surface(
            color = CreamCard,
            shape = RoundedCornerShape(28.dp),
            shadowElevation = 14.dp,
            modifier = Modifier
                .width(248.dp)
                .heightIn(max = 390.dp)
                .border(4.dp, FocusRingGold, RoundedCornerShape(28.dp))
        ) {
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                itemsIndexed(AppLanguage.entries, key = { _, item -> item.code }) { _, item ->
                    val isSelected = item == currentLanguage
                    ToyFocusCard(
                        modifier = (if (isSelected) Modifier.focusRequester(activeFocus) else Modifier)
                            .fillMaxWidth()
                            .height(52.dp),
                        baseColor = if (isSelected) Color(0xFFE6F7EE) else Color(0xFFF6F0E4),
                        depthColor = if (isSelected) IslandHomeMain.copy(alpha = 0.5f) else CreamBorder,
                        cornerRadius = 18.dp,
                        focusedScale = 1.04f,
                        selectedRingColor = if (isSelected) IslandHomeMain else null,
                        onFocused = { audioManager.playFocusTick() },
                        onSelected = {
                            audioManager.playSuccessChime()
                            onSelectLanguage(item)
                        }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = item.nativeName,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (isSelected) IslandHomeMain else TextWarmDark
                            )
                            if (isSelected) {
                                Text(
                                    text = "✓",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = IslandHomeMain
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeExitDialog(
    language: AppLanguage,
    audioManager: KidsAudioManager,
    onContinue: () -> Unit,
    onConfirmExit: () -> Unit
) {
    val strings = AppStringsProvider.get(language)
    val continueFocus = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        delay(80L)
        runCatching { continueFocus.requestFocus() }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.45f)),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(34.dp),
            color = CreamCard,
            modifier = Modifier
                .width(480.dp)
                .border(4.dp, IslandHomeMain, RoundedCornerShape(34.dp))
        ) {
            Column(
                modifier = Modifier.padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                LittleBearAvatar(modifier = Modifier.size(64.dp))
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = strings.exitTitle,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = TextWarmDark
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = strings.exitSub,
                    fontSize = 17.sp,
                    color = TextWarmMuted
                )
                Spacer(modifier = Modifier.height(24.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                    ToyActionButton(
                        text = strings.btnContinue,
                        containerColor = IslandHomeMain,
                        onFocused = { audioManager.playFocusTick() },
                        onClick = onContinue,
                        modifier = Modifier
                            .focusRequester(continueFocus)
                            .width(196.dp)
                            .height(60.dp)
                    )
                    ToyActionButton(
                        text = strings.btnExit,
                        containerColor = IslandColorMain,
                        onFocused = { audioManager.playFocusTick() },
                        onClick = onConfirmExit,
                        modifier = Modifier
                            .width(176.dp)
                            .height(60.dp)
                    )
                }
            }
        }
    }
}
