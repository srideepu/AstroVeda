
package com.astroveda.app.data.model

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object HoroscopeContentProvider {

    fun getHoroscope(rashiId: Int): DailyHoroscope? {

        val date = SimpleDateFormat(
            "yyyy-MM-dd",
            Locale.US
        ).format(Date())

        val content = when (rashiId) {

            1 -> DailyHoroscope(
                1, date,
                "A good day to take initiative while thinking carefully before making important decisions.",
                "Open communication can strengthen relationships. Avoid unnecessary arguments.",
                "Your confidence can help you move forward with pending work. Focus on priorities.",
                "Review expenses before making purchases. Avoid impulsive financial decisions.",
                "Maintain a balanced routine and give yourself enough rest.",
                "A little patience and understanding can improve the atmosphere at home.",
                9, "Red", "Morning", 4
            )

            2 -> DailyHoroscope(
                2, date,
                "Steady progress is more valuable than rushing. Focus on completing what you started.",
                "A thoughtful gesture may bring warmth to a close relationship.",
                "Practical planning can help you handle responsibilities effectively.",
                "Keep your budget organised and review ongoing commitments.",
                "Regular meals and a consistent sleep schedule can support your wellbeing.",
                "Spend some quality time with family members.",
                6, "White", "Afternoon", 4
            )

            3 -> DailyHoroscope(
                3, date,
                "Communication and curiosity can help you explore useful opportunities.",
                "Make time for honest conversations and listen carefully.",
                "Sharing ideas and collaborating may help move work forward.",
                "Compare options carefully before spending or investing.",
                "Take short breaks if your day becomes mentally demanding.",
                "A friendly conversation can bring family members closer.",
                5, "Green", "Morning", 4
            )

            4 -> DailyHoroscope(
                4, date,
                "A calm and thoughtful approach can help you manage today's responsibilities.",
                "Express your feelings clearly instead of expecting others to guess them.",
                "Organise pending tasks before taking on additional responsibilities.",
                "Avoid lending or borrowing without understanding the terms.",
                "Make time for relaxation and emotional balance.",
                "Family conversations may need extra patience and understanding.",
                2, "Silver", "Evening", 3
            )

            5 -> DailyHoroscope(
                5, date,
                "Your leadership qualities can be useful when combined with humility and patience.",
                "Appreciation and attention can strengthen personal connections.",
                "Take responsibility for important tasks and recognise your team's contribution.",
                "Think about long-term value rather than appearances when spending.",
                "Moderate physical activity can help maintain your energy.",
                "Your encouragement may motivate someone in the family.",
                1, "Gold", "Morning", 4
            )

            6 -> DailyHoroscope(
                6, date,
                "Attention to detail can help you make steady progress today.",
                "Avoid overanalysing small misunderstandings in relationships.",
                "Organising documents and schedules can improve productivity.",
                "Check details carefully before agreeing to financial commitments.",
                "A regular routine can help you feel more balanced.",
                "Offer practical help while respecting others' independence.",
                5, "Green", "Afternoon", 4
            )

            7 -> DailyHoroscope(
                7, date,
                "Cooperation and balanced decisions can make the day more productive.",
                "Make space for mutual understanding and meaningful conversation.",
                "Partnerships may benefit from clear expectations and fair discussions.",
                "Balance personal spending with shared financial responsibilities.",
                "Avoid overloading your schedule. Make time to unwind.",
                "A peaceful discussion can help resolve a family matter.",
                7, "Blue", "Evening", 4
            )

            8 -> DailyHoroscope(
                8, date,
                "Patience and determination can help you handle complicated situations.",
                "Trust grows through honesty and consistent actions.",
                "Work through difficult tasks one step at a time.",
                "Be cautious with speculative decisions and review financial details.",
                "Rest and a balanced routine deserve your attention.",
                "Avoid reacting immediately during sensitive family discussions.",
                9, "Maroon", "Morning", 3
            )

            9 -> DailyHoroscope(
                9, date,
                "A positive attitude can encourage you to learn and explore new possibilities.",
                "Shared interests and open conversations can bring people closer.",
                "Learning a new skill may support your longer-term career goals.",
                "Keep travel and shopping expenses within your budget.",
                "Outdoor activity may help refresh your mind.",
                "Consider making time for a family outing or shared activity.",
                3, "Yellow", "Afternoon", 4
            )

            10 -> DailyHoroscope(
                10, date,
                "Discipline and consistency can help you make meaningful progress.",
                "Show appreciation through small, dependable actions.",
                "Prioritise important responsibilities and avoid unnecessary distractions.",
                "A structured savings plan can support your financial goals.",
                "Do not ignore rest while managing a busy schedule.",
                "Your reliability can make a positive difference at home.",
                8, "Navy Blue", "Morning", 4
            )

            11 -> DailyHoroscope(
                11, date,
                "Fresh ideas may be useful when supported by practical planning.",
                "Give others room to express themselves and understand their perspective.",
                "Networking and exchanging ideas may introduce useful possibilities.",
                "Research carefully before making financial commitments.",
                "Maintain balance between screen time, activity and rest.",
                "Reconnect with someone you have not spoken to recently.",
                4, "Electric Blue", "Evening", 4
            )

            12 -> DailyHoroscope(
                12, date,
                "Creativity and sensitivity can help you approach situations with understanding.",
                "Kindness and clear communication can strengthen emotional bonds.",
                "Use your imagination while keeping work plans realistic.",
                "Keep track of small expenses and avoid unclear financial agreements.",
                "Quiet time and a consistent routine may help you recharge.",
                "A supportive conversation can improve family understanding.",
                7, "Sea Green", "Morning", 4
            )

            else -> return null
        }

        return content
    }
}
