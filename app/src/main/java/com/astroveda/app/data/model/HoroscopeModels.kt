
package com.astroveda.app.data.model

data class Rashi(
    val id: Int,
    val name: String,
    val englishName: String,
    val symbol: String
)

object RashiData {

    val allRashis = listOf(
        Rashi(1, "Mesha", "Aries", "♈"),
        Rashi(2, "Vrishabha", "Taurus", "♉"),
        Rashi(3, "Mithuna", "Gemini", "♊"),
        Rashi(4, "Karka", "Cancer", "♋"),
        Rashi(5, "Simha", "Leo", "♌"),
        Rashi(6, "Kanya", "Virgo", "♍"),
        Rashi(7, "Tula", "Libra", "♎"),
        Rashi(8, "Vrischika", "Scorpio", "♏"),
        Rashi(9, "Dhanu", "Sagittarius", "♐"),
        Rashi(10, "Makara", "Capricorn", "♑"),
        Rashi(11, "Kumbha", "Aquarius", "♒"),
        Rashi(12, "Meena", "Pisces", "♓")
    )

    fun getRashiById(id: Int): Rashi? {
        return allRashis.find { it.id == id }
    }
}

data class DailyHoroscope(
    val rashiId: Int,
    val date: String,
    val overview: String,
    val love: String,
    val career: String,
    val finance: String,
    val health: String,
    val family: String,
    val luckyNumber: Int,
    val luckyColour: String,
    val luckyTime: String,
    val rating: Int
)
