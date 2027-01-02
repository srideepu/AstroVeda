
package com.astroveda.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Stars
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.astroveda.app.astrology.vedic.BirthDetails
import com.astroveda.app.astrology.vedic.BirthplaceLookup
import com.astroveda.app.astrology.vedic.TimeZoneLookup
import com.astroveda.app.astrology.vedic.CompleteBirthProfileCalculator
import com.astroveda.app.astrology.vedic.CompleteBirthProfileResult
import com.astroveda.app.data.model.Rashi
import com.astroveda.app.data.model.HoroscopeContentProvider
import com.astroveda.app.data.storage.BirthProfileStorage
import com.astroveda.app.ui.screens.HomeScreen
import com.astroveda.app.ui.screens.HoroscopeDetailScreen
import com.astroveda.app.ui.screens.KundliScreen
import com.astroveda.app.ui.screens.RashiSelectionScreen
import com.astroveda.app.ui.theme.AstroVedaTheme
import com.astroveda.app.ui.theme.Night
import com.astroveda.app.ui.theme.Panel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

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

    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    var selectedTab by remember { mutableIntStateOf(0) }

    var selectedFeature by remember {
        mutableStateOf<String?>(null)
    }

    var selectedRashi by remember {
        mutableStateOf<Rashi?>(null)
    }

    var selectedHoroscopeDayOffset by remember {
        mutableIntStateOf(0)
    }

    var birthProfile by remember {
        mutableStateOf<CompleteBirthProfileResult?>(null)
    }

    var kundliError by remember {
        mutableStateOf<String?>(null)
    }

    var isLoadingSavedProfile by remember {
        mutableStateOf(true)
    }

    var isCalculatingKundli by remember {
        mutableStateOf(false)
    }

    // Restore the saved birth profile when the app opens.
    LaunchedEffect(context) {
        try {
            val savedDetails = BirthProfileStorage
                .getBirthDetails(context)
                .first()

            if (savedDetails != null) {
                val restoredProfile = withContext(Dispatchers.Default) {
                    CompleteBirthProfileCalculator.calculate(
                        birthDetails = savedDetails,
                        checkedUtcMillis = System.currentTimeMillis()
                    )
                }

                birthProfile = restoredProfile
            }
        } catch (exception: Exception) {
            kundliError = exception.message
                ?: "Unable to restore your saved birth profile."
        } finally {
            isLoadingSavedProfile = false
        }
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
                            selected = selectedTab == index,
                            onClick = {
                                selectedTab = index
                                selectedFeature = null
                                selectedHoroscopeDayOffset = 0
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

            when {

                selectedFeature == "Daily Horoscope" &&
                    selectedRashi == null -> {

                    RashiSelectionScreen(
                        selectedRashiId = null,
                        onRashiSelected = { rashi ->
                            selectedRashi = rashi
                            selectedHoroscopeDayOffset = 0
                        }
                    )
                }

                selectedFeature == "Daily Horoscope" &&
                    selectedRashi != null -> {

                    HoroscopeDetailScreen(
                        rashi = selectedRashi!!,
                        horoscope = HoroscopeContentProvider.getHoroscope(
                            selectedRashi!!.id,
                            selectedHoroscopeDayOffset
                        ),
                        modifier = Modifier.padding(padding),
                        onBack = {
                            selectedRashi = null
                            selectedHoroscopeDayOffset = 0
                        },
                        dayOffset = selectedHoroscopeDayOffset,
                        onDayOffsetChange = { newOffset ->
                            selectedHoroscopeDayOffset = newOffset
                        }
                    )
                }

                selectedFeature != null -> {

                    FeatureScreen(
                        title = selectedFeature!!,
                        description = "Explore this AstroVeda feature.",
                        modifier = Modifier.padding(padding)
                    )
                }

                selectedTab == 0 -> {

                    HomeScreen(
                        modifier = Modifier.padding(padding),
                        onFeatureClick = { title, description ->
                            selectedFeature = title

                            if (title == "Daily Horoscope") {
                                selectedRashi = null
                                selectedHoroscopeDayOffset = 0
                            }
                        },
                        onPersonalizeClick = {
                            selectedTab = 3
                        }
                    )
                }

                selectedTab == 1 -> {

                    FeatureScreen(
                        title = "Daily Panchang",
                        description = "Tithi, Nakshatra, Yoga and Karana",
                        modifier = Modifier.padding(padding)
                    )
                }

                selectedTab == 2 -> {

                    when {
                        isLoadingSavedProfile -> {
                            FeatureScreen(
                                title = "Loading Your Kundli",
                                description = "Restoring your saved birth details.",
                                modifier = Modifier.padding(padding)
                            )
                        }

                        birthProfile != null -> {
                            KundliScreen(
                                profile = birthProfile!!
                            )
                        }

                        else -> {
                            BirthDetailsEntryScreen(
                                errorMessage = kundliError,
                                isCalculating = isCalculatingKundli,
                                onCalculate = { details ->

                                    coroutineScope.launch {
                                        isCalculatingKundli = true
                                        kundliError = null

                                        try {
                                            val calculatedProfile =
                                                withContext(Dispatchers.Default) {
                                                    CompleteBirthProfileCalculator.calculate(
                                                        birthDetails = details,
                                                        checkedUtcMillis =
                                                            System.currentTimeMillis()
                                                    )
                                                }

                                            BirthProfileStorage.saveBirthDetails(
                                                context = context,
                                                details = details
                                            )

                                            birthProfile = calculatedProfile

                                        } catch (exception: Exception) {
                                            kundliError =
                                                exception.message
                                                    ?: "Unable to calculate or save your birth profile."
                                        } finally {
                                            isCalculatingKundli = false
                                        }
                                    }
                                },
                                modifier = Modifier.padding(padding)
                            )
                        }
                    }
                }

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
private fun BirthDetailsEntryScreen(
    errorMessage: String?,
    isCalculating: Boolean,
    onCalculate: (BirthDetails) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    var name by remember { mutableStateOf("") }
    var day by remember { mutableStateOf("") }
    var month by remember { mutableStateOf("") }
    var year by remember { mutableStateOf("") }
    var hour by remember { mutableStateOf("") }
    var minute by remember { mutableStateOf("") }
    var place by remember { mutableStateOf("") }
    var latitude by remember { mutableStateOf("") }
    var longitude by remember { mutableStateOf("") }
    var timeZone by remember { mutableStateOf("Asia/Kolkata") }

    var lookupError by remember { mutableStateOf<String?>(null) }
    var timezoneError by remember { mutableStateOf<String?>(null) }
    var isSearching by remember { mutableStateOf(false) }
    var isLookingUpTimezone by remember { mutableStateOf(false) }
    var formError by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {

        Text(
            text = "Create Your Kundli",
            color = Color.White,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold
        )

        Text(
            text = "Enter accurate birth details to calculate your Vedic birth chart.",
            color = Color.LightGray,
            fontSize = 14.sp
        )

        BirthInput("Name", name, { name = it })
        BirthInput("Birth day (1–31)", day, { day = it })
        BirthInput("Birth month (1–12)", month, { month = it })
        BirthInput("Birth year (e.g. 1990)", year, { year = it })
        BirthInput("Birth hour (0–23)", hour, { hour = it })
        BirthInput("Birth minute (0–59)", minute, { minute = it })

        Text(
            text = "Birthplace",
            color = Color(0xFFE7C783),
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold
        )

        OutlinedTextField(
            value = place,
            onValueChange = {
                place = it
                latitude = ""
                longitude = ""
                lookupError = null
                timezoneError = null
            },
            label = { Text("Search city or birthplace") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Button(
            onClick = {
                isSearching = true
                lookupError = null
                timezoneError = null

                BirthplaceLookup.search(
                    context = context,
                    query = place
                ) { result ->

                    isSearching = false

                    result.onSuccess { location ->
                        place = location.placeName
                        latitude = location.latitude.toString()
                        longitude = location.longitude.toString()

                        isLookingUpTimezone = true

                        TimeZoneLookup.lookup(
                            latitude = location.latitude,
                            longitude = location.longitude
                        ) { timezoneResult ->

                            isLookingUpTimezone = false

                            timezoneResult.onSuccess { detectedTimezone ->
                                timeZone = detectedTimezone
                                timezoneError = null
                            }

                            timezoneResult.onFailure { exception ->
                                timezoneError =
                                    exception.message
                                        ?: "Timezone detection failed. Please check it manually."
                            }
                        }
                    }

                    result.onFailure { exception ->
                        lookupError = exception.message
                            ?: "Birthplace search failed."
                    }
                }
            },
            enabled = !isSearching &&
                !isLookingUpTimezone &&
                place.isNotBlank(),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                if (isSearching) "Searching..."
                else "Search Birthplace"
            )
        }

        if (lookupError != null) {
            Text(
                text = lookupError!!,
                color = Color(0xFFFF8A80),
                fontSize = 13.sp
            )
        }

        BirthInput(
            "Latitude (decimal degrees)",
            latitude,
            { latitude = it }
        )

        BirthInput(
            "Longitude (decimal degrees)",
            longitude,
            { longitude = it }
        )

        if (latitude.isNotBlank() && longitude.isNotBlank()) {
            Text(
                text = "Birthplace coordinates found.",
                color = Color(0xFF81C784),
                fontSize = 12.sp
            )
        }

        Text(
            text = "Time zone",
            color = Color(0xFFE7C783),
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold
        )

        BirthInput(
            "Time zone (e.g. Asia/Kolkata)",
            timeZone,
            {
                timeZone = it
                timezoneError = null
            }
        )

        if (isLookingUpTimezone) {
            Text(
                text = "Detecting timezone...",
                color = Color(0xFFE7C783),
                fontSize = 12.sp
            )
        }

        if (timezoneError != null) {
            Text(
                text = timezoneError!!,
                color = Color(0xFFFF8A80),
                fontSize = 12.sp
            )
        }

        Text(
            text = "Please verify the birth time, coordinates and timezone. " +
                "These details affect the Ascendant and birth chart.",
            color = Color(0xFFE7C783),
            fontSize = 12.sp
        )

        if (formError != null || errorMessage != null) {
            Text(
                text = formError ?: errorMessage.orEmpty(),
                color = Color(0xFFFF8A80),
                fontSize = 13.sp
            )
        }

        Button(
            onClick = {
                formError = null

                val parsedDay = day.toIntOrNull()
                val parsedMonth = month.toIntOrNull()
                val parsedYear = year.toIntOrNull()
                val parsedHour = hour.toIntOrNull()
                val parsedMinute = minute.toIntOrNull()
                val parsedLatitude = latitude.toDoubleOrNull()
                val parsedLongitude = longitude.toDoubleOrNull()

                if (
                    name.isBlank() ||
                    place.isBlank() ||
                    parsedDay == null ||
                    parsedMonth == null ||
                    parsedYear == null ||
                    parsedHour == null ||
                    parsedMinute == null ||
                    parsedLatitude == null ||
                    parsedLongitude == null
                ) {
                    formError =
                        "Please enter all details and search for your birthplace."
                    return@Button
                }

                try {
                    val details = BirthDetails(
                        name = name.trim(),
                        birthDay = parsedDay,
                        birthMonth = parsedMonth,
                        birthYear = parsedYear,
                        birthHour = parsedHour,
                        birthMinute = parsedMinute,
                        placeName = place.trim(),
                        latitude = parsedLatitude,
                        longitude = parsedLongitude,
                        timeZoneId = timeZone.trim()
                    )

                    details.toUtcMillis()
                    onCalculate(details)

                } catch (exception: Exception) {
                    formError = exception.message
                        ?: "Please check your birth details."
                }
            },
            enabled = !isSearching &&
                !isLookingUpTimezone &&
                !isCalculating,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp)
        ) {
            Text(
                if (isCalculating) "Calculating Kundli..."
                else "Calculate My Kundli"
            )
        }
    }
}

@Composable
private fun BirthInput(
    label: String,
    value: String,
    onValueChange: (String) -> Unit
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        singleLine = true,
        modifier = Modifier.fillMaxWidth()
    )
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
                Icons.Filled.Stars,
                contentDescription = null,
                tint = Color(0xFFE7C783)
            )

            Text(
                title,
                color = Color.White,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                description,
                color = Color.LightGray,
                fontSize = 14.sp
            )

            Text(
                "Coming in the next development phase",
                color = Color(0xFFE7C783),
                fontSize = 12.sp
            )
        }
    }
}
