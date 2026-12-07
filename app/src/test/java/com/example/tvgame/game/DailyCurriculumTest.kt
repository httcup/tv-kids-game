package com.example.tvgame.game

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.tvgame.data.CurriculumTier
import com.example.tvgame.data.DailyCurriculum
import com.example.tvgame.data.DailyStepRole
import com.example.tvgame.data.KidsProgressStore
import com.example.tvgame.data.ProfileAvatar
import com.example.tvgame.data.StickerId
import com.example.tvgame.plugin.GamePluginRegistry
import com.example.tvgame.plugin.music.MusicIslandRegistrar
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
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
        GamePluginRegistry.ensureBuiltInRegistered()
        MusicIslandRegistrar.register()
        val root = ExternalContentStorage.contentRoot(context)
        if (root.exists()) root.deleteRecursively()
        root.mkdirs()
        context.getSharedPreferences("tv_kids_edu_progress_v2", Context.MODE_PRIVATE)
            .edit().clear().commit()
    }

    @Test
    fun age2AndAge3NewInteractiveEngines_areRegisteredAndAutoActivatedOnDay1() {
        val newlyLitIds = listOf(
            // Age 2 PEEK_PAIR + COUNT_STOP
            DailyCurriculum.AGE2_D01_PEEK_EARS,
            DailyCurriculum.AGE2_D03_FEED_CARROT,
            DailyCurriculum.AGE2_D07_PEEK_TAILS,
            DailyCurriculum.AGE2_D09_ONE_AND_MANY,
            DailyCurriculum.AGE2_D10_WEAR_HAT_SHOES,
            DailyCurriculum.AGE2_D12_TODDLER_GALA,
            // Age 3 SHAPE_BUILDER + HEDGEHOG COUNT_STOP
            DailyCurriculum.AGE3_D01_ROUND_WHEEL,
            DailyCurriculum.AGE3_D04_SQUARE_WINDOW,
            DailyCurriculum.AGE3_D06_HEDGEHOG_TAKE_3,
            DailyCurriculum.AGE3_D07_TRIANGLE_ROOF,
            DailyCurriculum.AGE3_D10_COUNT_4_DUCKS
        )
        for (id in newlyLitIds) {
            assertNotNull("Expected new engine blueprint $id to be registered", GamePluginRegistry.getPlugin(id))
        }

        val store = KidsProgressStore(context)

        // Age 2 Day 1 now launches Long-Eared Peek-a-Boo (PEEK_PAIR) directly, NOT fallback Red Apple!
        store.updateProfileAge("child_1", 2)
        val age2Day1 = store.progress.value.todayLessonPlan("2026-12-06")
        assertEquals(CurriculumTier.AGE_2, age2Day1.tier)
        assertEquals(DailyCurriculum.AGE2_D01_PEEK_EARS, age2Day1.todayPluginId)
        assertEquals(DailyCurriculum.AGE2_D02_RED_APPLE, age2Day1.tomorrowPluginId)

        // Age 3 Day 1 now launches Rolling Round Wheels (SHAPE_BUILDER) directly!
        store.updateProfileAge("child_1", 3)
        val age3Day1 = store.progress.value.todayLessonPlan("2026-12-06")
        assertEquals(CurriculumTier.AGE_3, age3Day1.tier)
        assertEquals(DailyCurriculum.AGE3_D01_ROUND_WHEEL, age3Day1.todayPluginId)
        assertEquals(DailyCurriculum.AGE3_D02_COUNT_1_2, age3Day1.tomorrowPluginId)

        // Age 4 full 12-day curriculum is 100% natively lit up (12/12)!
        val age4All12 = DailyCurriculum.orderedBlueprintIdsForTier(CurriculumTier.AGE_4)
        assertEquals(12, age4All12.size)
        age4All12.forEach { bpId ->
            assertNotNull("Expected Age 4 blueprint $bpId to be registered", GamePluginRegistry.getPlugin(bpId))
        }
        assertEquals(age4All12, DailyCurriculum.orderedLessonsForTier(CurriculumTier.AGE_4))

        store.updateProfileAge("child_1", 4)
        val age4Day1 = store.progress.value.todayLessonPlan("2026-12-06")
        assertEquals(CurriculumTier.AGE_4, age4Day1.tier)
        assertEquals(DailyCurriculum.AGE4_D01_BALLOON_PATCH, age4Day1.todayPluginId)
        assertEquals(DailyCurriculum.AGE4_D02_COLOR_MIX_POT, age4Day1.tomorrowPluginId)

        // Age 5–6 full 12-day curriculum is also 100% natively lit up (12/12)!
        val age56All12 = DailyCurriculum.orderedBlueprintIdsForTier(CurriculumTier.AGE_5_6)
        assertEquals(12, age56All12.size)
        age56All12.forEach { bpId ->
            assertNotNull("Expected Age 5-6 blueprint $bpId to be registered", GamePluginRegistry.getPlugin(bpId))
        }
        assertEquals(age56All12, DailyCurriculum.orderedLessonsForTier(CurriculumTier.AGE_5_6))

        store.updateProfileAge("child_1", 5)
        val age56Day1 = store.progress.value.todayLessonPlan("2026-12-06")
        assertEquals(CurriculumTier.AGE_5_6, age56Day1.tier)
        assertEquals(DailyCurriculum.AGE56_D01_BOAT_SPLIT_5, age56Day1.todayPluginId)
        assertEquals(DailyCurriculum.AGE56_D02_FOREST_MAZE, age56Day1.tomorrowPluginId)
        assertEquals(DailyCurriculum.AGE56_D06_SHOP_MEMORY, age56Day1.steps[1].pluginId)

        // Grand Slam: ALL 48 primary blueprints (4 tiers × 12 days) AND all extraSteps are 100% natively registered!
        for (tier in CurriculumTier.entries) {
            val all12 = DailyCurriculum.orderedBlueprintIdsForTier(tier)
            assertEquals(12, all12.size)
            all12.forEach { bpId ->
                assertNotNull("Expected $tier blueprint $bpId to be registered", GamePluginRegistry.getPlugin(bpId))
            }
            assertEquals(all12, DailyCurriculum.orderedLessonsForTier(tier))
        }
        DailyCurriculum.ALL_BLUEPRINTS.forEach { bp ->
            bp.extraSteps.forEach { extra ->
                assertNotNull("Expected extra step ${extra.blueprintId} to be registered", GamePluginRegistry.getPlugin(extra.blueprintId))
            }
        }
    }

    @Test
    fun fourIndependentAgeTiers_eachHave12DayBlueprint_48Total_andZeroFutureFlashbacks() {
        assertEquals(CurriculumTier.AGE_2, DailyCurriculum.tierForAge(2))
        assertEquals(CurriculumTier.AGE_3, DailyCurriculum.tierForAge(3))
        assertEquals(CurriculumTier.AGE_4, DailyCurriculum.tierForAge(4))
        assertEquals(CurriculumTier.AGE_5_6, DailyCurriculum.tierForAge(5))
        assertEquals(CurriculumTier.AGE_5_6, DailyCurriculum.tierForAge(6))

        assertEquals(48, DailyCurriculum.ALL_BLUEPRINTS.size)
        assertEquals(48, DailyCurriculum.ALL_BLUEPRINTS.map { it.blueprintId }.toSet().size)

        for (tier in CurriculumTier.entries) {
            val syllabus = DailyCurriculum.syllabusForTier(tier)
            assertEquals(12, syllabus.size)
            val bpIds = syllabus.map { it.blueprintId }
            syllabus.forEachIndexed { dayIdx, bp ->
                assertTrue(GamePluginRegistry.getPlugin(bp.fallbackPluginId) != null)
                val fullBlueprintSteps = DailyCurriculum.blueprintStepsForDay(
                    tier = tier,
                    dayIndex = dayIdx,
                    isPluginRegistered = { true }
                )
                assertEquals(tier.dailyStepCount, fullBlueprintSteps.size)
                assertEquals(DailyStepRole.NEW_CONCEPT, fullBlueprintSteps[0].role)
                assertEquals(bp.blueprintId, fullBlueprintSteps[0].pluginId)

                fullBlueprintSteps.filter { it.role == DailyStepRole.FLASHBACK }.forEach { fb ->
                    assertTrue(fb.quickReview)
                    assertTrue(bpIds.indexOf(fb.blueprintId) in 0..dayIdx)
                }
            }
        }
    }

    @Test
    fun allFourAgeStages_startWithFourDistinctLessonsInLiveRegistry() {
        val store = KidsProgressStore(context)
        store.updateProfileAge("child_1", 2)
        val p2 = store.progress.value.todayLessonPlan("2026-12-06")
        store.updateProfileAge("child_1", 3)
        val p3 = store.progress.value.todayLessonPlan("2026-12-06")
        store.updateProfileAge("child_1", 4)
        val p4 = store.progress.value.todayLessonPlan("2026-12-06")
        store.updateProfileAge("child_1", 5)
        val p5 = store.progress.value.todayLessonPlan("2026-12-06")

        val starters = setOf(p2.todayPluginId, p3.todayPluginId, p4.todayPluginId, p5.todayPluginId)
        assertEquals(4, starters.size)
        assertNotEquals(p2.tier, p3.tier)
        assertNotEquals(p3.tier, p4.tier)
        assertNotEquals(p4.tier, p5.tier)
    }

    @Test
    fun switchingChildProfileOrAge_switchesCurriculumAndTracksMidDayResume() {
        val store = KidsProgressStore(context)
        val day1Start = store.progress.value.todayLessonPlan("2026-12-06")
        assertEquals(CurriculumTier.AGE_4, day1Start.tier)
        assertEquals(3, day1Start.steps.size)

        store.recordDailyStepComplete(
            primaryPluginId = day1Start.todayPluginId,
            completedStepsCount = 1,
            stepPluginId = day1Start.steps[0].pluginId,
            stickersToUnlock = setOf(StickerId.RAINBOW_BASKET),
            starsEarned = 4,
            todayDate = "2026-12-06"
        )
        assertEquals(1, store.progress.value.todayLessonPlan("2026-12-06").nextStepIndex)

        store.addProfile(ProfileAvatar.SHEEP, 2)
        val toddlerPlan = store.progress.value.todayLessonPlan("2026-12-06")
        assertEquals(CurriculumTier.AGE_2, toddlerPlan.tier)
        assertEquals(2, toddlerPlan.totalSteps)
        assertEquals(DailyCurriculum.AGE2_D01_PEEK_EARS, toddlerPlan.todayPluginId)
    }

    @Test
    fun parentCurriculumMap_manualJumpDay_pinsTodayPlanAndTracksMastery() {
        val store = KidsProgressStore(context)
        store.updateProfileAge("child_1", 5)

        // Parent manually jumps to Day 8 (Make-8 & Make-10 Boats) in the 12-Day Curriculum Map
        val jumpedDay8 = store.assignTodayCurriculumDay(dayNumber = 8, todayDate = "2026-12-06")
        assertEquals(CurriculumTier.AGE_5_6, jumpedDay8.tier)
        assertEquals(8, jumpedDay8.dayNumber)
        assertEquals(DailyCurriculum.AGE56_D08_BOAT_MAKE_10, jumpedDay8.todayPluginId)
        assertEquals(0, jumpedDay8.completedStepsToday)
        assertFalse(jumpedDay8.completedToday)

        // Completing Step 1 of Day 8 marks Day 8 blueprint as mastered while keeping unplayed days unmastered
        store.recordDailyStepComplete(
            primaryPluginId = jumpedDay8.todayPluginId,
            completedStepsCount = 1,
            stepPluginId = jumpedDay8.steps[0].pluginId,
            stickersToUnlock = setOf(StickerId.FLUFFY_SHEEP),
            starsEarned = 2,
            todayDate = "2026-12-06"
        )
        val syllabus56 = DailyCurriculum.syllabusForTier(CurriculumTier.AGE_5_6)
        assertTrue(DailyCurriculum.isDayBlueprintMastered(syllabus56[7], store.progress.value.completedPlugins))
        assertFalse(DailyCurriculum.isDayBlueprintMastered(syllabus56[0], store.progress.value.completedPlugins))
    }

    @Test
    fun expanded12StickerAlbum_coversAllThemesAndUnlocksRichVarietyAcrossAllFourAgeStages() {
        assertEquals(12, StickerId.entries.size)
        val requiredNewThemes = setOf(
            StickerId.PEEK_BUNNY,
            StickerId.SHAPE_CARPENTER,
            StickerId.BERRY_HEDGEHOG,
            StickerId.PATTERN_CAPTAIN,
            StickerId.FOREST_DETECTIVE,
            StickerId.RIVER_CAPTAIN,
            StickerId.MAZE_EXPLORER
        )
        assertTrue(StickerId.entries.toSet().containsAll(requiredNewThemes))

        // Every single one of the 12 stickers must be unlockable across the 48-day curriculum
        val allCurriculumStickers = mutableSetOf<StickerId>()
        for (tier in CurriculumTier.entries) {
            val tierStickers = mutableSetOf<StickerId>()
            for (dayIdx in 0 until 12) {
                val steps = DailyCurriculum.blueprintStepsForDay(tier, dayIdx)
                steps.forEach { step ->
                    val plugin = GamePluginRegistry.getPlugin(step.pluginId)
                    assertNotNull("Missing plugin ${step.pluginId}", plugin)
                    tierStickers += plugin!!.rewardSticker
                }
            }
            assertTrue(
                "Expected $tier to unlock at least 6 distinct themed stickers, got ${tierStickers.size}: $tierStickers",
                tierStickers.size >= 6
            )
            allCurriculumStickers += tierStickers
        }
        assertEquals(StickerId.entries.toSet(), allCurriculumStickers)
    }

    @Test
    fun homeTodayStageCard_rewardStickerTransitionsFromMysterySilhouetteToCollectedBadge() {
        val store = KidsProgressStore(context)
        val todayDate = "2026-12-06"

        for (age in listOf(2, 3, 4, 5)) {
            val childProfile = store.addProfile(ProfileAvatar.BEAR, age)
            store.selectProfile(childProfile.id)

            val initialPlan = store.progress.value.todayLessonPlan(todayDate)
            val todayPlugin = GamePluginRegistry.getPlugin(initialPlan.todayPluginId)
            assertNotNull("Expected primary plugin for age $age", todayPlugin)
            val chestSticker = todayPlugin!!.rewardSticker

            // Before playing today's pack, the Home stage card shows the Mystery Sticker Silhouette
            assertFalse(
                "Age $age Day 1 chest sticker $chestSticker should start uncollected (mystery silhouette)",
                chestSticker in store.progress.value.unlockedStickers
            )

            // Simulate completing all steps of today's daily lesson pack and opening the finale chest
            initialPlan.steps.forEachIndexed { idx, step ->
                val stepPlugin = GamePluginRegistry.getPlugin(step.pluginId)!!
                val isLastStep = idx == initialPlan.steps.lastIndex
                val stickers = buildSet {
                    add(stepPlugin.rewardSticker)
                    if (isLastStep) add(chestSticker)
                }
                store.recordDailyStepComplete(
                    primaryPluginId = initialPlan.todayPluginId,
                    completedStepsCount = idx + 1,
                    stepPluginId = stepPlugin.id,
                    stickersToUnlock = stickers,
                    starsEarned = 3,
                    todayDate = todayDate
                )
            }

            // Returning to Home: today's plan is marked completedToday AND chestSticker is now a Collected Badge
            val finishedPlan = store.progress.value.todayLessonPlan(todayDate)
            assertTrue(finishedPlan.completedToday)
            assertTrue(
                "Age $age chest sticker $chestSticker should be unlocked (collected badge) after finale chest",
                chestSticker in store.progress.value.unlockedStickers
            )
        }
    }

    @Test
    fun bespokeCourseTheaters_matchSyllabusTitlesAndRewardStickers() {
        val bigUmbrella = GamePluginRegistry.getPlugin(DailyCurriculum.AGE2_D05_BIG_UMBRELLA)
        assertNotNull(bigUmbrella)
        assertEquals("大象的大雨伞", bigUmbrella!!.title.zh)
        assertEquals("Big Umbrella for Elephant", bigUmbrella.title.en)

        val cabinKnock12 = GamePluginRegistry.getPlugin(DailyCurriculum.AGE3_D02_COUNT_1_2)
        assertNotNull(cabinKnock12)
        assertEquals("敲木屋叫 1 和 2", cabinKnock12!!.title.zh)
        assertEquals(StickerId.PEEK_BUNNY, cabinKnock12.rewardSticker)

        val fourDucks = GamePluginRegistry.getPlugin(DailyCurriculum.AGE3_D10_COUNT_4_DUCKS)
        assertNotNull(fourDucks)
        assertEquals("4 只小鸭排成行", fourDucks!!.title.zh)
        assertEquals("4 Little Ducks in a Row", fourDucks.title.en)
        assertEquals(StickerId.FLUFFY_SHEEP, fourDucks.rewardSticker)

        val fruitStalls78 = GamePluginRegistry.getPlugin(DailyCurriculum.AGE4_D10_COMPARE_7_8)
        assertNotNull(fruitStalls78)
        assertEquals("7 与 8 的果子摊", fruitStalls78!!.title.zh)
        assertEquals(StickerId.RAINBOW_BASKET, fruitStalls78.rewardSticker)
    }

    @Test
    fun variationPools_sampleDiverseQuestionsAndShuffleOptionsAcrossSeeds() {
        val peekIds = (0 until 20).flatMap { s ->
            buildPeekLessonConfig(PeekPairLessonTheme.FEED_ANIMALS, seed = s, isQuickReview = false).rounds.map { it.id }
        }.toSet()
        assertTrue("Expected >= 4 distinct FEED_ANIMALS round IDs across seeds, got $peekIds", peekIds.size >= 4)

        val soundTargets = (0 until 20).flatMap { s ->
            buildSoundWindowRounds(SoundWindowTheme.ANIMAL_KNOCK, seed = s, isQuickReview = false).map { it.target }
        }.toSet()
        assertEquals(5, soundTargets.size)

        val shapeIds = (0 until 20).flatMap { s ->
            buildShapeRounds(BasicShapeKind.CIRCLE, seed = s, isQuickReview = false).map { it.id }
        }.toSet()
        assertEquals(4, shapeIds.size)

        val puzzleIds = (0 until 25).flatMap { s ->
            buildVisualPuzzleRounds(Age4VisualPuzzleMode.SHADOW_DETECTIVE, seed = s, isQuickReview = false).map { it.id }
        }.toSet()
        assertTrue("Expected >= 5 distinct SHADOW_DETECTIVE round IDs, got $puzzleIds", puzzleIds.size >= 5)

        val sortIds = (0 until 25).flatMap { s ->
            buildSortSpaceRounds(SortSpaceMode.TOY_FRUIT_SORT, seed = s, isQuickReview = false).map { it.id }
        }.toSet()
        assertTrue("Expected >= 5 distinct TOY_FRUIT_SORT round IDs, got $sortIds", sortIds.size >= 5)

        val hedgehogTargets = (0 until 20).flatMap { s ->
            buildHedgehogTargetSequence(HedgehogLessonMode.TAKE_UP_TO_3, seed = s, isQuickReview = true)
        }.toSet()
        assertEquals(setOf(1, 2, 3), hedgehogTargets)

        val stallIds = (0 until 25).flatMap { s ->
            buildFruitStallRounds(seed = s, isQuickReview = false).map { it.id }
        }.toSet()
        assertTrue("Expected >= 5 distinct FruitStall round IDs, got $stallIds", stallIds.size >= 5)

        val trainIds = (0 until 25).flatMap { s ->
            buildPatternRounds(PatternTrainTheme.STORY_SEED_ORDER, seed = s, isQuickReview = false).map { it.id }
        }.toSet()
        assertTrue("Expected >= 5 distinct STORY_SEED_ORDER round IDs, got $trainIds", trainIds.size >= 5)

        val boatIds = (0 until 25).flatMap { s ->
            buildBoatMathRounds(Age56BoatMode.SUBTRACT_ASHORE, seed = s, isQuickReview = false).map { it.id }
        }.toSet()
        assertTrue("Expected >= 5 distinct SUBTRACT_ASHORE round IDs, got $boatIds", boatIds.size >= 5)

        val gridIds = (0 until 25).flatMap { s ->
            buildGridLogicRounds(Age56GridMode.BUTTERFLY_MIRROR, seed = s, isQuickReview = false).map { it.id }
        }.toSet()
        assertEquals(5, gridIds.size)

        val mazeIds = (0 until 25).flatMap { s ->
            buildForestMazeMaps(seed = s, isQuickReview = false).map { it.id }
        }.toSet()
        assertTrue("Expected >= 5 distinct ForestMaze map IDs, got $mazeIds", mazeIds.size >= 5)

        val shopIds = (0 until 25).flatMap { s ->
            buildShopOrderRounds(seed = s, isQuickReview = false).map { it.id }
        }.toSet()
        assertEquals(6, shopIds.size)

        val codeIds = (0 until 25).flatMap { s ->
            buildCodeBearPuzzles(seed = s, isQuickReview = false).map { it.id }
        }.toSet()
        assertTrue("Expected >= 5 distinct CodeBear puzzle IDs, got $codeIds", codeIds.size >= 5)

        // Color & Number classic quiz engines also sample diverse 7-fruit / 1..6 neighbor distractors across seeds
        val detectivePack = ColorMatchJsonLoader.loadPack(context, GameContentIds.COLOR_DETECTIVE)
        val sampledColorDistractors = (0 until 20).flatMap { s ->
            enrichColorQuizQuestions(detectivePack.playableQuestions(false), shuffleQuizOrder = true, seed = s)
                .flatMap { q -> q.options.map { it.id } }
        }.toSet()
        assertEquals(7, sampledColorDistractors.size)

        val numPack = NumberCountLessonPack(GameContentJsonLoader.loadNumberCount(context, GameContentIds.NUMBER_COUNT))
        val sampledNumberOpts = (0 until 20).flatMap { s ->
            enrichNumberQuizQuestions(numPack.playableQuestions(true), seed = s)
                .filter { it.mode == NumberQuestionMode.QUIZ }
                .flatMap { it.options }
        }.toSet()
        assertTrue("Expected >= 5 distinct number options across seeds, got $sampledNumberOpts", sampledNumberOpts.size >= 5)
    }

    @Test
    fun colorNumberAndLogicHubs_curateAgeMatchedInteractiveTheatersAndSyncStars() {
        val colorAge2 = GamePluginRegistry.getCuratedHubPlugins("color", childAge = 2).map { it.id }
        assertTrue(DailyCurriculum.AGE2_D02_RED_APPLE in colorAge2)
        assertTrue(DailyCurriculum.AGE2_D08_BLUE_BERRY in colorAge2)

        val colorAge4 = GamePluginRegistry.getCuratedHubPlugins("color", childAge = 4).map { it.id }
        assertTrue(DailyCurriculum.AGE4_D02_COLOR_MIX_POT in colorAge4)
        assertTrue(DailyCurriculum.COLOR_HUB_BALLOON_PATCH in colorAge4)
        assertTrue(DailyCurriculum.COLOR_HUB_RAINBOW_CORNER in colorAge4)

        val colorAge5 = GamePluginRegistry.getCuratedHubPlugins("color", childAge = 5).map { it.id }
        assertTrue(DailyCurriculum.COLOR_HUB_BUTTERFLY_MIRROR in colorAge5)
        assertTrue(DailyCurriculum.COLOR_HUB_RAINBOW_TRAIN in colorAge5)

        val numberAge3 = GamePluginRegistry.getCuratedHubPlugins("number", childAge = 3).map { it.id }
        assertTrue(DailyCurriculum.AGE3_D02_COUNT_1_2 in numberAge3)
        assertTrue(DailyCurriculum.AGE3_D06_HEDGEHOG_TAKE_3 in numberAge3)
        assertTrue(DailyCurriculum.AGE3_D10_COUNT_4_DUCKS in numberAge3)

        val numberAge5 = GamePluginRegistry.getCuratedHubPlugins("number", childAge = 5).map { it.id }
        assertTrue(DailyCurriculum.AGE56_D01_BOAT_SPLIT_5 in numberAge5)
        assertTrue(DailyCurriculum.AGE56_D08_BOAT_MAKE_10 in numberAge5)

        val logicAge3 = GamePluginRegistry.getCuratedHubPlugins("logic", childAge = 3).map { it.id }
        assertTrue(DailyCurriculum.AGE3_D01_ROUND_WHEEL in logicAge3)
        assertTrue(DailyCurriculum.AGE3_D12_THREE_BEARS_SIZE in logicAge3)

        val logicAge5 = GamePluginRegistry.getCuratedHubPlugins("logic", childAge = 5).map { it.id }
        assertTrue(DailyCurriculum.AGE56_D02_FOREST_MAZE in logicAge5)
        assertTrue(DailyCurriculum.AGE56_D07_SUDOKU_3X3 in logicAge5)

        // Completing a hub theater syncs completion with its daily blueprint twin
        assertTrue(
            DailyCurriculum.isPluginMasteredInSet(
                DailyCurriculum.AGE4_D01_BALLOON_PATCH,
                setOf(DailyCurriculum.COLOR_HUB_BALLOON_PATCH)
            )
        )
        assertTrue(
            DailyCurriculum.isPluginMasteredInSet(
                DailyCurriculum.COLOR_DAY_1_RED,
                setOf(DailyCurriculum.AGE2_D02_RED_APPLE)
            )
        )
    }
}
