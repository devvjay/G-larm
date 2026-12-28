package com.g_larm

import com.g_larm.location.LocationPolicy
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LocationPolicyTest {

    @Test
    fun determineStrategy_above10Km_returnsFarStrategy() {
        val strategy = LocationPolicy.determineStrategy(15_000.0f) // 15 km
        assertEquals(LocationPolicy.STRATEGY_FAR, strategy)
        assertEquals(60_000L, strategy.intervalMillis)
        assertFalse(strategy.isHighAccuracy)
    }

    @Test
    fun determineStrategy_between5And10Km_returnsMediumStrategy() {
        val strategy = LocationPolicy.determineStrategy(7_500.0f) // 7.5 km
        assertEquals(LocationPolicy.STRATEGY_MEDIUM, strategy)
        assertEquals(30_000L, strategy.intervalMillis)
        assertFalse(strategy.isHighAccuracy)
    }

    @Test
    fun determineStrategy_between1And5Km_returnsNearStrategy() {
        val strategy = LocationPolicy.determineStrategy(3_000.0f) // 3 km
        assertEquals(LocationPolicy.STRATEGY_NEAR, strategy)
        assertEquals(15_000L, strategy.intervalMillis)
        assertTrue(strategy.isHighAccuracy)
    }

    @Test
    fun determineStrategy_under1Km_returnsArrivingStrategy() {
        val strategy = LocationPolicy.determineStrategy(600.0f) // 600 meters
        assertEquals(LocationPolicy.STRATEGY_ARRIVING, strategy)
        assertEquals(5_000L, strategy.intervalMillis)
        assertTrue(strategy.isHighAccuracy)
    }
}
