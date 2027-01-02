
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

    private const val RETROGRADE_ADJUSTMENT = 0.08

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

        val influences = summary.influences

        val totalWeight = influences.sumOf {
            planetWeights[it.planetName] ?: 1.0
        }

        val weightedTransitScore = influences.sumOf { influence ->

            val weight =
                planetWeights[influence.planetName] ?: 1.0

            val classificationScore = when (
                influence.classification
            ) {
                TransitClassification.FAVORABLE -> 1.0
                TransitClassification.NEUTRAL -> 0.0
                TransitClassification.CHALLENGING -> -1.0
            }

            val retrogradeMultiplier =
                if (influence.isRetrograde) {
                    1.0 - RETROGRADE_ADJUSTMENT
                } else {
                    1.0
                }

            weight *
                classificationScore *
                retrogradeMultiplier
        }

        val normalizedScore = if (totalWeight > 0) {
            weightedTransitScore / totalWeight
        } else {
            0.0
        }

        // Convert the score from -1..1 into 0..1.
        val balance = ((normalizedScore + 1.0) / 2.0)
            .coerceIn(0.0, 1.0)

        val rating = when {
            balance >= 0.75 -> 5
            balance >= 0.60 -> 4
            balance >= 0.45 -> 3
            balance >= 0.30 -> 2
            else -> 1
        }.coerceIn(1, 5)

        val retrogradePlanets = influences.filter {
            it.isRetrograde
        }

        val retrogradeNames = retrogradePlanets.map {
            it.planetName
        }

        val retrogradeNote = when {
            retrogradeNames.isEmpty() -> ""
            else ->
                " Retrograde ${retrogradeNames.joinToString(", ")} suggest reviewing ongoing matters and allowing extra time for important decisions."
        }

        val overall = when (rating) {
            5 ->
                "The planetary transit picture is broadly supportive today. Take constructive initiatives while maintaining balance and good judgement.$retrogradeNote"

            4 ->
                "Today's transits offer encouraging possibilities. Consistent effort and thoughtful decisions can help you make progress.$retrogradeNote"

            3 ->
                "The planetary influences appear mixed. Prioritise important responsibilities and approach changing situations calmly.$retrogradeNote"

            2 ->
                "Some areas may require additional patience. Avoid unnecessary risks and give important decisions sufficient consideration.$retrogradeNote"

            else ->
                "Today is better suited to reflection, preparation and careful planning. Avoid rushing into commitments.$retrogradeNote"
        }

        val love = when {
            venus?.isRetrograde == true ->
                "Venus is retrograde. Revisit relationship expectations, communicate openly and avoid rushing emotional decisions."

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
            mercury?.isRetrograde == true ->
                "Mercury is retrograde. Double-check messages, documents, schedules and agreements. Review existing plans before making important commitments."

            mars?.isRetrograde == true ->
                "Mars is retrograde. Review work strategies and manage disagreements calmly. Avoid acting out of frustration."

            saturn?.isRetrograde == true ->
                "Saturn is retrograde. Revisit pending responsibilities and unfinished work. Consistency and patience remain important."

            sun?.traditionallyFavorable == true &&
                saturn?.traditionallyFavorable == true ->
                "Sun and Saturn transit indicators support disciplined effort and responsibility. Organise priorities and work steadily."

            mercury?.traditionallyFavorable == true ->
                "Mercury's transit indicator supports communication, planning and learning. Check important details before commitments."

            else ->
                "Focus on pending responsibilities and avoid unnecessary disagreements. A systematic approach can help."
        }

        val finance = when {
            jupiter?.isRetrograde == true ->
                "Jupiter is retrograde. Review long-term financial plans, savings and previous commitments. Avoid assuming that an opportunity guarantees profit."

            mercury?.isRetrograde == true ->
                "Mercury is retrograde. Carefully verify payment details, calculations, contracts and financial documents before proceeding."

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
            venus?.isRetrograde == true ||
                mercury?.isRetrograde == true ->
                "Revisit unresolved family conversations with patience. Clear communication and understanding can help avoid misunderstandings."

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
