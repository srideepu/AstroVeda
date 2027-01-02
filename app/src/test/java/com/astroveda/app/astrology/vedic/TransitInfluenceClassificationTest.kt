
package com.astroveda.app.astrology.vedic

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test

class TransitInfluenceClassificationTest {

    private val planets = listOf(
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

    @Test
    fun allNinePlanetsHaveTwelveValidHouseClassifications() {

        planets.forEach { planet ->

            val classifications = (1..12).map { house ->
                TransitInfluenceCalculator.classify(
                    planetName = planet,
                    house = house
                )
            }

            assertEquals(
                "$planet must have 12 classifications",
                12,
                classifications.size
            )

            classifications.forEach {
                assertNotNull(it)
            }
        }
    }

    @Test
    fun favorableAndChallengingCountsMatchCurrentRules() {

        val expectedFavorableCounts = mapOf(
            "Sun" to 4,
            "Moon" to 6,
            "Mars" to 3,
            "Mercury" to 6,
            "Jupiter" to 5,
            "Venus" to 9,
            "Saturn" to 3,
            "Rahu" to 4,
            "Ketu" to 3
        )

        planets.forEach { planet ->

            val classifications = (1..12).map { house ->
                TransitInfluenceCalculator.classify(
                    planetName = planet,
                    house = house
                )
            }

            val favorableCount = classifications.count {
                it == TransitClassification.FAVORABLE
            }

            val neutralCount = classifications.count {
                it == TransitClassification.NEUTRAL
            }

            val challengingCount = classifications.count {
                it == TransitClassification.CHALLENGING
            }

            assertEquals(
                "$planet favourable count",
                expectedFavorableCounts[planet],
                favorableCount
            )

            assertEquals(
                "$planet neutral count",
                0,
                neutralCount
            )

            assertEquals(
                "$planet challenging count",
                12 - expectedFavorableCounts.getValue(planet),
                challengingCount
            )
        }
    }

    @Test
    fun planetNamesAreCaseInsensitive() {

        assertEquals(
            TransitInfluenceCalculator.classify("Mercury", 2),
            TransitInfluenceCalculator.classify("MERCURY", 2)
        )

        assertEquals(
            TransitInfluenceCalculator.classify("Jupiter", 5),
            TransitInfluenceCalculator.classify("jupiter", 5)
        )
    }

    @Test
    fun invalidHouseThrowsException() {

        var exceptionThrown = false

        try {
            TransitInfluenceCalculator.classify(
                planetName = "Sun",
                house = 13
            )
        } catch (exception: IllegalArgumentException) {
            exceptionThrown = true
        }

        assertEquals(true, exceptionThrown)
    }
}
