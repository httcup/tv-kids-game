package com.example.tvgame.game

import com.example.tvgame.i18n.AppLanguage
import com.example.tvgame.plugin.AgeFitKind
import com.example.tvgame.plugin.ageFitKind
import com.example.tvgame.plugin.formatAgeBadgeWithHint
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28])
class AgeFitHintTest {
    @Test
    fun fit_showsModerate() {
        val s = formatAgeBadgeWithHint(4, 3..5, AppLanguage.ZH)
        assertTrue(s.contains("适中"))
    }

    @Test
    fun tooYoung_showsHarder() {
        assertEquals(AgeFitKind.TOO_YOUNG, ageFitKind(2, 4..6))
        val s = formatAgeBadgeWithHint(2, 4..6, AppLanguage.ZH)
        assertTrue(s.contains("偏难"))
    }

    @Test
    fun tooOld_showsEasier() {
        assertEquals(AgeFitKind.TOO_OLD, ageFitKind(6, 2..4))
        val s = formatAgeBadgeWithHint(6, 2..4, AppLanguage.ZH)
        assertTrue(s.contains("偏易"))
    }
}
