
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
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.BorderStroke
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import com.astroveda.app.data.model.Rashi
import com.astroveda.app.data.model.RashiData
import com.astroveda.app.ui.theme.Ink
import com.astroveda.app.ui.theme.Muted
import com.astroveda.app.ui.theme.Sunrise
import com.astroveda.app.ui.theme.Tint
import com.astroveda.app.ui.theme.White

private val Cream = Color(0xFFFAF7F2)
private val CardCream = Color(0xFFFFFDF9)
private val WarmBorder = Color(0xFFEDE2D3)
private val GoldAccent = Color(0xFFD6A64A)

private data class ZodiacStyle(
    val glyph: String,
    val date: String,
    val background: Color,
    val foreground: Color
)

private val zodiacStyles = listOf(
    ZodiacStyle("♈", "Mar 21 - Apr 19", Color(0xFF9F4938), Color(0xFFFFD98A)),
    ZodiacStyle("♉", "Apr 20 - May 20", Color(0xFFAA7835), Color(0xFFFFE0A0)),
    ZodiacStyle("♊", "May 21 - Jun 20", Color(0xFFC18B35), Color(0xFFFFE9B2)),
    ZodiacStyle("♋", "Jun 21 - Jul 22", Color(0xFFC66B50), Color(0xFFFFD9A0)),
    ZodiacStyle("♌", "Jul 23 - Aug 22", Color(0xFFB86A27), Color(0xFFFFE09A)),
    ZodiacStyle("♍", "Aug 23 - Sep 22", Color(0xFF78804D), Color(0xFFFFE3A0)),
    ZodiacStyle("♎", "Sep 23 - Oct 22", Color(0xFF397C78), Color(0xFFFFE4A1)),
    ZodiacStyle("♏", "Oct 23 - Nov 21", Color(0xFF713D43), Color(0xFFFFD38D)),
    ZodiacStyle("♐", "Nov 22 - Dec 21", Color(0xFFAA5738), Color(0xFFFFD99A)),
    ZodiacStyle("♑", "Dec 22 - Jan 19", Color(0xFF684B58), Color(0xFFFFD99A)),
    ZodiacStyle("♒", "Jan 20 - Feb 18", Color(0xFF397C87), Color(0xFFFFE3A0)),
    ZodiacStyle("♓", "Feb 19 - Mar 20", Color(0xFF287C79), Color(0xFFFFE6A6))
)

@Composable
fun RashiSelectionScreen(
    selectedRashiId: Int? = null,
    modifier: Modifier = Modifier,
    onBack: () -> Unit = {},
    onRashiSelected: (Rashi) -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Cream)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .size(42.dp)
                    .background(CardCream, CircleShape)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = Ink
                )
            }

            Column {
                Text(
                    text = "AstroVeda",
                    color = Sunrise,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.5.sp
                )
                Text(
                    text = "Your cosmic guide",
                    color = Muted,
                    fontSize = 11.sp
                )
            }
        }

        Column(
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Text(
                text = "Horoscope",
                color = Ink,
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Bold,
                fontSize = 34.sp
            )

            Box(
                modifier = Modifier
                    .size(width = 54.dp, height = 4.dp)
                    .background(Sunrise, RoundedCornerShape(10.dp))
            )

            Spacer(modifier = Modifier.height(3.dp))

            Text(
                text = "Choose your zodiac sign to read your daily forecast",
                color = Muted,
                fontSize = 14.sp,
                lineHeight = 20.sp
            )
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(
                containerColor = Tint
            ),
            elevation = CardDefaults.cardElevation(
                defaultElevation = 0.dp
            )
        ) {
            Column(
                modifier = Modifier.padding(15.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Text(
                    text = "YOUR JANMA RASHI",
                    color = Color(0xFFB45309),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.2.sp
                )

                Text(
                    text = "Select your Vedic Moon sign to explore your daily horoscope.",
                    color = Ink,
                    fontSize = 13.sp,
                    lineHeight = 19.sp
                )
            }
        }

        Text(
            text = "Explore the 12 signs",
            color = Ink,
            fontFamily = FontFamily.Serif,
            fontWeight = FontWeight.Bold,
            fontSize = 21.sp
        )

        RashiData.allRashis.chunked(3).forEach { rowRashis ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                rowRashis.forEach { rashi ->
                    val style = zodiacStyles.getOrElse(rashi.id - 1) {
                        zodiacStyles.first()
                    }
                    val isSelected = selectedRashiId == rashi.id

                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .shadow(
                                elevation = 3.dp,
                                shape = RoundedCornerShape(17.dp),
                                ambientColor = Color(0x18000000),
                                spotColor = Color(0x18000000)
                            )
                            .clickable {
                                onRashiSelected(rashi)
                            },
                        shape = RoundedCornerShape(17.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSelected) {
                                Color(0xFFFFF1DF)
                            } else {
                                CardCream
                            }
                        ),
                        border = BorderStroke(
                            width = if (isSelected) 1.5.dp else 1.dp,
                            color = if (isSelected) Sunrise else WarmBorder
                        ),
                        elevation = CardDefaults.cardElevation(
                            defaultElevation = 0.dp
                        )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(
                                    horizontal = 4.dp,
                                    vertical = 12.dp
                                ),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(76.dp)
                                    .background(
                                        style.background,
                                        CircleShape
                                    )
                                    .padding(3.dp)
                                    .background(
                                        Color.Transparent,
                                        CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(
                                            style.background,
                                            CircleShape
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "✦       ✧",
                                        color = style.foreground.copy(
                                            alpha = 0.8f
                                        ),
                                        fontSize = 11.sp,
                                        modifier = Modifier
                                            .align(Alignment.TopCenter)
                                            .padding(top = 9.dp)
                                    )

                                    Text(
                                        text = style.glyph,
                                        color = style.foreground,
                                        fontSize = 43.sp,
                                        fontWeight = FontWeight.Normal
                                    )

                                    Text(
                                        text = "✧       ✦",
                                        color = style.foreground.copy(
                                            alpha = 0.8f
                                        ),
                                        fontSize = 10.sp,
                                        modifier = Modifier
                                            .align(Alignment.BottomCenter)
                                            .padding(bottom = 8.dp)
                                    )
                                }
                            }

                            Text(
                                text = rashi.englishName,
                                color = Ink,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )

                            Text(
                                text = style.date,
                                color = Muted,
                                fontSize = 9.sp,
                                maxLines = 1
                            )

                            if (isSelected) {
                                Text(
                                    text = "SELECTED",
                                    color = Color(0xFFB45309),
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                if (rowRashis.size < 3) {
                    repeat(3 - rowRashis.size) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }

        Text(
            text = "AstroVeda  ·  Vedic Astrology",
            color = Muted,
            fontSize = 11.sp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 6.dp, bottom = 16.dp),
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
    }
}
