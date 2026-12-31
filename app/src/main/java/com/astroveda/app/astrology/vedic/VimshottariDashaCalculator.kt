
package com.astroveda.app.astrology.vedic

data class DashaLord(
    val name: String,
    val durationYears: Double
)

data class AntardashaPeriod(
    val lord: DashaLord,
    val startUtcMillis: Long,
    val endUtcMillis: Long
)

data class MahadashaPeriod(
    val lord: DashaLord,
    val startUtcMillis: Long,
    val endUtcMillis: Long,
    val durationYears: Double,
    val antardashas: List<AntardashaPeriod>
)

data class VimshottariDashaResult(
    val birthUtcMillis: Long,
    val moonSiderealLongitude: Double,
    val nakshatra: NakshatraResult,
    val startingDashaLord: DashaLord,
    val firstMahadashaBalanceYears: Double,
    val mahadashas: List<MahadashaPeriod>
)

object VimshottariDashaCalculator {

    private const val DAYS_PER_YEAR = 365.2425
    private const val MILLIS_PER_DAY = 86_400_000.0
    private const val TOTAL_DASHA_YEARS = 120.0

    private val lords = listOf(
        DashaLord("Ketu", 7.0),
        DashaLord("Venus", 20.0),
        DashaLord("Sun", 6.0),
        DashaLord("Moon", 10.0),
        DashaLord("Mars", 7.0),
        DashaLord("Rahu", 18.0),
        DashaLord("Jupiter", 16.0),
        DashaLord("Saturn", 19.0),
        DashaLord("Mercury", 17.0)
    )

    init {
        require(
            lords.sumOf { it.durationYears } == TOTAL_DASHA_YEARS
        )
    }

    fun calculate(
        birthUtcMillis: Long,
        moonSiderealLongitude: Double
    ): VimshottariDashaResult {

        require(moonSiderealLongitude.isFinite()) {
            "Moon longitude must be a valid number"
        }

        val normalizedLongitude =
            normalize(moonSiderealLongitude)

        val nakshatra =
            NakshatraCalculator.calculate(normalizedLongitude)

        val startingLordIndex =
            (nakshatra.number - 1) % lords.size

        val startingLord = lords[startingLordIndex]

        // Fraction of the birth Nakshatra already completed.
        val elapsedFraction =
            nakshatra.percentageCompleted / 100.0

        val remainingFraction =
            1.0 - elapsedFraction

        val balanceYears =
            startingLord.durationYears * remainingFraction

        // The theoretical Mahadasha began before birth.
        val elapsedYears =
            startingLord.durationYears * elapsedFraction

        val theoreticalFirstStart =
            birthUtcMillis - yearsToMillis(elapsedYears)

        val firstEnd =
            birthUtcMillis + yearsToMillis(balanceYears)

        val periods = mutableListOf<MahadashaPeriod>()

        var currentStart = birthUtcMillis

        for (offset in 0 until lords.size) {

            val lordIndex =
                (startingLordIndex + offset) % lords.size

            val lord = lords[lordIndex]

            val fullDurationYears = lord.durationYears

            val periodStart =
                if (offset == 0) birthUtcMillis else currentStart

            val periodEnd =
                if (offset == 0) {
                    firstEnd
                } else {
                    periodStart + yearsToMillis(fullDurationYears)
                }

            val antardashaBaseStart =
                if (offset == 0) {
                    theoreticalFirstStart
                } else {
                    periodStart
                }

            val antardashas = buildAntardashas(
                mahadashaLordIndex = lordIndex,
                mahadashaFullYears = fullDurationYears,
                theoreticalStartUtcMillis = antardashaBaseStart,
                visibleStartUtcMillis = periodStart,
                mahadashaEndUtcMillis = periodEnd
            )

            periods.add(
                MahadashaPeriod(
                    lord = lord,
                    startUtcMillis = periodStart,
                    endUtcMillis = periodEnd,
                    durationYears = if (offset == 0) {
                        balanceYears
                    } else {
                        fullDurationYears
                    },
                    antardashas = antardashas
                )
            )

            currentStart = periodEnd
        }

        return VimshottariDashaResult(
            birthUtcMillis = birthUtcMillis,
            moonSiderealLongitude = normalizedLongitude,
            nakshatra = nakshatra,
            startingDashaLord = startingLord,
            firstMahadashaBalanceYears = balanceYears,
            mahadashas = periods
        )
    }

    private fun buildAntardashas(
        mahadashaLordIndex: Int,
        mahadashaFullYears: Double,
        theoreticalStartUtcMillis: Long,
        visibleStartUtcMillis: Long,
        mahadashaEndUtcMillis: Long
    ): List<AntardashaPeriod> {

        val result = mutableListOf<AntardashaPeriod>()

        var currentStart = theoreticalStartUtcMillis

        for (offset in lords.indices) {

            val antardashaLordIndex =
                (mahadashaLordIndex + offset) % lords.size

            val antardashaLord = lords[antardashaLordIndex]

            val durationYears =
                mahadashaFullYears *
                    antardashaLord.durationYears /
                    TOTAL_DASHA_YEARS

            val calculatedEnd =
                if (offset == lords.lastIndex) {
                    theoreticalStartUtcMillis +
                        yearsToMillis(mahadashaFullYears)
                } else {
                    currentStart + yearsToMillis(durationYears)
                }

            // Include only Antardashas that have not ended by birth.
            if (calculatedEnd > visibleStartUtcMillis) {

                result.add(
                    AntardashaPeriod(
                        lord = antardashaLord,
                        startUtcMillis = maxOf(
                            currentStart,
                            visibleStartUtcMillis
                        ),
                        endUtcMillis = minOf(
                            calculatedEnd,
                            mahadashaEndUtcMillis
                        )
                    )
                )
            }

            currentStart = calculatedEnd
        }

        return result
    }

    private fun yearsToMillis(years: Double): Long {
        return (years * DAYS_PER_YEAR * MILLIS_PER_DAY).toLong()
    }

    private fun normalize(angle: Double): Double {
        val result = angle % 360.0
        return if (result < 0.0) result + 360.0 else result
    }
}
