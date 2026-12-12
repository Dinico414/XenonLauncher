package com.xenonware.launcher.util

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.text.font.FontFamily
import kotlin.math.roundToInt

const val MIN_CLOCK_SIZE_PERCENT = 100
const val MAX_CLOCK_SIZE_PERCENT = 300

const val CLOCK_SIZE_STEP_PERCENT = 10

const val CLOCK_SIZE_SLIDER_STEPS =
    ((MAX_CLOCK_SIZE_PERCENT - MIN_CLOCK_SIZE_PERCENT) / CLOCK_SIZE_STEP_PERCENT) - 1

const val MIN_CLOCK_SIZE_SCALE = MIN_CLOCK_SIZE_PERCENT / 100f
const val MAX_CLOCK_SIZE_SCALE = MAX_CLOCK_SIZE_PERCENT / 100f

fun sanitizeClockSizeScale(scale: Float): Float = when {
    scale.isNaN() -> MIN_CLOCK_SIZE_SCALE
    else -> scale.coerceIn(MIN_CLOCK_SIZE_SCALE, MAX_CLOCK_SIZE_SCALE)
}

fun quantizeClockSizeScale(scale: Float): Float {
    val percent = (sanitizeClockSizeScale(scale) * 100f).roundToInt()
    val snapped = (percent + CLOCK_SIZE_STEP_PERCENT / 2) /
            CLOCK_SIZE_STEP_PERCENT * CLOCK_SIZE_STEP_PERCENT
    return snapped.coerceIn(MIN_CLOCK_SIZE_PERCENT, MAX_CLOCK_SIZE_PERCENT) / 100f
}

fun clockSizePercent(scale: Float): Int =
    (sanitizeClockSizeScale(scale) * 100f).roundToInt()

enum class ClockFont( val id: Int) {
    MAIN(0),
    SECONDARY(1);

    companion object {
        fun fromId(id: Int): ClockFont = entries.find { it.id == id } ?: MAIN
    }
}

@Composable
@ReadOnlyComposable
fun ClockFont.family(): FontFamily = when (this) {
    ClockFont.MAIN -> mainFontFamily
    ClockFont.SECONDARY -> subFontFamily
}
