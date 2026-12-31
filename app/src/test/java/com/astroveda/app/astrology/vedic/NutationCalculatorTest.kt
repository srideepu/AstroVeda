package com.astroveda.app.astrology.vedic

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class NutationCalculatorTest {

    @Test
    fun calculatesNutationAtJ2000() {
        val result = NutationCalculator.calculate(2451545.0)

        assertEquals(
            -13.9321,
            result.longitudeArcSeconds,
            0.02
        )

        assertEquals(
            -5.7619,
            result.obliquityArcSeconds,
            0.02
        )
    }

    @Test
    fun resultsAreFinite() {
        val result = NutationCalculator.calculate(2460000.5)

        assertTrue(result.longitudeArcSeconds.isFinite())
        assertTrue(result.obliquityArcSeconds.isFinite())
    }

    @Test
    fun calculatesForDifferentDates() {
        val first = NutationCalculator.calculate(2451545.0)
        val second = NutationCalculator.calculate(2460000.5)

        assertTrue(
            first.longitudeArcSeconds !=
                second.longitudeArcSeconds
        )
    }
}
