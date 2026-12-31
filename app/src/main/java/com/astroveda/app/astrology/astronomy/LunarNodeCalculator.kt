
package com.astroveda.app.astrology.astronomy

import com.astroveda.app.astrology.vedic.LahiriAyanamsa

data class LunarNodeResult(
    val rahuTropicalLongitude: Double,
    val ketuTropicalLongitude: Double,
    val rahuSiderealLongitude: Double,
    val ketuSiderealLongitude: Double
)

object LunarNodeCalculator {

    /**
     * Calculates the mean lunar ascending and descending nodes.
     *
     * @param julianDayTt Julian Day in Terrestrial Time.
     */
    fun calculate(julianDayTt: Double): LunarNodeResult {

        require(julianDayTt.isFinite()) {
            "Julian day must be a valid number"
        }

        val t = (julianDayTt - 2451545.0) / 36525.0

        // Meeus mean longitude of the ascending lunar node.
        val rahuTropical = normalize(
            125.0445479 +
                t * (
                    -1934.1362891 +
                        t * (
                            0.0020754 +
                                t * (
                                    1.0 / 467441.0 -
                                        t / 60616000.0
                                )
                        )
                )
        )

        // Descending node is exactly opposite the ascending node.
        val ketuTropical = normalize(rahuTropical + 180.0)

        // Mean node coordinates use mean Lahiri ayanamsa.
        val meanAyanamsa =
            LahiriAyanamsa.calculateMeanAyanamsaDegrees(
                julianDayTt
            )

        val rahuSidereal =
            normalize(rahuTropical - meanAyanamsa)

        val ketuSidereal =
            normalize(ketuTropical - meanAyanamsa)

        return LunarNodeResult(
            rahuTropicalLongitude = rahuTropical,
            ketuTropicalLongitude = ketuTropical,
            rahuSiderealLongitude = rahuSidereal,
            ketuSiderealLongitude = ketuSidereal
        )
    }

    private fun normalize(angle: Double): Double {
        return ((angle % 360.0) + 360.0) % 360.0
    }
}
