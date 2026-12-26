package com.xenonware.launcher.util

import androidx.compose.ui.unit.Dp
import kotlin.math.roundToInt

const val MIN_APP_ICON_PERCENT = 75
const val MAX_APP_ICON_PERCENT = 125
const val APP_ICON_SIZE_STEP_PERCENT = 5
const val APP_ICON_SIZE_SLIDER_STEPS =
    ((MAX_APP_ICON_PERCENT - MIN_APP_ICON_PERCENT) / APP_ICON_SIZE_STEP_PERCENT) - 1
const val MIN_APP_ICON_SIZE_SCALE = MIN_APP_ICON_PERCENT / 100f
const val MAX_APP_ICON_SIZE_SCALE = MAX_APP_ICON_PERCENT / 100f
const val DEFAULT_APP_ICON_PERCENT = 100
const val DEFAULT_APP_ICON_SIZE_SCALE = DEFAULT_APP_ICON_PERCENT / 100f

fun sanitizeAppIconSizeScale(scale: Float): Float = when {
    scale.isNaN() -> DEFAULT_APP_ICON_SIZE_SCALE
    else -> scale.coerceIn(MIN_APP_ICON_SIZE_SCALE, MAX_APP_ICON_SIZE_SCALE)
}

fun quantizeAppIconSizeScale(scale: Float): Float {
    val percent = (sanitizeAppIconSizeScale(scale) * 100f).roundToInt()
    val snapped = (percent + APP_ICON_SIZE_STEP_PERCENT / 2) /
            APP_ICON_SIZE_STEP_PERCENT * APP_ICON_SIZE_STEP_PERCENT
    return snapped.coerceIn(MIN_APP_ICON_PERCENT, MAX_APP_ICON_PERCENT) / 100f
}

fun appIconSizePercent(scale: Float): Int =
    (sanitizeAppIconSizeScale(scale) * 100f).roundToInt()

fun Dp.scaledByAppIcon(scale: Float): Dp = this * sanitizeAppIconSizeScale(scale)
