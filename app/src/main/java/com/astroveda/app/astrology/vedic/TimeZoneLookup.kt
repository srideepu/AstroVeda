
package com.astroveda.app.astrology.vedic

import android.os.Handler
import android.os.Looper
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.util.TimeZone

object TimeZoneLookup {

    fun lookup(
        latitude: Double,
        longitude: Double,
        onResult: (Result<String>) -> Unit
    ) {
        require(latitude.isFinite() && latitude in -90.0..90.0)
        require(longitude.isFinite() && longitude in -180.0..180.0)

        val mainHandler = Handler(Looper.getMainLooper())

        Thread {
            var connection: HttpURLConnection? = null

            try {
                val apiUrl =
                    "https://timeapi.io/api/TimeZone/coordinate" +
                    "?latitude=$latitude&longitude=$longitude"

                connection = (URL(apiUrl).openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    connectTimeout = 10000
                    readTimeout = 10000
                    setRequestProperty("Accept", "application/json")
                }

                val responseCode = connection.responseCode

                if (responseCode !in 200..299) {
                    throw IllegalStateException(
                        "Timezone service returned HTTP $responseCode."
                    )
                }

                val response = connection.inputStream
                    .bufferedReader()
                    .use { it.readText() }

                val timeZoneName = JSONObject(response)
                    .optString("timeZone")
                    .trim()

                if (
                    timeZoneName.isBlank() ||
                    timeZoneName !in TimeZone.getAvailableIDs()
                ) {
                    throw IllegalStateException(
                        "The service returned an invalid timezone."
                    )
                }

                mainHandler.post {
                    onResult(Result.success(timeZoneName))
                }

            } catch (exception: Exception) {
                mainHandler.post {
                    onResult(
                        Result.failure(
                            exception
                        )
                    )
                }
            } finally {
                connection?.disconnect()
            }
        }.start()
    }
}
