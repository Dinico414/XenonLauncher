package com.xenonware.launcher.util

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt

/**
 * Bounds for the dock pill, expressed as a percentage of the stock dock height and shared by the
 * preference getter, the settings slider and the rendering code.
 *
 * The scale multiplies the dock height, its contents and the floating action button, so the pill
 * keeps its proportions when it is made smaller or larger. The stock size is 100%; the range stays
 * deliberately tight (75%..125%) because the dock sits in the thumb zone and an oversized pill
 * would crowd the app drawer and the pages above it.
 */
const val MIN_DOCK_SIZE_PERCENT = 75
const val MAX_DOCK_SIZE_PERCENT = 125

/** The slider only offers multiples of this percentage. */
const val DOCK_SIZE_STEP_PERCENT = 5

/**
 * Number of discrete stops *strictly between* the two ends, which is what Material3's `Slider`
 * expects for its `steps` argument. Derived from the range rather than hard-coded, so widening the
 * range only means changing [MAX_DOCK_SIZE_PERCENT].
 */
const val DOCK_SIZE_SLIDER_STEPS =
    ((MAX_DOCK_SIZE_PERCENT - MIN_DOCK_SIZE_PERCENT) / DOCK_SIZE_STEP_PERCENT) - 1

/** The scale bounds as a multiplier, for code that multiplies a `Dp`. */
const val MIN_DOCK_SIZE_SCALE = MIN_DOCK_SIZE_PERCENT / 100f
const val MAX_DOCK_SIZE_SCALE = MAX_DOCK_SIZE_PERCENT / 100f

/**
 * The stock dock size, which the settings tile labels as "(default)".
 *
 * This is what the preference getter falls back to and what the tile compares against, kept as one
 * constant so the two can never disagree. It is a multiple of [DOCK_SIZE_STEP_PERCENT] and inside
 * the range by construction, so a stored default always lands exactly on a slider stop.
 */
const val DEFAULT_DOCK_SIZE_PERCENT = 100
const val DEFAULT_DOCK_SIZE_SCALE = DEFAULT_DOCK_SIZE_PERCENT / 100f

/**
 * Bounds for the maximum dock width, in dp, shared by the preference getter, the settings slider and
 * the rendering code.
 *
 * The dock normally caps out at [DEFAULT_DOCK_MAX_WIDTH] dp on wide screens so the pill does not
 * stretch across an entire tablet. Users who prefer a wider or narrower dock can move this between
 * [MIN_DOCK_MAX_WIDTH] dp and [MAX_DOCK_MAX_WIDTH] dp.
 */
const val MIN_DOCK_MAX_WIDTH = 320
const val MAX_DOCK_MAX_WIDTH = 840

/** The slider only offers multiples of this many dp. */
const val DOCK_MAX_WIDTH_STEP = 20

/**
 * Number of discrete stops *strictly between* the two ends, which is what Material3's `Slider`
 * expects for its `steps` argument.
 */
const val DOCK_MAX_WIDTH_SLIDER_STEPS =
    ((MAX_DOCK_MAX_WIDTH - MIN_DOCK_MAX_WIDTH) / DOCK_MAX_WIDTH_STEP) - 1

/** The stock cap the dock uses when the user never touched the setting. */
const val DEFAULT_DOCK_MAX_WIDTH = 540

/** Clamps any incoming scale into the supported range. */
fun sanitizeDockSizeScale(scale: Float): Float = when {
    scale.isNaN() -> 1f
    else -> scale.coerceIn(MIN_DOCK_SIZE_SCALE, MAX_DOCK_SIZE_SCALE)
}

/**
 * Rounds [scale] to the nearest step the slider offers, so a stored or programmatically set value
 * can never sit between two stops. Worked in whole percent to keep float error out of the result.
 */
fun quantizeDockSizeScale(scale: Float): Float {
    val percent = (sanitizeDockSizeScale(scale) * 100f).roundToInt()
    // (percent + halfStep) / step * step rounds to nearest; all values here are positive.
    val snapped = (percent + DOCK_SIZE_STEP_PERCENT / 2) /
            DOCK_SIZE_STEP_PERCENT * DOCK_SIZE_STEP_PERCENT
    return snapped.coerceIn(MIN_DOCK_SIZE_PERCENT, MAX_DOCK_SIZE_PERCENT) / 100f
}

/** [scale] as the whole percentage shown in the settings tile. */
fun dockSizePercent(scale: Float): Int =
    (sanitizeDockSizeScale(scale) * 100f).roundToInt()

/** Clamps any incoming max width into the supported range. */
fun sanitizeDockMaxWidth(width: Int): Int = width.coerceIn(MIN_DOCK_MAX_WIDTH, MAX_DOCK_MAX_WIDTH)

/**
 * Rounds [width] to the nearest step the slider offers, so the stored value always matches one of
 * the slider's stops.
 */
fun quantizeDockMaxWidth(width: Int): Int {
    val safe = sanitizeDockMaxWidth(width)
    // All values here are positive, so + halfStep then integer-divide rounds to nearest.
    val snapped = (safe + DOCK_MAX_WIDTH_STEP / 2) / DOCK_MAX_WIDTH_STEP * DOCK_MAX_WIDTH_STEP
    return snapped.coerceIn(MIN_DOCK_MAX_WIDTH, MAX_DOCK_MAX_WIDTH)
}

/**
 * Scales a stock dock dimension by the user's preference. Applied to every dimension that makes up
 * the dock (pill height and FAB size) so the whole element grows or shrinks as one piece.
 */
fun Dp.scaledByDock(scale: Float): Dp = this * sanitizeDockSizeScale(scale)

/** The dock's maximum width in dp, after applying the user's cap. */
fun dockMaxWidthDp(width: Int): Dp = sanitizeDockMaxWidth(width).dp

/**
 * How much room the dock has, expressed in **dock dp** rather than screen dp.
 *
 * The dock renders inside a `Density` scaled by the size preference, so a screen that is 400dp
 * wide holds 400 screen dp but 500 dock dp at 80%. The physical footprint therefore stays the same
 * while the content simply gets more (smaller) dp to lay out in. Returns screen dp unchanged when
 * [scale] is 100%.
 */
fun availableDockWidthDp(windowWidthDp: Dp, scale: Float): Dp =
    windowWidthDp / sanitizeDockSizeScale(scale)

/**
 * The width the dock is actually allowed to occupy, in dock dp: the user's cap clamped to the space
 * available on screen.
 *
 * Both sides are in dock dp, which is what makes the max-width slider meaningful on a phone. With
 * a 400dp screen at 80% the dock has 500 dock dp available, so caps between 400 and 500 still
 * change the layout, and anything above 500 lets the pill fill the screen.
 */
fun dockWidthCapDp(windowWidthDp: Dp, scale: Float, dockMaxWidth: Int): Dp =
    minOf(availableDockWidthDp(windowWidthDp, scale), dockMaxWidthDp(dockMaxWidth))
