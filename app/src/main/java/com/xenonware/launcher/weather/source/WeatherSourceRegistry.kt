package com.xenonware.launcher.weather.source

/**
 * The set of weather origins the launcher knows about.
 *
 * To add an Overcast-fed source, implement [WeatherSource] and append it to [all]. Everything
 * else (settings picker, refresh loop, cache) reads from here, so no other file needs to change.
 */
object WeatherSourceRegistry {
    val all: List<WeatherSource> = listOf(
        OpenMeteoWeatherSource(),
    )

    val default: WeatherSource get() = all.first()

    fun byId(id: String?): WeatherSource = all.firstOrNull { it.id == id } ?: default

    /** Sources the user can actually pick right now. */
    fun available(): List<WeatherSource> = all.filter { it.isAvailable }
}
