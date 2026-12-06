package com.example.tvgame.game

import com.example.tvgame.i18n.AppLanguage

/**
 * 数字岛·数小羊「看 → 跟 → 测」教学编排与脚手架计算：
 * - 「看」([NumberQuestionMode.INTRO])：逐只点亮欢跳点数（一一对应原则）→ 汇总基数卡片（基数原则），不计星
 * - 「跟」([NumberQuestionMode.PRACTICE])：首题强引导（2选1 + 弱化干扰 + 弹跳箭头），次题半引导移焦（恢复双卡等亮 + 目标移至右侧练方向键）
 * - 「测」([NumberQuestionMode.QUIZ])：三选一独立数数，支持具名多/少对比纠错与连续 2 次答错自动浮现羊群序号 + 指路箭头兜底
 */
data class NumberCountLessonPack(
    val chapters: List<NumberCountChapter>
) {
    val allQuestions: List<NumberQuestion> = chapters.flatMap { it.questions }
    val scoredQuestionCount: Int = allQuestions.count { it.awardsStar }
    val hasTutorialStages: Boolean = allQuestions.any { it.mode != NumberQuestionMode.QUIZ }

    fun playableQuestions(skipIntro: Boolean): List<NumberQuestion> =
        if (skipIntro) {
            allQuestions.filter { it.mode != NumberQuestionMode.INTRO }.ifEmpty { allQuestions }
        } else {
            allQuestions
        }

    fun chapterForQuestion(question: NumberQuestion): NumberCountChapter? =
        chapters.firstOrNull { chapter -> chapter.questions.any { it === question } }
            ?: chapters.firstOrNull { chapter -> chapter.questions.any { it.id == question.id } }
}

fun parseNumberQuestionMode(raw: String?): NumberQuestionMode = when (raw?.trim()?.lowercase()) {
    "intro", "look", "watch" -> NumberQuestionMode.INTRO
    "practice", "follow", "guide" -> NumberQuestionMode.PRACTICE
    else -> NumberQuestionMode.QUIZ
}

fun numberPracticeScaffoldFor(questions: List<NumberQuestion>, index: Int): PracticeScaffold {
    val current = questions.getOrNull(index) ?: return PracticeScaffold.NONE
    return when (current.mode) {
        NumberQuestionMode.INTRO -> PracticeScaffold.NONE
        NumberQuestionMode.PRACTICE -> {
            val previous = questions.getOrNull(index - 1)
            val isSecondPractice = previous != null && previous.mode == NumberQuestionMode.PRACTICE
            if (isSecondPractice) PracticeScaffold.FADING_GUIDE else PracticeScaffold.FULL_GUIDE
        }
        NumberQuestionMode.QUIZ -> PracticeScaffold.NONE
    }
}

fun shouldShowNumberRescue(scaffold: PracticeScaffold, wrongAttemptsOnCurrent: Int): Boolean =
    scaffold == PracticeScaffold.NONE && wrongAttemptsOnCurrent >= 2

/**
 * 幼儿数感具名纠错：先点明刚选的数字是几，再结合「还没数完（选小了）」或「数多啦（选大了）」给出直观方向感。
 */
fun buildGentleNumberRetryMessage(
    language: AppLanguage,
    pickedNumber: Int,
    targetCount: Int
): String {
    val pickedTooSmall = pickedNumber < targetCount
    return when (language) {
        AppLanguage.ZH -> if (pickedTooSmall) {
            "那是 $pickedNumber 哦，草地上还有小羊没数完，再一只一只数数看！"
        } else {
            "那是 $pickedNumber 哦，比草地上的小羊多啦，再慢慢数一次吧！"
        }
        AppLanguage.ZH_TW -> if (pickedTooSmall) {
            "那是 $pickedNumber 喔，草地上還有小羊沒數完，再一隻一隻數數看！"
        } else {
            "那是 $pickedNumber 喔，比草地上的小羊多啦，再慢慢數一次吧！"
        }
        AppLanguage.EN -> if (pickedTooSmall) {
            "That's $pickedNumber — there are more sheep! Count them one by one."
        } else {
            "That's $pickedNumber — that's too many! Let's count slowly again."
        }
        AppLanguage.JA -> if (pickedTooSmall) {
            "それは $pickedNumber だよ。まだひつじがいるよ、1ぴきずつかぞえよう！"
        } else {
            "それは $pickedNumber だよ。すこしおおいね、もういちどかぞえよう！"
        }
        AppLanguage.KO -> if (pickedTooSmall) {
            "그건 $pickedNumber 이에요. 양이 더 있어요, 한 마리씩 다시 세어봐요!"
        } else {
            "그건 $pickedNumber 이에요. 양보다 많아요, 천천히 다시 세어봐요!"
        }
        AppLanguage.ES -> if (pickedTooSmall) {
            "Ese es el $pickedNumber; ¡hay más ovejas! Cuenta una por una."
        } else {
            "Ese es el $pickedNumber; ¡son demasiadas! Cuenta despacio otra vez."
        }
        AppLanguage.FR -> if (pickedTooSmall) {
            "C'est $pickedNumber — il y a plus de moutons ! Compte-les un par un."
        } else {
            "C'est $pickedNumber — c'est trop ! Recompte doucement."
        }
        AppLanguage.VI -> if (pickedTooSmall) {
            "Đó là số $pickedNumber, vẫn còn cừu chưa đếm hết! Đếm từng bạn nhé!"
        } else {
            "Đó là số $pickedNumber, nhiều hơn số cừu rồi! Đếm chậm lại nhé!"
        }
        AppLanguage.PT -> if (pickedTooSmall) {
            "Esse é o $pickedNumber — tem mais ovelhas! Conte uma por uma."
        } else {
            "Esse é o $pickedNumber — passou da conta! Vamos contar devagar."
        }
    }
}

/** 生成逐只点数口诀（如中文："1，2，3！一共 3 只小羊！"），强化一一对应与基数原则。 */
fun buildCountingCadenceLine(count: Int, language: AppLanguage): String {
    val seq = (1..count).joinToString(
        separator = when (language) {
            AppLanguage.ZH, AppLanguage.ZH_TW, AppLanguage.JA -> "、"
            else -> ", "
        }
    )
    return when (language) {
        AppLanguage.ZH -> "$seq！一共 $count 只小羊！"
        AppLanguage.ZH_TW -> "$seq！一共 $count 隻小羊！"
        AppLanguage.EN -> "$seq! $count sheep altogether!"
        AppLanguage.JA -> "$seq！ぜんぶで ${count}ひき！"
        AppLanguage.KO -> "$seq! 모두 ${count}마리예요!"
        AppLanguage.ES -> "¡$seq! ¡$count ovejas en total!"
        AppLanguage.FR -> "$seq ! $count moutons en tout !"
        AppLanguage.VI -> "$seq! Tất cả có $count chú cừu!"
        AppLanguage.PT -> "$seq! São $count ovelhas ao todo!"
    }
}
