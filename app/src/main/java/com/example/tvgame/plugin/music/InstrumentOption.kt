package com.example.tvgame.plugin.music

import com.example.tvgame.i18n.LocalizedText

data class InstrumentOption(
    val type: InstrumentType,
    val name: LocalizedText,
    val audioKey: String? = null
)
