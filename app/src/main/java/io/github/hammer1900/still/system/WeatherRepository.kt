// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.hammer1900.still.system

import io.github.hammer1900.still.data.WeatherReading
import io.github.hammer1900.still.data.roundCoordinate
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

class WeatherRepository {

    suspend fun fetch(latitude: Double, longitude: Double): WeatherReading? = withContext(Dispatchers.IO) {
        val lat = roundCoordinate(latitude)
        val lon = roundCoordinate(longitude)
        val url = URL(
            "https://api.open-meteo.com/v1/forecast" +
                "?latitude=$lat&longitude=$lon" +
                "&current=temperature_2m,weather_code&timezone=auto",
        )
        repeat(2) {
            val reading = attempt(url)
            if (reading != null) return@withContext reading
        }
        null
    }

    private fun attempt(url: URL): WeatherReading? {
        var connection: HttpURLConnection? = null
        return try {
            connection = (url.openConnection() as HttpURLConnection).apply {
                connectTimeout = 5_000
                readTimeout = 5_000
                requestMethod = "GET"
                setRequestProperty("Accept", "application/json")
            }
            if (connection.responseCode != HttpURLConnection.HTTP_OK) return null
            val body = connection.inputStream.bufferedReader().use { it.readText() }
            val current = JSONObject(body).optJSONObject("current") ?: return null
            if (!current.has("temperature_2m")) return null
            val temp = current.optDouble("temperature_2m")
            if (temp.isNaN()) return null
            val code = current.optInt("weather_code", -1)
            if (code < 0) return null
            WeatherReading(
                tempC = Math.round(temp).toInt(),
                code = code,
                fetchedAt = System.currentTimeMillis(),
            )
        } catch (_: Exception) {
            null
        } finally {
            connection?.disconnect()
        }
    }
}
