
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.Stars
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.astroveda.app.ui.theme.Night

private val Gold = Color(0xFFE7C783)
private val MutedGold = Color(0xFFB99A60)
private val CardPurple = Color(0xFF211B3D)
private val SoftText = Color(0xFFC8C2D6)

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
            .padding(horizontal = 20.dp)
    ) {

        Spacer(modifier = Modifier.height(22.dp))

        // App header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = "ASTROVEDA",
                    color = Gold,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 3.sp
                )

                Spacer(modifier = Modifier.height(5.dp))

                Text(
                    text = "Your cosmic journey",
                    color = SoftText,
                    fontSize = 12.sp
                )
            }

            Surface(
                modifier = Modifier
                    .size(46.dp)
                    .clickable { onPersonalizeClick() },
                shape = CircleShape,
                color = CardPurple
            ) {
                Box(
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Person,
                        contentDescription = "Profile",
                        tint = Gold,
                        modifier = Modifier.size(23.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(28.dp))

        // Welcome section
        Text(
            text = "Namaste 🙏",
            color = Color.White,
            fontSize = 27.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "Discover what the stars have in store for you.",
            color = SoftText,
            fontSize = 14.sp
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Main horoscope card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clickable {
                    onFeatureClick(
                        "Daily Horoscope",
                        "Your daily Vedic horoscope based on your Moon sign."
                    )
                },
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(
                containerColor = CardPurple
            )
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                Color(0xFF49346C),
                                Color(0xFF241C43),
                                Color(0xFF17152D)
                            )
                        )
                    )
                    .padding(22.dp)
            ) {
                Column {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Filled.Stars,
                            contentDescription = null,
                            tint = Gold,
                            modifier = Modifier.size(20.dp)
                        )

                        Spacer(modifier = Modifier.width(8.dp))

                        Text(
                            text = "YOUR DAILY GUIDANCE",
                            color = Gold,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.5.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    Text(
                        text = "The universe\nhas a message for you.",
                        color = Color.White,
                        fontSize = 25.sp,
                        lineHeight = 32.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "Explore your daily horoscope through the wisdom of Vedic astrology.",
                        color = Color(0xFFD5CDE3),
                        fontSize = 13.sp,
                        lineHeight = 20.sp
                    )

                    Spacer(modifier = Modifier.height(22.dp))

                    Surface(
                        shape = RoundedCornerShape(30.dp),
                        color = Gold
                    ) {
                        Row(
                            modifier = Modifier.padding(
                                horizontal = 18.dp,
                                vertical = 11.dp
                            ),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Read Horoscope",
                                color = Color(0xFF21172F),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )

                            Spacer(modifier = Modifier.width(8.dp))

                            Icon(
                                Icons.Filled.ChevronRight,
                                contentDescription = null,
                                tint = Color(0xFF21172F),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }

                Icon(
                    imageVector = Icons.Filled.Stars,
                    contentDescription = null,
                    tint = Color(0x33E7C783),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(65.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(30.dp))

        // Quick access section
        Text(
            text = "Explore Astrology",
            color = Color.White,
            fontSize = 19.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(5.dp))

        Text(
            text = "Ancient wisdom, made personal.",
            color = SoftText,
            fontSize = 12.sp
        )

        Spacer(modifier = Modifier.height(16.dp))

        FeatureTile(
            title = "Birth Kundli",
            subtitle = "Your planetary positions and birth chart",
            icon = Icons.Filled.Stars,
            onClick = {
                onFeatureClick(
                    "Birth Kundli",
                    "Explore your Vedic birth chart."
                )
            }
        )

        Spacer(modifier = Modifier.height(12.dp))

        FeatureTile(
            title = "Daily Panchang",
            subtitle = "Tithi, Nakshatra, Yoga and auspicious timings",
            icon = Icons.Filled.CalendarMonth,
            onClick = {
                onFeatureClick(
                    "Daily Panchang",
                    "Explore today's Vedic Panchang."
                )
            }
        )

        Spacer(modifier = Modifier.height(12.dp))

        FeatureTile(
            title = "Nakshatra",
            subtitle = "Discover the meaning of your birth star",
            icon = Icons.Filled.Stars,
            onClick = {
                onFeatureClick(
                    "Nakshatra",
                    "Discover your birth Nakshatra."
                )
            }
        )

        Spacer(modifier = Modifier.height(12.dp))

        FeatureTile(
            title = "Vedic Remedies",
            subtitle = "Explore traditional astrological guidance",
            icon = Icons.Filled.SelfImprovement,
            onClick = {
                onFeatureClick(
                    "Vedic Remedies",
                    "Explore traditional Vedic remedies."
                )
            }
        )

        Spacer(modifier = Modifier.height(28.dp))

        // Daily inspiration
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color(0xFF19162E)
            )
        ) {
            Row(
                modifier = Modifier.padding(18.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Filled.WbSunny,
                    contentDescription = null,
                    tint = Gold,
                    modifier = Modifier.size(30.dp)
                )

                Spacer(modifier = Modifier.width(14.dp))

                Column {
                    Text(
                        text = "Wisdom of the Day",
                        color = Gold,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(5.dp))

                    Text(
                        text = "Every new day is an opportunity to grow in wisdom and awareness.",
                        color = SoftText,
                        fontSize = 12.sp,
                        lineHeight = 18.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(26.dp))

        Text(
            text = "ASTROVEDA  •  VEDIC ASTROLOGY",
            color = MutedGold,
            fontSize = 10.sp,
            letterSpacing = 1.2.sp,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )

        Spacer(modifier = Modifier.height(18.dp))
    }
}

@Composable
private fun FeatureTile(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = CardPurple
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(17.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                modifier = Modifier.size(46.dp),
                shape = RoundedCornerShape(14.dp),
                color = Color(0xFF382C56)
            ) {
                Box(
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = Gold,
                        modifier = Modifier.size(23.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = title,
                    color = Color.White,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = subtitle,
                    color = SoftText,
                    fontSize = 11.sp,
                    lineHeight = 16.sp
                )
            }

            Icon(
                imageVector = Icons.Filled.KeyboardArrowRight,
                contentDescription = "Open $title",
                tint = Gold,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}
