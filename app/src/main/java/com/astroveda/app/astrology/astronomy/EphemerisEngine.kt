
package com.astroveda.app.astrology.astronomy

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
    val eclipticLatitude: Double
)

object EphemerisEngine {

    fun calculateAll(utcMillis: Long): List<PlanetPosition> {

        val time = Time.fromMillisecondsSince1970(utcMillis)

        val positions = mutableListOf<PlanetPosition>()

        // Sun
        val sun = sunPosition(time)

        positions.add(
            PlanetPosition(
                name = "Sun",
                tropicalLongitude = normalize(sun.elon),
                eclipticLatitude = sun.elat
            )
        )

        // Moon
        val moon = eclipticGeoMoon(time)

        positions.add(
            PlanetPosition(
                name = "Moon",
                tropicalLongitude = normalize(moon.lon),
                eclipticLatitude = moon.lat
            )
        )

        // Planets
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

            positions.add(
                PlanetPosition(
                    name = name,
                    tropicalLongitude = normalize(ecliptic.elon),
                    eclipticLatitude = ecliptic.elat
                )
            )
        }

        return positions
    }

    private fun normalize(angle: Double): Double {
        return ((angle % 360.0) + 360.0) % 360.0
    }
}
