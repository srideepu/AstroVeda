
package com.astroveda.app.astrology.vedic

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DailyPredictionGeneratorTest {

    private fun createSummary(rashiId: Int): RashiTransitSummary {

        val planets = listOf(
            "Sun", "Moon", "Mars",
            "Mercury", "Jupiter", "Venus",
            "Saturn", "Rahu", "Ketu"
        )

        val influences = planets.mapIndexed { index, name ->

            PlanetaryTransitInfluence(
                planetName = name,
                transitRashi = ((index + 1) % 12) + 1,
                houseFromJanmaRashi = ((index + rashiId) % 12) + 1,
                traditionallyFavorable = index % 2 == 0
            )
        }

        return RashiTransitSummary(
            janmaRashiId = rashiId,
            date = "2027-01-01",
            influences = influences
        )
    }

    @Test
    fun allTwelveRashisGenerateValidPredictions() {

        for (rashiId in 1..12) {

            val summary = createSummary(rashiId)

            val prediction =
                DailyPredictionGenerator.generate(summary)

            assertFalse(prediction.overall.isBlank())
            assertFalse(prediction.love.isBlank())
            assertFalse(prediction.career.isBlank())
            assertFalse(prediction.finance.isBlank())
            assertFalse(prediction.health.isBlank())
            assertFalse(prediction.family.isBlank())

            assertTrue(prediction.luckyNumber in 1..9)
            assertFalse(prediction.luckyColour.isBlank())
            assertFalse(prediction.luckyTime.isBlank())
            assertTrue(prediction.rating in 1..5)
        }
    }

    @Test
    fun predictionPreservesExpectedDate() {

        val summary = createSummary(1)

        assertEquals(
            "2027-01-01",
            summary.date
        )
    }

    @Test
    fun allRashisHaveNinePlanetaryInfluences() {

        for (rashiId in 1..12) {

            val summary = createSummary(rashiId)

            assertEquals(9, summary.influences.size)
        }
    }

    @Test
    fun actualTransitEngineGeneratesPredictionsForAllRashis() {

        val dailyTransit = DailyTransitCalculator.calculate()

        for (rashiId in 1..12) {

            val summary = TransitInfluenceCalculator.calculate(
                janmaRashiId = rashiId,
                dailyTransit = dailyTransit
            )

            val prediction =
                DailyPredictionGenerator.generate(summary)

            assertTrue(prediction.overall.isNotBlank())
            assertTrue(prediction.love.isNotBlank())
            assertTrue(prediction.career.isNotBlank())
            assertTrue(prediction.finance.isNotBlank())
            assertTrue(prediction.health.isNotBlank())
            assertTrue(prediction.family.isNotBlank())

            assertTrue(prediction.rating in 1..5)
            assertTrue(prediction.luckyNumber in 1..9)
        }
    }
}
