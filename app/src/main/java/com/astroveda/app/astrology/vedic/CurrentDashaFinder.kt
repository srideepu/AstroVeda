
package com.astroveda.app.astrology.vedic

data class CurrentDashaResult(
    val checkedUtcMillis: Long,
    val mahadasha: MahadashaPeriod,
    val antardasha: AntardashaPeriod,
    val mahadashaDaysRemaining: Long,
    val antardashaDaysRemaining: Long
)

object CurrentDashaFinder {

    private const val MILLIS_PER_DAY = 86_400_000L

    /**
     * Finds the Mahadasha and Antardasha active at a given instant.
     *
     * Period start is inclusive and period end is exclusive.
     * Returns null if the requested instant is outside the
     * calculated Dasha timeline.
     */
    fun find(
        dasha: VimshottariDashaResult,
        checkedUtcMillis: Long
    ): CurrentDashaResult? {

        val mahadasha = dasha.mahadashas.firstOrNull {
            checkedUtcMillis >= it.startUtcMillis &&
                checkedUtcMillis < it.endUtcMillis
        } ?: return null

        val antardasha = mahadasha.antardashas.firstOrNull {
            checkedUtcMillis >= it.startUtcMillis &&
                checkedUtcMillis < it.endUtcMillis
        } ?: return null

        return CurrentDashaResult(
            checkedUtcMillis = checkedUtcMillis,
            mahadasha = mahadasha,
            antardasha = antardasha,
            mahadashaDaysRemaining = daysRemaining(
                checkedUtcMillis,
                mahadasha.endUtcMillis
            ),
            antardashaDaysRemaining = daysRemaining(
                checkedUtcMillis,
                antardasha.endUtcMillis
            )
        )
    }

    private fun daysRemaining(
        fromUtcMillis: Long,
        endUtcMillis: Long
    ): Long {
        val remainingMillis = endUtcMillis - fromUtcMillis

        return if (remainingMillis <= 0L) {
            0L
        } else {
            (remainingMillis + MILLIS_PER_DAY - 1L) /
                MILLIS_PER_DAY
        }
    }
}
