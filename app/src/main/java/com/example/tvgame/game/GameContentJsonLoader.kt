package com.example.tvgame.game

import android.content.Context
import android.graphics.Color as AndroidColor
import androidx.compose.ui.graphics.Color
import com.example.tvgame.audio.VoiceCue
import com.example.tvgame.i18n.LocalizedText
import com.example.tvgame.plugin.music.InstrumentOption
import com.example.tvgame.plugin.music.InstrumentType
import org.json.JSONObject

/**
 * 数字 / 逻辑 / 混色 / 听音题库：外置 content/ 优先，否则 assets 内置 manifest。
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

    fun loadLogicSort(context: Context, manifest: String = GameContentIds.LOGIC_BEAR_SORT): Pair<List<SortRound>, List<LocalizedText>> {
        return runCatching {
            val root = JSONObject(ExternalContentStorage.readText(context, manifest))
            val titles = root.optJSONArray("chapterTitles")?.let { arr ->
                buildList {
                    for (i in 0 until arr.length()) {
                        add(ColorMatchJsonLoader.parseLocalizedText(arr.getJSONObject(i)))
                    }
                }
            }.orEmpty()
            val roundsArr = root.getJSONArray("rounds")
            val rounds = buildList {
                for (i in 0 until roundsArr.length()) {
                    val r = roundsArr.getJSONObject(i)
                    val order = r.getJSONArray("initialOrder")
                    add(
                        SortRound(
                            id = r.optInt("id", i + 1),
                            bodyColor = parseHex(r.optString("bodyColor", "#C68B59")),
                            bellyColor = parseHex(r.optString("bellyColor", "#FFF1E0")),
                            initialOrder = buildList {
                                for (k in 0 until order.length()) {
                                    add(BearSize.valueOf(order.getString(k).uppercase()))
                                }
                            }
                        )
                    )
                }
            }
            rounds to titles
        }.getOrNull()?.takeIf { it.first.isNotEmpty() } ?: (defaultLogicRounds() to defaultLogicChapters())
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

    private fun parseHex(hex: String): Color = runCatching {
        Color(AndroidColor.parseColor(hex))
    }.getOrDefault(Color(0xFFEF5B5B))
}
