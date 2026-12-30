
package com.astroveda.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Stars
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.astroveda.app.ui.theme.Gold
import com.astroveda.app.ui.theme.Muted
import com.astroveda.app.ui.theme.Night
import com.astroveda.app.ui.theme.Panel

@Composable
fun HomeScreen(
    modifier: Modifier = Modifier,
    onFeatureClick: (String, String) -> Unit,
    onPersonalizeClick: () -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Night)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 22.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    "NAMASTE",
                    color = Gold,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.sp
                )

                Text(
                    "AstroVeda",
                    color = Color.White,
                    fontSize = 30.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    "Ancient wisdom. Modern life.",
                    color = Muted,
                    fontSize = 14.sp
                )
            }

            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(Panel, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Filled.Stars,
                    contentDescription = "AstroVeda",
                    tint = Gold,
                    modifier = Modifier.size(27.dp)
                )
            }
        }

        Card(
            colors = CardDefaults.cardColors(containerColor = Panel),
            shape = RoundedCornerShape(22.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    "YOUR COSMIC DAY",
                    color = Gold,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.5.sp
                )

                Text(
                    "Discover what today holds",
                    color = Color.White,
                    fontSize = 21.sp,
                    fontWeight = FontWeight.SemiBold
                )

                Text(
                    "Your daily astrology essentials, all in one place.",
                    color = Muted,
                    fontSize = 14.sp
                )

                Spacer(Modifier.height(4.dp))

                Text(
                    "Personalise your experience  →",
                    color = Gold,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.clickable {
                        onPersonalizeClick()
                    }
                )
            }
        }

        Text(
            "Explore Astrology",
            color = Color.White,
            fontSize = 19.sp,
            fontWeight = FontWeight.Bold
        )

        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            FeatureTile(
                "Kundli",
                "Birth chart and planetary positions",
                "✧"
            ) {
                onFeatureClick(
                    "Your Kundli",
                    "Create and explore your Vedic birth chart"
                )
            }

            FeatureTile(
                "Daily Horoscope",
                "Insights for all 12 zodiac signs",
                "☼"
            ) {
                onFeatureClick(
                    "Daily Horoscope",
                    "Your daily zodiac predictions"
                )
            }

            FeatureTile(
                "Panchang",
                "Tithi, Nakshatra and auspicious timings",
                "◷"
            ) {
                onFeatureClick(
                    "Daily Panchang",
                    "Tithi, Nakshatra, Yoga and Karana"
                )
            }

            FeatureTile(
                "Kundli Matching",
                "Traditional 36 Guna compatibility",
                "♡"
            ) {
                onFeatureClick(
                    "Kundli Matching",
                    "Explore traditional horoscope compatibility"
                )
            }
        }

        Text(
            "AstroVeda · Version 1.0.0",
            color = Muted,
            fontSize = 11.sp,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )
    }
}

@Composable
private fun FeatureTile(
    title: String,
    subtitle: String,
    symbol: String,
    onClick: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Panel),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .background(
                        Color(0xFF38294F),
                        RoundedCornerShape(13.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    symbol,
                    color = Gold,
                    fontSize = 23.sp
                )
            }

            Column(
                Modifier
                    .weight(1f)
                    .padding(start = 13.dp)
            ) {
                Text(
                    title,
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp
                )

                Text(
                    subtitle,
                    color = Muted,
                    fontSize = 12.sp
                )
            }

            Text(
                "›",
                color = Gold,
                fontSize = 25.sp
            )
        }
    }
}
