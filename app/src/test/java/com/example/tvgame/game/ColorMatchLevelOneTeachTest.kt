package com.example.tvgame.game

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.tvgame.i18n.AppLanguage
import com.example.tvgame.i18n.LocalizedText
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class ColorMatchLevelOneTeachTest {

    private val context: Context = ApplicationProvider.getApplicationContext()

    @Before
    fun useBundledAssets() {
        val root = ExternalContentStorage.contentRoot(context)
        if (root.exists()) root.deleteRecursively()
        root.mkdirs()
    }

    @Test
    fun parseQuestionMode_mapsAliases() {
        assertEquals(ColorQuestionMode.INTRO, ColorMatchJsonLoader.parseQuestionMode("intro"))
        assertEquals(ColorQuestionMode.INTRO, ColorMatchJsonLoader.parseQuestionMode("LOOK"))
        assertEquals(ColorQuestionMode.PRACTICE, ColorMatchJsonLoader.parseQuestionMode("practice"))
        assertEquals(ColorQuestionMode.PRACTICE, ColorMatchJsonLoader.parseQuestionMode("follow"))
        assertEquals(ColorQuestionMode.QUIZ, ColorMatchJsonLoader.parseQuestionMode(null))
        assertEquals(ColorQuestionMode.QUIZ, ColorMatchJsonLoader.parseQuestionMode(""))
        assertEquals(ColorQuestionMode.QUIZ, ColorMatchJsonLoader.parseQuestionMode("quiz"))
    }

    @Test
    fun levelOne_montessoriWatchFollowQuiz_progression() {
        val pack = ColorMatchJsonLoader.loadPack(context, ColorMatchJsonLoader.DEFAULT_ASSET_FILE)
        assertEquals("color_match_level1", pack.packId)
        assertTrue(pack.hasTutorialStages)
        assertEquals(listOf("ch01", "ch02", "ch03"), pack.chapters.map { it.id })

        val questions = pack.allQuestions
        assertEquals(10, questions.size)
        assertEquals(
            listOf(
                ColorQuestionMode.INTRO, ColorQuestionMode.INTRO,
                ColorQuestionMode.PRACTICE, ColorQuestionMode.PRACTICE,
                ColorQuestionMode.INTRO, ColorQuestionMode.INTRO,
                ColorQuestionMode.PRACTICE, ColorQuestionMode.PRACTICE,
                ColorQuestionMode.QUIZ, ColorQuestionMode.QUIZ
            ),
            questions.map { it.mode }
        )
        assertEquals(6, pack.scoredQuestionCount)

        // 1. 「看」第一拍：孤立感官属性（单果子无干扰）；第二拍：正反对比（主目标 + 1 个异色对比果）
        assertEquals(IntroLookKind.FIRST_MEET, introLookKind(questions, 0))
        assertEquals(1, questions[0].options.size)
        assertEquals("red_apple", questions[0].correctOptionId)

        assertEquals(IntroLookKind.CONTRAST_LOOK, introLookKind(questions, 1))
        assertEquals(listOf("red_apple", "green_pear"), questions[1].options.map { it.id })

        assertEquals(IntroLookKind.FIRST_MEET, introLookKind(questions, 4))
        assertEquals(1, questions[4].options.size)
        assertEquals("yellow_banana", questions[4].correctOptionId)

        assertEquals(IntroLookKind.CONTRAST_LOOK, introLookKind(questions, 5))
        assertEquals(listOf("yellow_banana", "red_apple"), questions[5].options.map { it.id })

        // 2. 「跟」两级脚手架渐隐：先强引导（目标在左），再半引导移焦（目标移至右，练方向键）
        assertEquals(PracticeScaffold.FULL_GUIDE, practiceScaffoldFor(questions, 2))
        assertEquals("red_apple", questions[2].options.first().id)
        assertEquals(PracticeScaffold.FADING_GUIDE, practiceScaffoldFor(questions, 3))
        assertEquals("red_apple", questions[3].options[1].id)

        assertEquals(PracticeScaffold.FULL_GUIDE, practiceScaffoldFor(questions, 6))
        assertEquals("yellow_banana", questions[6].options.first().id)
        assertEquals(PracticeScaffold.FADING_GUIDE, practiceScaffoldFor(questions, 7))
        assertEquals("yellow_banana", questions[7].options[1].id)

        // 3. 「测」三选一零提示独立辨认
        assertEquals(PracticeScaffold.NONE, practiceScaffoldFor(questions, 8))
        assertEquals(PracticeScaffold.NONE, practiceScaffoldFor(questions, 9))
        assertEquals(3, questions[8].options.size)
        assertEquals(3, questions[9].options.size)
        assertEquals("red_apple", questions[8].correctOptionId)
        assertEquals("yellow_banana", questions[9].correctOptionId)
        assertTrue(questions.takeLast(2).none { it.showGuideHint })
    }

    @Test
    fun rescueHintAndGentleNamedRetry_supportYoungLearners() {
        assertFalse(shouldShowRescueHint(PracticeScaffold.NONE, 0))
        assertFalse(shouldShowRescueHint(PracticeScaffold.NONE, 1))
        assertTrue(shouldShowRescueHint(PracticeScaffold.NONE, 2))
        assertFalse(shouldShowRescueHint(PracticeScaffold.FULL_GUIDE, 2))

        val pack = ColorMatchJsonLoader.loadPack(context, ColorMatchJsonLoader.DEFAULT_ASSET_FILE)
        val quizRed = pack.allQuestions[8]
        val pickedBanana = quizRed.options.first { it.id == "yellow_banana" }

        val zhMsg = buildGentleColorRetryMessage(AppLanguage.ZH, pickedBanana, quizRed.targetColorName)
        assertTrue(zhMsg.contains("黄色的香蕉"))
        assertTrue(zhMsg.contains("红色"))

        val enMsg = buildGentleColorRetryMessage(AppLanguage.EN, pickedBanana, quizRed.targetColorName)
        assertTrue(enMsg.contains("Yellow Banana"))
        assertTrue(enMsg.contains("Red"))
    }

    @Test
    fun replay_skipsIntroBeats_andKeepsScaffoldProgression() {
        val pack = ColorMatchJsonLoader.loadPack(context, ColorMatchJsonLoader.DEFAULT_ASSET_FILE)
        val replay = pack.playableQuestions(skipIntro = true)
        assertEquals(6, replay.size)
        assertTrue(replay.none { it.mode == ColorQuestionMode.INTRO })
        assertEquals(
            listOf(
                PracticeScaffold.FULL_GUIDE, PracticeScaffold.FADING_GUIDE,
                PracticeScaffold.FULL_GUIDE, PracticeScaffold.FADING_GUIDE,
                PracticeScaffold.NONE, PracticeScaffold.NONE
            ),
            replay.indices.map { practiceScaffoldFor(replay, it) }
        )
        assertEquals(pack.chapters[0].title.zh, pack.chapterForQuestion(replay.first())?.title?.zh)
    }

    @Test
    fun introQuestions_doNotAwardStars() {
        val questions = ColorMatchRepository.getLevelOneQuestions()
        val intro = questions.first { it.mode == ColorQuestionMode.INTRO }
        val practice = questions.first { it.mode == ColorQuestionMode.PRACTICE }
        assertEquals(false, intro.awardsStar)
        assertEquals(true, practice.awardsStar)
    }

    @Test
    fun skipIntro_fallsBackWhenPackHasOnlyIntro_andChapterLookupHandlesDuplicateIds() {
        val sample = ColorMatchRepository.getLevelOneQuestions().first { it.mode == ColorQuestionMode.INTRO }
        val secondIntro = sample.copy(id = 1)
        val ch1 = ColorMatchChapter("ch1", LocalizedText("一", "One"), listOf(sample))
        val ch2 = ColorMatchChapter("ch2", LocalizedText("二", "Two"), listOf(secondIntro))
        val pack = ColorMatchPack("intro_only", listOf(ch1, ch2))

        assertEquals(2, pack.playableQuestions(skipIntro = true).size)
        assertEquals("ch1", pack.chapterForQuestion(sample)?.id)
        assertEquals("ch2", pack.chapterForQuestion(secondIntro)?.id)
    }

    @Test
    fun levelTwoAndDetective_remainAllQuizAndScored() {
        val level2 = ColorMatchJsonLoader.loadPack(context, GameContentIds.COLOR_MATCH_L2)
        val detective = ColorMatchJsonLoader.loadPack(context, GameContentIds.COLOR_DETECTIVE)

        assertFalse(level2.hasTutorialStages)
        assertEquals(8, level2.allQuestions.size)
        assertEquals(8, level2.scoredQuestionCount)
        assertTrue(level2.allQuestions.all { it.mode == ColorQuestionMode.QUIZ && it.awardsStar })

        assertFalse(detective.hasTutorialStages)
        assertEquals(6, detective.allQuestions.size)
        assertEquals(6, detective.scoredQuestionCount)
        assertTrue(detective.allQuestions.all { it.mode == ColorQuestionMode.QUIZ && it.awardsStar })
    }
}
