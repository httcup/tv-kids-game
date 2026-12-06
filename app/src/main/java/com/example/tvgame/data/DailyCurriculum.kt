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
 * 「每天一个认知 · 先认 → 再跟 → 再测」课程序列与按自然日推进调度：
 * - 每天主推 1 个单一认知目标（如第 1 天：红色的苹果 → 第 2 天：黄色的香蕉 → 第 3 天：蓝色的蓝莓…）
 * - 当天学完后，今日卡片标记「今日已学 ★」并预告明天的认知目标，同一天内不强行塞入新概念（可随时重温）
 * - 次日自然日切换（todayDate 变化）后，自动推进到下一个未学认知目标
 */
object DailyCurriculum {
    const val COLOR_DAY_1_RED = "color_day1_red_apple"
    const val COLOR_DAY_2_YELLOW = "color_day2_yellow_banana"
    const val COLOR_DAY_3_BLUE = "color_day3_blue_berry"
    const val COLOR_DAY_4_GREEN = "color_day4_green_pear"
    const val COLOR_DAY_5_ORANGE = "color_day5_orange_fruit"

    const val NUMBER_DAY_1_TWO = "number_day1_two"
    const val NUMBER_DAY_2_THREE = "number_day2_three"
    const val NUMBER_DAY_3_FOUR = "number_day3_four"

    val ORDERED_DAILY_PLUGINS: List<String> = listOf(
        COLOR_DAY_1_RED,
        COLOR_DAY_2_YELLOW,
        COLOR_DAY_3_BLUE,
        COLOR_DAY_4_GREEN,
        COLOR_DAY_5_ORANGE,
        NUMBER_DAY_1_TWO,
        NUMBER_DAY_2_THREE,
        NUMBER_DAY_3_FOUR
    )

    fun isDailyPlugin(pluginId: String): Boolean = pluginId in ORDERED_DAILY_PLUGINS

    fun currentDateKey(nowMillis: Long = System.currentTimeMillis()): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(nowMillis))

    fun resolveTodayPlan(
        completedPlugins: Set<String>,
        lastDailyDate: String?,
        lastDailyPluginId: String?,
        todayDate: String = currentDateKey()
    ): TodayLessonPlan {
        val list = ORDERED_DAILY_PLUGINS
        if (lastDailyDate == todayDate && lastDailyPluginId != null && lastDailyPluginId in list) {
            val idx = list.indexOf(lastDailyPluginId)
            val nextTomorrow = list.firstOrNull { it !in completedPlugins && it != lastDailyPluginId }
                ?: list[(idx + 1) % list.size]
            return TodayLessonPlan(
                dayNumber = idx + 1,
                todayPluginId = lastDailyPluginId,
                completedToday = true,
                tomorrowPluginId = nextTomorrow
            )
        }

        val firstUnfinishedIdx = list.indexOfFirst { it !in completedPlugins }
        val targetIdx = if (firstUnfinishedIdx >= 0) {
            firstUnfinishedIdx
        } else {
            val daySeed = todayDate.filter { it.isDigit() }.toIntOrNull() ?: 0
            daySeed % list.size
        }
        val todayId = list[targetIdx]
        val remainingAfterToday = list.drop(targetIdx + 1).firstOrNull { it !in completedPlugins }
            ?: list[(targetIdx + 1) % list.size]
        return TodayLessonPlan(
            dayNumber = targetIdx + 1,
            todayPluginId = todayId,
            completedToday = false,
            tomorrowPluginId = remainingAfterToday
        )
    }
}
