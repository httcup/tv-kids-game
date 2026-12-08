package com.example.tvgame.plugin

import android.content.Context
import android.graphics.Color as AndroidColor
import androidx.compose.ui.graphics.Color
import com.example.tvgame.data.StickerId
import com.example.tvgame.game.ColorMatchJsonLoader
import com.example.tvgame.game.ExternalContentStorage
import com.example.tvgame.game.ExternalGamePluginMeta
import com.example.tvgame.game.ExternalGameType
import com.example.tvgame.game.ExternalIslandMeta
import com.example.tvgame.i18n.LocalizedText
import org.json.JSONObject

/**
 * 扫描外置 `content/islands/`、`content/` 与 `content/packs/`：
 * 1. 动态注册外置新增主题岛（`GameCategory`）；
 * 2. 动态注册外置关卡插件（`ExternalGamePlugin`），若关卡引用了尚未声明的全新 `categoryId`，也会自动兜底创建新岛。
 */
object ExternalColorPackRegistrar {

    /** 供单元测试与校验脚本解析 `content/islands/` 目录下 `.json` 中的外置岛屿定义。 */
    internal fun parseExternalIslandMeta(
        islandJson: String,
        fallbackId: String = "custom_island"
    ): ExternalIslandMeta? = runCatching {
        parseIslandObject(JSONObject(islandJson), fallbackId)
    }.getOrNull()

    /** 供单元测试与校验脚本解析 manifest 中的 plugin 元数据。 */
    internal fun parseExternalGamePluginMeta(
        manifestRelativePath: String,
        manifestJson: String
    ): ExternalGamePluginMeta? = runCatching {
        parseMeta(manifestRelativePath, manifestJson)
    }.getOrNull()

    fun registerDiscoveredPacks(context: Context) {
        // 1. 先扫描独立外置岛屿清单 content/islands/ 下的 .json（按 order 排序）
        val discoveredIslands = ExternalContentStorage.listDiscoverableIslands(context)
            .mapNotNull { file ->
                val raw = runCatching { file.readText() }.getOrNull() ?: return@mapNotNull null
                val fallbackId = file.name.removeSuffix("_island.json").removeSuffix(".json")
                parseExternalIslandMeta(raw, fallbackId)
            }
            .sortedWith(compareBy<ExternalIslandMeta> { it.order }.thenBy { it.id })

        discoveredIslands.forEach { islandMeta ->
            GamePluginRegistry.registerCategory(toGameCategory(islandMeta))
        }

        // 2. 再扫描外置课包清单 content/ 与 content/packs/ 下的 _manifest.json
        val root = ExternalContentStorage.contentRoot(context)
        ExternalContentStorage.listDiscoverableManifests(context).forEach { file ->
            val relative = file.canonicalFile.relativeTo(root.canonicalFile).invariantSeparatorsPath
            val json = runCatching { file.readText() }.getOrNull() ?: return@forEach
            val rootObj = runCatching { JSONObject(json) }.getOrNull() ?: return@forEach
            val meta = parseMetaFromObject(relative, rootObj) ?: return@forEach

            // 支持单文件课包内嵌 `"island": { ... }` 直接声明新岛屿
            rootObj.optJSONObject("island")?.let { inlineIsland ->
                parseIslandObject(inlineIsland, fallbackId = meta.categoryId)?.let { islandMeta ->
                    GamePluginRegistry.registerCategory(toGameCategory(islandMeta))
                }
            }

            // 若课包指向了全新的 categoryId 且未单独放置 islands/ 定义，自动生成兜底外置新岛防止卡片隐身
            if (GamePluginRegistry.getCategory(meta.categoryId) == null) {
                val cleanCatId = meta.categoryId.trim().lowercase()
                val autoIsland = ExternalIslandMeta(
                    id = cleanCatId,
                    title = LocalizedText(
                        "${cleanCatId.replaceFirstChar { it.uppercase() }}岛",
                        "${cleanCatId.replaceFirstChar { it.uppercase() }} Island"
                    ),
                    subtitle = meta.subtitle,
                    voicePrompt = meta.title,
                    voiceRawKey = "ext_island_$cleanCatId",
                    hubWelcomeVoice = null,
                    hubWelcomeRawKey = "ext_${cleanCatId}_hub_welcome",
                    iconToken = meta.iconToken
                )
                GamePluginRegistry.registerCategory(toGameCategory(autoIsland))
            }

            GamePluginRegistry.registerPlugin(ExternalGamePlugin(meta))
        }
    }

    internal fun toGameCategory(meta: ExternalIslandMeta): GameCategory {
        val accent = parseColorHex(meta.accentColorHex, Color(0xFF4F5BD5))
        val depth = parseColorHex(meta.depthColorHex, Color(0xFF2E358F))
        return GameCategory(
            id = meta.id,
            title = meta.title,
            subtitle = meta.subtitle,
            voicePrompt = meta.voicePrompt,
            voiceCue = null,
            accentColor = accent,
            depthColor = depth,
            icon = { ExternalIslandCategoryIcon(iconToken = meta.iconToken, accentColor = accent) },
            voiceRawKey = meta.voiceRawKey,
            hubWelcomeVoice = meta.hubWelcomeVoice,
            hubWelcomeRawKey = meta.hubWelcomeRawKey,
            isExternal = true
        )
    }

    private fun parseIslandObject(obj: JSONObject, fallbackId: String): ExternalIslandMeta? {
        val id = obj.optString("id")
            .ifBlank { obj.optString("categoryId") }
            .ifBlank { fallbackId }
            .trim()
            .lowercase()
        if (id.isEmpty()) return null
        val titleObj = obj.optJSONObject("title") ?: return null
        val title = ColorMatchJsonLoader.parseLocalizedText(titleObj)
        val subtitle = obj.optJSONObject("subtitle")
            ?.let(ColorMatchJsonLoader::parseLocalizedText)
            ?: LocalizedText("外置主题岛", "External Island")
        val voicePrompt = obj.optJSONObject("voicePrompt")
            ?.let(ColorMatchJsonLoader::parseLocalizedText)
            ?: title
        val voiceRawKey = obj.optString("voiceAudioKey")
            .ifBlank { obj.optString("voiceRawKey") }
            .ifBlank { "ext_island_$id" }
        val hubWelcomeVoice = obj.optJSONObject("hubWelcomeVoice")
            ?.let(ColorMatchJsonLoader::parseLocalizedText)
        val hubWelcomeRawKey = obj.optString("hubWelcomeAudioKey")
            .ifBlank { obj.optString("hubWelcomeRawKey") }
            .ifBlank { "ext_${id}_hub_welcome" }
        val accentHex = obj.optString("accentColor").ifBlank { "#4F5BD5" }
        val depthHex = obj.optString("depthColor").ifBlank { "#2E358F" }
        val iconToken = obj.optString("icon")
            .ifBlank { obj.optString("iconArt") }
            .ifBlank { null }
        val order = obj.optInt("order", 100)
        return ExternalIslandMeta(
            id = id,
            title = title,
            subtitle = subtitle,
            voicePrompt = voicePrompt,
            voiceRawKey = voiceRawKey,
            hubWelcomeVoice = hubWelcomeVoice,
            hubWelcomeRawKey = hubWelcomeRawKey,
            accentColorHex = accentHex,
            depthColorHex = depthHex,
            iconToken = iconToken,
            order = order
        )
    }

    private fun parseMeta(manifestRelativePath: String, manifestJson: String): ExternalGamePluginMeta? =
        parseMetaFromObject(manifestRelativePath, JSONObject(manifestJson))

    private fun parseMetaFromObject(manifestRelativePath: String, root: JSONObject): ExternalGamePluginMeta? {
        val plugin = root.optJSONObject("plugin")
        val metaSource = plugin ?: root.takeIf { it.has("pluginId") && it.has("title") } ?: return null
        val rawGameType = plugin?.optString("gameType").orEmpty()
            .ifBlank { root.optString("gameType", "color_match") }
        val gameType = ExternalGameType.fromJson(rawGameType) ?: return null
        val pluginId = metaSource.optString("id")
            .ifBlank { metaSource.optString("pluginId") }
            .ifBlank {
                "ext_" + root.optString("packId", manifestRelativePath.removeSuffix(".json"))
            }
        val inlineIslandId = root.optJSONObject("island")?.optString("id").orEmpty()
        val categoryId = metaSource.optString("categoryId")
            .ifBlank { root.optString("categoryId") }
            .ifBlank { inlineIslandId }
            .ifBlank {
                when (gameType) {
                    ExternalGameType.NUMBER_COUNT, ExternalGameType.NUMBER_COMPARE -> "number"
                    ExternalGameType.LOGIC_BEAR_SORT -> "logic"
                    ExternalGameType.MUSIC_LISTEN -> "music"
                    ExternalGameType.ANIMAL_WORLD -> "animal"
                    ExternalGameType.VEHICLE_TOWN -> "vehicle"
                    ExternalGameType.DINO_WORLD -> "dino"
                    ExternalGameType.VEGGIE_GARDEN -> "garden"
                    ExternalGameType.WEATHER_SEASONS -> "weather"
                    ExternalGameType.COLOR_MATCH, ExternalGameType.COLOR_MIX -> "color"
                }
            }
        val ageMin = if (metaSource.has("ageMin")) {
            metaSource.optInt("ageMin", 3)
        } else {
            metaSource.optInt("minAge", 3)
        }
        val rawAgeMax = if (metaSource.has("ageMax")) {
            metaSource.optInt("ageMax", 5)
        } else {
            metaSource.optInt("maxAge", 5)
        }
        val ageMax = rawAgeMax.coerceAtLeast(ageMin)
        val titleObj = metaSource.optJSONObject("title") ?: return null
        val title = ColorMatchJsonLoader.parseLocalizedText(titleObj)
        val subtitle = metaSource.optJSONObject("subtitle")
            ?.let { ColorMatchJsonLoader.parseLocalizedText(it) }
            ?: LocalizedText("外置题库", "External pack", "外置", "외장", "Externo", "Externe")
        val levelTitle = metaSource.optJSONObject("levelTitle")
            ?.let { ColorMatchJsonLoader.parseLocalizedText(it) }
            ?: title
        val iconToken = metaSource.optString("icon")
            .ifBlank { metaSource.optString("iconArt") }
            .ifBlank { root.optString("icon").ifBlank { null } }
        val stickerRaw = metaSource.optString("rewardSticker")
            .ifBlank { root.optString("rewardSticker") }
            .trim()
        val rewardStickerOverride = stickerRaw.takeIf { it.isNotEmpty() }?.let { token ->
            runCatching { StickerId.valueOf(token.uppercase()) }.getOrNull()
        }
        return ExternalGamePluginMeta(
            pluginId = pluginId,
            gameType = gameType,
            categoryId = categoryId,
            manifestRelativePath = manifestRelativePath,
            ageRange = ageMin..ageMax,
            title = title,
            subtitle = subtitle,
            levelTitle = levelTitle,
            iconToken = iconToken,
            rewardStickerOverride = rewardStickerOverride
        )
    }

    private fun parseColorHex(hex: String, fallback: Color): Color = runCatching {
        Color(AndroidColor.parseColor(hex.trim()))
    }.getOrDefault(fallback)
}
