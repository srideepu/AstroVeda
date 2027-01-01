
package com.astroveda.app.astrology.astronomy

import com.astroveda.app.astrology.vedic.SiderealLongitudeConverter
import io.github.cosinekitty.astronomy.Aberration
import io.github.cosinekitty.astronomy.Body
import io.github.cosinekitty.astronomy.Time
import io.github.cosinekitty.astronomy.eclipticGeoMoon
import io.github.cosinekitty.astronomy.equatorialToEcliptic
import io.github.cosinekitty.astronomy.geoVector
import io.github.cosinekitty.astronomy.sunPosition

data class PlanetPosition(
    val name: String,
    val tropicalLongitude: Double,
    val eclipticLatitude: Double,
    val siderealLongitude: Double,
    val dailyMotionDegrees: Double = 0.0,
    val isRetrograde: Boolean = false
)

object EphemerisEngine {

    private const val HALF_DAY_MILLIS = 12L * 60L * 60L * 1000L

    private val retrogradePlanets = setOf(
        "Mercury",
        "Venus",
        "Mars",
        "Jupiter",
        "Saturn",
        "Uranus",
        "Neptune",
        "Pluto"
    )

    fun calculateAll(utcMillis: Long): List<PlanetPosition> {

        val previous = calculatePositions(
            utcMillis - HALF_DAY_MILLIS
        )

        val current = calculatePositions(utcMillis)

        val next = calculatePositions(
            utcMillis + HALF_DAY_MILLIS
        )

        val previousMap = previous.associateBy { it.name }
        val nextMap = next.associateBy { it.name }

        return current.map { position ->

            val before = previousMap[position.name]
            val after = nextMap[position.name]

            val dailyMotion = if (
                before != null && after != null
            ) {
                signedAngularDifference(
                    before.siderealLongitude,
                    after.siderealLongitude
                )
            } else {
                0.0
            }

            val retrograde =
                position.name in retrogradePlanets &&
                dailyMotion < 0.0

            position.copy(
                dailyMotionDegrees = dailyMotion,
                isRetrograde = retrograde
            )
        }
    }

    private fun calculatePositions(
        utcMillis: Long
    ): List<PlanetPosition> {

        val time =
            Time.fromMillisecondsSince1970(utcMillis)

        val julianDayTt =
            2451545.0 + time.tt

        val positions = mutableListOf<PlanetPosition>()

        fun addPosition(
            name: String,
            tropicalLongitude: Double,
            latitude: Double
        ) {
            val normalizedLongitude =
                normalize(tropicalLongitude)

            val sidereal =
                SiderealLongitudeConverter.convert(
                    tropicalLongitudeDegrees =
                        normalizedLongitude,
                    julianDayTt = julianDayTt
                )

            positions.add(
                PlanetPosition(
                    name = name,
                    tropicalLongitude = normalizedLongitude,
                    eclipticLatitude = latitude,
                    siderealLongitude =
                        sidereal.siderealLongitudeDegrees
                )
            )
        }

        val sun = sunPosition(time)

        addPosition(
            name = "Sun",
            tropicalLongitude = sun.elon,
            latitude = sun.elat
        )

        val moon = eclipticGeoMoon(time)

        addPosition(
            name = "Moon",
            tropicalLongitude = moon.lon,
            latitude = moon.lat
        )

        val planets = listOf(
            Body.Mercury to "Mercury",
            Body.Venus to "Venus",
            Body.Mars to "Mars",
            Body.Jupiter to "Jupiter",
            Body.Saturn to "Saturn",
            Body.Uranus to "Uranus",
            Body.Neptune to "Neptune",
            Body.Pluto to "Pluto"
        )

        for ((body, name) in planets) {

            val vector = geoVector(
                body,
                time,
                Aberration.Corrected
            )

            val ecliptic =
                equatorialToEcliptic(vector)

            addPosition(
                name = name,
                tropicalLongitude = ecliptic.elon,
                latitude = ecliptic.elat
            )
        }

        return positions
    }

    private fun signedAngularDifference(
        start: Double,
        end: Double
    ): Double {

        var difference = normalize(end - start)

        if (difference > 180.0) {
            difference -= 360.0
        }

        return difference
    }

    private fun normalize(angle: Double): Double {
        return ((angle % 360.0) + 360.0) % 360.0
    }
}
