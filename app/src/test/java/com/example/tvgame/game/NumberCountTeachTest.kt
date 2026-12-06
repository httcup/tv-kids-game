package com.example.tvgame.game

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.tvgame.i18n.AppLanguage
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
class NumberCountTeachTest {

    private val context: Context = ApplicationProvider.getApplicationContext()

    @Before
    fun useBundledAssets() {
        val root = ExternalContentStorage.contentRoot(context)
        if (root.exists()) root.deleteRecursively()
        root.mkdirs()
    }

    @Test
    fun parseNumberMode_mapsAliasesAndDefaultsToQuiz() {
        assertEquals(NumberQuestionMode.INTRO, parseNumberQuestionMode("intro"))
        assertEquals(NumberQuestionMode.INTRO, parseNumberQuestionMode("WATCH"))
        assertEquals(NumberQuestionMode.PRACTICE, parseNumberQuestionMode("practice"))
        assertEquals(NumberQuestionMode.PRACTICE, parseNumberQuestionMode("follow"))
        assertEquals(NumberQuestionMode.QUIZ, parseNumberQuestionMode(null))
        assertEquals(NumberQuestionMode.QUIZ, parseNumberQuestionMode(""))
        assertEquals(NumberQuestionMode.QUIZ, parseNumberQuestionMode("quiz"))
    }

    @Test
    fun bundledManifest_watchFollowQuiz_andScaffoldFading() {
        val chapters = GameContentJsonLoader.loadNumberCount(context, GameContentIds.NUMBER_COUNT)
        val pack = NumberCountLessonPack(chapters)
        assertTrue(pack.hasTutorialStages)
        assertEquals(3, chapters.size)

        val questions = pack.allQuestions
        assertEquals(10, questions.size)
        assertEquals(8, pack.scoredQuestionCount)
        assertEquals(
            listOf(
                NumberQuestionMode.INTRO, NumberQuestionMode.INTRO,
                NumberQuestionMode.PRACTICE, NumberQuestionMode.PRACTICE,
                NumberQuestionMode.QUIZ, NumberQuestionMode.QUIZ, NumberQuestionMode.QUIZ,
                NumberQuestionMode.QUIZ, NumberQuestionMode.QUIZ, NumberQuestionMode.QUIZ
            ),
            questions.map { it.mode }
        )

        // 第一章跟练两级渐隐：首题二选一强引导且目标在左，次题半引导目标移至右练方向键
        assertEquals(PracticeScaffold.FULL_GUIDE, numberPracticeScaffoldFor(questions, 2))
        assertEquals(listOf(2, 1), questions[2].options)
        assertEquals(2, questions[2].sheepCount)

        assertEquals(PracticeScaffold.FADING_GUIDE, numberPracticeScaffoldFor(questions, 3))
        assertEquals(listOf(2, 3), questions[3].options)
        assertEquals(3, questions[3].sheepCount)

        // 第二、三章均为三选一独立测验
        for (idx in 4..9) {
            assertEquals(PracticeScaffold.NONE, numberPracticeScaffoldFor(questions, idx))
            assertEquals(3, questions[idx].options.size)
            assertTrue(questions[idx].awardsStar)
        }
    }

    @Test
    fun replay_skipsIntro_andPreservesScaffoldOrder() {
        val pack = NumberCountLessonPack(
            GameContentJsonLoader.loadNumberCount(context, GameContentIds.NUMBER_COUNT)
        )
        val replay = pack.playableQuestions(skipIntro = true)
        assertEquals(8, replay.size)
        assertTrue(replay.none { it.mode == NumberQuestionMode.INTRO })
        assertEquals(PracticeScaffold.FULL_GUIDE, numberPracticeScaffoldFor(replay, 0))
        assertEquals(PracticeScaffold.FADING_GUIDE, numberPracticeScaffoldFor(replay, 1))
        assertEquals(PracticeScaffold.NONE, numberPracticeScaffoldFor(replay, 2))
    }

    @Test
    fun magnitudeRetryAndRescueHint_guideCountingSense() {
        assertFalse(shouldShowNumberRescue(PracticeScaffold.NONE, 0))
        assertFalse(shouldShowNumberRescue(PracticeScaffold.NONE, 1))
        assertTrue(shouldShowNumberRescue(PracticeScaffold.NONE, 2))
        assertFalse(shouldShowNumberRescue(PracticeScaffold.FULL_GUIDE, 2))

        val tooSmallZh = buildGentleNumberRetryMessage(AppLanguage.ZH, pickedNumber = 2, targetCount = 4)
        assertTrue(tooSmallZh.contains("2") && tooSmallZh.contains("没数完"))

        val tooBigZh = buildGentleNumberRetryMessage(AppLanguage.ZH, pickedNumber = 5, targetCount = 3)
        assertTrue(tooBigZh.contains("5") && tooBigZh.contains("多啦"))

        val tooSmallEn = buildGentleNumberRetryMessage(AppLanguage.EN, pickedNumber = 1, targetCount = 3)
        assertTrue(tooSmallEn.contains("1") && tooSmallEn.contains("more sheep"))
    }
}
