
package com.astroveda.app.astrology.astronomy

import org.junit.Assert.assertEquals
import org.junit.Test

class LunarNodeSwissBenchmarkTest {

    /*
     * Reference generated using:
     * Swiss Ephemeris 2.10.03
     * Moshier fallback
     * SE_SIDM_LAHIRI
     * SE_MEAN_NODE
     *
     * JD values are TT.
     * Longitudes are sidereal degrees.
     */

    private data class Reference(
        val julianDayTt: Double,
        val rahu: Double
    )

    private val references = listOf(
        Reference(
            2451545.0007428704,
            101.1874233527937
        ),
        Reference(
            2460310.500800741,
            356.6860490815085
        ),
        Reference(
            2460483.000800741,
            347.5449312160671
        ),
        Reference(
            2461405.500800741,
            298.659823968167
        )
    )

    @Test
    fun meanRahuMatchesSwissEphemeris() {

        val toleranceDegrees = 0.2 / 3600.0

        references.forEach { reference ->

            val result =
                LunarNodeCalculator.calculate(
                    reference.julianDayTt
                )

            val difference = angularDifference(
                result.rahuSiderealLongitude,
                reference.rahu
            )

            assertEquals(
                "Rahu mismatch at JD ${reference.julianDayTt}",
                0.0,
                difference,
                toleranceDegrees
            )
        }
    }

    @Test
    fun meanKetuMatchesOppositeSwissNode() {

        val toleranceDegrees = 0.2 / 3600.0

        references.forEach { reference ->

            val result =
                LunarNodeCalculator.calculate(
                    reference.julianDayTt
                )

            val expectedKetu =
                normalize(reference.rahu + 180.0)

            val difference = angularDifference(
                result.ketuSiderealLongitude,
                expectedKetu
            )

            assertEquals(
                "Ketu mismatch at JD ${reference.julianDayTt}",
                0.0,
                difference,
                toleranceDegrees
            )
        }
    }

    private fun angularDifference(
        first: Double,
        second: Double
    ): Double {
        val difference =
            kotlin.math.abs(first - second) % 360.0

        return minOf(difference, 360.0 - difference)
    }

    private fun normalize(angle: Double): Double {
        return ((angle % 360.0) + 360.0) % 360.0
    }
}
