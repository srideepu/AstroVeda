
package com.astroveda.app.astrology.vedic

import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

data class AscendantResult(
    val tropicalLongitude: Double,
    val siderealLongitude: Double,
    val localSiderealTimeDegrees: Double,
    val meanObliquityDegrees: Double,
    val rashi: RashiResult,
    val nakshatra: NakshatraResult
)

object AscendantCalculator {

    private const val MILLIS_PER_DAY = 86400000.0
    private const val UNIX_EPOCH_JD = 2440587.5
    private const val J2000_JD = 2451545.0

    fun calculate(birthDetails: BirthDetails): AscendantResult {
        return calculate(
            birthUtcMillis = birthDetails.toUtcMillis(),
            latitude = birthDetails.latitude,
            longitude = birthDetails.longitude
        )
    }

    fun calculate(
        birthUtcMillis: Long,
        latitude: Double,
        longitude: Double
    ): AscendantResult {

        require(latitude.isFinite() && latitude in -90.0..90.0) {
            "Latitude must be between -90 and 90"
        }

        require(longitude.isFinite() && longitude in -180.0..180.0) {
            "Longitude must be between -180 and 180"
        }

        val jdUt =
            UNIX_EPOCH_JD + birthUtcMillis / MILLIS_PER_DAY

        // Astronomy Engine provides TT through its Time class.
        val time = io.github.cosinekitty.astronomy.Time
            .fromMillisecondsSince1970(birthUtcMillis)

        val jdTt = J2000_JD + time.tt

        val tUt = (jdUt - J2000_JD) / 36525.0
        val tTt = (jdTt - J2000_JD) / 36525.0

        // Greenwich Mean Sidereal Time.
        val gmst = normalize(
            280.46061837 +
                360.98564736629 * (jdUt - J2000_JD) +
                0.000387933 * tUt * tUt -
                tUt * tUt * tUt / 38710000.0
        )

        // Local sidereal time: east longitude is positive.
        val localSiderealTime =
            normalize(gmst + longitude)

        // IAU 1976 mean obliquity polynomial.
        val meanObliquity =
            23.0 +
                26.0 / 60.0 +
                (
                    21.448 -
                        46.8150 * tTt -
                        0.00059 * tTt * tTt +
                        0.001813 * tTt * tTt * tTt
                    ) / 3600.0

        val latitudeRadians = Math.toRadians(latitude)
        val theta = Math.toRadians(localSiderealTime)
        val epsilon = Math.toRadians(meanObliquity)

        val a = cos(latitudeRadians) * cos(theta)

        val b =
            cos(latitudeRadians) * sin(theta) * cos(epsilon) +
                sin(latitudeRadians) * sin(epsilon)

        // Eastern intersection of the ecliptic and horizon.
        val tropicalAscendant = normalize(
            Math.toDegrees(atan2(a, -b))
        )

        val ayanamsa =
            LahiriAyanamsa.calculateMeanAyanamsaDegrees(jdTt)

        val siderealAscendant =
            normalize(tropicalAscendant - ayanamsa)

        return AscendantResult(
            tropicalLongitude = tropicalAscendant,
            siderealLongitude = siderealAscendant,
            localSiderealTimeDegrees = localSiderealTime,
            meanObliquityDegrees = meanObliquity,
            rashi = RashiCalculator.calculate(siderealAscendant),
            nakshatra = NakshatraCalculator.calculate(siderealAscendant)
        )
    }

    private fun normalize(angle: Double): Double {
        val result = angle % 360.0
        return if (result < 0.0) result + 360.0 else result
    }
}
