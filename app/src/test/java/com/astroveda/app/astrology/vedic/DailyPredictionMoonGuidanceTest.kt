
package com.astroveda.app.astrology.vedic

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DailyPredictionMoonGuidanceTest {

    private fun createSummary(
        nakshatra: String,
        pada: Int
    ): RashiTransitSummary {
        return RashiTransitSummary(
            janmaRashiId = 1,
            date = "2027-01-02",
            influences = emptyList(),
            moonNakshatra = nakshatra,
            moonPada = pada,
            moonLongitude = 45.0,
            moonDailyMotionDegrees = 13.0
        )
    }

    @Test
    fun differentNakshatrasProduceDifferentGuidance() {
        val rohini = DailyPredictionGenerator.generate(
            createSummary("Rohini", 1)
        )

        val mrigashira = DailyPredictionGenerator.generate(
            createSummary("Mrigashira", 1)
        )

        assertNotEquals(
            rohini.overall,
            mrigashira.overall
        )

        assertTrue(rohini.overall.contains("Rohini"))
        assertTrue(mrigashira.overall.contains("Mrigashira"))
    }

    @Test
    fun differentPadasProduceDifferentGuidance() {
        val padaOne = DailyPredictionGenerator.generate(
            createSummary("Rohini", 1)
        )

        val padaTwo = DailyPredictionGenerator.generate(
            createSummary("Rohini", 2)
        )

        assertNotEquals(
            padaOne.overall,
            padaTwo.overall
        )

        assertTrue(padaOne.overall.contains("Pada 1"))
        assertTrue(padaTwo.overall.contains("Pada 2"))
    }

    @Test
    fun missingNakshatraDoesNotCrashGenerator() {
        val prediction = DailyPredictionGenerator.generate(
            createSummary("", 0)
        )

        assertTrue(prediction.overall.isNotBlank())
    }

    @Test
    fun moonGuidanceDoesNotChangeExistingRatingCalculation() {
        val first = DailyPredictionGenerator.generate(
            createSummary("Rohini", 1)
        )

        val second = DailyPredictionGenerator.generate(
            createSummary("Mrigashira", 4)
        )

        assertEquals(first.rating, second.rating)
        assertEquals(3, first.rating)
    }
}
