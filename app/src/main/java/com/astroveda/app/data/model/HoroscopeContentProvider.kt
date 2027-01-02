
package com.astroveda.app.data.model

import com.astroveda.app.astrology.vedic.DailyPredictionGenerator
import com.astroveda.app.astrology.vedic.DailyTransitCalculator
import com.astroveda.app.astrology.vedic.TransitInfluenceCalculator
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

object HoroscopeContentProvider {

    private val indiaTimeZone =
        TimeZone.getTimeZone("Asia/Kolkata")

    fun getHoroscope(
        rashiId: Int,
        dayOffset: Int = 0
    ): DailyHoroscope? {

        if (rashiId !in 1..12) {
            return null
        }

        val calendar = Calendar.getInstance(indiaTimeZone).apply {
            add(Calendar.DAY_OF_YEAR, dayOffset)
            set(Calendar.HOUR_OF_DAY, 12)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        val selectedDateMillis = calendar.timeInMillis

        val dateFormat = SimpleDateFormat(
            "yyyy-MM-dd",
            Locale.US
        ).apply {
            timeZone = indiaTimeZone
        }

        val selectedDate = dateFormat.format(calendar.time)

        val dailyTransit =
            DailyTransitCalculator.calculate(selectedDateMillis)

        val transitSummary =
            TransitInfluenceCalculator.calculate(
                janmaRashiId = rashiId,
                dailyTransit = dailyTransit
            )

        val prediction =
            DailyPredictionGenerator.generate(transitSummary)

        return DailyHoroscope(
            rashiId = rashiId,
            date = selectedDate,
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
