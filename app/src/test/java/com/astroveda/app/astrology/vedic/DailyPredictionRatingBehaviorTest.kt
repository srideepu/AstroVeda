package com.astroveda.app.astrology.vedic

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DailyPredictionRatingBehaviorTest {

    private fun createSummary(
        favorablePlanets: Set<String>
    ): RashiTransitSummary {

        val planets = listOf(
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

        val influences = planets.map { planet ->

            val classification =
                if (planet in favorablePlanets) {
                    TransitClassification.FAVORABLE
                } else {
                    TransitClassification.CHALLENGING
                }

            PlanetaryTransitInfluence(
                planetName = planet,
                transitRashi = 1,
                houseFromJanmaRashi = 1,
                traditionallyFavorable =
                    classification == TransitClassification.FAVORABLE,
                dailyMotionDegrees = 0.0,
                isRetrograde = false,
                classification = classification
            )
        }

        return RashiTransitSummary(
            janmaRashiId = 1,
            date = "2027-01-02",
            influences = influences
        )
    }

    @Test
    fun allFavorablePlanetsProduceMaximumRating() {

        val summary = createSummary(
            favorablePlanets = setOf(
                "Sun", "Moon", "Mars",
                "Mercury", "Jupiter",
                "Venus", "Saturn",
                "Rahu", "Ketu"
            )
        )

        val prediction = DailyPredictionGenerator.generate(summary)

        assertEquals(5, prediction.rating)
    }

    @Test
    fun allChallengingPlanetsProduceMinimumRating() {

        val summary = createSummary(
            favorablePlanets = emptySet()
        )

        val prediction = DailyPredictionGenerator.generate(summary)

        assertEquals(1, prediction.rating)
    }

    @Test
    fun balancedPlanetaryInfluencesProduceModerateRating() {

        val summary = createSummary(
            favorablePlanets = setOf(
                "Moon",
                "Jupiter",
                "Venus",
                "Saturn"
            )
        )

        val prediction = DailyPredictionGenerator.generate(summary)

        assertTrue(
            "Balanced influences should produce a moderate rating, " +
                "but received ${prediction.rating}",
            prediction.rating in 2..4
        )
    }

    @Test
    fun ratingAlwaysRemainsWithinOneToFive() {

        for (mask in 0 until 512) {

            val planets = listOf(
                "Sun", "Moon", "Mars",
                "Mercury", "Jupiter",
                "Venus", "Saturn",
                "Rahu", "Ketu"
            )

            val favorablePlanets = planets.filterIndexed { index, _ ->
                (mask and (1 shl index)) != 0
            }.toSet()

            val prediction = DailyPredictionGenerator.generate(
                createSummary(favorablePlanets)
            )

            assertTrue(
                "Invalid rating $${prediction.rating} for mask $mask",
                prediction.rating in 1..5
            )
        }
    }
}
