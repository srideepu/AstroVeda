
package com.astroveda.app.astrology.vedic

data class CompleteBirthProfileResult(
    val birthDetails: BirthDetails,
    val janmaProfile: JanmaProfileResult,
    val birthChart: BirthChartResult,
    val ascendant: AscendantResult,
    val bhavaChart: BhavaChartResult,
    val vimshottariDasha: VimshottariDashaResult,
    val currentDasha: CurrentDashaResult?
)

object CompleteBirthProfileCalculator {

    /**
     * Calculates the complete Vedic birth profile.
     *
     * @param birthDetails User's local birth date, time and place.
     * @param checkedUtcMillis Instant at which the running Dasha
     * should be checked. This must be supplied explicitly.
     */
    fun calculate(
        birthDetails: BirthDetails,
        checkedUtcMillis: Long
    ): CompleteBirthProfileResult {

        val birthUtcMillis = birthDetails.toUtcMillis()

        require(checkedUtcMillis >= birthUtcMillis) {
            "Dasha check date cannot be before birth"
        }

        // Calculate planetary positions and the nine Grahas.
        val birthChart = BirthChartCalculator.calculate(
            birthDetails
        )

        // Obtain the exact sidereal Moon longitude.
        val moon = birthChart.grahas.firstOrNull {
            it.name.equals("Moon", ignoreCase = true)
        } ?: error("Moon position is missing from the birth chart")

        // Calculate Janma Rashi, Nakshatra and Pada.
        val janmaProfile =
            JanmaProfileCalculator.calculateFromSiderealMoonLongitude(
                birthUtcMillis = birthUtcMillis,
                siderealMoonLongitude = moon.siderealLongitude
            )

        // Calculate the Ascendant using birth time and location.
        val ascendant = AscendantCalculator.calculate(
            birthDetails
        )

        // Calculate twelve Whole Sign houses.
        val bhavaChart = BhavaCalculator.calculate(
            ascendant = ascendant,
            grahas = birthChart.grahas
        )

        // Calculate Vimshottari Mahadasha and Antardasha.
        val vimshottariDasha = VimshottariDashaCalculator.calculate(
            birthUtcMillis = birthUtcMillis,
            moonSiderealLongitude = moon.siderealLongitude
        )

        // Find the running periods for the requested date.
        val currentDasha = CurrentDashaFinder.find(
            dasha = vimshottariDasha,
            checkedUtcMillis = checkedUtcMillis
        )

        return CompleteBirthProfileResult(
            birthDetails = birthDetails,
            janmaProfile = janmaProfile,
            birthChart = birthChart,
            ascendant = ascendant,
            bhavaChart = bhavaChart,
            vimshottariDasha = vimshottariDasha,
            currentDasha = currentDasha
        )
    }
}
