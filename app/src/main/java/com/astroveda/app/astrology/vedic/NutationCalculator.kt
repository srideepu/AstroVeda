package com.astroveda.app.astrology.vedic

import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

data class NutationResult(
    val longitudeArcSeconds: Double,
    val obliquityArcSeconds: Double
)

/*
 * IAU 1980 nutation model.
 *
 * The 106-term coefficient table is derived from ERFA nut80.c.
 *
 * Copyright (C) 2013-2023, NumFOCUS Foundation.
 *
 * Derived, with permission, from the IAU SOFA library.
 *
 * Redistribution and use in source and binary forms, with or
 * without modification, are permitted provided that:
 *
 * 1. Source redistributions retain this copyright notice,
 *    conditions and disclaimer.
 * 2. Binary redistributions reproduce these in documentation
 *    and/or other materials.
 * 3. Neither the names of NumFOCUS, IAU, SOFA nor contributors
 *    may be used to endorse derived products without permission.
 *
 * THIS SOFTWARE IS PROVIDED "AS IS", WITHOUT EXPRESS OR
 * IMPLIED WARRANTIES. IN NO EVENT SHALL THE COPYRIGHT HOLDERS
 * BE LIABLE FOR ANY DAMAGES ARISING FROM ITS USE.
 */
object NutationCalculator {

    private const val ARC_SECONDS_PER_CIRCLE = 1296000.0
    private const val J2000 = 2451545.0
    private const val DAYS_PER_CENTURY = 36525.0

    private data class Term(
        val l: Int,
        val lp: Int,
        val f: Int,
        val d: Int,
        val om: Int,
        val sp: Double,
        val spt: Double,
        val ce: Double,
        val cet: Double
    )

    // Coefficients are in units of 0.1 milliarcseconds.
    // This is the complete 106-term IAU 1980 series.
    private val terms = arrayOf(
        Term(0,0,0,0,1,-171996.0,-174.2,92025.0,8.9),
        Term(0,0,0,0,2,2062.0,0.2,-895.0,0.5),
        Term(-2,0,2,0,1,46.0,0.0,-24.0,0.0),
        Term(2,0,-2,0,0,11.0,0.0,0.0,0.0),
        Term(-2,0,2,0,2,-3.0,0.0,1.0,0.0),
        Term(1,-1,0,-1,0,-3.0,0.0,0.0,0.0),
        Term(0,-2,2,-2,1,-2.0,0.0,1.0,0.0),
        Term(2,0,-2,0,1,1.0,0.0,0.0,0.0),
        Term(0,0,2,-2,2,-13187.0,-1.6,5736.0,-3.1),
        Term(0,1,0,0,0,1426.0,-3.4,54.0,-0.1),

        Term(0,1,2,-2,2,-517.0,1.2,224.0,-0.6),
        Term(0,-1,2,-2,2,217.0,-0.5,-95.0,0.3),
        Term(0,0,2,-2,1,129.0,0.1,-70.0,0.0),
        Term(2,0,0,-2,0,48.0,0.0,1.0,0.0),
        Term(0,0,2,-2,0,-22.0,0.0,0.0,0.0),
        Term(0,2,0,0,0,17.0,-0.1,0.0,0.0),
        Term(0,1,0,0,1,-15.0,0.0,9.0,0.0),
        Term(0,2,2,-2,2,-16.0,0.1,7.0,0.0),
        Term(0,-1,0,0,1,-12.0,0.0,6.0,0.0),
        Term(-2,0,0,2,1,-6.0,0.0,3.0,0.0),

        Term(0,-1,2,-2,1,-5.0,0.0,3.0,0.0),
        Term(2,0,0,-2,1,4.0,0.0,-2.0,0.0),
        Term(0,1,2,-2,1,4.0,0.0,-2.0,0.0),
        Term(1,0,0,-1,0,-4.0,0.0,0.0,0.0),
        Term(2,1,0,-2,0,1.0,0.0,0.0,0.0),
        Term(0,0,-2,2,1,1.0,0.0,0.0,0.0),
        Term(0,1,-2,2,0,-1.0,0.0,0.0,0.0),
        Term(0,1,0,0,2,1.0,0.0,0.0,0.0),
        Term(-1,0,0,1,1,1.0,0.0,0.0,0.0),
        Term(0,1,2,-2,0,-1.0,0.0,0.0,0.0),

        Term(0,0,2,0,2,-2274.0,-0.2,977.0,-0.5),
        Term(1,0,0,0,0,712.0,0.1,-7.0,0.0),
        Term(0,0,2,0,1,-386.0,-0.4,200.0,0.0),
        Term(1,0,2,0,2,-301.0,0.0,129.0,-0.1),
        Term(1,0,0,-2,0,-158.0,0.0,-1.0,0.0),
        Term(-1,0,2,0,2,123.0,0.0,-53.0,0.0),
        Term(0,0,0,2,0,63.0,0.0,-2.0,0.0),
        Term(1,0,0,0,1,63.0,0.1,-33.0,0.0),
        Term(-1,0,0,0,1,-58.0,-0.1,32.0,0.0),
        Term(-1,0,2,2,2,-59.0,0.0,26.0,0.0),

        Term(1,0,2,0,1,-51.0,0.0,27.0,0.0),
        Term(0,0,2,2,2,-38.0,0.0,16.0,0.0),
        Term(2,0,0,0,0,29.0,0.0,-1.0,0.0),
        Term(1,0,2,-2,2,29.0,0.0,-12.0,0.0),
        Term(2,0,2,0,2,-31.0,0.0,13.0,0.0),
        Term(0,0,2,0,0,26.0,0.0,-1.0,0.0),
        Term(-1,0,2,0,1,21.0,0.0,-10.0,0.0),
        Term(-1,0,0,2,1,16.0,0.0,-8.0,0.0),
        Term(1,0,0,-2,1,-13.0,0.0,7.0,0.0),
        Term(-1,0,2,2,1,-10.0,0.0,5.0,0.0),

        Term(1,1,0,-2,0,-7.0,0.0,0.0,0.0),
        Term(0,1,2,0,2,7.0,0.0,-3.0,0.0),
        Term(0,-1,2,0,2,-7.0,0.0,3.0,0.0),
        Term(1,0,2,2,2,-8.0,0.0,3.0,0.0),
        Term(1,0,0,2,0,6.0,0.0,0.0,0.0),
        Term(2,0,2,-2,2,6.0,0.0,-3.0,0.0),
        Term(0,0,0,2,1,-6.0,0.0,3.0,0.0),
        Term(0,0,2,2,1,-7.0,0.0,3.0,0.0),
        Term(1,0,2,-2,1,6.0,0.0,-3.0,0.0),
        Term(0,0,0,-2,1,-5.0,0.0,3.0,0.0),

        Term(1,-1,0,0,0,5.0,0.0,0.0,0.0),
        Term(2,0,2,0,1,-5.0,0.0,3.0,0.0),
        Term(0,1,0,-2,0,-4.0,0.0,0.0,0.0),
        Term(1,0,-2,0,0,4.0,0.0,0.0,0.0),
        Term(0,0,0,1,0,-4.0,0.0,0.0,0.0),
        Term(1,1,0,0,0,-3.0,0.0,0.0,0.0),
        Term(1,0,2,0,0,3.0,0.0,0.0,0.0),
        Term(1,-1,2,0,2,-3.0,0.0,1.0,0.0),
        Term(-1,-1,2,2,2,-3.0,0.0,1.0,0.0),
        Term(-2,0,0,0,1,-2.0,0.0,1.0,0.0),

        Term(3,0,2,0,2,-3.0,0.0,1.0,0.0),
        Term(0,-1,2,2,2,-3.0,0.0,1.0,0.0),
        Term(1,1,2,0,2,2.0,0.0,-1.0,0.0),
        Term(-1,0,2,-2,1,-2.0,0.0,1.0,0.0),
        Term(2,0,0,0,1,2.0,0.0,-1.0,0.0),
        Term(1,0,0,0,2,-2.0,0.0,1.0,0.0),
        Term(3,0,0,0,0,2.0,0.0,0.0,0.0),
        Term(0,0,2,1,2,2.0,0.0,-1.0,0.0),
        Term(-1,0,0,0,2,1.0,0.0,-1.0,0.0),
        Term(1,0,0,-4,0,-1.0,0.0,0.0,0.0),

        Term(-2,0,2,2,2,1.0,0.0,-1.0,0.0),
        Term(-1,0,2,4,2,-2.0,0.0,1.0,0.0),
        Term(2,0,0,-4,0,-1.0,0.0,0.0,0.0),
        Term(1,1,2,-2,2,1.0,0.0,-1.0,0.0),
        Term(1,0,2,2,1,-1.0,0.0,1.0,0.0),
        Term(-2,0,2,4,2,-1.0,0.0,1.0,0.0),
        Term(-1,0,4,0,2,1.0,0.0,0.0,0.0),
        Term(1,-1,0,-2,0,1.0,0.0,0.0,0.0),
        Term(2,0,2,-2,1,1.0,0.0,-1.0,0.0),
        Term(2,0,2,2,2,-1.0,0.0,0.0,0.0),

        Term(1,0,0,2,1,-1.0,0.0,0.0,0.0),
        Term(0,0,4,-2,2,1.0,0.0,0.0,0.0),
        Term(3,0,2,-2,2,1.0,0.0,0.0,0.0),
        Term(1,0,2,-2,0,-1.0,0.0,0.0,0.0),
        Term(0,1,2,0,1,1.0,0.0,0.0,0.0),
        Term(-1,-1,0,2,1,1.0,0.0,0.0,0.0),
        Term(0,0,-2,0,1,-1.0,0.0,0.0,0.0),
        Term(0,0,2,-1,2,-1.0,0.0,0.0,0.0),
        Term(0,1,0,2,0,-1.0,0.0,0.0,0.0),
        Term(1,0,-2,-2,0,-1.0,0.0,0.0,0.0),

        Term(0,-1,2,0,1,-1.0,0.0,0.0,0.0),
        Term(1,1,0,-2,1,-1.0,0.0,0.0,0.0),
        Term(1,0,-2,2,0,-1.0,0.0,0.0,0.0),
        Term(2,0,0,2,0,1.0,0.0,0.0,0.0),
        Term(0,0,2,4,2,-1.0,0.0,0.0,0.0),
        Term(0,1,0,1,0,1.0,0.0,0.0,0.0)
    )

    /**
     * Calculates IAU 1980 nutation.
     *
     * Input is Julian Day in Terrestrial Time (TT).
     * Output angles are in arcseconds.
     */
    fun calculate(julianDayTt: Double): NutationResult {

        require(julianDayTt.isFinite()) {
            "Julian day must be a valid number"
        }

        val t = (julianDayTt - J2000) / DAYS_PER_CENTURY

        val el = argument(
            485866.733, 715922.633, 31.310, 0.064, 1325.0, t
        )

        val elp = argument(
            1287099.804, 1292581.224, -0.577, -0.012, 99.0, t
        )

        val f = argument(
            335778.877, 295263.137, -13.257, 0.011, 1342.0, t
        )

        val d = argument(
            1072261.307, 1105601.328, -6.891, 0.019, 1236.0, t
        )

        val om = argument(
            450160.280, -482890.539, 7.455, 0.008, -5.0, t
        )

        var deltaPsi = 0.0
        var deltaEpsilon = 0.0

        // Sum from smallest to largest, matching ERFA.
        for (term in terms.reversed()) {

            val angle =
                term.l * el +
                term.lp * elp +
                term.f * f +
                term.d * d +
                term.om * om

            val longitudeCoefficient =
                term.sp + term.spt * t

            val obliquityCoefficient =
                term.ce + term.cet * t

            deltaPsi += longitudeCoefficient * sin(angle)
            deltaEpsilon += obliquityCoefficient * cos(angle)
        }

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
            (linear + (quadratic + cubic * t) * t) * t +
            (extraCycles * t % 1.0) * ARC_SECONDS_PER_CIRCLE

        val normalized =
            ((arcSeconds % ARC_SECONDS_PER_CIRCLE) +
                ARC_SECONDS_PER_CIRCLE) % ARC_SECONDS_PER_CIRCLE

        return normalizeRadians(
            Math.toRadians(normalized / 3600.0)
        )
    }

    private fun normalizeRadians(angle: Double): Double {
        val twoPi = 2.0 * PI
        return ((angle + PI) % twoPi + twoPi) % twoPi - PI
    }
}
