package com.example.tvgame.game

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.tvgame.data.DailyCurriculum
import com.example.tvgame.data.KidsProgressStore
import com.example.tvgame.data.StickerId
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
class DailyCurriculumTest {

    private val context: Context = ApplicationProvider.getApplicationContext()

    @Before
    fun resetEnvironment() {
        val root = ExternalContentStorage.contentRoot(context)
        if (root.exists()) root.deleteRecursively()
        root.mkdirs()
        context.getSharedPreferences("tv_kids_edu_progress_v2", Context.MODE_PRIVATE)
            .edit().clear().commit()
    }

    @Test
    fun laterLessonsAreAheadButNotBlocked() {
        val fresh = emptySet<String>()
        assertFalse(DailyCurriculum.isAhead(DailyCurriculum.COLOR_DAY_1_RED, fresh))
        assertTrue(DailyCurriculum.isAhead(DailyCurriculum.COLOR_DAY_2_YELLOW, fresh))
        assertTrue(DailyCurriculum.isAhead(DailyCurriculum.COLOR_APPLY_MIX, fresh))

        val afterRed = setOf(DailyCurriculum.COLOR_DAY_1_RED)
        assertFalse(DailyCurriculum.isAhead(DailyCurriculum.COLOR_DAY_2_YELLOW, afterRed))
        assertTrue(DailyCurriculum.isAhead(DailyCurriculum.COLOR_REVIEW_RED_YELLOW, afterRed))
    }

    @Test
    fun legacyNumberIdsStillCountAsTheSameLesson() {
        assertEquals(DailyCurriculum.NUMBER_DAY_2_TWO, DailyCurriculum.canonicalId("number_day1_two"))
    }

    @Test
    fun dailyProgression_todayRedApple_tomorrowYellowBanana() {
        val store = KidsProgressStore(context)

        // Day 1 (2026-12-06): fresh child starts with Red Apple
        val day1Before = store.progress.value.todayLessonPlan("2026-12-06")
        assertEquals(DailyCurriculum.COLOR_DAY_1_RED, day1Before.todayPluginId)
        assertFalse(day1Before.completedToday)
        assertEquals(DailyCurriculum.COLOR_DAY_2_YELLOW, day1Before.tomorrowPluginId)

        // Complete Red Apple on 2026-12-06 -> stays Red Apple for today, previews Yellow Banana for tomorrow
        store.recordPluginComplete(
            pluginId = DailyCurriculum.COLOR_DAY_1_RED,
            sticker = StickerId.RAINBOW_BASKET,
            starsEarned = 4,
            todayDate = "2026-12-06"
        )
        val day1After = store.progress.value.todayLessonPlan("2026-12-06")
        assertEquals(DailyCurriculum.COLOR_DAY_1_RED, day1After.todayPluginId)
        assertTrue(day1After.completedToday)
        assertEquals(DailyCurriculum.COLOR_DAY_2_YELLOW, day1After.tomorrowPluginId)

        // Next day (2026-12-07): automatically advances to Yellow Banana!
        val day2Morning = store.progress.value.todayLessonPlan("2026-12-07")
        assertEquals(DailyCurriculum.COLOR_DAY_2_YELLOW, day2Morning.todayPluginId)
        assertFalse(day2Morning.completedToday)
        assertEquals(DailyCurriculum.COLOR_REVIEW_RED_YELLOW, day2Morning.tomorrowPluginId)
    }

    @Test
    fun allDailyColorPacks_areSingleConcept_meetFollowQuiz() {
        val expected = listOf(
            GameContentIds.COLOR_DAILY_RED to "red_apple",
            GameContentIds.COLOR_DAILY_YELLOW to "yellow_banana",
            GameContentIds.COLOR_DAILY_BLUE to "blue_berry",
            GameContentIds.COLOR_DAILY_GREEN to "green_pear",
            GameContentIds.COLOR_DAILY_ORANGE to "orange_fruit"
        )
        for ((manifest, targetId) in expected) {
            val pack = ColorMatchJsonLoader.loadPack(context, manifest)
            assertTrue("Pack $manifest must have tutorial stages", pack.hasTutorialStages)
            val qs = pack.allQuestions
            assertEquals(6, qs.size)
            assertEquals(
                listOf(
                    ColorQuestionMode.INTRO,
                    ColorQuestionMode.INTRO,
                    ColorQuestionMode.PRACTICE,
                    ColorQuestionMode.PRACTICE,
                    ColorQuestionMode.QUIZ,
                    ColorQuestionMode.QUIZ
                ),
                qs.map { it.mode }
            )
            // Every single step in a daily lesson teaches/tests the SAME single concept
            assertTrue(qs.all { it.correctOptionId == targetId })
            assertEquals(IntroLookKind.FIRST_MEET, introLookKind(qs, 0))
            assertEquals(IntroLookKind.CONTRAST_LOOK, introLookKind(qs, 1))
            assertEquals(PracticeScaffold.FULL_GUIDE, practiceScaffoldFor(qs, 2))
            assertEquals(PracticeScaffold.FADING_GUIDE, practiceScaffoldFor(qs, 3))
            assertEquals(PracticeScaffold.NONE, practiceScaffoldFor(qs, 4))
            assertEquals(PracticeScaffold.NONE, practiceScaffoldFor(qs, 5))
        }
    }

    @Test
    fun allDailyNumberPacks_followMeetFollowQuiz() {
        val manifests = listOf(
            GameContentIds.NUMBER_DAILY_1,
            GameContentIds.NUMBER_DAILY_2,
            GameContentIds.NUMBER_DAILY_3,
            GameContentIds.NUMBER_DAILY_4,
            GameContentIds.NUMBER_DAILY_5
        )
        for (manifest in manifests) {
            val pack = NumberCountLessonPack(GameContentJsonLoader.loadNumberCount(context, manifest))
            assertTrue(pack.hasTutorialStages)
            val qs = pack.allQuestions
            assertTrue(qs.first().mode == NumberQuestionMode.INTRO)
            assertTrue(qs.any { it.mode == NumberQuestionMode.PRACTICE })
            assertTrue(qs.last().mode == NumberQuestionMode.QUIZ)
        }
    }
}
