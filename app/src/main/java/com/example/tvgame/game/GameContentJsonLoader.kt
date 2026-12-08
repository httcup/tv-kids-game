package com.example.tvgame.game

import android.content.Context
import android.graphics.Color as AndroidColor
import androidx.compose.ui.graphics.Color
import com.example.tvgame.audio.VoiceCue
import com.example.tvgame.i18n.LocalizedText
import com.example.tvgame.plugin.music.InstrumentOption
import com.example.tvgame.plugin.music.InstrumentType
import org.json.JSONArray
import org.json.JSONObject

internal data class DinoExternalIntroSpec(
    val showcaseArt: DinoArtKind? = null,
    val showcaseImage: String? = null,
    val companionArt: DinoArtKind? = null,
    val companionImage: String? = null,
    val inviteVoice: LocalizedText? = null,
    val inviteAudioKey: String? = null,
    val revealVoice: LocalizedText? = null,
    val revealAudioKey: String? = null
)

internal data class DinoExternalPackData(
    val packId: String,
    val mode: DinoLessonMode,
    val intro: DinoExternalIntroSpec? = null,
    val rounds: List<DinoRoundSpec>
)

internal data class GardenExternalIntroSpec(
    val showcaseArt: GardenArtKind? = null,
    val showcaseImage: String? = null,
    val companionArt: GardenArtKind? = null,
    val companionImage: String? = null,
    val inviteVoice: LocalizedText? = null,
    val inviteAudioKey: String? = null,
    val revealVoice: LocalizedText? = null,
    val revealAudioKey: String? = null
)

internal data class GardenExternalPackData(
    val packId: String,
    val mode: GardenLessonMode,
    val intro: GardenExternalIntroSpec? = null,
    val rounds: List<GardenRoundSpec>
)

internal data class WeatherExternalIntroSpec(
    val showcaseArt: WeatherArtKind? = null,
    val showcaseImage: String? = null,
    val companionArt: WeatherArtKind? = null,
    val companionImage: String? = null,
    val inviteVoice: LocalizedText? = null,
    val inviteAudioKey: String? = null,
    val revealVoice: LocalizedText? = null,
    val revealAudioKey: String? = null
)

internal data class WeatherExternalPackData(
    val packId: String,
    val mode: WeatherLessonMode,
    val intro: WeatherExternalIntroSpec? = null,
    val rounds: List<WeatherRoundSpec>
)

internal data class AnimalExternalIntroSpec(
    val showcaseArt: AnimalArtKind? = null,
    val showcaseImage: String? = null,
    val companionArt: AnimalArtKind? = null,
    val companionImage: String? = null,
    val inviteVoice: LocalizedText? = null,
    val inviteAudioKey: String? = null,
    val revealVoice: LocalizedText? = null,
    val revealAudioKey: String? = null
)

internal data class AnimalExternalPackData(
    val packId: String,
    val mode: AnimalLessonMode,
    val intro: AnimalExternalIntroSpec? = null,
    val rounds: List<AnimalRoundSpec>
)

internal data class VehicleExternalIntroSpec(
    val showcaseArt: VehicleArtKind? = null,
    val showcaseImage: String? = null,
    val companionArt: VehicleArtKind? = null,
    val companionImage: String? = null,
    val inviteVoice: LocalizedText? = null,
    val inviteAudioKey: String? = null,
    val revealVoice: LocalizedText? = null,
    val revealAudioKey: String? = null
)

internal data class VehicleExternalPackData(
    val packId: String,
    val mode: VehicleLessonMode,
    val intro: VehicleExternalIntroSpec? = null,
    val rounds: List<VehicleRoundSpec>
)

internal data class LogicSortExternalIntroSpec(
    val bodyColor: Color? = null,
    val bellyColor: Color? = null,
    val inviteVoice: LocalizedText? = null,
    val inviteAudioKey: String? = null,
    val step1Voice: LocalizedText? = null,
    val step1AudioKey: String? = null,
    val step2Voice: LocalizedText? = null,
    val step2AudioKey: String? = null
)

internal data class LogicSortExternalPackData(
    val packId: String,
    val chapterTitles: List<LocalizedText>,
    val intro: LogicSortExternalIntroSpec? = null,
    val rounds: List<SortRound>
)

/**
 * 数字 / 逻辑 / 混色 / 听音 / 动物 / 交通 / 恐龙 / 蔬果 / 天气题库：外置 content/ 优先，否则 assets 内置 manifest。
 */
object GameContentJsonLoader {

    fun loadNumberCount(context: Context, manifest: String = GameContentIds.NUMBER_COUNT): List<NumberCountChapter> {
        return runCatching {
            val root = JSONObject(ExternalContentStorage.readText(context, manifest))
            val chapters = root.getJSONArray("chapters")
            buildList {
                for (i in 0 until chapters.length()) {
                    val ch = chapters.getJSONObject(i)
                    val qs = ch.getJSONArray("questions")
                    val questions = buildList {
                        for (j in 0 until qs.length()) {
                            val q = qs.getJSONObject(j)
                            val sheepCount = q.getInt("sheepCount")
                            val mode = parseNumberQuestionMode(q.optString("mode"))
                            val optsArr = q.optJSONArray("options")
                            val parsedOptions = if (optsArr != null && optsArr.length() > 0) {
                                buildList {
                                    for (k in 0 until optsArr.length()) add(optsArr.getInt(k))
                                }
                            } else {
                                listOf(sheepCount)
                            }
                            if (mode != NumberQuestionMode.INTRO && sheepCount !in parsedOptions) continue
                            val promptText = q.optJSONObject("promptText")
                                ?.let { ColorMatchJsonLoader.parseLocalizedText(it) }
                            val spokenPrompt = q.optJSONObject("spokenPrompt")
                                ?.let { ColorMatchJsonLoader.parseLocalizedText(it) }
                            val promptAudioKey = q.optString("promptAudioKey").ifBlank { null }
                            add(
                                NumberQuestion(
                                    id = q.optInt("id", j + 1),
                                    sheepCount = sheepCount,
                                    options = parsedOptions,
                                    mode = mode,
                                    promptText = promptText,
                                    spokenPrompt = spokenPrompt,
                                    promptAudioKey = promptAudioKey
                                )
                            )
                        }
                    }
                    if (questions.isNotEmpty()) {
                        add(NumberCountChapter(ColorMatchJsonLoader.parseLocalizedText(ch.getJSONObject("title")), questions))
                    }
                }
            }
        }.getOrNull()?.takeIf { it.isNotEmpty() } ?: defaultNumberChapters()
    }

    fun loadNumberCompare(context: Context, manifest: String = GameContentIds.NUMBER_COMPARE): List<NumberCompareRound> {
        return runCatching {
            val root = JSONObject(ExternalContentStorage.readText(context, manifest))
            val rounds = root.getJSONArray("rounds")
            buildList {
                for (i in 0 until rounds.length()) {
                    val r = rounds.getJSONObject(i)
                    add(
                        NumberCompareRound(
                            id = r.optInt("id", i + 1),
                            leftCount = r.getInt("left"),
                            rightCount = r.getInt("right")
                        )
                    )
                }
            }
        }.getOrNull()?.takeIf { it.isNotEmpty() } ?: defaultCompareRounds()
    }

    internal fun loadLogicSortPack(
        context: Context,
        manifest: String = GameContentIds.LOGIC_BEAR_SORT
    ): LogicSortExternalPackData {
        return runCatching {
            val root = JSONObject(ExternalContentStorage.readText(context, manifest))
            val packId = root.optString("packId", manifest.substringAfterLast('/').removeSuffix(".json"))
            val titles = root.optJSONArray("chapterTitles")?.let { arr ->
                buildList {
                    for (i in 0 until arr.length()) {
                        add(ColorMatchJsonLoader.parseLocalizedText(arr.getJSONObject(i)))
                    }
                }
            }.orEmpty()
            val intro = root.optJSONObject("intro")?.let { introObj ->
                LogicSortExternalIntroSpec(
                    bodyColor = introObj.optString("bodyColor").takeIf { it.isNotBlank() }?.let(::parseHex),
                    bellyColor = introObj.optString("bellyColor").takeIf { it.isNotBlank() }?.let(::parseHex),
                    inviteVoice = introObj.optJSONObject("inviteVoice")?.let(ColorMatchJsonLoader::parseLocalizedText),
                    inviteAudioKey = introObj.optString("inviteAudioKey").ifBlank { null },
                    step1Voice = introObj.optJSONObject("step1Voice")?.let(ColorMatchJsonLoader::parseLocalizedText),
                    step1AudioKey = introObj.optString("step1AudioKey").ifBlank { null },
                    step2Voice = introObj.optJSONObject("step2Voice")?.let(ColorMatchJsonLoader::parseLocalizedText),
                    step2AudioKey = introObj.optString("step2AudioKey").ifBlank { null }
                )
            }
            val roundsArr = root.getJSONArray("rounds")
            val rounds = buildList {
                for (i in 0 until roundsArr.length()) {
                    val r = roundsArr.getJSONObject(i)
                    val order = r.getJSONArray("initialOrder")
                    val parsedOrder = buildList {
                        for (k in 0 until order.length()) {
                            add(BearSize.valueOf(order.getString(k).uppercase()))
                        }
                    }
                    if (parsedOrder.toSet() != BearSize.entries.toSet()) continue
                    val promptTitle = r.optJSONObject("promptTitle")
                        ?.let(ColorMatchJsonLoader::parseLocalizedText)
                    val spokenPrompt = r.optJSONObject("spokenPrompt")
                        ?.let(ColorMatchJsonLoader::parseLocalizedText)
                    val promptKey = r.optString("promptAudioKey").ifBlank { null }
                    add(
                        SortRound(
                            id = r.optInt("id", i + 1),
                            bodyColor = parseHex(r.optString("bodyColor", "#C68B59")),
                            bellyColor = parseHex(r.optString("bellyColor", "#FFF1E0")),
                            initialOrder = parsedOrder,
                            promptTitle = promptTitle,
                            spokenPrompt = spokenPrompt,
                            promptAudioKey = promptKey
                        )
                    )
                }
            }
            require(rounds.isNotEmpty()) { "Logic bear sort pack has no valid rounds: $manifest" }
            LogicSortExternalPackData(
                packId = packId,
                chapterTitles = titles,
                intro = intro,
                rounds = rounds
            )
        }.getOrElse {
            LogicSortExternalPackData(
                packId = "logic_bear_sort_fallback",
                chapterTitles = defaultLogicChapters(),
                intro = null,
                rounds = defaultLogicRounds()
            )
        }
    }

    fun loadLogicSort(context: Context, manifest: String = GameContentIds.LOGIC_BEAR_SORT): Pair<List<SortRound>, List<LocalizedText>> {
        val pack = loadLogicSortPack(context, manifest)
        return pack.rounds to pack.chapterTitles
    }

    fun loadColorMix(context: Context, manifest: String = GameContentIds.COLOR_MIX): List<ColorMixRound> {
        return runCatching {
            val root = JSONObject(ExternalContentStorage.readText(context, manifest))
            val rounds = root.getJSONArray("rounds")
            val paints = defaultPaints()
            buildList {
                for (i in 0 until rounds.length()) {
                    val r = rounds.getJSONObject(i)
                    val left = r.getJSONObject("left")
                    val right = r.getJSONObject("right")
                    val resultId = r.getString("resultId")
                    val resultPaint = paints.getValue(resultId)
                    val optionIds = r.getJSONArray("optionIds")
                    val options = buildList {
                        for (k in 0 until optionIds.length()) {
                            paints[optionIds.getString(k)]?.let {
                                add(PaintChoice(it.id, it.zh, it.en, it.color, audioKey = "paint_opt_${it.id}"))
                            }
                        }
                    }
                    if (options.none { it.id == resultId }) continue
                    val cue = runCatching { VoiceCue.valueOf(r.optString("voiceCue", "MIX_RED_YELLOW")) }
                        .getOrDefault(VoiceCue.MIX_RED_YELLOW)
                    add(
                        ColorMixRound(
                            id = r.optInt("id", i + 1),
                            leftNameZh = left.optString("zh", "红色"),
                            leftNameEn = left.optString("en", "Red"),
                            leftColor = parseHex(left.optString("color", "#EF5B5B")),
                            rightNameZh = right.optString("zh", "黄色"),
                            rightNameEn = right.optString("en", "Yellow"),
                            rightColor = parseHex(right.optString("color", "#F6C65B")),
                            resultId = resultId,
                            resultColor = parseHex(r.optString("resultColor", resultPaint.colorHex)),
                            voiceCue = cue,
                            options = options
                        )
                    )
                }
            }
        }.getOrNull()?.takeIf { it.isNotEmpty() } ?: defaultColorMixRounds()
    }

    fun loadMusicRounds(context: Context, manifest: String = GameContentIds.MUSIC_QUIZ): List<InstrumentOption> {
        return runCatching {
            val root = JSONObject(ExternalContentStorage.readText(context, manifest))
            val rounds = root.getJSONArray("rounds")
            buildList {
                for (i in 0 until rounds.length()) {
                    val r = rounds.getJSONObject(i)
                    val type = InstrumentType.valueOf(r.getString("instrument").uppercase())
                    val name = if (r.has("name")) {
                        ColorMatchJsonLoader.parseLocalizedText(r.getJSONObject("name"))
                    } else {
                        defaultInstrumentName(type)
                    }
                    val audioKey = r.optString("audioKey").ifBlank { "music_opt_${type.name.lowercase()}" }
                    add(InstrumentOption(type, name, audioKey = audioKey))
                }
            }
        }.getOrNull()?.takeIf { it.isNotEmpty() } ?: defaultMusicCatalog()
    }

    private fun extractExternalImageToken(explicitImg: String, artField: String, parsedEnum: Any?): String? {
        val cleanImg = explicitImg.trim()
        if (cleanImg.isNotEmpty()) return cleanImg
        val cleanArt = artField.trim()
        if (parsedEnum == null && cleanArt.isNotEmpty()) return cleanArt
        return null
    }

    private fun matchesOptionTarget(
        id: String,
        artName: String,
        imageToken: String?,
        rawTarget: String
    ): Boolean {
        val target = rawTarget.trim()
        if (target.isEmpty()) return false
        if (id.equals(target, ignoreCase = true)) return true
        if (!imageToken.isNullOrBlank()) {
            return imageToken.equals(target, ignoreCase = true) ||
                ExternalContentStorage.imageTokenStem(imageToken)
                    .equals(ExternalContentStorage.imageTokenStem(target), ignoreCase = true)
        }
        return artName.equals(target, ignoreCase = true)
    }

    internal fun loadDinoWorldPack(
        context: Context,
        manifest: String,
        fallbackMode: DinoLessonMode = DinoLessonMode.FOSSIL_DIGGERS
    ): DinoExternalPackData {
        return runCatching {
            val root = JSONObject(ExternalContentStorage.readText(context, manifest))
            val packId = root.optString("packId", manifest.substringAfterLast('/').removeSuffix(".json"))
            val mode = runCatching {
                DinoLessonMode.valueOf(root.optString("mode", fallbackMode.name).uppercase())
            }.getOrDefault(fallbackMode)
            val intro = root.optJSONObject("intro")?.let { introObj ->
                val rawShowArt = introObj.optString("showcaseArt")
                val parsedShow = parseDinoArt(rawShowArt)
                val rawCompArt = introObj.optString("companionArt")
                val parsedComp = parseDinoArt(rawCompArt)
                DinoExternalIntroSpec(
                    showcaseArt = parsedShow,
                    showcaseImage = extractExternalImageToken(introObj.optString("showcaseImage"), rawShowArt, parsedShow),
                    companionArt = parsedComp,
                    companionImage = extractExternalImageToken(introObj.optString("companionImage"), rawCompArt, parsedComp),
                    inviteVoice = introObj.optJSONObject("inviteVoice")?.let(ColorMatchJsonLoader::parseLocalizedText),
                    inviteAudioKey = introObj.optString("inviteAudioKey").ifBlank { null },
                    revealVoice = introObj.optJSONObject("revealVoice")?.let(ColorMatchJsonLoader::parseLocalizedText),
                    revealAudioKey = introObj.optString("revealAudioKey").ifBlank { null }
                )
            }
            val roundsArr = root.getJSONArray("rounds")
            val rounds = buildList {
                for (i in 0 until roundsArr.length()) {
                    val r = roundsArr.getJSONObject(i)
                    val roundId = r.optString("id").ifBlank { "${packId}_r${i + 1}" }
                    val isGuided = r.optBoolean("isGuided", false)
                    val options = parseDinoOptions(r.getJSONArray("options"), mode.showcaseArt)
                    if (options.size < 2) continue
                    val rawTarget = r.optString("correctId")
                        .ifBlank { r.optString("correctArt") }
                        .ifBlank { r.optString("correctImage") }
                    val correctOpt = options.firstOrNull {
                        matchesOptionTarget(it.id, it.art.name, it.imageToken, rawTarget)
                    } ?: continue
                    val rawBadgeArt = r.optString("badgeArt")
                    val parsedBadgeArt = parseDinoArt(rawBadgeArt)
                    val explicitBadgeImg = extractExternalImageToken(r.optString("badgeImage"), rawBadgeArt, parsedBadgeArt)
                    val badgeImage = explicitBadgeImg
                        ?: if (parsedBadgeArt == null && rawBadgeArt.isBlank()) correctOpt.imageToken else null
                    val badgeArt = parsedBadgeArt ?: correctOpt.art
                    val promptTitle = ColorMatchJsonLoader.parseLocalizedText(r.getJSONObject("promptTitle"))
                    val spokenPrompt = r.optJSONObject("spokenPrompt")
                        ?.let(ColorMatchJsonLoader::parseLocalizedText)
                        ?: promptTitle
                    val promptKey = r.optString("promptAudioKey")
                        .ifBlank { "dino_${roundId}_prompt" }
                    add(
                        DinoRoundSpec(
                            id = roundId,
                            isGuided = isGuided,
                            badgeArt = badgeArt,
                            promptTitle = promptTitle,
                            spokenPrompt = spokenPrompt,
                            options = options,
                            correctId = correctOpt.id,
                            promptRawKey = promptKey,
                            badgeImage = badgeImage
                        )
                    )
                }
            }
            require(rounds.isNotEmpty()) { "Dino pack has no valid rounds: $manifest" }
            DinoExternalPackData(packId = packId, mode = mode, intro = intro, rounds = rounds)
        }.getOrElse {
            DinoExternalPackData(
                packId = "dino_fallback",
                mode = fallbackMode,
                intro = null,
                rounds = buildDinoWorldRounds(mode = fallbackMode, seed = 0, isCapstone = true)
            )
        }
    }

    internal fun loadVeggieGardenPack(
        context: Context,
        manifest: String,
        fallbackMode: GardenLessonMode = GardenLessonMode.FARM_TO_TABLE
    ): GardenExternalPackData {
        return runCatching {
            val root = JSONObject(ExternalContentStorage.readText(context, manifest))
            val packId = root.optString("packId", manifest.substringAfterLast('/').removeSuffix(".json"))
            val mode = runCatching {
                GardenLessonMode.valueOf(root.optString("mode", fallbackMode.name).uppercase())
            }.getOrDefault(fallbackMode)
            val intro = root.optJSONObject("intro")?.let { introObj ->
                val rawShowArt = introObj.optString("showcaseArt")
                val parsedShow = parseGardenArt(rawShowArt)
                val rawCompArt = introObj.optString("companionArt")
                val parsedComp = parseGardenArt(rawCompArt)
                GardenExternalIntroSpec(
                    showcaseArt = parsedShow,
                    showcaseImage = extractExternalImageToken(introObj.optString("showcaseImage"), rawShowArt, parsedShow),
                    companionArt = parsedComp,
                    companionImage = extractExternalImageToken(introObj.optString("companionImage"), rawCompArt, parsedComp),
                    inviteVoice = introObj.optJSONObject("inviteVoice")?.let(ColorMatchJsonLoader::parseLocalizedText),
                    inviteAudioKey = introObj.optString("inviteAudioKey").ifBlank { null },
                    revealVoice = introObj.optJSONObject("revealVoice")?.let(ColorMatchJsonLoader::parseLocalizedText),
                    revealAudioKey = introObj.optString("revealAudioKey").ifBlank { null }
                )
            }
            val roundsArr = root.getJSONArray("rounds")
            val rounds = buildList {
                for (i in 0 until roundsArr.length()) {
                    val r = roundsArr.getJSONObject(i)
                    val roundId = r.optString("id").ifBlank { "${packId}_r${i + 1}" }
                    val isGuided = r.optBoolean("isGuided", false)
                    val options = parseGardenOptions(r.getJSONArray("options"), mode.showcaseArt)
                    if (options.size < 2) continue
                    val rawTarget = r.optString("correctId")
                        .ifBlank { r.optString("correctArt") }
                        .ifBlank { r.optString("correctImage") }
                    val correctOpt = options.firstOrNull {
                        matchesOptionTarget(it.id, it.art.name, it.imageToken, rawTarget)
                    } ?: continue
                    val rawBadgeArt = r.optString("badgeArt")
                    val parsedBadgeArt = parseGardenArt(rawBadgeArt)
                    val explicitBadgeImg = extractExternalImageToken(r.optString("badgeImage"), rawBadgeArt, parsedBadgeArt)
                    val badgeImage = explicitBadgeImg
                        ?: if (parsedBadgeArt == null && rawBadgeArt.isBlank()) correctOpt.imageToken else null
                    val badgeArt = parsedBadgeArt ?: correctOpt.art
                    val promptTitle = ColorMatchJsonLoader.parseLocalizedText(r.getJSONObject("promptTitle"))
                    val spokenPrompt = r.optJSONObject("spokenPrompt")
                        ?.let(ColorMatchJsonLoader::parseLocalizedText)
                        ?: promptTitle
                    val promptKey = r.optString("promptAudioKey")
                        .ifBlank { "garden_${roundId}_prompt" }
                    add(
                        GardenRoundSpec(
                            id = roundId,
                            isGuided = isGuided,
                            badgeArt = badgeArt,
                            promptTitle = promptTitle,
                            spokenPrompt = spokenPrompt,
                            options = options,
                            correctId = correctOpt.id,
                            promptRawKey = promptKey,
                            badgeImage = badgeImage
                        )
                    )
                }
            }
            require(rounds.isNotEmpty()) { "Garden pack has no valid rounds: $manifest" }
            GardenExternalPackData(packId = packId, mode = mode, intro = intro, rounds = rounds)
        }.getOrElse {
            GardenExternalPackData(
                packId = "garden_fallback",
                mode = fallbackMode,
                intro = null,
                rounds = buildVeggieGardenRounds(mode = fallbackMode, seed = 0, isCapstone = true)
            )
        }
    }

    internal fun loadWeatherSeasonsPack(
        context: Context,
        manifest: String,
        fallbackMode: WeatherLessonMode = WeatherLessonMode.RAINBOW_WATER_SCIENCE
    ): WeatherExternalPackData {
        return runCatching {
            val root = JSONObject(ExternalContentStorage.readText(context, manifest))
            val packId = root.optString("packId", manifest.substringAfterLast('/').removeSuffix(".json"))
            val mode = runCatching {
                WeatherLessonMode.valueOf(root.optString("mode", fallbackMode.name).uppercase())
            }.getOrDefault(fallbackMode)
            val intro = root.optJSONObject("intro")?.let { introObj ->
                val rawShowArt = introObj.optString("showcaseArt")
                val parsedShow = parseWeatherArt(rawShowArt)
                val rawCompArt = introObj.optString("companionArt")
                val parsedComp = parseWeatherArt(rawCompArt)
                WeatherExternalIntroSpec(
                    showcaseArt = parsedShow,
                    showcaseImage = extractExternalImageToken(introObj.optString("showcaseImage"), rawShowArt, parsedShow),
                    companionArt = parsedComp,
                    companionImage = extractExternalImageToken(introObj.optString("companionImage"), rawCompArt, parsedComp),
                    inviteVoice = introObj.optJSONObject("inviteVoice")?.let(ColorMatchJsonLoader::parseLocalizedText),
                    inviteAudioKey = introObj.optString("inviteAudioKey").ifBlank { null },
                    revealVoice = introObj.optJSONObject("revealVoice")?.let(ColorMatchJsonLoader::parseLocalizedText),
                    revealAudioKey = introObj.optString("revealAudioKey").ifBlank { null }
                )
            }
            val roundsArr = root.getJSONArray("rounds")
            val rounds = buildList {
                for (i in 0 until roundsArr.length()) {
                    val r = roundsArr.getJSONObject(i)
                    val roundId = r.optString("id").ifBlank { "${packId}_r${i + 1}" }
                    val isGuided = r.optBoolean("isGuided", false)
                    val options = parseWeatherOptions(r.getJSONArray("options"), mode.showcaseArt)
                    if (options.size < 2) continue
                    val rawTarget = r.optString("correctId")
                        .ifBlank { r.optString("correctArt") }
                        .ifBlank { r.optString("correctImage") }
                    val correctOpt = options.firstOrNull {
                        matchesOptionTarget(it.id, it.art.name, it.imageToken, rawTarget)
                    } ?: continue
                    val rawBadgeArt = r.optString("badgeArt")
                    val parsedBadgeArt = parseWeatherArt(rawBadgeArt)
                    val explicitBadgeImg = extractExternalImageToken(r.optString("badgeImage"), rawBadgeArt, parsedBadgeArt)
                    val badgeImage = explicitBadgeImg
                        ?: if (parsedBadgeArt == null && rawBadgeArt.isBlank()) correctOpt.imageToken else null
                    val badgeArt = parsedBadgeArt ?: correctOpt.art
                    val promptTitle = ColorMatchJsonLoader.parseLocalizedText(r.getJSONObject("promptTitle"))
                    val spokenPrompt = r.optJSONObject("spokenPrompt")
                        ?.let(ColorMatchJsonLoader::parseLocalizedText)
                        ?: promptTitle
                    val promptKey = r.optString("promptAudioKey")
                        .ifBlank { "weather_${roundId}_prompt" }
                    add(
                        WeatherRoundSpec(
                            id = roundId,
                            isGuided = isGuided,
                            badgeArt = badgeArt,
                            promptTitle = promptTitle,
                            spokenPrompt = spokenPrompt,
                            options = options,
                            correctId = correctOpt.id,
                            promptRawKey = promptKey,
                            badgeImage = badgeImage
                        )
                    )
                }
            }
            require(rounds.isNotEmpty()) { "Weather pack has no valid rounds: $manifest" }
            WeatherExternalPackData(packId = packId, mode = mode, intro = intro, rounds = rounds)
        }.getOrElse {
            WeatherExternalPackData(
                packId = "weather_fallback",
                mode = fallbackMode,
                intro = null,
                rounds = buildWeatherSeasonsRounds(mode = fallbackMode, seed = 0, isCapstone = true)
            )
        }
    }

    private fun parseDinoArt(raw: String): DinoArtKind? =
        raw.trim().takeIf { it.isNotEmpty() }?.let { token ->
            runCatching { DinoArtKind.valueOf(token.uppercase()) }.getOrNull()
        }

    private fun parseGardenArt(raw: String): GardenArtKind? =
        raw.trim().takeIf { it.isNotEmpty() }?.let { token ->
            runCatching { GardenArtKind.valueOf(token.uppercase()) }.getOrNull()
        }

    private fun parseWeatherArt(raw: String): WeatherArtKind? =
        raw.trim().takeIf { it.isNotEmpty() }?.let { token ->
            runCatching { WeatherArtKind.valueOf(token.uppercase()) }.getOrNull()
        }

    private fun parseDinoOptions(arr: JSONArray, fallbackArt: DinoArtKind): List<DinoCardOption> = buildList {
        for (i in 0 until arr.length()) {
            when (val item = arr.get(i)) {
                is String -> {
                    val art = parseDinoArt(item)
                    if (art != null) {
                        add(DinoCardOption(id = art.name.lowercase(), art = art))
                    } else if (ExternalContentStorage.isExplicitImageToken(item)) {
                        val stem = ExternalContentStorage.imageTokenStem(item).ifBlank { "img_$i" }
                        val lbl = LocalizedText(stem.replace('_', ' '), stem.replace('_', ' '))
                        add(DinoCardOption(id = stem.lowercase(), art = fallbackArt, label = lbl, spokenName = lbl, audioKey = "ext_opt_${stem.lowercase()}", imageToken = item.trim()))
                    }
                }
                is JSONObject -> {
                    val rawArt = item.optString("art")
                    val parsedArt = parseDinoArt(rawArt)
                    val imgToken = extractExternalImageToken(item.optString("image").ifBlank { item.optString("imagePath") }, rawArt, parsedArt)
                    if (parsedArt == null && imgToken == null) continue
                    val art = parsedArt ?: fallbackArt
                    val stem = imgToken?.let(ExternalContentStorage::imageTokenStem)?.takeIf { it.isNotBlank() } ?: art.name.lowercase()
                    val id = item.optString("id").ifBlank { stem.lowercase() }
                    val defaultTitle = parsedArt?.shortTitle ?: LocalizedText(stem.replace('_', ' '), stem.replace('_', ' '))
                    val label = item.optJSONObject("label")?.let(ColorMatchJsonLoader::parseLocalizedText) ?: defaultTitle
                    val spoken = item.optJSONObject("spokenName")?.let(ColorMatchJsonLoader::parseLocalizedText) ?: label
                    val defaultKey = if (parsedArt != null && imgToken == null) parsedArt.optionAudioKey else "ext_opt_${id.lowercase()}"
                    val key = item.optString("audioKey").ifBlank { defaultKey }
                    add(DinoCardOption(id = id, art = art, label = label, spokenName = spoken, audioKey = key, imageToken = imgToken))
                }
            }
        }
    }

    private fun parseGardenOptions(arr: JSONArray, fallbackArt: GardenArtKind): List<GardenCardOption> = buildList {
        for (i in 0 until arr.length()) {
            when (val item = arr.get(i)) {
                is String -> {
                    val art = parseGardenArt(item)
                    if (art != null) {
                        add(GardenCardOption(id = art.name.lowercase(), art = art))
                    } else if (ExternalContentStorage.isExplicitImageToken(item)) {
                        val stem = ExternalContentStorage.imageTokenStem(item).ifBlank { "img_$i" }
                        val lbl = LocalizedText(stem.replace('_', ' '), stem.replace('_', ' '))
                        add(GardenCardOption(id = stem.lowercase(), art = fallbackArt, label = lbl, spokenName = lbl, audioKey = "ext_opt_${stem.lowercase()}", imageToken = item.trim()))
                    }
                }
                is JSONObject -> {
                    val rawArt = item.optString("art")
                    val parsedArt = parseGardenArt(rawArt)
                    val imgToken = extractExternalImageToken(item.optString("image").ifBlank { item.optString("imagePath") }, rawArt, parsedArt)
                    if (parsedArt == null && imgToken == null) continue
                    val art = parsedArt ?: fallbackArt
                    val stem = imgToken?.let(ExternalContentStorage::imageTokenStem)?.takeIf { it.isNotBlank() } ?: art.name.lowercase()
                    val id = item.optString("id").ifBlank { stem.lowercase() }
                    val defaultTitle = parsedArt?.shortTitle ?: LocalizedText(stem.replace('_', ' '), stem.replace('_', ' '))
                    val label = item.optJSONObject("label")?.let(ColorMatchJsonLoader::parseLocalizedText) ?: defaultTitle
                    val spoken = item.optJSONObject("spokenName")?.let(ColorMatchJsonLoader::parseLocalizedText) ?: label
                    val defaultKey = if (parsedArt != null && imgToken == null) parsedArt.optionAudioKey else "ext_opt_${id.lowercase()}"
                    val key = item.optString("audioKey").ifBlank { defaultKey }
                    add(GardenCardOption(id = id, art = art, label = label, spokenName = spoken, audioKey = key, imageToken = imgToken))
                }
            }
        }
    }

    private fun parseWeatherOptions(arr: JSONArray, fallbackArt: WeatherArtKind): List<WeatherCardOption> = buildList {
        for (i in 0 until arr.length()) {
            when (val item = arr.get(i)) {
                is String -> {
                    val art = parseWeatherArt(item)
                    if (art != null) {
                        add(WeatherCardOption(id = art.name.lowercase(), art = art))
                    } else if (ExternalContentStorage.isExplicitImageToken(item)) {
                        val stem = ExternalContentStorage.imageTokenStem(item).ifBlank { "img_$i" }
                        val lbl = LocalizedText(stem.replace('_', ' '), stem.replace('_', ' '))
                        add(WeatherCardOption(id = stem.lowercase(), art = fallbackArt, label = lbl, spokenName = lbl, audioKey = "ext_opt_${stem.lowercase()}", imageToken = item.trim()))
                    }
                }
                is JSONObject -> {
                    val rawArt = item.optString("art")
                    val parsedArt = parseWeatherArt(rawArt)
                    val imgToken = extractExternalImageToken(item.optString("image").ifBlank { item.optString("imagePath") }, rawArt, parsedArt)
                    if (parsedArt == null && imgToken == null) continue
                    val art = parsedArt ?: fallbackArt
                    val stem = imgToken?.let(ExternalContentStorage::imageTokenStem)?.takeIf { it.isNotBlank() } ?: art.name.lowercase()
                    val id = item.optString("id").ifBlank { stem.lowercase() }
                    val defaultTitle = parsedArt?.shortTitle ?: LocalizedText(stem.replace('_', ' '), stem.replace('_', ' '))
                    val label = item.optJSONObject("label")?.let(ColorMatchJsonLoader::parseLocalizedText) ?: defaultTitle
                    val spoken = item.optJSONObject("spokenName")?.let(ColorMatchJsonLoader::parseLocalizedText) ?: label
                    val defaultKey = if (parsedArt != null && imgToken == null) parsedArt.optionAudioKey else "ext_opt_${id.lowercase()}"
                    val key = item.optString("audioKey").ifBlank { defaultKey }
                    add(WeatherCardOption(id = id, art = art, label = label, spokenName = spoken, audioKey = key, imageToken = imgToken))
                }
            }
        }
    }

    internal fun loadAnimalWorldPack(
        context: Context,
        manifest: String,
        fallbackMode: AnimalLessonMode = AnimalLessonMode.ANIMAL_SUPER_SKILLS
    ): AnimalExternalPackData {
        return runCatching {
            val root = JSONObject(ExternalContentStorage.readText(context, manifest))
            val packId = root.optString("packId", manifest.substringAfterLast('/').removeSuffix(".json"))
            val mode = runCatching {
                AnimalLessonMode.valueOf(root.optString("mode", fallbackMode.name).uppercase())
            }.getOrDefault(fallbackMode)
            val intro = root.optJSONObject("intro")?.let { introObj ->
                val rawShowArt = introObj.optString("showcaseArt")
                val parsedShow = parseAnimalArt(rawShowArt)
                val rawCompArt = introObj.optString("companionArt")
                val parsedComp = parseAnimalArt(rawCompArt)
                AnimalExternalIntroSpec(
                    showcaseArt = parsedShow,
                    showcaseImage = extractExternalImageToken(introObj.optString("showcaseImage"), rawShowArt, parsedShow),
                    companionArt = parsedComp,
                    companionImage = extractExternalImageToken(introObj.optString("companionImage"), rawCompArt, parsedComp),
                    inviteVoice = introObj.optJSONObject("inviteVoice")?.let(ColorMatchJsonLoader::parseLocalizedText),
                    inviteAudioKey = introObj.optString("inviteAudioKey").ifBlank { null },
                    revealVoice = introObj.optJSONObject("revealVoice")?.let(ColorMatchJsonLoader::parseLocalizedText),
                    revealAudioKey = introObj.optString("revealAudioKey").ifBlank { null }
                )
            }
            val roundsArr = root.getJSONArray("rounds")
            val rounds = buildList {
                for (i in 0 until roundsArr.length()) {
                    val r = roundsArr.getJSONObject(i)
                    val roundId = r.optString("id").ifBlank { "${packId}_r${i + 1}" }
                    val isGuided = r.optBoolean("isGuided", false)
                    val options = parseAnimalOptions(r.getJSONArray("options"), mode.showcaseArt)
                    if (options.size < 2) continue
                    val rawTarget = r.optString("correctId")
                        .ifBlank { r.optString("correctArt") }
                        .ifBlank { r.optString("correctImage") }
                    val correctOpt = options.firstOrNull {
                        matchesOptionTarget(it.id, it.art.name, it.imageToken, rawTarget)
                    } ?: continue
                    val rawBadgeArt = r.optString("badgeArt")
                    val parsedBadgeArt = parseAnimalArt(rawBadgeArt)
                    val explicitBadgeImg = extractExternalImageToken(r.optString("badgeImage"), rawBadgeArt, parsedBadgeArt)
                    val badgeImage = explicitBadgeImg
                        ?: if (parsedBadgeArt == null && rawBadgeArt.isBlank()) correctOpt.imageToken else null
                    val badgeArt = parsedBadgeArt ?: correctOpt.art
                    val promptTitle = ColorMatchJsonLoader.parseLocalizedText(r.getJSONObject("promptTitle"))
                    val spokenPrompt = r.optJSONObject("spokenPrompt")
                        ?.let(ColorMatchJsonLoader::parseLocalizedText)
                        ?: promptTitle
                    val gentleRetry = r.optJSONObject("gentleRetry")
                        ?.let(ColorMatchJsonLoader::parseLocalizedText)
                        ?: spokenPrompt
                    val promptKey = r.optString("promptAudioKey")
                        .ifBlank { "animal_${roundId}_prompt" }
                    add(
                        AnimalRoundSpec(
                            id = roundId,
                            isGuided = isGuided,
                            badgeArt = badgeArt,
                            promptTitle = promptTitle,
                            spokenPrompt = spokenPrompt,
                            gentleRetry = gentleRetry,
                            options = options,
                            correctId = correctOpt.id,
                            promptRawKey = promptKey,
                            badgeImage = badgeImage
                        )
                    )
                }
            }
            require(rounds.isNotEmpty()) { "Animal pack has no valid rounds: $manifest" }
            AnimalExternalPackData(packId = packId, mode = mode, intro = intro, rounds = rounds)
        }.getOrElse {
            AnimalExternalPackData(
                packId = "animal_fallback",
                mode = fallbackMode,
                intro = null,
                rounds = buildAnimalWorldRounds(mode = fallbackMode, seed = 0, isCapstone = true)
            )
        }
    }

    internal fun loadVehicleTownPack(
        context: Context,
        manifest: String,
        fallbackMode: VehicleLessonMode = VehicleLessonMode.SPECIAL_MISSION_DISPATCH
    ): VehicleExternalPackData {
        return runCatching {
            val root = JSONObject(ExternalContentStorage.readText(context, manifest))
            val packId = root.optString("packId", manifest.substringAfterLast('/').removeSuffix(".json"))
            val mode = runCatching {
                VehicleLessonMode.valueOf(root.optString("mode", fallbackMode.name).uppercase())
            }.getOrDefault(fallbackMode)
            val intro = root.optJSONObject("intro")?.let { introObj ->
                val rawShowArt = introObj.optString("showcaseArt")
                val parsedShow = parseVehicleArt(rawShowArt)
                val rawCompArt = introObj.optString("companionArt")
                val parsedComp = parseVehicleArt(rawCompArt)
                VehicleExternalIntroSpec(
                    showcaseArt = parsedShow,
                    showcaseImage = extractExternalImageToken(introObj.optString("showcaseImage"), rawShowArt, parsedShow),
                    companionArt = parsedComp,
                    companionImage = extractExternalImageToken(introObj.optString("companionImage"), rawCompArt, parsedComp),
                    inviteVoice = introObj.optJSONObject("inviteVoice")?.let(ColorMatchJsonLoader::parseLocalizedText),
                    inviteAudioKey = introObj.optString("inviteAudioKey").ifBlank { null },
                    revealVoice = introObj.optJSONObject("revealVoice")?.let(ColorMatchJsonLoader::parseLocalizedText),
                    revealAudioKey = introObj.optString("revealAudioKey").ifBlank { null }
                )
            }
            val roundsArr = root.getJSONArray("rounds")
            val rounds = buildList {
                for (i in 0 until roundsArr.length()) {
                    val r = roundsArr.getJSONObject(i)
                    val roundId = r.optString("id").ifBlank { "${packId}_r${i + 1}" }
                    val isGuided = r.optBoolean("isGuided", false)
                    val options = parseVehicleOptions(r.getJSONArray("options"), mode.showcaseArt)
                    if (options.size < 2) continue
                    val rawTarget = r.optString("correctId")
                        .ifBlank { r.optString("correctArt") }
                        .ifBlank { r.optString("correctImage") }
                    val correctOpt = options.firstOrNull {
                        matchesOptionTarget(it.id, it.art.name, it.imageToken, rawTarget)
                    } ?: continue
                    val rawBadgeArt = r.optString("badgeArt")
                    val parsedBadgeArt = parseVehicleArt(rawBadgeArt)
                    val explicitBadgeImg = extractExternalImageToken(r.optString("badgeImage"), rawBadgeArt, parsedBadgeArt)
                    val badgeImage = explicitBadgeImg
                        ?: if (parsedBadgeArt == null && rawBadgeArt.isBlank()) correctOpt.imageToken else null
                    val badgeArt = parsedBadgeArt ?: correctOpt.art
                    val promptTitle = ColorMatchJsonLoader.parseLocalizedText(r.getJSONObject("promptTitle"))
                    val spokenPrompt = r.optJSONObject("spokenPrompt")
                        ?.let(ColorMatchJsonLoader::parseLocalizedText)
                        ?: promptTitle
                    val gentleRetry = r.optJSONObject("gentleRetry")
                        ?.let(ColorMatchJsonLoader::parseLocalizedText)
                        ?: spokenPrompt
                    val promptKey = r.optString("promptAudioKey")
                        .ifBlank { "vehicle_${roundId}_prompt" }
                    add(
                        VehicleRoundSpec(
                            id = roundId,
                            isGuided = isGuided,
                            badgeArt = badgeArt,
                            promptTitle = promptTitle,
                            spokenPrompt = spokenPrompt,
                            gentleRetry = gentleRetry,
                            options = options,
                            correctId = correctOpt.id,
                            promptRawKey = promptKey,
                            badgeImage = badgeImage
                        )
                    )
                }
            }
            require(rounds.isNotEmpty()) { "Vehicle pack has no valid rounds: $manifest" }
            VehicleExternalPackData(packId = packId, mode = mode, intro = intro, rounds = rounds)
        }.getOrElse {
            VehicleExternalPackData(
                packId = "vehicle_fallback",
                mode = fallbackMode,
                intro = null,
                rounds = buildVehicleTownRounds(mode = fallbackMode, seed = 0, isCapstone = true)
            )
        }
    }

    private fun parseAnimalArt(raw: String): AnimalArtKind? =
        raw.trim().takeIf { it.isNotEmpty() }?.let { token ->
            runCatching { AnimalArtKind.valueOf(token.uppercase()) }.getOrNull()
        }

    private fun parseVehicleArt(raw: String): VehicleArtKind? =
        raw.trim().takeIf { it.isNotEmpty() }?.let { token ->
            runCatching { VehicleArtKind.valueOf(token.uppercase()) }.getOrNull()
        }

    private fun parseAnimalOptions(arr: JSONArray, fallbackArt: AnimalArtKind): List<AnimalCardOption> = buildList {
        for (i in 0 until arr.length()) {
            when (val item = arr.get(i)) {
                is String -> {
                    val art = parseAnimalArt(item)
                    if (art != null) {
                        add(AnimalCardOption(id = art.name.lowercase(), art = art))
                    } else if (ExternalContentStorage.isExplicitImageToken(item)) {
                        val stem = ExternalContentStorage.imageTokenStem(item).ifBlank { "img_$i" }
                        val lbl = LocalizedText(stem.replace('_', ' '), stem.replace('_', ' '))
                        add(AnimalCardOption(id = stem.lowercase(), art = fallbackArt, label = lbl, spokenName = lbl, audioKey = "ext_opt_${stem.lowercase()}", imageToken = item.trim()))
                    }
                }
                is JSONObject -> {
                    val rawArt = item.optString("art")
                    val parsedArt = parseAnimalArt(rawArt)
                    val imgToken = extractExternalImageToken(item.optString("image").ifBlank { item.optString("imagePath") }, rawArt, parsedArt)
                    if (parsedArt == null && imgToken == null) continue
                    val art = parsedArt ?: fallbackArt
                    val stem = imgToken?.let(ExternalContentStorage::imageTokenStem)?.takeIf { it.isNotBlank() } ?: art.name.lowercase()
                    val id = item.optString("id").ifBlank { stem.lowercase() }
                    val defaultTitle = parsedArt?.shortTitle ?: LocalizedText(stem.replace('_', ' '), stem.replace('_', ' '))
                    val label = item.optJSONObject("label")?.let(ColorMatchJsonLoader::parseLocalizedText) ?: defaultTitle
                    val spoken = item.optJSONObject("spokenName")?.let(ColorMatchJsonLoader::parseLocalizedText) ?: label
                    val defaultKey = if (parsedArt != null && imgToken == null) parsedArt.optionAudioKey else "ext_opt_${id.lowercase()}"
                    val key = item.optString("audioKey").ifBlank { defaultKey }
                    add(AnimalCardOption(id = id, art = art, label = label, spokenName = spoken, audioKey = key, imageToken = imgToken))
                }
            }
        }
    }

    private fun parseVehicleOptions(arr: JSONArray, fallbackArt: VehicleArtKind): List<VehicleCardOption> = buildList {
        for (i in 0 until arr.length()) {
            when (val item = arr.get(i)) {
                is String -> {
                    val art = parseVehicleArt(item)
                    if (art != null) {
                        add(VehicleCardOption(id = art.name.lowercase(), art = art))
                    } else if (ExternalContentStorage.isExplicitImageToken(item)) {
                        val stem = ExternalContentStorage.imageTokenStem(item).ifBlank { "img_$i" }
                        val lbl = LocalizedText(stem.replace('_', ' '), stem.replace('_', ' '))
                        add(VehicleCardOption(id = stem.lowercase(), art = fallbackArt, label = lbl, spokenName = lbl, audioKey = "ext_opt_${stem.lowercase()}", imageToken = item.trim()))
                    }
                }
                is JSONObject -> {
                    val rawArt = item.optString("art")
                    val parsedArt = parseVehicleArt(rawArt)
                    val imgToken = extractExternalImageToken(item.optString("image").ifBlank { item.optString("imagePath") }, rawArt, parsedArt)
                    if (parsedArt == null && imgToken == null) continue
                    val art = parsedArt ?: fallbackArt
                    val stem = imgToken?.let(ExternalContentStorage::imageTokenStem)?.takeIf { it.isNotBlank() } ?: art.name.lowercase()
                    val id = item.optString("id").ifBlank { stem.lowercase() }
                    val defaultTitle = parsedArt?.shortTitle ?: LocalizedText(stem.replace('_', ' '), stem.replace('_', ' '))
                    val label = item.optJSONObject("label")?.let(ColorMatchJsonLoader::parseLocalizedText) ?: defaultTitle
                    val spoken = item.optJSONObject("spokenName")?.let(ColorMatchJsonLoader::parseLocalizedText) ?: label
                    val defaultKey = if (parsedArt != null && imgToken == null) parsedArt.optionAudioKey else "ext_opt_${id.lowercase()}"
                    val key = item.optString("audioKey").ifBlank { defaultKey }
                    add(VehicleCardOption(id = id, art = art, label = label, spokenName = spoken, audioKey = key, imageToken = imgToken))
                }
            }
        }
    }

    private fun parseHex(hex: String): Color = runCatching {
        Color(AndroidColor.parseColor(hex))
    }.getOrDefault(Color(0xFFEF5B5B))
}
