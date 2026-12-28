package com.g_larm

import com.g_larm.data.preferences.AppThemeMode
import com.g_larm.data.preferences.DistanceUnit
import com.g_larm.data.preferences.UserPreferences
import org.junit.Assert.assertEquals
import org.junit.Test

class UserPreferencesTest {

    @Test
    fun defaultUserPreferences_hasExpectedValues() {
        val prefs = UserPreferences()
        assertEquals(AppThemeMode.SYSTEM, prefs.themeMode)
        assertEquals(DistanceUnit.KILOMETERS, prefs.distanceUnit)
        assertEquals(1.0, prefs.defaultAlertRadiusKm, 0.001)
        assertEquals(true, prefs.isSoundEnabled)
        assertEquals(true, prefs.isVibrationEnabled)
    }

    @Test
    fun distanceUnit_symbolsAreCorrect() {
        assertEquals("km", DistanceUnit.KILOMETERS.symbol)
        assertEquals("mi", DistanceUnit.MILES.symbol)
    }
}
