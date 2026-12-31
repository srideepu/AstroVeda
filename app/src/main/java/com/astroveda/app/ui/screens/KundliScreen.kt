
package com.astroveda.app.ui.screens

import android.graphics.Paint
import android.graphics.Path
import android.graphics.Typeface
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.astroveda.app.astrology.vedic.CompleteBirthProfileResult

private enum class KundliStyle {
    NORTH_INDIAN,
    SOUTH_INDIAN
}

@Composable
fun KundliScreen(
    profile: CompleteBirthProfileResult,
    onBack: () -> Unit = {}
) {
    var selectedStyle by remember {
        mutableStateOf(KundliStyle.NORTH_INDIAN)
    }

    val gold = Color(0xFFD6AD60)
    val darkBackground = Color(0xFF171329)
    val cardBackground = Color(0xFF25203D)
    val mutedText = Color(0xFFB9B2CA)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(darkBackground)
            .padding(16.dp)
    ) {

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "‹  Back",
                color = gold,
                fontSize = 16.sp,
                modifier = Modifier
                    .padding(end = 16.dp)
                    .background(
                        cardBackground,
                        RoundedCornerShape(8.dp)
                    )
                    .padding(8.dp)
                    .let { modifier ->
                        androidx.compose.ui.Modifier
                            .then(modifier)
                    }
            )

            Text(
                text = "Birth Kundli",
                color = Color.White,
                fontSize = 23.sp,
                style = MaterialTheme.typography.titleLarge
            )
        }

        Spacer(Modifier.height(16.dp))

        Surface(
            color = cardBackground,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(Modifier.padding(14.dp)) {
                Text(
                    text = profile.birthDetails.name,
                    color = Color.White,
                    fontSize = 18.sp
                )

                Spacer(Modifier.height(5.dp))

                Text(
                    text = profile.birthDetails.placeName,
                    color = mutedText,
                    fontSize = 13.sp
                )

                Spacer(Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    ProfileItem(
                        "Lagna",
                        profile.ascendant.rashi.englishName
                    )

                    ProfileItem(
                        "Janma Rashi",
                        profile.janmaProfile.rashi.englishName
                    )

                    ProfileItem(
                        "Nakshatra",
                        profile.janmaProfile.nakshatra.name
                    )
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        Text(
            text = "Kundli Chart",
            color = Color.White,
            fontSize = 19.sp
        )

        Spacer(Modifier.height(8.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = selectedStyle == KundliStyle.NORTH_INDIAN,
                onClick = {
                    selectedStyle = KundliStyle.NORTH_INDIAN
                },
                label = { Text("North Indian") }
            )

            FilterChip(
                selected = selectedStyle == KundliStyle.SOUTH_INDIAN,
                onClick = {
                    selectedStyle = KundliStyle.SOUTH_INDIAN
                },
                label = { Text("South Indian") }
            )
        }

        Spacer(Modifier.height(10.dp))

        Surface(
            color = Color(0xFFFFF4DF),
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
        ) {
            when (selectedStyle) {
                KundliStyle.NORTH_INDIAN -> {
                    NorthIndianChart(profile)
                }

                KundliStyle.SOUTH_INDIAN -> {
                    SouthIndianChart(profile)
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        Text(
            text = "Planetary Positions",
            color = Color.White,
            fontSize = 19.sp
        )

        Spacer(Modifier.height(8.dp))

        Column(
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            profile.birthChart.grahas.forEach { graha ->
                Surface(
                    color = cardBackground,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = graha.name,
                            color = Color.White,
                            fontSize = 14.sp
                        )

                        Text(
                            text = graha.rashi.englishName,
                            color = gold,
                            fontSize = 14.sp
                        )

                        Text(
                            text = graha.nakshatra.name,
                            color = mutedText,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        Text(
            text = "Vimshottari Dasha",
            color = Color.White,
            fontSize = 19.sp
        )

        Spacer(Modifier.height(8.dp))

        val current = profile.currentDasha

        Surface(
            color = cardBackground,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(Modifier.padding(14.dp)) {
                if (current != null) {
                    Text(
                        text = "Mahadasha: ${current.mahadasha.lord.name}",
                        color = gold,
                        fontSize = 16.sp
                    )

                    Spacer(Modifier.height(6.dp))

                    Text(
                        text = "Antardasha: ${current.antardasha.lord.name}",
                        color = Color.White,
                        fontSize = 15.sp
                    )

                    Spacer(Modifier.height(6.dp))

                    Text(
                        text = "Mahadasha remaining: ${current.mahadashaDaysRemaining} days",
                        color = mutedText,
                        fontSize = 13.sp
                    )

                    Text(
                        text = "Antardasha remaining: ${current.antardashaDaysRemaining} days",
                        color = mutedText,
                        fontSize = 13.sp
                    )
                } else {
                    Text(
                        text = "Dasha information is unavailable for this date.",
                        color = mutedText
                    )
                }
            }
        }
    }
}

@Composable
private fun ProfileItem(
    label: String,
    value: String
) {
    Column {
        Text(
            text = label,
            color = Color(0xFFB9B2CA),
            fontSize = 11.sp
        )

        Text(
            text = value,
            color = Color(0xFFD6AD60),
            fontSize = 12.sp
        )
    }
}

@Composable
private fun NorthIndianChart(
    profile: CompleteBirthProfileResult
) {
    Canvas(
        modifier = Modifier
            .fillMaxSize()
            .padding(5.dp)
    ) {
        val w = size.width
        val h = size.height

        drawIntoCanvas { canvas ->
            val native = canvas.nativeCanvas

            val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = android.graphics.Color.rgb(145, 91, 35)
                style = Paint.Style.STROKE
                strokeWidth = 2.2f
            }

            native.drawRect(2f, 2f, w - 2f, h - 2f, paint)

            native.drawLine(0f, 0f, w, h, paint)
            native.drawLine(w, 0f, 0f, h, paint)

            val diamond = Path().apply {
                moveTo(w / 2f, 0f)
                lineTo(w, h / 2f)
                lineTo(w / 2f, h)
                lineTo(0f, h / 2f)
                close()
            }

            native.drawPath(diamond, paint)

            val positions = listOf(
                0.50f to 0.20f,
                0.25f to 0.12f,
                0.12f to 0.25f,
                0.20f to 0.50f,
                0.12f to 0.75f,
                0.25f to 0.88f,
                0.50f to 0.80f,
                0.75f to 0.88f,
                0.88f to 0.75f,
                0.80f to 0.50f,
                0.88f to 0.25f,
                0.75f to 0.12f
            )

            val houses = profile.bhavaChart.houses

            positions.forEachIndexed { index, position ->
                val house = houses[index]

                val lines = mutableListOf(
                    "H${house.houseNumber}",
                    house.rashiName
                )

                lines.addAll(
                    house.grahas.map { shortGrahaName(it) }
                )

                val x = w * position.first
                val centerY = h * position.second

                val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = android.graphics.Color.rgb(76, 43, 19)
                    textAlign = Paint.Align.CENTER
                    textSize = w * 0.036f
                    typeface = Typeface.create(
                        Typeface.DEFAULT,
                        Typeface.BOLD
                    )
                }

                val lineHeight = w * 0.048f
                val startY = centerY -
                    (lines.size - 1) * lineHeight / 2f

                lines.take(5).forEachIndexed { lineIndex, line ->
                    native.drawText(
                        line,
                        x,
                        startY + lineIndex * lineHeight,
                        textPaint
                    )
                }
            }

            val centerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = android.graphics.Color.rgb(145, 91, 35)
                textAlign = Paint.Align.CENTER
                textSize = w * 0.035f
                typeface = Typeface.DEFAULT_BOLD
            }

            native.drawText(
                "RASI",
                w / 2f,
                h / 2f + w * 0.012f,
                centerPaint
            )
        }
    }
}

@Composable
private fun SouthIndianChart(
    profile: CompleteBirthProfileResult
) {
    Canvas(
        modifier = Modifier
            .fillMaxSize()
            .padding(5.dp)
    ) {
        val w = size.width
        val cell = w / 4f

        val positions = listOf(
            0 to 0, 1 to 0, 2 to 0, 3 to 0,
            3 to 1, 3 to 2,
            3 to 3, 2 to 3, 1 to 3, 0 to 3,
            0 to 2, 0 to 1
        )

        drawIntoCanvas { canvas ->
            val native = canvas.nativeCanvas

            val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = android.graphics.Color.rgb(145, 91, 35)
                style = Paint.Style.STROKE
                strokeWidth = 2f
            }

            val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = android.graphics.Color.rgb(76, 43, 19)
                textAlign = Paint.Align.CENTER
                textSize = cell * 0.15f
                typeface = Typeface.DEFAULT_BOLD
            }

            val smallPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = android.graphics.Color.rgb(76, 43, 19)
                textAlign = Paint.Align.CENTER
                textSize = cell * 0.13f
            }

            positions.forEachIndexed { index, position ->
                val rashiNumber = index + 1
                val x = position.first * cell
                val y = position.second * cell

                native.drawRect(
                    x,
                    y,
                    x + cell,
                    y + cell,
                    linePaint
                )

                val grahas = profile.birthChart.grahas.filter {
                    it.rashi.number == rashiNumber
                }

                val isLagna =
                    profile.ascendant.rashi.number == rashiNumber

                val lines = mutableListOf(
                    rashiNumber.toString()
                )

                if (isLagna) lines.add("Lagna")

                lines.addAll(grahas.map { shortGrahaName(it.name) })

                val centerX = x + cell / 2f
                val startY = y + cell / 2f -
                    (lines.size - 1) * cell * 0.12f

                lines.take(5).forEachIndexed { lineIndex, line ->
                    native.drawText(
                        line,
                        centerX,
                        startY + lineIndex * cell * 0.24f,
                        if (line == "Lagna") textPaint else smallPaint
                    )
                }
            }

            val centerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = android.graphics.Color.rgb(145, 91, 35)
                textAlign = Paint.Align.CENTER
                textSize = cell * 0.23f
                typeface = Typeface.DEFAULT_BOLD
            }

            native.drawText(
                "ASTROVEDA",
                w / 2f,
                w / 2f - cell * 0.08f,
                centerPaint
            )

            native.drawText(
                "BIRTH CHART",
                w / 2f,
                w / 2f + cell * 0.22f,
                smallPaint
            )
        }
    }
}

private fun shortGrahaName(name: String): String {
    return when (name) {
        "Mercury" -> "Mer"
        "Jupiter" -> "Jup"
        "Saturn" -> "Sat"
        "Venus" -> "Ven"
        "Rahu" -> "Rah"
        "Ketu" -> "Ket"
        else -> name.take(3)
    }
}
