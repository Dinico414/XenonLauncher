package com.xenonware.launcher.util

import androidx.compose.ui.unit.Dp
import kotlin.math.roundToInt

/**
 * Bounds for the app drawer icon, expressed as a percentage of the stock icon size and shared by
 * the preference getter, the settings slider and the rendering code.
 *
 * The scale multiplies the icon, the focus ring around it and the notification badge offset, so a
 * resized icon keeps its proportions instead of growing past its own outline. The stock size is
 * 100%; the range stops at 125% because a drawer cell has to stay inside its grid column, and at
 * 75% so labels stay legible under the icon.
 */
const val MIN_APP_ICON_PERCENT = 75
const val MAX_APP_ICON_PERCENT = 125

/** The slider only offers multiples of this percentage, matching the dock size control. */
const val APP_ICON_SIZE_STEP_PERCENT = 5

/**
 * Number of discrete stops *strictly between* the two ends, which is what Material3's `Slider`
 * expects for its `steps` argument. Derived from the range rather than hard-coded.
 */
const val APP_ICON_SIZE_SLIDER_STEPS =
    ((MAX_APP_ICON_PERCENT - MIN_APP_ICON_PERCENT) / APP_ICON_SIZE_STEP_PERCENT) - 1

/** The scale bounds as a multiplier, for code that multiplies a `Dp`. */
const val MIN_APP_ICON_SIZE_SCALE = MIN_APP_ICON_PERCENT / 100f
const val MAX_APP_ICON_SIZE_SCALE = MAX_APP_ICON_PERCENT / 100f

/**
 * The stock icon size, which the settings tile labels as "(default)".
 *
 * This is what the preference getter falls back to and what the tile compares against, kept as one
 * constant so the two can never disagree. Keeping it at 100% means the default look is exactly what
 * it was before this setting existed.
 */
const val DEFAULT_APP_ICON_PERCENT = 100
const val DEFAULT_APP_ICON_SIZE_SCALE = DEFAULT_APP_ICON_PERCENT / 100f

/** Clamps any incoming scale into the supported range. */
fun sanitizeAppIconSizeScale(scale: Float): Float = when {
    scale.isNaN() -> DEFAULT_APP_ICON_SIZE_SCALE
    else -> scale.coerceIn(MIN_APP_ICON_SIZE_SCALE, MAX_APP_ICON_SIZE_SCALE)
}

/**
 * Rounds [scale] to the nearest step the slider offers, so a stored or programmatically set value
 * can never sit between two stops. Worked in whole percent to keep float error out of the result.
 */
fun quantizeAppIconSizeScale(scale: Float): Float {
    val percent = (sanitizeAppIconSizeScale(scale) * 100f).roundToInt()
    // (percent + halfStep) / step * step rounds to nearest; all values here are positive.
    val snapped = (percent + APP_ICON_SIZE_STEP_PERCENT / 2) /
            APP_ICON_SIZE_STEP_PERCENT * APP_ICON_SIZE_STEP_PERCENT
    return snapped.coerceIn(MIN_APP_ICON_PERCENT, MAX_APP_ICON_PERCENT) / 100f
}

/** [scale] as the whole percentage shown in the settings tile. */
fun appIconSizePercent(scale: Float): Int =
    (sanitizeAppIconSizeScale(scale) * 100f).roundToInt()

/**
 * Scales a stock drawer dimension by the user's preference. Applied to the icon, its focus ring and
 * the badge offset so the whole cell grows or shrinks as one piece.
 */
fun Dp.scaledByAppIcon(scale: Float): Dp = this * sanitizeAppIconSizeScale(scale)
