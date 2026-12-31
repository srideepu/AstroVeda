package com.astroveda.app.astrology.vedic

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SiderealLongitudeConverterTest {

    @Test
    fun convertsTropicalLongitudeToSidereal() {
        val jd = 2451545.0
        val tropical = 100.0

        val result =
            SiderealLongitudeConverter.convert(
                tropicalLongitudeDegrees = tropical,
                julianDayTt = jd
            )

        assertEquals(tropical, result.tropicalLongitudeDegrees, 0.000001)

        assertEquals(
            tropical - result.ayanamsaDegrees,
            result.siderealLongitudeDegrees,
            0.000001
        )
    }

    @Test
    fun siderealLongitudeIsNormalized() {
        val result =
            SiderealLongitudeConverter.convert(
                tropicalLongitudeDegrees = 5.0,
                julianDayTt = 2451545.0
            )

        assertTrue(result.siderealLongitudeDegrees >= 0.0)
        assertTrue(result.siderealLongitudeDegrees < 360.0)
    }

    @Test
    fun tropicalLongitudeWrapsAround() {
        val result =
            SiderealLongitudeConverter.convert(
                tropicalLongitudeDegrees = 370.0,
                julianDayTt = 2451545.0
            )

        assertEquals(
            10.0,
            result.tropicalLongitudeDegrees,
            0.000001
        )
    }

    @Test
    fun nutationIsIncludedInAyanamsa() {
        val jd = 2451545.0

        val nutation =
            NutationCalculator.calculate(jd)

        val meanAyanamsa =
            LahiriAyanamsa.calculateMeanAyanamsaDegrees(jd)

        val result =
            SiderealLongitudeConverter.convert(
                tropicalLongitudeDegrees = 100.0,
                julianDayTt = jd
            )

        assertEquals(
            meanAyanamsa + nutation.longitudeArcSeconds / 3600.0,
            result.ayanamsaDegrees,
            0.000001
        )
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsInvalidTropicalLongitude() {
        SiderealLongitudeConverter.convert(
            tropicalLongitudeDegrees = Double.NaN,
            julianDayTt = 2451545.0
        )
    }
}
