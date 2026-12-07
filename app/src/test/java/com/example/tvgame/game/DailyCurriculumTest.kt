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
    fun expanded72DayBlueprintsAndNewPacks_areRegisteredAndAutoActivatedAcrossAllFourTiers() {
        val newlyLitIds = listOf(
            // Age 2 D01..D18 highlights
            DailyCurriculum.AGE2_D01_PEEK_EARS,
            DailyCurriculum.AGE2_D12_TODDLER_GALA,
            DailyCurriculum.AGE2_D13_PURPLE_GRAPE,
            DailyCurriculum.AGE2_D14_FARM_CHORUS,
            DailyCurriculum.AGE2_D15_PINK_STRAWBERRY,
            DailyCurriculum.AGE2_D16_FOREST_TREATS,
            DailyCurriculum.AGE2_D17_PURPLE_PINK_BASKET,
            DailyCurriculum.AGE2_D18_WIND_CAR_PARADE,
            // Age 3 D01..D18 highlights
            DailyCurriculum.AGE3_D01_ROUND_WHEEL,
            DailyCurriculum.AGE3_D13_PURPLE_PINK_ORCHARD,
            DailyCurriculum.AGE3_D14_FIVE_SHEEP_MEADOW,
            DailyCurriculum.AGE3_D15_SHAPE_WORKSHOP,
            DailyCurriculum.AGE3_D16_TEMPO_PITCH_CONCERT,
            DailyCurriculum.AGE3_D17_RAINBOW_SEVEN_FRUITS,
            DailyCurriculum.AGE3_D18_LITTLE_STEWARD_GALA,
            // Age 4 D13..D18 highlights
            DailyCurriculum.AGE4_D13_SHEEP_6_7_PASTURE,
            DailyCurriculum.AGE4_D14_MASTER_ALCHEMY_POT,
            DailyCurriculum.AGE4_D15_LIFE_CYCLE_TRILOGY,
            DailyCurriculum.AGE4_D16_PASTURE_COMPARE_PLUS,
            DailyCurriculum.AGE4_D17_FRUIT_STALL_GALA,
            DailyCurriculum.AGE4_D18_DETECTIVE_GRAD_SHOW,
            // Age 5-6 D13..D18 highlights
            DailyCurriculum.AGE56_D13_SHEEP_8_9_MEADOW,
            DailyCurriculum.AGE56_D14_BOAT_SUBTRACT_10,
            DailyCurriculum.AGE56_D15_TEN_SHEEP_FULL,
            DailyCurriculum.AGE56_D16_PASTURE_EQUAL_MORE,
            DailyCurriculum.AGE56_D17_TREEHOUSE_MASTER_CUP,
            DailyCurriculum.AGE56_D18_ORCHESTRA_GRAD_GALA
        )
        for (id in newlyLitIds) {
            assertNotNull("Expected engine blueprint $id to be registered", GamePluginRegistry.getPlugin(id))
        }

        val store = KidsProgressStore(context)

        store.updateProfileAge("child_1", 2)
        val age2Day1 = store.progress.value.todayLessonPlan("2026-12-06")
        assertEquals(CurriculumTier.AGE_2, age2Day1.tier)
        assertEquals(DailyCurriculum.AGE2_D01_PEEK_EARS, age2Day1.todayPluginId)
        assertEquals(DailyCurriculum.AGE2_D02_RED_APPLE, age2Day1.tomorrowPluginId)

        store.updateProfileAge("child_1", 3)
        val age3Day1 = store.progress.value.todayLessonPlan("2026-12-06")
        assertEquals(CurriculumTier.AGE_3, age3Day1.tier)
        assertEquals(DailyCurriculum.AGE3_D01_ROUND_WHEEL, age3Day1.todayPluginId)
        assertEquals(DailyCurriculum.AGE3_D02_COUNT_1_2, age3Day1.tomorrowPluginId)

        store.updateProfileAge("child_1", 4)
        val age4Day1 = store.progress.value.todayLessonPlan("2026-12-06")
        assertEquals(CurriculumTier.AGE_4, age4Day1.tier)
        assertEquals(DailyCurriculum.AGE4_D01_BALLOON_PATCH, age4Day1.todayPluginId)
        assertEquals(DailyCurriculum.AGE4_D02_COLOR_MIX_POT, age4Day1.tomorrowPluginId)

        store.updateProfileAge("child_1", 5)
        val age56Day1 = store.progress.value.todayLessonPlan("2026-12-06")
        assertEquals(CurriculumTier.AGE_5_6, age56Day1.tier)
        assertEquals(DailyCurriculum.AGE56_D01_BOAT_SPLIT_5, age56Day1.todayPluginId)
        assertEquals(DailyCurriculum.AGE56_D02_FOREST_MAZE, age56Day1.tomorrowPluginId)
        assertEquals(DailyCurriculum.AGE56_D06_SHOP_MEMORY, age56Day1.steps[1].pluginId)

        // Grand Slam: ALL 72 primary blueprints (4 tiers × 18 days) AND all extraSteps are 100% natively registered!
        for (tier in CurriculumTier.entries) {
            val all18 = DailyCurriculum.orderedBlueprintIdsForTier(tier)
            assertEquals(18, all18.size)
            all18.forEach { bpId ->
                assertNotNull("Expected $tier blueprint $bpId to be registered", GamePluginRegistry.getPlugin(bpId))
            }
            assertEquals(all18, DailyCurriculum.orderedLessonsForTier(tier))
        }
        DailyCurriculum.ALL_BLUEPRINTS.forEach { bp ->
            bp.extraSteps.forEach { extra ->
                assertNotNull("Expected extra step ${extra.blueprintId} to be registered", GamePluginRegistry.getPlugin(extra.blueprintId))
            }
        }
    }

    @Test
    fun fourIndependentAgeTiers_eachHave18DayBlueprint_72Total_andZeroFutureFlashbacks() {
        assertEquals(CurriculumTier.AGE_2, DailyCurriculum.tierForAge(2))
        assertEquals(CurriculumTier.AGE_3, DailyCurriculum.tierForAge(3))
        assertEquals(CurriculumTier.AGE_4, DailyCurriculum.tierForAge(4))
        assertEquals(CurriculumTier.AGE_5_6, DailyCurriculum.tierForAge(5))
        assertEquals(CurriculumTier.AGE_5_6, DailyCurriculum.tierForAge(6))

        assertEquals(72, DailyCurriculum.ALL_BLUEPRINTS.size)
        assertEquals(72, DailyCurriculum.ALL_BLUEPRINTS.map { it.blueprintId }.toSet().size)

        for (tier in CurriculumTier.entries) {
            val syllabus = DailyCurriculum.syllabusForTier(tier)
            assertEquals(18, syllabus.size)
            val bpIds = syllabus.map { it.blueprintId }
            syllabus.forEachIndexed { dayIdx, bp ->
                assertEquals(dayIdx + 1, bp.dayNumber)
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
                    assertTrue(
                        "Flashback ${fb.blueprintId} on $tier day ${dayIdx + 1} must not point to future lesson",
                        bpIds.indexOf(fb.blueprintId) in 0..dayIdx
                    )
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
    fun parentCurriculumMap_manualJumpToExpandedDay15_pinsTodayPlanAndTracksMastery() {
        val store = KidsProgressStore(context)
        store.updateProfileAge("child_1", 5)

        // Parent manually jumps to Day 15 (Full Ten-Sheep Pasture) in the expanded 18-Day Curriculum Map
        val jumpedDay15 = store.assignTodayCurriculumDay(dayNumber = 15, todayDate = "2026-12-06")
        assertEquals(CurriculumTier.AGE_5_6, jumpedDay15.tier)
        assertEquals(15, jumpedDay15.dayNumber)
        assertEquals(DailyCurriculum.AGE56_D15_TEN_SHEEP_FULL, jumpedDay15.todayPluginId)
        assertEquals(0, jumpedDay15.completedStepsToday)
        assertFalse(jumpedDay15.completedToday)

        store.recordDailyStepComplete(
            primaryPluginId = jumpedDay15.todayPluginId,
            completedStepsCount = 1,
            stepPluginId = jumpedDay15.steps[0].pluginId,
            stickersToUnlock = setOf(StickerId.FLUFFY_SHEEP),
            starsEarned = 3,
            todayDate = "2026-12-06"
        )
        val syllabus56 = DailyCurriculum.syllabusForTier(CurriculumTier.AGE_5_6)
        assertTrue(DailyCurriculum.isDayBlueprintMastered(syllabus56[14], store.progress.value.completedPlugins))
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

        // Every single one of the 12 stickers must be unlockable across the 72-day curriculum
        val allCurriculumStickers = mutableSetOf<StickerId>()
        for (tier in CurriculumTier.entries) {
            val tierStickers = mutableSetOf<StickerId>()
            for (dayIdx in 0 until 18) {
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

            assertFalse(
                "Age $age Day 1 chest sticker $chestSticker should start uncollected (mystery silhouette)",
                chestSticker in store.progress.value.unlockedStickers
            )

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

        val shapeWorkshop = GamePluginRegistry.getPlugin(DailyCurriculum.AGE3_D15_SHAPE_WORKSHOP)
        assertNotNull(shapeWorkshop)
        assertEquals("形状木匠大工坊", shapeWorkshop!!.title.zh)
        assertEquals(StickerId.SHAPE_CARPENTER, shapeWorkshop.rewardSticker)

        val tenSheep = GamePluginRegistry.getPlugin(DailyCurriculum.AGE56_D15_TEN_SHEEP_FULL)
        assertNotNull(tenSheep)
        assertEquals("十全十美 10 只羊", tenSheep!!.title.zh)
        assertEquals(StickerId.FLUFFY_SHEEP, tenSheep.rewardSticker)
    }

    @Test
    fun variationPoolsAndExpandedModes_sampleDiverseQuestionsAndUpgradedRoundCounts() {
        assertEquals(4, buildPeekLessonConfig(PeekPairLessonTheme.FEED_ANIMALS, seed = 1, isQuickReview = false).rounds.size)
        assertEquals(5, buildPeekLessonConfig(PeekPairLessonTheme.FOREST_TREATS, seed = 1, isQuickReview = false).rounds.size)

        assertEquals(4, buildSoundWindowRounds(SoundWindowTheme.ANIMAL_KNOCK, seed = 1, isQuickReview = false).size)
        assertEquals(5, buildSoundWindowRounds(SoundWindowTheme.FARM_CHORUS, seed = 1, isQuickReview = false).size)
        assertEquals(5, buildSoundWindowRounds(SoundWindowTheme.TEMPO_PITCH_MIX, seed = 1, isQuickReview = false).size)

        assertEquals(4, buildShapeRounds(BasicShapeKind.CIRCLE, seed = 1, isQuickReview = false).size)
        assertEquals(5, buildShapeRounds(BasicShapeKind.CIRCLE, seed = 1, isQuickReview = false, mixAllShapes = true).size)

        assertEquals(4, buildVisualPuzzleRounds(Age4VisualPuzzleMode.SHADOW_DETECTIVE, seed = 1, isQuickReview = false).size)
        assertEquals(5, buildVisualPuzzleRounds(Age4VisualPuzzleMode.DETECTIVE_MASTER_MIX, seed = 1, isQuickReview = false).size)

        assertEquals(4, buildSortSpaceRounds(SortSpaceMode.TOY_FRUIT_SORT, seed = 1, isQuickReview = false).size)
        assertEquals(5, buildSortSpaceRounds(SortSpaceMode.ALL_AROUND_GALA, seed = 1, isQuickReview = false).size)

        val hedgehogTargets = (0 until 20).flatMap { s ->
            buildHedgehogTargetSequence(HedgehogLessonMode.TAKE_UP_TO_3, seed = s, isQuickReview = true)
        }.toSet()
        assertEquals(setOf(1, 2, 3), hedgehogTargets)

        assertEquals(4, buildFruitStallRounds(seed = 1, isQuickReview = false).size)
        assertEquals(5, buildPatternRounds(PatternTrainTheme.LIFE_CYCLE_STORIES, seed = 1, isQuickReview = false).size)
        assertEquals(4, buildBoatMathRounds(Age56BoatMode.SUBTRACT_FROM_8_10, seed = 1, isQuickReview = false).size)
        assertEquals(5, buildBoatMathRounds(Age56BoatMode.MAGIC_ACADEMY_GRAD, seed = 1, isQuickReview = false).size)
        assertEquals(5, buildGridLogicRounds(Age56GridMode.GRAND_LOGIC_MIX, seed = 1, isQuickReview = false).size)
        assertEquals(4, buildForestMazeMaps(seed = 1, isQuickReview = false).size)
        assertEquals(4, buildShopOrderRounds(seed = 1, isQuickReview = false).size)
        assertEquals(4, buildCodeBearPuzzles(seed = 1, isQuickReview = false).size)

        // Expanded 1..10 sheep number pack loads and scales distractor pool up to 10
        val tenPack = NumberCountLessonPack(GameContentJsonLoader.loadNumberCount(context, GameContentIds.NUMBER_DAILY_10))
        val tenQuestions = enrichNumberQuizQuestions(tenPack.playableQuestions(true), seed = 7)
        assertEquals(8, tenQuestions.size)
        assertTrue(tenQuestions.any { it.sheepCount == 10 && 10 in it.options })
    }

    @Test
    fun colorNumberLogicAndMusicHubs_curateExpandedPacksAndSyncStars() {
        val colorAge2 = GamePluginRegistry.getCuratedHubPlugins("color", childAge = 2).map { it.id }
        assertTrue(DailyCurriculum.AGE2_D13_PURPLE_GRAPE in colorAge2)
        assertTrue(DailyCurriculum.AGE2_D15_PINK_STRAWBERRY in colorAge2)

        val colorAge4 = GamePluginRegistry.getCuratedHubPlugins("color", childAge = 4).map { it.id }
        assertTrue(DailyCurriculum.AGE4_D14_MASTER_ALCHEMY_POT in colorAge4)
        assertTrue(DailyCurriculum.COLOR_RAINBOW_SEVEN in colorAge4)

        val numberAge4 = GamePluginRegistry.getCuratedHubPlugins("number", childAge = 4).map { it.id }
        assertTrue(DailyCurriculum.AGE4_D13_SHEEP_6_7_PASTURE in numberAge4)
        assertTrue(DailyCurriculum.AGE4_D16_PASTURE_COMPARE_PLUS in numberAge4)

        val numberAge5 = GamePluginRegistry.getCuratedHubPlugins("number", childAge = 5).map { it.id }
        assertTrue(DailyCurriculum.AGE56_D13_SHEEP_8_9_MEADOW in numberAge5)
        assertTrue(DailyCurriculum.AGE56_D15_TEN_SHEEP_FULL in numberAge5)

        val musicAge3 = GamePluginRegistry.getCuratedHubPlugins("music", childAge = 3).map { it.id }
        assertTrue(DailyCurriculum.MUSIC_FOREST_CONCERT in musicAge3)

        assertTrue(
            DailyCurriculum.isPluginMasteredInSet(
                DailyCurriculum.COLOR_DAY_6_PURPLE,
                setOf(DailyCurriculum.AGE2_D13_PURPLE_GRAPE)
            )
        )
        assertTrue(
            DailyCurriculum.isPluginMasteredInSet(
                DailyCurriculum.NUMBER_DAY_10_TEN,
                setOf(DailyCurriculum.AGE56_D15_TEN_SHEEP_FULL)
            )
        )
    }
}
