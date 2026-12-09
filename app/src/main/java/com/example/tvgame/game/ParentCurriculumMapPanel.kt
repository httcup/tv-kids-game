package com.example.tvgame.game

import com.example.tvgame.ui.components.StorybookSymbolText
import com.example.tvgame.ui.components.StorybookStarGlyph
import com.example.tvgame.ui.components.StorybookCheckGlyph
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.tvgame.audio.KidsAudioManager
import com.example.tvgame.data.DailyCurriculum
import com.example.tvgame.data.DailyStepRole
import com.example.tvgame.data.KidsProgress
import com.example.tvgame.i18n.LocalizedText
import com.example.tvgame.plugin.GamePluginRegistry
import com.example.tvgame.ui.components.ToyFocusCard
import com.example.tvgame.ui.theme.CreamBorder
import com.example.tvgame.ui.theme.CreamCard
import com.example.tvgame.ui.theme.FocusRingGold
import com.example.tvgame.ui.theme.IslandHomeMain
import com.example.tvgame.ui.theme.IslandLogicMain
import com.example.tvgame.ui.theme.StarGold
import com.example.tvgame.ui.theme.TextWarmDark
import com.example.tvgame.ui.theme.TextWarmMuted
import com.example.tvgame.ui.theme.rememberIsDpadNavigationActive
import kotlinx.coroutines.delay

private val MapMasteredGreen = Color(0xFF4CAF75)
private val MapCurrentGold = Color(0xFFF59E0B)
private val MapTrailLine = Color(0xFFDCC9AF)

/**
 * 家长中心 · 可视化「本阶段 30 天课程进度地图」（适配 960×540dp Android TV 视口，零滚动一屏全览）：
 * - 顶部：当前宝宝分龄阶段概览 + 已掌握课数进度条 + 「切换宝宝 / 离线语音包 / 年龄与档案」快捷按钮；
 * - 中部：3×10 蜿蜒石板路 30 天课程节点（绿色✓已掌握 / 金星★今日正在学 / 浅米○待解锁），按遥控器方向键切换焦点；
 * - 底部：实时能力详情与操作台（展示该天连播小节构成、培养的核心认知能力，支持「▶ 立即跳选开播」与「📌 设为首页今日课」）。
 */
@Composable
fun ParentCurriculumMapPanel(
    progress: KidsProgress,
    audioManager: KidsAudioManager,
    onJumpAndPlayDay: (dayNumber: Int) -> Unit,
    onPinAsTodayOnly: (dayNumber: Int) -> Unit,
    onOpenManageProfiles: () -> Unit,
    onCycleActiveChild: () -> Unit,
    onOpenVoicePacks: () -> Unit = {}
) {
    val lang = progress.language
    val isDpadActive = rememberIsDpadNavigationActive()
    val activeChild = progress.activeProfile
    val tier = DailyCurriculum.tierForAge(activeChild.age)
    val syllabus = remember(tier) { DailyCurriculum.syllabusForTier(tier) }
    val totalDays = syllabus.size
    val cols = when {
        totalDays > 24 -> 10
        totalDays > 18 -> 8
        else -> 6
    }
    val compactNodes = cols >= 8
    val denseNodes = cols >= 10
    val rows = (totalDays + cols - 1) / cols
    val todayPlan = remember(
        progress.completedPlugins,
        progress.lastDailyDate,
        progress.lastDailyPluginId,
        progress.lastDailyStepsDone,
        activeChild.age
    ) {
        progress.todayLessonPlan()
    }

    val masteredFlags = remember(syllabus, progress.completedPlugins) {
        syllabus.map { bp -> DailyCurriculum.isDayBlueprintMastered(bp, progress.completedPlugins) }
    }
    val masteredCount = masteredFlags.count { it }

    // 默认选中“今日正在学”的课次，方便家长一进来直接看当前进度
    var inspectedDayIndex by remember(activeChild.id, tier) {
        mutableIntStateOf((todayPlan.dayNumber - 1).coerceIn(0, syllabus.lastIndex))
    }
    val inspectedBp = syllabus[inspectedDayIndex.coerceIn(0, syllabus.lastIndex)]
    val inspectedSteps = remember(tier, inspectedDayIndex) {
        DailyCurriculum.blueprintStepsForDay(tier, inspectedDayIndex)
    }

    // 收集已掌握的核心能力维度标签
    val masteredCapabilities = remember(syllabus, masteredFlags, lang) {
        syllabus.filterIndexed { idx, _ -> masteredFlags[idx] }
            .map { it.engine.capabilityBadge.get(lang) }
            .distinct()
    }

    // 焦点矩阵：顶栏按钮 + 30 个课程节点 + 底栏 2 个操作按钮
    val switchChildFocus = remember { FocusRequester() }
    val voicePacksFocus = remember { FocusRequester() }
    val editAgeFocus = remember { FocusRequester() }
    val nodeFocuses = remember(tier, totalDays) { List(totalDays) { FocusRequester() } }
    val playNowBtnFocus = remember { FocusRequester() }
    val pinTodayBtnFocus = remember { FocusRequester() }

    LaunchedEffect(activeChild.id, tier) {
        delay(90L)
        val initialIdx = (todayPlan.dayNumber - 1).coerceIn(0, totalDays - 1)
        runCatching { nodeFocuses[initialIdx].requestFocus() }
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        // 1. 顶部阶段进度与已掌握能力汇总条（高 50dp）
        Surface(
            color = CreamCard,
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .border(2.dp, CreamBorder, RoundedCornerShape(20.dp))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    ProfileAvatarArt(activeChild.avatar, modifier = Modifier.size(36.dp))
                    Column(verticalArrangement = Arrangement.Center) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "${activeChild.name} · ${activeChild.age}" +
                                    LocalizedText("岁", "y", "さい", "세").get(lang) +
                                    "（${tier.shortBadge.get(lang)}）",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = TextWarmDark,
                                maxLines = 1
                            )
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(MapMasteredGreen.copy(alpha = 0.16f))
                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = LocalizedText(
                                        "已掌握 $masteredCount/$totalDays 课 · 今日第 ${todayPlan.dayNumber} 天",
                                        "Mastered $masteredCount/$totalDays · Day ${todayPlan.dayNumber}"
                                    ).get(lang),
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MapMasteredGreen
                                )
                            }
                        }

                        val capSummary = if (masteredCapabilities.isEmpty()) {
                            tier.parentSummary.get(lang)
                        } else {
                            LocalizedText("已点亮能力：", "Mastered skills: ").get(lang) +
                                masteredCapabilities.joinToString(" · ")
                        }
                        Text(
                            text = capSummary,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = TextWarmMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (progress.profiles.size > 1) {
                        ToyFocusCard(
                            modifier = Modifier
                                .focusRequester(switchChildFocus)
                                .focusProperties {
                                    down = nodeFocuses[(cols - 3).coerceIn(0, totalDays - 1)]
                                    right = voicePacksFocus
                                }
                                .height(38.dp)
                                .width(110.dp),
                            baseColor = Color(0xFFF3EFE3),
                            depthColor = CreamBorder,
                            cornerRadius = 15.dp,
                            focusedScale = 1.06f,
                            onFocused = { audioManager.playFocusTick() },
                            onSelected = {
                                audioManager.playFocusTick()
                                onCycleActiveChild()
                            }
                        ) {
                            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                StorybookSymbolText(
                                    text = LocalizedText("⇄ 切换宝宝", "⇄ Switch Child").get(lang),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = TextWarmDark
                                )
                            }
                        }
                    }

                    ToyFocusCard(
                        modifier = Modifier
                            .focusRequester(voicePacksFocus)
                            .focusProperties {
                                down = nodeFocuses[(cols - 2).coerceIn(0, totalDays - 1)]
                                if (progress.profiles.size > 1) left = switchChildFocus
                                right = editAgeFocus
                            }
                            .height(38.dp)
                            .width(126.dp),
                        baseColor = Color(0xFFEAF6F0),
                        depthColor = IslandHomeMain.copy(alpha = 0.55f),
                        cornerRadius = 15.dp,
                        focusedScale = 1.06f,
                        onFocused = { audioManager.playFocusTick() },
                        onSelected = {
                            audioManager.playFocusTick()
                            onOpenVoicePacks()
                        }
                    ) {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            StorybookSymbolText(
                                text = LocalizedText("🔊 离线语音包", "🔊 Voice Packs").get(lang),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = IslandHomeMain,
                                speakerTint = IslandHomeMain
                            )
                        }
                    }

                    ToyFocusCard(
                        modifier = Modifier
                            .focusRequester(editAgeFocus)
                            .focusProperties {
                                down = nodeFocuses[(cols - 1).coerceAtMost(totalDays - 1)]
                                left = voicePacksFocus
                            }
                            .height(38.dp)
                            .width(136.dp),
                        baseColor = Color(0xFFFFF4E0),
                        depthColor = FocusRingGold.copy(alpha = 0.55f),
                        cornerRadius = 15.dp,
                        focusedScale = 1.06f,
                        onFocused = { audioManager.playFocusTick() },
                        onSelected = {
                            audioManager.playFocusTick()
                            onOpenManageProfiles()
                        }
                    ) {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            StorybookSymbolText(
                                text = LocalizedText("⚙ 年龄与档案", "⚙ Profiles").get(lang),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = TextWarmDark
                            )
                        }
                    }
                }
            }
        }

        // 2. 中部：30 天蜿蜒探险石板地图（3 行 × 10 列，一屏全览无裁剪，高 232dp）
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(232.dp)
                .clip(RoundedCornerShape(22.dp))
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color(0xFFFBF7EE), Color(0xFFF2EAD9))
                    )
                )
                .border(2.dp, CreamBorder, RoundedCornerShape(22.dp))
                .padding(horizontal = if (denseNodes) 8.dp else if (compactNodes) 10.dp else 12.dp, vertical = 6.dp)
        ) {
            // 底层连接虚线路径（D1→D10、D11→D20、D21→D30 三排蜿蜒石板路）
            Canvas(modifier = Modifier.fillMaxSize()) {
                val dash = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)
                val rowYs = listOf(size.height * 0.17f, size.height * 0.50f, size.height * 0.83f)
                rowYs.forEach { y ->
                    drawLine(
                        color = MapTrailLine,
                        start = Offset(size.width * 0.05f, y),
                        end = Offset(size.width * 0.95f, y),
                        strokeWidth = 4.5f,
                        pathEffect = dash,
                        cap = StrokeCap.Round
                    )
                }
                drawLine(
                    color = MapTrailLine,
                    start = Offset(size.width * 0.95f, rowYs[0]),
                    end = Offset(size.width * 0.95f, rowYs[1]),
                    strokeWidth = 4.5f,
                    pathEffect = dash,
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = MapTrailLine,
                    start = Offset(size.width * 0.05f, rowYs[1]),
                    end = Offset(size.width * 0.05f, rowYs[2]),
                    strokeWidth = 4.5f,
                    pathEffect = dash,
                    cap = StrokeCap.Round
                )
            }

            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                for (rowIdx in 0 until rows) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(if (denseNodes) 5.dp else if (compactNodes) 6.dp else 9.dp, Alignment.CenterHorizontally),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        for (colIdx in 0 until cols) {
                            val idx = rowIdx * cols + colIdx
                            if (idx >= totalDays) continue
                            val bp = syllabus[idx]
                            val isMastered = masteredFlags[idx]
                            val isToday = bp.dayNumber == todayPlan.dayNumber
                            val isInspected = idx == inspectedDayIndex
                            val playableId = DailyCurriculum.resolvePlayablePluginId(bp.blueprintId, bp.fallbackPluginId)
                            val plugin = GamePluginRegistry.getPlugin(playableId)

                            CurriculumDayMapNode(
                                dayNumber = bp.dayNumber,
                                title = bp.title.get(lang),
                                isMastered = isMastered,
                                isToday = isToday,
                                isInspected = isInspected,
                                compact = compactNodes,
                                dense = denseNodes,
                                pluginIcon = { mod -> plugin?.Icon(modifier = mod) },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(69.dp)
                                    .focusRequester(nodeFocuses[idx])
                                    .focusProperties {
                                        if (colIdx > 0) left = nodeFocuses[idx - 1]
                                        if (colIdx < cols - 1 && idx + 1 < totalDays) right = nodeFocuses[idx + 1]
                                        when {
                                            rowIdx == 0 -> {
                                                up = when {
                                                    colIdx <= cols - 3 && progress.profiles.size > 1 -> switchChildFocus
                                                    colIdx <= cols - 2 -> voicePacksFocus
                                                    else -> editAgeFocus
                                                }
                                                if (idx + cols < totalDays) down = nodeFocuses[idx + cols]
                                            }
                                            rowIdx < rows - 1 -> {
                                                up = nodeFocuses[idx - cols]
                                                down = if (idx + cols < totalDays) {
                                                    nodeFocuses[idx + cols]
                                                } else if (colIdx <= cols / 2) {
                                                    playNowBtnFocus
                                                } else {
                                                    pinTodayBtnFocus
                                                }
                                            }
                                            else -> {
                                                up = nodeFocuses[idx - cols]
                                                down = if (colIdx <= cols / 2) playNowBtnFocus else pinTodayBtnFocus
                                            }
                                        }
                                    },
                                onFocused = {
                                    inspectedDayIndex = idx
                                    audioManager.playFocusTick()
                                },
                                onSelected = {
                                    if (!isDpadActive && inspectedDayIndex != idx) {
                                        // 触屏模式首次点击先切换预览当日培养目标与「设为今日课/立即开播」详情，再次点击直接开播
                                        inspectedDayIndex = idx
                                        audioManager.playFocusTick()
                                    } else {
                                        inspectedDayIndex = idx
                                        audioManager.playSuccessChime()
                                        onJumpAndPlayDay(bp.dayNumber)
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }

        // 3. 底部：当前聚焦课次的「教学目标、连播构成与跳课控制台」（高 104dp）
        val inspectedPlayableId = DailyCurriculum.resolvePlayablePluginId(
            inspectedBp.blueprintId,
            inspectedBp.fallbackPluginId
        )
        val inspectedPlugin = GamePluginRegistry.getPlugin(inspectedPlayableId)
        val isInspectedMastered = masteredFlags[inspectedDayIndex]
        val isInspectedToday = inspectedBp.dayNumber == todayPlan.dayNumber

        Surface(
            color = CreamCard,
            shape = RoundedCornerShape(22.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(104.dp)
                .border(2.5.dp, IslandHomeMain.copy(alpha = 0.55f), RoundedCornerShape(22.dp))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 15.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(Color(0xFFFFF6E5))
                        .border(2.dp, CreamBorder, RoundedCornerShape(18.dp))
                        .padding(7.dp),
                    contentAlignment = Alignment.Center
                ) {
                    inspectedPlugin?.Icon(modifier = Modifier.fillMaxSize())
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "D${inspectedBp.dayNumber} · ${inspectedBp.title.get(lang)}",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = TextWarmDark,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(9.dp))
                                .background(IslandLogicMain.copy(alpha = 0.16f))
                                .padding(horizontal = 7.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = inspectedBp.engine.capabilityBadge.get(lang),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = IslandLogicMain
                            )
                        }
                        val statusTag = when {
                            isInspectedMastered -> LocalizedText("✓ 已掌握", "✓ Mastered").get(lang) to MapMasteredGreen
                            isInspectedToday -> LocalizedText("★ 今日课程", "★ Today").get(lang) to MapCurrentGold
                            else -> LocalizedText("待学习", "Upcoming").get(lang) to TextWarmMuted
                        }
                        StorybookSymbolText(
                            text = statusTag.first,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = statusTag.second
                        )
                    }

                    Text(
                        text = "🎯 " + inspectedBp.teachingGoal,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextWarmDark,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    val stepSummary = remember(inspectedSteps, lang) {
                        inspectedSteps.joinToString("  →  ") { st ->
                            val pTitle = GamePluginRegistry.getPlugin(st.pluginId)?.title?.get(lang) ?: st.pluginId
                            val prefix = when (st.role) {
                                DailyStepRole.NEW_CONCEPT -> "①主课:"
                                DailyStepRole.FLASHBACK -> "②闪回:"
                                DailyStepRole.CROSS_TREAT -> "③拓展:"
                            }
                            "$prefix$pTitle"
                        }
                    }
                    Text(
                        text = stepSummary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TextWarmMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Column(
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    horizontalAlignment = Alignment.End
                ) {
                    val bottomRowTarget = (((rows - 1) * cols) + (inspectedDayIndex % cols)).coerceIn(0, totalDays - 1)
                    ToyFocusCard(
                        modifier = Modifier
                            .focusRequester(playNowBtnFocus)
                            .focusProperties {
                                up = nodeFocuses[bottomRowTarget]
                                down = pinTodayBtnFocus
                            }
                            .width(188.dp)
                            .height(42.dp),
                        baseColor = IslandHomeMain,
                        depthColor = Color(0xFF2B7A5B),
                        cornerRadius = 15.dp,
                        focusedScale = 1.06f,
                        onFocused = { audioManager.playFocusTick() },
                        onSelected = {
                            audioManager.playSuccessChime()
                            onJumpAndPlayDay(inspectedBp.dayNumber)
                        }
                    ) {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            StorybookSymbolText(
                                text = LocalizedText(
                                    "▶ 跳选并开播 D${inspectedBp.dayNumber}",
                                    "▶ Play Day ${inspectedBp.dayNumber} Now"
                                ).get(lang),
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            )
                        }
                    }

                    ToyFocusCard(
                        modifier = Modifier
                            .focusRequester(pinTodayBtnFocus)
                            .focusProperties {
                                up = playNowBtnFocus
                            }
                            .width(188.dp)
                            .height(36.dp),
                        baseColor = if (isInspectedToday) Color(0xFFE8F6EE) else Color(0xFFF5EFE2),
                        depthColor = CreamBorder,
                        cornerRadius = 14.dp,
                        focusedScale = 1.05f,
                        onFocused = { audioManager.playFocusTick() },
                        onSelected = {
                            audioManager.playSuccessChime()
                            onPinAsTodayOnly(inspectedBp.dayNumber)
                        }
                    ) {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            StorybookSymbolText(
                                text = if (isInspectedToday) {
                                    LocalizedText("✓ 已是首页今日课", "✓ Pinned for Today").get(lang)
                                } else {
                                    LocalizedText("📌 设为首页今日课", "📌 Pin to Home Stage").get(lang)
                                },
                                fontSize = 12.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (isInspectedToday) MapMasteredGreen else TextWarmDark
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CurriculumDayMapNode(
    dayNumber: Int,
    title: String,
    isMastered: Boolean,
    isToday: Boolean,
    isInspected: Boolean,
    compact: Boolean = false,
    dense: Boolean = false,
    pluginIcon: @Composable (Modifier) -> Unit,
    modifier: Modifier = Modifier,
    onFocused: () -> Unit,
    onSelected: () -> Unit
) {
    val bg = when {
        isToday -> Color(0xFFFFF6D8)
        isMastered -> Color(0xFFEAF8EF)
        else -> CreamCard
    }
    val borderCol = when {
        isToday -> MapCurrentGold
        isMastered -> MapMasteredGreen.copy(alpha = 0.70f)
        isInspected -> IslandHomeMain
        else -> CreamBorder
    }

    ToyFocusCard(
        modifier = modifier,
        baseColor = bg,
        depthColor = borderCol,
        cornerRadius = if (dense) 12.dp else if (compact) 14.dp else 16.dp,
        focusedScale = 1.07f,
        selectedRingColor = when {
            isToday -> StarGold
            isInspected -> IslandHomeMain
            else -> null
        },
        onFocused = onFocused,
        onSelected = onSelected
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = if (dense) 3.dp else if (compact) 4.dp else 5.dp, vertical = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "D$dayNumber",
                    fontSize = if (dense) 9.sp else if (compact) 9.5.sp else 10.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (isToday) MapCurrentGold else TextWarmMuted
                )

                Box(
                    modifier = Modifier
                        .size(if (dense) 12.dp else if (compact) 13.dp else 14.dp)
                        .clip(CircleShape)
                        .background(
                            when {
                                isMastered -> MapMasteredGreen
                                isToday -> MapCurrentGold
                                else -> Color(0xFFE6DEC8)
                            }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    val nodeGlyphSize = if (dense) 7.5.dp else 8.5.dp
                    when {
                        isMastered -> StorybookCheckGlyph(
                            tint = Color.White,
                            modifier = Modifier.size(nodeGlyphSize)
                        )
                        isToday -> StorybookStarGlyph(
                            tint = Color.White,
                            modifier = Modifier.size(nodeGlyphSize)
                        )
                        else -> Box(
                            modifier = Modifier
                                .size(3.dp)
                                .clip(CircleShape)
                                .background(TextWarmMuted)
                        )
                    }
                }
            }

            Box(
                modifier = Modifier.size(if (dense) 24.dp else if (compact) 26.dp else 28.dp),
                contentAlignment = Alignment.Center
            ) {
                pluginIcon(Modifier.fillMaxSize())
            }

            Text(
                text = title,
                fontSize = if (dense) 8.8.sp else if (compact) 9.5.sp else 10.5.sp,
                fontWeight = FontWeight.ExtraBold,
                color = TextWarmDark,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
