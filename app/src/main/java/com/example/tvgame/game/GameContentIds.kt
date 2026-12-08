package com.example.tvgame.game

/**
 * 各选关插件对应的 manifest 相对路径（外置 content/ 与 assets/ 共用）。
 */
object GameContentIds {
    const val COLOR_MATCH_L1 = "color_match_level1_manifest.json"
    const val COLOR_MATCH_L2 = "color_match_level2_manifest.json"
    const val COLOR_DETECTIVE = "color_match_detective_manifest.json"

    const val COLOR_DAILY_RED = "color_daily_red_manifest.json"
    const val COLOR_DAILY_YELLOW = "color_daily_yellow_manifest.json"
    const val COLOR_DAILY_BLUE = "color_daily_blue_manifest.json"
    const val COLOR_DAILY_GREEN = "color_daily_green_manifest.json"
    const val COLOR_DAILY_ORANGE = "color_daily_orange_manifest.json"
    const val COLOR_DAILY_PURPLE = "color_daily_purple_manifest.json"
    const val COLOR_DAILY_PINK = "color_daily_pink_manifest.json"
    const val COLOR_REVIEW_RED_YELLOW = "color_review_red_yellow_manifest.json"
    const val COLOR_REVIEW_PURPLE_PINK = "color_review_purple_pink_manifest.json"
    const val COLOR_RAINBOW_SEVEN = "color_rainbow_seven_manifest.json"

    const val NUMBER_COUNT = "number_sheep_count_manifest.json"
    const val NUMBER_DAILY_1 = "number_daily_1_manifest.json"
    const val NUMBER_DAILY_2 = "number_daily_2_manifest.json"
    const val NUMBER_DAILY_3 = "number_daily_3_manifest.json"
    const val NUMBER_REVIEW_1_3 = "number_review_1_3_manifest.json"
    const val NUMBER_DAILY_4 = "number_daily_4_manifest.json"
    const val NUMBER_DAILY_5 = "number_daily_5_manifest.json"
    const val NUMBER_DAILY_6_7 = "number_daily_6_7_manifest.json"
    const val NUMBER_DAILY_8_9 = "number_daily_8_9_manifest.json"
    const val NUMBER_DAILY_10 = "number_daily_10_manifest.json"

    const val NUMBER_COMPARE = "number_compare_more_manifest.json"
    const val NUMBER_COMPARE_CHALLENGE = "number_compare_challenge_manifest.json"
    const val LOGIC_BEAR_SORT = "logic_bear_sort_manifest.json"
    const val COLOR_MIX = "color_mix_cauldron_manifest.json"
    const val COLOR_MIX_MASTER = "color_mix_master_manifest.json"
    const val MUSIC_QUIZ = "music_instrument_quiz_manifest.json"
    const val MUSIC_FOREST_CONCERT = "music_forest_concert_manifest.json"

    val ALL_BUILTIN_MANIFESTS = setOf(
        COLOR_MATCH_L1,
        COLOR_MATCH_L2,
        COLOR_DETECTIVE,
        COLOR_DAILY_RED,
        COLOR_DAILY_YELLOW,
        COLOR_DAILY_BLUE,
        COLOR_DAILY_GREEN,
        COLOR_DAILY_ORANGE,
        COLOR_DAILY_PURPLE,
        COLOR_DAILY_PINK,
        COLOR_REVIEW_RED_YELLOW,
        COLOR_REVIEW_PURPLE_PINK,
        COLOR_RAINBOW_SEVEN,
        NUMBER_COUNT,
        NUMBER_DAILY_1,
        NUMBER_DAILY_2,
        NUMBER_DAILY_3,
        NUMBER_REVIEW_1_3,
        NUMBER_DAILY_4,
        NUMBER_DAILY_5,
        NUMBER_DAILY_6_7,
        NUMBER_DAILY_8_9,
        NUMBER_DAILY_10,
        NUMBER_COMPARE,
        NUMBER_COMPARE_CHALLENGE,
        LOGIC_BEAR_SORT,
        COLOR_MIX,
        COLOR_MIX_MASTER,
        MUSIC_QUIZ,
        MUSIC_FOREST_CONCERT
    )
}

enum class ExternalGameType {
    COLOR_MATCH,
    NUMBER_COUNT,
    NUMBER_COMPARE,
    LOGIC_BEAR_SORT,
    COLOR_MIX,
    MUSIC_LISTEN,
    ANIMAL_WORLD,
    VEHICLE_TOWN,
    DINO_WORLD,
    VEGGIE_GARDEN,
    WEATHER_SEASONS;

    companion object {
        fun fromJson(value: String): ExternalGameType? = when (value.lowercase()) {
            "color_match" -> COLOR_MATCH
            "number_count", "number_sheep_count" -> NUMBER_COUNT
            "number_compare", "number_compare_more" -> NUMBER_COMPARE
            "logic_bear_sort", "logic_sort" -> LOGIC_BEAR_SORT
            "color_mix", "color_mix_cauldron" -> COLOR_MIX
            "music_listen", "music_instrument_quiz" -> MUSIC_LISTEN
            "animal_world", "animal" -> ANIMAL_WORLD
            "vehicle_town", "vehicle" -> VEHICLE_TOWN
            "dino_world", "dino" -> DINO_WORLD
            "veggie_garden", "garden" -> VEGGIE_GARDEN
            "weather_seasons", "weather" -> WEATHER_SEASONS
            else -> null
        }
    }
}

data class ExternalIslandMeta(
    val id: String,
    val title: com.example.tvgame.i18n.LocalizedText,
    val subtitle: com.example.tvgame.i18n.LocalizedText,
    val voicePrompt: com.example.tvgame.i18n.LocalizedText,
    val voiceRawKey: String,
    val hubWelcomeVoice: com.example.tvgame.i18n.LocalizedText? = null,
    val hubWelcomeRawKey: String,
    val accentColorHex: String = "#4F5BD5",
    val depthColorHex: String = "#2E358F",
    val iconToken: String? = null,
    val order: Int = 100
)

data class ExternalGamePluginMeta(
    val pluginId: String,
    val gameType: ExternalGameType,
    val categoryId: String,
    val manifestRelativePath: String,
    val ageRange: IntRange,
    val title: com.example.tvgame.i18n.LocalizedText,
    val subtitle: com.example.tvgame.i18n.LocalizedText,
    val levelTitle: com.example.tvgame.i18n.LocalizedText,
    val iconToken: String? = null,
    val rewardStickerOverride: com.example.tvgame.data.StickerId? = null
)
