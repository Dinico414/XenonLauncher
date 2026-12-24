package com.xenonware.launcher.weather.icons

import android.content.Context
import android.content.Intent

/**
 * Detects whether Overcast is installed.
 *
 * The Overcast icon rebuild is gated on this: the artwork and the feature itself are billed as
 * part of an Overcast install, so the launcher offers it only when the app is actually there.
 */
object OvercastInstall {
    const val PACKAGE = "com.sameerasw.overcast"

    /** Overcast's island provider action — a more precise signal than the package alone. */
    private const val ISLAND_ACTION = "com.sameerasw.island.PROVIDER"

    fun isInstalled(context: Context): Boolean = try {
        @Suppress("DEPRECATION")
        context.packageManager.getPackageInfo(PACKAGE, 0)
        true
    } catch (_: Exception) {
        false
    }

    /**
     * True when Overcast is installed *and* declares the island provider, i.e. the build that
     * actually matches this icon library. Used for wording only — [isInstalled] is the gate.
     */
    fun hasIslandProvider(context: Context): Boolean = try {
        context.packageManager.queryIntentServices(Intent(ISLAND_ACTION), 0)
            .any { it.serviceInfo.packageName == PACKAGE }
    } catch (_: Exception) {
        false
    }
}
