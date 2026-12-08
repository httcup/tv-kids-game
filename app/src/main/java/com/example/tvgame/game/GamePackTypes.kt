package com.example.tvgame.game

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.tvgame.audio.VoiceCue
import com.example.tvgame.i18n.LocalizedText

enum class NumberQuestionMode {
    /** One-to-one animated counting + cardinality card. Does not award a star. */
    INTRO,
    /** Guided number selection with progressive scaffolding fading. Awards a star. */
    PRACTICE,
    /** Independent counting & recall quiz (with dynamic rescue after repeated misses). Awards a star. */
    QUIZ
}

data class NumberQuestion(
    val id: Int,
    val sheepCount: Int,
    val options: List<Int>,
    val mode: NumberQuestionMode = NumberQuestionMode.QUIZ,
    val promptText: LocalizedText? = null,
    val spokenPrompt: LocalizedText? = null,
    val promptAudioKey: String? = null
) {
    val awardsStar: Boolean get() = mode != NumberQuestionMode.INTRO
}

data class NumberCountChapter(
    val title: LocalizedText,
    val questions: List<NumberQuestion>
)

enum class MoreSide { LEFT, RIGHT }

data class NumberCompareRound(
    val id: Int,
    val leftCount: Int,
    val rightCount: Int
) {
    val correctSide: MoreSide = if (leftCount >= rightCount) MoreSide.LEFT else MoreSide.RIGHT
}

enum class BearSize(
    val label: LocalizedText,
    val slotLabel: LocalizedText,
    val dollSize: Dp,
    val bearAudioKey: String,
    val slotAudioKey: String
) {
    LARGE(
        LocalizedText("大熊", "Big Bear", "おおきいくま", "큰 곰", "Oso grande", "Grand ours"),
        LocalizedText("大位置", "Big", "だい", "큰 자리", "Grande", "Grand"),
        104.dp,
        bearAudioKey = "logic_opt_bear_large",
        slotAudioKey = "logic_opt_slot_large"
    ),
    MEDIUM(
        LocalizedText("中熊", "Medium Bear", "ちゅうくらいのくま", "중간 곰", "Oso mediano", "Ours moyen"),
        LocalizedText("中位置", "Medium", "ちゅう", "중간 자리", "Mediano", "Moyen"),
        82.dp,
        bearAudioKey = "logic_opt_bear_medium",
        slotAudioKey = "logic_opt_slot_medium"
    ),
    SMALL(
        LocalizedText("小熊", "Small Bear", "ちいさいくま", "작은 곰", "Oso pequeño", "Petit ours"),
        LocalizedText("小位置", "Small", "しょう", "작은 자리", "Pequeño", "Petit"),
        62.dp,
        bearAudioKey = "logic_opt_bear_small",
        slotAudioKey = "logic_opt_slot_small"
    )
}

data class SortRound(
    val id: Int,
    val bodyColor: Color,
    val bellyColor: Color,
    val initialOrder: List<BearSize>,
    val promptTitle: LocalizedText? = null,
    val spokenPrompt: LocalizedText? = null,
    val promptAudioKey: String? = null
)

data class PaintChoice(
    val id: String,
    val nameZh: String,
    val nameEn: String,
    val color: Color,
    val audioKey: String? = null
) {
    fun name(lang: com.example.tvgame.i18n.AppLanguage): String =
        if (lang == com.example.tvgame.i18n.AppLanguage.ZH) nameZh else nameEn
}

data class ColorMixRound(
    val id: Int,
    val leftNameZh: String,
    val leftNameEn: String,
    val leftColor: Color,
    val rightNameZh: String,
    val rightNameEn: String,
    val rightColor: Color,
    val resultId: String,
    val resultColor: Color,
    val voiceCue: VoiceCue,
    val options: List<PaintChoice>
) {
    fun leftName(lang: com.example.tvgame.i18n.AppLanguage): String =
        if (lang == com.example.tvgame.i18n.AppLanguage.ZH) leftNameZh else leftNameEn
    fun rightName(lang: com.example.tvgame.i18n.AppLanguage): String =
        if (lang == com.example.tvgame.i18n.AppLanguage.ZH) rightNameZh else rightNameEn
}
