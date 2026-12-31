package com.astroveda.app.astrology.vedic

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class NutationCalculatorTest {

    @Test
    fun matchesErfaIau1980ReferenceValues() {

        // ERFA reference date:
        // JD(TT) = 2400000.5 + 53736.0
        val result =
            NutationCalculator.calculate(2453736.5)

        assertEquals(
            -1.9891473217414695,
            result.longitudeArcSeconds,
            0.00000003
        )

        assertEquals(
            8.374456342873726,
            result.obliquityArcSeconds,
            0.00000003
        )
    }

    @Test
    fun calculatesFiniteValues() {

        val result =
            NutationCalculator.calculate(2460000.5)

        assertTrue(result.longitudeArcSeconds.isFinite())
        assertTrue(result.obliquityArcSeconds.isFinite())
    }

    @Test
    fun resultsChangeWithDate() {

        val first =
            NutationCalculator.calculate(2451545.0)

        val second =
            NutationCalculator.calculate(2460000.5)

        assertTrue(
            first.longitudeArcSeconds !=
                second.longitudeArcSeconds
        )
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsInvalidJulianDay() {
        NutationCalculator.calculate(Double.NaN)
    }
}
