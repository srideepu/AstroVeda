
package com.astroveda.app.astrology.vedic

data class AntardashaPeriod(
    val mahadashaLord: String,
    val antardashaLord: String,
    val durationYears: Double,
    val startUtcMillis: Long,
    val endUtcMillis: Long
)

object VimshottariAntardashaCalculator {

    private data class DashaLord(
        val name: String,
        val years: Double
    )

    private val sequence = listOf(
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

    private const val TOTAL_DASHA_YEARS = 120.0

    /**
     * Calculates all nine Antardashas within one Mahadasha.
     *
     * Each Antardasha duration is proportional to:
     * Mahadasha duration × Antardasha lord years / 120.
     */
    fun calculate(
        mahadasha: MahadashaPeriod
    ): List<AntardashaPeriod> {

        require(mahadasha.startUtcMillis < mahadasha.endUtcMillis) {
            "Mahadasha end must be after its start"
        }

        require(
            mahadasha.durationYears.isFinite() &&
                mahadasha.durationYears > 0.0
        ) {
            "Mahadasha duration must be positive"
        }

        val startingIndex = sequence.indexOfFirst {
            it.name.equals(mahadasha.lord, ignoreCase = true)
        }

        require(startingIndex >= 0) {
            "Unknown Mahadasha lord: ${mahadasha.lord}"
        }

        val totalDurationMillis =
            mahadasha.endUtcMillis - mahadasha.startUtcMillis

        var currentStart = mahadasha.startUtcMillis

        return (0 until 9).map { offset ->

            val subLord = sequence[
                (startingIndex + offset) % sequence.size
            ]

            val durationYears =
                mahadasha.durationYears *
                    subLord.years /
                    TOTAL_DASHA_YEARS

            val end = if (offset == 8) {
                // Ensure the final Antardasha ends exactly
                // at the Mahadasha boundary.
                mahadasha.endUtcMillis
            } else {
                mahadasha.startUtcMillis +
                    (
                        totalDurationMillis *
                            (
                                sequence
                                    .take(offset + 1)
                                    .map { it.years }
                                    .sum() /
                                    TOTAL_DASHA_YEARS
                                )
                        ).toLong()
            }

            val period = AntardashaPeriod(
                mahadashaLord = mahadasha.lord,
                antardashaLord = subLord.name,
                durationYears = durationYears,
                startUtcMillis = currentStart,
                endUtcMillis = end
            )

            currentStart = end

            period
        }
    }
}
