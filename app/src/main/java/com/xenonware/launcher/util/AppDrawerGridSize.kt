package com.xenonware.launcher.util

import androidx.annotation.StringRes
import com.xenonware.launcher.R

/**
 * Column count for the app drawer grid, picked by the user from the drawer's overflow menu.
 *
 * "Less" means fewer, larger icons, "More" means more, smaller ones, and "Default" keeps the
 * launcher's original column counts. Phones and tablets have different comfortable ranges, so the
 * same choice maps to a different column count on each: a phone lays out 3 / 4 / 5 columns, a
 * tablet 4 / 6 / 8.
 *
 * Only the portrait grid uses this value; landscape and tablet-desktop windows keep deriving their
 * columns from the window width, where a fixed count either wastes space or crowds the icons.
 */
enum class AppDrawerGridSize(val id: Int, @StringRes val labelRes: Int) {
    LESS(0, R.string.grid_size_less),
    DEFAULT(1, R.string.grid_size_default),
    MORE(2, R.string.grid_size_more);

    /** Columns the drawer uses in portrait on a phone-sized window. */
    val phoneColumns: Int
        get() = when (this) {
            LESS -> 3
            DEFAULT -> 4
            MORE -> 5
        }

    /** Columns the drawer uses in portrait on a tablet-sized window. */
    val tabletColumns: Int
        get() = when (this) {
            LESS -> 4
            DEFAULT -> 6
            MORE -> 8
        }

    /** Columns the drawer uses in portrait, picking the phone or tablet range. */
    fun portraitColumns(isTablet: Boolean): Int = if (isTablet) tabletColumns else phoneColumns

    companion object {
        /** Resolves a persisted [id], falling back to [DEFAULT] for unknown values. */
        fun fromId(id: Int): AppDrawerGridSize = entries.firstOrNull { it.id == id } ?: DEFAULT
    }
}
