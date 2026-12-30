
package com.astroveda.app.ui.screens

import android.content.Intent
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.astroveda.app.data.model.DailyHoroscope
import com.astroveda.app.data.model.Rashi
import com.astroveda.app.ui.theme.Gold
import com.astroveda.app.ui.theme.Muted
import com.astroveda.app.ui.theme.Night
import com.astroveda.app.ui.theme.Panel
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@Composable
fun HoroscopeDetailScreen(
    rashi: Rashi,
    horoscope: DailyHoroscope? = null,
    modifier: Modifier = Modifier,
    onBack: () -> Unit = {}
) {
    var dayOffset by remember { mutableIntStateOf(0) }

    val context = LocalContext.current

    val calendar = Calendar.getInstance()
    calendar.add(Calendar.DAY_OF_YEAR, dayOffset)

    val dateText = SimpleDateFormat(
        "EEEE, dd MMMM yyyy",
        Locale.getDefault()
    ).format(calendar.time)

    val dayLabel = when (dayOffset) {
        -1 -> "Yesterday"
        0 -> "Today"
        1 -> "Tomorrow"
        else -> dateText
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Night)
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
                    containerColor = Color(0xFF493653)
                )
            ) {
                Text("← Back")
            }

            Button(
                onClick = {
                    val shareText = """
                        AstroVeda - Daily Horoscope

                        Rashi: ${rashi.name} (${rashi.englishName})
                        Date: $dateText

                        Explore your Vedic astrology journey with AstroVeda.
                    """.trimIndent()

                    val intent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, shareText)
                    }

                    context.startActivity(
                        Intent.createChooser(
                            intent,
                            "Share Horoscope"
                        )
                    )
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = Gold,
                    contentColor = Night
                )
            ) {
                Text("Share")
            }
        }

        Text(
            text = "Daily Horoscope",
            color = Color.White,
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(
                containerColor = Panel
            )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = rashi.symbol,
                    color = Gold,
                    fontSize = 48.sp
                )

                Column {
                    Text(
                        text = rashi.name,
                        color = Gold,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = "${rashi.englishName} · Vedic Moon Sign",
                        color = Muted,
                        fontSize = 12.sp
                    )
                }
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = Panel
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = dateText,
                    color = Color.White,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = dayLabel,
                    color = Gold,
                    fontSize = 13.sp
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Button(
                        onClick = { dayOffset-- },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF493653)
                        )
                    ) {
                        Text("Yesterday")
                    }

                    Button(
                        onClick = { dayOffset = 0 },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Gold,
                            contentColor = Night
                        )
                    ) {
                        Text("Today")
                    }

                    Button(
                        onClick = { dayOffset++ },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF493653)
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
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Panel
                )
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        "Your daily prediction",
                        color = Gold,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        "Horoscope predictions are being prepared for ${rashi.name}.",
                        color = Color.White,
                        fontSize = 14.sp
                    )

                    Text(
                        "Verified Vedic astrology calculations and daily prediction content will appear here.",
                        color = Muted,
                        fontSize = 12.sp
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
                colors = CardDefaults.cardColors(
                    containerColor = Panel
                )
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        "Lucky Details",
                        color = Gold,
                        fontWeight = FontWeight.Bold
                    )
                    Text("Lucky Number: ${horoscope.luckyNumber}", color = Color.White)
                    Text("Lucky Colour: ${horoscope.luckyColour}", color = Color.White)
                    Text("Lucky Time: ${horoscope.luckyTime}", color = Color.White)
                    Text("Rating: ${horoscope.rating}/5", color = Color.White)
                }
            }
        }

        Spacer(modifier = Modifier.padding(4.dp))

        Text(
            "AstroVeda · Vedic Astrology",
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
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = Panel
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            Text(
                title,
                color = Gold,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                content,
                color = Color.White,
                fontSize = 14.sp
            )
        }
    }
}
