
package com.astroveda.app.astrology.vedic

import org.junit.Assert.assertEquals
import org.junit.Test

class BirthDetailsTest {

    private fun sampleBirth(
        day: Int = 1,
        month: Int = 1,
        year: Int = 2000,
        hour: Int = 5,
        minute: Int = 30,
        zone: String = "Asia/Kolkata"
    ) = BirthDetails(
        name = "Test",
        birthDay = day,
        birthMonth = month,
        birthYear = year,
        birthHour = hour,
        birthMinute = minute,
        placeName = "Mysuru",
        latitude = 12.2958,
        longitude = 76.6394,
        timeZoneId = zone
    )

    @Test
    fun convertsIndianBirthTimeToUtc() {
        val result = sampleBirth().toUtcMillis()

        // 1 January 2000, 05:30 IST = 00:00 UTC
        assertEquals(946684800000L, result)
    }

    @Test
    fun convertsUtcBirthTimeCorrectly() {
        val result = sampleBirth(
            hour = 0,
            minute = 0,
            zone = "UTC"
        ).toUtcMillis()

        assertEquals(946684800000L, result)
    }

    @Test
    fun handlesDifferentTimeZones() {
        val india = sampleBirth(
            hour = 5,
            minute = 30,
            zone = "Asia/Kolkata"
        ).toUtcMillis()

        val london = sampleBirth(
            hour = 0,
            minute = 0,
            zone = "Europe/London"
        ).toUtcMillis()

        assertEquals(946684800000L, india)
        assertEquals(946684800000L, london)
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsInvalidCalendarDate() {
        sampleBirth(day = 31, month = 2).toUtcMillis()
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsInvalidTimeZone() {
        sampleBirth(zone = "Invalid/TimeZone").toUtcMillis()
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsInvalidLatitude() {
        sampleBirth().copy(latitude = 100.0).toUtcMillis()
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsInvalidTime() {
        sampleBirth(hour = 25).toUtcMillis()
    }
}
