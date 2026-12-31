
package com.astroveda.app.astrology.vedic

import org.junit.Assert.assertEquals
import org.junit.Test

class LahiriReferenceTest {

    // Swiss Ephemeris reference:
    // 1 January 2000, 00:00 TT
    private val julianDayTt = 2451544.5

    @Test
    fun meanLahiriMatchesSwissEphemeris() {

        val expected =
            23.0 + 51.0 / 60.0 + 25.4635 / 3600.0

        val actual =
            LahiriAyanamsa.calculateMeanAyanamsaDegrees(
                julianDayTt
            )

        assertEquals(
            expected,
            actual,
            0.00002
        )
    }

    @Test
    fun trueLahiriMatchesSwissEphemeris() {

        val nutation =
            NutationCalculator.calculate(julianDayTt)

        val actual =
            LahiriAyanamsa.calculateTrueAyanamsaDegrees(
                julianDayTt = julianDayTt,
                nutationLongitudeArcSeconds =
                    nutation.longitudeArcSeconds
            )

        val expected =
            23.0 + 51.0 / 60.0 + 11.5325 / 3600.0

        assertEquals(
            expected,
            actual,
            0.00002
        )
    }
}
