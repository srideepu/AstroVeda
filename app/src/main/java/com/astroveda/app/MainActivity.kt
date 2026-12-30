
package com.astroveda.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Stars
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.font.FontWeight
import com.astroveda.app.data.model.Rashi
import com.astroveda.app.ui.screens.HomeScreen
import com.astroveda.app.ui.screens.RashiSelectionScreen
import com.astroveda.app.ui.screens.HoroscopeDetailScreen
import com.astroveda.app.ui.theme.AstroVedaTheme
import com.astroveda.app.ui.theme.Night
import com.astroveda.app.ui.theme.Panel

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
        mutableStateOf<String?>(null)
    }

    var selectedRashi by remember {
        mutableStateOf<Rashi?>(null)
    }

    AstroVedaTheme {

        Scaffold(
            containerColor = Night,

            bottomBar = {
                NavigationBar(
                    containerColor = Panel
                ) {

                    val items = listOf(
                        Triple("Home", Icons.Filled.Home, 0),
                        Triple("Panchang", Icons.Filled.CalendarMonth, 1),
                        Triple("Kundli", Icons.Filled.Stars, 2),
                        Triple("Profile", Icons.Filled.Person, 3)
                    )

                    items.forEach { (label, icon, index) ->

                        NavigationBarItem(
                            selected = selectedTab == index,

                            onClick = {
                                selectedTab = index
                                selectedFeature = null
                            },

                            icon = {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = label
                                )
                            },

                            label = {
                                Text(label)
                            }
                        )
                    }
                }
            }

        ) { padding ->

            when {

                // RASHI SELECTION
                selectedFeature == "Daily Horoscope" &&
                        selectedRashi == null -> {

                    Box(
                        modifier = Modifier.padding(padding)
                    ) {
                        RashiSelectionScreen(
                            onRashiSelected = { rashi ->
                                selectedRashi = rashi
                            }
                        )
                    }
                }

                // HOROSCOPE DETAILS
                selectedFeature == "Daily Horoscope" &&
                        selectedRashi != null -> {

                    Box(
                        modifier = Modifier.padding(padding)
                    ) {
                        HoroscopeDetailScreen(
                            rashi = selectedRashi!!
                        )
                    }
                }

                // OTHER HOME FEATURES
                selectedFeature != null -> {

                    FeatureScreen(
                        title = selectedFeature!!,
                        description = "Explore this AstroVeda feature.",
                        modifier = Modifier.padding(padding)
                    )
                }

                // HOME
                selectedTab == 0 -> {

                    HomeScreen(
                        modifier = Modifier.padding(padding),

                        onFeatureClick = { title, description ->

                            selectedFeature = title

                            if (title == "Daily Horoscope") {
                                selectedRashi = null
                            }
                        },

                        onPersonalizeClick = {
                            selectedTab = 3
                        }
                    )
                }

                // PANCHANG
                selectedTab == 1 -> {

                    FeatureScreen(
                        title = "Daily Panchang",
                        description = "Tithi, Nakshatra, Yoga and Karana",
                        modifier = Modifier.padding(padding)
                    )
                }

                // KUNDLI
                selectedTab == 2 -> {

                    FeatureScreen(
                        title = "Your Kundli",
                        description = "Create and explore your Vedic birth chart",
                        modifier = Modifier.padding(padding)
                    )
                }

                // PROFILE
                else -> {

                    FeatureScreen(
                        title = "Your Profile",
                        description = "Manage your birth details and preferences",
                        modifier = Modifier.padding(padding)
                    )
                }
            }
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
        modifier = modifier,
        color = Night
    ) {

        Column(
            modifier = Modifier.padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Icon(
                imageVector = Icons.Filled.Stars,
                contentDescription = null,
                tint = Color(0xFFE7C783)
            )

            Text(
                text = title,
                color = Color.White,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = description,
                color = Color.LightGray,
                fontSize = 14.sp
            )

            Text(
                text = "Coming in the next development phase",
                color = Color(0xFFE7C783),
                fontSize = 12.sp
            )
        }
    }
}
