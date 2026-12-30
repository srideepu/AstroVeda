
package com.astroveda.app.astrology.vedic

data class RashiResult(
    val number: Int,
    val name: String,
    val englishName: String,
    val startLongitude: Double,
    val endLongitude: Double
)

object RashiCalculator {

    private val rashis = listOf(
        "Mesha" to "Aries",
        "Vrishabha" to "Taurus",
        "Mithuna" to "Gemini",
        "Karka" to "Cancer",
        "Simha" to "Leo",
        "Kanya" to "Virgo",
        "Tula" to "Libra",
        "Vrischika" to "Scorpio",
        "Dhanu" to "Sagittarius",
        "Makara" to "Capricorn",
        "Kumbha" to "Aquarius",
        "Meena" to "Pisces"
    )

    fun calculate(siderealLongitude: Double): RashiResult {

        require(siderealLongitude.isFinite()) {
            "Longitude must be a valid number"
        }

        val longitude =
            ((siderealLongitude % 360.0) + 360.0) % 360.0

        val index = (longitude / 30.0).toInt()

        return RashiResult(
            number = index + 1,
            name = rashis[index].first,
            englishName = rashis[index].second,
            startLongitude = index * 30.0,
            endLongitude = (index + 1) * 30.0
        )
    }
}
