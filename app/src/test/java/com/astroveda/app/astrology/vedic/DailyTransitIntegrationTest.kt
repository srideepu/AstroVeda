
package com.astroveda.app.astrology.vedic

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DailyTransitIntegrationTest {

    @Test
    fun calculatesAllNineGrahas() {

        val transit = DailyTransitCalculator.calculate(
            1735689600000L
        )

        val expectedNames = setOf(
            "Sun", "Moon", "Mars",
            "Mercury", "Jupiter", "Venus",
            "Saturn", "Rahu", "Ketu"
        )

        assertEquals(
            expectedNames,
            transit.grahas.map { it.name }.toSet()
        )

        assertEquals("2025-01-01", transit.date)

        transit.grahas.forEach { graha ->
            assertTrue(
                graha.siderealLongitude >= 0.0 &&
                    graha.siderealLongitude < 360.0
            )

            assertTrue(graha.rashi.number in 1..12)
        }
    }

    @Test
    fun calculatesTransitInfluencesForAllRashis() {

        val transit = DailyTransitCalculator.calculate(
            1735689600000L
        )

        for (rashiId in 1..12) {

            val summary =
                TransitInfluenceCalculator.calculate(
                    janmaRashiId = rashiId,
                    dailyTransit = transit
                )

            assertEquals(9, summary.influences.size)

            summary.influences.forEach {
                assertTrue(it.houseFromJanmaRashi in 1..12)
            }

            val prediction =
                DailyPredictionGenerator.generate(summary)

            assertFalse(prediction.overall.isBlank())
            assertTrue(prediction.rating in 1..5)
        }
    }
}
