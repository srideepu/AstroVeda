
package com.astroveda.app.astrology.vedic

import org.junit.Assert.assertEquals
import org.junit.Test

class VimshottariDashaReferenceTest {

    private val birthTime = 946684800000L

    private val nakshatraSpan = 360.0 / 27.0

    @Test
    fun ketuMahadashaAtAshwiniBeginningHasSevenYearBalance() {
        val result = VimshottariDashaCalculator.calculate(
            birthTime,
            0.0
        )

        assertEquals(7.0, result.firstMahadashaBalanceYears, 0.000001)

        assertEquals(
            1167583464000L,
            result.mahadashas.first().endUtcMillis
        )
    }

    @Test
    fun quarterCompletedAshwiniHasCorrectKetuBalance() {
        val result = VimshottariDashaCalculator.calculate(
            birthTime,
            nakshatraSpan / 4.0
        )

        assertEquals(
            5.25,
            result.firstMahadashaBalanceYears,
            0.000001
        )

        assertEquals(
            1112358798000L,
            result.mahadashas.first().endUtcMillis
        )
    }

    @Test
    fun quarterCompletedAshwiniStartsWithKetuSunAntardashaAtBirth() {
        val result = VimshottariDashaCalculator.calculate(
            birthTime,
            nakshatraSpan / 4.0
        )

        val firstVisibleAntardasha =
            result.mahadashas.first().antardashas.first()

        assertEquals("Sun", firstVisibleAntardasha.lord.name)

        assertEquals(
            birthTime,
            firstVisibleAntardasha.startUtcMillis
        )

        assertEquals(
            952207266600L,
            firstVisibleAntardasha.endUtcMillis
        )
    }

    @Test
    fun fullKetuMahadashaAntardashaSequenceIsCorrect() {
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
            result.mahadashas.first()
                .antardashas.map { it.lord.name }
        )
    }

    @Test
    fun firstMahadashaEndsWhenSecondMahadashaBegins() {
        val result = VimshottariDashaCalculator.calculate(
            birthTime,
            0.0
        )

        assertEquals(
            result.mahadashas[0].endUtcMillis,
            result.mahadashas[1].startUtcMillis
        )

        assertEquals(
            "Venus",
            result.mahadashas[1].lord.name
        )
    }
}
