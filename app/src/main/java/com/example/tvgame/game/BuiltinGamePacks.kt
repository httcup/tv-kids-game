package com.example.tvgame.game

import androidx.compose.ui.graphics.Color
import com.example.tvgame.audio.VoiceCue
import com.example.tvgame.i18n.LocalizedText
import com.example.tvgame.plugin.music.InstrumentOption
import com.example.tvgame.plugin.music.InstrumentType
import com.example.tvgame.game.BearSize
import com.example.tvgame.game.ColorMixRound
import com.example.tvgame.game.NumberCompareRound
import com.example.tvgame.game.NumberCountChapter
import com.example.tvgame.game.NumberQuestion
import com.example.tvgame.game.PaintChoice
import com.example.tvgame.game.SortRound

internal fun defaultNumberChapters(): List<NumberCountChapter> = listOf(
    NumberCountChapter(
        LocalizedText("第一章 数一数 1~3", "Ch.1 Count 1–3", "1章 1〜3", "1장 1~3", "Cap.1 1–3", "Ch.1 1–3"),
        listOf(
            NumberQuestion(1, 2, listOf(1, 2, 3)),
            NumberQuestion(2, 3, listOf(2, 3, 4)),
            NumberQuestion(3, 4, listOf(3, 4, 5))
        )
    ),
    NumberCountChapter(
        LocalizedText("第二章 数一数 4~5", "Ch.2 Count 4–5", "2章", "2장", "Cap.2", "Ch.2"),
        listOf(
            NumberQuestion(4, 5, listOf(3, 4, 5)),
            NumberQuestion(5, 1, listOf(1, 2, 3)),
            NumberQuestion(6, 5, listOf(4, 5, 6))
        )
    ),
    NumberCountChapter(
        LocalizedText("第三章 巩固", "Ch.3 Practice", "3章", "3장", "Cap.3", "Ch.3"),
        listOf(
            NumberQuestion(7, 3, listOf(2, 3, 4)),
            NumberQuestion(8, 4, listOf(3, 4, 5)),
            NumberQuestion(9, 2, listOf(1, 2, 3)),
            NumberQuestion(10, 5, listOf(4, 5, 6))
        )
    )
)

internal fun defaultCompareRounds(): List<NumberCompareRound> = listOf(
    NumberCompareRound(1, 3, 1),
    NumberCompareRound(2, 2, 4),
    NumberCompareRound(3, 5, 3),
    NumberCompareRound(4, 2, 2),
    NumberCompareRound(5, 4, 4),
    NumberCompareRound(6, 1, 3),
    NumberCompareRound(7, 5, 2),
    NumberCompareRound(8, 3, 3)
)

internal fun defaultLogicRounds(): List<SortRound> = listOf(
    SortRound(1, Color(0xFFC68B59), Color(0xFFFFF1E0), listOf(BearSize.SMALL, BearSize.LARGE, BearSize.MEDIUM)),
    SortRound(2, Color(0xFF8C6FD1), Color(0xFFF0E9FF), listOf(BearSize.MEDIUM, BearSize.SMALL, BearSize.LARGE)),
    SortRound(3, Color(0xFF3CAED8), Color(0xFFE3F6FC), listOf(BearSize.LARGE, BearSize.SMALL, BearSize.MEDIUM)),
    SortRound(4, Color(0xFFE07070), Color(0xFFFFECEC), listOf(BearSize.MEDIUM, BearSize.LARGE, BearSize.SMALL)),
    SortRound(5, Color(0xFF6AB04C), Color(0xFFE8F8E0), listOf(BearSize.LARGE, BearSize.MEDIUM, BearSize.SMALL)),
    SortRound(6, Color(0xFFFFB347), Color(0xFFFFF3E0), listOf(BearSize.SMALL, BearSize.MEDIUM, BearSize.LARGE))
)

internal fun defaultLogicChapters(): List<LocalizedText> = listOf(
    LocalizedText("第一章 入门", "Ch.1 Basics", "1章", "1장", "Cap.1", "Ch.1"),
    LocalizedText("第二章 加难", "Ch.2 Harder", "2章", "2장", "Cap.2", "Ch.2"),
    LocalizedText("第三章 巩固", "Ch.3 Practice", "3章", "3장", "Cap.3", "Ch.3")
)

internal data class PaintDef(val id: String, val zh: String, val en: String, val colorHex: String, val color: Color)

internal fun defaultPaints(): Map<String, PaintDef> = mapOf(
    "orange" to PaintDef("orange", "橙色", "Orange", "#FF8C42", Color(0xFFFF8C42)),
    "green" to PaintDef("green", "绿色", "Green", "#6AB04C", Color(0xFF6AB04C)),
    "purple" to PaintDef("purple", "紫色", "Purple", "#8C6FD1", Color(0xFF8C6FD1))
)

internal fun defaultColorMixRounds(): List<ColorMixRound> {
    val paints = defaultPaints()
    fun p(id: String) = paints.getValue(id).let { PaintChoice(it.id, it.zh, it.en, it.color) }
    return listOf(
        ColorMixRound(1, "红色", "Red", Color(0xFFEF5B5B), "黄色", "Yellow", Color(0xFFF6C65B), "orange", Color(0xFFFF8C42), VoiceCue.MIX_RED_YELLOW, listOf(p("orange"), p("green"), p("purple"))),
        ColorMixRound(2, "蓝色", "Blue", Color(0xFF3CAED8), "黄色", "Yellow", Color(0xFFF6C65B), "green", Color(0xFF6AB04C), VoiceCue.MIX_BLUE_YELLOW, listOf(p("purple"), p("green"), p("orange"))),
        ColorMixRound(3, "红色", "Red", Color(0xFFEF5B5B), "蓝色", "Blue", Color(0xFF3CAED8), "purple", Color(0xFF8C6FD1), VoiceCue.MIX_RED_BLUE, listOf(p("green"), p("orange"), p("purple"))),
        ColorMixRound(4, "红色", "Red", Color(0xFFEF5B5B), "黄色", "Yellow", Color(0xFFF6C65B), "orange", Color(0xFFFF8C42), VoiceCue.MIX_RED_YELLOW, listOf(p("purple"), p("orange"), p("green"))),
        ColorMixRound(5, "蓝色", "Blue", Color(0xFF3CAED8), "黄色", "Yellow", Color(0xFFF6C65B), "green", Color(0xFF6AB04C), VoiceCue.MIX_BLUE_YELLOW, listOf(p("orange"), p("green"), p("purple"))),
        ColorMixRound(6, "红色", "Red", Color(0xFFEF5B5B), "蓝色", "Blue", Color(0xFF3CAED8), "purple", Color(0xFF8C6FD1), VoiceCue.MIX_RED_BLUE, listOf(p("green"), p("purple"), p("orange")))
    )
}

internal fun defaultInstrumentName(type: InstrumentType): LocalizedText = when (type) {
    InstrumentType.DRUM -> LocalizedText("小鼓", "Drum", "たいこ", "북", "Tambor", "Tambour")
    InstrumentType.PIANO -> LocalizedText("小钢琴", "Piano", "ピアノ", "피아노", "Piano", "Piano")
    InstrumentType.BELL -> LocalizedText("小摇铃", "Bell", "すず", "딸랑이", "Campana", "Clochette")
}

internal fun defaultMusicCatalog(): List<InstrumentOption> = listOf(
    InstrumentType.DRUM,
    InstrumentType.PIANO,
    InstrumentType.BELL,
    InstrumentType.PIANO,
    InstrumentType.BELL,
    InstrumentType.DRUM
).map { InstrumentOption(it, defaultInstrumentName(it)) }
