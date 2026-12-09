package com.example.tvgame.ui.theme

import android.content.res.Configuration
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DeviceFormFactorTest {

    @Test
    fun classify_identifiesTelevisionPhonesAndTabletsAccurately() {
        val tvByUiMode = DeviceFormFactor.classify(
            uiModeType = Configuration.UI_MODE_TYPE_TELEVISION,
            hasLeanback = false,
            hasTouchscreen = false,
            smallestScreenWidthDp = 540
        )
        assertEquals(DeviceKind.TV, tvByUiMode.kind)
        assertTrue(tvByUiMode.isTv)
        assertFalse(tvByUiMode.isTouchDevice)

        // 部分外贸安卓盒子未设 TELEVISION uiMode，但无触屏或带 leanback
        val tvBoxNoTouch = DeviceFormFactor.classify(
            uiModeType = Configuration.UI_MODE_TYPE_NORMAL,
            hasLeanback = false,
            hasTouchscreen = false,
            smallestScreenWidthDp = 720
        )
        assertEquals(DeviceKind.TV, tvBoxNoTouch.kind)

        val phone = DeviceFormFactor.classify(
            uiModeType = Configuration.UI_MODE_TYPE_NORMAL,
            hasLeanback = false,
            hasTouchscreen = true,
            smallestScreenWidthDp = 393
        )
        assertEquals(DeviceKind.PHONE, phone.kind)
        assertTrue(phone.isPhone)
        assertTrue(phone.isTouchDevice)

        val tablet = DeviceFormFactor.classify(
            uiModeType = Configuration.UI_MODE_TYPE_NORMAL,
            hasLeanback = false,
            hasTouchscreen = true,
            smallestScreenWidthDp = 800
        )
        assertEquals(DeviceKind.TABLET, tablet.kind)
        assertTrue(tablet.isTablet)
        assertTrue(tablet.isTouchDevice)
    }

    @Test
    fun computeViewportDensity_preservesExactTv960x540Canvas() {
        val density1080p = DeviceFormFactor.computeViewportDensity(
            safeWidthPx = 1920f,
            safeHeightPx = 1080f,
            fallbackDensity = 2.0f,
            isTouchDevice = false
        )
        assertEquals(2.0f, density1080p, 0.001f)

        val density4k = DeviceFormFactor.computeViewportDensity(
            safeWidthPx = 3840f,
            safeHeightPx = 2160f,
            fallbackDensity = 4.0f,
            isTouchDevice = false
        )
        assertEquals(4.0f, density4k, 0.001f)
    }

    @Test
    fun computeViewportDensity_fitsModernCutoutPhonesAndTabletsWithoutOverflow() {
        // 2400x1080 全面屏手机（扣除左侧 96px 挖孔安全区后为 2304x1080）
        val phoneDensity = DeviceFormFactor.computeViewportDensity(
            safeWidthPx = 2304f,
            safeHeightPx = 1080f,
            fallbackDensity = 3.0f,
            isTouchDevice = true
        )
        val virtualPhoneW = 2304f / phoneDensity
        val virtualPhoneH = 1080f / phoneDensity
        // 扣除触屏 24dp×2 / 14dp×2 外边距后，内胆必须 ≥ 864×488dp 绘本舞台基准
        assertTrue("Phone virtual width $virtualPhoneW too narrow", virtualPhoneW - 48f >= 863.9f)
        assertTrue("Phone virtual height $virtualPhoneH too short", virtualPhoneH - 28f >= 487.9f)

        // 1920x1080 @ 3.0x 紧凑 16:9 手机（原生仅 640x360dp）
        val compactPhoneDensity = DeviceFormFactor.computeViewportDensity(
            safeWidthPx = 1920f,
            safeHeightPx = 1080f,
            fallbackDensity = 3.0f,
            isTouchDevice = true
        )
        assertTrue(1920f / compactPhoneDensity - 48f >= 863.9f)
        assertTrue(1080f / compactPhoneDensity - 28f >= 487.9f)

        // 2560x1600 (16:10) Android 平板与 2048x1536 (4:3) 平板
        val tablet16x10Density = DeviceFormFactor.computeViewportDensity(
            safeWidthPx = 2560f,
            safeHeightPx = 1600f,
            fallbackDensity = 2.0f,
            isTouchDevice = true
        )
        assertTrue(2560f / tablet16x10Density - 48f >= 863.9f)
        assertTrue(1600f / tablet16x10Density - 28f >= 487.9f)

        val tablet4x3Density = DeviceFormFactor.computeViewportDensity(
            safeWidthPx = 2048f,
            safeHeightPx = 1536f,
            fallbackDensity = 2.0f,
            isTouchDevice = true
        )
        assertTrue(2048f / tablet4x3Density - 48f >= 863.9f)
        assertTrue(1536f / tablet4x3Density - 28f >= 487.9f)
    }
}
