
package com.astroveda.app.astrology.vedic

enum class TransitClassification {
    FAVORABLE,
    NEUTRAL,
    CHALLENGING
}

data class PlanetaryTransitInfluence(
    val planetName: String,
    val transitRashi: Int,
    val houseFromJanmaRashi: Int,
    val traditionallyFavorable: Boolean,
    val dailyMotionDegrees: Double = 0.0,
    val isRetrograde: Boolean = false,
    val classification: TransitClassification =
        if (traditionallyFavorable) {
            TransitClassification.FAVORABLE
        } else {
            TransitClassification.CHALLENGING
        }
)

data class RashiTransitSummary(
    val janmaRashiId: Int,
    val date: String,
    val influences: List<PlanetaryTransitInfluence>
) {

    fun influenceOf(
        planetName: String
    ): PlanetaryTransitInfluence? {
        return influences.firstOrNull {
            it.planetName.equals(
                planetName,
                ignoreCase = true
            )
        }
    }

    fun planetsInHouse(
        house: Int
    ): List<PlanetaryTransitInfluence> {
        return influences.filter {
            it.houseFromJanmaRashi == house
        }
    }

    val favorableCount: Int
        get() = influences.count {
            it.classification ==
                TransitClassification.FAVORABLE
        }

    val neutralCount: Int
        get() = influences.count {
            it.classification ==
                TransitClassification.NEUTRAL
        }

    val challengingCount: Int
        get() = influences.count {
            it.classification ==
                TransitClassification.CHALLENGING
        }

    val retrogradePlanets: List<PlanetaryTransitInfluence>
        get() = influences.filter {
            it.isRetrograde
        }
}

object TransitInfluenceCalculator {

    private val favorableHouses = mapOf(
        "Sun" to setOf(3, 6, 10, 11),
        "Moon" to setOf(1, 3, 6, 7, 10, 11),
        "Mars" to setOf(3, 6, 11),
        "Mercury" to setOf(2, 4, 6, 8, 10, 11),
        "Jupiter" to setOf(2, 5, 7, 9, 11),
        "Venus" to setOf(1, 2, 3, 4, 5, 8, 9, 11, 12),
        "Saturn" to setOf(3, 6, 11),
        "Rahu" to setOf(3, 6, 10, 11),
        "Ketu" to setOf(3, 6, 11)
    )

    private val neutralHouses = mapOf(
        "Sun" to setOf(1, 2, 4, 5, 7, 8, 9, 12),
        "Moon" to setOf(2, 4, 5, 8, 9, 12),
        "Mars" to setOf(1, 2, 4, 5, 7, 8, 9, 10, 12),
        "Mercury" to setOf(1, 3, 5, 7, 9, 12),
        "Jupiter" to setOf(1, 3, 4, 6, 8, 10, 12),
        "Venus" to setOf(6, 7, 10),
        "Saturn" to setOf(1, 2, 4, 5, 7, 8, 9, 10, 12),
        "Rahu" to setOf(1, 2, 4, 5, 7, 8, 9, 12),
        "Ketu" to setOf(1, 2, 4, 5, 7, 8, 9, 10, 12)
    )

    private val supportedPlanets = listOf(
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

    /**
     * Classifies a planet's transit house from Janma Rashi.
     */
    fun classify(
        planetName: String,
        house: Int
    ): TransitClassification {

        require(house in 1..12) {
            "House must be between 1 and 12"
        }

        val normalizedName = supportedPlanets.firstOrNull {
            it.equals(planetName, ignoreCase = true)
        } ?: return TransitClassification.CHALLENGING

        return when {
            favorableHouses[normalizedName]?.contains(house) == true ->
                TransitClassification.FAVORABLE

            neutralHouses[normalizedName]?.contains(house) == true ->
                TransitClassification.NEUTRAL

            else ->
                TransitClassification.CHALLENGING
        }
    }

    fun calculate(
        janmaRashiId: Int,
        dailyTransit: DailyTransitResult
    ): RashiTransitSummary {

        require(janmaRashiId in 1..12) {
            "Janma Rashi ID must be between 1 and 12"
        }

        val influences = dailyTransit.grahas.map { graha ->

            val transitRashi = graha.rashi.number

            val house = (
                (transitRashi - janmaRashiId + 12) % 12
            ) + 1

            val classification = classify(
                planetName = graha.name,
                house = house
            )

            PlanetaryTransitInfluence(
                planetName = graha.name,
                transitRashi = transitRashi,
                houseFromJanmaRashi = house,
                traditionallyFavorable =
                    classification == TransitClassification.FAVORABLE,
                dailyMotionDegrees = graha.dailyMotionDegrees,
                isRetrograde = graha.isRetrograde,
                classification = classification
            )
        }

        return RashiTransitSummary(
            janmaRashiId = janmaRashiId,
            date = dailyTransit.date,
            influences = influences
        )
    }
}
