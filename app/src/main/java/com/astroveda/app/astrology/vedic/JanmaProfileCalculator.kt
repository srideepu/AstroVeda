
package com.astroveda.app.astrology.vedic

import com.astroveda.app.astrology.astronomy.EphemerisEngine

data class JanmaProfileResult(
    val birthUtcMillis: Long,
    val moonSiderealLongitude: Double,
    val rashi: RashiResult,
    val nakshatra: NakshatraResult
)

object JanmaProfileCalculator {

    /**
     * Calculates Janma Rashi and Nakshatra for a birth instant.
     *
     * @param birthUtcMillis Birth instant as Unix milliseconds in UTC.
     */
    fun calculate(birthUtcMillis: Long): JanmaProfileResult {

        val positions = EphemerisEngine.calculateAll(birthUtcMillis)

        val moon = positions.firstOrNull {
            it.name.equals("Moon", ignoreCase = true)
        } ?: error("Moon position was not returned by the ephemeris engine")

        return calculateFromSiderealMoonLongitude(
            birthUtcMillis = birthUtcMillis,
            siderealMoonLongitude = moon.siderealLongitude
        )
    }

    /**
     * Derives Janma Rashi and Nakshatra from an already
     * calculated sidereal Moon longitude.
     */
    fun calculateFromSiderealMoonLongitude(
        birthUtcMillis: Long,
        siderealMoonLongitude: Double
    ): JanmaProfileResult {

        require(siderealMoonLongitude.isFinite()) {
            "Sidereal Moon longitude must be a valid number"
        }

        val normalizedLongitude =
            ((siderealMoonLongitude % 360.0) + 360.0) % 360.0

        return JanmaProfileResult(
            birthUtcMillis = birthUtcMillis,
            moonSiderealLongitude = normalizedLongitude,
            rashi = RashiCalculator.calculate(normalizedLongitude),
            nakshatra = NakshatraCalculator.calculate(normalizedLongitude)
        )
    }
}
