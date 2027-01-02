
package com.astroveda.app.astrology.vedic

import com.astroveda.app.astrology.astronomy.EphemerisEngine
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

data class PanchangResult(
    val date: String,
    val vara: String,
    val tithi: String,
    val paksha: String,
    val nakshatra: String,
    val nakshatraPada: Int,
    val yoga: String,
    val karana: String,
    val sunLongitude: Double,
    val moonLongitude: Double
)

object PanchangCalculator {

    private const val DEGREES_PER_TITHI = 12.0
    private const val DEGREES_PER_KARANA = 6.0
    private const val DEGREES_PER_YOGA = 360.0 / 27.0
    private const val DEGREES_PER_NAKSHATRA = 360.0 / 27.0

    private val tithiNames = listOf(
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
        "Purnima"
    )

    private val nakshatraNames = listOf(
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

    private val yogaNames = listOf(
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

    private val repeatingKaranas = listOf(
        "Bava",
        "Balava",
        "Kaulava",
        "Taitila",
        "Garaja",
        "Vanija",
        "Vishti"
    )

    private val fixedKaranas = listOf(
        "Kimstughna",
        "Shakuni",
        "Chatushpada",
        "Naga"
    )

    fun calculate(
        utcMillis: Long,
        timeZoneId: String
    ): PanchangResult {

        require(TimeZone.getAvailableIDs().contains(timeZoneId)) {
            "Invalid time-zone ID: $timeZoneId"
        }

        val positions = EphemerisEngine.calculateAll(utcMillis)

        val sun = positions.firstOrNull { it.name == "Sun" }
            ?: error("Sun position is unavailable")

        val moon = positions.firstOrNull { it.name == "Moon" }
            ?: error("Moon position is unavailable")

        return calculateFromLongitudes(
            utcMillis = utcMillis,
            timeZoneId = timeZoneId,
            sunLongitude = sun.siderealLongitude,
            moonLongitude = moon.siderealLongitude
        )
    }

    internal fun calculateFromLongitudes(
        utcMillis: Long,
        timeZoneId: String,
        sunLongitude: Double,
        moonLongitude: Double
    ): PanchangResult {

        require(TimeZone.getAvailableIDs().contains(timeZoneId)) {
            "Invalid time-zone ID: $timeZoneId"
        }

        require(sunLongitude.isFinite()) {
            "Sun longitude must be finite"
        }

        require(moonLongitude.isFinite()) {
            "Moon longitude must be finite"
        }

        val timeZone = TimeZone.getTimeZone(timeZoneId)

        val normalizedSun = normalize(sunLongitude)
        val normalizedMoon = normalize(moonLongitude)

        val elongation = normalize(
            normalizedMoon - normalizedSun
        )

        val tithiIndex = (
            elongation / DEGREES_PER_TITHI
        ).toInt().coerceIn(0, 29)

        val paksha = if (tithiIndex < 15) {
            "Shukla Paksha"
        } else {
            "Krishna Paksha"
        }

        val tithiName = when (tithiIndex) {
            14 -> "Purnima"
            29 -> "Amavasya"
            else -> tithiNames[tithiIndex % 15]
        }

        val nakshatraPosition =
            normalizedMoon / DEGREES_PER_NAKSHATRA

        val nakshatraIndex =
            nakshatraPosition.toInt().coerceIn(0, 26)

        val positionWithinNakshatra =
            normalizedMoon % DEGREES_PER_NAKSHATRA

        val nakshatraPada = (
            positionWithinNakshatra /
                (DEGREES_PER_NAKSHATRA / 4.0)
            ).toInt().coerceIn(0, 3) + 1

        val yogaLongitude = normalize(
            normalizedSun + normalizedMoon
        )

        val yogaIndex = (
            yogaLongitude / DEGREES_PER_YOGA
        ).toInt().coerceIn(0, 26)

        val karanaIndex = (
            elongation / DEGREES_PER_KARANA
        ).toInt().coerceIn(0, 59)

        val calendar = Calendar.getInstance(timeZone).apply {
            timeInMillis = utcMillis
        }

        val vara = when (calendar.get(Calendar.DAY_OF_WEEK)) {
            Calendar.SUNDAY -> "Ravivara"
            Calendar.MONDAY -> "Somavara"
            Calendar.TUESDAY -> "Mangalavara"
            Calendar.WEDNESDAY -> "Budhavara"
            Calendar.THURSDAY -> "Guruvara"
            Calendar.FRIDAY -> "Shukravara"
            Calendar.SATURDAY -> "Shanivara"
            else -> error("Unable to determine weekday")
        }

        val dateFormatter = SimpleDateFormat(
            "yyyy-MM-dd",
            Locale.US
        ).apply {
            this.timeZone = timeZone
        }

        return PanchangResult(
            date = dateFormatter.format(Date(utcMillis)),
            vara = vara,
            tithi = tithiName,
            paksha = paksha,
            nakshatra = nakshatraNames[nakshatraIndex],
            nakshatraPada = nakshatraPada,
            yoga = yogaNames[yogaIndex],
            karana = getKaranaName(karanaIndex),
            sunLongitude = normalizedSun,
            moonLongitude = normalizedMoon
        )
    }

    private fun getKaranaName(index: Int): String {
        return when (index) {
            0 -> fixedKaranas[0]

            in 1..56 -> repeatingKaranas[
                (index - 1) % repeatingKaranas.size
            ]

            57 -> fixedKaranas[1]
            58 -> fixedKaranas[2]
            59 -> fixedKaranas[3]

            else -> error("Invalid Karana index")
        }
    }

    private fun normalize(angle: Double): Double {
        return ((angle % 360.0) + 360.0) % 360.0
    }
}
