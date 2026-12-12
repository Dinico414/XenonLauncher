package com.xenonware.launcher.util

import androidx.annotation.StringRes
import com.xenonware.launcher.R

enum class AppDrawerGridSize(val id: Int, @StringRes val labelRes: Int) {
    LESS(0, R.string.grid_size_less),
    DEFAULT(1, R.string.grid_size_default),
    MORE(2, R.string.grid_size_more);

    val phoneColumns: Int
        get() = when (this) {
            LESS -> 3
            DEFAULT -> 4
            MORE -> 5
        }

    val tabletColumns: Int
        get() = when (this) {
            LESS -> 4
            DEFAULT -> 6
            MORE -> 8
        }

    fun portraitColumns(isTablet: Boolean): Int = if (isTablet) tabletColumns else phoneColumns

    companion object {
        fun fromId(id: Int): AppDrawerGridSize = entries.firstOrNull { it.id == id } ?: DEFAULT
    }
}
