
package com.astroveda.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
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
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Stars
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Night = Color(0xFF171126)
private val Panel = Color(0xFF251B38)
private val Gold = Color(0xFFE7C783)
private val Lavender = Color(0xFFC9B6F0)
private val Muted = Color(0xFFB9AEC9)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            AstroVedaApp()
        }
    }
}

@Composable
private fun AstroVedaApp() {
    var selectedTab by remember { mutableIntStateOf(0) }
    var selectedFeature by remember {
        mutableStateOf<Pair<String, String>?>(null)
    }

    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Gold,
            secondary = Lavender,
            background = Night,
            surface = Panel,
            onPrimary = Night,
            onBackground = Color.White,
            onSurface = Color.White
        )
    ) {
        Scaffold(
            containerColor = Night,
            bottomBar = {
                NavigationBar(containerColor = Panel) {
                    val items = listOf(
                        Triple("Home", Icons.Filled.Home, 0),
                        Triple("Panchang", Icons.Filled.CalendarMonth, 1),
                        Triple("Kundli", Icons.Filled.Stars, 2),
                        Triple("Profile", Icons.Filled.Person, 3)
                    )

                    items.forEach { (label, icon, index) ->
                        NavigationBarItem(
                            selected = selectedTab == index &&
                                selectedFeature == null,
                            onClick = {
                                selectedTab = index
                                selectedFeature = null
                            },
                            icon = {
                                Icon(icon, contentDescription = label)
                            },
                            label = {
                                Text(label)
                            }
                        )
                    }
                }
            }
        ) { padding ->

            if (selectedFeature != null) {
                FeatureScreen(
                    title = selectedFeature!!.first,
                    description = selectedFeature!!.second,
                    modifier = Modifier.padding(padding)
                )
            } else {
                when (selectedTab) {
                    0 -> HomeScreen(
                        modifier = Modifier.padding(padding),
                        onFeatureClick = { title, description ->
                            selectedFeature = title to description
                        },
                        onPersonalizeClick = {
                            selectedTab = 3
                        }
                    )

                    1 -> FeatureScreen(
                        "Daily Panchang",
                        "Tithi, Nakshatra, Yoga and Karana",
                        Modifier.padding(padding)
                    )

                    2 -> FeatureScreen(
                        "Your Kundli",
                        "Create and explore your Vedic birth chart",
                        Modifier.padding(padding)
                    )

                    else -> FeatureScreen(
                        "Your Profile",
                        "Manage your birth details and preferences",
                        Modifier.padding(padding)
                    )
                }
            }
        }
    }
}

@Composable
private fun HomeScreen(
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

@Composable
private fun FeatureScreen(
    title: String,
    description: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxSize(),
        color = Night
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                Icons.Filled.Stars,
                contentDescription = null,
                tint = Gold,
                modifier = Modifier.size(52.dp)
            )

            Spacer(Modifier.height(16.dp))

            Text(
                title,
                color = Color.White,
                fontSize = 25.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(8.dp))

            Text(
                description,
                color = Muted,
                fontSize = 14.sp
            )

            Spacer(Modifier.height(18.dp))

            Text(
                "Coming in the next development phase",
                color = Gold,
                fontSize = 13.sp
            )
        }
    }
}
