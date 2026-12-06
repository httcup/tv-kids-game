package com.example.tvgame.data

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class TodayLessonPlan(
    val dayNumber: Int,
    val todayPluginId: String,
    val completedToday: Boolean,
    val tomorrowPluginId: String
)

/**
 * One new idea per day, in a fixed order. A finished lesson stays today's lesson until the next
 * calendar day, then the path advances. Later lessons stay playable; the hub asks before starting one.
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

    /** Old ids from the first daily path, so a child who already learned them stays on that lesson. */
    private val LEGACY_IDS = mapOf(
        "number_day1_two" to NUMBER_DAY_2_TWO,
        "number_day2_three" to NUMBER_DAY_3_THREE,
        "number_day3_four" to NUMBER_DAY_4_FOUR
    )

    val ORDERED_LESSONS: List<String> = listOf(
        COLOR_DAY_1_RED,
        COLOR_DAY_2_YELLOW,
        COLOR_REVIEW_RED_YELLOW,
        COLOR_DAY_3_BLUE,
        COLOR_DAY_4_GREEN,
        COLOR_DAY_5_ORANGE,
        COLOR_APPLY_MIX,
        COLOR_APPLY_DETECTIVE,
        NUMBER_DAY_1_ONE,
        NUMBER_DAY_2_TWO,
        NUMBER_DAY_3_THREE,
        NUMBER_REVIEW_1_3,
        NUMBER_DAY_4_FOUR,
        NUMBER_DAY_5_FIVE,
        NUMBER_APPLY_COMPARE,
        LOGIC_BIG,
        LOGIC_MEDIUM_SMALL,
        LOGIC_LINEUP
    )

    fun canonicalId(pluginId: String): String = LEGACY_IDS[pluginId] ?: pluginId

    fun isDailyPlugin(pluginId: String): Boolean = canonicalId(pluginId) in ORDERED_LESSONS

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
        todayDate: String = currentDateKey()
    ): TodayLessonPlan {
        val list = ORDERED_LESSONS
        val done = completedPlugins.map { canonicalId(it) }.toSet()
        val lastId = lastDailyPluginId?.let { canonicalId(it) }
        if (lastDailyDate == todayDate && lastId != null && lastId in list) {
            val idx = list.indexOf(lastId)
            val nextTomorrow = list.firstOrNull { it !in done && it != lastId }
                ?: list[(idx + 1) % list.size]
            return TodayLessonPlan(
                dayNumber = idx + 1,
                todayPluginId = lastId,
                completedToday = lastId in done,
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
        val remainingAfterToday = list.drop(targetIdx + 1).firstOrNull { it !in done }
            ?: list[(targetIdx + 1) % list.size]
        return TodayLessonPlan(
            dayNumber = targetIdx + 1,
            todayPluginId = todayId,
            completedToday = false,
            tomorrowPluginId = remainingAfterToday
        )
    }
}
