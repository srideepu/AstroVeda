
package com.astroveda.app.astrology.vedic

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar
import java.util.TimeZone

class PanchangCalculatorTest {

    private val testDate = Calendar.getInstance(
        TimeZone.getTimeZone("UTC")
    ).apply {
        clear()
        set(2027, Calendar.JANUARY, 2, 12, 0, 0)
    }.timeInMillis

    private fun calculate(
        sunLongitude: Double,
        moonLongitude: Double
    ): PanchangResult {
        return PanchangCalculator.calculateFromLongitudes(
            utcMillis = testDate,
            timeZoneId = "Asia/Kolkata",
            sunLongitude = sunLongitude,
            moonLongitude = moonLongitude
        )
    }

    @Test
    fun all30TithiPositionsAreCorrect() {

        val expectedTithis = listOf(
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
            "Amavasya"
        )

        for (index in 0 until 30) {
            val moonLongitude = index * 12.0 + 6.0

            val result = calculate(
                sunLongitude = 0.0,
                moonLongitude = moonLongitude
            )

            assertEquals(
                "Incorrect Tithi at position $index",
                expectedTithis[index],
                result.tithi
            )

            val expectedPaksha = if (index < 15) {
                "Shukla Paksha"
            } else {
                "Krishna Paksha"
            }

            assertEquals(
                "Incorrect Paksha at position $index",
                expectedPaksha,
                result.paksha
            )
        }
    }

    @Test
    fun all27NakshatrasAreCorrect() {

        val expectedNakshatras = listOf(
            "Ashwini",
            "Bharani",
            "Krittika",
            "Rohini",
            "Mrigashira",
            "Ardra",
            "Punarvasu",
            "Pushya",
            "Ashlesha",
            "Magha",
            "Purva Phalguni",
            "Uttara Phalguni",
            "Hasta",
            "Chitra",
            "Swati",
            "Vishakha",
            "Anuradha",
            "Jyeshtha",
            "Mula",
            "Purva Ashadha",
            "Uttara Ashadha",
            "Shravana",
            "Dhanishta",
            "Shatabhisha",
            "Purva Bhadrapada",
            "Uttara Bhadrapada",
            "Revati"
        )

        val segment = 360.0 / 27.0

        for (index in 0 until 27) {
            val moonLongitude = (index + 0.5) * segment

            val result = calculate(
                sunLongitude = 0.0,
                moonLongitude = moonLongitude
            )

            assertEquals(
                "Incorrect Nakshatra at position $index",
                expectedNakshatras[index],
                result.nakshatra
            )
        }
    }

    @Test
    fun all108NakshatraPadasAreCorrect() {

        val segment = 360.0 / 27.0
        val padaSize = segment / 4.0

        for (nakshatraIndex in 0 until 27) {
            for (pada in 1..4) {

                val moonLongitude =
                    nakshatraIndex * segment +
                    (pada - 0.5) * padaSize

                val result = calculate(
                    sunLongitude = 0.0,
                    moonLongitude = moonLongitude
                )

                assertEquals(
                    "Incorrect Nakshatra index $nakshatraIndex, Pada $pada",
                    pada,
                    result.nakshatraPada
                )
            }
        }
    }

    @Test
    fun all27YogaPositionsAreCorrect() {

        val expectedYogas = listOf(
            "Vishkambha",
            "Priti",
            "Ayushman",
            "Saubhagya",
            "Shobhana",
            "Atiganda",
            "Sukarma",
            "Dhriti",
            "Shula",
            "Ganda",
            "Vriddhi",
            "Dhruva",
            "Vyaghata",
            "Harshana",
            "Vajra",
            "Siddhi",
            "Vyatipata",
            "Variyana",
            "Parigha",
            "Shiva",
            "Siddha",
            "Sadhya",
            "Shubha",
            "Shukla",
            "Brahma",
            "Indra",
            "Vaidhriti"
        )

        val segment = 360.0 / 27.0

        for (index in 0 until 27) {
            val sunLongitude = (index + 0.5) * segment

            val result = calculate(
                sunLongitude = sunLongitude,
                moonLongitude = 0.0
            )

            assertEquals(
                "Incorrect Yoga at position $index",
                expectedYogas[index],
                result.yoga
            )
        }
    }

    @Test
    fun all60KaranaPositionsAreCorrect() {

        val repeatingKaranas = listOf(
            "Bava",
            "Balava",
            "Kaulava",
            "Taitila",
            "Garaja",
            "Vanija",
            "Vishti"
        )

        val expectedKaranas = mutableListOf<String>()

        expectedKaranas.add("Kimstughna")

        repeat(8) {
            expectedKaranas.addAll(repeatingKaranas)
        }

        expectedKaranas.add("Shakuni")
        expectedKaranas.add("Chatushpada")
        expectedKaranas.add("Naga")

        assertEquals(60, expectedKaranas.size)

        for (index in 0 until 60) {
            val moonLongitude = index * 6.0 + 3.0

            val result = calculate(
                sunLongitude = 0.0,
                moonLongitude = moonLongitude
            )

            assertEquals(
                "Incorrect Karana at position $index",
                expectedKaranas[index],
                result.karana
            )
        }
    }

    @Test
    fun longitudeValuesAreNormalized() {

        val result = calculate(
            sunLongitude = 370.0,
            moonLongitude = 380.0
        )

        assertEquals(10.0, result.sunLongitude, 0.000001)
        assertEquals(20.0, result.moonLongitude, 0.000001)
    }

    @Test
    fun calculatedDateAndWeekdayAreCorrect() {

        val result = calculate(
            sunLongitude = 100.0,
            moonLongitude = 150.0
        )

        assertEquals("2027-01-02", result.date)
        assertEquals("Shanivara", result.vara)
    }

    @Test
    fun allCalculatedLongitudesRemainInValidRange() {

        val result = calculate(
            sunLongitude = 725.0,
            moonLongitude = -20.0
        )

        assertTrue(result.sunLongitude >= 0.0)
        assertTrue(result.sunLongitude < 360.0)

        assertTrue(result.moonLongitude >= 0.0)
        assertTrue(result.moonLongitude < 360.0)
    }

    @Test(expected = IllegalArgumentException::class)
    fun infiniteSunLongitudeIsRejected() {

        calculate(
            sunLongitude = Double.POSITIVE_INFINITY,
            moonLongitude = 100.0
        )
    }

    @Test(expected = IllegalArgumentException::class)
    fun invalidTimezoneIsRejected() {

        PanchangCalculator.calculateFromLongitudes(
            utcMillis = testDate,
            timeZoneId = "Invalid/Timezone",
            sunLongitude = 100.0,
            moonLongitude = 150.0
        )
    }
}
