
package com.astroveda.app.data.storage

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.astroveda.app.astrology.vedic.BirthDetails
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.birthProfileDataStore by preferencesDataStore(
    name = "astroveda_birth_profile"
)

object BirthProfileStorage {

    private val NAME = stringPreferencesKey("birth_name")
    private val DAY = stringPreferencesKey("birth_day")
    private val MONTH = stringPreferencesKey("birth_month")
    private val YEAR = stringPreferencesKey("birth_year")
    private val HOUR = stringPreferencesKey("birth_hour")
    private val MINUTE = stringPreferencesKey("birth_minute")
    private val PLACE = stringPreferencesKey("birth_place")
    private val LATITUDE = stringPreferencesKey("birth_latitude")
    private val LONGITUDE = stringPreferencesKey("birth_longitude")
    private val TIME_ZONE = stringPreferencesKey("birth_timezone")

    fun getBirthDetails(context: Context): Flow<BirthDetails?> {
        return context.birthProfileDataStore.data.map { preferences ->

            val name = preferences[NAME] ?: return@map null
            val day = preferences[DAY]?.toIntOrNull() ?: return@map null
            val month = preferences[MONTH]?.toIntOrNull() ?: return@map null
            val year = preferences[YEAR]?.toIntOrNull() ?: return@map null
            val hour = preferences[HOUR]?.toIntOrNull() ?: return@map null
            val minute = preferences[MINUTE]?.toIntOrNull() ?: return@map null
            val place = preferences[PLACE] ?: return@map null
            val latitude = preferences[LATITUDE]?.toDoubleOrNull()
                ?: return@map null
            val longitude = preferences[LONGITUDE]?.toDoubleOrNull()
                ?: return@map null
            val timeZone = preferences[TIME_ZONE] ?: return@map null

            runCatching {
                BirthDetails(
                    name = name,
                    birthDay = day,
                    birthMonth = month,
                    birthYear = year,
                    birthHour = hour,
                    birthMinute = minute,
                    placeName = place,
                    latitude = latitude,
                    longitude = longitude,
                    timeZoneId = timeZone
                ).also {
                    it.toUtcMillis()
                }
            }.getOrNull()
        }
    }

    suspend fun saveBirthDetails(
        context: Context,
        details: BirthDetails
    ) {
        details.toUtcMillis()

        context.birthProfileDataStore.edit { preferences ->
            preferences[NAME] = details.name
            preferences[DAY] = details.birthDay.toString()
            preferences[MONTH] = details.birthMonth.toString()
            preferences[YEAR] = details.birthYear.toString()
            preferences[HOUR] = details.birthHour.toString()
            preferences[MINUTE] = details.birthMinute.toString()
            preferences[PLACE] = details.placeName
            preferences[LATITUDE] = details.latitude.toString()
            preferences[LONGITUDE] = details.longitude.toString()
            preferences[TIME_ZONE] = details.timeZoneId
        }
    }

    suspend fun deleteBirthDetails(context: Context) {
        context.birthProfileDataStore.edit { preferences ->
            preferences.remove(NAME)
            preferences.remove(DAY)
            preferences.remove(MONTH)
            preferences.remove(YEAR)
            preferences.remove(HOUR)
            preferences.remove(MINUTE)
            preferences.remove(PLACE)
            preferences.remove(LATITUDE)
            preferences.remove(LONGITUDE)
            preferences.remove(TIME_ZONE)
        }
    }
}
