
package com.astroveda.app.astrology.vedic

import com.astroveda.app.astrology.astronomy.EphemerisEngine
import com.astroveda.app.astrology.astronomy.LunarNodeCalculator
import io.github.cosinekitty.astronomy.Time
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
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

    private val utcTimeZone = TimeZone.getTimeZone("UTC")

    private val cache = LinkedHashMap<String, DailyTransitResult>()

    private const val MAX_CACHE_DAYS = 7

    @Synchronized
    fun calculate(
        utcMillis: Long = System.currentTimeMillis()
    ): DailyTransitResult {

        val calendar = Calendar.getInstance(utcTimeZone).apply {
            timeInMillis = utcMillis
        }

        val dateFormat = SimpleDateFormat(
            "yyyy-MM-dd",
            Locale.US
        ).apply {
            timeZone = utcTimeZone
        }

        val dateKey = dateFormat.format(calendar.time)

        cache[dateKey]?.let {
            return it
        }

        calendar.apply {
            set(Calendar.HOUR_OF_DAY, 12)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        val calculationTime = calendar.timeInMillis

        val planetaryPositions =
            EphemerisEngine.calculateAll(calculationTime)

        val positionsByName =
            planetaryPositions.associateBy { it.name }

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

            val normalizedLongitude = normalize(longitude)

            val planetaryPosition = positionsByName[name]

            GrahaPosition(
                name = name,
                siderealLongitude = normalizedLongitude,
                rashi = RashiCalculator.calculate(
                    normalizedLongitude
                ),
                nakshatra = NakshatraCalculator.calculate(
                    normalizedLongitude
                ),
                dailyMotionDegrees =
                    planetaryPosition?.dailyMotionDegrees ?: 0.0,
                isRetrograde =
                    planetaryPosition?.isRetrograde ?: false
            )
        }

        val result = DailyTransitResult(
            date = dateKey,
            grahas = grahas
        )

        cache[dateKey] = result

        while (cache.size > MAX_CACHE_DAYS) {
            val oldestDate = cache.keys.first()
            cache.remove(oldestDate)
        }

        return result
    }

    private fun normalize(value: Double): Double {
        return ((value % 360.0) + 360.0) % 360.0
    }
}
