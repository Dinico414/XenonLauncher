package com.xenonware.launcher.weather.icons

import androidx.annotation.DrawableRes
import com.xenonware.launcher.weather.model.WeatherCondition

/**
 * Bridges the launcher's condition strings to Overcast's icon slots.
 *
 * The launcher's UI contract carries condition *text* (`WeatherState.condition`), not the
 * [WeatherCondition] enum, so this resolves the text back to a slot using the same substring
 * rules the launcher's old `getWeatherIcon` used. That keeps the rebuild visually consistent with
 * what the user already sees, while swapping in Overcast's artwork.
 */
object WeatherIconResolver {

    /** Maps a localised condition label back to the enum, matching the old matcher's precedence. */
    fun conditionFromText(text: String): WeatherCondition {
        val c = text.lowercase()
        return when {
            c.contains("thunder shower") || c.contains("t-shower") || c.contains("gewitterregen") ->
                WeatherCondition.THUNDERSTORM
            c.contains("thunder") || c.contains("storm") || c.contains("gewitter") || c.contains("sturm") ||
                c.contains("thunderstorm") -> WeatherCondition.THUNDERSTORM
            c.contains("hail") || c.contains("hagel") -> WeatherCondition.HAIL
            c.contains("sleet") || c.contains("schneeregen") -> WeatherCondition.SLEET
            c.contains("light snow") || c.contains("flurr") || c.contains("leichter schnee") ->
                WeatherCondition.SNOW
            c.contains("snow") || c.contains("ice") || c.contains("schnee") || c.contains("eis") ->
                WeatherCondition.SNOW
            c.contains("shower") || c.contains("drizzle") || c.contains("schauer") || c.contains("niesel") ->
                WeatherCondition.DRIZZLE
            c.contains("heavy rain") || c.contains("starker regen") -> WeatherCondition.HEAVY_RAIN
            c.contains("rain") || c.contains("regen") -> WeatherCondition.RAIN
            c.contains("fog") || c.contains("mist") || c.contains("haze") || c.contains("nebel") ||
                c.contains("dunst") -> WeatherCondition.FOG
            c.contains("partly") || c.contains("teilweise") || c.contains("leicht bewölkt") ->
                WeatherCondition.PARTLY_CLOUDY
            c.contains("overcast") || c.contains("cloud") || c.contains("bedeckt") || c.contains("wolken") ||
                c.contains("wolkig") || c.contains("bewölkt") -> WeatherCondition.CLOUDY
            c.contains("clear") || c.contains("sunny") || c.contains("klar") || c.contains("sonnig") ->
                WeatherCondition.CLEAR
            else -> WeatherCondition.UNKNOWN
        }
    }

    /** Resolves a condition label straight to an Overcast-style drawable. */
    @DrawableRes
    fun iconForText(style: OvercastIconStyle, conditionText: String, isDay: Boolean): Int {
        val condition = conditionFromText(conditionText)
        return style.icon(condition, isDay)
    }

    @DrawableRes
    fun iconForCondition(style: OvercastIconStyle, condition: WeatherCondition, isDay: Boolean): Int =
        style.icon(condition, isDay)
}
