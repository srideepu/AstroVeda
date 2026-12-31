
package com.astroveda.app.astrology.vedic

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CompleteBirthProfileCalculatorTest {

    private val birthDetails = BirthDetails(
        name = "Test User",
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

    private val birthUtcMillis = 946684800000L

    @Test
    fun calculatesCompleteBirthProfile() {
        val result = CompleteBirthProfileCalculator.calculate(
            birthDetails = birthDetails,
            checkedUtcMillis = birthUtcMillis
        )

        assertEquals(birthUtcMillis, result.birthChart.birthUtcMillis)
        assertEquals(9, result.birthChart.grahas.size)
        assertEquals(12, result.bhavaChart.houses.size)
        assertEquals(9, result.vimshottariDasha.mahadashas.size)
    }

    @Test
    fun janmaProfileUsesBirthChartMoonPosition() {
        val result = CompleteBirthProfileCalculator.calculate(
            birthDetails,
            birthUtcMillis
        )

        val moon = result.birthChart.grahas.first {
            it.name == "Moon"
        }

        assertEquals(
            moon.siderealLongitude,
            result.janmaProfile.moonSiderealLongitude,
            0.0000001
        )

        assertEquals(
            moon.rashi.number,
            result.janmaProfile.rashi.number
        )

        assertEquals(
            moon.nakshatra.name,
            result.janmaProfile.nakshatra.name
        )
    }

    @Test
    fun calculatesValidAscendant() {
        val result = CompleteBirthProfileCalculator.calculate(
            birthDetails,
            birthUtcMillis
        )

        assertTrue(
            result.ascendant.siderealLongitude in 0.0..360.0
        )

        assertTrue(
            result.ascendant.rashi.number in 1..12
        )
    }

    @Test
    fun bhavaChartUsesAscendantRashi() {
        val result = CompleteBirthProfileCalculator.calculate(
            birthDetails,
            birthUtcMillis
        )

        assertEquals(
            result.ascendant.rashi.number,
            result.bhavaChart.houses.first().rashiNumber
        )
    }

    @Test
    fun dashaUsesBirthChartMoonLongitude() {
        val result = CompleteBirthProfileCalculator.calculate(
            birthDetails,
            birthUtcMillis
        )

        assertEquals(
            result.birthChart.grahas.first {
                it.name == "Moon"
            }.siderealLongitude,
            result.vimshottariDasha.moonSiderealLongitude,
            0.0000001
        )
    }

    @Test
    fun findsCurrentDashaAtBirth() {
        val result = CompleteBirthProfileCalculator.calculate(
            birthDetails,
            birthUtcMillis
        )

        assertNotNull(result.currentDasha)
    }

    @Test
    fun preservesOriginalBirthDetails() {
        val result = CompleteBirthProfileCalculator.calculate(
            birthDetails,
            birthUtcMillis
        )

        assertEquals("Mysuru", result.birthDetails.placeName)
        assertEquals("Test User", result.birthDetails.name)
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsDashaCheckDateBeforeBirth() {
        CompleteBirthProfileCalculator.calculate(
            birthDetails,
            birthUtcMillis - 1L
        )
    }
}
