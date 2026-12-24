package com.xenonware.launcher.weather.source

import com.xenonware.launcher.weather.model.CityResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONException
import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

/** HTTP helper for weather providers. Adapted from Overcast's `ProviderHttp`. */
internal object WeatherHttp {
    private const val USER_AGENT = "XenonLauncher/1.0"
    private const val TIMEOUT_MS = 15_000

    fun encode(value: String): String = URLEncoder.encode(value, "UTF-8")

    suspend fun get(url: String, headers: Map<String, String> = emptyMap()): String {
        val response = execute(url, headers, null)
        val code = response.code
        if (code == HttpURLConnection.HTTP_UNAUTHORIZED || code == HttpURLConnection.HTTP_FORBIDDEN) {
            throw WeatherSourceException(WeatherSourceException.Reason.INVALID_KEY)
        }
        if (code == 429) throw WeatherSourceException(WeatherSourceException.Reason.RATE_LIMITED)
        if (code !in 200..299) {
            throw WeatherSourceException(WeatherSourceException.Reason.BAD_RESPONSE, "HTTP $code")
        }
        return response.body
    }

    class Response(val code: Int, val body: String)

    private suspend fun execute(
        url: String,
        headers: Map<String, String>,
        body: String?,
    ): Response = withContext(Dispatchers.IO) {
        val connection = try {
            URL(url).openConnection() as HttpURLConnection
        } catch (e: IOException) {
            throw WeatherSourceException(WeatherSourceException.Reason.NETWORK, e.message)
        }
        try {
            connection.connectTimeout = TIMEOUT_MS
            connection.readTimeout = TIMEOUT_MS
            connection.setRequestProperty("User-Agent", USER_AGENT)
            headers.forEach { (k, v) -> connection.setRequestProperty(k, v) }
            if (body != null) {
                connection.requestMethod = "POST"
                connection.doOutput = true
                connection.setRequestProperty("Content-Type", "application/json")
                connection.outputStream.use { it.write(body.toByteArray(Charsets.UTF_8)) }
            }
            val code = connection.responseCode
            val stream = if (code in 200..299) connection.inputStream else connection.errorStream
            Response(code, stream?.bufferedReader()?.use { it.readText() }.orEmpty())
        } catch (e: IOException) {
            throw WeatherSourceException(WeatherSourceException.Reason.NETWORK, e.message)
        } finally {
            connection.disconnect()
        }
    }

    suspend fun searchCities(query: String): List<CityResult> {
        if (query.isBlank()) return emptyList()
        val json = try {
            JSONObject(
                get("https://geocoding-api.open-meteo.com/v1/search?name=${encode(query.trim())}&count=8&language=en&format=json"),
            )
        } catch (e: JSONException) {
            throw WeatherSourceException(WeatherSourceException.Reason.BAD_RESPONSE, e.message)
        }
        val results = json.optJSONArray("results") ?: return emptyList()
        return (0 until results.length()).map { i ->
            val o = results.getJSONObject(i)
            CityResult(
                name = o.optString("name"),
                region = o.optString("admin1"),
                country = o.optString("country"),
                latitude = o.optDouble("latitude"),
                longitude = o.optDouble("longitude"),
            )
        }
    }

    // Best effort; providers without their own geocoder fall back to an empty name when this fails.
    suspend fun reverseGeocode(latitude: Double, longitude: Double): Pair<String, String>? = try {
        val json = JSONObject(
            get("https://api.bigdatacloud.net/data/reverse-geocode-client?latitude=$latitude&longitude=$longitude&localityLanguage=en"),
        )
        val name = json.optString("city").ifBlank { json.optString("locality") }
        val region = json.optString("principalSubdivision").ifBlank { json.optString("countryName") }
        if (name.isBlank()) null else name to region
    } catch (_: Exception) {
        null
    }
}
