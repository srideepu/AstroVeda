
package com.astroveda.app.data.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class HoroscopeContentProviderTest {

    @Test
    fun allTwelveRashisReturnCompleteHoroscopes() {

        for (rashiId in 1..12) {

            val horoscope =
                HoroscopeContentProvider.getHoroscope(rashiId)

            assertNotNull(
                "Missing horoscope for Rashi $rashiId",
                horoscope
            )

            horoscope!!

            assertEquals(rashiId, horoscope.rashiId)

            assertFalse(horoscope.date.isBlank())
            assertFalse(horoscope.overview.isBlank())
            assertFalse(horoscope.love.isBlank())
            assertFalse(horoscope.career.isBlank())
            assertFalse(horoscope.finance.isBlank())
            assertFalse(horoscope.health.isBlank())
            assertFalse(horoscope.family.isBlank())

            assertTrue(horoscope.luckyNumber in 1..9)
            assertFalse(horoscope.luckyColour.isBlank())
            assertFalse(horoscope.luckyTime.isBlank())
            assertTrue(horoscope.rating in 1..5)
        }
    }

    @Test
    fun invalidRashiIdsReturnNull() {

        assertNull(HoroscopeContentProvider.getHoroscope(0))
        assertNull(HoroscopeContentProvider.getHoroscope(13))
        assertNull(HoroscopeContentProvider.getHoroscope(-1))
    }

    @Test
    fun horoscopeDateUsesExpectedFormat() {

        val horoscope =
            HoroscopeContentProvider.getHoroscope(1)

        assertNotNull(horoscope)

        assertTrue(
            horoscope!!.date.matches(
                Regex("\\d{4}-\\d{2}-\\d{2}")
            )
        )
    }

    private fun assertTrue(condition: Boolean) {
        org.junit.Assert.assertTrue(condition)
    }
}
