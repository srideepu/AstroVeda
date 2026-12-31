
package com.astroveda.app.astrology.vedic

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AscendantCalculatorTest {

    private val birthTime = 946684800000L

    @Test
    fun calculatesValidAscendant() {
        val result = AscendantCalculator.calculate(
            birthTime,
            12.2958,
            76.6394
        )

        assertTrue(result.tropicalLongitude >= 0.0)
        assertTrue(result.tropicalLongitude < 360.0)

        assertTrue(result.siderealLongitude >= 0.0)
        assertTrue(result.siderealLongitude < 360.0)
    }

    @Test
    fun calculatesValidRashiAndNakshatra() {
        val result = AscendantCalculator.calculate(
            birthTime,
            12.2958,
            76.6394
        )

        assertTrue(result.rashi.number in 1..12)
        assertTrue(result.nakshatra.number in 1..27)
        assertTrue(result.nakshatra.pada in 1..4)
    }

    @Test
    fun longitudeAffectsAscendant() {
        val mysuru = AscendantCalculator.calculate(
            birthTime,
            12.2958,
            76.6394
        )

        val differentLongitude = AscendantCalculator.calculate(
            birthTime,
            12.2958,
            90.0
        )

        assertNotEquals(
            mysuru.siderealLongitude,
            differentLongitude.siderealLongitude,
            0.001
        )
    }

    @Test
    fun latitudeAffectsAscendant() {
        val first = AscendantCalculator.calculate(
            birthTime,
            12.0,
            76.0
        )

        val second = AscendantCalculator.calculate(
            birthTime,
            40.0,
            76.0
        )

        assertNotEquals(
            first.siderealLongitude,
            second.siderealLongitude,
            0.001
        )
    }

    @Test
    fun birthDetailsAreSupported() {
        val birth = BirthDetails(
            name = "Test",
            birthDay = 1,
            birthMonth = 1,
            birthYear = 2000,
            birthHour = 5,
            birthMinute = 30,
            placeName = "Mysuru",
            latitude = 12.2958,
            longitude = 76.6394,
            timeZoneId = "Asia/Kolkata"
        )

        val result = AscendantCalculator.calculate(birth)

        assertTrue(result.siderealLongitude.isFinite())
        assertTrue(result.rashi.number in 1..12)
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsInvalidLatitude() {
        AscendantCalculator.calculate(
            birthTime,
            100.0,
            76.0
        )
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsInvalidLongitude() {
        AscendantCalculator.calculate(
            birthTime,
            12.0,
            200.0
        )
    }
}
