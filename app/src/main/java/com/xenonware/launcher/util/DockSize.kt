package com.xenonware.launcher.util

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt

const val MIN_DOCK_SIZE_PERCENT = 75
const val MAX_DOCK_SIZE_PERCENT = 125

const val DOCK_SIZE_STEP_PERCENT = 5

const val DOCK_SIZE_SLIDER_STEPS =
    ((MAX_DOCK_SIZE_PERCENT - MIN_DOCK_SIZE_PERCENT) / DOCK_SIZE_STEP_PERCENT) - 1

const val MIN_DOCK_SIZE_SCALE = MIN_DOCK_SIZE_PERCENT / 100f
const val MAX_DOCK_SIZE_SCALE = MAX_DOCK_SIZE_PERCENT / 100f

const val DEFAULT_DOCK_SIZE_PERCENT = 100
const val DEFAULT_DOCK_SIZE_SCALE = DEFAULT_DOCK_SIZE_PERCENT / 100f

const val MIN_DOCK_MAX_WIDTH = 320
const val MAX_DOCK_MAX_WIDTH = 840

const val DOCK_MAX_WIDTH_STEP = 20

const val DOCK_MAX_WIDTH_SLIDER_STEPS =
    ((MAX_DOCK_MAX_WIDTH - MIN_DOCK_MAX_WIDTH) / DOCK_MAX_WIDTH_STEP) - 1

const val DEFAULT_DOCK_MAX_WIDTH = 540

fun sanitizeDockSizeScale(scale: Float): Float = when {
    scale.isNaN() -> 1f
    else -> scale.coerceIn(MIN_DOCK_SIZE_SCALE, MAX_DOCK_SIZE_SCALE)
}

fun quantizeDockSizeScale(scale: Float): Float {
    val percent = (sanitizeDockSizeScale(scale) * 100f).roundToInt()
    // (percent + halfStep) / step * step rounds to nearest; all values here are positive.
    val snapped = (percent + DOCK_SIZE_STEP_PERCENT / 2) /
            DOCK_SIZE_STEP_PERCENT * DOCK_SIZE_STEP_PERCENT
    return snapped.coerceIn(MIN_DOCK_SIZE_PERCENT, MAX_DOCK_SIZE_PERCENT) / 100f
}

fun dockSizePercent(scale: Float): Int =
    (sanitizeDockSizeScale(scale) * 100f).roundToInt()

fun sanitizeDockMaxWidth(width: Int): Int = width.coerceIn(MIN_DOCK_MAX_WIDTH, MAX_DOCK_MAX_WIDTH)

fun quantizeDockMaxWidth(width: Int): Int {
    val safe = sanitizeDockMaxWidth(width)
    val snapped = (safe + DOCK_MAX_WIDTH_STEP / 2) / DOCK_MAX_WIDTH_STEP * DOCK_MAX_WIDTH_STEP
    return snapped.coerceIn(MIN_DOCK_MAX_WIDTH, MAX_DOCK_MAX_WIDTH)
}

fun Dp.scaledByDock(scale: Float): Dp = this * sanitizeDockSizeScale(scale)

fun dockMaxWidthDp(width: Int): Dp = sanitizeDockMaxWidth(width).dp

fun availableDockWidthDp(windowWidthDp: Dp, scale: Float): Dp =
    windowWidthDp / sanitizeDockSizeScale(scale)

fun dockWidthCapDp(windowWidthDp: Dp, scale: Float, dockMaxWidth: Int): Dp =
    minOf(availableDockWidthDp(windowWidthDp, scale), dockMaxWidthDp(dockMaxWidth))
