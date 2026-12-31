
package com.astroveda.app.astrology.vedic

import com.astroveda.app.astrology.astronomy.EphemerisEngine
import com.astroveda.app.astrology.astronomy.LunarNodeCalculator
import io.github.cosinekitty.astronomy.Time
import java.util.Calendar
import java.util.TimeZone

data class DailyTransitResult(
    val date: String,
    val grahas: List<GrahaPosition>
) {
    fun positionOf(name: String): GrahaPosition? {
        return grahas.firstOrNull {
            it.name.equals(name, ignoreCase = true)
        }
    }
}

object DailyTransitCalculator {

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

    /**
     * Calculates sidereal planetary positions for a given UTC day.
     * The calculation uses the same ephemeris pipeline as the
     * birth chart calculator.
     */
    fun calculate(
        utcMillis: Long = System.currentTimeMillis()
    ): DailyTransitResult {

        val calendar = Calendar.getInstance(
            TimeZone.getTimeZone("UTC")
        ).apply {
            timeInMillis = utcMillis
            set(Calendar.HOUR_OF_DAY, 12)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        val calculationTime = calendar.timeInMillis

        val planetaryPositions =
            EphemerisEngine.calculateAll(calculationTime)

        val julianDayTt =
            2451545.0 +
                Time.fromMillisecondsSince1970(
                    calculationTime
                ).tt

        val nodes =
            LunarNodeCalculator.calculate(julianDayTt)

        val longitudes = planetaryPositions
            .associate {
                it.name to it.siderealLongitude
            }
            .toMutableMap()

        longitudes["Rahu"] =
            nodes.rahuSiderealLongitude

        longitudes["Ketu"] =
            nodes.ketuSiderealLongitude

        val grahas = grahaOrder.map { name ->

            val longitude = longitudes[name]
                ?: error("Missing planetary position: $name")

            GrahaPosition(
                name = name,
                siderealLongitude = normalize(longitude),
                rashi = RashiCalculator.calculate(
                    normalize(longitude)
                ),
                nakshatra = NakshatraCalculator.calculate(
                    normalize(longitude)
                )
            )
        }

        val dateFormat = java.text.SimpleDateFormat(
            "yyyy-MM-dd",
            java.util.Locale.US
        ).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }

        return DailyTransitResult(
            date = dateFormat.format(calculationTime),
            grahas = grahas
        )
    }

    private fun normalize(value: Double): Double {
        return ((value % 360.0) + 360.0) % 360.0
    }
}
