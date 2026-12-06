package com.example.tvgame.game

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.tvgame.data.DailyCurriculum
import com.example.tvgame.data.DailyStepRole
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
    fun spiralCurriculum_interleavesCategoriesInSmallUnits_andNeverReviewsFutureLessons() {
        val list = DailyCurriculum.ORDERED_LESSONS
        assertEquals(18, list.size)
        assertEquals(18, list.toSet().size)

        // Small-unit spiral: Day 1–2 Color, Day 3–4 Number, Day 5 Logic
        assertEquals(DailyCurriculum.COLOR_DAY_1_RED, list[0])
        assertEquals(DailyCurriculum.COLOR_DAY_2_YELLOW, list[1])
        assertEquals(DailyCurriculum.NUMBER_DAY_1_ONE, list[2])
        assertEquals(DailyCurriculum.NUMBER_DAY_2_TWO, list[3])
        assertEquals(DailyCurriculum.LOGIC_BIG, list[4])

        // Every day has 3 steps, Step 0 is NEW_CONCEPT (full intro), FLASHBACK is quickReview and never ahead of dayIdx
        for (dayIdx in list.indices) {
            val steps = DailyCurriculum.stepsForLessonIndex(dayIdx)
            assertEquals(3, steps.size)
            assertEquals(DailyStepRole.NEW_CONCEPT, steps[0].role)
            assertEquals(list[dayIdx], steps[0].pluginId)
            assertFalse(steps[0].quickReview)

            steps.filter { it.role == DailyStepRole.FLASHBACK }.forEach { fb ->
                assertTrue(fb.quickReview)
                val fbOrder = list.indexOf(fb.pluginId)
                assertTrue(
                    "Day ${dayIdx + 1} flashback ${fb.pluginId} must not reference future unlearned lesson",
                    fbOrder in 0..dayIdx
                )
            }
        }
    }

    @Test
    fun earlyTreatDoesNotCompleteALaterPrimary_andRepeatTreatsSkipIntro() {
        assertTrue(
            DailyCurriculum.recordsAsCompletedLesson(
                DailyCurriculum.COLOR_DAY_1_RED,
                DailyCurriculum.COLOR_DAY_1_RED
            )
        )
        assertTrue(
            DailyCurriculum.recordsAsCompletedLesson(
                DailyCurriculum.COLOR_DAY_1_RED,
                DailyCurriculum.COLOR_DAY_2_YELLOW
            )
        )
        assertTrue(
            DailyCurriculum.recordsAsCompletedLesson(
                DailyCurriculum.MUSIC_TREAT_INSTRUMENT,
                DailyCurriculum.COLOR_DAY_1_RED
            )
        )
        assertFalse(
            DailyCurriculum.recordsAsCompletedLesson(
                DailyCurriculum.COLOR_APPLY_MIX,
                DailyCurriculum.COLOR_DAY_2_YELLOW
            )
        )
        assertFalse(
            DailyCurriculum.recordsAsCompletedLesson(
                DailyCurriculum.COLOR_REVIEW_RED_YELLOW,
                DailyCurriculum.NUMBER_DAY_2_TWO
            )
        )
        assertTrue(
            DailyCurriculum.recordsAsCompletedLesson(
                DailyCurriculum.COLOR_APPLY_MIX,
                DailyCurriculum.COLOR_APPLY_MIX
            )
        )

        val day2Treat = DailyCurriculum.stepsForLessonIndex(1)[2]
        assertEquals(DailyCurriculum.COLOR_APPLY_MIX, day2Treat.pluginId)
        assertFalse(day2Treat.quickReview)

        val day6Treat = DailyCurriculum.stepsForLessonIndex(5)[2]
        assertEquals(DailyCurriculum.COLOR_APPLY_MIX, day6Treat.pluginId)
        assertTrue(day6Treat.quickReview)
    }

    @Test
    fun laterLessonsAreAheadButNotBlocked() {
        val fresh = emptySet<String>()
        assertFalse(DailyCurriculum.isAhead(DailyCurriculum.COLOR_DAY_1_RED, fresh))
        assertTrue(DailyCurriculum.isAhead(DailyCurriculum.COLOR_DAY_2_YELLOW, fresh))
        assertTrue(DailyCurriculum.isAhead(DailyCurriculum.NUMBER_DAY_1_ONE, fresh))

        val afterRedAndYellow = setOf(
            DailyCurriculum.COLOR_DAY_1_RED,
            DailyCurriculum.COLOR_DAY_2_YELLOW
        )
        assertFalse(DailyCurriculum.isAhead(DailyCurriculum.NUMBER_DAY_1_ONE, afterRedAndYellow))
        assertTrue(DailyCurriculum.isAhead(DailyCurriculum.NUMBER_DAY_2_TWO, afterRedAndYellow))
    }

    @Test
    fun legacyNumberIdsStillCountAsTheSameLesson() {
        assertEquals(DailyCurriculum.NUMBER_DAY_2_TWO, DailyCurriculum.canonicalId("number_day1_two"))
    }

    @Test
    fun dailyThreeStepPlaylist_tracksMidDayResume_andAdvancesNextDay() {
        val store = KidsProgressStore(context)

        // Day 1 (2026-12-06): fresh child starts at 0/3 on Red Apple
        val day1Start = store.progress.value.todayLessonPlan("2026-12-06")
        assertEquals(DailyCurriculum.COLOR_DAY_1_RED, day1Start.todayPluginId)
        assertEquals(3, day1Start.steps.size)
        assertEquals(0, day1Start.completedStepsToday)
        assertEquals(0, day1Start.nextStepIndex)
        assertFalse(day1Start.completedToday)
        assertEquals(DailyCurriculum.COLOR_DAY_2_YELLOW, day1Start.tomorrowPluginId)

        // Finish Step 1 of 3 -> 1/3 done, resumes at index 1, not yet completedToday
        store.recordDailyStepComplete(
            primaryPluginId = day1Start.todayPluginId,
            completedStepsCount = 1,
            stepPluginId = day1Start.steps[0].pluginId,
            stickersToUnlock = setOf(StickerId.RAINBOW_BASKET),
            starsEarned = 4,
            todayDate = "2026-12-06"
        )
        val afterStep1 = store.progress.value.todayLessonPlan("2026-12-06")
        assertEquals(1, afterStep1.completedStepsToday)
        assertEquals(1, afterStep1.nextStepIndex)
        assertFalse(afterStep1.completedToday)

        // Finish Step 2 of 3 -> 2/3 done, resumes at index 2
        store.recordDailyStepComplete(
            primaryPluginId = day1Start.todayPluginId,
            completedStepsCount = 2,
            stepPluginId = day1Start.steps[1].pluginId,
            stickersToUnlock = setOf(StickerId.MUSIC_DRUM),
            starsEarned = 3,
            todayDate = "2026-12-06"
        )
        val afterStep2 = store.progress.value.todayLessonPlan("2026-12-06")
        assertEquals(2, afterStep2.completedStepsToday)
        assertEquals(2, afterStep2.nextStepIndex)
        assertFalse(afterStep2.completedToday)

        // Finish Step 3 of 3 -> 3/3 done, completedToday = true!
        store.recordDailyStepComplete(
            primaryPluginId = day1Start.todayPluginId,
            completedStepsCount = 3,
            stepPluginId = day1Start.steps[2].pluginId,
            stickersToUnlock = setOf(StickerId.RAINBOW_BASKET),
            starsEarned = 4,
            todayDate = "2026-12-06"
        )
        val afterStep3 = store.progress.value.todayLessonPlan("2026-12-06")
        assertEquals(3, afterStep3.completedStepsToday)
        assertTrue(afterStep3.completedToday)
        assertEquals(0, afterStep3.nextStepIndex)
        assertEquals(DailyCurriculum.COLOR_DAY_2_YELLOW, afterStep3.tomorrowPluginId)

        // Next calendar day (2026-12-07): advances to Day 2 (Yellow Banana), tomorrow previews Day 3 (1 Sheep)!
        val day2Morning = store.progress.value.todayLessonPlan("2026-12-07")
        assertEquals(2, day2Morning.dayNumber)
        assertEquals(DailyCurriculum.COLOR_DAY_2_YELLOW, day2Morning.todayPluginId)
        assertEquals(0, day2Morning.completedStepsToday)
        assertFalse(day2Morning.completedToday)
        assertEquals(DailyCurriculum.NUMBER_DAY_1_ONE, day2Morning.tomorrowPluginId)

        // Day 2 dessert is mix. Recording it as a treat must not skip the later mix primary day.
        val day2 = store.progress.value.todayLessonPlan("2026-12-07")
        store.recordDailyStepComplete(
            primaryPluginId = day2.todayPluginId,
            completedStepsCount = 1,
            stepPluginId = day2.steps[0].pluginId,
            stickersToUnlock = setOf(StickerId.RAINBOW_BASKET),
            starsEarned = 4,
            todayDate = "2026-12-07"
        )
        store.recordDailyStepComplete(
            primaryPluginId = day2.todayPluginId,
            completedStepsCount = 2,
            stepPluginId = day2.steps[1].pluginId,
            stickersToUnlock = emptySet(),
            starsEarned = 4,
            todayDate = "2026-12-07"
        )
        store.recordDailyStepComplete(
            primaryPluginId = day2.todayPluginId,
            completedStepsCount = 3,
            stepPluginId = day2.steps[2].pluginId,
            stickersToUnlock = setOf(StickerId.MAGIC_CAULDRON),
            starsEarned = 4,
            todayDate = "2026-12-07"
        )
        assertFalse(
            store.progress.value.completedPlugins.contains(DailyCurriculum.COLOR_APPLY_MIX)
        )
        val day3 = store.progress.value.todayLessonPlan("2026-12-08")
        assertEquals(DailyCurriculum.NUMBER_DAY_1_ONE, day3.todayPluginId)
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
