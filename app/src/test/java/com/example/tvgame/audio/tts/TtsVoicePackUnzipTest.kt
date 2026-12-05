package com.example.tvgame.audio.tts

import java.io.File
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28])
class TtsVoicePackUnzipTest {
    @get:Rule
    val tmp = TemporaryFolder()

    @Test
    fun normalizeZipPath_rejectsTraversal() {
        assertEquals("espeak-ng-data/phontab", TtsVoicePackStorage.normalizeZipPath("espeak-ng-data/phontab"))
        assertEquals("model.onnx", TtsVoicePackStorage.normalizeZipPath("./model.onnx"))
        assertNull(TtsVoicePackStorage.normalizeZipPath("../evil.onnx"))
        assertNull(TtsVoicePackStorage.normalizeZipPath("espeak-ng-data/../../etc/passwd"))
        assertNull(TtsVoicePackStorage.normalizeZipPath(""))
    }

    @Test
    fun unzipTo_keepsEspeakSubdirectory() {
        val zip = tmp.newFile("pack.zip")
        ZipOutputStream(zip.outputStream()).use { zos ->
            zos.putNextEntry(ZipEntry("model.onnx"))
            zos.write("onnx".toByteArray())
            zos.closeEntry()
            zos.putNextEntry(ZipEntry("tokens.txt"))
            zos.write("tok".toByteArray())
            zos.closeEntry()
            zos.putNextEntry(ZipEntry("espeak-ng-data/phontab"))
            zos.write("tab".toByteArray())
            zos.closeEntry()
        }
        val dest = tmp.newFolder("out")
        TtsVoicePackStorage.unzipTo(zip, dest)
        assertTrue(File(dest, "model.onnx").isFile)
        assertTrue(File(dest, "espeak-ng-data").isDirectory)
        assertEquals("tab", File(dest, "espeak-ng-data/phontab").readText())
        assertFalse(File(dest, "phontab").exists())
    }

    @Test
    fun parseManifest_readsDataDir() {
        val json = """
            {
              "schemaVersion": 1,
              "packs": [
                {
                  "languageCode": "zh",
                  "packId": "zh_CN-huayan-medium",
                  "version": 1,
                  "sizeBytes": 1,
                  "sha256": "abc",
                  "downloadUrl": "https://example.com/tts_zh_v1.zip",
                  "entryFiles": ["model.onnx", "tokens.txt"],
                  "dataDir": "espeak-ng-data"
                }
              ]
            }
        """.trimIndent()
        val zh = TtsVoicePackCatalog.parseManifest(json).packs.first()
        assertEquals("espeak-ng-data", zh.dataDir)
        assertEquals("vits", zh.modelType)
        assertEquals("model.onnx", zh.modelFile)
    }
}
