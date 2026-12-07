package com.example.tvgame.audio

import com.example.tvgame.R
import com.example.tvgame.data.StickerId
import com.example.tvgame.plugin.GamePluginRegistry
import com.example.tvgame.plugin.music.MusicIslandRegistrar
import org.junit.Assert.assertEquals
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
    fun mapsEveryVoiceCueHubCardProfileBridgeChestAndAllTenEnginePoolsForZhAndEn() {
        GamePluginRegistry.ensureBuiltInRegistered()
        MusicIslandRegistrar.register()

        val names = VoiceRawResources.allNames()
        // 864 zh_* + 864 en_* + 3 instrument_* = 1731 bundled Kokoro-82M v1.1 raw audio entries
        assertEquals(1731, names.size)
        assertEquals(12, StickerId.entries.size)

        VoiceCue.entries.forEach { cue ->
            assertTrue("missing zh_${cue.rawKey}", "zh_${cue.rawKey}" in names)
            assertTrue("missing en_${cue.rawKey}", "en_${cue.rawKey}" in names)
        }

        // Every curated & all-hub plugin card across all 4 islands and ages 2..6 has pre-generated title audio
        for (catId in listOf("color", "number", "logic", "music")) {
            for (age in 2..6) {
                GamePluginRegistry.getAllHubPluginsOrdered(catId, age).forEach { plugin ->
                    val tk = plugin.titleAudioKey
                    assertTrue("missing zh_$tk for ${plugin.id}", "zh_$tk" in names)
                    assertTrue("missing en_$tk for ${plugin.id}", "en_$tk" in names)
                }
            }
        }

        // Home stage, Island Hub filters, Family Profiles, Bridge & Eye-Care cues (zero system TTS leaks)
        val uiKeys = listOf(
            "home_switch_profile",
            "home_stage_start_age_2", "home_stage_start_age_3", "home_stage_start_age_4", "home_stage_start_age_5_6",
            "home_stage_continue_2", "home_stage_continue_3", "home_stage_done_2", "home_stage_done_3",
            "hub_filter_show_all", "hub_filter_age_fit", "hub_ahead_confirm_prompt", "lang_not_supported",
            "bridge_step_1_done", "bridge_step_2_done", "eye_care_unlocked",
            "profile_select_intro", "profile_create_intro", "profile_gate_intro",
            "profile_manage_pick_intro", "profile_manage_edit_intro",
            "profile_card_bear_2", "profile_card_sheep_3", "profile_card_apple_4", "profile_card_drum_5"
        )
        uiKeys.forEach { key ->
            assertTrue("missing zh_$key", "zh_$key" in names)
            assertTrue("missing en_$key", "en_$key" in names)
        }

        // Manual Treasure Chest invite + Sticker Home intros (0..12) + all 12 Sticker voices/titles/hints/locked cues
        assertTrue("zh_chest_open_invite" in names)
        assertTrue("en_chest_open_invite" in names)
        for (c in 0..12) {
            assertTrue("missing zh_sticker_home_intro_$c", "zh_sticker_home_intro_$c" in names)
            assertTrue("missing en_sticker_home_intro_$c", "en_sticker_home_intro_$c" in names)
        }
        StickerId.entries.forEach { sticker ->
            listOf(
                sticker.voiceRawKey,
                sticker.titleRawKey,
                sticker.hintRawKey,
                sticker.lockedRawKey
            ).forEach { key ->
                assertTrue("missing zh_$key", "zh_$key" in names)
                assertTrue("missing en_$key", "en_$key" in names)
            }
        }

        // Spoken numbers 1..10
        for (n in 1..10) {
            assertTrue("missing zh_num_$n", "zh_num_$n" in names)
            assertTrue("missing en_num_$n", "en_num_$n" in names)
        }

        assertTrue("instrument_drum" in names)
        assertTrue("instrument_piano" in names)
        assertTrue("instrument_bell" in names)
    }

    @Test
    fun staticIdsAndExactTextLookupMatchGeneratedR() {
        assertEquals(R.raw.zh_home_welcome, VoiceRawResources.id("zh_home_welcome"))
        assertEquals(R.raw.en_home_welcome, VoiceRawResources.id("en_home_welcome"))
        assertEquals(R.raw.zh_island_music, VoiceRawResources.id("zh_island_music"))
        assertEquals(R.raw.en_logic_hub_welcome, VoiceRawResources.id("en_logic_hub_welcome"))
        assertEquals(R.raw.zh_plugin_title_color_hub_butterfly_mirror, VoiceRawResources.id("zh_plugin_title_color_hub_butterfly_mirror"))
        assertEquals(R.raw.en_plugin_title_age56_d01_boat_split_5, VoiceRawResources.id("en_plugin_title_age56_d01_boat_split_5"))
        assertEquals(R.raw.zh_chest_open_invite, VoiceRawResources.id("zh_chest_open_invite"))
        assertEquals(R.raw.en_chest_open_invite, VoiceRawResources.id("en_chest_open_invite"))
        assertEquals(R.raw.zh_sticker_pattern_captain, VoiceRawResources.id("zh_sticker_pattern_captain"))
        assertEquals(R.raw.en_sticker_forest_detective, VoiceRawResources.id("en_sticker_forest_detective"))
        assertEquals(R.raw.zh_sticker_river_captain, VoiceRawResources.id("zh_sticker_river_captain"))
        assertEquals(R.raw.instrument_drum, VoiceRawResources.id("instrument_drum"))
        assertEquals(0, VoiceRawResources.id("missing_cue"))
        assertNotEquals(0, VoiceRawResources.id("zh_feedback_great"))

        assertEquals("back_to_home", VoiceRawResources.rawKeyForText("zh", "回到魔法森林首页"))
        assertEquals("back_to_home", VoiceRawResources.rawKeyForText("en", "Back to Magic Forest home."))
    }
}
