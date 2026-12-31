package com.astroveda.app.astrology.vedic

import org.junit.Assert.assertEquals
import org.junit.Test

class LahiriAyanamsaTest {

    @Test
    fun j2000MatchesReferenceValue() {
        val result =
            LahiriAyanamsa.calculateMeanAyanamsaDegrees(2451545.0)

        assertEquals(23.8570916667, result, 0.0000001)
    }

    @Test
    fun ayanamsaIncreasesWithTime() {
        val year2000 =
            LahiriAyanamsa.calculateMeanAyanamsaDegrees(2451545.0)

        val year2050 =
            LahiriAyanamsa.calculateMeanAyanamsaDegrees(2469807.5)

        assertEquals(true, year2050 > year2000)
    }

    @Test
    fun trueAyanamsaIncludesNutation() {
        val mean =
            LahiriAyanamsa.calculateMeanAyanamsaDegrees(2451545.0)

        val trueValue =
            LahiriAyanamsa.calculateTrueAyanamsaDegrees(
                julianDayTt = 2451545.0,
                nutationLongitudeArcSeconds = 10.0
            )

        assertEquals(
            mean + 10.0 / 3600.0,
            trueValue,
            0.0000001
        )
    }

    @Test
    fun tropicalLongitudeConvertsToSidereal() {
        val result =
            LahiriAyanamsa.tropicalToSidereal(
                tropicalLongitude = 100.0,
                ayanamsaDegrees = 24.0
            )

        assertEquals(76.0, result, 0.000001)
    }

    @Test
    fun conversionWrapsAroundZero() {
        val result =
            LahiriAyanamsa.tropicalToSidereal(
                tropicalLongitude = 10.0,
                ayanamsaDegrees = 24.0
            )

        assertEquals(346.0, result, 0.000001)
    }
}
