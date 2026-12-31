
package com.astroveda.app.astrology.astronomy

import io.github.cosinekitty.astronomy.Aberration
import io.github.cosinekitty.astronomy.Body
import io.github.cosinekitty.astronomy.Time
import io.github.cosinekitty.astronomy.eclipticGeoMoon
import io.github.cosinekitty.astronomy.equatorialToEcliptic
import io.github.cosinekitty.astronomy.geoVector
import io.github.cosinekitty.astronomy.sunPosition
import com.astroveda.app.astrology.vedic.SiderealLongitudeConverter

data class PlanetPosition(
    val name: String,
    val tropicalLongitude: Double,
    val eclipticLatitude: Double,
    val siderealLongitude: Double
)

object EphemerisEngine {

    fun calculateAll(utcMillis: Long): List<PlanetPosition> {

        val time = Time.fromMillisecondsSince1970(utcMillis)

        // Astronomy Engine stores TT as days since J2000.
        val julianDayTt = 2451545.0 + time.tt

        val positions = mutableListOf<PlanetPosition>()

        fun addPosition(
            name: String,
            tropicalLongitude: Double,
            latitude: Double
        ) {
            val normalizedLongitude = normalize(tropicalLongitude)

            val sidereal = SiderealLongitudeConverter.convert(
                tropicalLongitudeDegrees = normalizedLongitude,
                julianDayTt = julianDayTt
            )

            positions.add(
                PlanetPosition(
                    name = name,
                    tropicalLongitude = normalizedLongitude,
                    eclipticLatitude = latitude,
                    siderealLongitude = sidereal.siderealLongitudeDegrees
                )
            )
        }

        // Sun: true ecliptic of date.
        val sun = sunPosition(time)

        addPosition(
            name = "Sun",
            tropicalLongitude = sun.elon,
            latitude = sun.elat
        )

        // Moon: true ecliptic of date.
        val moon = eclipticGeoMoon(time)

        addPosition(
            name = "Moon",
            tropicalLongitude = moon.lon,
            latitude = moon.lat
        )

        // Planets: convert J2000 equatorial vectors to
        // true ecliptic coordinates of date.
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

            val ecliptic = equatorialToEcliptic(vector)

            addPosition(
                name = name,
                tropicalLongitude = ecliptic.elon,
                latitude = ecliptic.elat
            )
        }

        return positions
    }

    private fun normalize(angle: Double): Double {
        return ((angle % 360.0) + 360.0) % 360.0
    }
}
