
package com.astroveda.app.astrology.vedic

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class NakshatraCalculatorTest {

    private val span = 360.0 / 27.0
    private val padaSpan = span / 4.0

    @Test
    fun containsAll27Nakshatras() {
        val names = NakshatraCalculator.getAllNames()

        assertEquals("Should contain 27 Nakshatras", 27, names.size)
        assertEquals("First Nakshatra", "Ashwini", names.first())
        assertEquals("Last Nakshatra", "Revati", names.last())
    }

    @Test
    fun zeroDegreesIsAshwiniPadaOne() {
        val result = NakshatraCalculator.calculate(0.0)

        assertEquals("Nakshatra number", 1, result.number)
        assertEquals("Nakshatra name", "Ashwini", result.name)
        assertEquals("Pada", 1, result.pada)
    }

    @Test
    fun padaBoundariesAreCorrect() {
        for (pada in 0..3) {
            val longitude = pada * padaSpan + 0.000001
            val result = NakshatraCalculator.calculate(longitude)

            assertEquals(
                "Expected Pada ${pada + 1} at longitude $longitude, got ${result.pada}",
                pada + 1,
                result.pada
            )
        }
    }

    @Test
    fun nakshatraBoundaryMovesToNextNakshatra() {
        val result = NakshatraCalculator.calculate(span)

        assertEquals(
            "At longitude $span, expected Nakshatra 2 but got ${result.number} (${result.name})",
            2,
            result.number
        )

        assertEquals(
            "Exact boundary should belong to Bharani",
            "Bharani",
            result.name
        )

        assertEquals(
            "Exact boundary should start at Pada 1",
            1,
            result.pada
        )
    }

    @Test
    fun finalLongitudeIsRevati() {
        val result = NakshatraCalculator.calculate(359.999999)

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

    @Test
    fun 360DegreesReturnsAshwini() {
        val result = NakshatraCalculator.calculate(360.0)

        assertEquals(1, result.number)
        assertEquals("Ashwini", result.name)
        assertEquals(1, result.pada)
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsInvalidLongitude() {
        NakshatraCalculator.calculate(Double.NaN)
    }
}
