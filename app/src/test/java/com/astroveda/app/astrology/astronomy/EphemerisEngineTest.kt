
package com.astroveda.app.astrology.astronomy

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class EphemerisEngineTest {

    @Test
    fun calculatesAllTenCelestialBodies() {

        // Fixed test date: 1 January 2000, 12:00 UTC
        val positions = EphemerisEngine.calculateAll(
            946728000000L
        )

        assertEquals(10, positions.size)
    }

    @Test
    fun allPlanetaryLongitudesAreValid() {

        val positions = EphemerisEngine.calculateAll(
            946728000000L
        )

        positions.forEach { position ->

            assertTrue(
                "${position.name} longitude is invalid",
                position.tropicalLongitude >= 0.0 &&
                    position.tropicalLongitude < 360.0
            )

            assertTrue(
                "${position.name} latitude is invalid",
                position.eclipticLatitude.isFinite()
            )
        }
    }

    @Test
    fun sunAndMoonAreIncluded() {

        val positions = EphemerisEngine.calculateAll(
            946728000000L
        )

        val names = positions.map { it.name }

        assertTrue(names.contains("Sun"))
        assertTrue(names.contains("Moon"))
        assertTrue(names.contains("Jupiter"))
        assertTrue(names.contains("Saturn"))
    }
}
