
package com.astroveda.app.data.model

import com.astroveda.app.astrology.vedic.DailyPredictionGenerator
import com.astroveda.app.astrology.vedic.DailyTransitCalculator
import com.astroveda.app.astrology.vedic.TransitInfluenceCalculator

object HoroscopeContentProvider {

    fun getHoroscope(rashiId: Int): DailyHoroscope? {

        if (rashiId !in 1..12) {
            return null
        }

        val dailyTransit =
            DailyTransitCalculator.calculate()

        val transitSummary =
            TransitInfluenceCalculator.calculate(
                janmaRashiId = rashiId,
                dailyTransit = dailyTransit
            )

        val prediction =
            DailyPredictionGenerator.generate(
                transitSummary
            )

        return DailyHoroscope(
            rashiId = rashiId,
            date = transitSummary.date,
            overview = prediction.overall,
            love = prediction.love,
            career = prediction.career,
            finance = prediction.finance,
            health = prediction.health,
            family = prediction.family,
            luckyNumber = prediction.luckyNumber,
            luckyColour = prediction.luckyColour,
            luckyTime = prediction.luckyTime,
            rating = prediction.rating
        )
    }
}
