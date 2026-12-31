
package com.astroveda.app.astrology.vedic

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DashaTimelineFormatterTest {

    private val start = 946684800000L

    @Test
    fun formatsDateInIndianTimeZone() {
        val result = DashaTimelineFormatter.formatDate(
            start,
            "Asia/Kolkata"
        )

        assertEquals("01 Jan 2000", result)
    }

    @Test
    fun formatsDateInUtc() {
        val result = DashaTimelineFormatter.formatDate(
            start,
            "UTC"
        )

        assertEquals("01 Jan 2000", result)
    }

    @Test
    fun formatsOneCalendarYear() {
        val result = DashaTimelineFormatter.formatDuration(
            start,
            start + 365L * 86_400_000L + 86_400_000L,
            "UTC"
        )

        assertTrue(result.startsWith("1 year"))
    }

    @Test
    fun formatsZeroDuration() {
        val result = DashaTimelineFormatter.formatDuration(
            start,
            start,
            "UTC"
        )

        assertEquals("0 days", result)
    }

    @Test
    fun formatsDaysOnly() {
        val result = DashaTimelineFormatter.formatDuration(
            start,
            start + 3L * 86_400_000L,
            "UTC"
        )

        assertEquals("3 days", result)
    }

    @Test
    fun formatsMonthsAndDays() {
        val result = DashaTimelineFormatter.formatDuration(
            start,
            start + 40L * 86_400_000L,
            "UTC"
        )

        assertTrue(result.contains("month"))
        assertTrue(result.contains("day"))
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsEndDateBeforeStartDate() {
        DashaTimelineFormatter.formatDuration(
            start,
            start - 1L,
            "UTC"
        )
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsUnknownTimeZone() {
        DashaTimelineFormatter.formatDate(
            start,
            "Unknown/Invalid"
        )
    }

    @Test
    fun formatsMahadashaAndAntardashaTimeline() {
        val dasha = VimshottariDashaCalculator.calculate(
            birthUtcMillis = start,
            moonSiderealLongitude = 0.0
        )

        val result = DashaTimelineFormatter.formatMahadasha(
            dasha.mahadashas.first(),
            "Asia/Kolkata"
        )

        assertEquals("Ketu", result.lordName)
        assertTrue(result.startDate.isNotBlank())
        assertTrue(result.endDate.isNotBlank())
        assertEquals(9, result.antardashas.size)
        assertEquals("Ketu", result.antardashas.first().lordName)
    }

    @Test
    fun formatsCurrentDashaInformation() {
        val dasha = VimshottariDashaCalculator.calculate(
            birthUtcMillis = start,
            moonSiderealLongitude = 0.0
        )

        val current = CurrentDashaFinder.find(
            dasha,
            start
        )!!

        val result = DashaTimelineFormatter.formatCurrentDasha(
            current,
            "Asia/Kolkata"
        )

        assertEquals("Ketu", result.mahadashaLord)
        assertEquals("Ketu", result.antardashaLord)
        assertTrue(result.mahadashaRemaining.isNotBlank())
        assertTrue(result.antardashaRemaining.isNotBlank())
    }
}
