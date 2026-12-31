
package com.astroveda.app.astrology.vedic

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BhavaCalculatorTest {

    private fun graha(
        name: String,
        rashiNumber: Int
    ): GrahaPosition {
        val longitude = (rashiNumber - 1) * 30.0

        return GrahaPosition(
            name = name,
            siderealLongitude = longitude,
            rashi = RashiCalculator.calculate(longitude),
            nakshatra = NakshatraCalculator.calculate(longitude)
        )
    }

    @Test
    fun createsAllTwelveHouses() {
        val result = BhavaCalculator.calculate(
            ascendantRashiNumber = 1,
            grahas = emptyList()
        )

        assertEquals(12, result.houses.size)
    }

    @Test
    fun ascendantRashiBecomesFirstHouse() {
        val result = BhavaCalculator.calculate(
            ascendantRashiNumber = 1,
            grahas = emptyList()
        )

        assertEquals(1, result.houses.first().houseNumber)
        assertEquals(1, result.houses.first().rashiNumber)
        assertEquals("Mesha", result.houses.first().rashiName)
    }

    @Test
    fun signsFollowCorrectOrder() {
        val result = BhavaCalculator.calculate(
            ascendantRashiNumber = 1,
            grahas = emptyList()
        )

        assertEquals(
            (1..12).toList(),
            result.houses.map { it.rashiNumber }
        )
    }

    @Test
    fun housesWrapAroundAfterMeena() {
        val result = BhavaCalculator.calculate(
            ascendantRashiNumber = 10,
            grahas = emptyList()
        )

        assertEquals(10, result.houses[0].rashiNumber)
        assertEquals(11, result.houses[1].rashiNumber)
        assertEquals(12, result.houses[2].rashiNumber)
        assertEquals(1, result.houses[3].rashiNumber)
        assertEquals(9, result.houses[11].rashiNumber)
    }

    @Test
    fun assignsGrahasToCorrectHouses() {
        val grahas = listOf(
            graha("Sun", 1),
            graha("Moon", 2),
            graha("Mars", 3),
            graha("Jupiter", 1)
        )

        val result = BhavaCalculator.calculate(
            ascendantRashiNumber = 1,
            grahas = grahas
        )

        assertEquals(
            listOf("Sun", "Jupiter"),
            result.houses[0].grahas
        )

        assertEquals(
            listOf("Moon"),
            result.houses[1].grahas
        )

        assertEquals(
            listOf("Mars"),
            result.houses[2].grahas
        )
    }

    @Test
    fun assignsGrahasCorrectlyWhenAscendantIsNotMesha() {
        val grahas = listOf(
            graha("Sun", 10),
            graha("Moon", 1)
        )

        val result = BhavaCalculator.calculate(
            ascendantRashiNumber = 10,
            grahas = grahas
        )

        assertEquals(listOf("Sun"), result.houses[0].grahas)
        assertEquals(listOf("Moon"), result.houses[3].grahas)
    }

    @Test
    fun allHouseNumbersAreValid() {
        val result = BhavaCalculator.calculate(
            ascendantRashiNumber = 5,
            grahas = emptyList()
        )

        result.houses.forEach {
            assertTrue(it.houseNumber in 1..12)
            assertTrue(it.rashiNumber in 1..12)
        }
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsInvalidAscendantRashi() {
        BhavaCalculator.calculate(
            ascendantRashiNumber = 13,
            grahas = emptyList()
        )
    }
}
