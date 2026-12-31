
package com.astroveda.app.astrology.vedic

import com.astroveda.app.astrology.astronomy.EphemerisEngine
import com.astroveda.app.astrology.astronomy.LunarNodeCalculator
import io.github.cosinekitty.astronomy.Time

data class GrahaPosition(
    val name: String,
    val siderealLongitude: Double,
    val rashi: RashiResult,
    val nakshatra: NakshatraResult
)

data class BirthChartResult(
    val birthUtcMillis: Long,
    val grahas: List<GrahaPosition>
)

object BirthChartCalculator {

    private val grahaOrder = listOf(
        "Sun",
        "Moon",
        "Mars",
        "Mercury",
        "Jupiter",
        "Venus",
        "Saturn",
        "Rahu",
        "Ketu"
    )

    fun calculate(birthDetails: BirthDetails): BirthChartResult {
        return calculate(birthDetails.toUtcMillis())
    }

    fun calculate(birthUtcMillis: Long): BirthChartResult {

        val planetaryPositions =
            EphemerisEngine.calculateAll(birthUtcMillis)

        val julianDayTt =
            2451545.0 +
                Time.fromMillisecondsSince1970(birthUtcMillis).tt

        val nodes =
            LunarNodeCalculator.calculate(julianDayTt)

        val longitudes = planetaryPositions
            .associate { it.name to it.siderealLongitude }
            .toMutableMap()

        longitudes["Rahu"] = nodes.rahuSiderealLongitude
        longitudes["Ketu"] = nodes.ketuSiderealLongitude

        val grahas = grahaOrder.map { name ->

            val longitude = longitudes[name]
                ?: error("Missing planetary position: $name")

            GrahaPosition(
                name = name,
                siderealLongitude = longitude,
                rashi = RashiCalculator.calculate(longitude),
                nakshatra = NakshatraCalculator.calculate(longitude)
            )
        }

        return BirthChartResult(
            birthUtcMillis = birthUtcMillis,
            grahas = grahas
        )
    }
}
