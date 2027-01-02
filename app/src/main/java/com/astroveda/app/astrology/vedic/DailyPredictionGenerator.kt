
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

            weight * classificationScore * retrogradeMultiplier
        }

        val normalizedScore = if (totalWeight > 0) {
            weightedTransitScore / totalWeight
        } else {
            0.0
        }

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
                " Retrograde planets (${retrogradeNames.joinToString(", ")}) indicate a useful time to review ongoing matters, check details and avoid unnecessary haste."
        }

        // Overall daily guidance
        val baseOverall = when (rating) {
            5 ->
                "The planetary indications are strongly supportive today. This is a good time to take initiative, pursue important goals and make constructive progress.$retrogradeNote"

            4 ->
                "Today's planetary indications are encouraging. Steady effort, clear communication and thoughtful decisions can help you make the most of available opportunities.$retrogradeNote"

            3 ->
                "Today's planetary influences are mixed. Some matters may move smoothly while others need attention. Stay organised, remain flexible and handle priorities calmly.$retrogradeNote"

            2 ->
                "A little extra patience may be helpful today. Focus on practical responsibilities, review important decisions and avoid taking unnecessary risks.$retrogradeNote"

            else ->
                "Keep today simple and organised. Give yourself time to think, complete pending responsibilities and prepare carefully before taking major decisions.$retrogradeNote"
        }

        // Daily Moon Nakshatra and Pada guidance
        val moonNakshatraGuidance = when {
            summary.moonNakshatra.isBlank() ->
                "Follow a balanced routine and approach the day with awareness."

            summary.moonPada !in 1..4 ->
                "The Moon is transiting ${summary.moonNakshatra}. Pay attention to your priorities and maintain a balanced approach."

            else -> {
                val padaGuidance = when (summary.moonPada) {
                    1 ->
                        "Focus on initiative, fresh ideas and taking constructive first steps."

                    2 ->
                        "Focus on stability, practical decisions and strengthening what you have already started."

                    3 ->
                        "Focus on communication, learning and exchanging ideas with others."

                    else ->
                        "Focus on reflection, emotional balance and bringing unfinished matters to completion."
                }

                "The Moon is transiting ${summary.moonNakshatra}, Pada ${summary.moonPada}. $padaGuidance"
            }
        }

        val overall = "$baseOverall $moonNakshatraGuidance"

        // Love and relationships
        val love = when {
            venus?.isRetrograde == true ->
                "Venus is retrograde. Take time to understand relationship expectations. Honest conversations and patience can help resolve old misunderstandings."

            venus?.traditionallyFavorable == true &&
                moon?.traditionallyFavorable == true ->
                "Venus and Moon transit indications are supportive. Enjoy meaningful conversations, express affection and make time for someone special."

            venus?.traditionallyFavorable == true ->
                "A thoughtful approach can bring warmth to relationships. Express your feelings clearly and appreciate the people who matter to you."

            moon?.traditionallyFavorable == true ->
                "Emotional understanding can strengthen personal connections. Listen with care and give loved ones the attention they deserve."

            else ->
                "Give relationships time and understanding today. Avoid jumping to conclusions and try to resolve small differences through calm conversation."
        }

        // Career and professional life
        val career = when {
            mercury?.isRetrograde == true ->
                "Mercury is retrograde. Double-check emails, documents, schedules and agreements. Reviewing existing plans may be more useful than rushing into new commitments."

            mars?.isRetrograde == true ->
                "Mars is retrograde. Review your work strategy and handle workplace disagreements calmly. Channel your energy into completing pending tasks."

            saturn?.isRetrograde == true ->
                "Saturn is retrograde. Revisit unfinished responsibilities and long-pending work. Consistency, discipline and patience can help you make steady progress."

            sun?.traditionallyFavorable == true &&
                saturn?.traditionallyFavorable == true ->
                "Sun and Saturn transit indications support responsibility and disciplined effort. Take ownership of your work and organise your priorities."

            mercury?.traditionallyFavorable == true ->
                "Mercury's transit indication supports communication, planning and learning. Use your ideas constructively and verify important details."

            else ->
                "Concentrate on your current responsibilities. Avoid unnecessary workplace disagreements and follow a clear, practical approach to your tasks."
        }

        // Money and financial matters
        val finance = when {
            jupiter?.isRetrograde == true ->
                "Jupiter is retrograde. Review savings, long-term plans and existing financial commitments. Consider the details carefully before making major financial decisions."

            mercury?.isRetrograde == true ->
                "Mercury is retrograde. Verify payment details, calculations, contracts and financial documents. Avoid acting on incomplete information."

            jupiter?.traditionallyFavorable == true &&
                mercury?.traditionallyFavorable == true ->
                "Jupiter and Mercury transit indications support thoughtful financial planning. Compare available options and focus on long-term stability."

            jupiter?.traditionallyFavorable == true ->
                "Give attention to savings and future financial goals. A measured approach to spending can help strengthen financial stability."

            else ->
                "Keep spending under control and review your regular financial obligations. Be careful with speculative decisions and unclear financial agreements."
        }

        // Health and wellbeing
        val health = when {
            moon?.traditionallyFavorable == true &&
                sun?.traditionallyFavorable == true ->
                "A balanced routine can support your general wellbeing. Make time for regular meals, hydration, adequate rest and moderate physical activity."

            moon?.traditionallyFavorable == true ->
                "Pay attention to your emotional wellbeing and daily routine. Take short breaks, stay hydrated and make enough time for rest."

            else ->
                "Avoid overexertion and maintain a consistent routine. Adequate sleep, regular meals and time to relax can help you feel more balanced."
        }

        // Family and home
        val family = when {
            venus?.isRetrograde == true ||
                mercury?.isRetrograde == true ->
                "Old family matters or unfinished conversations may need attention. Speak openly, listen patiently and avoid unnecessary misunderstandings."

            moon?.traditionallyFavorable == true ->
                "The Moon's transit indication supports family connection. Spend quality time with loved ones and share responsibilities at home."

            else ->
                "A considerate attitude can maintain harmony at home. Give family members time to express themselves and handle discussions with patience."
        }

        // Existing deterministic lucky values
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
