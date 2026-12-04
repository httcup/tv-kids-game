package com.example.tvgame.plugin

import android.content.Context
import com.example.tvgame.game.ColorMatchJsonLoader
import com.example.tvgame.game.ExternalContentStorage
import com.example.tvgame.game.ExternalGamePluginMeta
import com.example.tvgame.game.ExternalGameType
import com.example.tvgame.i18n.LocalizedText
import org.json.JSONObject

/**
 * 扫描外置 content/ 与 content/packs/，注册带 plugin 块的新关卡。
 */
object ExternalColorPackRegistrar {

    /** 供单元测试与校验脚本解析 manifest 中的 plugin 元数据。 */
    internal fun parseExternalGamePluginMeta(
        manifestRelativePath: String,
        manifestJson: String
    ): ExternalGamePluginMeta? = parseMeta(manifestRelativePath, manifestJson)

    fun registerDiscoveredPacks(context: Context) {
        val root = ExternalContentStorage.contentRoot(context)
        ExternalContentStorage.listDiscoverableManifests(context).forEach { file ->
            val relative = file.canonicalFile.relativeTo(root.canonicalFile).invariantSeparatorsPath
            val json = runCatching { file.readText() }.getOrNull() ?: return@forEach
            val meta = parseMeta(relative, json) ?: return@forEach
            GamePluginRegistry.registerPlugin(ExternalGamePlugin(meta))
        }
    }

    private fun parseMeta(manifestRelativePath: String, manifestJson: String): ExternalGamePluginMeta? {
        val root = JSONObject(manifestJson)
        val plugin = root.optJSONObject("plugin") ?: return null
        val gameType = ExternalGameType.fromJson(
            plugin.optString("gameType").ifBlank { root.optString("gameType", "color_match") }
        ) ?: return null
        val pluginId = plugin.optString("id").ifBlank {
            "ext_" + root.optString("packId", manifestRelativePath.removeSuffix(".json"))
        }
        val categoryId = plugin.optString("categoryId").ifBlank {
            when (gameType) {
                ExternalGameType.NUMBER_COUNT, ExternalGameType.NUMBER_COMPARE -> "number"
                ExternalGameType.LOGIC_BEAR_SORT -> "logic"
                ExternalGameType.MUSIC_LISTEN -> "music"
                else -> "color"
            }
        }
        val ageMin = plugin.optInt("ageMin", 3)
        val ageMax = plugin.optInt("ageMax", 5).coerceAtLeast(ageMin)
        val title = ColorMatchJsonLoader.parseLocalizedText(plugin.getJSONObject("title"))
        val subtitle = if (plugin.has("subtitle")) {
            ColorMatchJsonLoader.parseLocalizedText(plugin.getJSONObject("subtitle"))
        } else {
            LocalizedText("外置题库", "External pack", "外置", "외장", "Externo", "Externe")
        }
        val levelTitle = if (plugin.has("levelTitle")) {
            ColorMatchJsonLoader.parseLocalizedText(plugin.getJSONObject("levelTitle"))
        } else {
            title
        }
        return ExternalGamePluginMeta(
            pluginId = pluginId,
            gameType = gameType,
            categoryId = categoryId,
            manifestRelativePath = manifestRelativePath,
            ageRange = ageMin..ageMax,
            title = title,
            subtitle = subtitle,
            levelTitle = levelTitle
        )
    }
}
