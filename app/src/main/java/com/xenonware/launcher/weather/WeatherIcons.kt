package com.xenonware.launcher.weather

import androidx.annotation.DrawableRes
import com.xenon.mylibrary.R as LibraryR

/**
 * The launcher's built-in weather icons, used whenever the weather did not come from Overcast.
 *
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
