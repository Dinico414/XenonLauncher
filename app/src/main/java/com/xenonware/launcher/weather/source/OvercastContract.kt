package com.xenonware.launcher.weather.source

import android.content.Context
import android.content.Intent
import android.net.Uri

/**
 * The public surface of Overcast's weather API.
 *
 * Authority and permission are built from Overcast's application id
 * (`com.sameerasw.overcast`), so they are stable strings here rather than a dependency.
 * Documented in Overcast's `docs/WEATHER_API.md`.
 */
object OvercastContract {
    const val PACKAGE = "com.sameerasw.overcast"

    /** Stable [WeatherSource.id] for the Overcast-fed source. */
    const val ID = "overcast"

    /** Runtime permission the user grants once per app. */
    const val PERMISSION = "com.sameerasw.overcast.permission.READ_WEATHER"

    /** Broadcast Overcast sends to permitted apps after every weather update. Carries no data. */
    const val ACTION_UPDATED = "com.sameerasw.overcast.action.WEATHER_UPDATED"

    private const val AUTHORITY = "com.sameerasw.overcast.weather"

    val BASE: Uri = Uri.parse("content://$AUTHORITY")
    val CURRENT: Uri = BASE.buildUpon().appendPath("current").build()
    val HOURLY: Uri = BASE.buildUpon().appendPath("hourly").build()
    val DAILY: Uri = BASE.buildUpon().appendPath("daily").build()
    val ALERTS: Uri = BASE.buildUpon().appendPath("alerts").build()

    fun isInstalled(context: Context): Boolean = try {
        @Suppress("DEPRECATION")
        context.packageManager.getPackageInfo(PACKAGE, 0)
        true
    } catch (_: Exception) {
        false
    }

    fun hasPermission(context: Context): Boolean = try {
        context.checkSelfPermission(PERMISSION) == android.content.pm.PackageManager.PERMISSION_GRANTED
    } catch (_: Exception) {
        false
    }

    /**
     * True when Overcast is installed and the user has allowed the launcher to read its weather.
     * This is the condition for "Overcast is the weather source".
     */
    fun canRead(context: Context): Boolean = isInstalled(context) && hasPermission(context)

    /** Overcast only delivers [ACTION_UPDATED] to apps that hold [PERMISSION]. */
    fun updatedIntent(): Intent = Intent(ACTION_UPDATED)
}
