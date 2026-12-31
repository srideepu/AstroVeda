
package com.astroveda.app.astrology.vedic

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class VimshottariAntardashaCalculatorTest {

    private fun sampleMahadasha(
        lord: String = "Ketu",
        durationYears: Double = 7.0
    ) = MahadashaPeriod(
        lord = lord,
        durationYears = durationYears,
        startUtcMillis = 1_000_000_000L,
        endUtcMillis = 1_000_000_000L +
            (durationYears * 365.25 * 86_400_000.0).toLong(),
        isRunningAtBirth = true,
        balanceAtBirthYears = durationYears
    )

    @Test
    fun createsNineAntardashas() {
        val result =
            VimshottariAntardashaCalculator.calculate(
                sampleMahadasha()
            )

        assertEquals(9, result.size)
    }

    @Test
    fun ketuMahadashaStartsWithKetuAntardasha() {
        val result =
            VimshottariAntardashaCalculator.calculate(
                sampleMahadasha("Ketu")
            )

        assertEquals("Ketu", result.first().antardashaLord)
    }

    @Test
    fun venusMahadashaStartsWithVenusAntardasha() {
        val result =
            VimshottariAntardashaCalculator.calculate(
                sampleMahadasha("Venus", 20.0)
            )

        assertEquals("Venus", result.first().antardashaLord)
    }

    @Test
    fun ketuMahadashaUsesCorrectSequence() {
        val result =
            VimshottariAntardashaCalculator.calculate(
                sampleMahadasha()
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
            result.map { it.antardashaLord }
        )
    }

    @Test
    fun venusMahadashaUsesCorrectSequence() {
        val result =
            VimshottariAntardashaCalculator.calculate(
                sampleMahadasha("Venus", 20.0)
            )

        assertEquals(
            listOf(
                "Venus",
                "Sun",
                "Moon",
                "Mars",
                "Rahu",
                "Jupiter",
                "Saturn",
                "Mercury",
                "Ketu"
            ),
            result.map { it.antardashaLord }
        )
    }

    @Test
    fun calculatesKetuAntardashaDuration() {
        val result =
            VimshottariAntardashaCalculator.calculate(
                sampleMahadasha()
            )

        // 7 × 7 / 120 years
        assertEquals(
            49.0 / 120.0,
            result.first().durationYears,
            0.000001
        )
    }

    @Test
    fun calculatesVenusAntardashaDuration() {
        val result =
            VimshottariAntardashaCalculator.calculate(
                sampleMahadasha()
            )

        // 7 × 20 / 120 years
        assertEquals(
            140.0 / 120.0,
            result[1].durationYears,
            0.000001
        )
    }

    @Test
    fun antardashaDurationsAddUpToMahadashaDuration() {
        val mahadasha = sampleMahadasha()

        val result =
            VimshottariAntardashaCalculator.calculate(
                mahadasha
            )

        assertEquals(
            mahadasha.durationYears,
            result.sumOf { it.durationYears },
            0.000001
        )
    }

    @Test
    fun firstAntardashaStartsWithMahadasha() {
        val mahadasha = sampleMahadasha()

        val result =
            VimshottariAntardashaCalculator.calculate(
                mahadasha
            )

        assertEquals(
            mahadasha.startUtcMillis,
            result.first().startUtcMillis
        )
    }

    @Test
    fun finalAntardashaEndsWithMahadasha() {
        val mahadasha = sampleMahadasha()

        val result =
            VimshottariAntardashaCalculator.calculate(
                mahadasha
            )

        assertEquals(
            mahadasha.endUtcMillis,
            result.last().endUtcMillis
        )
    }

    @Test
    fun antardashaPeriodsAreContinuous() {
        val result =
            VimshottariAntardashaCalculator.calculate(
                sampleMahadasha()
            )

        for (index in 0 until 8) {
            assertEquals(
                result[index].endUtcMillis,
                result[index + 1].startUtcMillis
            )
        }
    }

    @Test
    fun allAntardashaPeriodsHavePositiveDuration() {
        val result =
            VimshottariAntardashaCalculator.calculate(
                sampleMahadasha()
            )

        result.forEach {
            assertTrue(
                it.endUtcMillis > it.startUtcMillis
            )
        }
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsUnknownMahadashaLord() {
        VimshottariAntardashaCalculator.calculate(
            sampleMahadasha("Unknown")
        )
    }
}
