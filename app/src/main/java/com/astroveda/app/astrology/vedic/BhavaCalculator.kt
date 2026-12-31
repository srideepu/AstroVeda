
package com.astroveda.app.astrology.vedic

data class BhavaPosition(
    val houseNumber: Int,
    val rashiNumber: Int,
    val rashiName: String,
    val grahas: List<String>
)

data class BhavaChartResult(
    val ascendantRashiNumber: Int,
    val houses: List<BhavaPosition>
)

object BhavaCalculator {

    private val rashiNames = listOf(
        "Mesha",
        "Vrishabha",
        "Mithuna",
        "Karka",
        "Simha",
        "Kanya",
        "Tula",
        "Vrischika",
        "Dhanu",
        "Makara",
        "Kumbha",
        "Meena"
    )

    /**
     * Calculates twelve Whole Sign houses.
     *
     * The Ascendant Rashi is the first house.
     * Each subsequent Rashi becomes the next house.
     */
    fun calculate(
        ascendantRashiNumber: Int,
        grahas: List<GrahaPosition>
    ): BhavaChartResult {

        require(ascendantRashiNumber in 1..12) {
            "Ascendant Rashi number must be between 1 and 12"
        }

        grahas.forEach { graha ->
            require(graha.rashi.number in 1..12) {
                "Invalid Rashi for ${graha.name}"
            }

            require(graha.siderealLongitude.isFinite()) {
                "Invalid longitude for ${graha.name}"
            }
        }

        val houses = (1..12).map { houseNumber ->

            val rashiNumber =
                ((ascendantRashiNumber - 1 + houseNumber - 1) % 12) + 1

            val occupants = grahas
                .filter { it.rashi.number == rashiNumber }
                .map { it.name }

            BhavaPosition(
                houseNumber = houseNumber,
                rashiNumber = rashiNumber,
                rashiName = rashiNames[rashiNumber - 1],
                grahas = occupants
            )
        }

        return BhavaChartResult(
            ascendantRashiNumber = ascendantRashiNumber,
            houses = houses
        )
    }

    fun calculate(
        ascendant: AscendantResult,
        grahas: List<GrahaPosition>
    ): BhavaChartResult {
        return calculate(
            ascendantRashiNumber = ascendant.rashi.number,
            grahas = grahas
        )
    }
}
