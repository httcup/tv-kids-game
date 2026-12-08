package com.example.tvgame.audio.serena

import android.content.Context
import com.example.tvgame.i18n.AppLanguage
import com.example.tvgame.i18n.LocalizedText
import org.json.JSONObject

data class SerenaBundledStarterInfo(
    val fileCount: Int,
    val sizeBytes: Long
)

data class SerenaAudioPackEntry(
    val packId: String,
    val languageCode: String,
    val tier: String,
    val priority: Int,
    val version: Int,
    val zipFileName: String,
    val fileCount: Int,
    val sizeBytes: Long,
    val sha256: String,
    val sampleFiles: List<String>,
    val title: LocalizedText,
    val subtitle: LocalizedText,
    val downloadUrl: String,
    val downloadUrls: List<String>
) {
    fun publishedUrls(): List<String> =
        (listOf(downloadUrl) + downloadUrls)
            .map { it.trim() }
            .filter { it.startsWith("https://", ignoreCase = true) }
            .distinct()

    fun formattedSize(): String = SerenaAudioPackCatalog.formatSizeMb(sizeBytes)
}

class SerenaAudioPackCatalog(
    val schemaVersion: Int,
    val bundledStarter: SerenaBundledStarterInfo,
    val packs: List<SerenaAudioPackEntry>
) {
    fun entryById(packId: String): SerenaAudioPackEntry? =
        packs.firstOrNull { it.packId == packId }

    fun packsForLanguage(language: AppLanguage): List<SerenaAudioPackEntry> {
        val targetCode = when (language) {
            AppLanguage.ZH, AppLanguage.ZH_TW -> "zh"
            else -> language.code.lowercase()
        }
        return packs
            .filter { it.languageCode.equals(targetCode, ignoreCase = true) }
            .sortedBy { it.priority }
    }

    companion object {
        const val ASSET_PATH = "audio/serena_voice_packs.json"

        fun load(context: Context): SerenaAudioPackCatalog {
            val rawJson = context.assets.open(ASSET_PATH).bufferedReader().use { it.readText() }
            return parse(rawJson)
        }

        fun parse(rawJson: String): SerenaAudioPackCatalog {
            val root = JSONObject(rawJson)
            val schemaVersion = root.optInt("schemaVersion", 1)
            val starterObj = root.optJSONObject("bundledStarter")
            val starter = SerenaBundledStarterInfo(
                fileCount = starterObj?.optInt("fileCount", 0) ?: 0,
                sizeBytes = starterObj?.optLong("sizeBytes", 0L) ?: 0L
            )
            val arr = root.optJSONArray("packs")
            val list = buildList {
                if (arr != null) {
                    for (i in 0 until arr.length()) {
                        val obj = arr.getJSONObject(i)
                        val titleObj = obj.optJSONObject("title")
                        val subObj = obj.optJSONObject("subtitle")
                        val samplesArr = obj.optJSONArray("sampleFiles")
                        val urlsArr = obj.optJSONArray("downloadUrls")
                        add(
                            SerenaAudioPackEntry(
                                packId = obj.getString("packId"),
                                languageCode = obj.getString("languageCode"),
                                tier = obj.optString("tier", "courses"),
                                priority = obj.optInt("priority", 1),
                                version = obj.optInt("version", 1),
                                zipFileName = obj.getString("zipFileName"),
                                fileCount = obj.optInt("fileCount", 0),
                                sizeBytes = obj.optLong("sizeBytes", 0L),
                                sha256 = obj.optString("sha256", ""),
                                sampleFiles = buildList {
                                    if (samplesArr != null) {
                                        for (j in 0 until samplesArr.length()) {
                                            val s = samplesArr.optString(j).trim()
                                            if (s.isNotEmpty()) add(s)
                                        }
                                    }
                                },
                                title = LocalizedText(
                                    zh = titleObj?.optString("zh").orEmpty().ifBlank { obj.getString("packId") },
                                    en = titleObj?.optString("en").orEmpty().ifBlank { obj.getString("packId") }
                                ),
                                subtitle = LocalizedText(
                                    zh = subObj?.optString("zh").orEmpty(),
                                    en = subObj?.optString("en").orEmpty()
                                ),
                                downloadUrl = obj.optString("downloadUrl", ""),
                                downloadUrls = buildList {
                                    if (urlsArr != null) {
                                        for (j in 0 until urlsArr.length()) {
                                            val u = urlsArr.optString(j).trim()
                                            if (u.isNotEmpty()) add(u)
                                        }
                                    }
                                }
                            )
                        )
                    }
                }
            }
            return SerenaAudioPackCatalog(
                schemaVersion = schemaVersion,
                bundledStarter = starter,
                packs = list
            )
        }

        fun formatSizeMb(bytes: Long): String {
            if (bytes <= 0L) return "0 MB"
            val mib = bytes / (1024.0 * 1024.0)
            return String.format(java.util.Locale.US, "%.1f MB", mib)
        }
    }
}
