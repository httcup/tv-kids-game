package com.example.tvgame.game

import android.content.Context
import android.graphics.Color as AndroidColor
import androidx.compose.ui.graphics.Color
import com.example.tvgame.i18n.LocalizedText
import org.json.JSONObject

/**
 * 零外部依赖的 assets JSON 题库加载器：
 * - 单文件：`questions` + 可选 `chapters`（题号分组，仍在同一文件）
 * - 章节包：`*_manifest.json` + `color_match/.../chXX.json`（按章拆文件维护）
 * - 外置目录：`getExternalFilesDir()/content/`，相对路径与 assets 一致，**外置优先**（覆盖内置题，无需重装 APK）
 */
object ColorMatchJsonLoader {
    const val DEFAULT_ASSET_FILE = "color_match_level1_manifest.json"
    const val LEVEL1_LEGACY_FILE = "color_match_level1.json"

    fun loadQuestions(
        context: Context,
        assetFileName: String = DEFAULT_ASSET_FILE
    ): List<ColorQuestion> = loadPack(context, assetFileName).allQuestions

    fun loadPack(context: Context, assetFileName: String): ColorMatchPack {
        val parsed = runCatching {
            if (assetFileName.endsWith("_manifest.json")) {
                loadChapterManifest(context, assetFileName)
            } else {
                val raw = readPackText(context, assetFileName)
                packFromMonolithic(raw, assetFileName.removeSuffix(".json"))
            }
        }.getOrNull()
        if (parsed != null && parsed.allQuestions.isNotEmpty()) return parsed

        val legacy = runCatching {
            val raw = readPackText(context, LEVEL1_LEGACY_FILE)
            packFromMonolithic(raw, "level1_legacy")
        }.getOrNull()
        if (legacy != null && legacy.allQuestions.isNotEmpty()) return legacy

        val fallback = ColorMatchRepository.getLevelOneQuestions()
        return ColorMatchPack(
            packId = "fallback",
            chapters = listOf(
                ColorMatchChapter(
                    id = "ch1",
                    title = LocalizedText("默认识色", "Default colors"),
                    questions = fallback
                )
            )
        )
    }

    private fun loadChapterManifest(context: Context, manifestAsset: String): ColorMatchPack {
        val root = JSONObject(readPackText(context, manifestAsset))
        val packId = root.optString("packId", "pack")
        val itemsAsset = root.getString("itemsAsset")
        val itemsJson = readPackText(context, itemsAsset)
        val itemMap = parseItems(JSONObject(itemsJson))
        val chaptersArray = root.getJSONArray("chapters")
        val chapters = mutableListOf<ColorMatchChapter>()
        for (i in 0 until chaptersArray.length()) {
            val chObj = chaptersArray.getJSONObject(i)
            val chId = chObj.getString("id")
            val title = parseLocalizedText(chObj.getJSONObject("title"))
            val qAsset = chObj.getString("questionsAsset")
            val qRoot = JSONObject(readPackText(context, qAsset))
            val questions = parseQuestionsArray(qRoot.getJSONArray("questions"), itemMap)
            if (questions.isNotEmpty()) {
                chapters.add(ColorMatchChapter(chId, title, questions))
            }
        }
        if (chapters.isEmpty()) error("No chapters in $manifestAsset")
        return ColorMatchPack(packId, chapters)
    }

    private fun readPackText(context: Context, relativePath: String): String =
        ExternalContentStorage.readText(context, relativePath)

    fun isLoadingFromExternal(context: Context, relativePath: String): Boolean =
        ExternalContentStorage.hasExternal(context, relativePath)

    private fun packFromMonolithic(rawJson: String, packId: String): ColorMatchPack {
        val root = JSONObject(rawJson)
        val itemMap = parseItems(root)
        val questionsArray = root.optJSONArray("questions")
            ?: return ColorMatchPack(packId, emptyList())
        val allQuestions = parseQuestionsArray(questionsArray, itemMap)
        if (allQuestions.isEmpty()) return ColorMatchPack(packId, emptyList())

        val chaptersMeta = root.optJSONArray("chapters")
        if (chaptersMeta != null && chaptersMeta.length() > 0) {
            val chapters = mutableListOf<ColorMatchChapter>()
            for (i in 0 until chaptersMeta.length()) {
                val ch = chaptersMeta.getJSONObject(i)
                val title = parseLocalizedText(ch.getJSONObject("title"))
                val ids = ch.getJSONArray("questionIds")
                val idSet = (0 until ids.length()).map { ids.getInt(it) }.toSet()
                val filtered = allQuestions.filter { it.id in idSet }.sortedBy { it.id }
                if (filtered.isNotEmpty()) {
                    chapters.add(ColorMatchChapter(ch.getString("id"), title, filtered))
                }
            }
            if (chapters.isNotEmpty()) return ColorMatchPack(packId, chapters)
        }
        return ColorMatchPack(
            packId,
            listOf(
                ColorMatchChapter(
                    id = "all",
                    title = LocalizedText("全部题目", "All questions"),
                    questions = allQuestions
                )
            )
        )
    }

    private fun parseItems(root: JSONObject): Map<String, ColorOption> {
        val itemMap = mutableMapOf<String, ColorOption>()
        val itemsArray = root.optJSONArray("items") ?: return itemMap
        for (i in 0 until itemsArray.length()) {
            val obj = itemsArray.getJSONObject(i)
            val id = obj.getString("id")
            val color = parseHexColor(obj.optString("colorHex", "#EF5B5B"))
            val fruitType = runCatching {
                FruitType.valueOf(obj.optString("fruitType", "APPLE").uppercase())
            }.getOrDefault(FruitType.APPLE)
            val imageToken = obj.optString("image")
                .ifBlank { obj.optString("imagePath") }
                .ifBlank { null }
            itemMap[id] = ColorOption(
                id = id,
                colorName = parseLocalizedText(obj.getJSONObject("colorName")),
                itemName = parseLocalizedText(obj.getJSONObject("itemName")),
                spokenLabel = parseLocalizedText(obj.getJSONObject("spokenLabel")),
                color = color,
                fruitType = fruitType,
                audioKey = obj.optString("audioKey").ifBlank { null },
                imageToken = imageToken
            )
        }
        return itemMap
    }

    internal fun parseJson(rawJson: String): List<ColorQuestion> =
        packFromMonolithic(rawJson, "legacy").allQuestions

    internal fun parseQuestionsArray(
        questionsArray: org.json.JSONArray,
        itemMap: Map<String, ColorOption>
    ): List<ColorQuestion> {
        val questions = mutableListOf<ColorQuestion>()
        for (i in 0 until questionsArray.length()) {
            val qObj = questionsArray.getJSONObject(i)
            val targetId = qObj.getString("targetItemId")
            val targetItem = itemMap[targetId] ?: continue
            val optionIdsArray = qObj.getJSONArray("optionIds")
            val options = mutableListOf<ColorOption>()
            for (j in 0 until optionIdsArray.length()) {
                itemMap[optionIdsArray.getString(j)]?.let { options.add(it) }
            }
            if (options.none { it.id == targetId }) continue
            questions.add(
                ColorQuestion(
                    id = qObj.optInt("id", i + 1),
                    targetColorName = targetItem.colorName,
                    targetColor = targetItem.color,
                    promptText = parseLocalizedText(qObj.getJSONObject("promptText")),
                    spokenPrompt = parseLocalizedText(qObj.getJSONObject("spokenPrompt")),
                    correctOptionId = targetId,
                    options = options,
                    showGuideHint = qObj.optBoolean("showGuideHint", false),
                    promptAudioKey = qObj.optString("promptAudioKey").ifBlank { null },
                    mode = parseQuestionMode(qObj.optString("mode"))
                )
            )
        }
        return questions
    }

    internal fun parseLocalizedText(obj: JSONObject): LocalizedText {
        val en = obj.optString("en").ifBlank { obj.optString("zh") }
        val zh = obj.optString("zh").ifBlank { en }
        val zhTw = obj.optString("zh_tw").ifBlank { obj.optString("zhTw") }.ifBlank { zh }
        return LocalizedText(
            zh = zh,
            en = en,
            ja = obj.optString("ja").ifBlank { en },
            ko = obj.optString("ko").ifBlank { en },
            es = obj.optString("es").ifBlank { en },
            fr = obj.optString("fr").ifBlank { en },
            zhTw = zhTw,
            vi = obj.optString("vi").ifBlank { en },
            pt = obj.optString("pt").ifBlank { en }
        )
    }

    internal fun parseQuestionMode(raw: String?): ColorQuestionMode = when (raw?.trim()?.lowercase()) {
        "intro", "look" -> ColorQuestionMode.INTRO
        "practice", "follow", "guide" -> ColorQuestionMode.PRACTICE
        else -> ColorQuestionMode.QUIZ
    }

    private fun parseHexColor(hex: String): Color {
        return runCatching {
            Color(AndroidColor.parseColor(hex))
        }.getOrDefault(Color(0xFFEF5B5B))
    }
}
