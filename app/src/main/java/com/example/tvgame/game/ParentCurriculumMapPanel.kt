package com.example.tvgame.game

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.tvgame.audio.KidsAudioManager
import com.example.tvgame.data.CurriculumDayBlueprint
import com.example.tvgame.data.DailyCurriculum
import com.example.tvgame.data.DailyStepRole
import com.example.tvgame.data.KidsProgress
import com.example.tvgame.i18n.AppLanguage
import com.example.tvgame.i18n.LocalizedText
import com.example.tvgame.plugin.GamePluginRegistry
import com.example.tvgame.ui.components.ToyFocusCard
import com.example.tvgame.ui.theme.CreamBorder
import com.example.tvgame.ui.theme.CreamCard
import com.example.tvgame.ui.theme.FocusRingGold
import com.example.tvgame.ui.theme.IslandColorMain
import com.example.tvgame.ui.theme.IslandHomeMain
import com.example.tvgame.ui.theme.IslandLogicMain
import com.example.tvgame.ui.theme.IslandNumberMain
import com.example.tvgame.ui.theme.StarGold
import com.example.tvgame.ui.theme.TextWarmDark
import com.example.tvgame.ui.theme.TextWarmMuted
import kotlinx.coroutines.delay

private val MapMasteredGreen = Color(0xFF4CAF75)
private val MapCurrentGold = Color(0xFFF59E0B)
private val MapTrailLine = Color(0xFFDCC9AF)

/**
 * 家长中心 · 可视化「本阶段 12 天课程进度地图」（适配 960×540dp Android TV 视口，零滚动一屏全览）：
 * - 顶部：当前宝宝分龄阶段概览 + 已掌握课数进度条 + 「切换宝宝/改年龄」快捷按钮；
 * - 中部：6×2 蜿蜒石板路 12 天课程节点（绿色✓已掌握 / 金星★今日正在学 / 浅米○待解锁），按遥控器方向键切换焦点；
 * - 底部：实时能力详情与操作台（展示该天连播小节构成、培养的核心认知能力，支持「▶ 立即跳选开播」与「📌 设为首页今日课」）。
 */
@Composable
fun ParentCurriculumMapPanel(
    progress: KidsProgress,
    audioManager: KidsAudioManager,
    onJumpAndPlayDay: (dayNumber: Int) -> Unit,
    onPinAsTodayOnly: (dayNumber: Int) -> Unit,
    onOpenManageProfiles: () -> Unit,
    onCycleActiveChild: () -> Unit
) {
    val lang = progress.language
    val activeChild = progress.activeProfile
    val tier = DailyCurriculum.tierForAge(activeChild.age)
    val syllabus = remember(tier) { DailyCurriculum.syllabusForTier(tier) }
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

    // 焦点矩阵：顶栏按钮 + 12 个课程节点 + 底栏 2 个操作按钮
    val switchChildFocus = remember { FocusRequester() }
    val editAgeFocus = remember { FocusRequester() }
    val nodeFocuses = remember(tier) { List(12) { FocusRequester() } }
    val playNowBtnFocus = remember { FocusRequester() }
    val pinTodayBtnFocus = remember { FocusRequester() }

    LaunchedEffect(activeChild.id, tier) {
        delay(90L)
        val initialIdx = (todayPlan.dayNumber - 1).coerceIn(0, 11)
        runCatching { nodeFocuses[initialIdx].requestFocus() }
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        // 1. 顶部阶段进度与已掌握能力汇总条（高 54dp）
        Surface(
            color = CreamCard,
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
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
                    ProfileAvatarArt(activeChild.avatar, modifier = Modifier.size(38.dp))
                    Column(verticalArrangement = Arrangement.Center) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "${activeChild.name} · ${activeChild.age}" +
                                    LocalizedText("岁", "y", "さい", "세").get(lang) +
                                    "（${tier.shortBadge.get(lang)}）",
                                fontSize = 15.sp,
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
                                        "已掌握 $masteredCount/12 课 · 今日第 ${todayPlan.dayNumber} 天",
                                        "Mastered $masteredCount/12 · Day ${todayPlan.dayNumber}"
                                    ).get(lang),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MapMasteredGreen
                                )
                            }
                        }

                        // 已点亮能力胶囊预览或进度条
                        val capSummary = if (masteredCapabilities.isEmpty()) {
                            tier.parentSummary.get(lang)
                        } else {
                            LocalizedText("已点亮能力：", "Mastered skills: ").get(lang) +
                                masteredCapabilities.joinToString(" · ")
                        }
                        Text(
                            text = capSummary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = TextWarmMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (progress.profiles.size > 1) {
                        ToyFocusCard(
                            modifier = Modifier
                                .focusRequester(switchChildFocus)
                                .focusProperties {
                                    down = nodeFocuses[4]
                                    right = editAgeFocus
                                }
                                .height(40.dp)
                                .width(122.dp),
                            baseColor = Color(0xFFF3EFE3),
                            depthColor = CreamBorder,
                            cornerRadius = 16.dp,
                            focusedScale = 1.06f,
                            onFocused = { audioManager.playFocusTick() },
                            onSelected = {
                                audioManager.playFocusTick()
                                onCycleActiveChild()
                            }
                        ) {
                            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Text(
                                    text = LocalizedText("⇄ 切换宝宝", "⇄ Switch Child").get(lang),
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = TextWarmDark
                                )
                            }
                        }
                    }

                    ToyFocusCard(
                        modifier = Modifier
                            .focusRequester(editAgeFocus)
                            .focusProperties {
                                down = nodeFocuses[5]
                                if (progress.profiles.size > 1) left = switchChildFocus
                            }
                            .height(40.dp)
                            .width(148.dp),
                        baseColor = Color(0xFFFFF4E0),
                        depthColor = FocusRingGold.copy(alpha = 0.55f),
                        cornerRadius = 16.dp,
                        focusedScale = 1.06f,
                        onFocused = { audioManager.playFocusTick() },
                        onSelected = {
                            audioManager.playFocusTick()
                            onOpenManageProfiles()
                        }
                    ) {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text(
                                text = LocalizedText("⚙ 年龄与档案管理", "⚙ Edit Age / Profiles").get(lang),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = TextWarmDark
                            )
                        }
                    }
                }
            }
        }

        // 2. 中部：12 天蜿蜒探险石板地图（2 行 × 6 列，一屏全览无裁剪，高 200dp）
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color(0xFFFBF7EE), Color(0xFFF2EAD9))
                    )
                )
                .border(2.dp, CreamBorder, RoundedCornerShape(26.dp))
                .padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            // 底层连接虚线路径（D1→D6 折向 D7→D12）
            Canvas(modifier = Modifier.fillMaxSize()) {
                val dash = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)
                val yTop = size.height * 0.24f
                val yBot = size.height * 0.76f
                drawLine(
                    color = MapTrailLine,
                    start = Offset(size.width * 0.08f, yTop),
                    end = Offset(size.width * 0.92f, yTop),
                    strokeWidth = 5f,
                    pathEffect = dash,
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = MapTrailLine,
                    start = Offset(size.width * 0.08f, yBot),
                    end = Offset(size.width * 0.92f, yBot),
                    strokeWidth = 5f,
                    pathEffect = dash,
                    cap = StrokeCap.Round
                )
            }

            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                for (rowIdx in 0..1) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        for (colIdx in 0..5) {
                            val idx = rowIdx * 6 + colIdx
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
                                pluginIcon = { mod -> plugin?.Icon(modifier = mod) },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(88.dp)
                                    .focusRequester(nodeFocuses[idx])
                                    .focusProperties {
                                        if (colIdx > 0) left = nodeFocuses[idx - 1]
                                        if (colIdx < 5) right = nodeFocuses[idx + 1]
                                        if (rowIdx == 0) {
                                            up = if (colIdx >= 4 && progress.profiles.size > 1 && colIdx == 4) {
                                                switchChildFocus
                                            } else {
                                                editAgeFocus
                                            }
                                            down = nodeFocuses[idx + 6]
                                        } else {
                                            up = nodeFocuses[idx - 6]
                                            down = if (colIdx <= 3) playNowBtnFocus else pinTodayBtnFocus
                                        }
                                    },
                                onFocused = {
                                    inspectedDayIndex = idx
                                    audioManager.playFocusTick()
                                },
                                onSelected = {
                                    inspectedDayIndex = idx
                                    audioManager.playSuccessChime()
                                    onJumpAndPlayDay(bp.dayNumber)
                                }
                            )
                        }
                    }
                }
            }
        }

        // 3. 底部：当前聚焦课次的「教学目标、连播构成与跳课控制台」（高 118dp）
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
                .height(112.dp)
                .border(2.5.dp, IslandHomeMain.copy(alpha = 0.55f), RoundedCornerShape(22.dp))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // 左侧图标与状态角标
                Box(
                    modifier = Modifier
                        .size(78.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color(0xFFFFF6E5))
                        .border(2.dp, CreamBorder, RoundedCornerShape(20.dp))
                        .padding(8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    inspectedPlugin?.Icon(modifier = Modifier.fillMaxSize())
                }

                // 中间详情：第几天 + 能力模块 + 教学目标 + 2/3小节连播列表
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
                            fontSize = 18.sp,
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
                        Text(
                            text = statusTag.first,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = statusTag.second
                        )
                    }

                    Text(
                        text = "🎯 " + inspectedBp.teachingGoal,
                        fontSize = 13.sp,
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

                // 右侧双跳选按钮：立即开播 / 仅设为首页今日课
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    horizontalAlignment = Alignment.End
                ) {
                    ToyFocusCard(
                        modifier = Modifier
                            .focusRequester(playNowBtnFocus)
                            .focusProperties {
                                up = nodeFocuses[(inspectedDayIndex.coerceIn(0, 11)).let { if (it < 6) it + 6 else it }]
                                down = pinTodayBtnFocus
                            }
                            .width(188.dp)
                            .height(44.dp),
                        baseColor = IslandHomeMain,
                        depthColor = Color(0xFF2B7A5B),
                        cornerRadius = 16.dp,
                        focusedScale = 1.06f,
                        onFocused = { audioManager.playFocusTick() },
                        onSelected = {
                            audioManager.playSuccessChime()
                            onJumpAndPlayDay(inspectedBp.dayNumber)
                        }
                    ) {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text(
                                text = LocalizedText(
                                    "▶ 跳选并开播 D${inspectedBp.dayNumber}",
                                    "▶ Play Day ${inspectedBp.dayNumber} Now"
                                ).get(lang),
                                fontSize = 14.sp,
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
                            .height(38.dp),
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
                            Text(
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
        cornerRadius = 18.dp,
        focusedScale = 1.08f,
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
                .padding(horizontal = 6.dp, vertical = 5.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // 顶行：D1..D12 编号 + 掌握状态圆点
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "D$dayNumber",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (isToday) MapCurrentGold else TextWarmMuted
                )

                Box(
                    modifier = Modifier
                        .size(16.dp)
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
                    Text(
                        text = when {
                            isMastered -> "✓"
                            isToday -> "★"
                            else -> "·"
                        },
                        fontSize = 9.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (isMastered || isToday) Color.White else TextWarmMuted
                    )
                }
            }

            // 中间微缩绘本图标
            Box(
                modifier = Modifier.size(38.dp),
                contentAlignment = Alignment.Center
            ) {
                pluginIcon(Modifier.fillMaxSize())
            }

            // 底部单行课程短标题
            Text(
                text = title,
                fontSize = 11.sp,
                fontWeight = FontWeight.ExtraBold,
                color = TextWarmDark,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
