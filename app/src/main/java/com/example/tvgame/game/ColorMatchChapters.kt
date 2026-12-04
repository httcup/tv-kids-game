package com.example.tvgame.game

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

    fun chapterForQuestionIndex(index: Int): ColorMatchChapter? {
        if (index < 0 || index >= allQuestions.size) return null
        var cursor = 0
        for (chapter in chapters) {
            val end = cursor + chapter.questions.size
            if (index in cursor until end) return chapter
            cursor = end
        }
        return chapters.lastOrNull()
    }

    fun chapterTitleForQuestionIndex(index: Int): LocalizedText? =
        chapterForQuestionIndex(index)?.title
}
