package com.xenonware.launcher.weather

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/**
 * Overcast sends `com.sameerasw.overcast.action.WEATHER_UPDATED` to apps holding
 * `READ_WEATHER` after every weather update and whenever the user changes their icon style
 * or units. It carries no data — the launcher queries the provider when it arrives.
 *
 * The actual refresh is a no-op if Overcast is not the active source; the ViewModel's own
 * refresh loop is the fallback when this broadcast never arrives.
 */
class OvercastWeatherReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != OVERCAST_WEATHER_UPDATED) return
        WeatherRefreshSignal.requestRefresh()
    }

    companion object {
        private const val OVERCAST_WEATHER_UPDATED =
            "com.sameerasw.overcast.action.WEATHER_UPDATED"
    }
}
