
package com.astroveda.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Stars
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.padding
import com.astroveda.app.ui.screens.HomeScreen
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
        mutableStateOf<Pair<String, String>?>(null)
    }

    AstroVedaTheme {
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
private fun FeatureScreen(
    title: String,
    description: String,
    modifier: Modifier = Modifier
) {
    androidx.compose.material3.Surface(
        modifier = modifier,
        color = Night
    ) {
        androidx.compose.foundation.layout.Column(
            modifier = Modifier
                .padding(24.dp),
            verticalArrangement = androidx.compose.foundation.layout.Arrangement.Center,
            horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally
        ) {
            Icon(
                Icons.Filled.Stars,
                contentDescription = null,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            Text(
                title,
                color = androidx.compose.ui.graphics.Color.White
            )

            Text(
                description,
                color = androidx.compose.ui.graphics.Color.LightGray
            )

            Text(
                "Coming in the next development phase"
            )
        }
    }
}
