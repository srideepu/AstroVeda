
package com.astroveda.app.astrology.vedic

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class VimshottariDashaCalculatorTest {

    private val birthTime = 946684800000L

    @Test
    fun ashwinNakshatraStartsWithKetu() {
        val result = VimshottariDashaCalculator.calculate(
            birthTime,
            0.0
        )

        assertEquals("Ashwini", result.nakshatra.name)
        assertEquals("Ketu", result.startingDashaLord.name)
    }

    @Test
    fun bharaniNakshatraStartsWithVenus() {
        val result = VimshottariDashaCalculator.calculate(
            birthTime,
            360.0 / 27.0
        )

        assertEquals("Bharani", result.nakshatra.name)
        assertEquals("Venus", result.startingDashaLord.name)
    }

    @Test
    fun firstMahadashaBalanceIsSevenYearsAtStartOfAshwini() {
        val result = VimshottariDashaCalculator.calculate(
            birthTime,
            0.0
        )

        assertEquals(
            7.0,
            result.firstMahadashaBalanceYears,
            0.000001
        )
    }

    @Test
    fun halfCompletedNakshatraLeavesHalfMahadashaBalance() {
        val result = VimshottariDashaCalculator.calculate(
            birthTime,
            (360.0 / 27.0) / 2.0
        )

        assertEquals("Ketu", result.startingDashaLord.name)

        assertEquals(
            3.5,
            result.firstMahadashaBalanceYears,
            0.000001
        )
    }

    @Test
    fun createsNineMahadashaPeriods() {
        val result = VimshottariDashaCalculator.calculate(
            birthTime,
            0.0
        )

        assertEquals(9, result.mahadashas.size)
    }

    @Test
    fun mahadashaSequenceFollowsVimshottariOrder() {
        val result = VimshottariDashaCalculator.calculate(
            birthTime,
            0.0
        )

        assertEquals(
            listOf(
                "Ketu",
                "Venus",
                "Sun",
                "Moon",
                "Mars",
                "Rahu",
                "Jupiter",
                "Saturn",
                "Mercury"
            ),
            result.mahadashas.map { it.lord.name }
        )
    }

    @Test
    fun firstMahadashaStartsAtBirth() {
        val result = VimshottariDashaCalculator.calculate(
            birthTime,
            0.0
        )

        assertEquals(
            birthTime,
            result.mahadashas.first().startUtcMillis
        )
    }

    @Test
    fun mahadashaPeriodsAreContinuous() {
        val result = VimshottariDashaCalculator.calculate(
            birthTime,
            45.0
        )

        for (index in 0 until result.mahadashas.lastIndex) {
            assertEquals(
                result.mahadashas[index].endUtcMillis,
                result.mahadashas[index + 1].startUtcMillis
            )
        }
    }

    @Test
    fun everyMahadashaHasAntardashas() {
        val result = VimshottariDashaCalculator.calculate(
            birthTime,
            45.0
        )

        result.mahadashas.forEach {
            assertFalse(it.antardashas.isEmpty())
        }
    }

    @Test
    fun antardashaPeriodsStayWithinMahadasha() {
        val result = VimshottariDashaCalculator.calculate(
            birthTime,
            45.0
        )

        result.mahadashas.forEach { mahadasha ->
            mahadasha.antardashas.forEach { antardasha ->
                assertTrue(
                    antardasha.startUtcMillis >=
                        mahadasha.startUtcMillis
                )

                assertTrue(
                    antardasha.endUtcMillis <=
                        mahadasha.endUtcMillis
                )

                assertTrue(
                    antardasha.endUtcMillis >
                        antardasha.startUtcMillis
                )
            }
        }
    }

    @Test
    fun firstAntardashaBeginsAtBirthForVisibleSchedule() {
        val result = VimshottariDashaCalculator.calculate(
            birthTime,
            0.0
        )

        assertEquals(
            birthTime,
            result.mahadashas.first()
                .antardashas.first().startUtcMillis
        )
    }

    @Test
    fun completedAntardashasBeforeBirthAreExcluded() {
        val result = VimshottariDashaCalculator.calculate(
            birthTime,
            (360.0 / 27.0) / 2.0
        )

        val firstMahadasha = result.mahadashas.first()

        assertEquals(
            birthTime,
            firstMahadasha.antardashas.first().startUtcMillis
        )

        assertFalse(
            firstMahadasha.antardashas.first().lord.name == "Ketu"
        )
    }

    @Test
    fun normalizesLongitudeAbove360Degrees() {
        val result = VimshottariDashaCalculator.calculate(
            birthTime,
            360.0
        )

        assertEquals(0.0, result.moonSiderealLongitude, 0.000001)
        assertEquals("Ketu", result.startingDashaLord.name)
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsInvalidMoonLongitude() {
        VimshottariDashaCalculator.calculate(
            birthTime,
            Double.NaN
        )
    }
}
