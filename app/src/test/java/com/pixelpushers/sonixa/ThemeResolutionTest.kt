package com.pixelpushers.sonixa

import com.pixelpushers.sonixa.data.preferences.AppTheme
import com.pixelpushers.sonixa.ui.theme.resolveIsDark
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ThemeResolutionTest {

    @Test
    fun testLightAppThemeResolvesToLight() {
        assertFalse(resolveIsDark(AppTheme.LIGHT, isSystemDark = true, isNightTime = true))
        assertFalse(resolveIsDark(AppTheme.LIGHT, isSystemDark = false, isNightTime = false))
    }

    @Test
    fun testDarkAndBlackAppThemeResolvesToDark() {
        assertTrue(resolveIsDark(AppTheme.DARK, isSystemDark = false, isNightTime = false))
        assertTrue(resolveIsDark(AppTheme.BLACK, isSystemDark = false, isNightTime = false))
    }

    @Test
    fun testSystemAppThemeRespectsSystemSetting() {
        assertTrue(resolveIsDark(AppTheme.SYSTEM, isSystemDark = true, isNightTime = false))
        assertFalse(resolveIsDark(AppTheme.SYSTEM, isSystemDark = false, isNightTime = true))
    }

    @Test
    fun testDayNightAutoThemeRespectsTime() {
        // Night time (isNightTime = true) should resolve to dark
        assertTrue(resolveIsDark(AppTheme.DAY_NIGHT_AUTO, isSystemDark = false, isNightTime = true))
        // Day time (isNightTime = false) should resolve to light
        assertFalse(resolveIsDark(AppTheme.DAY_NIGHT_AUTO, isSystemDark = true, isNightTime = false))
    }
}
