
package com.astroveda.app.astrology.vedic

import org.junit.Assert.assertEquals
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

    private fun createScoringSummary(
        classification: TransitClassification,
        isRetrograde: Boolean = false
    ): RashiTransitSummary {
        return RashiTransitSummary(
            janmaRashiId = 1,
            date = "2027-01-01",
            influences = listOf(
                PlanetaryTransitInfluence(
                    planetName = "Mercury",
                    transitRashi = 1,
                    houseFromJanmaRashi = 1,
                    traditionallyFavorable =
                        classification == TransitClassification.FAVORABLE,
                    dailyMotionDegrees = if (isRetrograde) -0.5 else 0.5,
                    isRetrograde = isRetrograde,
                    classification = classification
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
            prediction.love.contains("Venus is retrograde")
        )
        assertTrue(
            prediction.love.contains("relationship expectations")
        )
    }

    @Test
    fun favorableTransitProducesHighRating() {
        val prediction = DailyPredictionGenerator.generate(
            createScoringSummary(
                TransitClassification.FAVORABLE
            )
        )

        assertEquals(5, prediction.rating)
    }

    @Test
    fun neutralTransitProducesMiddleRating() {
        val prediction = DailyPredictionGenerator.generate(
            createScoringSummary(
                TransitClassification.NEUTRAL
            )
        )

        assertEquals(3, prediction.rating)
    }

    @Test
    fun challengingTransitProducesLowRating() {
        val prediction = DailyPredictionGenerator.generate(
            createScoringSummary(
                TransitClassification.CHALLENGING
            )
        )

        assertEquals(1, prediction.rating)
    }

    @Test
    fun retrogradeDoesNotTurnFavorableTransitNegative() {
        val prediction = DailyPredictionGenerator.generate(
            createScoringSummary(
                classification = TransitClassification.FAVORABLE,
                isRetrograde = true
            )
        )

        assertEquals(5, prediction.rating)
    }
}
