package com.example.tvgame.game

import com.example.tvgame.ui.components.StorybookSymbolText
import com.example.tvgame.ui.components.StorybookStarGlyph
import com.example.tvgame.ui.components.StorybookHeartGlyph
import com.example.tvgame.ui.components.StorybookCheckGlyph
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.pointerInput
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
import com.example.tvgame.ui.components.StickerRewardArtwork
import com.example.tvgame.ui.components.StorybookTvScaffold
import com.example.tvgame.ui.components.ToyActionButton
import com.example.tvgame.ui.components.ToyFocusCard
import com.example.tvgame.ui.components.stickerThemeColor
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
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private val StageCurtainCoral = Color(0xFFF2735B)
private val StageCurtainDeep = Color(0xFFD6533D)
private val StageWarmAmber = Color(0xFFFF8C42)
private val StageWoodLight = Color(0xFFE9BA82)
private val StageWoodDark = Color(0xFFC88E55)
private val StageDoneGreen = Color(0xFF52B788)
private val MiniChestCrimson = Color(0xFFD64550)
private val MiniChestCrimsonDark = Color(0xFFA62B35)
private val MiniChestGold = Color(0xFFF6C445)
private val MiniChestGoldDeep = Color(0xFFD4941C)

@Composable
fun HomeIslandScreen(
    categories: List<GameCategory>,
    progress: KidsProgress,
    audioManager: KidsAudioManager,
    splashVisible: Boolean = false,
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
    val maxIslandsPerPage = 9
    val totalIslandPages = ((categories.size - 1).coerceAtLeast(0) / maxIslandsPerPage) + 1
    var islandPageIndex by remember(totalIslandPages) { mutableIntStateOf(0) }
    val safeIslandPage = islandPageIndex.coerceIn(0, totalIslandPages - 1)
    val pageCategories = remember(categories, safeIslandPage) {
        categories.drop(safeIslandPage * maxIslandsPerPage).take(maxIslandsPerPage)
    }
    val islandFocuses = remember(safeIslandPage, pageCategories.size) {
        List(pageCategories.size.coerceAtLeast(1)) { FocusRequester() }
    }
    var pendingCrossPageFocus by remember { mutableStateOf<Triple<Int, Int, Boolean>?>(null) }
    LaunchedEffect(safeIslandPage, pendingCrossPageFocus, pageCategories.size) {
        val req = pendingCrossPageFocus ?: return@LaunchedEffect
        val (targetPage, desiredRow, landOnRightmostCol) = req
        if (targetPage == safeIslandPage && pageCategories.isNotEmpty()) {
            delay(45L)
            val rows = if (categories.size >= 7) 3 else 2
            val targetIdx = if (landOnRightmostCol) {
                val lastCol = (pageCategories.size - 1) / rows
                (lastCol * rows + desiredRow).coerceIn(0, pageCategories.lastIndex)
            } else {
                desiredRow.coerceIn(0, pageCategories.lastIndex)
            }
            runCatching { islandFocuses[targetIdx].requestFocus() }
            pendingCrossPageFocus = null
        }
    }

    var showExitDialog by remember { mutableStateOf(false) }
    var showLanguageDropdown by remember { mutableStateOf(false) }
    var voicePackOverlay by remember { mutableStateOf<VoicePackOverlayState>(VoicePackOverlayState.Hidden) }
    var restoreFocusToLang by remember { mutableStateOf(false) }
    var suppressInitialHeroFocusVoice by remember(
        lang,
        progress.activeProfile.id,
        progress.activeProfile.age
    ) { mutableStateOf(true) }

    val todayPlan = remember(
        progress.completedPlugins,
        progress.lastDailyDate,
        progress.lastDailyPluginId,
        progress.lastDailyStepsDone,
        progress.activeProfile.age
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

    val heroFocusRawKey = remember(todayPlan, todayPlugin) {
        when {
            todayPlugin == null -> VoiceCue.HOME_WELCOME.rawKey
            todayPlan.completedToday -> "home_stage_done_${todayPlan.totalSteps.coerceIn(2, 3)}"
            todayPlan.completedStepsToday > 0 -> "home_stage_continue_${(todayPlan.nextStepIndex + 1).coerceIn(2, 3)}"
            else -> "home_stage_start_${todayPlan.tier.name.lowercase()}"
        }
    }

    val heroFocusVoice = remember(lang, todayPlan, todayPlugin, activeStepPlugin) {
        val total = todayPlan.totalSteps
        val tierLabel = todayPlan.tier.shortBadge.get(lang)
        when {
            todayPlugin == null -> strings.homeWelcomeVoice
            todayPlan.completedToday -> LocalizedText(
                "今天 $total 节课都完成啦！按确认键可以再玩一遍哦！",
                "All $total parts done today! Press OK anytime to play again!",
                "きょうの $total ステージ完了！もういちどあそぶなら OK！",
                "오늘 ${total}단계 모두 완료! 다시 놀려면 OK를 눌러요.",
                "¡Completaste las $total partes de hoy! Pulsa OK para repetir.",
                "Les $total étapes du jour sont finies ! Appuie sur OK pour rejouer.",
                "今天 $total 節課都完成啦！按確認鍵可以再玩一遍喔！",
                "Bé đã xong cả $total phần hôm nay! Bấm OK để chơi lại nhé.",
                "As $total partes de hoje estão prontas! Aperte OK para jogar de novo."
            ).get(lang)
            todayPlan.completedStepsToday > 0 -> {
                val nextPart = (todayPlan.nextStepIndex + 1).coerceIn(2, 3)
                LocalizedText(
                    "太棒啦！按确认键继续今天的第 $nextPart 小节吧！",
                    "Awesome! Press OK to continue with part $nextPart!",
                    "つぎは $nextPart ばんめ！OK でつづけよう！",
                    "다음은 ${nextPart}단계! OK를 눌러 이어서 해요!",
                    "¡Pulsa OK para seguir con la parte $nextPart!",
                    "Appuie sur OK pour la partie $nextPart !",
                    "太棒啦！按確認鍵繼續今天的第 $nextPart 小節吧！",
                    "Bấm OK để học tiếp phần $nextPart nhé!",
                    "Aperte OK para continuar a parte $nextPart!"
                ).get(lang)
            }
            else -> LocalizedText(
                "${tierLabel}小剧场开启啦！一共 $total 小节，按确认键开始探险吧！",
                "$tierLabel stage! $total fun parts today, press OK to start!",
                "${tierLabel}ステージ！${total}つのあそびを OK ではじめよう！",
                "$tierLabel 극장! 재미있는 ${total}단계, OK로 시작해요!",
                "Escenario $tierLabel. ¡Pulsa OK para empezar!",
                "Théâtre $tierLabel. Appuie sur OK pour commencer !",
                "${tierLabel}小劇場開啟啦！一共 $total 小節，按確認鍵開始探險吧！",
                "Sân khấu $tierLabel, gồm $total phần vui! Bấm OK để bắt đầu!",
                "Palco $tierLabel, $total partes divertidas! Aperte OK!"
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

    LaunchedEffect(lang, progress.activeProfile.id, progress.activeProfile.age, splashVisible) {
        if (splashVisible) return@LaunchedEffect
        delay(240L)
        if (!showLanguageDropdown && !showExitDialog && voicePackOverlay is VoicePackOverlayState.Hidden) {
            val primaryTarget = if (todayPlugin != null) heroFocus else islandFocuses[0]
            runCatching { primaryTarget.requestFocus() }
        }
        delay(80L)
        suppressInitialHeroFocusVoice = false
        audioManager.speakByKey(heroFocusVoice, heroFocusRawKey)
    }

    LaunchedEffect(showLanguageDropdown, showExitDialog, splashVisible) {
        if (splashVisible) return@LaunchedEffect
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
            // 顶部精简信息栏：左宝宝头像+年龄·分班圆章 | 右纯图标星星+贴纸屋胶囊 + 语言切换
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
                        .width(234.dp)
                        .height(58.dp),
                    baseColor = CreamCard,
                    depthColor = CreamBorder,
                    cornerRadius = 28.dp,
                    focusedScale = 1.06f,
                    onFocused = {
                        audioManager.playFocusTick()
                        audioManager.speakByKey(
                            LocalizedText("切换宝宝档案或年龄段课程", "Switch child profile or age path").get(lang),
                            "home_switch_profile"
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
                            horizontalArrangement = Arrangement.spacedBy(9.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            ProfileAvatarArt(progress.activeProfile.avatar, modifier = Modifier.size(38.dp))
                            Text(
                                text = progress.activeProfile.name,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = TextWarmDark,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .background(IslandHomeMain.copy(alpha = 0.18f))
                                .border(1.5.dp, IslandHomeMain.copy(alpha = 0.55f), RoundedCornerShape(14.dp))
                                .padding(horizontal = 8.dp, vertical = 3.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "${progress.activeProfile.age} · ${todayPlan.tier.shortBadge.get(lang)}",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = IslandHomeMain,
                                maxLines = 1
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
                                    StorybookStarGlyph(
                                        tint = Color.White,
                                        modifier = Modifier.size(15.dp)
                                    )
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
                                    StorybookHeartGlyph(
                                        tint = Color.White,
                                        modifier = Modifier.size(15.dp)
                                    )
                                }
                                StorybookSymbolText(
                                    text = "${progress.unlockedStickers.size}/${StickerId.entries.size} ▸",
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (isFocused) IslandHomeMain else TextWarmDark
                                )
                            }
                        }
                    }

                    val headerRowsPerCol = if (categories.size >= 7) 3 else 2
                    val lastColFirstIdx = if (pageCategories.isNotEmpty()) {
                        ((pageCategories.size - 1) / headerRowsPerCol) * headerRowsPerCol
                    } else {
                        0
                    }
                    ToyFocusCard(
                        modifier = Modifier
                            .focusRequester(langButtonFocus)
                            .focusProperties {
                                left = stickerFocus
                                down = if (pageCategories.isNotEmpty()) islandFocuses[lastColFirstIdx] else primaryDownTarget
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

            val sixIslandLayout = categories.size >= 5
            // 中央双区同屏舞台：左「分龄今日连播小剧场」 + 右「六岛 3×2 同屏网格」（精确贴合 864dp 电视安全宽）
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(if (sixIslandLayout) 16.dp else 24.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (todayPlugin != null) {
                    val todayRewardSticker = todayPlugin.rewardSticker
                    val isTodayStickerCollected = todayRewardSticker in progress.unlockedStickers
                    TodayStorybookStageCard(
                        todayPlan = todayPlan,
                        todayPlugin = todayPlugin,
                        spotlightPlugin = activeStepPlugin ?: todayPlugin,
                        stepPlugins = stepPlugins,
                        tomorrowPlugin = tomorrowPlugin,
                        rewardSticker = todayRewardSticker,
                        isStickerCollected = isTodayStickerCollected,
                        compactStage = sixIslandLayout,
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
                                audioManager.speakByKey(heroFocusVoice, heroFocusRawKey)
                            }
                        },
                        onSelected = onStartTodayLesson
                    )
                }

                CompactIslandGrid(
                    categories = pageCategories,
                    totalIslandCount = categories.size,
                    pageIndex = safeIslandPage,
                    totalPages = totalIslandPages,
                    onNavigatePage = { nextPage, desiredRow, landOnRightmostCol ->
                        val bounded = nextPage.coerceIn(0, totalIslandPages - 1)
                        if (bounded != safeIslandPage) {
                            audioManager.playFocusTick()
                            pendingCrossPageFocus = Triple(bounded, desiredRow, landOnRightmostCol)
                            islandPageIndex = bounded
                        }
                    },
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
                onDismiss = {
                    showLanguageDropdown = false
                    restoreFocusToLang = true
                },
                onSelectLanguage = { picked ->
                    showLanguageDropdown = false
                    if (picked != lang) {
                        if (voicePackDownloader.shouldOfferInteractivePrompt(picked)) {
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
 * 左侧主视觉：分龄专属每日连播「绘本交互小剧场」大舞台卡
 * - 2–3 岁萌芽班自动显示 2 节连播图标条（2/2）；4 岁探索班与 5–6 岁思维班显示 3 节连播图标条（3/3）
 * - 右上角实时展示「今日通关百宝箱贴纸」：未解锁时呈现迷你百宝箱 + 模切神秘贴纸剪影（?），已解锁时点亮全彩模切贴纸徽章
 */
@Composable
private fun TodayStorybookStageCard(
    todayPlan: TodayLessonPlan,
    todayPlugin: MiniGamePlugin,
    spotlightPlugin: MiniGamePlugin,
    stepPlugins: List<MiniGamePlugin>,
    tomorrowPlugin: MiniGamePlugin?,
    rewardSticker: StickerId,
    isStickerCollected: Boolean,
    compactStage: Boolean = false,
    language: AppLanguage,
    modifier: Modifier = Modifier,
    onFocused: () -> Unit,
    onSelected: () -> Unit
) {
    val perf = LocalTvPerformanceProfile.current
    val playPulse: Float
    val chestWiggleDeg: Float
    val chestSparklePulse: Float
    if (perf.enableAmbientAnimations) {
        val inf = rememberInfiniteTransition(label = "hero_stage_ambient")
        val s by inf.animateFloat(
            initialValue = 0.96f,
            targetValue = 1.07f,
            animationSpec = infiniteRepeatable(tween(760, easing = FastOutSlowInEasing), RepeatMode.Reverse),
            label = "play_scale"
        )
        val rock by inf.animateFloat(
            initialValue = -3.6f,
            targetValue = 3.6f,
            animationSpec = infiniteRepeatable(tween(880, easing = FastOutSlowInEasing), RepeatMode.Reverse),
            label = "mini_chest_rock"
        )
        val twinkle by inf.animateFloat(
            initialValue = 0.55f,
            targetValue = 1.0f,
            animationSpec = infiniteRepeatable(tween(940, easing = FastOutSlowInEasing), RepeatMode.Reverse),
            label = "mini_chest_twinkle"
        )
        playPulse = s
        chestWiggleDeg = rock
        chestSparklePulse = twinkle
    } else {
        playPulse = 1f
        chestWiggleDeg = 0f
        chestSparklePulse = 0.9f
    }

    val stageAccent = if (todayPlan.completedToday) StageDoneGreen else StageWarmAmber
    val total = todayPlan.totalSteps
    val tierBadge = todayPlan.tier.shortBadge.get(language)
    val todayPillText = when {
        todayPlan.completedToday -> LocalizedText(
            "✓ 今日 $total/$total",
            "✓ $total/$total Done",
            "✓ $total/$total 完了",
            "✓ $total/$total 완료",
            "✓ $total/$total Hoy",
            "✓ $total/$total Fait",
            "✓ 今日 $total/$total",
            "✓ $total/$total Xong",
            "✓ $total/$total Hoje"
        ).get(language)
        todayPlan.completedStepsToday > 0 -> LocalizedText(
            "▶ 继续 ${todayPlan.completedStepsToday}/$total",
            "▶ ${todayPlan.completedStepsToday}/$total",
            "▶ ${todayPlan.completedStepsToday}/$total",
            "▶ ${todayPlan.completedStepsToday}/$total",
            "▶ ${todayPlan.completedStepsToday}/$total",
            "▶ ${todayPlan.completedStepsToday}/$total",
            "▶ 繼續 ${todayPlan.completedStepsToday}/$total",
            "▶ ${todayPlan.completedStepsToday}/$total",
            "▶ ${todayPlan.completedStepsToday}/$total"
        ).get(language)
        else -> "★ $tierBadge · ${todayPlan.dayNumber}"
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

    val showTomorrowTeaser = todayPlan.completedToday &&
        tomorrowPlugin != null &&
        tomorrowPlugin.id != todayPlugin.id

    ToyFocusCard(
        modifier = modifier
            .width(if (compactStage) 382.dp else 436.dp)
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
                StorybookSymbolText(
                    text = todayPillText,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(end = 13.dp, top = 11.dp)
            ) {
                TodayChestRewardBadge(
                    rewardSticker = rewardSticker,
                    isStickerCollected = isStickerCollected,
                    completedToday = todayPlan.completedToday,
                    compactMode = showTomorrowTeaser,
                    chestWiggleDeg = chestWiggleDeg,
                    sparklePulse = chestSparklePulse,
                    language = language
                )

                if (showTomorrowTeaser) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier
                            .clip(RoundedCornerShape(18.dp))
                            .background(Color.White.copy(alpha = 0.94f))
                            .border(2.dp, StarGold, RoundedCornerShape(18.dp))
                            .padding(horizontal = 8.dp, vertical = 5.dp)
                    ) {
                        Text(
                            text = tomorrowHintLabel,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = TextWarmMuted
                        )
                        Box(
                            modifier = Modifier.size(24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            tomorrowPlugin.Icon(modifier = Modifier.fillMaxSize())
                        }
                    }
                }
            }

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
                        StorybookCheckGlyph(
                            tint = Color.White,
                            modifier = Modifier.size(8.dp)
                        )
                    }
                }
            }

            if (idx < stepPlugins.lastIndex) {
                StorybookSymbolText(
                    text = "▸",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (isHeroFocused) Color.White.copy(alpha = 0.85f) else TextWarmMuted
                )
            }
        }
    }
}

/**
 * 首页今日主卡右上角「百宝箱贴纸」视觉奖励胶囊：
 * - 未收集（`!isStickerCollected`）：迷你红金百宝箱 + 虚线金圈模切神秘贴纸剪影 + 闪烁金问号 `?`，零识字门槛激发通关开箱动力；
 * - 已收集（`isStickerCollected`）：14 瓣立体白边模切全彩贴纸徽章 + 主题色金边星芒 + `★`/`✓` 收集印章。
 */
@Composable
private fun TodayChestRewardBadge(
    rewardSticker: StickerId,
    isStickerCollected: Boolean,
    completedToday: Boolean,
    compactMode: Boolean,
    chestWiggleDeg: Float,
    sparklePulse: Float,
    language: AppLanguage,
    modifier: Modifier = Modifier
) {
    val themeAccent = remember(rewardSticker) { stickerThemeColor(rewardSticker) }

    if (!isStickerCollected) {
        val mysteryCaption = remember(language) {
            LocalizedText(
                zh = "神秘贴纸",
                en = "Mystery",
                ja = "ひみつ",
                ko = "신비 스티커",
                es = "Misterio",
                fr = "Mystère",
                zhTw = "神秘貼紙",
                vi = "Bí ẩn",
                pt = "Mistério"
            ).get(language)
        }
        val silhouetteTop = remember(themeAccent) { lerp(themeAccent, Color(0xFF4A3528), 0.72f) }
        val silhouetteBottom = Color(0xFF332219)

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            modifier = modifier
                .clip(RoundedCornerShape(24.dp))
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(Color(0xFFFFF8E3), Color(0xFFFFECB8))
                    )
                )
                .border(2.dp, StarGold, RoundedCornerShape(24.dp))
                .padding(start = 9.dp, end = 5.dp, top = 3.dp, bottom = 3.dp)
        ) {
            MiniTreasureChestGlyph(
                sparklePulse = sparklePulse,
                modifier = Modifier
                    .size(width = 24.dp, height = 22.dp)
                    .graphicsLayer { rotationZ = chestWiggleDeg }
            )

            if (!compactMode) {
                Text(
                    text = mysteryCaption,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFF8A5416),
                    maxLines = 1
                )
            }

            Box(
                modifier = Modifier.size(44.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawMiniScallopedStickerSeal(
                        fillColor = Color(0xFFF3E6CA),
                        ringColor = MiniChestGoldDeep.copy(alpha = 0.72f),
                        dashed = true
                    )
                }

                StickerSilhouetteArtwork(
                    sticker = rewardSticker,
                    topTint = silhouetteTop,
                    bottomTint = silhouetteBottom,
                    modifier = Modifier.size(31.dp)
                )

                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .size(16.dp)
                        .clip(CircleShape)
                        .background(StarGold)
                        .border(1.2.dp, Color.White, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "?",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )
                }
            }
        }
    } else {
        val collectedCaption = remember(language, compactMode) {
            if (compactMode) {
                LocalizedText(
                    zh = "★ 已收集",
                    en = "★ Won",
                    ja = "★ 獲得",
                    ko = "★ 획득",
                    es = "★ Logro",
                    fr = "★ Gagné",
                    zhTw = "★ 已收集",
                    vi = "★ Đã có",
                    pt = "★ Ganho"
                ).get(language)
            } else {
                LocalizedText(
                    zh = "★ 已获徽章",
                    en = "★ Collected",
                    ja = "★ ゲット済",
                    ko = "★ 배지 획득",
                    es = "★ Insignia",
                    fr = "★ Badge",
                    zhTw = "★ 已獲徽章",
                    vi = "★ Huy hiệu",
                    pt = "★ Insígnia"
                ).get(language)
            }
        }
        val badgeBorder = remember(themeAccent) { lerp(themeAccent, StarGold, 0.48f) }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            modifier = modifier
                .clip(RoundedCornerShape(24.dp))
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.97f),
                            lerp(themeAccent, Color.White, 0.84f)
                        )
                    )
                )
                .border(2.dp, badgeBorder, RoundedCornerShape(24.dp))
                .padding(start = 5.dp, end = 9.dp, top = 3.dp, bottom = 3.dp)
        ) {
            Box(
                modifier = Modifier.size(44.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawMiniScallopedStickerSeal(
                        fillColor = Color(0xFFFFFEFA),
                        ringColor = themeAccent.copy(alpha = 0.78f),
                        dashed = false
                    )
                    drawMiniFourPointSparkle(
                        center = Offset(size.width * 0.14f, size.height * 0.18f),
                        radius = 4.6f * sparklePulse,
                        color = StarGold
                    )
                }

                StickerRewardArtwork(
                    sticker = rewardSticker,
                    modifier = Modifier.size(31.dp)
                )

                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .size(16.dp)
                        .clip(CircleShape)
                        .background(if (completedToday) StageDoneGreen else StarGold)
                        .border(1.2.dp, Color.White, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    if (completedToday) {
                        StorybookCheckGlyph(
                            tint = Color.White,
                            modifier = Modifier.size(9.5.dp)
                        )
                    } else {
                        StorybookStarGlyph(
                            tint = Color.White,
                            modifier = Modifier.size(10.dp)
                        )
                    }
                }
            }

            StorybookSymbolText(
                text = collectedCaption,
                fontSize = 11.sp,
                fontWeight = FontWeight.ExtraBold,
                color = if (completedToday) StageDoneGreen else lerp(themeAccent, TextWarmDark, 0.45f),
                maxLines = 1
            )
        }
    }
}

/**
 * 利用离屏混合层（`CompositingStrategy.Offscreen` + `BlendMode.SrcIn`）将任意多色矢量贴纸插画
 * 实时渲染为边缘锐利、轮廓分明的纯剪影（如小兔长耳、蒸汽火车头、侦探放大镜、青蛙小木船）。
 */
@Composable
private fun StickerSilhouetteArtwork(
    sticker: StickerId,
    topTint: Color,
    bottomTint: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
            .drawWithContent {
                drawContent()
                drawRect(
                    brush = Brush.verticalGradient(colors = listOf(topTint, bottomTint)),
                    blendMode = BlendMode.SrcIn
                )
            },
        contentAlignment = Alignment.Center
    ) {
        StickerRewardArtwork(
            sticker = sticker,
            modifier = Modifier.fillMaxSize()
        )
    }
}

@Composable
private fun MiniTreasureChestGlyph(
    sparklePulse: Float,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // 宝箱下半部箱体
        val baseTop = h * 0.46f
        val baseH = h * 0.44f
        drawRoundRect(
            brush = Brush.verticalGradient(listOf(MiniChestCrimson, MiniChestCrimsonDark)),
            topLeft = Offset(w * 0.12f, baseTop),
            size = Size(w * 0.76f, baseH),
            cornerRadius = CornerRadius(5f, 5f)
        )
        drawRoundRect(
            color = MiniChestGold,
            topLeft = Offset(w * 0.12f, baseTop),
            size = Size(w * 0.76f, baseH),
            cornerRadius = CornerRadius(5f, 5f),
            style = Stroke(width = 2.2f)
        )
        listOf(w * 0.30f, w * 0.63f).forEach { sx ->
            drawRect(
                color = MiniChestGold,
                topLeft = Offset(sx, baseTop),
                size = Size(w * 0.07f, baseH)
            )
        }

        // 拱形宝箱上盖
        val lidTop = h * 0.16f
        val lidH = h * 0.32f
        drawRoundRect(
            brush = Brush.verticalGradient(listOf(Color(0xFFEF646E), MiniChestCrimson)),
            topLeft = Offset(w * 0.09f, lidTop),
            size = Size(w * 0.82f, lidH),
            cornerRadius = CornerRadius(8f, 8f)
        )
        drawRoundRect(
            color = MiniChestGold,
            topLeft = Offset(w * 0.09f, lidTop),
            size = Size(w * 0.82f, lidH),
            cornerRadius = CornerRadius(8f, 8f),
            style = Stroke(width = 2.2f)
        )

        // 中央小金锁
        drawRoundRect(
            color = Color(0xFFFFE169),
            topLeft = Offset(w * 0.40f, h * 0.39f),
            size = Size(w * 0.20f, h * 0.22f),
            cornerRadius = CornerRadius(3.5f, 3.5f)
        )
        drawCircle(
            color = MiniChestGoldDeep,
            radius = w * 0.04f,
            center = Offset(w * 0.50f, h * 0.50f)
        )

        drawMiniFourPointSparkle(
            center = Offset(w * 0.88f, h * 0.16f),
            radius = 3.8f * sparklePulse,
            color = StarGold
        )
    }
}

private fun DrawScope.drawMiniScallopedStickerSeal(
    fillColor: Color,
    ringColor: Color,
    dashed: Boolean
) {
    val cx = size.width * 0.5f
    val cy = size.height * 0.5f
    val baseR = size.minDimension * 0.395f
    val lobeR = size.minDimension * 0.095f
    val count = 14

    drawCircle(
        color = Color(0xFF3A2A1E).copy(alpha = 0.12f),
        radius = baseR + lobeR * 0.48f,
        center = Offset(cx, cy + 2f)
    )
    drawCircle(color = fillColor, radius = baseR + lobeR * 0.34f, center = Offset(cx, cy))
    for (i in 0 until count) {
        val a = (i * 360.0 / count) * PI / 180.0
        val lx = cx + (baseR * cos(a)).toFloat()
        val ly = cy + (baseR * sin(a)).toFloat()
        drawCircle(color = fillColor, radius = lobeR, center = Offset(lx, ly))
    }
    drawCircle(
        color = ringColor,
        radius = baseR * 0.88f,
        center = Offset(cx, cy),
        style = Stroke(
            width = if (dashed) 1.7f else 2.2f,
            pathEffect = if (dashed) PathEffect.dashPathEffect(floatArrayOf(5f, 4f), 0f) else null
        )
    )
}

private fun DrawScope.drawMiniFourPointSparkle(
    center: Offset,
    radius: Float,
    color: Color
) {
    val waist = radius * 0.28f
    val path = Path().apply {
        moveTo(center.x, center.y - radius)
        lineTo(center.x + waist, center.y - waist)
        lineTo(center.x + radius, center.y)
        lineTo(center.x + waist, center.y + waist)
        lineTo(center.x, center.y + radius)
        lineTo(center.x - waist, center.y + waist)
        lineTo(center.x - radius, center.y)
        lineTo(center.x - waist, center.y - waist)
        close()
    }
    drawPath(path, color = color)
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
    totalIslandCount: Int = categories.size,
    pageIndex: Int = 0,
    totalPages: Int = 1,
    onNavigatePage: (nextPage: Int, desiredRow: Int, landOnRightmostCol: Boolean) -> Unit = { _, _, _ -> },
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

    val isPaged = totalPages > 1
    val rowsPerCol = if (totalIslandCount >= 7) 3 else 2
    val threeRowCompact = rowsPerCol == 3
    val columns = categories.chunked(rowsPerCol)
    val childAge = progress.activeProfile.age
    val compactColumns = totalIslandCount >= 5
    val pagerFocus = remember(pageIndex, totalPages) { FocusRequester() }

    Column(
        modifier = if (isPaged) {
            Modifier
                .width(466.dp)
                .height(312.dp)
                .pointerInput(pageIndex, totalPages) {
                    var dragSum = 0f
                    var flipped = false
                    val threshold = 42.dp.toPx()
                    detectHorizontalDragGestures(
                        onDragStart = {
                            dragSum = 0f
                            flipped = false
                        },
                        onHorizontalDrag = { change, dragAmount ->
                            dragSum += dragAmount
                            if (!flipped && dragSum <= -threshold && pageIndex + 1 < totalPages) {
                                flipped = true
                                change.consume()
                                onNavigatePage(pageIndex + 1, 0, false)
                            } else if (!flipped && dragSum >= threshold && pageIndex > 0) {
                                flipped = true
                                change.consume()
                                onNavigatePage(pageIndex - 1, 0, true)
                            }
                        }
                    )
                }
        } else {
            Modifier
        },
        horizontalAlignment = if (isPaged) Alignment.Start else Alignment.CenterHorizontally,
        verticalArrangement = if (isPaged) Arrangement.SpaceBetween else Arrangement.Center
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(if (compactColumns) 11.dp else 16.dp),
            verticalAlignment = if (isPaged) Alignment.Top else Alignment.CenterVertically
        ) {
            columns.forEachIndexed { colIdx, colItems ->
                Column(
                    verticalArrangement = Arrangement.spacedBy(
                        when {
                            isPaged -> 7.dp
                            threeRowCompact -> 9.dp
                            else -> 16.dp
                        }
                    ),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    colItems.forEachIndexed { rowIdx, category ->
                        val flatIdx = colIdx * rowsPerCol + rowIdx
                        val catPlugins = GamePluginRegistry.getCuratedHubPlugins(
                            categoryId = category.id,
                            childAge = childAge,
                            language = language
                        )
                        val doneCount = catPlugins.count {
                            DailyCurriculum.isPluginMasteredInSet(it.id, progress.completedPlugins)
                        }
                        val totalCount = catPlugins.size
                        val isAllDone = totalCount > 0 && doneCount >= totalCount
                        val canFlipPrevPage = isPaged && colIdx == 0 && pageIndex > 0
                        val canFlipNextPage = isPaged && colIdx == columns.lastIndex && pageIndex + 1 < totalPages

                        CompactIslandTile(
                            category = category,
                            language = language,
                            doneCount = doneCount,
                            totalCount = totalCount,
                            isAllDone = isAllDone,
                            compactTile = compactColumns,
                            threeRowCompact = threeRowCompact,
                            pagedCompact = isPaged,
                            modifier = Modifier
                                .focusRequester(islandFocuses[flatIdx])
                                .focusProperties {
                                    if (canFlipPrevPage) {
                                        left = islandFocuses[flatIdx]
                                    } else if (colIdx == 0 && leftTargetFocus != null) {
                                        left = leftTargetFocus
                                    } else if (colIdx > 0) {
                                        val prevIdx = ((colIdx - 1) * rowsPerCol + rowIdx).coerceAtMost(categories.lastIndex)
                                        if (prevIdx in islandFocuses.indices) {
                                            left = islandFocuses[prevIdx]
                                        }
                                    }
                                    if (canFlipNextPage) {
                                        right = islandFocuses[flatIdx]
                                    } else if (colIdx + 1 < columns.size) {
                                        val nextIdx = ((colIdx + 1) * rowsPerCol + rowIdx).coerceAtMost(categories.lastIndex)
                                        if (nextIdx in islandFocuses.indices) {
                                            right = islandFocuses[nextIdx]
                                        }
                                    }
                                    if (rowIdx == 0) {
                                        up = if (colIdx < columns.lastIndex) topLeftHeaderFocus else topRightHeaderFocus
                                    } else {
                                        up = islandFocuses[colIdx * rowsPerCol + rowIdx - 1]
                                    }
                                    if (rowIdx + 1 < colItems.size) {
                                        down = islandFocuses[colIdx * rowsPerCol + rowIdx + 1]
                                    } else if (isPaged) {
                                        down = pagerFocus
                                    }
                                }
                                .onPreviewKeyEvent { ev ->
                                    if (ev.type == KeyEventType.KeyDown) {
                                        when {
                                            ev.key == Key.DirectionRight && canFlipNextPage -> {
                                                onNavigatePage(pageIndex + 1, rowIdx, false)
                                                true
                                            }
                                            ev.key == Key.DirectionLeft && canFlipPrevPage -> {
                                                onNavigatePage(pageIndex - 1, rowIdx, true)
                                                true
                                            }
                                            else -> false
                                        }
                                    } else {
                                        false
                                    }
                                },
                            onFocused = {
                                audioManager.playFocusTick()
                                val islandVoiceKey = category.voiceRawKey
                                    ?: category.voiceCue?.rawKey
                                    ?: "island_${category.id.lowercase()}"
                                audioManager.speakByKey(category.voicePrompt.get(language), islandVoiceKey)
                            },
                            onSelected = { onSelectCategory(category) }
                        )
                    }
                }
            }
        }

        if (isPaged) {
            val pagerLabel = LocalizedText(
                "◀ 岛屿 ${pageIndex + 1}/$totalPages ▶",
                "◀ Islands ${pageIndex + 1}/$totalPages ▶",
                "◀ しま ${pageIndex + 1}/$totalPages ▶",
                "◀ 섬 ${pageIndex + 1}/$totalPages ▶"
            ).get(language)
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                ToyFocusCard(
                    modifier = Modifier
                        .focusRequester(pagerFocus)
                        .focusProperties {
                            up = islandFocuses[categories.lastIndex]
                            if (pageIndex == 0 && leftTargetFocus != null) {
                                left = leftTargetFocus
                            } else {
                                left = pagerFocus
                            }
                            right = pagerFocus
                        }
                        .onPreviewKeyEvent { ev ->
                            if (ev.type == KeyEventType.KeyDown) {
                                when {
                                    ev.key == Key.DirectionRight && pageIndex + 1 < totalPages -> {
                                        onNavigatePage(pageIndex + 1, 0, false)
                                        true
                                    }
                                    ev.key == Key.DirectionLeft && pageIndex > 0 -> {
                                        onNavigatePage(pageIndex - 1, 0, true)
                                        true
                                    }
                                    else -> false
                                }
                            } else {
                                false
                            }
                        }
                        .height(30.dp),
                    baseColor = CreamCard,
                    depthColor = IslandHomeMain.copy(alpha = 0.45f),
                    cornerRadius = 15.dp,
                    focusedScale = 1.05f,
                    onFocused = { audioManager.playFocusTick() },
                    onSelected = {
                        val next = (pageIndex + 1) % totalPages
                        onNavigatePage(next, 0, false)
                    }
                ) { isPagerFocused ->
                    Row(
                        modifier = Modifier
                            .fillMaxHeight()
                            .padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        StorybookSymbolText(
                            text = pagerLabel,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (isPagerFocused) IslandHomeMain else TextWarmDark
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            for (p in 0 until totalPages) {
                                Box(
                                    modifier = Modifier
                                        .size(if (p == pageIndex) 8.dp else 6.dp)
                                        .clip(CircleShape)
                                        .background(if (p == pageIndex) IslandHomeMain else CreamBorder)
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
private fun CompactIslandTile(
    category: GameCategory,
    language: AppLanguage,
    doneCount: Int,
    totalCount: Int,
    isAllDone: Boolean,
    compactTile: Boolean = false,
    threeRowCompact: Boolean = false,
    pagedCompact: Boolean = false,
    modifier: Modifier = Modifier,
    onFocused: () -> Unit,
    onSelected: () -> Unit
) {
    val tileRadius = if (threeRowCompact) 22.dp else 28.dp
    val tileHeight = when {
        pagedCompact -> 88.dp
        threeRowCompact -> 98.dp
        else -> 148.dp
    }
    ToyFocusCard(
        modifier = modifier
            .width(if (compactTile) 148.dp else 190.dp)
            .height(tileHeight),
        baseColor = CreamCard,
        depthColor = category.depthColor.copy(alpha = 0.52f),
        cornerRadius = tileRadius,
        focusedScale = 1.07f,
        onFocused = onFocused,
        onSelected = onSelected
    ) { isFocused ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(tileRadius))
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
                    .padding(horizontal = if (threeRowCompact) 8.dp else 10.dp, vertical = if (threeRowCompact) 3.dp else 6.dp)
            ) {
                FloatingJoyBox(
                    active = isFocused,
                    modifier = Modifier
                        .align(Alignment.Center)
                        .size(if (threeRowCompact) 50.dp else 76.dp)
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
                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (isAllDone) StarGold else Color.White.copy(alpha = 0.90f))
                            .border(
                                width = 1.dp,
                                color = if (isAllDone) Color.White else category.accentColor.copy(alpha = 0.35f),
                                shape = RoundedCornerShape(10.dp)
                            )
                            .padding(horizontal = if (threeRowCompact) 5.dp else 7.dp, vertical = if (threeRowCompact) 1.dp else 2.dp)
                    ) {
                        StorybookSymbolText(
                            text = if (isAllDone) "★" else "★ $doneCount/$totalCount",
                            fontSize = if (threeRowCompact) 10.sp else 11.sp,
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
                    .padding(horizontal = 8.dp, vertical = if (threeRowCompact) 4.dp else 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = category.title.get(language),
                    fontSize = if (threeRowCompact) 15.sp else 17.sp,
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
    onDismiss: () -> Unit = {},
    onSelectLanguage: (AppLanguage) -> Unit
) {
    val activeFocus = remember { FocusRequester() }
    val backdropInteraction = remember { MutableInteractionSource() }
    val cardInteraction = remember { MutableInteractionSource() }
    LaunchedEffect(Unit) {
        delay(80L)
        runCatching { activeFocus.requestFocus() }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.28f))
            .clickable(interactionSource = backdropInteraction, indication = null, onClick = onDismiss)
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
                .clickable(interactionSource = cardInteraction, indication = null) { }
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
                                StorybookCheckGlyph(
                                    tint = IslandHomeMain,
                                    modifier = Modifier.size(18.dp)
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
    val backdropInteraction = remember { MutableInteractionSource() }
    val cardInteraction = remember { MutableInteractionSource() }
    LaunchedEffect(Unit) {
        delay(80L)
        runCatching { continueFocus.requestFocus() }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.45f))
            .clickable(interactionSource = backdropInteraction, indication = null, onClick = onContinue),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(34.dp),
            color = CreamCard,
            modifier = Modifier
                .width(480.dp)
                .clickable(interactionSource = cardInteraction, indication = null) { }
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
