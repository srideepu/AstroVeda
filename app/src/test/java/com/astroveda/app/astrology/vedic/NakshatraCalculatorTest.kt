
package com.astroveda.app.astrology.vedic

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class NakshatraCalculatorTest {

    private val span = 360.0 / 27.0
    private val padaSpan = span / 4.0

    @Test
    fun containsAll27Nakshatras() {
        assertEquals(27, NakshatraCalculator.getAllNames().size)
        assertEquals("Ashwini", NakshatraCalculator.getAllNames().first())
        assertEquals("Revati", NakshatraCalculator.getAllNames().last())
    }

    @Test
    fun zeroDegreesIsAshwiniPadaOne() {
        val result = NakshatraCalculator.calculate(0.0)

        assertEquals(1, result.number)
        assertEquals("Ashwini", result.name)
        assertEquals(1, result.pada)
    }

    @Test
    fun padaBoundariesAreCorrect() {
        for (pada in 0..3) {
            val result = NakshatraCalculator.calculate(
                pada * padaSpan + 0.000001
            )

            assertEquals(pada + 1, result.pada)
        }
    }

    @Test
    fun nakshatraBoundaryMovesToNextNakshatra() {
        val result = NakshatraCalculator.calculate(span)

        assertEquals(2, result.number)
        assertEquals("Bharani", result.name)
        assertEquals(1, result.pada)
    }

    @Test
    fun finalLongitudeIsRevati() {
        val result =
            NakshatraCalculator.calculate(359.999999)

        assertEquals(27, result.number)
        assertEquals("Revati", result.name)
        assertEquals(4, result.pada)
    }

    @Test
    fun negativeLongitudeIsNormalized() {
        val result = NakshatraCalculator.calculate(-0.1)

        assertEquals("Revati", result.name)
        assertEquals(4, result.pada)
    }

    @Test
    fun percentageCompletedIsValid() {
        val result = NakshatraCalculator.calculate(10.0)

        assertTrue(result.percentageCompleted >= 0.0)
        assertTrue(result.percentageCompleted < 100.0)
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsInvalidLongitude() {
        NakshatraCalculator.calculate(Double.NaN)
    }
}
