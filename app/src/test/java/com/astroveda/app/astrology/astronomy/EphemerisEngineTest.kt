
package com.astroveda.app.astrology.astronomy

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant

class EphemerisEngineTest {

    @Test
    fun calculatesAllExpectedPlanetPositions() {
        val utcMillis =
            Instant.parse("2024-01-01T00:00:00Z").toEpochMilli()

        val positions = EphemerisEngine.calculateAll(utcMillis)

        val expectedNames = listOf(
            "Sun",
            "Moon",
            "Mercury",
            "Venus",
            "Mars",
            "Jupiter",
            "Saturn",
            "Uranus",
            "Neptune",
            "Pluto"
        )

        assertEquals(expectedNames, positions.map { it.name })
    }

    @Test
    fun allCalculatedLongitudesAreValid() {
        val utcMillis =
            Instant.parse("2024-06-21T12:00:00Z").toEpochMilli()

        val positions = EphemerisEngine.calculateAll(utcMillis)

        assertTrue(positions.isNotEmpty())

        positions.forEach { position ->
            assertTrue(position.tropicalLongitude.isFinite())
            assertTrue(position.siderealLongitude.isFinite())
            assertTrue(position.eclipticLatitude.isFinite())

            assertTrue(position.tropicalLongitude >= 0.0)
            assertTrue(position.tropicalLongitude < 360.0)

            assertTrue(position.siderealLongitude >= 0.0)
            assertTrue(position.siderealLongitude < 360.0)
        }
    }

    @Test
    fun repeatedCalculationsProduceSameResults() {
        val utcMillis =
            Instant.parse("2025-01-01T00:00:00Z").toEpochMilli()

        val first = EphemerisEngine.calculateAll(utcMillis)
        val second = EphemerisEngine.calculateAll(utcMillis)

        assertEquals(first, second)
    }
}
