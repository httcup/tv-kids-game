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
    fun fit_showsCheck() {
        val s = formatAgeBadgeWithHint(4, 3..5, AppLanguage.ZH)
        assertTrue(s.startsWith("✓"))
    }

    @Test
    fun tooYoung_showsHint() {
        assertEquals(AgeFitKind.TOO_YOUNG, ageFitKind(2, 4..6))
        val s = formatAgeBadgeWithHint(2, 4..6, AppLanguage.ZH)
        assertTrue(s.contains("偏小"))
    }

    @Test
    fun tooOld_showsHint() {
        assertEquals(AgeFitKind.TOO_OLD, ageFitKind(6, 2..4))
        val s = formatAgeBadgeWithHint(6, 2..4, AppLanguage.ZH)
        assertTrue(s.contains("偏易"))
    }
}
