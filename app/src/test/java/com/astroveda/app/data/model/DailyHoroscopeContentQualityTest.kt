
package com.astroveda.app.data.model

import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DailyHoroscopeContentQualityTest {

    @Test
    fun allTwelveRashisGenerateMeaningfulDailyContent() {

        for (rashiId in 1..12) {

            val horoscope =
                HoroscopeContentProvider.getHoroscope(rashiId)

            assertNotNull(
                "Horoscope missing for Rashi $rashiId",
                horoscope
            )

            requireNotNull(horoscope).let {

                assertEqualsRashi(rashiId, it.rashiId)

                val sections = listOf(
                    it.overview,
                    it.love,
                    it.career,
                    it.finance,
                    it.health,
                    it.family
                )

                sections.forEachIndexed { index, content ->

                    assertFalse(
                        "Blank section $index for Rashi $rashiId",
                        content.isBlank()
                    )

                    assertTrue(
                        "Section $index is too short for Rashi $rashiId",
                        content.trim().length >= 40
                    )

                    val lowerContent = content.lowercase()

                    assertFalse(
                        "Placeholder content found for Rashi $rashiId",
                        lowerContent.contains("lorem ipsum") ||
                            lowerContent.contains("coming soon") ||
                            lowerContent.contains("placeholder")
                    )
                }

                assertTrue(it.rating in 1..5)
                assertTrue(it.luckyNumber in 1..9)
                assertTrue(it.luckyColour.isNotBlank())
                assertTrue(it.luckyTime.isNotBlank())
            }
        }
    }

    @Test
    fun invalidRashiIdsDoNotGenerateHoroscopes() {

        assertTrue(
            HoroscopeContentProvider.getHoroscope(0) == null
        )

        assertTrue(
            HoroscopeContentProvider.getHoroscope(13) == null
        )
    }

    private fun assertEqualsRashi(
        expected: Int,
        actual: Int
    ) {
        assertTrue(
            "Expected Rashi $expected but received $actual",
            expected == actual
        )
    }
}
