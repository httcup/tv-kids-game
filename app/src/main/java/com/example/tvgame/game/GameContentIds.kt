package com.example.tvgame.game

/**
 * 各选关插件对应的 manifest 相对路径（外置 content/ 与 assets/ 共用）。
 */
object GameContentIds {
    const val COLOR_MATCH_L1 = "color_match_level1_manifest.json"
    const val COLOR_MATCH_L2 = "color_match_level2_manifest.json"
    const val COLOR_DETECTIVE = "color_match_detective_manifest.json"
    const val NUMBER_COUNT = "number_sheep_count_manifest.json"
    const val NUMBER_COMPARE = "number_compare_more_manifest.json"
    const val LOGIC_BEAR_SORT = "logic_bear_sort_manifest.json"
    const val COLOR_MIX = "color_mix_cauldron_manifest.json"
    const val MUSIC_QUIZ = "music_instrument_quiz_manifest.json"

    val ALL_BUILTIN_MANIFESTS = setOf(
        COLOR_MATCH_L1,
        COLOR_MATCH_L2,
        COLOR_DETECTIVE,
        NUMBER_COUNT,
        NUMBER_COMPARE,
        LOGIC_BEAR_SORT,
        COLOR_MIX,
        MUSIC_QUIZ
    )
}

enum class ExternalGameType {
    COLOR_MATCH,
    NUMBER_COUNT,
    NUMBER_COMPARE,
    LOGIC_BEAR_SORT,
    COLOR_MIX,
    MUSIC_LISTEN;

    companion object {
        fun fromJson(value: String): ExternalGameType? = when (value.lowercase()) {
            "color_match" -> COLOR_MATCH
            "number_count", "number_sheep_count" -> NUMBER_COUNT
            "number_compare", "number_compare_more" -> NUMBER_COMPARE
            "logic_bear_sort", "logic_sort" -> LOGIC_BEAR_SORT
            "color_mix", "color_mix_cauldron" -> COLOR_MIX
            "music_listen", "music_instrument_quiz" -> MUSIC_LISTEN
            else -> null
        }
    }
}

data class ExternalGamePluginMeta(
    val pluginId: String,
    val gameType: ExternalGameType,
    val categoryId: String,
    val manifestRelativePath: String,
    val ageRange: IntRange,
    val title: com.example.tvgame.i18n.LocalizedText,
    val subtitle: com.example.tvgame.i18n.LocalizedText,
    val levelTitle: com.example.tvgame.i18n.LocalizedText
)
