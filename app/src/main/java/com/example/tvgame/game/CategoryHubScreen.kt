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
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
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
import com.example.tvgame.ui.theme.CreamBorder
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
    progress: KidsProgress,
    audioManager: KidsAudioManager,
    onSelectPlugin: (MiniGamePlugin) -> Unit,
    onBackToHome: () -> Unit
) {
    val lang = progress.language
    val strings = AppStringsProvider.get(lang)
    val todayPlan = remember(
        progress.completedPlugins,
        progress.lastDailyDate,
        progress.lastDailyPluginId,
        progress.lastDailyStepsDone
    ) {
        progress.todayLessonPlan()
    }
    val initialFocusIdx = remember(plugins, todayPlan.todayPluginId) {
        plugins.indexOfFirst { it.id == todayPlan.todayPluginId }.takeIf { it >= 0 } ?: 0
    }
    val listState = rememberLazyListState(initialFirstVisibleItemIndex = initialFocusIdx)
    val targetFocus = remember(category.id, initialFocusIdx) { FocusRequester() }
    var pendingLesson by remember { mutableStateOf<MiniGamePlugin?>(null) }

    BackHandler {
        if (pendingLesson != null) {
            pendingLesson = null
        } else {
            audioManager.speak(strings.backToHomeVoice)
            onBackToHome()
        }
    }

    LaunchedEffect(category.id, lang) {
        val todayInThisIsland = plugins.firstOrNull { it.id == todayPlan.todayPluginId }
        val prompt = if (todayInThisIsland != null) {
            LocalizedText(
                "今天一起认识「${todayInThisIsland.title.get(lang)}」吧！",
                "Today let's learn ${todayInThisIsland.title.get(lang)}!",
                "きょうは「${todayInThisIsland.title.get(lang)}」であそぼう！",
                "오늘은 ${todayInThisIsland.title.get(lang)}를 배워봐요!"
            ).get(lang)
        } else {
            strings.categoryPickPrompt(category.title.get(lang))
        }
        val cue = if (todayInThisIsland == null && category.id == "color" && (lang == AppLanguage.ZH || lang == AppLanguage.EN)) {
            VoiceCue.COLOR_HUB_WELCOME
        } else {
            null
        }
        audioManager.speak(prompt, cue)
        delay(120L)
        runCatching { listState.scrollToItem(initialFocusIdx) }
        runCatching { targetFocus.requestFocus() }
    }

    val completedCount = plugins.count { it.id in progress.completedPlugins }
    val todayPluginHere = plugins.firstOrNull { it.id == todayPlan.todayPluginId }
    val bubbleTitle = if (todayPluginHere != null) {
        LocalizedText(
            "今日认知：${todayPluginHere.title.get(lang)}",
            "Today: ${todayPluginHere.title.get(lang)}",
            "きょう：${todayPluginHere.title.get(lang)}",
            "오늘: ${todayPluginHere.title.get(lang)}",
            "Hoy: ${todayPluginHere.title.get(lang)}",
            "Aujourd'hui : ${todayPluginHere.title.get(lang)}",
            "今日認知：${todayPluginHere.title.get(lang)}",
            "Hôm nay: ${todayPluginHere.title.get(lang)}",
            "Hoje: ${todayPluginHere.title.get(lang)}"
        ).get(lang)
    } else {
        category.title.get(lang)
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
                totalStars = plugins.size.coerceAtLeast(1)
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
                itemsIndexed(plugins, key = { _, p -> p.id }) { idx, plugin ->
                    val completed = DailyCurriculum.canonicalId(plugin.id) in progress.completedPlugins.map { DailyCurriculum.canonicalId(it) }
                    val isToday = plugin.id == todayPlan.todayPluginId
                    val ahead = DailyCurriculum.isAhead(plugin.id, progress.completedPlugins)
                    val dailyOrder = DailyCurriculum.ORDERED_LESSONS.indexOf(plugin.id)
                    val childAge = progress.activeProfile.age
                    val ageFit = isChildAgeInRange(childAge, plugin.ageRange)
                    val languageHint = formatLanguageUnsupportedHint(plugin, lang)
                    val supportsLang = languageHint == null

                    val topTag = when {
                        isToday && todayPlan.completedToday -> LocalizedText("✓ 今日已学", "✓ Today", "✓ きょう", "✓ 오늘", "✓ Hoy", "✓ Fait", "✓ 今日已學", "✓ Đã học", "✓ Hoje").get(lang)
                        isToday -> LocalizedText("★ 今日", "★ Today", "★ きょう", "★ 오늘", "★ Hoy", "★ Aujourd'hui", "★ 今日", "★ Hôm nay", "★ Hoje").get(lang)
                        ahead -> LocalizedText("后面的课", "Later", "あとで", "나중", "Luego", "Plus tard", "後面的課", "Bài sau", "Depois").get(lang)
                        dailyOrder >= 0 -> LocalizedText("第 ${dailyOrder + 1} 课", "Lesson ${dailyOrder + 1}", "${dailyOrder + 1}かめ", "${dailyOrder + 1}번째", "Lección ${dailyOrder + 1}", "Leçon ${dailyOrder + 1}", "第 ${dailyOrder + 1} 課", "Bài ${dailyOrder + 1}", "Lição ${dailyOrder + 1}").get(lang)
                        else -> formatAgeBadgeWithHint(childAge, plugin.ageRange, lang)
                    }

                    ToyFocusCard(
                        modifier = (if (idx == initialFocusIdx) Modifier.focusRequester(targetFocus) else Modifier)
                            .width(262.dp)
                            .height(256.dp),
                        baseColor = CreamCard,
                        depthColor = if (isToday) FocusRingGold else category.depthColor.copy(alpha = 0.55f),
                        cornerRadius = 34.dp,
                        focusedScale = 1.10f,
                        selectedRingColor = if (isToday) StarGold else null,
                        onFocused = {
                            audioManager.playFocusTick()
                            val voice = languageHint ?: plugin.title.get(lang)
                            audioManager.speak(voice)
                        },
                        onSelected = {
                            when {
                                !supportsLang -> languageHint?.let { audioManager.speak(it) }
                                ahead -> pendingLesson = plugin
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
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = topTag,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (isToday) Color.White else if (ageFit) TextWarmDark else TextWarmMuted,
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
                                )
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
                                    Text(text = "★", fontSize = 16.sp, color = Color.White)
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
                                        color = if (isFocused) Color.White else TextWarmDark
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = plugin.subtitle.get(lang),
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isFocused) Color.White.copy(alpha = 0.92f) else TextWarmMuted
                                    )
                                }
                            }
                        }
                    }
                }
            }

            RemoteGuideBar(hints = strings.guidePlayCompact)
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

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.38f)),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .width(560.dp)
                .clip(RoundedCornerShape(32.dp))
                .background(CreamCard)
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
