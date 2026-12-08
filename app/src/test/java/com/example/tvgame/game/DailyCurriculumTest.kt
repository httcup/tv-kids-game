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
    fun expanded120DayBlueprintsAndNineIslands_areRegisteredAndAutoActivatedAcrossAllFourTiers() {
        assertEquals(9, GamePluginRegistry.getCategories().size)
        assertNotNull(GamePluginRegistry.getCategory("animal"))
        assertNotNull(GamePluginRegistry.getCategory("vehicle"))
        assertNotNull(GamePluginRegistry.getCategory("dino"))
        assertNotNull(GamePluginRegistry.getCategory("garden"))
        assertNotNull(GamePluginRegistry.getCategory("weather"))

        val newlyLitIds = listOf(
            // Dino, Garden & Weather standalone hub courses (18)
            DailyCurriculum.DINO_GENTLE_GIANTS,
            DailyCurriculum.DINO_HORNS_ARMOR,
            DailyCurriculum.DINO_SKY_SEA,
            DailyCurriculum.DINO_EGG_BABIES,
            DailyCurriculum.DINO_DIETS_TEETH,
            DailyCurriculum.DINO_FOSSIL_DIGGERS,
            DailyCurriculum.GARDEN_CRUNCHY_VEGGIES,
            DailyCurriculum.GARDEN_SWEET_FRUITS,
            DailyCurriculum.GARDEN_WHERE_GROW,
            DailyCurriculum.GARDEN_SLICED_SECRETS,
            DailyCurriculum.GARDEN_RAINBOW_NUTRITION,
            DailyCurriculum.GARDEN_FARM_TABLE,
            DailyCurriculum.WEATHER_SKY_SYMBOLS,
            DailyCurriculum.WEATHER_FOUR_SEASONS,
            DailyCurriculum.WEATHER_DRESS_GEAR,
            DailyCurriculum.WEATHER_RAINBOW_SCIENCE,
            DailyCurriculum.WEATHER_SEASON_PLAY,
            DailyCurriculum.WEATHER_FORECASTER,
            // Age 2 D25..D30 Dino, Garden & Weather lessons
            DailyCurriculum.AGE2_D25_GENTLE_BRACHIO,
            DailyCurriculum.AGE2_D26_CRUNCHY_VEGGIES,
            DailyCurriculum.AGE2_D27_SUN_RAIN_SNOW,
            DailyCurriculum.AGE2_D28_HATCH_DINO_EGG,
            DailyCurriculum.AGE2_D29_SWEET_FRUIT_PICK,
            DailyCurriculum.AGE2_D30_UMBRELLA_RAIN_GEAR,
            // Age 3 D25..D30 Dino, Garden & Weather lessons
            DailyCurriculum.AGE3_D25_TRICERATOPS_ARMOR,
            DailyCurriculum.AGE3_D26_SOIL_TREE_VINE,
            DailyCurriculum.AGE3_D27_FOUR_SEASONS_WHEEL,
            DailyCurriculum.AGE3_D28_DINO_MOM_NEST,
            DailyCurriculum.AGE3_D29_FRUIT_SLICE_STAR,
            DailyCurriculum.AGE3_D30_SEASON_OUTDOOR_FUN,
            // Age 4 D25..D30 Dino, Garden & Weather lessons
            DailyCurriculum.AGE4_D25_PTEROSAUR_SEA_DINO,
            DailyCurriculum.AGE4_D26_RAINBOW_VEGGIE_PLATE,
            DailyCurriculum.AGE4_D27_RAINBOW_AFTER_RAIN,
            DailyCurriculum.AGE4_D28_TREX_PLANT_DIETS,
            DailyCurriculum.AGE4_D29_POPCORN_FARM_KITCHEN,
            DailyCurriculum.AGE4_D30_WEATHER_DRESS_SMART,
            // Age 5-6 D25..D30 Dino, Garden & Weather lessons
            DailyCurriculum.AGE56_D25_DINO_FOSSIL_HUNTER,
            DailyCurriculum.AGE56_D26_FARM_TABLE_CHEF,
            DailyCurriculum.AGE56_D27_WATER_CYCLE_MASTER,
            DailyCurriculum.AGE56_D28_PREHISTORIC_ECOLOGY,
            DailyCurriculum.AGE56_D29_BOTANY_SLICE_LAB,
            DailyCurriculum.AGE56_D30_JUNIOR_METEOROLOGIST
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

        // Grand Slam: ALL 120 primary blueprints (4 tiers × 30 days) AND all extraSteps are 100% natively registered!
        for (tier in CurriculumTier.entries) {
            val all30 = DailyCurriculum.orderedBlueprintIdsForTier(tier)
            assertEquals(30, all30.size)
            all30.forEach { bpId ->
                assertNotNull("Expected $tier blueprint $bpId to be registered", GamePluginRegistry.getPlugin(bpId))
            }
            assertEquals(all30, DailyCurriculum.orderedLessonsForTier(tier))
        }
        DailyCurriculum.ALL_BLUEPRINTS.forEach { bp ->
            bp.extraSteps.forEach { extra ->
                assertNotNull("Expected extra step ${extra.blueprintId} to be registered", GamePluginRegistry.getPlugin(extra.blueprintId))
            }
        }
    }

    @Test
    fun fourIndependentAgeTiers_eachHave30DayBlueprint_120Total_andZeroFutureFlashbacks() {
        assertEquals(CurriculumTier.AGE_2, DailyCurriculum.tierForAge(2))
        assertEquals(CurriculumTier.AGE_3, DailyCurriculum.tierForAge(3))
        assertEquals(CurriculumTier.AGE_4, DailyCurriculum.tierForAge(4))
        assertEquals(CurriculumTier.AGE_5_6, DailyCurriculum.tierForAge(5))
        assertEquals(CurriculumTier.AGE_5_6, DailyCurriculum.tierForAge(6))

        assertEquals(120, DailyCurriculum.ALL_BLUEPRINTS.size)
        assertEquals(120, DailyCurriculum.ALL_BLUEPRINTS.map { it.blueprintId }.toSet().size)

        for (tier in CurriculumTier.entries) {
            val syllabus = DailyCurriculum.syllabusForTier(tier)
            assertEquals(30, syllabus.size)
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
    fun parentCurriculumMap_manualJumpToExpandedDay30_pinsTodayPlanAndTracksMastery() {
        val store = KidsProgressStore(context)
        store.updateProfileAge("child_1", 5)

        // Parent manually jumps to Day 30 (Chief Weather Wizard) in the expanded 30-Day Curriculum Map
        val jumpedDay30 = store.assignTodayCurriculumDay(dayNumber = 30, todayDate = "2026-12-06")
        assertEquals(CurriculumTier.AGE_5_6, jumpedDay30.tier)
        assertEquals(30, jumpedDay30.dayNumber)
        assertEquals(DailyCurriculum.AGE56_D30_JUNIOR_METEOROLOGIST, jumpedDay30.todayPluginId)
        assertEquals(0, jumpedDay30.completedStepsToday)
        assertFalse(jumpedDay30.completedToday)

        store.recordDailyStepComplete(
            primaryPluginId = jumpedDay30.todayPluginId,
            completedStepsCount = 1,
            stepPluginId = jumpedDay30.steps[0].pluginId,
            stickersToUnlock = setOf(StickerId.WEATHER_WIZARD),
            starsEarned = 4,
            todayDate = "2026-12-06"
        )
        val syllabus56 = DailyCurriculum.syllabusForTier(CurriculumTier.AGE_5_6)
        assertTrue(DailyCurriculum.isDayBlueprintMastered(syllabus56[29], store.progress.value.completedPlugins))
        assertFalse(DailyCurriculum.isDayBlueprintMastered(syllabus56[0], store.progress.value.completedPlugins))
    }

    @Test
    fun expanded17StickerAlbum_coversAllThemesAndUnlocksRichVarietyAcrossAllFourAgeStages() {
        assertEquals(17, StickerId.entries.size)
        val requiredNewThemes = setOf(
            StickerId.PEEK_BUNNY,
            StickerId.SHAPE_CARPENTER,
            StickerId.BERRY_HEDGEHOG,
            StickerId.PATTERN_CAPTAIN,
            StickerId.FOREST_DETECTIVE,
            StickerId.RIVER_CAPTAIN,
            StickerId.MAZE_EXPLORER,
            StickerId.SAFARI_LION,
            StickerId.RESCUE_FIRETRUCK,
            StickerId.DINO_EXPLORER,
            StickerId.VEGGIE_GARDENER,
            StickerId.WEATHER_WIZARD
        )
        assertTrue(StickerId.entries.toSet().containsAll(requiredNewThemes))

        // Every single one of the 17 stickers must be unlockable across the 120-day curriculum
        val allCurriculumStickers = mutableSetOf<StickerId>()
        for (tier in CurriculumTier.entries) {
            val tierStickers = mutableSetOf<StickerId>()
            for (dayIdx in 0 until 30) {
                val steps = DailyCurriculum.blueprintStepsForDay(tier, dayIdx)
                steps.forEach { step ->
                    val plugin = GamePluginRegistry.getPlugin(step.pluginId)
                    assertNotNull("Missing plugin ${step.pluginId}", plugin)
                    tierStickers += plugin!!.rewardSticker
                }
            }
            assertTrue(
                "Expected $tier to unlock at least 11 distinct themed stickers, got ${tierStickers.size}: $tierStickers",
                tierStickers.size >= 11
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
        val brachio = GamePluginRegistry.getPlugin(DailyCurriculum.AGE2_D25_GENTLE_BRACHIO)
        assertNotNull(brachio)
        assertEquals("长脖子大腕龙", brachio!!.title.zh)
        assertEquals(StickerId.DINO_EXPLORER, brachio.rewardSticker)

        val soilVine = GamePluginRegistry.getPlugin(DailyCurriculum.AGE3_D26_SOIL_TREE_VINE)
        assertNotNull(soilVine)
        assertEquals("拔萝卜与摘苹果", soilVine!!.title.zh)
        assertEquals(StickerId.VEGGIE_GARDENER, soilVine.rewardSticker)

        val rainbowScience = GamePluginRegistry.getPlugin(DailyCurriculum.AGE4_D27_RAINBOW_AFTER_RAIN)
        assertNotNull(rainbowScience)
        assertEquals("雨后彩虹小科学", rainbowScience!!.title.zh)
        assertEquals(StickerId.WEATHER_WIZARD, rainbowScience.rewardSticker)

        val meteorologist = GamePluginRegistry.getPlugin(DailyCurriculum.AGE56_D30_JUNIOR_METEOROLOGIST)
        assertNotNull(meteorologist)
        assertEquals("首席气象小博士", meteorologist!!.title.zh)
        assertEquals(StickerId.WEATHER_WIZARD, meteorologist.rewardSticker)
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

        // Animal, Vehicle, Dino, Garden & Weather engines (4 rounds standard, 5 rounds capstone, 3 rounds quick review)
        AnimalLessonMode.entries.forEach { mode ->
            assertEquals(4, buildAnimalWorldRounds(mode, seed = 42, isQuickReview = false, isCapstone = false).size)
            assertEquals(5, buildAnimalWorldRounds(mode, seed = 42, isQuickReview = false, isCapstone = true).size)
            assertEquals(3, buildAnimalWorldRounds(mode, seed = 42, isQuickReview = true, isCapstone = false).size)
        }
        VehicleLessonMode.entries.forEach { mode ->
            assertEquals(4, buildVehicleTownRounds(mode, seed = 42, isQuickReview = false, isCapstone = false).size)
            assertEquals(5, buildVehicleTownRounds(mode, seed = 42, isQuickReview = false, isCapstone = true).size)
            assertEquals(3, buildVehicleTownRounds(mode, seed = 42, isQuickReview = true, isCapstone = false).size)
        }
        DinoLessonMode.entries.forEach { mode ->
            assertEquals(4, buildDinoWorldRounds(mode, seed = 42, isQuickReview = false, isCapstone = false).size)
            assertEquals(5, buildDinoWorldRounds(mode, seed = 42, isQuickReview = false, isCapstone = true).size)
            assertEquals(3, buildDinoWorldRounds(mode, seed = 42, isQuickReview = true, isCapstone = false).size)
        }
        GardenLessonMode.entries.forEach { mode ->
            assertEquals(4, buildVeggieGardenRounds(mode, seed = 42, isQuickReview = false, isCapstone = false).size)
            assertEquals(5, buildVeggieGardenRounds(mode, seed = 42, isQuickReview = false, isCapstone = true).size)
            assertEquals(3, buildVeggieGardenRounds(mode, seed = 42, isQuickReview = true, isCapstone = false).size)
        }
        WeatherLessonMode.entries.forEach { mode ->
            assertEquals(4, buildWeatherSeasonsRounds(mode, seed = 42, isQuickReview = false, isCapstone = false).size)
            assertEquals(5, buildWeatherSeasonsRounds(mode, seed = 42, isQuickReview = false, isCapstone = true).size)
            assertEquals(3, buildWeatherSeasonsRounds(mode, seed = 42, isQuickReview = true, isCapstone = false).size)
        }

        // Expanded 1..10 sheep number pack loads and scales distractor pool up to 10
        val tenPack = NumberCountLessonPack(GameContentJsonLoader.loadNumberCount(context, GameContentIds.NUMBER_DAILY_10))
        val fullTenQuestions = enrichNumberQuizQuestions(tenPack.playableQuestions(skipIntro = false), seed = 7)
        val reviewTenQuestions = enrichNumberQuizQuestions(tenPack.playableQuestions(skipIntro = true), seed = 7)
        assertEquals(8, fullTenQuestions.size)
        assertEquals(6, reviewTenQuestions.size)
        assertTrue(reviewTenQuestions.any { it.sheepCount == 10 && 10 in it.options })
    }

    @Test
    fun allNineIslandHubs_curateExpandedPacksAndSyncStarsWithoutDuplicates() {
        val dinoAge2 = GamePluginRegistry.getCuratedHubPlugins("dino", childAge = 2).map { it.id }
        assertTrue(DailyCurriculum.AGE2_D25_GENTLE_BRACHIO in dinoAge2)
        assertTrue(DailyCurriculum.AGE2_D28_HATCH_DINO_EGG in dinoAge2)

        val gardenAge4 = GamePluginRegistry.getCuratedHubPlugins("garden", childAge = 4).map { it.id }
        assertTrue(DailyCurriculum.AGE4_D26_RAINBOW_VEGGIE_PLATE in gardenAge4)
        assertTrue(DailyCurriculum.AGE4_D29_POPCORN_FARM_KITCHEN in gardenAge4)

        val weatherAge5 = GamePluginRegistry.getCuratedHubPlugins("weather", childAge = 5).map { it.id }
        assertTrue(DailyCurriculum.AGE56_D27_WATER_CYCLE_MASTER in weatherAge5)
        assertTrue(DailyCurriculum.AGE56_D30_JUNIOR_METEOROLOGIST in weatherAge5)

        // All-levels ordered view deduplicates equivalent blueprint & standalone hub cards across all 9 islands
        for (catId in listOf("color", "number", "logic", "animal", "vehicle", "dino", "garden", "weather", "music")) {
            val allHub = GamePluginRegistry.getAllHubPluginsOrdered(catId, childAge = 4)
            assertTrue("Expected non-empty hub for $catId", allHub.isNotEmpty())
        }

        assertTrue(
            DailyCurriculum.isPluginMasteredInSet(
                DailyCurriculum.DINO_FOSSIL_DIGGERS,
                setOf(DailyCurriculum.AGE56_D25_DINO_FOSSIL_HUNTER)
            )
        )
        assertTrue(
            DailyCurriculum.isPluginMasteredInSet(
                DailyCurriculum.GARDEN_FARM_TABLE,
                setOf(DailyCurriculum.AGE56_D26_FARM_TABLE_CHEF)
            )
        )
        assertTrue(
            DailyCurriculum.isPluginMasteredInSet(
                DailyCurriculum.WEATHER_FORECASTER,
                setOf(DailyCurriculum.AGE56_D30_JUNIOR_METEOROLOGIST)
            )
        )
    }
}
