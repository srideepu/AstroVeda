
package com.astroveda.app.astrology.vedic

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CurrentDashaFinderTest {

    private val birthTime = 946684800000L

    private fun createDasha(): VimshottariDashaResult {
        return VimshottariDashaCalculator.calculate(
            birthUtcMillis = birthTime,
            moonSiderealLongitude = 0.0
        )
    }

    @Test
    fun findsKetuMahadashaAtBirth() {
        val result = CurrentDashaFinder.find(
            createDasha(),
            birthTime
        )

        assertNotNull(result)
        assertEquals("Ketu", result!!.mahadasha.lord.name)
        assertEquals("Ketu", result.antardasha.lord.name)
    }

    @Test
    fun findsCorrectAntardashaAfterFirstAntardashaEnds() {
        val dasha = createDasha()
        val firstAntardashaEnd =
            dasha.mahadashas.first().antardashas.first().endUtcMillis

        val result = CurrentDashaFinder.find(
            dasha,
            firstAntardashaEnd
        )

        assertNotNull(result)
        assertEquals("Ketu", result!!.mahadasha.lord.name)
        assertEquals("Venus", result.antardasha.lord.name)
    }

    @Test
    fun switchesToNextMahadashaAtExactBoundary() {
        val dasha = createDasha()
        val firstMahadashaEnd =
            dasha.mahadashas.first().endUtcMillis

        val result = CurrentDashaFinder.find(
            dasha,
            firstMahadashaEnd
        )

        assertNotNull(result)
        assertEquals("Venus", result!!.mahadasha.lord.name)
        assertEquals("Venus", result.antardasha.lord.name)
    }

    @Test
    fun reportsPositiveRemainingDays() {
        val result = CurrentDashaFinder.find(
            createDasha(),
            birthTime
        )

        assertNotNull(result)
        assertTrue(result!!.mahadashaDaysRemaining > 0)
        assertTrue(result.antardashaDaysRemaining > 0)
    }

    @Test
    fun remainingAntardashaDaysDoNotExceedMahadashaDays() {
        val result = CurrentDashaFinder.find(
            createDasha(),
            birthTime
        )

        assertNotNull(result)
        assertTrue(
            result!!.antardashaDaysRemaining <=
                result.mahadashaDaysRemaining
        )
    }

    @Test
    fun returnsNullBeforeBirth() {
        val result = CurrentDashaFinder.find(
            createDasha(),
            birthTime - 1L
        )

        assertNull(result)
    }

    @Test
    fun returnsNullAtEndOfCalculatedTimeline() {
        val dasha = createDasha()
        val finalEnd = dasha.mahadashas.last().endUtcMillis

        val result = CurrentDashaFinder.find(
            dasha,
            finalEnd
        )

        assertNull(result)
    }

    @Test
    fun preservesCheckedDate() {
        val checkedDate = birthTime + 100L * 86_400_000L

        val result = CurrentDashaFinder.find(
            createDasha(),
            checkedDate
        )

        assertNotNull(result)
        assertEquals(checkedDate, result!!.checkedUtcMillis)
    }
}
