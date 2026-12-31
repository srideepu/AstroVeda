package com.astroveda.app.astrology.vedic

data class SiderealLongitudeResult(
    val tropicalLongitudeDegrees: Double,
    val ayanamsaDegrees: Double,
    val nutationLongitudeArcSeconds: Double,
    val siderealLongitudeDegrees: Double
)

object SiderealLongitudeConverter {

    /**
     * Converts a tropical longitude to Lahiri sidereal longitude.
     *
     * Input tropical longitude must be referred to the true
     * ecliptic of date and use a compatible IAU 1980 nutation
     * convention.
     *
     * Julian day must be Terrestrial Time (TT).
     */
    fun convert(
        tropicalLongitudeDegrees: Double,
        julianDayTt: Double
    ): SiderealLongitudeResult {

        require(tropicalLongitudeDegrees.isFinite()) {
            "Tropical longitude must be a valid number"
        }

        require(julianDayTt.isFinite()) {
            "Julian day must be a valid number"
        }

        val normalizedTropical =
            normalize(tropicalLongitudeDegrees)

        val nutation =
            NutationCalculator.calculate(julianDayTt)

        val ayanamsa =
            LahiriAyanamsa.calculateTrueAyanamsaDegrees(
                julianDayTt = julianDayTt,
                nutationLongitudeArcSeconds =
                    nutation.longitudeArcSeconds
            )

        val sidereal =
            LahiriAyanamsa.tropicalToSidereal(
                tropicalLongitude = normalizedTropical,
                ayanamsaDegrees = ayanamsa
            )

        return SiderealLongitudeResult(
            tropicalLongitudeDegrees = normalizedTropical,
            ayanamsaDegrees = ayanamsa,
            nutationLongitudeArcSeconds =
                nutation.longitudeArcSeconds,
            siderealLongitudeDegrees = sidereal
        )
    }

    private fun normalize(angle: Double): Double {
        return ((angle % 360.0) + 360.0) % 360.0
    }
}
