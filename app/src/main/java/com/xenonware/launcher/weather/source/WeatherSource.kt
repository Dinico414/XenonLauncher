package com.xenonware.launcher.weather.source

import com.xenonware.launcher.weather.model.CityResult
import com.xenonware.launcher.weather.model.WeatherLocation
import com.xenonware.launcher.weather.model.WeatherSnapshot

/**
 * Where a [WeatherSnapshot] comes from.
 *
 * The launcher's weather pipeline only ever asks for weather through this interface, so the
 * origin is swappable at runtime:
 *
 *  - [com.xenonware.launcher.weather.source.provider.OpenMeteoWeatherSource] etc. fetch it directly.
 *  - [ExternalFeedWeatherSource] will consume a snapshot pushed by another app (e.g. Overcast).
 *
 * ## Adding an Overcast feed later
 *
 * Overcast already produces a ready-made payload for its Essentials island integration
 * (`com.sameerasw.island.PROVIDER`, `WeatherIslandPayload`). That channel is currently
 * signature-locked to `com.sameerasw.essentials` by `IslandSchema.ALLOWED_HOSTS`, so it cannot be
 * read from this package. Should the two apps agree on a channel, only two things are needed here:
 *
 *  1. Add a `WeatherSource` implementation that receives Overcast's snapshot payload and maps it
 *     to [WeatherSnapshot] — the model types are already field-for-field identical, so this is a
 *     straight field copy, not a re-interpretation.
 *  2. Register it in [WeatherSourceRegistry] and let the user select it in settings.
 *
 * No UI, cache, or ViewModel code changes.
 */
interface WeatherSource {
    /** Stable identifier persisted in preferences. */
    val id: String

    /** Human-readable name shown in the weather-source picker. */
    val displayName: String

    /** True when the source cannot work until the user supplies an API key. */
    val requiresApiKey: Boolean

    /** Where the user gets a key, if one is needed. */
    val signupUrl: String? get() = null

    /** Provider-imposed floor on refresh cadence. */
    val minRefreshMinutes: Int get() = 0

    /**
     * True when this source is provided by an app that has to be installed and reachable.
     * Pickers can use it to explain why a source is unavailable.
     */
    val isAvailable: Boolean get() = true

    suspend fun fetch(location: WeatherLocation, apiKey: String?): WeatherSnapshot

    /** City lookup for manual location setup. Sources without a geocoder return an empty list. */
    suspend fun searchCities(query: String, apiKey: String?): List<CityResult> = emptyList()
}

class WeatherSourceException(val reason: Reason, message: String? = null) : Exception(message) {
    enum class Reason { INVALID_KEY, RATE_LIMITED, NETWORK, BAD_RESPONSE, UNAVAILABLE }
}
