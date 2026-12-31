
package com.astroveda.app.astrology.vedic

data class NakshatraResult(
    val number: Int,
    val name: String,
    val pada: Int,
    val startLongitude: Double,
    val endLongitude: Double,
    val longitudeWithinNakshatra: Double,
    val percentageCompleted: Double
)

object NakshatraCalculator {

    private const val NAKSHATRA_SPAN = 360.0 / 27.0
    private const val PADA_SPAN = NAKSHATRA_SPAN / 4.0

    private val names = listOf(
        "Ashwini",
        "Bharani",
        "Krittika",
        "Rohini",
        "Mrigashira",
        "Ardra",
        "Punarvasu",
        "Pushya",
        "Ashlesha",
        "Magha",
        "Purva Phalguni",
        "Uttara Phalguni",
        "Hasta",
        "Chitra",
        "Swati",
        "Vishakha",
        "Anuradha",
        "Jyeshtha",
        "Mula",
        "Purva Ashadha",
        "Uttara Ashadha",
        "Shravana",
        "Dhanishta",
        "Shatabhisha",
        "Purva Bhadrapada",
        "Uttara Bhadrapada",
        "Revati"
    )

    fun calculate(siderealMoonLongitude: Double): NakshatraResult {

        require(siderealMoonLongitude.isFinite()) {
            "Moon longitude must be a valid number"
        }

        val longitude = normalize(siderealMoonLongitude)

        val index = (longitude / NAKSHATRA_SPAN)
            .toInt()
            .coerceIn(0, 26)

        val start = index * NAKSHATRA_SPAN
        val within = longitude - start

        val pada = (within / PADA_SPAN)
            .toInt()
            .coerceIn(0, 3) + 1

        return NakshatraResult(
            number = index + 1,
            name = names[index],
            pada = pada,
            startLongitude = start,
            endLongitude = start + NAKSHATRA_SPAN,
            longitudeWithinNakshatra = within,
            percentageCompleted = (within / NAKSHATRA_SPAN) * 100.0
        )
    }

    fun getAllNames(): List<String> = names.toList()

    private fun normalize(angle: Double): Double {
        val remainder = angle % 360.0

        return if (remainder < 0.0) {
            remainder + 360.0
        } else {
            remainder
        }
    }
}
