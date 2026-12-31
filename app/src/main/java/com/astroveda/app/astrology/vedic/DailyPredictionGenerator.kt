
package com.astroveda.app.astrology.vedic

data class DailyPrediction(
    val overall: String,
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

object DailyPredictionGenerator {

    fun generate(
        summary: RashiTransitSummary
    ): DailyPrediction {

        val sun = summary.influenceOf("Sun")
        val moon = summary.influenceOf("Moon")
        val mars = summary.influenceOf("Mars")
        val mercury = summary.influenceOf("Mercury")
        val jupiter = summary.influenceOf("Jupiter")
        val venus = summary.influenceOf("Venus")
        val saturn = summary.influenceOf("Saturn")

        val overallScore = listOf(
            sun, moon, mars, mercury,
            jupiter, venus, saturn
        ).count { it?.traditionallyFavorable == true }

        val rating = (2 + overallScore).coerceIn(1, 5)

        val overall = when {
            overallScore >= 6 ->
                "Planetary transits indicate a supportive day. Use this positive atmosphere to make steady progress while avoiding unnecessary haste."

            overallScore >= 4 ->
                "The planetary picture is mixed but encouraging. Patience, thoughtful decisions and consistent effort can help you make the most of today."

            overallScore >= 2 ->
                "Today calls for balance and practical thinking. Avoid impulsive decisions and give important matters enough time."

            else ->
                "A day for reflection and careful planning. Keep expectations realistic and focus on responsibilities one step at a time."
        }

        val love = when {
            venus?.traditionallyFavorable == true &&
                moon?.traditionallyFavorable == true ->
                "A supportive combination for warmth and understanding. Make time for meaningful conversations with your partner."

            venus?.traditionallyFavorable == true ->
                "Relationships may benefit from kindness and thoughtful gestures. Express your feelings openly."

            else ->
                "Be patient in personal relationships. Avoid reacting emotionally to small misunderstandings."
        }

        val career = when {
            sun?.traditionallyFavorable == true &&
                saturn?.traditionallyFavorable == true ->
                "A useful day for responsibility, leadership and disciplined work. Consistent effort can strengthen your professional position."

            mercury?.traditionallyFavorable == true ->
                "Communication, learning and planning are highlighted. Review details carefully before making professional commitments."

            else ->
                "Focus on pending work and avoid unnecessary workplace disagreements. A systematic approach will be more productive."
        }

        val finance = when {
            jupiter?.traditionallyFavorable == true &&
                mercury?.traditionallyFavorable == true ->
                "A favorable period for reviewing financial plans and organising your budget. Research carefully before major commitments."

            jupiter?.traditionallyFavorable == true ->
                "Think about long-term financial stability. Avoid treating a positive outlook as a guarantee of profit."

            else ->
                "Keep spending under control and review financial obligations. Avoid speculative decisions or unnecessary purchases."
        }

        val health = when {
            moon?.traditionallyFavorable == true &&
                sun?.traditionallyFavorable == true ->
                "Maintain a balanced routine and make time for rest. Regular meals, hydration and moderate activity can support wellbeing."

            else ->
                "Avoid overexertion and pay attention to your daily routine. Prioritise adequate sleep and general self-care."
        }

        val family = when {
            moon?.traditionallyFavorable == true ->
                "A good time to connect with family members and share responsibilities. A little extra attention can strengthen harmony at home."

            else ->
                "Be considerate in family conversations. Listen patiently and avoid allowing minor differences to grow."
        }

        val luckyNumber =
            ((summary.janmaRashiId * 3 + overallScore * 2) % 9) + 1

        val colours = listOf(
            "Red", "White", "Green", "Yellow",
            "Pink", "Blue", "Orange", "Cream", "Purple"
        )

        val luckyColour =
            colours[(summary.janmaRashiId - 1) % colours.size]

        val luckyTimes = listOf(
            "6:00 AM – 7:30 AM",
            "7:30 AM – 9:00 AM",
            "9:00 AM – 10:30 AM",
            "10:30 AM – 12:00 PM",
            "12:00 PM – 1:30 PM",
            "1:30 PM – 3:00 PM",
            "3:00 PM – 4:30 PM",
            "4:30 PM – 6:00 PM",
            "6:00 PM – 7:30 PM"
        )

        val luckyTime =
            luckyTimes[(summary.janmaRashiId + overallScore - 1)
                .mod(luckyTimes.size)]

        return DailyPrediction(
            overall = overall,
            love = love,
            career = career,
            finance = finance,
            health = health,
            family = family,
            luckyNumber = luckyNumber,
            luckyColour = luckyColour,
            luckyTime = luckyTime,
            rating = rating
        )
    }
}
