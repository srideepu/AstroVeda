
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

    private val planetWeights = mapOf(
        "Sun" to 1.0,
        "Moon" to 1.5,
        "Mars" to 1.0,
        "Mercury" to 1.0,
        "Jupiter" to 1.5,
        "Venus" to 1.2,
        "Saturn" to 1.2,
        "Rahu" to 0.7,
        "Ketu" to 0.7
    )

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
        val rahu = summary.influenceOf("Rahu")
        val ketu = summary.influenceOf("Ketu")

        val influences = listOfNotNull(
            sun, moon, mars, mercury, jupiter,
            venus, saturn, rahu, ketu
        )

        val totalWeight = influences.sumOf {
            planetWeights[it.planetName] ?: 1.0
        }

        val favorableWeight = influences
            .filter { it.traditionallyFavorable }
            .sumOf {
                planetWeights[it.planetName] ?: 1.0
            }

        val balance = if (totalWeight > 0) {
            favorableWeight / totalWeight
        } else {
            0.5
        }

        val rating = when {
            balance >= 0.75 -> 5
            balance >= 0.60 -> 4
            balance >= 0.45 -> 3
            balance >= 0.30 -> 2
            else -> 1
        }

        val overall = when (rating) {
            5 -> "The planetary transit picture is broadly supportive today. Take constructive initiatives while maintaining balance and good judgement."
            4 -> "Today's transits offer encouraging possibilities. Consistent effort and thoughtful decisions can help you make progress."
            3 -> "The planetary influences appear mixed. Prioritise important responsibilities and approach changing situations calmly."
            2 -> "Some areas may require additional patience. Avoid unnecessary risks and give important decisions sufficient consideration."
            else -> "Today is better suited to reflection, preparation and careful planning. Avoid rushing into commitments."
        }

        val love = when {
            venus?.traditionallyFavorable == true &&
                moon?.traditionallyFavorable == true ->
                "Venus and Moon transit indicators are supportive. Make time for affection, understanding and meaningful conversations."

            venus?.traditionallyFavorable == true ->
                "Relationships can benefit from kindness and thoughtful gestures. Express your feelings with clarity."

            moon?.traditionallyFavorable == true ->
                "Emotional understanding can help strengthen relationships. Listen patiently and avoid assumptions."

            else ->
                "Give personal relationships extra patience. Avoid allowing temporary misunderstandings to affect close bonds."
        }

        val career = when {
            sun?.traditionallyFavorable == true &&
                saturn?.traditionallyFavorable == true ->
                "Sun and Saturn transit indicators support disciplined effort and responsibility. Organise priorities and work steadily."

            mercury?.traditionallyFavorable == true ->
                "Mercury's transit indicator supports communication, planning and learning. Check important details before commitments."

            else ->
                "Focus on pending responsibilities and avoid unnecessary disagreements. A systematic approach can help."
        }

        val finance = when {
            jupiter?.traditionallyFavorable == true &&
                mercury?.traditionallyFavorable == true ->
                "Jupiter and Mercury transit indicators support reviewing financial plans. Compare options carefully before commitments."

            jupiter?.traditionallyFavorable == true ->
                "Give attention to long-term financial stability. Review savings and avoid assuming that opportunities guarantee profit."

            else ->
                "Maintain spending discipline and review financial obligations. Avoid speculative decisions and unclear agreements."
        }

        val health = when {
            moon?.traditionallyFavorable == true &&
                sun?.traditionallyFavorable == true ->
                "Maintain a balanced routine. Regular meals, adequate hydration, rest and moderate activity can support wellbeing."

            else ->
                "Avoid overexertion and give sufficient attention to rest. Maintain a consistent daily routine."
        }

        val family = when {
            moon?.traditionallyFavorable == true ->
                "A supportive Moon transit indicator encourages family connection. Share responsibilities and make time for loved ones."

            else ->
                "Be considerate during family discussions. Patient listening can help maintain harmony at home."
        }

        val luckyNumber =
            ((summary.janmaRashiId * 3 + rating * 2) % 9) + 1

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
            luckyTimes[
                (summary.janmaRashiId + rating - 1)
                    .mod(luckyTimes.size)
            ]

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
