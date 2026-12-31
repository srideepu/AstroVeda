
package com.astroveda.app.astrology.vedic

import android.content.Context
import android.location.Geocoder
import android.os.Handler
import android.os.Looper
import java.util.Locale

data class BirthplaceResult(
    val placeName: String,
    val latitude: Double,
    val longitude: Double
)

object BirthplaceLookup {

    fun search(
        context: Context,
        query: String,
        onResult: (Result<BirthplaceResult>) -> Unit
    ) {
        if (query.isBlank()) {
            onResult(
                Result.failure(
                    IllegalArgumentException("Enter a birthplace.")
                )
            )
            return
        }

        if (!Geocoder.isPresent()) {
            onResult(
                Result.failure(
                    IllegalStateException(
                        "Birthplace search is not supported on this device."
                    )
                )
            )
            return
        }

        val appContext = context.applicationContext
        val mainHandler = Handler(Looper.getMainLooper())

        Thread {
            try {
                val geocoder = Geocoder(appContext, Locale.getDefault())

                @Suppress("DEPRECATION")
                val addresses = geocoder.getFromLocationName(
                    query.trim(),
                    5
                )

                val address = addresses?.firstOrNull()
                    ?: throw IllegalArgumentException(
                        "No matching birthplace found. Try another search."
                    )

                val result = BirthplaceResult(
                    placeName = listOfNotNull(
                        address.locality,
                        address.adminArea,
                        address.countryName
                    ).distinct().joinToString(", ").ifBlank {
                        address.getAddressLine(0) ?: query.trim()
                    },
                    latitude = address.latitude,
                    longitude = address.longitude
                )

                mainHandler.post {
                    onResult(Result.success(result))
                }
            } catch (exception: Exception) {
                mainHandler.post {
                    onResult(Result.failure(exception))
                }
            }
        }.start()
    }
}
