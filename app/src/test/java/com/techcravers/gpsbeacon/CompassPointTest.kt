package com.techcravers.gpsbeacon

import org.junit.Assert.assertEquals
import org.junit.Test

class CompassPointTest {
    @Test
    fun exactBearings() {
        val expected = listOf("N", "NE", "E", "SE", "S", "SW", "W", "NW")
        assertEquals(expected, (0..7).map { compassPoint(it * 45.0) })
    }

    @Test
    fun roundsToTheNearestPoint() {
        assertEquals("NE", compassPoint(44.0))
        assertEquals("N", compassPoint(22.4))
        assertEquals("NE", compassPoint(22.6))
        assertEquals("N", compassPoint(350.0))
    }

    @Test
    fun negativeBearings() {
        assertEquals("W", compassPoint(-90.0))
        assertEquals("N", compassPoint(-10.0))
        assertEquals("S", compassPoint(-180.0))
    }
}
