package com.astroveda.app.astrology.vedic

/**
 * Lahiri (Chitrapaksha) ayanamsa calculator.
 *
 * Uses the J2000 mean Lahiri reference and IAU 1976
 * general precession in longitude.
 *
 * Julian dates supplied to this class must be in TT.
 */
object LahiriAyanamsa {

    private const val J2000_JULIAN_DAY = 2451545.0

    // Indian Astronomical Ephemeris mean Lahiri value at J2000.
    private const val LAHIRI_J2000_DEGREES =
        23.0 + 51.0 / 60.0 + 25.53 / 3600.0

    /**
     * Calculates mean Lahiri ayanamsa.
     */
    fun calculateMeanAyanamsaDegrees(
        julianDayTt: Double
    ): Double {

        require(julianDayTt.isFinite()) {
            "Julian day must be a valid number"
        }

        val t = (julianDayTt - J2000_JULIAN_DAY) / 36525.0

        // IAU 1976 general precession in longitude, in arcseconds.
        val precessionArcSeconds =
            5029.0966 * t +
            1.11113 * t * t -
            0.000006 * t * t * t

        return normalize(
            LAHIRI_J2000_DEGREES +
                precessionArcSeconds / 3600.0
        )
    }

    /**
     * Calculates true Lahiri ayanamsa.
     *
     * Supply nutation in longitude (Delta Psi) in arcseconds.
     * The nutation value must use the same convention as the
     * true ecliptic coordinates being converted.
     */
    fun calculateTrueAyanamsaDegrees(
        julianDayTt: Double,
        nutationLongitudeArcSeconds: Double
    ): Double {

        require(nutationLongitudeArcSeconds.isFinite()) {
            "Nutation must be a valid number"
        }

        val meanAyanamsa =
            calculateMeanAyanamsaDegrees(julianDayTt)

        return normalize(
            meanAyanamsa +
                nutationLongitudeArcSeconds / 3600.0
        )
    }

    /**
     * Converts tropical longitude into sidereal longitude.
     */
    fun tropicalToSidereal(
        tropicalLongitude: Double,
        ayanamsaDegrees: Double
    ): Double {

        require(tropicalLongitude.isFinite()) {
            "Tropical longitude must be a valid number"
        }

        require(ayanamsaDegrees.isFinite()) {
            "Ayanamsa must be a valid number"
        }

        return normalize(tropicalLongitude - ayanamsaDegrees)
    }

    private fun normalize(angle: Double): Double {
        return ((angle % 360.0) + 360.0) % 360.0
    }
}
