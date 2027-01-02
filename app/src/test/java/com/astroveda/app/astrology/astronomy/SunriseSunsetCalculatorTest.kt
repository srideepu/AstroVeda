
package com.astroveda.app.astrology.astronomy

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

class SunriseSunsetCalculatorTest {

    private fun utcTimestamp(
        year: Int,
        month: Int,
        day: Int,
        hour: Int = 12
    ): Long {
        return Calendar.getInstance(
            TimeZone.getTimeZone("UTC")
        ).apply {
            clear()
            set(year, month - 1, day, hour, 0, 0)
        }.timeInMillis
    }

    @Test
    fun mysuruReturnsSunriseAndSunset() {
        val result = SunriseSunsetCalculator.calculate(
            utcMillis = utcTimestamp(2027, 1, 2),
            latitude = 12.2958,
            longitude = 76.6394,
            timeZoneId = "Asia/Kolkata"
        )

        assertNotNull(result.sunriseUtcMillis)
        assertNotNull(result.sunsetUtcMillis)
        assertNotNull(result.sunriseLocalTime)
        assertNotNull(result.sunsetLocalTime)
    }

    @Test
    fun sunriseOccursBeforeSunset() {
        val result = SunriseSunsetCalculator.calculate(
            utcMillis = utcTimestamp(2027, 1, 2),
            latitude = 12.2958,
            longitude = 76.6394,
            timeZoneId = "Asia/Kolkata"
        )

        assertTrue(
            result.sunriseUtcMillis!! < result.sunsetUtcMillis!!
        )
    }

    @Test
    fun eventsBelongToRequestedLocalDate() {
        val result = SunriseSunsetCalculator.calculate(
            utcMillis = utcTimestamp(2027, 1, 2),
            latitude = 12.2958,
            longitude = 76.6394,
            timeZoneId = "Asia/Kolkata"
        )

        val formatter = SimpleDateFormat(
            "yyyy-MM-dd",
            Locale.US
        ).apply {
            timeZone = TimeZone.getTimeZone("Asia/Kolkata")
        }

        assertEquals(
            "2027-01-02",
            formatter.format(Date(result.sunriseUtcMillis!!))
        )

        assertEquals(
            "2027-01-02",
            formatter.format(Date(result.sunsetUtcMillis!!))
        )
    }

    @Test
    fun differentLocationsProduceDifferentSolarTimes() {
        val timestamp = utcTimestamp(2027, 1, 2)

        val mysuru = SunriseSunsetCalculator.calculate(
            timestamp,
            12.2958,
            76.6394,
            "Asia/Kolkata"
        )

        val delhi = SunriseSunsetCalculator.calculate(
            timestamp,
            28.6139,
            77.2090,
            "Asia/Kolkata"
        )

        assertTrue(
            mysuru.sunriseUtcMillis != delhi.sunriseUtcMillis
        )
    }

    @Test
    fun resultContainsRequestedDate() {
        val result = SunriseSunsetCalculator.calculate(
            utcMillis = utcTimestamp(2027, 1, 2),
            latitude = 12.2958,
            longitude = 76.6394,
            timeZoneId = "Asia/Kolkata"
        )

        assertEquals("2027-01-02", result.date)
    }

    @Test(expected = IllegalArgumentException::class)
    fun invalidLatitudeIsRejected() {
        SunriseSunsetCalculator.calculate(
            utcTimestamp(2027, 1, 2),
            95.0,
            76.6394,
            "Asia/Kolkata"
        )
    }

    @Test(expected = IllegalArgumentException::class)
    fun invalidLongitudeIsRejected() {
        SunriseSunsetCalculator.calculate(
            utcTimestamp(2027, 1, 2),
            12.2958,
            190.0,
            "Asia/Kolkata"
        )
    }

    @Test(expected = IllegalArgumentException::class)
    fun invalidTimezoneIsRejected() {
        SunriseSunsetCalculator.calculate(
            utcTimestamp(2027, 1, 2),
            12.2958,
            76.6394,
            "Invalid/Timezone"
        )
    }

    @Test
    fun polarWinterCanReturnNoSunriseOrSunset() {
        val result = SunriseSunsetCalculator.calculate(
            utcMillis = utcTimestamp(2027, 12, 21),
            latitude = 89.0,
            longitude = 0.0,
            timeZoneId = "UTC"
        )

        assertNull(result.sunriseUtcMillis)
        assertNull(result.sunsetUtcMillis)
    }
}
