package com.example.tvgame.game

import com.example.tvgame.ui.components.StorybookSymbolText
import com.example.tvgame.ui.components.StorybookStarGlyph
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.tvgame.audio.KidsAudioManager
import com.example.tvgame.audio.VoiceCue
import com.example.tvgame.data.DailyCurriculum
import com.example.tvgame.data.KidsProgress
import com.example.tvgame.i18n.AppLanguage
import com.example.tvgame.i18n.AppStringsProvider
import com.example.tvgame.i18n.LocalizedText
import com.example.tvgame.plugin.GameCategory
import com.example.tvgame.plugin.MiniGamePlugin
import com.example.tvgame.plugin.formatAgeBadgeWithHint
import com.example.tvgame.plugin.formatLanguageUnsupportedHint
import com.example.tvgame.plugin.hubCardContentAlpha
import com.example.tvgame.plugin.isChildAgeInRange
import com.example.tvgame.ui.components.FloatingJoyBox
import com.example.tvgame.ui.components.KidsLevelTopBar
import com.example.tvgame.ui.components.MascotPromptBubble
import com.example.tvgame.ui.components.RemoteGuideBar
import com.example.tvgame.ui.components.RotatingSunburst
import com.example.tvgame.ui.components.StorybookTvScaffold
import com.example.tvgame.ui.components.ToyFocusCard
import com.example.tvgame.ui.theme.CreamCard
import com.example.tvgame.ui.theme.FocusRingGold
import com.example.tvgame.ui.theme.StarGold
import com.example.tvgame.ui.theme.TextWarmDark
import com.example.tvgame.ui.theme.TextWarmMuted
import kotlinx.coroutines.delay

@Composable
fun CategoryHubScreen(
    category: GameCategory,
    plugins: List<MiniGamePlugin>,
    allPlugins: List<MiniGamePlugin> = plugins,
    progress: KidsProgress,
    audioManager: KidsAudioManager,
    onSelectPlugin: (MiniGamePlugin) -> Unit,
    onBackToHome: () -> Unit
) {
    val lang = progress.language
    val childAge = progress.activeProfile.age
    val strings = AppStringsProvider.get(lang)
    var showAllLevels by remember(category.id, childAge) { mutableStateOf(false) }
    val hasExtraCrossAgeLevels = allPlugins.size > plugins.size && plugins.isNotEmpty()
    val visiblePlugins = if (showAllLevels || plugins.isEmpty()) allPlugins else plugins

    val todayPlan = remember(
        progress.completedPlugins,
        progress.lastDailyDate,
        progress.lastDailyPluginId,
        progress.lastDailyStepsDone,
        childAge
    ) {
        progress.todayLessonPlan()
    }
    val todayEquivalents = remember(todayPlan.todayPluginId) {
        DailyCurriculum.equivalentPluginIds(todayPlan.todayPluginId)
    }
    val initialFocusIdx = remember(visiblePlugins, todayEquivalents) {
        visiblePlugins.indexOfFirst { it.id in todayEquivalents }.takeIf { it >= 0 } ?: 0
    }
    val listState = rememberLazyListState(initialFirstVisibleItemIndex = initialFocusIdx)
    val targetFocus = remember(category.id, showAllLevels, initialFocusIdx) { FocusRequester() }
    val filterPillFocus = remember(category.id) { FocusRequester() }
    var pendingLesson by remember { mutableStateOf<MiniGamePlugin?>(null) }
    var suppressInitialFocusVoice by remember(category.id, lang) { mutableStateOf(true) }

    BackHandler {
        if (pendingLesson != null) {
            pendingLesson = null
        } else {
            audioManager.speakByKey(strings.backToHomeVoice, "back_to_home")
            onBackToHome()
        }
    }

    val welcomeCue = remember(category.id) {
        when (category.id) {
            "color" -> VoiceCue.COLOR_HUB_WELCOME
            "number" -> VoiceCue.NUMBER_HUB_WELCOME
            "logic" -> VoiceCue.LOGIC_HUB_WELCOME
            "music" -> VoiceCue.MUSIC_HUB_WELCOME
            "animal" -> VoiceCue.ANIMAL_HUB_WELCOME
            "vehicle" -> VoiceCue.VEHICLE_HUB_WELCOME
            "dino" -> VoiceCue.DINO_HUB_WELCOME
            "garden" -> VoiceCue.GARDEN_HUB_WELCOME
            "weather" -> VoiceCue.WEATHER_HUB_WELCOME
            else -> category.voiceCue
        }
    }

    LaunchedEffect(category.id, lang) {
        suppressInitialFocusVoice = true
        val welcomeText = category.hubWelcomeVoice?.get(lang)
            ?: strings.categoryPickPrompt(category.title.get(lang))
        val welcomeRawKey = category.hubWelcomeRawKey
            ?: welcomeCue?.rawKey
            ?: "${category.id.lowercase()}_hub_welcome"
        audioManager.speakByKey(welcomeText, welcomeRawKey)
        delay(120L)
        runCatching { listState.scrollToItem(initialFocusIdx) }
        runCatching { targetFocus.requestFocus() }
    }

    LaunchedEffect(showAllLevels) {
        delay(90L)
        runCatching { listState.scrollToItem(initialFocusIdx) }
    }

    val completedCount = visiblePlugins.count {
        DailyCurriculum.isPluginMasteredInSet(it.id, progress.completedPlugins)
    }
    val todayPluginHere = visiblePlugins.firstOrNull { it.id in todayEquivalents }
    val tierShort = remember(childAge, lang) {
        DailyCurriculum.tierForAge(childAge).shortBadge.get(lang)
    }
    val bubbleTitle = if (todayPluginHere != null) {
        LocalizedText(
            "今日适龄剧场：${todayPluginHere.title.get(lang)}",
            "Today's Stage: ${todayPluginHere.title.get(lang)}",
            "きょう：${todayPluginHere.title.get(lang)}",
            "오늘: ${todayPluginHere.title.get(lang)}",
            "Hoy: ${todayPluginHere.title.get(lang)}",
            "Aujourd'hui : ${todayPluginHere.title.get(lang)}",
            "今日適齡劇場：${todayPluginHere.title.get(lang)}",
            "Hôm nay: ${todayPluginHere.title.get(lang)}",
            "Hoje: ${todayPluginHere.title.get(lang)}"
        ).get(lang)
    } else if (!showAllLevels && hasExtraCrossAgeLevels) {
        LocalizedText(
            "${category.title.get(lang)} · ${tierShort}班精选剧场",
            "${category.title.get(lang)} · $tierShort Stage Picks",
            "${category.title.get(lang)} · ${tierShort}おすすめ",
            "${category.title.get(lang)} · $tierShort 추천"
        ).get(lang)
    } else {
        category.title.get(lang)
    }

    val filterToggleCenter: (@Composable () -> Unit)? = if (hasExtraCrossAgeLevels) {
        {
            val pillLabel = if (!showAllLevels) {
                LocalizedText(
                    "🌱 ${tierShort}精选 (${plugins.size})  ⇄  全部 (${allPlugins.size})",
                    "🌱 $tierShort Picks (${plugins.size})  ⇄  All (${allPlugins.size})",
                    "🌱 ${tierShort}おすすめ (${plugins.size})  ⇄  すべて (${allPlugins.size})",
                    "🌱 $tierShort 추천 (${plugins.size})  ⇄  전체 (${allPlugins.size})"
                ).get(lang)
            } else {
                LocalizedText(
                    "📚 全部关卡 (${allPlugins.size})  ⇄  回${tierShort}精选 (${plugins.size})",
                    "📚 All Levels (${allPlugins.size})  ⇄  $tierShort Picks (${plugins.size})",
                    "📚 すべて (${allPlugins.size})  ⇄  ${tierShort}おすすめ (${plugins.size})",
                    "📚 전체 (${allPlugins.size})  ⇄  $tierShort 추천 (${plugins.size})"
                ).get(lang)
            }

            ToyFocusCard(
                modifier = Modifier
                    .focusRequester(filterPillFocus)
                    .focusProperties { down = targetFocus }
                    .height(44.dp),
                baseColor = if (showAllLevels) category.accentColor else CreamCard,
                depthColor = category.depthColor.copy(alpha = 0.50f),
                cornerRadius = 22.dp,
                focusedScale = 1.06f,
                onFocused = {
                    audioManager.playFocusTick()
                    if (!showAllLevels) {
                        audioManager.speakByKey(
                            LocalizedText("按确认键展开全部年龄段关卡", "Press O K to show all age levels").get(lang),
                            "hub_filter_show_all"
                        )
                    } else {
                        audioManager.speakByKey(
                            LocalizedText("按确认键只看当前年龄段精选课程", "Press O K to show age matched picks").get(lang),
                            "hub_filter_age_fit"
                        )
                    }
                },
                onSelected = {
                    audioManager.playSuccessChime()
                    showAllLevels = !showAllLevels
                }
            ) { isPillFocused ->
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .padding(horizontal = 16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    StorybookSymbolText(
                        text = pillLabel,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (showAllLevels || isPillFocused && showAllLevels) Color.White else TextWarmDark,
                        maxLines = 1
                    )
                }
            }
        }
    } else {
        null
    }

    StorybookTvScaffold {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            KidsLevelTopBar(
                islandTitle = category.title.get(lang),
                accentColor = category.accentColor,
                earnedStars = completedCount,
                totalStars = visiblePlugins.size.coerceAtLeast(1),
                centerContent = filterToggleCenter
            )

            MascotPromptBubble(
                title = bubbleTitle,
                subtitle = null,
                accentColor = category.accentColor
            )

            LazyRow(
                state = listState,
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 42.dp, vertical = 22.dp),
                horizontalArrangement = Arrangement.spacedBy(26.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically
            ) {
                itemsIndexed(visiblePlugins, key = { _, p -> p.id }) { idx, plugin ->
                    val completed = DailyCurriculum.isPluginMasteredInSet(plugin.id, progress.completedPlugins)
                    val isToday = plugin.id in todayEquivalents
                    val ahead = DailyCurriculum.isAhead(plugin.id, progress.completedPlugins, childAge = childAge)
                    val dailyOrder = DailyCurriculum.lessonOrderInTier(plugin.id, childAge = childAge)
                    val ageFit = isChildAgeInRange(childAge, plugin.ageRange)
                    val languageHint = formatLanguageUnsupportedHint(plugin, lang)
                    val supportsLang = languageHint == null

                    val topTag = when {
                        isToday && todayPlan.completedToday -> LocalizedText("✓ 今日已学", "✓ Today", "✓ きょう", "✓ 오늘", "✓ Hoy", "✓ Fait", "✓ 今日已學", "✓ Đã học", "✓ Hoje").get(lang)
                        isToday -> LocalizedText("★ 今日", "★ Today", "★ きょう", "★ 오늘", "★ Hoy", "★ Aujourd'hui", "★ 今日", "★ Hôm nay", "★ Hoje").get(lang)
                        ahead -> LocalizedText("后面的课", "Later", "あとで", "나중", "Luego", "Plus tard", "後面的課", "Bài sau", "Depois").get(lang)
                        dailyOrder >= 0 -> LocalizedText("第 ${dailyOrder + 1} 课", "Day ${dailyOrder + 1}", "${dailyOrder + 1}かめ", "${dailyOrder + 1}번째", "Día ${dailyOrder + 1}", "Jour ${dailyOrder + 1}", "第 ${dailyOrder + 1} 課", "Bài ${dailyOrder + 1}", "Dia ${dailyOrder + 1}").get(lang)
                        else -> formatAgeBadgeWithHint(childAge, plugin.ageRange, lang)
                    }

                    ToyFocusCard(
                        modifier = (if (idx == initialFocusIdx) Modifier.focusRequester(targetFocus) else Modifier)
                            .let { mod ->
                                if (hasExtraCrossAgeLevels) {
                                    mod.focusProperties { up = filterPillFocus }
                                } else {
                                    mod
                                }
                            }
                            .width(262.dp)
                            .height(256.dp),
                        baseColor = CreamCard,
                        depthColor = if (isToday) FocusRingGold else category.depthColor.copy(alpha = 0.55f),
                        cornerRadius = 34.dp,
                        focusedScale = 1.10f,
                        selectedRingColor = if (isToday) StarGold else null,
                        onFocused = {
                            if (idx == initialFocusIdx && suppressInitialFocusVoice) {
                                suppressInitialFocusVoice = false
                            } else {
                                suppressInitialFocusVoice = false
                                audioManager.playFocusTick()
                                if (languageHint != null) {
                                    audioManager.speakByKey(languageHint, "lang_not_supported")
                                } else {
                                    audioManager.speakByKey(plugin.title.get(lang), plugin.titleAudioKey)
                                }
                            }
                        },
                        onSelected = {
                            when {
                                !supportsLang -> languageHint?.let {
                                    audioManager.speakByKey(it, "lang_not_supported")
                                }
                                ahead -> {
                                    audioManager.speakByKey(
                                        LocalizedText("这是后面的课，再按一次确认键也可以提前玩哦！", "This lesson comes later. Press O K again to start anyway!").get(lang),
                                        "hub_ahead_confirm_prompt"
                                    )
                                    pendingLesson = plugin
                                }
                                else -> onSelectPlugin(plugin)
                            }
                        }
                    ) { isFocused ->
                        val contentAlpha = if (ahead) {
                            if (isFocused) 0.9f else 0.72f
                        } else hubCardContentAlpha(
                            childAge = childAge,
                            ageRange = plugin.ageRange,
                            supportsCurrentLanguage = supportsLang,
                            focused = isFocused
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .graphicsLayer { alpha = contentAlpha }
                                .clip(RoundedCornerShape(34.dp))
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            category.accentColor.copy(alpha = if (isFocused) 0.25f else 0.14f),
                                            CreamCard
                                        )
                                    )
                                )
                        ) {
                            if (isFocused || isToday) {
                                RotatingSunburst(
                                    color = (if (isToday) StarGold else category.accentColor).copy(alpha = 0.38f),
                                    modifier = Modifier
                                        .size(156.dp)
                                        .align(Alignment.TopCenter)
                                        .padding(top = 16.dp)
                                )
                            }

                            Row(
                                modifier = Modifier
                                    .align(Alignment.TopStart)
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(
                                            when {
                                                isToday -> Color(0xFFFF8C42)
                                                else -> CreamCard.copy(alpha = 0.92f)
                                            }
                                        )
                                        .border(
                                            1.5.dp,
                                            if (isToday) Color.White else category.accentColor.copy(alpha = 0.45f),
                                            RoundedCornerShape(12.dp)
                                        )
                                        .padding(horizontal = 10.dp, vertical = 4.dp)
                                ) {
                                    StorybookSymbolText(
                                        text = topTag,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = if (isToday) Color.White else if (ageFit) TextWarmDark else TextWarmMuted
                                    )
                                }
                            }

                            if (completed) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(12.dp)
                                        .size(30.dp)
                                        .clip(CircleShape)
                                        .background(StarGold)
                                        .border(2.dp, Color.White, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    StorybookStarGlyph(
                                        tint = Color.White,
                                        modifier = Modifier.size(17.dp)
                                    )
                                }
                            }

                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(top = 38.dp, bottom = 12.dp, start = 14.dp, end = 14.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                FloatingJoyBox(
                                    active = isFocused || isToday,
                                    modifier = Modifier
                                        .size(112.dp)
                                        .clip(RoundedCornerShape(26.dp))
                                ) {
                                    Box(
                                        modifier = Modifier.fillMaxSize(),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        plugin.Icon(modifier = Modifier.fillMaxSize(0.92f))
                                    }
                                }

                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(20.dp))
                                        .background(if (isFocused) category.accentColor else category.accentColor.copy(alpha = 0.14f))
                                        .padding(horizontal = 10.dp, vertical = 8.dp)
                                ) {
                                    Text(
                                        text = plugin.title.get(lang),
                                        fontSize = 20.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = if (isFocused) Color.White else TextWarmDark,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = plugin.subtitle.get(lang),
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isFocused) Color.White.copy(alpha = 0.92f) else TextWarmMuted,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }

            RemoteGuideBar(
                hints = if (hasExtraCrossAgeLevels) {
                    listOf("◀ ▶", "▲ 适龄/全部", "● OK", "↩")
                } else {
                    strings.guidePlayCompact
                }
            )
        }

        pendingLesson?.let { lesson ->
            AheadLessonConfirm(
                lessonTitle = lesson.title.get(lang),
                language = lang,
                accentColor = category.accentColor,
                onConfirm = {
                    pendingLesson = null
                    onSelectPlugin(lesson)
                },
                onCancel = { pendingLesson = null }
            )
        }
    }
}

@Composable
private fun AheadLessonConfirm(
    lessonTitle: String,
    language: AppLanguage,
    accentColor: Color,
    onConfirm: () -> Unit,
    onCancel: () -> Unit
) {
    val confirmFocus = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        delay(60L)
        runCatching { confirmFocus.requestFocus() }
    }
    val title = LocalizedText(
        "这是后面的课",
        "This lesson comes later",
        "これはあとのかだよ",
        "이건 나중 수업이에요",
        "Esta lección viene después",
        "Cette leçon vient plus tard",
        "這是後面的課",
        "Đây là bài sau",
        "Esta lição vem depois"
    ).get(language)
    val body = LocalizedText(
        "还没学到「$lessonTitle」。再按一次确认就继续。",
        "You haven't reached “$lessonTitle” yet. Press OK again to start anyway.",
        "「$lessonTitle」はまだ。もういちど OK でつづけるよ。",
        "「$lessonTitle」는 아직이에요. OK를 한 번 더 누르면 시작해요.",
        "Todavía no llegas a «$lessonTitle». Pulsa OK otra vez para empezar.",
        "Tu n'es pas encore à « $lessonTitle ». Appuie encore sur OK pour commencer.",
        "還沒學到「$lessonTitle」。再按一次確認就繼續。",
        "Chưa tới「$lessonTitle」. Bấm OK lần nữa để học tiếp.",
        "Ainda não chegou em “$lessonTitle”. Aperte OK de novo para começar."
    ).get(language)
    val go = LocalizedText("继续学", "Start anyway", "つづける", "시작하기", "Empezar", "Commencer", "繼續學", "Học tiếp", "Começar").get(language)
    val back = LocalizedText("先不学", "Not now", "やめる", "나중에", "Ahora no", "Pas maintenant", "先不學", "Để sau", "Agora não").get(language)

    val backdropInteraction = remember { MutableInteractionSource() }
    val cardInteraction = remember { MutableInteractionSource() }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.38f))
            .clickable(interactionSource = backdropInteraction, indication = null, onClick = onCancel),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .width(560.dp)
                .clip(RoundedCornerShape(32.dp))
                .background(CreamCard)
                .clickable(interactionSource = cardInteraction, indication = null) { }
                .border(4.dp, accentColor, RoundedCornerShape(32.dp))
                .padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(text = title, fontSize = 28.sp, fontWeight = FontWeight.ExtraBold, color = TextWarmDark)
            Text(text = body, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = TextWarmMuted)
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                ToyFocusCard(
                    modifier = Modifier.focusRequester(confirmFocus).width(200.dp).height(72.dp),
                    baseColor = accentColor,
                    depthColor = accentColor,
                    cornerRadius = 22.dp,
                    onSelected = onConfirm
                ) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(go, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                    }
                }
                ToyFocusCard(
                    modifier = Modifier.width(200.dp).height(72.dp),
                    baseColor = CreamCard,
                    depthColor = accentColor,
                    cornerRadius = 22.dp,
                    onSelected = onCancel
                ) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(back, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = TextWarmDark)
                    }
                }
            }
        }
    }
}
