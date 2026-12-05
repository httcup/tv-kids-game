package com.example.tvgame.audio.tts

import android.content.Context
import com.example.tvgame.i18n.AppLanguage
import org.json.JSONArray
import org.json.JSONObject

class TtsVoicePackCatalog private constructor(
    val manifest: TtsVoicePackManifest
) {
    fun entryFor(language: AppLanguage): TtsVoicePackEntry? =
        manifest.packs.firstOrNull { it.languageCode.equals(language.code, ignoreCase = true) }

    fun entryForCode(languageCode: String): TtsVoicePackEntry? =
        manifest.packs.firstOrNull { it.languageCode.equals(languageCode, ignoreCase = true) }

    companion object {
        private const val ASSET_PATH = "tts/voice_packs.json"

        fun load(context: Context): TtsVoicePackCatalog {
            val text = context.assets.open(ASSET_PATH).bufferedReader().use { it.readText() }
            return TtsVoicePackCatalog(parseManifest(text))
        }

        internal fun parseManifest(json: String): TtsVoicePackManifest {
            val root = JSONObject(json)
            val schemaVersion = root.optInt("schemaVersion", 1)
            val packsArr = root.optJSONArray("packs") ?: JSONArray()
            val packs = buildList {
                for (i in 0 until packsArr.length()) {
                    val o = packsArr.getJSONObject(i)
                    val files = o.optJSONArray("entryFiles") ?: JSONArray()
                    val entryFiles = buildList {
                        for (j in 0 until files.length()) add(files.getString(j))
                    }
                    val mirrors = o.optJSONArray("downloadUrls") ?: JSONArray()
                    val downloadUrls = buildList {
                        for (j in 0 until mirrors.length()) {
                            val u = mirrors.optString(j, "")
                            if (u.isNotBlank()) add(u.trim())
                        }
                    }
                    add(
                        TtsVoicePackEntry(
                            languageCode = o.getString("languageCode"),
                            packId = o.optString("packId", o.getString("languageCode")),
                            version = o.optInt("version", 1),
                            sizeBytes = o.optLong("sizeBytes", 0L),
                            sha256 = o.optString("sha256").ifBlank { null },
                            downloadUrl = o.optString("downloadUrl", ""),
                            downloadUrls = downloadUrls,
                            entryFiles = entryFiles.ifEmpty { listOf("model.onnx", "tokens.txt") },
                            modelType = o.optString("modelType", "vits").ifBlank { "vits" },
                            modelFile = o.optString("modelFile", "model.onnx").ifBlank { "model.onnx" },
                            tokensFile = o.optString("tokensFile", "tokens.txt").ifBlank { "tokens.txt" },
                            lexiconFile = o.optString("lexiconFile", ""),
                            dataDir = o.optString("dataDir", ""),
                            voicesFile = o.optString("voicesFile", ""),
                            lengthScale = o.optDouble("lengthScale", 1.05).toFloat()
                        )
                    )
                }
            }
            return TtsVoicePackManifest(schemaVersion, packs)
        }
    }
}
