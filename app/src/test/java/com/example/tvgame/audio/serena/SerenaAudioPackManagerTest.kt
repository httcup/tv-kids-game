package com.example.tvgame.audio.serena

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.tvgame.audio.tts.TtsVoicePackStorage
import com.example.tvgame.game.ExternalContentStorage
import com.example.tvgame.i18n.AppLanguage
import com.example.tvgame.i18n.LocalizedText
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File
import java.io.FileOutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28])
class SerenaAudioPackManagerTest {
    private lateinit var context: Context

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        ExternalContentStorage.contentRoot(context).deleteRecursively()
        ExternalContentStorage.invalidateAudioIndex()
    }

    @After
    fun tearDown() {
        ExternalContentStorage.contentRoot(context).deleteRecursively()
        ExternalContentStorage.invalidateAudioIndex()
    }

    @Test
    fun catalogParsesStarterAndThreeLanguagePacksTotaling2967Cues() {
        val catalog = SerenaAudioPackCatalog.load(context)
        assertEquals(580, catalog.bundledStarter.fileCount)
        assertEquals(3, catalog.packs.size)

        val totalFiles = catalog.bundledStarter.fileCount + catalog.packs.sumOf { it.fileCount }
        assertEquals(2967, totalFiles)

        val zhPacks = catalog.packsForLanguage(AppLanguage.ZH)
        assertEquals(listOf("serena_zh_courses"), zhPacks.map { it.packId })
        assertEquals(945, zhPacks.first().fileCount)

        val enPacks = catalog.packsForLanguage(AppLanguage.EN)
        assertEquals(listOf("serena_en_core", "serena_en_courses"), enPacks.map { it.packId })
        assertEquals(497, enPacks[0].fileCount)
        assertEquals(945, enPacks[1].fileCount)

        catalog.packs.forEach { entry ->
            assertTrue(entry.sha256.length == 64)
            assertTrue(entry.publishedUrls().isNotEmpty())
            entry.publishedUrls().forEach { url ->
                assertTrue("Expected HTTPS url, got $url", url.startsWith("https://"))
            }
        }
    }

    @Test
    fun o1AudioIndexResolvesShardedPacksAndRootOverride() {
        val packsRoot = ExternalContentStorage.audioPacksRoot(context)
        val zhPackDir = File(packsRoot, "serena_zh_courses").apply { mkdirs() }
        val enPackDir = File(packsRoot, "serena_en_core").apply { mkdirs() }

        val packDino = File(zhPackDir, "zh_dino_giant_intro.mp3").apply {
            writeBytes(ByteArray(512) { 0x11 })
        }
        val packGarden = File(enPackDir, "en_island_garden.mp3").apply {
            writeBytes(ByteArray(512) { 0x22 })
        }

        ExternalContentStorage.rebuildAudioIndex(context)
        assertEquals(2, ExternalContentStorage.indexedExternalAudioCount(context))
        assertEquals(
            packDino.absolutePath,
            ExternalContentStorage.resolveExternalAudioFile(context, "zh_dino_giant_intro")?.absolutePath
        )
        assertEquals(
            packGarden.absolutePath,
            ExternalContentStorage.resolveExternalAudioFile(context, "en_island_garden")?.absolutePath
        )

        // Root content/audio/ overrides content/audio/packs/<packId>/
        val rootOverride = File(ExternalContentStorage.audioRoot(context), "zh_dino_giant_intro.mp3").apply {
            writeBytes(ByteArray(640) { 0x33 })
        }
        ExternalContentStorage.rebuildAudioIndex(context)
        assertEquals(2, ExternalContentStorage.indexedExternalAudioCount(context))
        assertEquals(
            rootOverride.absolutePath,
            ExternalContentStorage.resolveExternalAudioFile(context, "zh_dino_giant_intro")?.absolutePath
        )
    }

    @Test
    fun offlineStagedZipAtomicInstallVerifiesSha256RefreshesIndexAndCleansUp() = runBlocking {
        val downloadsDir = ExternalContentStorage.stagedDownloadsRoot(context)
        val zipFile = File(downloadsDir, "serena-test-pack-v1.zip")
        ZipOutputStream(FileOutputStream(zipFile)).use { zos ->
            listOf("zh_test_cue_alpha.mp3", "zh_test_cue_beta.mp3").forEach { name ->
                zos.putNextEntry(ZipEntry(name))
                zos.write(ByteArray(600) { 0x42 })
                zos.closeEntry()
            }
        }
        val realSha = TtsVoicePackStorage.sha256Hex(zipFile)

        val testEntry = SerenaAudioPackEntry(
            packId = "serena_test_pack",
            languageCode = "zh",
            tier = "courses",
            priority = 1,
            version = 1,
            zipFileName = zipFile.name,
            fileCount = 2,
            sizeBytes = zipFile.length(),
            sha256 = realSha,
            sampleFiles = listOf("zh_test_cue_alpha.mp3", "zh_test_cue_beta.mp3"),
            title = LocalizedText("测试语音包", "Test Pack"),
            subtitle = LocalizedText("测试说明", "Test Subtitle"),
            downloadUrl = "",
            downloadUrls = emptyList()
        )
        val syntheticCatalog = SerenaAudioPackCatalog(
            schemaVersion = 1,
            bundledStarter = SerenaBundledStarterInfo(fileCount = 580, sizeBytes = 11_657_763L),
            packs = listOf(testEntry)
        )

        val manager = SerenaAudioPackManager(
            context = context,
            catalog = syntheticCatalog,
            isFullBundleProvider = { false }
        )
        assertEquals(SerenaPackStatus.NotInstalled, manager.statuses.value["serena_test_pack"])

        // 1. Corrupt custom zip should fail SHA-256 verification cleanly
        val badZip = File(context.cacheDir, "corrupt.zip").apply { writeBytes(ByteArray(128) { 0x7F }) }
        val badResult = manager.installOrDownloadPack("serena_test_pack", customZipFile = badZip)
        assertTrue(badResult.isFailure)
        assertTrue(manager.statuses.value["serena_test_pack"] is SerenaPackStatus.Failed)
        assertNull(ExternalContentStorage.resolveExternalAudioFile(context, "zh_test_cue_alpha"))

        // 2. Valid staged zip installs atomically and populates O(1) index
        val okResult = manager.installOrDownloadPack("serena_test_pack")
        assertTrue(okResult.isSuccess)
        val status = manager.statuses.value["serena_test_pack"]
        assertTrue(status is SerenaPackStatus.Installed)
        assertEquals(2, (status as SerenaPackStatus.Installed).installedFiles)
        assertNotNull(ExternalContentStorage.resolveExternalAudioFile(context, "zh_test_cue_alpha"))
        assertNotNull(ExternalContentStorage.resolveExternalAudioFile(context, "zh_test_cue_beta"))

        // 3. Removing pack deletes directory and clears O(1) index
        assertTrue(manager.removeInstalledPack("serena_test_pack"))
        assertEquals(SerenaPackStatus.NotInstalled, manager.statuses.value["serena_test_pack"])
        assertNull(ExternalContentStorage.resolveExternalAudioFile(context, "zh_test_cue_alpha"))
    }
}
