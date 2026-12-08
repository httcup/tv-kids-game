package com.example.tvgame.audio

import com.example.tvgame.R
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28])
class VoiceRawResourcesFullTest {
    @Test
    fun fullFlavorBundlesAll2967ExpansionRawResources() {
        assertTrue(VoiceRawResources.isFullBundle())
        assertEquals(2967, VoiceRawResources.allNames().size)

        assertEquals(R.raw.en_island_garden, VoiceRawResources.id("en_island_garden"))
        assertEquals(R.raw.en_sticker_veggie_gardener, VoiceRawResources.id("en_sticker_veggie_gardener"))
        assertEquals(R.raw.en_plugin_title_age56_d30_junior_meteorologist, VoiceRawResources.id("en_plugin_title_age56_d30_junior_meteorologist"))
        assertEquals(R.raw.zh_dino_giant_intro, VoiceRawResources.id("zh_dino_giant_intro"))
        assertEquals(R.raw.en_garden_veggie_intro, VoiceRawResources.id("en_garden_veggie_intro"))
        assertEquals(R.raw.zh_weather_sky_intro, VoiceRawResources.id("zh_weather_sky_intro"))
        assertEquals(R.raw.en_plugin_title_ext_logic_bear_cabin_party, VoiceRawResources.id("en_plugin_title_ext_logic_bear_cabin_party"))
        assertEquals(R.raw.zh_ext_logic_cabin_intro_invite, VoiceRawResources.id("zh_ext_logic_cabin_intro_invite"))
        assertEquals(R.raw.en_logic_ext_cabin_q5_prompt, VoiceRawResources.id("en_logic_ext_cabin_q5_prompt"))
        assertEquals(R.raw.en_animal_ext_ranger_q5_prompt, VoiceRawResources.id("en_animal_ext_ranger_q5_prompt"))
        assertEquals(R.raw.en_vehicle_ext_fleet_q5_prompt, VoiceRawResources.id("en_vehicle_ext_fleet_q5_prompt"))
        assertEquals(R.raw.en_garden_ext_feast_q5_prompt, VoiceRawResources.id("en_garden_ext_feast_q5_prompt"))
        assertEquals(R.raw.zh_weather_ext_station_q5_prompt, VoiceRawResources.id("zh_weather_ext_station_q5_prompt"))
    }
}
