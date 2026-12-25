package com.xenonware.launcher.weather

import com.xenonware.launcher.weather.model.WeatherCondition
import com.xenonware.launcher.weather.model.WeatherSnapshot
import com.xenonware.launcher.viewmodel.WeatherState
import java.util.Locale
import kotlin.math.roundToInt

/**
 * Turns a [WeatherSnapshot] into the strings the launcher UI already renders.
 *
 * The UI contract (`WeatherState.temperature` = "12°C", `condition` = "Rain", …) is deliberately
 * unchanged, so this file is the only place that has to know about formatting. A snapshot from
 * any source — including a future Overcast feed — flows through here identically.
 */
object WeatherPresentation {

    fun toWeatherState(
        snapshot: WeatherSnapshot,
        metric: Boolean,
        language: String,
        now: Long = System.currentTimeMillis(),
    ): WeatherState {
        // Follow the forecast if the last fetch is old, so "Now" stays plausible between refreshes.
        val live = snapshot.atTime(now) { conditionLabel(it, language) }
        val unit = if (metric) "C" else "F"
        val temp = formatTemp(live.tempC, metric)
        val high = formatTemp(live.todayHighC(now), metric)
        val low = formatTemp(live.todayLowC(now), metric)
        return WeatherState(
            temperature = "$temp°$unit",
            condition = conditionLabel(live.condition, language),
            maxTemp = "$high°$unit",
            minTemp = "$low°$unit",
            dailyCondition = dailyCondition(live, language),
            iconUri = live.iconUri,
            iconTintable = live.iconTintable,
        )
    }

    /** Midday condition for the "Today" readout, falling back to the daily row. */
    private fun dailyCondition(snapshot: WeatherSnapshot, language: String): String {
        val today = snapshot.upcomingDays().firstOrNull()
        val condition = today?.condition ?: snapshot.condition
        return conditionLabel(condition, language)
    }

    fun formatTemp(celsius: Double, metric: Boolean): String {
        val value = if (metric) celsius else celsius * 9.0 / 5.0 + 32.0
        return value.roundToInt().toString()
    }

    fun formatTemperature(celsius: Double, metric: Boolean): String {
        val unit = if (metric) "C" else "F"
        return "${formatTemp(celsius, metric)}°$unit"
    }

    /**
     * English label for a condition, localised to German when the launcher language is `de`,
     * matching the previous translateWeatherCondition behaviour.
     */
    fun conditionLabel(condition: WeatherCondition, language: String): String {
        val english = englishLabel(condition)
        if (language != "de") return english
        return when (condition) {
            WeatherCondition.CLEAR -> "Klar"
            WeatherCondition.PARTLY_CLOUDY -> "Teilweise bewölkt"
            WeatherCondition.CLOUDY -> "Bedeckt"
            WeatherCondition.FOG -> "Nebel"
            WeatherCondition.DRIZZLE -> "Nieselregen"
            WeatherCondition.RAIN -> "Regen"
            WeatherCondition.HEAVY_RAIN -> "Starker Regen"
            WeatherCondition.SLEET -> "Schneeregen"
            WeatherCondition.SNOW -> "Schneefall"
            WeatherCondition.HAIL -> "Hagel"
            WeatherCondition.THUNDERSTORM -> "Gewitter"
            WeatherCondition.UNKNOWN -> english
        }
    }

    fun englishLabel(condition: WeatherCondition): String = when (condition) {
        WeatherCondition.CLEAR -> "Clear"
        WeatherCondition.PARTLY_CLOUDY -> "Partly cloudy"
        WeatherCondition.CLOUDY -> "Overcast"
        WeatherCondition.FOG -> "Fog"
        WeatherCondition.DRIZZLE -> "Drizzle"
        WeatherCondition.RAIN -> "Rain"
        WeatherCondition.HEAVY_RAIN -> "Heavy rain"
        WeatherCondition.SLEET -> "Sleet"
        WeatherCondition.SNOW -> "Snow"
        WeatherCondition.HAIL -> "Hail"
        WeatherCondition.THUNDERSTORM -> "Thunder"
        WeatherCondition.UNKNOWN -> "Clear"
    }

    /** Locale-aware check used to decide the default unit before preferences are read. */
    fun defaultIsMetric(): Boolean = Locale.getDefault().country != "US"
}
