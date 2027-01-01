
package com.astroveda.app.astrology.vedic

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DailyPredictionRetrogradeTest {

    private fun createSummary(
        planetName: String,
        isRetrograde: Boolean
    ): RashiTransitSummary {

        return RashiTransitSummary(
            janmaRashiId = 1,
            date = "2027-01-01",
            influences = listOf(
                PlanetaryTransitInfluence(
                    planetName = planetName,
                    transitRashi = 1,
                    houseFromJanmaRashi = 1,
                    traditionallyFavorable = true,
                    dailyMotionDegrees = if (isRetrograde) -0.5 else 0.5,
                    isRetrograde = isRetrograde
                )
            )
        )
    }

    @Test
    fun mercuryRetrogradeAddsCareerCaution() {
        val prediction = DailyPredictionGenerator.generate(
            createSummary("Mercury", true)
        )

        assertTrue(
            prediction.career.contains("Double-check")
        )
        assertTrue(
            prediction.overall.contains("Mercury")
        )
    }

    @Test
    fun directMercuryDoesNotAddRetrogradeCareerCaution() {
        val prediction = DailyPredictionGenerator.generate(
            createSummary("Mercury", false)
        )

        assertFalse(
            prediction.career.contains("Double-check")
        )
        assertFalse(
            prediction.overall.contains("Retrograde")
        )
    }

    @Test
    fun venusRetrogradeAddsRelationshipGuidance() {
        val prediction = DailyPredictionGenerator.generate(
            createSummary("Venus", true)
        )

        assertTrue(
            prediction.love.contains("Revisit relationship expectations")
        )
    }
}
