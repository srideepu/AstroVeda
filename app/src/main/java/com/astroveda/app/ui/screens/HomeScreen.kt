
package com.astroveda.app.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.astroveda.app.ui.theme.DeepOrange
import com.astroveda.app.ui.theme.Gold
import com.astroveda.app.ui.theme.GoldLight
import com.astroveda.app.ui.theme.Hairline
import com.astroveda.app.ui.theme.Ink
import com.astroveda.app.ui.theme.Muted
import com.astroveda.app.ui.theme.Sunrise
import com.astroveda.app.ui.theme.Tint
import com.astroveda.app.ui.theme.White
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun HomeScreen(
    modifier: Modifier = Modifier,
    onFeatureClick: (String, String) -> Unit,
    onPersonalizeClick: () -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(White)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
    ) {
        Spacer(modifier = Modifier.height(22.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            SunMark(
                modifier = Modifier.size(25.dp),
                color = Gold
            )

            Spacer(modifier = Modifier.width(9.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "AstroVeda",
                    color = Ink,
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold,
                    fontSize = 22.sp
                )

                Text(
                    text = "Your cosmic journey",
                    color = Muted,
                    fontSize = 13.sp
                )
            }

            Surface(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .clickable { onPersonalizeClick() },
                shape = CircleShape,
                color = Ink
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Filled.Person,
                        contentDescription = "Personalize your profile",
                        tint = GoldLight,
                        modifier = Modifier.size(23.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(28.dp))

        Text(
            text = "Namaste",
            color = Ink,
            fontFamily = FontFamily.Serif,
            fontWeight = FontWeight.Bold,
            fontSize = 40.sp
        )

        Spacer(modifier = Modifier.height(7.dp))

        Text(
            text = "Discover what the stars have in store for you.",
            color = Muted,
            fontSize = 16.sp,
            lineHeight = 24.sp
        )

        Spacer(modifier = Modifier.height(25.dp))

        // Daily horoscope hero card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clickable {
                    onFeatureClick(
                        "Daily Horoscope",
                        "Your daily Vedic horoscope based on your Moon sign."
                    )
                },
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(
                containerColor = Sunrise
            )
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(22.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(end = 35.dp)
                ) {
                    Text(
                        text = "Your daily guidance",
                        color = Ink,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold
                    )

                    Spacer(modifier = Modifier.height(15.dp))

                    Text(
                        text = "The universe has a message for you.",
                        color = Ink,
                        fontFamily = FontFamily.Serif,
                        fontWeight = FontWeight.Bold,
                        fontSize = 28.sp,
                        lineHeight = 33.sp
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "Explore your daily horoscope through the wisdom of Vedic astrology.",
                        color = Ink.copy(alpha = 0.82f),
                        fontSize = 14.sp,
                        lineHeight = 21.sp
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(30.dp))
                            .background(Ink)
                            .padding(
                                horizontal = 17.dp,
                                vertical = 11.dp
                            ),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Read Horoscope",
                            color = White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )

                        Spacer(modifier = Modifier.width(7.dp))

                        Icon(
                            imageVector = Icons.Filled.ChevronRight,
                            contentDescription = null,
                            tint = White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                SunMark(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(56.dp),
                    color = Ink.copy(alpha = 0.35f)
                )
            }
        }

        Spacer(modifier = Modifier.height(30.dp))

        Text(
            text = "Explore Astrology",
            color = Ink,
            fontFamily = FontFamily.Serif,
            fontWeight = FontWeight.Bold,
            fontSize = 24.sp
        )

        Spacer(modifier = Modifier.height(5.dp))

        Text(
            text = "Ancient wisdom, made personal.",
            color = Muted,
            fontSize = 14.sp
        )

        Spacer(modifier = Modifier.height(17.dp))

        // Corrected: Daily Horoscope opens Rashi selection
        FeatureTile(
            title = "Daily Horoscope",
            subtitle = "Your Vedic horoscope based on your Moon sign",
            icon = Icons.Filled.Stars,
            onClick = {
                onFeatureClick(
                    "Daily Horoscope",
                    "Your daily Vedic horoscope based on your Moon sign."
                )
            }
        )

        Spacer(modifier = Modifier.height(12.dp))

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

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(
                containerColor = White
            ),
            border = androidx.compose.foundation.BorderStroke(
                1.dp,
                Hairline
            )
        ) {
            Row(
                modifier = Modifier.padding(18.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(15.dp))
                        .background(Tint),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.WbSunny,
                        contentDescription = null,
                        tint = DeepOrange,
                        modifier = Modifier.size(25.dp)
                    )
                }

                Spacer(modifier = Modifier.width(14.dp))

                Column {
                    Text(
                        text = "Wisdom of the Day",
                        color = Ink,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold
                    )

                    Spacer(modifier = Modifier.height(5.dp))

                    Text(
                        text = "Every new day is an opportunity to grow in wisdom and awareness.",
                        color = Muted,
                        fontSize = 13.sp,
                        lineHeight = 19.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(26.dp))

        Text(
            text = "ASTROVEDA  •  VEDIC ASTROLOGY",
            color = Muted,
            fontSize = 10.sp,
            letterSpacing = 1.2.sp,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )

        Spacer(modifier = Modifier.height(22.dp))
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
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = White
        ),
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            Hairline
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(15.dp))
                    .background(Tint),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = DeepOrange,
                    modifier = Modifier.size(24.dp)
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = title,
                    color = Ink,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.SemiBold
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = subtitle,
                    color = Muted,
                    fontSize = 13.sp,
                    lineHeight = 18.sp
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

@Composable
private fun SunMark(
    modifier: Modifier = Modifier,
    color: Color
) {
    Canvas(modifier = modifier) {
        val centerX = size.width / 2f
        val centerY = size.height / 2f
        val radius = size.minDimension * 0.19f
        val innerRay = size.minDimension * 0.32f
        val outerRay = size.minDimension * 0.43f

        drawCircle(
            color = color,
            radius = radius,
            center = androidx.compose.ui.geometry.Offset(
                centerX,
                centerY
            ),
            style = androidx.compose.ui.graphics.drawscope.Stroke(
                width = 1.5.dp.toPx()
            )
        )

        for (i in 0 until 8) {
            val angle = (i * 45.0 * Math.PI / 180.0).toFloat()

            val startX = centerX + cos(angle) * innerRay
            val startY = centerY + sin(angle) * innerRay
            val endX = centerX + cos(angle) * outerRay
            val endY = centerY + sin(angle) * outerRay

            drawLine(
                color = color,
                start = androidx.compose.ui.geometry.Offset(
                    startX,
                    startY
                ),
                end = androidx.compose.ui.geometry.Offset(
                    endX,
                    endY
                ),
                strokeWidth = 1.5.dp.toPx(),
                cap = StrokeCap.Round
            )
        }
    }
}
