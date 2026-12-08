package com.example.tvgame.game

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.tvgame.audio.tts.TtsVoicePackCatalog
import com.example.tvgame.audio.tts.TtsVoicePackDownloader
import com.example.tvgame.i18n.AppLanguage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28])

class TtsVoicePackCatalogTest {
    @Test
    fun parseManifest_findsZhPack() {
        val json = """
            {
              "schemaVersion": 1,
              "packs": [
                {
                  "languageCode": "zh",
                  "packId": "zh_CN-huayan-medium",
                  "version": 2,
                  "sizeBytes": 12345,
                  "sha256": "abc",
                  "downloadUrl": "https://example.com/tts_zh.zip",
                  "entryFiles": ["model.onnx", "tokens.txt"]
                }
              ]
            }
        """.trimIndent()
        val manifest = TtsVoicePackCatalog.parseManifest(json)
        assertEquals(1, manifest.schemaVersion)
        assertEquals(1, manifest.packs.size)
        val zh = manifest.packs.first()
        assertEquals("zh", zh.languageCode)
        assertEquals(2, zh.version)
        assertTrue(zh.hasPublishedUrl())
        assertEquals("https://example.com/tts_zh.zip", zh.downloadUrl)
        assertEquals(listOf("https://example.com/tts_zh.zip"), zh.publishedUrls())
    }

    @Test
    fun parseManifest_mergesChinaCdnThenGithub() {
        val json = """
            {
              "schemaVersion": 1,
              "packs": [
                {
                  "languageCode": "zh",
                  "downloadUrl": "https://cdn.example/tts_zh_v1.zip",
                  "downloadUrls": [
                    "https://cdn.example/tts_zh_v1.zip",
                    "https://github.com/example/tts_zh_v1.zip"
                  ]
                }
              ]
            }
        """.trimIndent()
        val zh = TtsVoicePackCatalog.parseManifest(json).packs.first()
        assertEquals(
            listOf(
                "https://cdn.example/tts_zh_v1.zip",
                "https://github.com/example/tts_zh_v1.zip"
            ),
            zh.publishedUrls()
        )
    }

    @Test
    fun bundledAssetCatalog_configuresZhAndEnPiperG2pParameters() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val catalog = TtsVoicePackCatalog.load(context)

        val ossBase = "https://sliiu-open.oss-cn-shanghai.aliyuncs.com/tv-kids-game/piper/models"
        val githubBase = "https://github.com/sliiu/tv-kids-game/releases/download/tts-packs-v1"

        val zh = catalog.entryFor(AppLanguage.ZH)
        assertNotNull(zh)
        assertEquals("vits", zh!!.modelType)
        assertEquals("espeak-ng-data", zh.dataDir)
        assertEquals("$ossBase/tts_zh_v1.zip", zh.downloadUrl)
        assertTrue(zh.publishedUrls().contains("$githubBase/tts_zh_v1.zip"))

        val en = catalog.entryFor(AppLanguage.EN)
        assertNotNull(en)
        assertEquals("en_US-lessac-medium", en!!.packId)
        assertEquals("vits", en.modelType)
        assertEquals("model.onnx", en.modelFile)
        assertEquals("tokens.txt", en.tokensFile)
        assertEquals("espeak-ng-data", en.dataDir)
        assertEquals(listOf("model.onnx", "tokens.txt"), en.entryFiles)
        assertEquals("$ossBase/tts_en_v1.zip", en.downloadUrl)
        assertTrue(en.publishedUrls().contains("$githubBase/tts_en_v1.zip"))
    }

    @Test
    fun interactivePrompt_skipsZhAndEnCoveredBySerenaPacks() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val downloader = TtsVoicePackDownloader(context)

        assertFalse(downloader.shouldOfferInteractivePrompt(AppLanguage.ZH))
        assertFalse(downloader.shouldOfferInteractivePrompt(AppLanguage.EN))
    }
}
