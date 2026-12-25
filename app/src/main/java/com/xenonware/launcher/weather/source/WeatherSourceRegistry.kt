package com.xenonware.launcher.weather.source

import android.content.Context

/**
 * The set of weather origins the launcher knows about.
 *
 * Selection is automatic: as soon as Overcast is installed, the launcher switches to it so that
 * the user's weather sources, units, and icon style flow directly into Glancly and At a Glance.
 * Without Overcast it falls back to the built-in Open-Meteo source.
 */
object WeatherSourceRegistry {

    val default: WeatherSource = OpenMeteoWeatherSource()

    /**
     * Picks the source for the current device state.
     *
     * Overcast wins whenever it is installed — no setting required.
     */
    fun resolve(context: Context, savedId: String?): WeatherSource =
        if (OvercastContract.isInstalled(context)) OvercastWeatherSource(context) else byId(savedId)

    /** Sources that do not depend on another app being installed. */
    fun builtIn(): List<WeatherSource> = listOf(default)

    fun byId(id: String?): WeatherSource =
        builtIn().firstOrNull { it.id == id } ?: default
}
