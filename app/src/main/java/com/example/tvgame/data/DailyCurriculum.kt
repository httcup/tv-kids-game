package com.example.tvgame.data

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class DailyStepRole {
    /** 第 1 节：今日唯一主新知（完整 认 → 跟 → 测 交互剧场） */
    NEW_CONCEPT,
    /** 第 2 节：艾宾浩斯旧知闪回（跳过冗长初见前摇，轻快跟练+小测） */
    FLASHBACK,
    /** 第 3 节：跨岛听觉/因果应用甜点（换脑放松，消解单科疲劳） */
    CROSS_TREAT
}

data class DailySessionStep(
    val stepIndex: Int,
    val role: DailyStepRole,
    val pluginId: String,
    val quickReview: Boolean = false
)

data class TodayLessonPlan(
    val dayNumber: Int,
    val todayPluginId: String,
    val steps: List<DailySessionStep>,
    val completedStepsToday: Int,
    val completedToday: Boolean,
    val tomorrowPluginId: String
) {
    val totalSteps: Int get() = steps.size
    val nextStepIndex: Int
        get() = if (completedToday || steps.isEmpty()) {
            0
        } else {
            completedStepsToday.coerceIn(0, steps.lastIndex)
        }
}

/**
 * 每日 3 小节连播包（1 主新知 + 1 旧知闪回 + 1 跨岛甜点）+ 小单元螺旋交错课表：
 * - 每天只引入 1 个新概念，避免低龄幼儿工作记忆过载；
 * - 主课按 2 天左右一个小单元在「颜色岛 / 数字岛 / 逻辑岛」之间螺旋交替，告别连刷 8 天同类题；
 * - 单日 3 小节共约 6–8 分钟，第 3 节通关后自然衔接护眼休息仪式。
 */
object DailyCurriculum {
    const val COLOR_DAY_1_RED = "color_day1_red_apple"
    const val COLOR_DAY_2_YELLOW = "color_day2_yellow_banana"
    const val COLOR_REVIEW_RED_YELLOW = "color_review_red_yellow"
    const val COLOR_DAY_3_BLUE = "color_day3_blue_berry"
    const val COLOR_DAY_4_GREEN = "color_day4_green_pear"
    const val COLOR_DAY_5_ORANGE = "color_day5_orange_fruit"
    const val COLOR_APPLY_MIX = "color_mix_cauldron"
    const val COLOR_APPLY_DETECTIVE = "color_fruit_detective"

    const val NUMBER_DAY_1_ONE = "number_day1_one"
    const val NUMBER_DAY_2_TWO = "number_day2_two"
    const val NUMBER_DAY_3_THREE = "number_day3_three"
    const val NUMBER_REVIEW_1_3 = "number_review_1_3"
    const val NUMBER_DAY_4_FOUR = "number_day4_four"
    const val NUMBER_DAY_5_FIVE = "number_day5_five"
    const val NUMBER_APPLY_COMPARE = "number_compare_more"

    const val LOGIC_BIG = "logic_sort_big"
    const val LOGIC_MEDIUM_SMALL = "logic_sort_medium_small"
    const val LOGIC_LINEUP = "logic_sort_lineup"

    const val MUSIC_TREAT_INSTRUMENT = "music_instrument_quiz"

    /** 兼容早期版本的关卡 ID */
    private val LEGACY_IDS = mapOf(
        "number_day1_two" to NUMBER_DAY_2_TWO,
        "number_day2_three" to NUMBER_DAY_3_THREE,
        "number_day3_four" to NUMBER_DAY_4_FOUR
    )

    /**
     * 18 天小单元螺旋交错主课序列（每 2 天左右切换认知维度，穿插里程碑复习与应用）：
     * U1 暖色起步 -> U2 数量 1–2 -> U3 大小与红黄融合 -> U4 冷色扩充 ->
     * U5 数量 3 里程碑 -> U6 中小与混色 -> U7 橙色与数量 4–5 -> U8 综合应用毕业周
     */
    val ORDERED_LESSONS: List<String> = listOf(
        // Unit 1: 暖色起步 (Day 1–2)
        COLOR_DAY_1_RED,
        COLOR_DAY_2_YELLOW,
        // Unit 2: 数量启蒙 1–2 (Day 3–4)
        NUMBER_DAY_1_ONE,
        NUMBER_DAY_2_TWO,
        // Unit 3: 大小感知 & 红黄融合 (Day 5–6)
        LOGIC_BIG,
        COLOR_REVIEW_RED_YELLOW,
        // Unit 4: 冷色扩充 (Day 7–8)
        COLOR_DAY_3_BLUE,
        COLOR_DAY_4_GREEN,
        // Unit 5: 数量里程碑 3 (Day 9–10)
        NUMBER_DAY_3_THREE,
        NUMBER_REVIEW_1_3,
        // Unit 6: 逻辑进阶 & 魔法混色 (Day 11–12)
        LOGIC_MEDIUM_SMALL,
        COLOR_APPLY_MIX,
        // Unit 7: 橙色 & 数量进阶 4–5 (Day 13–15)
        COLOR_DAY_5_ORANGE,
        NUMBER_DAY_4_FOUR,
        NUMBER_DAY_5_FIVE,
        // Unit 8: 综合应用毕业周 (Day 16–18)
        LOGIC_LINEUP,
        NUMBER_APPLY_COMPARE,
        COLOR_APPLY_DETECTIVE
    )

    private data class DayPackSpec(
        val primaryId: String,
        val secondStep: Pair<DailyStepRole, String>,
        val thirdStep: Pair<DailyStepRole, String>
    )

    /**
     * 18 天逐日精排 3 小节配置：
     * - Day 1 尚无历史旧课，采用「主课剧场 → 音乐岛听音调剂 → 同日红苹果快测」夹心间隔法，零超纲概念；
     * - Day 2–18 严格遵循「1 主新知 → 1 已学旧课闪回(快测) → 1 跨岛甜点」，绝不提前考未学概念。
     */
    private val SPIRAL_DAY_PACKS: List<DayPackSpec> = listOf(
        // Day 1: 红苹果 -> 听音辨乐器 -> 红苹果间隔闪回
        DayPackSpec(
            primaryId = COLOR_DAY_1_RED,
            secondStep = DailyStepRole.CROSS_TREAT to MUSIC_TREAT_INSTRUMENT,
            thirdStep = DailyStepRole.FLASHBACK to COLOR_DAY_1_RED
        ),
        // Day 2: 黄香蕉 -> 闪回红苹果 -> 颜料魔法锅（红+黄混色初体验）
        DayPackSpec(
            primaryId = COLOR_DAY_2_YELLOW,
            secondStep = DailyStepRole.FLASHBACK to COLOR_DAY_1_RED,
            thirdStep = DailyStepRole.CROSS_TREAT to COLOR_APPLY_MIX
        ),
        // Day 3: 1只小羊 -> 闪回黄香蕉 -> 听音辨乐器
        DayPackSpec(
            primaryId = NUMBER_DAY_1_ONE,
            secondStep = DailyStepRole.FLASHBACK to COLOR_DAY_2_YELLOW,
            thirdStep = DailyStepRole.CROSS_TREAT to MUSIC_TREAT_INSTRUMENT
        ),
        // Day 4: 2只小羊 -> 闪回1只小羊 -> 红黄小复习
        DayPackSpec(
            primaryId = NUMBER_DAY_2_TWO,
            secondStep = DailyStepRole.FLASHBACK to NUMBER_DAY_1_ONE,
            thirdStep = DailyStepRole.CROSS_TREAT to COLOR_REVIEW_RED_YELLOW
        ),
        // Day 5: 认识大 -> 闪回2只小羊 -> 听音辨乐器
        DayPackSpec(
            primaryId = LOGIC_BIG,
            secondStep = DailyStepRole.FLASHBACK to NUMBER_DAY_2_TWO,
            thirdStep = DailyStepRole.CROSS_TREAT to MUSIC_TREAT_INSTRUMENT
        ),
        // Day 6: 红黄小复习 -> 闪回认识大 -> 颜料魔法锅
        DayPackSpec(
            primaryId = COLOR_REVIEW_RED_YELLOW,
            secondStep = DailyStepRole.FLASHBACK to LOGIC_BIG,
            thirdStep = DailyStepRole.CROSS_TREAT to COLOR_APPLY_MIX
        ),
        // Day 7: 蓝莓 -> 闪回1只小羊 -> 听音辨乐器
        DayPackSpec(
            primaryId = COLOR_DAY_3_BLUE,
            secondStep = DailyStepRole.FLASHBACK to NUMBER_DAY_1_ONE,
            thirdStep = DailyStepRole.CROSS_TREAT to MUSIC_TREAT_INSTRUMENT
        ),
        // Day 8: 绿梨 -> 闪回蓝莓 -> 颜料魔法锅
        DayPackSpec(
            primaryId = COLOR_DAY_4_GREEN,
            secondStep = DailyStepRole.FLASHBACK to COLOR_DAY_3_BLUE,
            thirdStep = DailyStepRole.CROSS_TREAT to COLOR_APPLY_MIX
        ),
        // Day 9: 3只小羊 -> 闪回绿梨 -> 听音辨乐器
        DayPackSpec(
            primaryId = NUMBER_DAY_3_THREE,
            secondStep = DailyStepRole.FLASHBACK to COLOR_DAY_4_GREEN,
            thirdStep = DailyStepRole.CROSS_TREAT to MUSIC_TREAT_INSTRUMENT
        ),
        // Day 10: 1到3小复习 -> 闪回认识大 -> 红黄小复习
        DayPackSpec(
            primaryId = NUMBER_REVIEW_1_3,
            secondStep = DailyStepRole.FLASHBACK to LOGIC_BIG,
            thirdStep = DailyStepRole.CROSS_TREAT to COLOR_REVIEW_RED_YELLOW
        ),
        // Day 11: 中和小 -> 闪回3只小羊 -> 听音辨乐器
        DayPackSpec(
            primaryId = LOGIC_MEDIUM_SMALL,
            secondStep = DailyStepRole.FLASHBACK to NUMBER_DAY_3_THREE,
            thirdStep = DailyStepRole.CROSS_TREAT to MUSIC_TREAT_INSTRUMENT
        ),
        // Day 12: 颜料魔法锅 -> 闪回中和小 -> 1到3小复习
        DayPackSpec(
            primaryId = COLOR_APPLY_MIX,
            secondStep = DailyStepRole.FLASHBACK to LOGIC_MEDIUM_SMALL,
            thirdStep = DailyStepRole.CROSS_TREAT to NUMBER_REVIEW_1_3
        ),
        // Day 13: 橙色橘子 -> 闪回蓝莓 -> 听音辨乐器
        DayPackSpec(
            primaryId = COLOR_DAY_5_ORANGE,
            secondStep = DailyStepRole.FLASHBACK to COLOR_DAY_3_BLUE,
            thirdStep = DailyStepRole.CROSS_TREAT to MUSIC_TREAT_INSTRUMENT
        ),
        // Day 14: 4只小羊 -> 闪回橙色橘子 -> 颜料魔法锅
        DayPackSpec(
            primaryId = NUMBER_DAY_4_FOUR,
            secondStep = DailyStepRole.FLASHBACK to COLOR_DAY_5_ORANGE,
            thirdStep = DailyStepRole.CROSS_TREAT to COLOR_APPLY_MIX
        ),
        // Day 15: 5只小羊 -> 闪回4只小羊 -> 听音辨乐器
        DayPackSpec(
            primaryId = NUMBER_DAY_5_FIVE,
            secondStep = DailyStepRole.FLASHBACK to NUMBER_DAY_4_FOUR,
            thirdStep = DailyStepRole.CROSS_TREAT to MUSIC_TREAT_INSTRUMENT
        ),
        // Day 16: 大中小排队 -> 闪回5只小羊 -> 比一比谁更多
        DayPackSpec(
            primaryId = LOGIC_LINEUP,
            secondStep = DailyStepRole.FLASHBACK to NUMBER_DAY_5_FIVE,
            thirdStep = DailyStepRole.CROSS_TREAT to NUMBER_APPLY_COMPARE
        ),
        // Day 17: 比一比谁更多 -> 闪回大中小排队 -> 听音辨乐器
        DayPackSpec(
            primaryId = NUMBER_APPLY_COMPARE,
            secondStep = DailyStepRole.FLASHBACK to LOGIC_LINEUP,
            thirdStep = DailyStepRole.CROSS_TREAT to MUSIC_TREAT_INSTRUMENT
        ),
        // Day 18: 果子小侦探 -> 闪回比一比谁更多 -> 大中小排队
        DayPackSpec(
            primaryId = COLOR_APPLY_DETECTIVE,
            secondStep = DailyStepRole.FLASHBACK to NUMBER_APPLY_COMPARE,
            thirdStep = DailyStepRole.CROSS_TREAT to LOGIC_LINEUP
        )
    )

    fun canonicalId(pluginId: String): String = LEGACY_IDS[pluginId] ?: pluginId

    fun isDailyPlugin(pluginId: String): Boolean = canonicalId(pluginId) in ORDERED_LESSONS

    /**
     * Whether finishing this playlist step should mark [stepPluginId] as a learned daily lesson.
     * Music treats sit off the path and may be marked played. A later primary reused as today's
     * dessert (mix, review, compare…) must not count as already learned, or that later day is skipped.
     */
    fun recordsAsCompletedLesson(stepPluginId: String, primaryPluginId: String): Boolean {
        val stepIdx = ORDERED_LESSONS.indexOf(canonicalId(stepPluginId))
        if (stepIdx < 0) return true
        val primaryIdx = ORDERED_LESSONS.indexOf(canonicalId(primaryPluginId))
        if (primaryIdx < 0) return true
        return stepIdx <= primaryIdx
    }

    /** FLASHBACK always skips the long first-meet intro. A CROSS_TREAT does too once that game already appeared on an earlier day. */
    private fun shouldQuickReview(role: DailyStepRole, pluginId: String, dayIdx: Int): Boolean {
        if (role == DailyStepRole.FLASHBACK) return true
        if (role != DailyStepRole.CROSS_TREAT) return false
        val id = canonicalId(pluginId)
        for (i in 0 until dayIdx) {
            val spec = SPIRAL_DAY_PACKS[i]
            if (canonicalId(spec.primaryId) == id) return true
            if (canonicalId(spec.secondStep.second) == id) return true
            if (canonicalId(spec.thirdStep.second) == id) return true
        }
        return false
    }

    /** 构建指定课序（0..17）对应的 3 小节连播列表 */
    fun stepsForLessonIndex(lessonIndex: Int): List<DailySessionStep> {
        val safeIdx = lessonIndex.coerceIn(0, SPIRAL_DAY_PACKS.lastIndex)
        val spec = SPIRAL_DAY_PACKS[safeIdx]
        return listOf(
            DailySessionStep(
                stepIndex = 0,
                role = DailyStepRole.NEW_CONCEPT,
                pluginId = spec.primaryId,
                quickReview = false
            ),
            DailySessionStep(
                stepIndex = 1,
                role = spec.secondStep.first,
                pluginId = spec.secondStep.second,
                quickReview = shouldQuickReview(spec.secondStep.first, spec.secondStep.second, safeIdx)
            ),
            DailySessionStep(
                stepIndex = 2,
                role = spec.thirdStep.first,
                pluginId = spec.thirdStep.second,
                quickReview = shouldQuickReview(spec.thirdStep.first, spec.thirdStep.second, safeIdx)
            )
        )
    }

    /** True when this lesson comes after the next one the child has not finished. */
    fun isAhead(pluginId: String, completedPlugins: Set<String>): Boolean {
        val id = canonicalId(pluginId)
        val index = ORDERED_LESSONS.indexOf(id)
        if (index < 0) return false
        val done = completedPlugins.map { canonicalId(it) }.toSet()
        val firstOpen = ORDERED_LESSONS.indexOfFirst { it !in done }
        return firstOpen >= 0 && index > firstOpen
    }

    fun currentDateKey(nowMillis: Long = System.currentTimeMillis()): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(nowMillis))

    fun resolveTodayPlan(
        completedPlugins: Set<String>,
        lastDailyDate: String?,
        lastDailyPluginId: String?,
        lastDailyStepsDone: Int = 0,
        todayDate: String = currentDateKey()
    ): TodayLessonPlan {
        val list = ORDERED_LESSONS
        val done = completedPlugins.map { canonicalId(it) }.toSet()
        val lastId = lastDailyPluginId?.let { canonicalId(it) }

        if (lastDailyDate == todayDate && lastId != null && lastId in list) {
            val idx = list.indexOf(lastId)
            val steps = stepsForLessonIndex(idx)
            val clampedStepsDone = lastDailyStepsDone.coerceIn(0, steps.size)
            val isPackComplete = clampedStepsDone >= steps.size
            val nextTomorrow = list.firstOrNull { it !in done && it != lastId }
                ?: list[(idx + 1) % list.size]
            return TodayLessonPlan(
                dayNumber = idx + 1,
                todayPluginId = lastId,
                steps = steps,
                completedStepsToday = clampedStepsDone,
                completedToday = isPackComplete,
                tomorrowPluginId = nextTomorrow
            )
        }

        val firstUnfinishedIdx = list.indexOfFirst { it !in done }
        val targetIdx = if (firstUnfinishedIdx >= 0) {
            firstUnfinishedIdx
        } else {
            val daySeed = todayDate.filter { it.isDigit() }.toIntOrNull() ?: 0
            daySeed % list.size
        }
        val todayId = list[targetIdx]
        val steps = stepsForLessonIndex(targetIdx)
        val remainingAfterToday = list.drop(targetIdx + 1).firstOrNull { it !in done }
            ?: list[(targetIdx + 1) % list.size]
        return TodayLessonPlan(
            dayNumber = targetIdx + 1,
            todayPluginId = todayId,
            steps = steps,
            completedStepsToday = 0,
            completedToday = false,
            tomorrowPluginId = remainingAfterToday
        )
    }
}
