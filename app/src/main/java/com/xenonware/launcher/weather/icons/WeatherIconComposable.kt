package com.xenonware.launcher.weather.icons

import android.content.Context
import androidx.annotation.DrawableRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import com.xenonware.launcher.data.SharedPreferenceManager
// The stock wi_* icons live in the mylibrary module's R, not the app's.
import com.xenon.mylibrary.R as LibraryR

/**
 * One entry point for picking a weather icon drawable, used by the At a Glance block and the
 * dock pill.
 *
 * Reads the Overcast icon rebuild preference and, when it is on and Overcast is installed, returns
 * Overcast artwork. Otherwise it falls back to the launcher's stock `wi_*` set, so behaviour is
 * unchanged for users who have not opted in.
 */
@Composable
@DrawableRes
fun rememberWeatherIconRes(condition: String, isDay: Boolean): Int {
    val context = LocalContext.current
    val prefs = remember { SharedPreferenceManager(context) }

    // Subscribe so flipping the toggle in Settings recomposes every weather icon live rather
    // than only after the process restarts.
    val overcastEnabled by prefs.observeBoolean(KEY_ENABLED, false)
    val styleId by prefs.observeString(KEY_STYLE, "")

    val available = remember(overcastEnabled) {
        overcastEnabled && OvercastInstall.isInstalled(context)
    }

    return remember(condition, isDay, available, styleId) {
        if (available) {
            val style = OvercastIconStyle.fromId(styleId)
            WeatherIconResolver.iconForText(style, condition, isDay)
        } else {
            stockWeatherIconRes(condition, isDay)
        }
    }
}

private const val KEY_ENABLED = "weather_overcast_icons_enabled"
private const val KEY_STYLE = "weather_overcast_icon_style"

/**
 * Reads a boolean preference and recomposes the caller whenever it changes.
 *
 * The preference file is the source of truth (Settings writes it, other processes may too), so
 * this listens for changes rather than caching a value that could go stale.
 */
@Composable
private fun SharedPreferenceManager.observeBoolean(key: String, default: Boolean): State<Boolean> {
    val context = LocalContext.current
    val state = remember { mutableStateOf(readBoolean(context, key, default)) }
    DisposableEffect(key) {
        val listener = android.content.SharedPreferences.OnSharedPreferenceChangeListener { _, changed ->
            if (changed == key) state.value = readBoolean(context, key, default)
        }
        registerListener(listener)
        onDispose { unregisterListener(listener) }
    }
    return state
}

@Composable
private fun SharedPreferenceManager.observeString(key: String, default: String): State<String> {
    val context = LocalContext.current
    val state = remember { mutableStateOf(readString(context, key, default)) }
    DisposableEffect(key) {
        val listener = android.content.SharedPreferences.OnSharedPreferenceChangeListener { _, changed ->
            if (changed == key) state.value = readString(context, key, default)
        }
        registerListener(listener)
        onDispose { unregisterListener(listener) }
    }
    return state
}

private fun readBoolean(context: Context, key: String, default: Boolean): Boolean =
    SharedPreferenceManager(context).readBoolean(key, default)

private fun readString(context: Context, key: String, default: String): String =
    SharedPreferenceManager(context).readString(key, default)

/**
 * The launcher's original condition → `wi_*` mapping, unchanged apart from extraction.
 * Day/night variants are suffixed `1`/`0`.
 */
@DrawableRes
fun stockWeatherIconRes(condition: String, currentIsDay: Boolean): Int {
    val c = condition.lowercase()
    val (day, night) = when {
        c.contains("thunder shower") || c.contains("t-shower") || c.contains("gewitterregen") ->
            LibraryR.drawable.wi_tshower1 to LibraryR.drawable.wi_tshower0
        c.contains("thunder") || c.contains("storm") || c.contains("gewitter") || c.contains("sturm") ->
            LibraryR.drawable.wi_tstorm1 to LibraryR.drawable.wi_tstorm0
        c.contains("tornado") -> LibraryR.drawable.wi_tornado1 to LibraryR.drawable.wi_tornado0
        c.contains("hail") || c.contains("hagel") -> LibraryR.drawable.wi_hail1 to LibraryR.drawable.wi_hail0
        c.contains("sleet") || c.contains("schneeregen") -> LibraryR.drawable.wi_sleet1 to LibraryR.drawable.wi_sleet0
        c.contains("light snow") || c.contains("flurr") || c.contains("leichter schnee") ->
            LibraryR.drawable.wi_lsnow1 to LibraryR.drawable.wi_lsnow0
        c.contains("snow") || c.contains("ice") || c.contains("schnee") || c.contains("eis") ->
            LibraryR.drawable.wi_snow1 to LibraryR.drawable.wi_snow0
        c.contains("shower") || c.contains("drizzle") || c.contains("schauer") || c.contains("niesel") ->
            LibraryR.drawable.wi_shower1 to LibraryR.drawable.wi_shower0
        c.contains("rain") || c.contains("regen") -> LibraryR.drawable.wi_rain1 to LibraryR.drawable.wi_rain0
        c.contains("fog") || c.contains("mist") || c.contains("haze") || c.contains("nebel") ||
            c.contains("dunst") -> LibraryR.drawable.wi_fog1 to LibraryR.drawable.wi_fog0
        c.contains("wind") -> LibraryR.drawable.wi_windy1 to LibraryR.drawable.wi_windy0
        c.contains("partly") || c.contains("teilweise") || c.contains("leicht bewölkt") ->
            LibraryR.drawable.wi_pcloudy1 to LibraryR.drawable.wi_pcloudy0
        c.contains("overcast") || c.contains("cloud") || c.contains("bedeckt") || c.contains("wolken") ||
            c.contains("wolkig") || c.contains("bewölkt") -> LibraryR.drawable.wi_mcloudy1 to LibraryR.drawable.wi_mcloudy0
        c.contains("clear") || c.contains("sunny") || c.contains("klar") || c.contains("sonnig") ->
            LibraryR.drawable.wi_clear1 to LibraryR.drawable.wi_clear0
        else -> LibraryR.drawable.wi_unknown1 to LibraryR.drawable.wi_unknown0
    }
    return if (currentIsDay) day else night
}
