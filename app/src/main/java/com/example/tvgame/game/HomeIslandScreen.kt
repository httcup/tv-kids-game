package com.example.tvgame.game

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.lazy.LazyRow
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.tvgame.audio.KidsAudioManager
import com.example.tvgame.audio.VoiceCue
import com.example.tvgame.audio.tts.TtsVoicePackDownloader
import com.example.tvgame.data.KidsProgress
import com.example.tvgame.data.StickerId
import com.example.tvgame.i18n.AppLanguage
import com.example.tvgame.i18n.AppStringsProvider
import com.example.tvgame.i18n.LocalizedText
import com.example.tvgame.plugin.GameCategory
import com.example.tvgame.plugin.GamePluginRegistry
import com.example.tvgame.plugin.formatAgeBadgeWithHint
import com.example.tvgame.plugin.ageMismatchContentAlpha
import com.example.tvgame.plugin.formatAgeRange
import com.example.tvgame.ui.components.FloatingJoyBox
import com.example.tvgame.ui.components.LittleBearAvatar
import com.example.tvgame.ui.components.RemoteGuideBar
import com.example.tvgame.ui.components.StorybookTvScaffold
import com.example.tvgame.ui.components.ToyActionButton
import com.example.tvgame.ui.components.ToyFocusCard
import com.example.tvgame.ui.theme.CreamBorder
import com.example.tvgame.ui.theme.CreamCard
import com.example.tvgame.ui.theme.FocusRingGold
import com.example.tvgame.ui.theme.IslandColorMain
import com.example.tvgame.ui.theme.IslandHomeMain
import com.example.tvgame.ui.theme.StarGold
import com.example.tvgame.ui.theme.TextWarmDark
import com.example.tvgame.ui.theme.TextWarmMuted
import kotlinx.coroutines.delay

@Composable
fun HomeIslandScreen(
    categories: List<GameCategory>,
    progress: KidsProgress,
    audioManager: KidsAudioManager,
    onStartTodayLesson: (String) -> Unit = {},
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
    val firstFocus = remember { FocusRequester() }
    val langButtonFocus = remember { FocusRequester() }
    var showExitDialog by remember { mutableStateOf(false) }
    var showLanguageDropdown by remember { mutableStateOf(false) }
    var voicePackOverlay by remember { mutableStateOf<VoicePackOverlayState>(VoicePackOverlayState.Hidden) }

    var restoreFocusToLang by remember { mutableStateOf(false) }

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
        delay(350L)
        audioManager.speak(strings.homeWelcomeVoice, VoiceCue.HOME_WELCOME)
        delay(120L)
        if (!showLanguageDropdown && !showExitDialog && voicePackOverlay is VoicePackOverlayState.Hidden) {
            runCatching { firstFocus.requestFocus() }
        }
    }

    LaunchedEffect(showLanguageDropdown, showExitDialog) {
        if (!showLanguageDropdown && !showExitDialog && voicePackOverlay is VoicePackOverlayState.Hidden) {
            delay(80L)
            if (restoreFocusToLang) {
                restoreFocusToLang = false
                runCatching { langButtonFocus.requestFocus() }
            } else {
                runCatching { firstFocus.requestFocus() }
            }
        }
    }

    StorybookTvScaffold {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // 顶部 Header：左侧宝宝档案 + 右侧「星星与贴纸合并胶囊（贴纸家园唯一入口）」+ 语言下拉按钮
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                ToyFocusCard(
                    modifier = Modifier
                        .width(248.dp)
                        .height(66.dp),
                    baseColor = CreamCard,
                    depthColor = CreamBorder,
                    cornerRadius = 30.dp,
                    focusedScale = 1.06f,
                    onFocused = {
                        audioManager.playFocusTick()
                        audioManager.speak(
                            LocalizedText("切换或添加宝宝档案", "Switch or add child profile").get(lang)
                        )
                    },
                    onSelected = onOpenProfilePicker
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ProfileAvatarArt(progress.activeProfile.avatar, modifier = Modifier.size(44.dp))
                        Column {
                            Text(
                                text = progress.activeProfile.name,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = TextWarmDark
                            )
                            Text(
                                text = "${formatAgeRange(progress.activeProfile.age..progress.activeProfile.age, lang)} · " +
                                    LocalizedText("切换", "Switch").get(lang),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = IslandHomeMain
                            )
                        }
                    }
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // 合并的星星 + 贴纸可交互胶囊：唯一进入「贴纸家园」的入口
                    ToyFocusCard(
                        modifier = Modifier
                            .width(336.dp)
                            .height(64.dp),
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
                                .padding(horizontal = 16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .clip(CircleShape)
                                        .background(StarGold),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(text = "★", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                }
                                Text(
                                    text = strings.starsUnit(progress.totalStars),
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = TextWarmDark
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .width(1.5.dp)
                                    .height(22.dp)
                                    .background(CreamBorder)
                            )

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .clip(CircleShape)
                                        .background(IslandHomeMain),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(text = "♥", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                }
                                Text(
                                    text = "${strings.stickersUnit(progress.unlockedStickers.size, StickerId.entries.size)} ▸",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (isFocused) IslandHomeMain else TextWarmDark
                                )
                            }
                        }
                    }

                    // 语言下拉按钮
                    ToyFocusCard(
                        modifier = Modifier
                            .focusRequester(langButtonFocus)
                            .width(136.dp)
                            .height(64.dp),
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
                                fontSize = 17.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = TextWarmDark
                            )
                        }
                    }
                }
            }

            val todayPlan = remember(progress.completedPlugins, progress.lastDailyDate, progress.lastDailyPluginId) {
                progress.todayLessonPlan()
            }
            val todayPlugin = remember(todayPlan.todayPluginId) {
                GamePluginRegistry.getPlugin(todayPlan.todayPluginId)
            }
            val tomorrowPlugin = remember(todayPlan.tomorrowPluginId) {
                GamePluginRegistry.getPlugin(todayPlan.tomorrowPluginId)
            }

            // Home leads with today's lesson. Islands stay for review of lessons already reached.
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 36.dp, vertical = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(24.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (todayPlugin != null) {
                    item(key = "daily_lesson_hero") {
                        val todayBadge = if (todayPlan.completedToday) {
                            LocalizedText("✓ 今日已学", "✓ Done Today", "✓ きょう完了", "✓ 오늘 완료", "✓ Hecho hoy", "✓ Fait", "✓ 今日已學", "✓ Đã học", "✓ Feito hoje").get(lang)
                        } else {
                            LocalizedText("第 ${todayPlan.dayNumber} 课", "Lesson ${todayPlan.dayNumber}", "${todayPlan.dayNumber}かめ", "${todayPlan.dayNumber}번째", "Lección ${todayPlan.dayNumber}", "Leçon ${todayPlan.dayNumber}", "第 ${todayPlan.dayNumber} 課", "Bài ${todayPlan.dayNumber}", "Lição ${todayPlan.dayNumber}").get(lang)
                        }
                        val todaySub = if (todayPlan.completedToday && tomorrowPlugin != null) {
                            LocalizedText(
                                "明天：${tomorrowPlugin.title.get(lang)}",
                                "Tomorrow: ${tomorrowPlugin.title.get(lang)}",
                                "あした：${tomorrowPlugin.title.get(lang)}",
                                "내일: ${tomorrowPlugin.title.get(lang)}",
                                "Mañana: ${tomorrowPlugin.title.get(lang)}",
                                "Demain : ${tomorrowPlugin.title.get(lang)}",
                                "明天：${tomorrowPlugin.title.get(lang)}",
                                "Ngày mai: ${tomorrowPlugin.title.get(lang)}",
                                "Amanhã: ${tomorrowPlugin.title.get(lang)}"
                            ).get(lang)
                        } else {
                            todayPlugin.subtitle.get(lang)
                        }
                        val todayVoice = LocalizedText(
                            "今天第 ${todayPlan.dayNumber} 课：${todayPlugin.title.get(lang)}。",
                            "Today is lesson ${todayPlan.dayNumber}: ${todayPlugin.title.get(lang)}.",
                            "きょうは ${todayPlan.dayNumber}かめ。${todayPlugin.title.get(lang)}。",
                            "오늘은 ${todayPlan.dayNumber}번째 수업: ${todayPlugin.title.get(lang)}.",
                            "Hoy, lección ${todayPlan.dayNumber}: ${todayPlugin.title.get(lang)}.",
                            "Aujourd'hui, leçon ${todayPlan.dayNumber} : ${todayPlugin.title.get(lang)}.",
                            "今天第 ${todayPlan.dayNumber} 課：${todayPlugin.title.get(lang)}。",
                            "Hôm nay bài ${todayPlan.dayNumber}: ${todayPlugin.title.get(lang)}.",
                            "Hoje, lição ${todayPlan.dayNumber}: ${todayPlugin.title.get(lang)}."
                        ).get(lang)
                        IslandPosterCard(
                            title = todayPlugin.title.get(lang),
                            subtitle = todaySub,
                            ageBadge = todayBadge,
                            ageRange = null,
                            childAge = progress.activeProfile.age,
                            accentColor = Color(0xFFFF8C42),
                            depthColor = FocusRingGold,
                            isCompleted = todayPlan.completedToday,
                            modifier = Modifier.focusRequester(firstFocus),
                            onFocused = {
                                audioManager.playFocusTick()
                                audioManager.speak(todayVoice)
                            },
                            onSelected = { onStartTodayLesson(todayPlugin.id) },
                            illustration = {
                                todayPlugin.Icon(modifier = Modifier.size(102.dp))
                            }
                        )
                    }
                }

                itemsIndexed(categories, key = { _, c -> c.id }) { idx, category ->
                    val childAge = progress.activeProfile.age
                    val catPlugins = GamePluginRegistry.getPluginsByCategory(category.id, language = lang)
                    val ageRange = GamePluginRegistry.getCategoryAgeRange(category.id, language = lang)
                    val ageBadge = ageRange?.let { formatAgeBadgeWithHint(childAge, it, lang) }
                    val isCompleted = catPlugins.isNotEmpty() && catPlugins.all {
                        it.id in progress.completedPlugins
                    }
                    IslandPosterCard(
                        title = category.title.get(lang),
                        subtitle = category.subtitle.get(lang),
                        ageBadge = ageBadge,
                        ageRange = ageRange,
                        childAge = childAge,
                        accentColor = category.accentColor,
                        depthColor = category.depthColor,
                        isCompleted = isCompleted,
                        modifier = if (todayPlugin == null && idx == 0) Modifier.focusRequester(firstFocus) else Modifier,
                        onFocused = {
                            audioManager.playFocusTick()
                            audioManager.speak(category.voicePrompt.get(lang), category.voiceCue)
                        },
                        onSelected = { onSelectCategory(category) },
                        illustration = category.icon
                    )
                }
            }

            RemoteGuideBar(hints = strings.guideHome)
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
private fun IslandPosterCard(
    title: String,
    subtitle: String,
    ageBadge: String?,
    ageRange: IntRange?,
    childAge: Int,
    accentColor: Color,
    depthColor: Color,
    isCompleted: Boolean,
    modifier: Modifier = Modifier,
    onFocused: () -> Unit,
    onSelected: () -> Unit,
    illustration: @Composable () -> Unit
) {
    ToyFocusCard(
        modifier = modifier
            .width(214.dp)
            .height(276.dp),
        baseColor = CreamCard,
        depthColor = depthColor.copy(alpha = 0.48f),
        cornerRadius = 34.dp,
        focusedScale = 1.09f,
        onFocused = onFocused,
        onSelected = onSelected
    ) { isFocused ->
        val contentAlpha = ageRange?.let { ageMismatchContentAlpha(childAge, it, isFocused) } ?: 1f
        Column(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer { alpha = contentAlpha }
                .clip(RoundedCornerShape(34.dp))
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            accentColor.copy(alpha = if (isFocused) 0.22f else 0.13f),
                            CreamCard
                        )
                    )
                )
        ) {
            // 上半部：严格同心居中的角色舞台（彻底消除动效错位）
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp)
            ) {
                FloatingJoyBox(
                    active = isFocused,
                    modifier = Modifier
                        .align(Alignment.Center)
                        .size(112.dp)
                        .clip(RoundedCornerShape(26.dp))
                ) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier.fillMaxSize(0.9f),
                            contentAlignment = Alignment.Center
                        ) {
                            illustration()
                        }
                    }
                }

                if (ageBadge != null) {
                    Text(
                        text = ageBadge,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = TextWarmDark,
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color.White.copy(alpha = 0.92f))
                            .border(1.dp, accentColor.copy(alpha = 0.35f), RoundedCornerShape(10.dp))
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }

                if (isCompleted) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .size(26.dp)
                            .clip(CircleShape)
                            .background(StarGold)
                            .border(2.dp, Color.White, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = "★", fontSize = 14.sp, color = Color.White)
                    }
                }
            }

            // 下半部：干净利落的标题底栏
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .fillMaxWidth()
                    .background(if (isFocused) accentColor else Color.White.copy(alpha = 0.86f))
                    .padding(horizontal = 12.dp, vertical = 12.dp)
            ) {
                Text(
                    text = title,
                    fontSize = 21.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (isFocused) Color.White else TextWarmDark
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (isFocused) Color.White.copy(alpha = 0.92f) else TextWarmMuted
                )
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
