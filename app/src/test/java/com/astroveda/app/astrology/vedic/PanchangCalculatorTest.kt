
package com.astroveda.app.astrology.vedic

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar
import java.util.TimeZone

class PanchangCalculatorTest {

    private fun utcTimestamp(
        year: Int,
        month: Int,
        day: Int,
        hour: Int
    ): Long {
        return Calendar.getInstance(
            TimeZone.getTimeZone("UTC")
        ).apply {
            clear()
            set(year, month - 1, day, hour, 0, 0)
        }.timeInMillis
    }

    @Test
    fun calculationReturnsValidPanchangDetails() {
        val result = PanchangCalculator.calculate(
            utcTimestamp(2027, 1, 2, 12),
            "Asia/Kolkata"
        )

        assertTrue(result.date.isNotBlank())
        assertTrue(result.vara.isNotBlank())
        assertTrue(result.tithi.isNotBlank())
        assertTrue(result.paksha.isNotBlank())
        assertTrue(result.nakshatra.isNotBlank())
        assertTrue(result.yoga.isNotBlank())
        assertTrue(result.karana.isNotBlank())
    }

    @Test
    fun tithiAndPakshaAreValid() {
        val result = PanchangCalculator.calculate(
            utcTimestamp(2027, 1, 2, 12),
            "Asia/Kolkata"
        )

        val validTithis = setOf(
            "Pratipada",
            "Dwitiya",
            "Tritiya",
            "Chaturthi",
            "Panchami",
            "Shashthi",
            "Saptami",
            "Ashtami",
            "Navami",
            "Dashami",
            "Ekadashi",
            "Dwadashi",
            "Trayodashi",
            "Chaturdashi",
            "Purnima",
            "Amavasya"
        )

        assertTrue(result.tithi in validTithis)

        assertTrue(
            result.paksha == "Shukla Paksha" ||
                result.paksha == "Krishna Paksha"
        )
    }

    @Test
    fun nakshatraPadaIsWithinValidRange() {
        val result = PanchangCalculator.calculate(
            utcTimestamp(2027, 1, 2, 12),
            "Asia/Kolkata"
        )

        assertTrue(result.nakshatra.isNotBlank())
        assertTrue(result.nakshatraPada in 1..4)
    }

    @Test
    fun yogaAndKaranaAreValid() {
        val result = PanchangCalculator.calculate(
            utcTimestamp(2027, 1, 2, 12),
            "Asia/Kolkata"
        )

        assertTrue(result.yoga.isNotBlank())

        val validKaranas = setOf(
            "Bava",
            "Balava",
            "Kaulava",
            "Taitila",
            "Garaja",
            "Vanija",
            "Vishti",
            "Kimstughna",
            "Shakuni",
            "Chatushpada",
            "Naga"
        )

        assertTrue(result.karana in validKaranas)
    }

    @Test
    fun weekdayUsesSelectedTimezone() {
        val timestamp = utcTimestamp(2027, 1, 2, 2)

        val indiaResult = PanchangCalculator.calculate(
            timestamp,
            "Asia/Kolkata"
        )

        val americaResult = PanchangCalculator.calculate(
            timestamp,
            "America/Los_Angeles"
        )

        assertEquals("Shanivara", indiaResult.vara)
        assertEquals("Shukravara", americaResult.vara)

        assertEquals("2027-01-02", indiaResult.date)
        assertEquals("2027-01-01", americaResult.date)
    }

    @Test
    fun longitudesAreWithinValidRange() {
        val result = PanchangCalculator.calculate(
            utcTimestamp(2027, 1, 2, 12),
            "Asia/Kolkata"
        )

        assertTrue(result.sunLongitude >= 0.0)
        assertTrue(result.sunLongitude < 360.0)

        assertTrue(result.moonLongitude >= 0.0)
        assertTrue(result.moonLongitude < 360.0)
    }

    @Test
    fun calculationIsDeterministic() {
        val timestamp = utcTimestamp(2027, 1, 2, 12)

        val first = PanchangCalculator.calculate(
            timestamp,
            "Asia/Kolkata"
        )

        val second = PanchangCalculator.calculate(
            timestamp,
            "Asia/Kolkata"
        )

        assertEquals(first, second)
    }

    @Test(expected = IllegalArgumentException::class)
    fun invalidTimezoneIsRejected() {
        PanchangCalculator.calculate(
            utcTimestamp(2027, 1, 2, 12),
            "Invalid/Timezone"
        )
    }
}
