package com.example.tvgame.audio

import com.example.tvgame.R
import com.example.tvgame.data.StickerId
import com.example.tvgame.plugin.GamePluginRegistry
import com.example.tvgame.plugin.music.MusicIslandRegistrar
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28])
class VoiceRawResourcesTest {
    @Test
    fun catalogMapsEveryVoiceCueHubCardProfileBridgeChestAndAllNineIslandsForZhAndEn() {
        GamePluginRegistry.ensureBuiltInRegistered()
        MusicIslandRegistrar.register()

        val catalogNames = VoiceRawResources.allCatalogNames()
        val bundledNames = VoiceRawResources.allNames()

        // Full logical catalog always keeps 100% of 2,967 entries across both lite & full flavors
        assertEquals(2967, catalogNames.size)
        val expectedBundledCount = if (VoiceRawResources.isFullBundle()) 2967 else 580
        assertEquals(expectedBundledCount, bundledNames.size)
        assertTrue(catalogNames.containsAll(bundledNames))

        assertEquals(17, StickerId.entries.size)
        assertEquals(9, GamePluginRegistry.getCategories().size)

        // All 54 bilingual VoiceCue prompts + 3 instruments are Tier-0 starter bundled in BOTH lite and full
        VoiceCue.entries.forEach { cue ->
            assertTrue("missing bundled zh_${cue.rawKey}", "zh_${cue.rawKey}" in bundledNames)
            assertTrue("missing bundled en_${cue.rawKey}", "en_${cue.rawKey}" in bundledNames)
            assertNotEquals(0, VoiceRawResources.id("zh_${cue.rawKey}"))
            assertNotEquals(0, VoiceRawResources.id("en_${cue.rawKey}"))
        }
        assertTrue("instrument_drum" in bundledNames)
        assertTrue("instrument_piano" in bundledNames)
        assertTrue("instrument_bell" in bundledNames)

        // Every single registered plugin has pre-generated title audio in the catalog (and ZH titles bundled in Tier-0)
        GamePluginRegistry.getAllRegisteredPlugins().forEach { plugin ->
            val tk = plugin.titleAudioKey
            assertTrue("missing zh_$tk for ${plugin.id}", "zh_$tk" in catalogNames)
            assertTrue("missing en_$tk for ${plugin.id}", "en_$tk" in catalogNames)
            assertTrue("missing Tier-0 bundled zh_$tk for ${plugin.id}", "zh_$tk" in bundledNames)
        }

        val uiKeys = listOf(
            "island_animal", "island_vehicle", "island_dino", "island_garden", "island_weather",
            "animal_hub_welcome", "vehicle_hub_welcome", "dino_hub_welcome", "garden_hub_welcome", "weather_hub_welcome",
            "home_switch_profile",
            "home_stage_start_age_2", "home_stage_start_age_3", "home_stage_start_age_4", "home_stage_start_age_5_6",
            "home_stage_continue_2", "home_stage_continue_3", "home_stage_done_2", "home_stage_done_3",
            "hub_filter_show_all", "hub_filter_age_fit", "hub_ahead_confirm_prompt", "lang_not_supported",
            "bridge_step_1_done", "bridge_step_2_done", "eye_care_unlocked",
            "profile_select_intro", "profile_create_intro", "profile_gate_intro", "parent_map_intro",
            "profile_manage_pick_intro", "profile_manage_edit_intro",
            "profile_card_bear_2", "profile_card_sheep_3", "profile_card_apple_4", "profile_card_drum_5",
            "music_quiz_intro_prompt", "music_quiz_round_prompt",
            "animal_farm_intro", "animal_farm_reveal", "animal_opt_panda", "animal_opt_whale",
            "vehicle_road_intro", "vehicle_rescue_intro", "vehicle_opt_fire_truck", "vehicle_opt_rocket",
            "dino_giant_intro", "dino_fossil_intro", "dino_opt_brachiosaurus", "dino_opt_trex",
            "garden_veggie_intro", "garden_cook_intro", "garden_opt_tomato", "garden_opt_food_popcorn",
            "weather_sky_intro", "weather_forecast_intro", "weather_opt_rainbow_bridge", "weather_opt_snowman",
            "ext_logic_cabin_intro_invite", "ext_logic_cabin_intro_step1", "ext_logic_cabin_intro_step2",
            "logic_ext_cabin_g1_prompt", "logic_ext_cabin_q5_prompt",
            "ext_animal_camp_intro", "ext_animal_camp_reveal", "animal_ext_ranger_g1_prompt", "animal_ext_ranger_q5_prompt",
            "ext_vehicle_station_intro", "ext_vehicle_station_reveal", "vehicle_ext_fleet_g1_prompt", "vehicle_ext_fleet_q5_prompt"
        )
        uiKeys.forEach { key ->
            assertTrue("missing zh_$key in catalog", "zh_$key" in catalogNames)
            assertTrue("missing en_$key in catalog", "en_$key" in catalogNames)
        }

        assertTrue("zh_chest_open_invite" in catalogNames)
        assertTrue("en_chest_open_invite" in catalogNames)
        for (c in 0..17) {
            assertTrue("missing zh_sticker_home_intro_$c", "zh_sticker_home_intro_$c" in catalogNames)
            assertTrue("missing en_sticker_home_intro_$c", "en_sticker_home_intro_$c" in catalogNames)
        }
        StickerId.entries.forEach { sticker ->
            listOf(
                sticker.voiceRawKey,
                sticker.titleRawKey,
                sticker.hintRawKey,
                sticker.lockedRawKey
            ).forEach { key ->
                assertTrue("missing zh_$key", "zh_$key" in catalogNames)
                assertTrue("missing en_$key", "en_$key" in catalogNames)
                assertTrue("missing bundled zh_$key", "zh_$key" in bundledNames)
            }
        }

        for (n in 1..10) {
            assertTrue("missing zh_num_$n", "zh_num_$n" in bundledNames)
            assertTrue("missing en_num_$n", "en_num_$n" in catalogNames)
        }
    }

    @Test
    fun tier0BundledIdsAndExactTextLookupWorkAcrossLiteAndFull() {
        assertEquals(R.raw.zh_home_welcome, VoiceRawResources.id("zh_home_welcome"))
        assertEquals(R.raw.en_home_welcome, VoiceRawResources.id("en_home_welcome"))
        assertEquals(R.raw.zh_island_dino, VoiceRawResources.id("zh_island_dino"))
        assertEquals(R.raw.zh_island_garden, VoiceRawResources.id("zh_island_garden"))
        assertEquals(R.raw.zh_island_weather, VoiceRawResources.id("zh_island_weather"))
        assertEquals(R.raw.zh_sticker_dino_explorer, VoiceRawResources.id("zh_sticker_dino_explorer"))
        assertEquals(R.raw.zh_sticker_veggie_gardener, VoiceRawResources.id("zh_sticker_veggie_gardener"))
        assertEquals(R.raw.zh_sticker_weather_wizard, VoiceRawResources.id("zh_sticker_weather_wizard"))
        assertEquals(R.raw.zh_plugin_title_age2_d25_gentle_brachio, VoiceRawResources.id("zh_plugin_title_age2_d25_gentle_brachio"))
        assertEquals(R.raw.zh_plugin_title_ext_logic_bear_cabin_party, VoiceRawResources.id("zh_plugin_title_ext_logic_bear_cabin_party"))
        assertEquals(R.raw.zh_plugin_title_ext_animal_safari_ranger, VoiceRawResources.id("zh_plugin_title_ext_animal_safari_ranger"))
        assertEquals(R.raw.zh_plugin_title_ext_dino_jurassic_camp, VoiceRawResources.id("zh_plugin_title_ext_dino_jurassic_camp"))
        assertEquals(R.raw.zh_plugin_title_ext_weather_sky_station, VoiceRawResources.id("zh_plugin_title_ext_weather_sky_station"))
        assertEquals(R.raw.instrument_drum, VoiceRawResources.id("instrument_drum"))
        assertEquals(0, VoiceRawResources.id("missing_cue"))
        assertNotEquals(0, VoiceRawResources.id("zh_feedback_great"))

        if (!VoiceRawResources.isFullBundle()) {
            assertFalse(VoiceRawResources.isBundled("zh_dino_giant_intro"))
            assertEquals(0, VoiceRawResources.id("zh_dino_giant_intro"))
            assertFalse(VoiceRawResources.isBundled("en_animal_ext_ranger_q5_prompt"))
            assertEquals(0, VoiceRawResources.id("en_animal_ext_ranger_q5_prompt"))
        } else {
            assertTrue(VoiceRawResources.isBundled("zh_dino_giant_intro"))
            assertNotEquals(0, VoiceRawResources.id("zh_dino_giant_intro"))
        }

        // Exact text-to-key dictionaries stay 100% available in both lite & full so downloaded external MP3s match seamlessly
        assertEquals("back_to_home", VoiceRawResources.rawKeyForText("zh", "回到魔法森林首页"))
        assertEquals("back_to_home", VoiceRawResources.rawKeyForText("en", "Back to Magic Forest home."))
    }
}
