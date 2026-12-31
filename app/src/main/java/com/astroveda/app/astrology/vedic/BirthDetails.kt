
package com.astroveda.app.astrology.vedic

import java.util.GregorianCalendar
import java.util.Locale
import java.util.TimeZone

data class BirthDetails(
    val name: String,
    val birthDay: Int,
    val birthMonth: Int,
    val birthYear: Int,
    val birthHour: Int,
    val birthMinute: Int,
    val placeName: String,
    val latitude: Double,
    val longitude: Double,
    val timeZoneId: String
) {

    /**
     * Converts the entered local birth date and time
     * into a UTC Unix timestamp.
     *
     * Example:
     * 05:30 in Asia/Kolkata = 00:00 UTC.
     */
    fun toUtcMillis(): Long {

        require(birthYear in 1..9999) {
            "Birth year is invalid"
        }

        require(birthMonth in 1..12) {
            "Birth month must be between 1 and 12"
        }

        require(birthDay in 1..31) {
            "Birth day must be between 1 and 31"
        }

        require(birthHour in 0..23) {
            "Birth hour must be between 0 and 23"
        }

        require(birthMinute in 0..59) {
            "Birth minute must be between 0 and 59"
        }

        require(latitude.isFinite() && latitude in -90.0..90.0) {
            "Latitude must be between -90 and 90"
        }

        require(longitude.isFinite() && longitude in -180.0..180.0) {
            "Longitude must be between -180 and 180"
        }

        require(TimeZone.getAvailableIDs().contains(timeZoneId)) {
            "Invalid time-zone ID: $timeZoneId"
        }

        val timeZone = TimeZone.getTimeZone(timeZoneId)

        val calendar = GregorianCalendar(timeZone, Locale.US).apply {
            isLenient = false
            clear()

            set(
                birthYear,
                birthMonth - 1,
                birthDay,
                birthHour,
                birthMinute,
                0
            )
            set(GregorianCalendar.MILLISECOND, 0)
        }

        return calendar.timeInMillis
    }
}
