package com.example.tvgame.audio.tts

import android.content.Context
import com.example.tvgame.i18n.AppLanguage
import java.io.File
import java.io.FileOutputStream
import java.security.MessageDigest
import java.util.zip.ZipInputStream

/**
 * Voice packs live under: getExternalFilesDir()/tts/<languageCode>/v<version>/
 */
class TtsVoicePackStorage(context: Context) {
    private val root = File(context.getExternalFilesDir(null) ?: context.filesDir, "tts")

    fun packDir(entry: TtsVoicePackEntry): File =
        File(root, "${entry.languageCode}/v${entry.version}")

    fun isInstalled(entry: TtsVoicePackEntry): Boolean {
        val dir = packDir(entry)
        if (!dir.isDirectory) return false
        val marker = File(dir, INSTALLED_MARKER)
        if (!marker.exists()) return false
        val markedVersion = runCatching { marker.readText().trim().toInt() }.getOrDefault(-1)
        if (markedVersion != entry.version) return false
        if (entry.entryFiles.any { !File(dir, it).isFile }) return false
        if (entry.dataDir.isNotBlank() && !File(dir, entry.dataDir).isDirectory) return false
        return true
    }

    fun isInstalled(language: AppLanguage, catalog: TtsVoicePackCatalog): Boolean {
        val entry = catalog.entryFor(language) ?: return false
        return isInstalled(entry)
    }

    fun modelDirectory(language: AppLanguage, catalog: TtsVoicePackCatalog): File? {
        val entry = catalog.entryFor(language) ?: return null
        return if (isInstalled(entry)) packDir(entry) else null
    }

    fun markInstalled(entry: TtsVoicePackEntry) {
        val dir = packDir(entry)
        dir.mkdirs()
        File(dir, INSTALLED_MARKER).writeText(entry.version.toString())
    }

    fun clearPack(entry: TtsVoicePackEntry) {
        packDir(entry).deleteRecursively()
    }

    companion object {
        private const val INSTALLED_MARKER = ".installed"

        fun sha256Hex(file: File): String {
            val digest = MessageDigest.getInstance("SHA-256")
            file.inputStream().use { input ->
                val buf = ByteArray(8192)
                while (true) {
                    val n = input.read(buf)
                    if (n <= 0) break
                    digest.update(buf, 0, n)
                }
            }
            return digest.digest().joinToString("") { "%02x".format(it) }
        }

        /** Unzip while keeping relative folders (needed for Piper espeak-ng-data). */
        fun unzipTo(zipFile: File, destDir: File) {
            destDir.mkdirs()
            val destCanonical = destDir.canonicalFile
            ZipInputStream(zipFile.inputStream().buffered()).use { zis ->
                while (true) {
                    val entry = zis.nextEntry ?: break
                    val relative = normalizeZipPath(entry.name) ?: continue
                    val outFile = File(destDir, relative)
                    val outCanonical = outFile.canonicalFile
                    val destPath = destCanonical.path
                    val allowed = outCanonical == destCanonical ||
                        outCanonical.path.startsWith(destPath + File.separator)
                    if (!allowed) {
                        zis.closeEntry()
                        continue
                    }
                    if (entry.isDirectory) {
                        outFile.mkdirs()
                    } else {
                        outFile.parentFile?.mkdirs()
                        FileOutputStream(outFile).use { fos -> zis.copyTo(fos) }
                    }
                    zis.closeEntry()
                }
            }
        }

        internal fun normalizeZipPath(raw: String): String? {
            val relative = raw.replace('\\', '/').trimStart('/').removePrefix("./")
            if (relative.isEmpty() || relative.contains("..")) return null
            if (relative.startsWith("/")) return null
            return relative
        }
    }
}
