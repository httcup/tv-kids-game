package com.example.tvgame.game

import com.example.tvgame.i18n.AppLanguage
import com.example.tvgame.i18n.LocalizedText

/**
 * JSON 题库按章节编排：每章包含标题与连续题目，用于顶栏展示与内容拆分维护。
 */
data class ColorMatchChapter(
    val id: String,
    val title: LocalizedText,
    val questions: List<ColorQuestion>
)

data class ColorMatchPack(
    val packId: String,
    val chapters: List<ColorMatchChapter>
) {
    val allQuestions: List<ColorQuestion> = chapters.flatMap { it.questions }
    val scoredQuestionCount: Int = allQuestions.count { it.awardsStar }
    val hasTutorialStages: Boolean = allQuestions.any { it.mode != ColorQuestionMode.QUIZ }

    fun playableQuestions(skipIntro: Boolean): List<ColorQuestion> =
        if (skipIntro) {
            allQuestions.filter { it.mode != ColorQuestionMode.INTRO }.ifEmpty { allQuestions }
        } else {
            allQuestions
        }

    fun chapterForQuestion(question: ColorQuestion): ColorMatchChapter? =
        chapters.firstOrNull { chapter -> chapter.questions.any { it === question } }
            ?: chapters.firstOrNull { chapter -> chapter.questions.any { it.id == question.id } }
}

/**
 * 「看」阶段的两拍递进：
 * - [FIRST_MEET]：蒙氏孤立属性（仅展示纯色圆盘 + 目标果子，无干扰物，建立「色↔物」纯粹连接）
 * - [CONTRAST_LOOK]：正反对比辨析（目标果子保持大尺寸高亮打 ✓，旁侧对比果子缩小柔化打 ✕）
 */
enum class IntroLookKind {
    FIRST_MEET,
    CONTRAST_LOOK
}

/**
 * 「跟 → 测」阶段的脚手架渐隐（Scaffolding Fading）：
 * - [FULL_GUIDE]：强示范跟做（干扰卡半透明柔化，目标卡上方弹跳箭头 + 目标色光环）
 * - [FADING_GUIDE]：半引导移焦（恢复卡片等亮，目标卡保留轻巧圆点提示标，练习方向键移焦）
 * - [NONE]：独立测验（零提示等权卡片；若连续选错 >= 2 次可触发动态扶一把提示）
 */
enum class PracticeScaffold {
    FULL_GUIDE,
    FADING_GUIDE,
    NONE
}

/** True when this beat is the second consecutive intro of the same fruit/color. */
fun isSecondIntroLook(questions: List<ColorQuestion>, index: Int): Boolean {
    val current = questions.getOrNull(index) ?: return false
    val previous = questions.getOrNull(index - 1) ?: return false
    return current.mode == ColorQuestionMode.INTRO &&
        previous.mode == ColorQuestionMode.INTRO &&
        current.correctOptionId == previous.correctOptionId
}

fun introLookKind(questions: List<ColorQuestion>, index: Int): IntroLookKind {
    val current = questions.getOrNull(index) ?: return IntroLookKind.FIRST_MEET
    val hasDistractor = current.options.any { it.id != current.correctOptionId }
    return if (isSecondIntroLook(questions, index) && hasDistractor) {
        IntroLookKind.CONTRAST_LOOK
    } else {
        IntroLookKind.FIRST_MEET
    }
}

fun practiceScaffoldFor(questions: List<ColorQuestion>, index: Int): PracticeScaffold {
    val current = questions.getOrNull(index) ?: return PracticeScaffold.NONE
    return when (current.mode) {
        ColorQuestionMode.INTRO -> PracticeScaffold.NONE
        ColorQuestionMode.PRACTICE -> {
            val previous = questions.getOrNull(index - 1)
            val isFollowUpSameColor = previous != null &&
                previous.mode == ColorQuestionMode.PRACTICE &&
                previous.correctOptionId == current.correctOptionId
            if (isFollowUpSameColor) PracticeScaffold.FADING_GUIDE else PracticeScaffold.FULL_GUIDE
        }
        ColorQuestionMode.QUIZ -> {
            if (current.showGuideHint) PracticeScaffold.FADING_GUIDE else PracticeScaffold.NONE
        }
    }
}

/**
 * 动态最近发展区兜底：在无提示小测验中，连续答错 2 次及以上自动亮起温和指路提示，保护低龄幼儿自信心。
 */
fun shouldShowRescueHint(scaffold: PracticeScaffold, wrongAttemptsOnCurrent: Int): Boolean =
    scaffold == PracticeScaffold.NONE && wrongAttemptsOnCurrent >= 2

/**
 * 具名温柔纠错反馈：先肯定并告诉宝宝刚才点到的是什么颜色/果子，再温和引导寻找目标颜色。
 */
fun buildGentleColorRetryMessage(
    language: AppLanguage,
    pickedOption: ColorOption,
    targetColorName: LocalizedText
): String {
    val pickedLabel = pickedOption.spokenLabel.get(language)
    val targetColor = targetColorName.get(language)
    return when (language) {
        AppLanguage.ZH -> "那是${pickedLabel}哦，再找找${targetColor}的果子吧！"
        AppLanguage.ZH_TW -> "那是${pickedLabel}喔，再找找${targetColor}的果子吧！"
        AppLanguage.EN -> "That's the $pickedLabel. Let's find the $targetColor fruit!"
        AppLanguage.JA -> "それは${pickedLabel}だよ。${targetColor}のくだものをさがそう！"
        AppLanguage.KO -> "그건 ${pickedLabel}예요. ${targetColor} 과일을 찾아봐요!"
        AppLanguage.ES -> "Esa es $pickedLabel. ¡Busca la fruta de color $targetColor!"
        AppLanguage.FR -> "Ça, c'est $pickedLabel. Cherche le fruit $targetColor !"
        AppLanguage.VI -> "Đó là $pickedLabel. Bé tìm quả màu $targetColor nhé!"
        AppLanguage.PT -> "Essa é $pickedLabel. Vamos achar a fruta $targetColor!"
    }
}
