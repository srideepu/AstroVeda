
package com.astroveda.app.ui.screens

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.astroveda.app.data.model.DailyHoroscope
import com.astroveda.app.data.model.Rashi
import com.astroveda.app.ui.theme.DeepOrange
import com.astroveda.app.ui.theme.Hairline
import com.astroveda.app.ui.theme.Ink
import com.astroveda.app.ui.theme.Muted
import com.astroveda.app.ui.theme.Sunrise
import com.astroveda.app.ui.theme.Tint
import com.astroveda.app.ui.theme.White
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

@Composable
fun HoroscopeDetailScreen(
    rashi: Rashi,
    horoscope: DailyHoroscope? = null,
    modifier: Modifier = Modifier,
    onBack: () -> Unit = {},
    dayOffset: Int = 0,
    onDayOffsetChange: (Int) -> Unit = {}
) {
    val context = LocalContext.current

    val calendar = Calendar.getInstance(
        TimeZone.getTimeZone("Asia/Kolkata"),
        Locale.getDefault()
    )
    calendar.add(Calendar.DAY_OF_YEAR, dayOffset)

    val dateText = SimpleDateFormat(
        "EEEE, dd MMMM yyyy",
        Locale.getDefault()
    ).apply {
        timeZone = TimeZone.getTimeZone("Asia/Kolkata")
    }.format(calendar.time)

    val dayLabel = when (dayOffset) {
        -1 -> "Yesterday"
        0 -> "Today"
        1 -> "Tomorrow"
        else -> dateText
    }

    val shareText = if (horoscope != null) {
        """
            AstroVeda - Daily Horoscope

            Rashi: ${rashi.name} (${rashi.englishName})
            Date: $dateText

            OVERALL
            ${horoscope.overview}

            LOVE & RELATIONSHIPS
            ${horoscope.love}

            CAREER & BUSINESS
            ${horoscope.career}

            FINANCE
            ${horoscope.finance}

            HEALTH
            ${horoscope.health}

            FAMILY
            ${horoscope.family}

            LUCKY DETAILS
            Lucky Number: ${horoscope.luckyNumber}
            Lucky Colour: ${horoscope.luckyColour}
            Lucky Time: ${horoscope.luckyTime}
            Rating: ${horoscope.rating}/5

            Explore your Vedic astrology journey with AstroVeda.
        """.trimIndent()
    } else {
        """
            AstroVeda - Daily Horoscope

            Rashi: ${rashi.name} (${rashi.englishName})
            Date: $dateText

            Explore your Vedic astrology journey with AstroVeda.
        """.trimIndent()
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(White)
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Button(
                onClick = onBack,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Ink,
                    contentColor = White
                )
            ) {
                Text("← Back")
            }

            Button(
                onClick = {
                    val intent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, shareText)
                    }

                    context.startActivity(
                        Intent.createChooser(intent, "Share Horoscope")
                    )
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = Sunrise,
                    contentColor = Ink
                )
            ) {
                Text("Share")
            }
        }

        Text(
            text = "Daily Horoscope",
            color = Ink,
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(
                containerColor = Tint
            )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = rashi.symbol,
                    color = DeepOrange,
                    fontSize = 48.sp
                )

                Column {
                    Text(
                        text = rashi.name,
                        color = Ink,
                        fontSize = 23.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = "${rashi.englishName} · Vedic Moon Sign",
                        color = Muted,
                        fontSize = 13.sp
                    )
                }
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(
                containerColor = White
            ),
            border = BorderStroke(1.dp, Hairline)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = dateText,
                    color = Ink,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = dayLabel,
                    color = DeepOrange,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Button(
                        onClick = {
                            onDayOffsetChange(dayOffset - 1)
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Tint,
                            contentColor = DeepOrange
                        )
                    ) {
                        Text("Yesterday")
                    }

                    Button(
                        onClick = {
                            onDayOffsetChange(0)
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Sunrise,
                            contentColor = Ink
                        )
                    ) {
                        Text("Today")
                    }

                    Button(
                        onClick = {
                            onDayOffsetChange(dayOffset + 1)
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Tint,
                            contentColor = DeepOrange
                        )
                    ) {
                        Text("Tomorrow")
                    }
                }
            }
        }

        if (horoscope == null) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(
                    containerColor = White
                ),
                border = BorderStroke(1.dp, Hairline)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Your daily prediction",
                        color = DeepOrange,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = "Horoscope predictions are being prepared for ${rashi.name}.",
                        color = Ink,
                        fontSize = 14.sp
                    )
                }
            }
        } else {
            HoroscopeSection("Overall", horoscope.overview)
            HoroscopeSection("Love & Relationships", horoscope.love)
            HoroscopeSection("Career & Business", horoscope.career)
            HoroscopeSection("Finance", horoscope.finance)
            HoroscopeSection("Health", horoscope.health)
            HoroscopeSection("Family", horoscope.family)

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Tint
                )
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(9.dp)
                ) {
                    Text(
                        text = "Lucky Details",
                        color = DeepOrange,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )

                    Text(
                        "Lucky Number: ${horoscope.luckyNumber}",
                        color = Ink
                    )
                    Text(
                        "Lucky Colour: ${horoscope.luckyColour}",
                        color = Ink
                    )
                    Text(
                        "Lucky Time: ${horoscope.luckyTime}",
                        color = Ink
                    )
                    Text(
                        "Rating: ${horoscope.rating}/5",
                        color = Ink
                    )
                }
            }
        }

        Spacer(modifier = Modifier.padding(4.dp))

        Text(
            text = "AstroVeda · Vedic Astrology",
            color = Muted,
            fontSize = 11.sp,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )
    }
}

@Composable
private fun HoroscopeSection(
    title: String,
    content: String
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = White
        ),
        border = BorderStroke(1.dp, Hairline)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            Text(
                text = title,
                color = DeepOrange,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = content,
                color = Ink,
                fontSize = 15.sp,
                lineHeight = 23.sp
            )
        }
    }
}
