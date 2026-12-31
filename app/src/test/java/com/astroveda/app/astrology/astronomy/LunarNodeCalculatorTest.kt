
package com.astroveda.app.astrology.astronomy

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LunarNodeCalculatorTest {

    @Test
    fun j2000MeanNodeMatchesMeeusReference() {
        val result =
            LunarNodeCalculator.calculate(2451545.0)

        assertEquals(
            125.0445479,
            result.rahuTropicalLongitude,
            0.0000001
        )
    }

    @Test
    fun ketuIsExactlyOppositeRahu() {
        val dates = listOf(
            2451545.0,
            2460310.5,
            2460483.0,
            2461405.5
        )

        dates.forEach { jd ->
            val result = LunarNodeCalculator.calculate(jd)

            val difference = (
                (result.ketuSiderealLongitude -
                    result.rahuSiderealLongitude + 360.0) % 360.0
                )

            assertEquals(180.0, difference, 0.0000001)
        }
    }

    @Test
    fun allNodeLongitudesAreNormalized() {
        val result =
            LunarNodeCalculator.calculate(2460000.5)

        listOf(
            result.rahuTropicalLongitude,
            result.ketuTropicalLongitude,
            result.rahuSiderealLongitude,
            result.ketuSiderealLongitude
        ).forEach {
            assertTrue(it >= 0.0 && it < 360.0)
        }
    }

    @Test
    fun siderealRahuUsesMeanLahiriAyanamsa() {
        val jd = 2460000.5
        val result = LunarNodeCalculator.calculate(jd)

        val ayanamsa =
            com.astroveda.app.astrology.vedic.LahiriAyanamsa
                .calculateMeanAyanamsaDegrees(jd)

        val expected =
            ((result.rahuTropicalLongitude - ayanamsa) % 360.0 + 360.0) % 360.0

        assertEquals(
            expected,
            result.rahuSiderealLongitude,
            0.0000001
        )
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsInvalidJulianDay() {
        LunarNodeCalculator.calculate(Double.NaN)
    }
}
