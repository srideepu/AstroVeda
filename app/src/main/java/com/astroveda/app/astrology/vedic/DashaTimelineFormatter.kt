
package com.astroveda.app.astrology.vedic

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.GregorianCalendar
import java.util.Locale
import java.util.TimeZone

data class DashaAntardashaTimelineEntry(
    val lordName: String,
    val startDate: String,
    val endDate: String,
    val duration: String
)

data class DashaTimelineEntry(
    val lordName: String,
    val startDate: String,
    val endDate: String,
    val duration: String,
    val antardashas: List<DashaAntardashaTimelineEntry>
)

data class CurrentDashaTimelineDisplay(
    val mahadashaLord: String,
    val antardashaLord: String,
    val mahadashaStartDate: String,
    val mahadashaEndDate: String,
    val antardashaStartDate: String,
    val antardashaEndDate: String,
    val mahadashaRemaining: String,
    val antardashaRemaining: String
)

object DashaTimelineFormatter {

    private const val DEFAULT_DATE_PATTERN = "dd MMM yyyy"

    fun formatDate(
        utcMillis: Long,
        timeZoneId: String = "Asia/Kolkata"
    ): String {
        val formatter = SimpleDateFormat(
            DEFAULT_DATE_PATTERN,
            Locale.ENGLISH
        ).apply {
            timeZone = createTimeZone(timeZoneId)
        }

        return formatter.format(utcMillis)
    }

    fun formatDuration(
        startUtcMillis: Long,
        endUtcMillis: Long,
        timeZoneId: String = "Asia/Kolkata"
    ): String {
        require(endUtcMillis >= startUtcMillis) {
            "End date must not be before start date"
        }

        if (endUtcMillis == startUtcMillis) {
            return "0 days"
        }

        val zone = createTimeZone(timeZoneId)

        val cursor = GregorianCalendar(zone, Locale.US).apply {
            timeInMillis = startUtcMillis
        }

        val end = GregorianCalendar(zone, Locale.US).apply {
            timeInMillis = endUtcMillis
        }

        var years = 0
        while (true) {
            cursor.add(Calendar.YEAR, 1)
            if (cursor.timeInMillis <= end.timeInMillis) {
                years++
            } else {
                cursor.add(Calendar.YEAR, -1)
                break
            }
        }

        var months = 0
        while (true) {
            cursor.add(Calendar.MONTH, 1)
            if (cursor.timeInMillis <= end.timeInMillis) {
                months++
            } else {
                cursor.add(Calendar.MONTH, -1)
                break
            }
        }

        var days = 0
        while (true) {
            cursor.add(Calendar.DAY_OF_MONTH, 1)
            if (cursor.timeInMillis <= end.timeInMillis) {
                days++
            } else {
                cursor.add(Calendar.DAY_OF_MONTH, -1)
                break
            }
        }

        return buildString {
            if (years > 0) {
                append("$years ${if (years == 1) "year" else "years"}")
            }

            if (months > 0) {
                if (isNotEmpty()) append(" ")
                append("$months ${if (months == 1) "month" else "months"}")
            }

            if (days > 0 || isEmpty()) {
                if (isNotEmpty()) append(" ")
                append("$days ${if (days == 1) "day" else "days"}")
            }
        }
    }

    fun formatMahadasha(
        period: MahadashaPeriod,
        timeZoneId: String = "Asia/Kolkata"
    ): DashaTimelineEntry {

        val antardashaEntries = period.antardashas.map { antardasha ->
            DashaAntardashaTimelineEntry(
                lordName = antardasha.lord.name,
                startDate = formatDate(
                    antardasha.startUtcMillis,
                    timeZoneId
                ),
                endDate = formatDate(
                    antardasha.endUtcMillis,
                    timeZoneId
                ),
                duration = formatDuration(
                    antardasha.startUtcMillis,
                    antardasha.endUtcMillis,
                    timeZoneId
                )
            )
        }

        return DashaTimelineEntry(
            lordName = period.lord.name,
            startDate = formatDate(
                period.startUtcMillis,
                timeZoneId
            ),
            endDate = formatDate(
                period.endUtcMillis,
                timeZoneId
            ),
            duration = formatDuration(
                period.startUtcMillis,
                period.endUtcMillis,
                timeZoneId
            ),
            antardashas = antardashaEntries
        )
    }

    fun formatCurrentDasha(
        current: CurrentDashaResult,
        timeZoneId: String = "Asia/Kolkata"
    ): CurrentDashaTimelineDisplay {

        return CurrentDashaTimelineDisplay(
            mahadashaLord = current.mahadasha.lord.name,
            antardashaLord = current.antardasha.lord.name,

            mahadashaStartDate = formatDate(
                current.mahadasha.startUtcMillis,
                timeZoneId
            ),

            mahadashaEndDate = formatDate(
                current.mahadasha.endUtcMillis,
                timeZoneId
            ),

            antardashaStartDate = formatDate(
                current.antardasha.startUtcMillis,
                timeZoneId
            ),

            antardashaEndDate = formatDate(
                current.antardasha.endUtcMillis,
                timeZoneId
            ),

            mahadashaRemaining = formatDuration(
                current.checkedUtcMillis,
                current.mahadasha.endUtcMillis,
                timeZoneId
            ),

            antardashaRemaining = formatDuration(
                current.checkedUtcMillis,
                current.antardasha.endUtcMillis,
                timeZoneId
            )
        )
    }

    private fun createTimeZone(timeZoneId: String): TimeZone {
        require(TimeZone.getAvailableIDs().contains(timeZoneId)) {
            "Unknown time zone: $timeZoneId"
        }

        return TimeZone.getTimeZone(timeZoneId)
    }
}
