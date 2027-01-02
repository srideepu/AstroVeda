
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

    private fun choose(
        summary: RashiTransitSummary,
        category: String,
        options: List<String>
    ): String {
        val influenceSignature = summary.influences
            .sortedBy { it.planetName }
            .joinToString("|") {
                "${it.planetName}:${it.classification}:${it.isRetrograde}"
            }

        val seed = listOf(
            summary.date,
            summary.janmaRashiId.toString(),
            summary.moonNakshatra,
            summary.moonPada.toString(),
            influenceSignature,
            category
        ).joinToString("#").hashCode()

        return options[Math.floorMod(seed, options.size)]
    }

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

        // Weighted planetary score — existing rating logic preserved.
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

        // Retrograde information.
        val retrogradeNames = influences
            .filter { it.isRetrograde }
            .map { it.planetName }

        val retrogradeNote = when {
            retrogradeNames.isEmpty() -> ""

            else ->
                " Retrograde planets (${retrogradeNames.joinToString(", ")}) suggest reviewing ongoing matters, checking details and allowing extra time before important decisions."
        }

        // Overall daily guidance.
        val baseOverall = when (rating) {
            5 -> choose(summary, "overall_5", listOf(
                "The planetary indications are strongly supportive today. Take initiative, make constructive decisions and use your energy to move important plans forward.",
                "Today's transit picture is encouraging. Your efforts can gain momentum when you act with confidence and keep your priorities clear.",
                "A productive day is indicated. Focus on meaningful goals, make use of available opportunities and follow through on the plans that matter."
            ))

            4 -> choose(summary, "overall_4", listOf(
                "Today's planetary indications are encouraging. Consistent effort and thoughtful communication can help you make useful progress.",
                "There is room for steady progress today. Stay organised, respond positively to opportunities and give important matters proper attention.",
                "The day favours a practical and confident approach. Small improvements and well-considered actions can produce encouraging results."
            ))

            3 -> choose(summary, "overall_3", listOf(
                "Today's planetary influences are mixed. Some matters may progress easily while others require patience and a little adjustment.",
                "A balanced approach will serve you well today. Give attention to important responsibilities without becoming distracted by minor setbacks.",
                "The day may bring both opportunities and small challenges. Remain flexible, think before reacting and handle one priority at a time."
            ))

            2 -> choose(summary, "overall_2", listOf(
                "A little extra patience may be helpful today. Review important decisions carefully and avoid unnecessary commitments.",
                "Progress may require more effort than expected. Keep your plans realistic, pay attention to details and do not rush important matters.",
                "Take a measured approach to the day. Focus on essential responsibilities and give complicated situations enough time to settle."
            ))

            else -> choose(summary, "overall_1", listOf(
                "Keep today simple and organised. Complete pending responsibilities and give yourself time to think before making major decisions.",
                "Avoid putting unnecessary pressure on yourself today. Concentrate on essential tasks, maintain patience and proceed carefully.",
                "A cautious approach is advisable. Reduce distractions, review unfinished matters and avoid taking decisions in a hurry."
            ))
        } + retrogradeNote

        // Moon Nakshatra and Pada guidance.
        val moonNakshatraGuidance = when {
            summary.moonNakshatra.isBlank() ->
                "Follow a balanced routine and approach the day with awareness."

            summary.moonPada !in 1..4 ->
                "The Moon is transiting ${summary.moonNakshatra}. Pay attention to your priorities and maintain a balanced approach."

            else -> {
                val padaGuidance = when (summary.moonPada) {
                    1 -> choose(summary, "pada_1", listOf(
                        "Use this influence to begin useful activities, explore fresh ideas and take constructive first steps.",
                        "Initiative is highlighted. Start important tasks with confidence, but give your plans a clear direction.",
                        "This Pada emphasises action and initiative. Put promising ideas into motion through practical steps."
                    ))

                    2 -> choose(summary, "pada_2", listOf(
                        "Give priority to stability, practical decisions and strengthening the foundations of ongoing plans.",
                        "A grounded approach can be helpful. Organise your resources and focus on building something dependable.",
                        "Consistency matters today. Strengthen existing arrangements before taking on too many new responsibilities."
                    ))

                    3 -> choose(summary, "pada_3", listOf(
                        "Communication, learning and the exchange of ideas deserve attention. Express yourself clearly.",
                        "Make room for useful discussions and new information. Listening carefully can improve your decisions.",
                        "This Pada highlights communication and learning. Share ideas thoughtfully and remain open to different viewpoints."
                    ))

                    else -> choose(summary, "pada_4", listOf(
                        "Reflection and emotional balance are important. Resolve unfinished matters without putting pressure on yourself.",
                        "Take time to understand your feelings and complete responsibilities that need a thoughtful approach.",
                        "A reflective approach can bring clarity. Give attention to emotional balance and matters that need closure."
                    ))
                }

                "The Moon is transiting ${summary.moonNakshatra}, Pada ${summary.moonPada}. $padaGuidance"
            }
        }

        val overall = "$baseOverall $moonNakshatraGuidance"

        // Love and relationships.
        val love = when {
            venus?.isRetrograde == true ->
                choose(summary, "love_venus_retrograde", listOf(
                    "Venus is retrograde. Take time to understand relationship expectations. Honest conversations and patience can help resolve old misunderstandings.",
                    "Venus is retrograde. Review relationship expectations before drawing conclusions. Give important conversations time and avoid bringing old disagreements back unnecessarily.",
                    "Venus is retrograde. Relationships may benefit from reflection. Understand each other's expectations and communicate without making assumptions."
                ))

            venus?.traditionallyFavorable == true &&
                moon?.traditionallyFavorable == true ->
                choose(summary, "love_venus_moon", listOf(
                    "Venus and Moon transit indications are supportive. Enjoy meaningful conversations, express affection and make time for someone special.",
                    "Warmth and emotional understanding can strengthen relationships. Share your thoughts openly and appreciate the people close to you.",
                    "A favourable relationship atmosphere is indicated. Spend quality time together and make an effort to understand each other's feelings."
                ))

            venus?.traditionallyFavorable == true ->
                choose(summary, "love_venus", listOf(
                    "A thoughtful approach can bring warmth to relationships. Express your feelings clearly and appreciate the people who matter to you.",
                    "Venus offers supportive relationship indications. A kind gesture or sincere conversation can help strengthen a personal connection.",
                    "Give attention to affection and mutual understanding. Small expressions of appreciation can make relationships feel more positive."
                ))

            moon?.traditionallyFavorable == true ->
                choose(summary, "love_moon", listOf(
                    "Emotional understanding can strengthen personal connections. Listen with care and give loved ones the attention they deserve.",
                    "Your ability to understand others can support relationships today. Be present during conversations and respond with sensitivity.",
                    "Personal connections may benefit from patience and emotional awareness. Make time for the people who support you."
                ))

            else ->
                choose(summary, "love_general", listOf(
                    "Give relationships time and understanding today. Avoid jumping to conclusions and resolve small differences through calm conversation.",
                    "Be careful with sensitive conversations. Listen before responding and allow others the space to explain their point of view.",
                    "Patience can prevent unnecessary misunderstandings. Keep expectations realistic and approach personal matters with consideration."
                ))
        }

        // Career and professional life.
        val career = when {
            mercury?.isRetrograde == true ->
                choose(summary, "career_mercury_retrograde", listOf(
                    "Mercury is retrograde. Double-check emails, documents, schedules and agreements. Reviewing existing plans may be more useful than rushing into new commitments.",
                    "Mercury is retrograde. Pay extra attention to communication, appointments and paperwork. Confirm important details before acting.",
                    "Mercury is retrograde. Revisit pending work, verify information and clarify instructions to reduce avoidable mistakes."
                ))

            mars?.isRetrograde == true ->
                choose(summary, "career_mars_retrograde", listOf(
                    "Mars is retrograde. Review your work strategy and handle workplace disagreements calmly. Channel your energy into completing pending tasks.",
                    "Mars is retrograde. Avoid impulsive reactions at work. Reorganise unfinished tasks and use your energy in a controlled way.",
                    "Mars is retrograde. Patience is useful in professional matters. Review your approach before pushing ahead with difficult tasks."
                ))

            saturn?.isRetrograde == true ->
                choose(summary, "career_saturn_retrograde", listOf(
                    "Saturn is retrograde. Revisit unfinished responsibilities and long-pending work. Consistency, discipline and patience can help you make steady progress.",
                    "Saturn is retrograde. Review long-term responsibilities and correct gaps in your work. Avoid expecting immediate results.",
                    "Saturn is retrograde. Organise delayed tasks and strengthen your working methods through discipline and careful planning."
                ))

            sun?.traditionallyFavorable == true &&
                saturn?.traditionallyFavorable == true ->
                choose(summary, "career_sun_saturn", listOf(
                    "Sun and Saturn transit indications support responsibility and disciplined effort. Take ownership of your work and organise your priorities.",
                    "Professional responsibilities deserve focused attention. A combination of confidence and discipline can help you handle important duties.",
                    "Leadership and consistency are highlighted. Be dependable, manage your time carefully and follow through on commitments."
                ))

            mercury?.traditionallyFavorable == true ->
                choose(summary, "career_mercury", listOf(
                    "Mercury's transit indication supports communication, planning and learning. Use your ideas constructively and verify important details.",
                    "Good planning and clear communication can help with professional tasks. Use opportunities to learn and improve your working methods.",
                    "Conversations, information and practical thinking may prove useful. Organise your ideas before presenting them."
                ))

            else ->
                choose(summary, "career_general", listOf(
                    "Concentrate on your current responsibilities. Avoid unnecessary workplace disagreements and follow a clear, practical approach to your tasks.",
                    "Keep your professional priorities realistic. Complete pending work carefully and avoid getting involved in avoidable disputes.",
                    "Steady effort is more useful than rushing today. Focus on the quality of your work and communicate professionally."
                ))
        }

        // Money and financial matters.
        val finance = when {
            jupiter?.isRetrograde == true ->
                choose(summary, "finance_jupiter_retrograde", listOf(
                    "Jupiter is retrograde. Review savings, long-term plans and existing financial commitments. Consider the details carefully before making major financial decisions.",
                    "Jupiter is retrograde. Reassess your financial goals and review existing commitments. Avoid making major decisions based only on expectations.",
                    "Jupiter is retrograde. This is a useful time to examine savings and future plans. Take a careful look at your financial priorities."
                ))

            mercury?.isRetrograde == true ->
                choose(summary, "finance_mercury_retrograde", listOf(
                    "Mercury is retrograde. Verify payment details, calculations, contracts and financial documents. Avoid acting on incomplete information.",
                    "Mercury is retrograde. Check transactions and written agreements carefully. A small verification now may prevent confusion later.",
                    "Mercury is retrograde. Be attentive with accounts, payments and financial communication. Confirm figures before approving anything."
                ))

            jupiter?.traditionallyFavorable == true &&
                mercury?.traditionallyFavorable == true ->
                choose(summary, "finance_jupiter_mercury", listOf(
                    "Jupiter and Mercury transit indications support thoughtful financial planning. Compare available options and focus on long-term stability.",
                    "Financial planning may benefit from clear thinking and a broader perspective. Review options before making commitments.",
                    "The transit combination encourages careful planning. Give priority to savings, sensible budgeting and well-informed choices."
                ))

            jupiter?.traditionallyFavorable == true ->
                choose(summary, "finance_jupiter", listOf(
                    "Give attention to savings and future financial goals. A measured approach to spending can help strengthen financial stability.",
                    "Long-term financial planning deserves attention. Review your priorities and avoid spending more than necessary.",
                    "Focus on building financial stability through sensible budgeting and careful consideration of future needs."
                ))

            else ->
                choose(summary, "finance_general", listOf(
                    "Keep spending under control and review your regular financial obligations. Be careful with speculative decisions and unclear financial agreements.",
                    "Avoid unnecessary purchases and examine financial commitments before accepting them. Practical budgeting can help maintain balance.",
                    "Give priority to essential expenses. Avoid rushed financial decisions and make sure you understand the details of any agreement."
                ))
        }

        // Health and general wellbeing.
        val health = when {
            moon?.traditionallyFavorable == true &&
                sun?.traditionallyFavorable == true ->
                choose(summary, "health_sun_moon", listOf(
                    "A balanced routine can support your general wellbeing. Make time for regular meals, hydration, adequate rest and moderate physical activity.",
                    "The day encourages attention to overall wellbeing. Maintain a sensible routine and balance activity with sufficient rest.",
                    "Support your energy through regular meals, hydration and moderate activity. Avoid allowing a busy schedule to disturb your routine."
                ))

            moon?.traditionallyFavorable == true ->
                choose(summary, "health_moon", listOf(
                    "Pay attention to your emotional wellbeing and daily routine. Take short breaks, stay hydrated and make enough time for rest.",
                    "A calm routine can support your general wellbeing. Avoid unnecessary stress and give yourself time to relax between activities.",
                    "Emotional balance deserves attention. Maintain healthy daily habits and make space for proper rest."
                ))

            else ->
                choose(summary, "health_general", listOf(
                    "Avoid overexertion and maintain a consistent routine. Adequate sleep, regular meals and time to relax can help you feel more balanced.",
                    "Do not ignore the need for rest. Keep your schedule manageable and maintain regular daily habits.",
                    "Give your body enough time to recover from a busy routine. Prioritise sleep, balanced meals and sensible activity."
                ))
        }

        // Family and home.
        val family = when {
            venus?.isRetrograde == true ||
                mercury?.isRetrograde == true ->
                choose(summary, "family_retrograde", listOf(
                    "Old family matters or unfinished conversations may need attention. Speak openly, listen patiently and avoid unnecessary misunderstandings.",
                    "Family discussions may benefit from extra care. Clarify what you mean and avoid allowing small communication gaps to grow.",
                    "Take a thoughtful approach to family matters. Resolve pending conversations patiently and give everyone a chance to be heard."
                ))

            moon?.traditionallyFavorable == true ->
                choose(summary, "family_moon", listOf(
                    "The Moon's transit indication supports family connection. Spend quality time with loved ones and share responsibilities at home.",
                    "A little attention to home and family can strengthen personal bonds. Make time for meaningful conversations and shared activities.",
                    "Family relationships may benefit from warmth and understanding. Support one another and appreciate the efforts made at home."
                ))

            else ->
                choose(summary, "family_general", listOf(
                    "A considerate attitude can maintain harmony at home. Give family members time to express themselves and handle discussions with patience.",
                    "Be attentive to the needs of people at home. Small acts of cooperation can make everyday responsibilities easier.",
                    "Avoid unnecessary arguments over minor matters. A calm discussion and willingness to cooperate can help maintain peace at home."
                ))
        }

        // Existing deterministic lucky values preserved.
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
