
package com.astroveda.app.astrology.astronomy

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin
import kotlin.math.tan

data class SunriseSunsetResult(
    val date: String,
    val sunriseUtcMillis: Long?,
    val sunsetUtcMillis: Long?,
    val sunriseLocalTime: String?,
    val sunsetLocalTime: String?
)

object SunriseSunsetCalculator {

    private const val DAY_MILLIS = 86_400_000L
    private const val HOUR_MILLIS = 3_600_000L
    private const val SUNRISE_ZENITH = 90.833

    fun calculate(
        utcMillis: Long,
        latitude: Double,
        longitude: Double,
        timeZoneId: String
    ): SunriseSunsetResult {

        require(latitude.isFinite() && latitude in -90.0..90.0) {
            "Latitude must be between -90 and 90 degrees"
        }

        require(longitude.isFinite() && longitude in -180.0..180.0) {
            "Longitude must be between -180 and 180 degrees"
        }

        require(TimeZone.getAvailableIDs().contains(timeZoneId)) {
            "Invalid time-zone ID: $timeZoneId"
        }

        val timeZone = TimeZone.getTimeZone(timeZoneId)

        val localCalendar = Calendar.getInstance(timeZone).apply {
            timeInMillis = utcMillis
        }

        val year = localCalendar.get(Calendar.YEAR)
        val dayOfYear = localCalendar.get(Calendar.DAY_OF_YEAR)

        val dateFormatter = SimpleDateFormat(
            "yyyy-MM-dd",
            Locale.US
        ).apply {
            this.timeZone = timeZone
        }

        val timeFormatter = SimpleDateFormat(
            "HH:mm",
            Locale.US
        ).apply {
            this.timeZone = timeZone
        }

        val sunrise = calculateSolarEvent(
            year = year,
            dayOfYear = dayOfYear,
            latitude = latitude,
            longitude = longitude,
            isSunrise = true,
            timeZone = timeZone,
            dateFormatter = dateFormatter,
            expectedDate = dateFormatter.format(Date(utcMillis))
        )

        val sunset = calculateSolarEvent(
            year = year,
            dayOfYear = dayOfYear,
            latitude = latitude,
            longitude = longitude,
            isSunrise = false,
            timeZone = timeZone,
            dateFormatter = dateFormatter,
            expectedDate = dateFormatter.format(Date(utcMillis))
        )

        return SunriseSunsetResult(
            date = dateFormatter.format(Date(utcMillis)),
            sunriseUtcMillis = sunrise,
            sunsetUtcMillis = sunset,
            sunriseLocalTime = sunrise?.let {
                timeFormatter.format(Date(it))
            },
            sunsetLocalTime = sunset?.let {
                timeFormatter.format(Date(it))
            }
        )
    }

    private fun calculateSolarEvent(
        year: Int,
        dayOfYear: Int,
        latitude: Double,
        longitude: Double,
        isSunrise: Boolean,
        timeZone: TimeZone,
        dateFormatter: SimpleDateFormat,
        expectedDate: String
    ): Long? {

        val longitudeHour = longitude / 15.0

        val approximateTime = if (isSunrise) {
            dayOfYear + (6.0 - longitudeHour) / 24.0
        } else {
            dayOfYear + (18.0 - longitudeHour) / 24.0
        }

        val meanAnomaly =
            0.9856 * approximateTime - 3.289

        val trueLongitude = normalize(
            meanAnomaly +
                1.916 * sin(degreesToRadians(meanAnomaly)) +
                0.020 * sin(2.0 * degreesToRadians(meanAnomaly)) +
                282.634
        )

        var rightAscension = normalize(
            radiansToDegrees(
                kotlin.math.atan(
                    0.91764 * tan(degreesToRadians(trueLongitude))
                )
            )
        )

        val longitudeQuadrant =
            floor(trueLongitude / 90.0) * 90.0

        val rightAscensionQuadrant =
            floor(rightAscension / 90.0) * 90.0

        rightAscension +=
            longitudeQuadrant - rightAscensionQuadrant

        rightAscension /= 15.0

        val sinDeclination =
            0.39782 * sin(degreesToRadians(trueLongitude))

        val cosDeclination =
            cos(asin(sinDeclination))

        val latitudeRadians = degreesToRadians(latitude)

        val cosHourAngle = (
            cos(degreesToRadians(SUNRISE_ZENITH)) -
                sinDeclination * sin(latitudeRadians)
            ) / (
                cosDeclination * cos(latitudeRadians)
            )

        if (!cosHourAngle.isFinite() ||
            cosHourAngle !in -1.0..1.0
        ) {
            return null
        }

        var hourAngle = if (isSunrise) {
            360.0 - radiansToDegrees(acos(cosHourAngle))
        } else {
            radiansToDegrees(acos(cosHourAngle))
        }

        hourAngle /= 15.0

        val localMeanTime =
            hourAngle + rightAscension -
                0.06571 * approximateTime - 6.622

        val utcHour = normalizeHours(
            localMeanTime - longitudeHour
        )

        val utcYearStart = Calendar.getInstance(
            TimeZone.getTimeZone("UTC")
        ).apply {
            clear()
            set(year, Calendar.JANUARY, 1, 0, 0, 0)
        }.timeInMillis

        var eventUtcMillis =
            utcYearStart +
                (dayOfYear - 1L) * DAY_MILLIS +
                (utcHour * HOUR_MILLIS).toLong()

        // Correct the UTC calendar date so the event belongs
        // to the requested local calendar date.
        repeat(2) {
            val actualDate = dateFormatter.format(
                Date(eventUtcMillis)
            )

            if (actualDate == expectedDate) {
                return eventUtcMillis
            }

            val eventCalendar = Calendar.getInstance(timeZone).apply {
                timeInMillis = eventUtcMillis
            }

            val expectedCalendar = Calendar.getInstance(timeZone).apply {
                timeInMillis = eventUtcMillis
                set(Calendar.YEAR, year)
                set(Calendar.DAY_OF_YEAR, dayOfYear)
            }

            val difference =
                expectedCalendar.get(Calendar.DAY_OF_YEAR) -
                    eventCalendar.get(Calendar.DAY_OF_YEAR)

            eventUtcMillis += if (difference > 0) {
                DAY_MILLIS
            } else {
                -DAY_MILLIS
            }
        }

        return if (
            dateFormatter.format(Date(eventUtcMillis)) == expectedDate
        ) {
            eventUtcMillis
        } else {
            null
        }
    }

    private fun normalize(angle: Double): Double {
        return ((angle % 360.0) + 360.0) % 360.0
    }

    private fun normalizeHours(hours: Double): Double {
        return ((hours % 24.0) + 24.0) % 24.0
    }

    private fun degreesToRadians(degrees: Double): Double {
        return degrees * Math.PI / 180.0
    }

    private fun radiansToDegrees(radians: Double): Double {
        return radians * 180.0 / Math.PI
    }
}
