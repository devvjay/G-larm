package com.g_larm

import com.g_larm.data.preferences.DistanceUnit
import com.g_larm.location.DistanceCalculator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DistanceCalculatorTest {

    @Test
    fun calculateDistanceMeters_betweenSanFranciscoAndOakland_isAccurate() {
        // SF: 37.7749, -122.4194
        // Oakland: 37.8044, -122.2712
        // Approximate distance ~13.5 km (13500 meters)
        val distance = DistanceCalculator.calculateDistanceMeters(
            37.7749, -122.4194,
            37.8044, -122.2712
        )

        assertTrue("Distance should be around 13-14km", distance in 13000.0f..14000.0f)
    }

    @Test
    fun calculateDistanceMeters_sameLocation_returnsZero() {
        val distance = DistanceCalculator.calculateDistanceMeters(
            37.7749, -122.4194,
            37.7749, -122.4194
        )
        assertEquals(0.0f, distance, 0.1f)
    }

    @Test
    fun validateCoordinates_validBounds_returnsTrue() {
        assertTrue(DistanceCalculator.validateCoordinates(37.7749, -122.4194))
        assertTrue(DistanceCalculator.validateCoordinates(90.0, 180.0))
        assertTrue(DistanceCalculator.validateCoordinates(-90.0, -180.0))
    }

    @Test
    fun validateCoordinates_invalidBounds_returnsFalse() {
        assertFalse(DistanceCalculator.validateCoordinates(91.0, 0.0))
        assertFalse(DistanceCalculator.validateCoordinates(-91.0, 0.0))
        assertFalse(DistanceCalculator.validateCoordinates(0.0, 181.0))
        assertFalse(DistanceCalculator.validateCoordinates(0.0, -181.0))
        assertFalse(DistanceCalculator.validateCoordinates(null, -122.4194))
    }

    @Test
    fun formatDistance_convertsKilometersAndMilesCorrectly() {
        val kmFormatted = DistanceCalculator.formatDistance(5000.0f, DistanceUnit.KILOMETERS)
        assertEquals("5.0 km", kmFormatted)

        val metersFormatted = DistanceCalculator.formatDistance(450.0f, DistanceUnit.KILOMETERS)
        assertEquals("450 m", metersFormatted)

        val milesFormatted = DistanceCalculator.formatDistance(5000.0f, DistanceUnit.MILES)
        assertEquals("3.1 mi", milesFormatted)
    }
}
