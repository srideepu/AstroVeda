package com.astroveda.app.astrology.vedic

import kotlin.math.cos
import kotlin.math.sin

data class NutationResult(
    val longitudeArcSeconds: Double,
    val obliquityArcSeconds: Double
)

object NutationCalculator {

    private const val ARC_SECONDS_PER_CIRCLE = 1296000.0

    private data class Term(
        val l: Int,
        val lp: Int,
        val f: Int,
        val d: Int,
        val omega: Int,
        val longitude: Double,
        val longitudeT: Double,
        val obliquity: Double,
        val obliquityT: Double
    )

    // Ten largest terms from the IAU 1980 series.
    // Coefficients are in 0.1 milliarcseconds.
    private val terms = listOf(
        Term(0, 0, 0, 0, 1, -171996.0, -174.2, 92025.0, 8.9),
        Term(0, 0, 0, 0, 2, 2062.0, 0.2, -895.0, 0.5),
        Term(0, 0, 2, -2, 2, -13187.0, -1.6, 5736.0, -3.1),
        Term(0, 1, 0, 0, 0, 1426.0, -3.4, 54.0, -0.1),
        Term(0, 1, 2, -2, 2, -517.0, 1.2, 224.0, -0.6),
        Term(0, -1, 2, -2, 2, 217.0, -0.5, -95.0, 0.3),
        Term(0, 0, 2, -2, 1, 129.0, 0.1, -70.0, 0.0),
        Term(0, 0, 2, 0, 2, -2274.0, -0.2, 977.0, -0.5),
        Term(1, 0, 0, 0, 0, 712.0, 0.1, -7.0, 0.0),
        Term(0, 0, 2, 0, 1, -386.0, -0.4, 200.0, 0.0)
    )

    /**
     * Calculates an abbreviated IAU 1980 nutation.
     *
     * @param julianDayTt Julian day in Terrestrial Time (TT).
     */
    fun calculate(julianDayTt: Double): NutationResult {

        require(julianDayTt.isFinite()) {
            "Julian day must be a valid number"
        }

        val t = (julianDayTt - 2451545.0) / 36525.0

        val l = argument(
            485866.733,
            715922.633,
            31.310,
            0.064,
            1325.0,
            t
        )

        val lp = argument(
            1287099.804,
            1292581.224,
            -0.577,
            -0.012,
            99.0,
            t
        )

        val f = argument(
            335778.877,
            295263.137,
            -13.257,
            0.011,
            1342.0,
            t
        )

        val d = argument(
            1072261.307,
            1105601.328,
            -6.891,
            0.019,
            1236.0,
            t
        )

        val omega = argument(
            450160.280,
            -482890.539,
            7.455,
            0.008,
            -5.0,
            t
        )

        var deltaPsi = 0.0
        var deltaEpsilon = 0.0

        for (term in terms) {

            val angle =
                term.l * l +
                term.lp * lp +
                term.f * f +
                term.d * d +
                term.omega * omega

            val longitudeCoefficient =
                term.longitude + term.longitudeT * t

            val obliquityCoefficient =
                term.obliquity + term.obliquityT * t

            deltaPsi += longitudeCoefficient * sin(angle)
            deltaEpsilon += obliquityCoefficient * cos(angle)
        }

        // Convert 0.1 milliarcseconds to arcseconds.
        return NutationResult(
            longitudeArcSeconds = deltaPsi / 10000.0,
            obliquityArcSeconds = deltaEpsilon / 10000.0
        )
    }

    private fun argument(
        constant: Double,
        linear: Double,
        quadratic: Double,
        cubic: Double,
        extraCycles: Double,
        t: Double
    ): Double {

        val arcSeconds =
            constant +
            linear * t +
            quadratic * t * t +
            cubic * t * t * t +
            (extraCycles * t % 1.0) * ARC_SECONDS_PER_CIRCLE

        val normalized =
            ((arcSeconds % ARC_SECONDS_PER_CIRCLE) +
                ARC_SECONDS_PER_CIRCLE) % ARC_SECONDS_PER_CIRCLE

        return Math.toRadians(normalized / 3600.0)
    }
}
