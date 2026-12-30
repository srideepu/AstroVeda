
package com.astroveda.app.astrology.vedic

import org.junit.Assert.assertEquals
import org.junit.Test

class RashiCalculatorTest {

    @Test
    fun zeroDegreesIsMesha() {
        assertEquals("Mesha", RashiCalculator.calculate(0.0).name)
    }

    @Test
    fun thirtyDegreesIsVrishabha() {
        assertEquals("Vrishabha", RashiCalculator.calculate(30.0).name)
    }

    @Test
    fun ninetyDegreesIsKarka() {
        assertEquals("Karka", RashiCalculator.calculate(90.0).name)
    }

    @Test
    fun oneHundredEightyDegreesIsTula() {
        assertEquals("Tula", RashiCalculator.calculate(180.0).name)
    }

    @Test
    fun threeHundredThirtyDegreesIsMeena() {
        assertEquals("Meena", RashiCalculator.calculate(330.0).name)
    }

    @Test
    fun threeHundredSixtyDegreesReturnsMesha() {
        assertEquals("Mesha", RashiCalculator.calculate(360.0).name)
    }

    @Test
    fun negativeLongitudeIsNormalized() {
        assertEquals("Meena", RashiCalculator.calculate(-10.0).name)
    }
}
