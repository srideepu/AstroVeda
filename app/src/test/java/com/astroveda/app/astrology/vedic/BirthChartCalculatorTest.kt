
package com.astroveda.app.astrology.vedic

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BirthChartCalculatorTest {

    @Test
    fun calculatesAllNineTraditionalGrahas() {
        val result =
            BirthChartCalculator.calculate(946684800000L)

        val expectedNames = listOf(
            "Sun",
            "Moon",
            "Mars",
            "Mercury",
            "Jupiter",
            "Venus",
            "Saturn",
            "Rahu",
            "Ketu"
        )

        assertEquals(expectedNames, result.grahas.map { it.name })
        assertEquals(9, result.grahas.size)
    }

    @Test
    fun allGrahaLongitudesAreValid() {
        val result =
            BirthChartCalculator.calculate(946684800000L)

        result.grahas.forEach { graha ->
            assertTrue(
                "${graha.name} longitude is invalid: ${graha.siderealLongitude}",
                graha.siderealLongitude >= 0.0 &&
                    graha.siderealLongitude < 360.0
            )
        }
    }

    @Test
    fun allGrahasHaveValidRashiAndNakshatra() {
        val result =
            BirthChartCalculator.calculate(946684800000L)

        result.grahas.forEach { graha ->
            assertTrue(graha.rashi.number in 1..12)
            assertTrue(graha.nakshatra.number in 1..27)
            assertTrue(graha.nakshatra.pada in 1..4)
        }
    }

    @Test
    fun rahuAndKetuAreOpposite() {
        val result =
            BirthChartCalculator.calculate(946684800000L)

        val rahu = result.grahas.first { it.name == "Rahu" }
        val ketu = result.grahas.first { it.name == "Ketu" }

        val difference = (
            (ketu.siderealLongitude - rahu.siderealLongitude + 360.0) % 360.0
        )

        assertEquals(180.0, difference, 0.000001)
    }

    @Test
    fun preservesBirthInstant() {
        val birthTime = 946684800000L

        val result = BirthChartCalculator.calculate(birthTime)

        assertEquals(birthTime, result.birthUtcMillis)
    }

    @Test
    fun calculatesChartFromBirthDetails() {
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

        val result = BirthChartCalculator.calculate(birth)

        assertEquals(946684800000L, result.birthUtcMillis)
        assertEquals(9, result.grahas.size)
    }
}
