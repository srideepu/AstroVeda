
package com.astroveda.app.astrology.vedic

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class JanmaProfileCalculatorTest {

    @Test
    fun calculatesAshwiniAndMeshaAtZeroDegrees() {
        val result =
            JanmaProfileCalculator.calculateFromSiderealMoonLongitude(
                birthUtcMillis = 946684800000L,
                siderealMoonLongitude = 0.0
            )

        assertEquals("Mesha", result.rashi.name)
        assertEquals("Ashwini", result.nakshatra.name)
        assertEquals(1, result.nakshatra.pada)
        assertEquals(0.0, result.moonSiderealLongitude, 0.000001)
    }

    @Test
    fun calculatesCorrectRashiAndNakshatraAtKnownLongitude() {
        val result =
            JanmaProfileCalculator.calculateFromSiderealMoonLongitude(
                birthUtcMillis = 946684800000L,
                siderealMoonLongitude = 45.0
            )

        assertEquals("Vrishabha", result.rashi.name)
        assertEquals("Rohini", result.nakshatra.name)
        assertEquals(2, result.nakshatra.pada)
    }

    @Test
    fun normalizesLongitudeAbove360Degrees() {
        val result =
            JanmaProfileCalculator.calculateFromSiderealMoonLongitude(
                birthUtcMillis = 946684800000L,
                siderealMoonLongitude = 370.0
            )

        assertEquals(10.0, result.moonSiderealLongitude, 0.000001)
        assertEquals("Mesha", result.rashi.name)
    }

    @Test
    fun preservesBirthInstant() {
        val birthTime = 946684800000L

        val result =
            JanmaProfileCalculator.calculateFromSiderealMoonLongitude(
                birthUtcMillis = birthTime,
                siderealMoonLongitude = 100.0
            )

        assertEquals(birthTime, result.birthUtcMillis)
    }

    @Test
    fun actualEphemerisReturnsValidJanmaProfile() {
        val birthTime = 946684800000L

        val result = JanmaProfileCalculator.calculate(birthTime)

        assertTrue(result.moonSiderealLongitude >= 0.0)
        assertTrue(result.moonSiderealLongitude < 360.0)
        assertTrue(result.rashi.number in 1..12)
        assertTrue(result.nakshatra.number in 1..27)
        assertTrue(result.nakshatra.pada in 1..4)
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsInvalidMoonLongitude() {
        JanmaProfileCalculator.calculateFromSiderealMoonLongitude(
            birthUtcMillis = 0L,
            siderealMoonLongitude = Double.NaN
        )
    }
}
