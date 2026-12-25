package com.xenonware.launcher.weather.source

import android.content.ContentResolver
import android.content.Context
import android.database.Cursor
import com.xenonware.launcher.weather.model.CityResult
import com.xenonware.launcher.weather.model.DailyForecast
import com.xenonware.launcher.weather.model.HourlyForecast
import com.xenonware.launcher.weather.model.WeatherAlert
import com.xenonware.launcher.weather.model.AlertSeverity
import com.xenonware.launcher.weather.model.WeatherCondition
import com.xenonware.launcher.weather.model.WeatherExtras
import com.xenonware.launcher.weather.model.WeatherLocation
import com.xenonware.launcher.weather.model.WeatherSnapshot
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Locale

/**
 * Reads the weather Overcast publishes through its content provider.
 *
 * All queries are executed on [Dispatchers.IO] to avoid main-thread blocking or ANRs.
 */
class OvercastWeatherSource(private val context: Context) : WeatherSource {

    override val id = OvercastContract.ID
    override val displayName = "Overcast"
    override val requiresApiKey = false
    override val signupUrl: String? = null

    override val minRefreshMinutes = 5

    override val isAvailable: Boolean
        get() = OvercastContract.isInstalled(context)

    override suspend fun fetch(location: WeatherLocation, apiKey: String?): WeatherSnapshot = withContext(Dispatchers.IO) {
        val resolver = context.contentResolver
        if (!OvercastContract.isInstalled(context)) {
            throw WeatherSourceException(WeatherSourceException.Reason.UNAVAILABLE, "Overcast not installed")
        }
        if (!OvercastContract.hasPermission(context)) {
            throw WeatherSourceException(WeatherSourceException.Reason.INVALID_KEY, "READ_WEATHER permission not granted")
        }

        val current = queryCurrent(resolver)
            ?: throw WeatherSourceException(WeatherSourceException.Reason.UNAVAILABLE, "No weather in Overcast yet")

        current
    }

    private fun queryCurrent(resolver: ContentResolver): WeatherSnapshot? {
        val cursor = try {
            resolver.query(OvercastContract.CURRENT, null, null, null, null)
        } catch (e: SecurityException) {
            throw WeatherSourceException(WeatherSourceException.Reason.INVALID_KEY, "READ_WEATHER not granted")
        } catch (e: Exception) {
            throw WeatherSourceException(WeatherSourceException.Reason.UNAVAILABLE, e.message)
        } ?: return null

        return cursor.use {
            if (!it.moveToFirst()) return null
            val conditionKey = it.string("condition") ?: "unknown"
            val isDay = (it.int("is_day") ?: 1) == 1
            WeatherSnapshot(
                locationName = it.string("location").orEmpty(),
                region = "",
                tempC = it.double("temperature_c") ?: 0.0,
                feelsLikeC = it.double("feels_like_c") ?: it.double("temperature_c") ?: 0.0,
                condition = conditionFromKey(conditionKey),
                conditionText = it.string("condition_text") ?: conditionKey,
                isDay = isDay,
                humidity = it.int("humidity"),
                windKph = it.double("wind_kph") ?: 0.0,
                chanceOfRain = it.int("precipitation_chance"),
                highC = it.double("high_c") ?: 0.0,
                lowC = it.double("low_c") ?: 0.0,
                hourly = queryHourly(resolver),
                alerts = queryAlerts(resolver),
                updatedAt = it.long("updated_at") ?: System.currentTimeMillis(),
                providerId = id,
                extras = WeatherExtras(
                    pressureHpa = it.double("pressure_hpa"),
                    visibilityKm = it.double("visibility_km"),
                    dewPointC = it.double("dew_point_c"),
                    cloudCover = it.int("cloud_cover"),
                    uvIndex = it.double("uv_index"),
                    windGustKph = it.double("wind_gust_kph"),
                    windDirectionDeg = it.double("wind_direction"),
                    precipitationMm = it.double("precipitation_mm"),
                    sunriseMillis = it.long("sunrise"),
                    sunsetMillis = it.long("sunset"),
                ),
                daily = queryDaily(resolver),
                zoneId = it.string("time_zone"),
                iconUri = it.string("icon_uri"),
                iconTintable = (it.int("icon_tintable") ?: 0) != 0,
            )
        }
    }

    private fun queryHourly(resolver: ContentResolver): List<HourlyForecast> = try {
        resolver.query(OvercastContract.HOURLY, null, null, null, null)?.use { c ->
            buildList {
                while (c.moveToNext()) {
                    val condition = c.string("condition") ?: continue
                    add(
                        HourlyForecast(
                            timeMillis = c.long("time") ?: continue,
                            tempC = c.double("temperature_c") ?: 0.0,
                            condition = conditionFromKey(condition),
                            isDay = (c.int("is_day") ?: 1) != 0,
                            chanceOfRain = c.int("precipitation_chance") ?: 0,
                            precipitationMm = c.double("precipitation_mm"),
                            snowfallCm = c.double("snowfall_cm"),
                            feelsLikeC = c.double("feels_like_c"),
                            humidity = c.int("humidity"),
                            windKph = c.double("wind_kph"),
                            windGustKph = c.double("wind_gust_kph"),
                            windDirectionDeg = c.double("wind_direction"),
                            uvIndex = c.double("uv_index"),
                            cloudCover = c.int("cloud_cover"),
                        ),
                    )
                }
            }
        }.orEmpty()
    } catch (_: Exception) {
        emptyList()
    }

    private fun queryDaily(resolver: ContentResolver): List<DailyForecast> = try {
        resolver.query(OvercastContract.DAILY, null, null, null, null)?.use { c ->
            buildList {
                while (c.moveToNext()) {
                    val condition = c.string("condition") ?: continue
                    val date = c.string("date") ?: continue
                    add(
                        DailyForecast(
                            dayMillis = parseDate(date) ?: continue,
                            highC = c.double("high_c") ?: 0.0,
                            lowC = c.double("low_c") ?: 0.0,
                            condition = conditionFromKey(condition),
                            chanceOfRain = c.int("precipitation_chance") ?: 0,
                            precipitationMm = c.double("precipitation_mm"),
                            snowfallCm = c.double("snowfall_cm"),
                            windMaxKph = c.double("wind_kph"),
                            windGustMaxKph = c.double("wind_gust_kph"),
                            windDirectionDeg = c.double("wind_direction"),
                            uvIndex = c.double("uv_index"),
                            sunriseMillis = c.long("sunrise"),
                            sunsetMillis = c.long("sunset"),
                        ),
                    )
                }
            }
        }.orEmpty()
    } catch (_: Exception) {
        emptyList()
    }

    private fun queryAlerts(resolver: ContentResolver): List<WeatherAlert> = try {
        resolver.query(OvercastContract.ALERTS, null, null, null, null)?.use { c ->
            buildList {
                while (c.moveToNext()) {
                    val id = c.string("id") ?: continue
                    add(
                        WeatherAlert(
                            id = id,
                            event = c.string("event").orEmpty(),
                            headline = c.string("headline").orEmpty(),
                            severity = alertSeverityFromKey(c.string("severity")),
                            description = c.string("description").orEmpty(),
                            effectiveMillis = c.long("starts"),
                            expiresMillis = c.long("ends"),
                        ),
                    )
                }
            }
        }.orEmpty()
    } catch (_: Exception) {
        emptyList()
    }

    override suspend fun searchCities(query: String, apiKey: String?): List<CityResult> = emptyList()

    private fun parseDate(value: String): Long? = try {
        java.time.LocalDate.parse(value)
            .atStartOfDay(java.time.ZoneId.systemDefault())
            .toInstant()
            .toEpochMilli()
    } catch (_: Exception) {
        null
    }

    private companion object {
        fun conditionFromKey(key: String): WeatherCondition = when (key.lowercase(Locale.ROOT)) {
            "clear" -> WeatherCondition.CLEAR
            "partly_cloudy" -> WeatherCondition.PARTLY_CLOUDY
            "cloudy" -> WeatherCondition.CLOUDY
            "fog" -> WeatherCondition.FOG
            "drizzle" -> WeatherCondition.DRIZZLE
            "rain" -> WeatherCondition.RAIN
            "heavy_rain" -> WeatherCondition.HEAVY_RAIN
            "sleet" -> WeatherCondition.SLEET
            "snow" -> WeatherCondition.SNOW
            "hail" -> WeatherCondition.HAIL
            "thunderstorm" -> WeatherCondition.THUNDERSTORM
            else -> WeatherCondition.UNKNOWN
        }

        fun alertSeverityFromKey(key: String?): AlertSeverity = when (key?.lowercase(Locale.ROOT)) {
            "minor" -> AlertSeverity.MINOR
            "moderate" -> AlertSeverity.MODERATE
            "severe" -> AlertSeverity.SEVERE
            "extreme" -> AlertSeverity.EXTREME
            else -> AlertSeverity.UNKNOWN
        }
    }
}

private fun Cursor.string(name: String): String? = idx(name)?.let { if (isNull(it)) null else getString(it) }
private fun Cursor.double(name: String): Double? = idx(name)?.let { if (isNull(it)) null else getDouble(it) }
private fun Cursor.int(name: String): Int? = idx(name)?.let { if (isNull(it)) null else getInt(it) }
private fun Cursor.long(name: String): Long? = idx(name)?.let { if (isNull(it)) null else getLong(it) }
private fun Cursor.idx(name: String): Int? = getColumnIndex(name).takeIf { it >= 0 }
