package com.xenonware.launcher.util

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import kotlin.math.roundToInt

const val MIN_GLASS_OPACITY_PERCENT = 50
const val MAX_GLASS_OPACITY_PERCENT = 100
const val GLASS_OPACITY_STEP_PERCENT = 5
const val GLASS_OPACITY_SLIDER_STEPS =
    ((MAX_GLASS_OPACITY_PERCENT - MIN_GLASS_OPACITY_PERCENT) / GLASS_OPACITY_STEP_PERCENT) - 1
const val MIN_GLASS_OPACITY = MIN_GLASS_OPACITY_PERCENT / 100f
const val MAX_GLASS_OPACITY = MAX_GLASS_OPACITY_PERCENT / 100f
const val DEFAULT_GLASS_OPACITY_PERCENT = 65
const val DEFAULT_GLASS_OPACITY = DEFAULT_GLASS_OPACITY_PERCENT / 100f

fun sanitizeGlassOpacity(opacity: Float): Float = when {
    opacity.isNaN() -> DEFAULT_GLASS_OPACITY
    else -> opacity.coerceIn(MIN_GLASS_OPACITY, MAX_GLASS_OPACITY)
}


fun quantizeGlassOpacity(opacity: Float): Float {
    val percent = (sanitizeGlassOpacity(opacity) * 100f).roundToInt()
    val snapped = (percent + GLASS_OPACITY_STEP_PERCENT / 2) /
            GLASS_OPACITY_STEP_PERCENT * GLASS_OPACITY_STEP_PERCENT
    return snapped.coerceIn(MIN_GLASS_OPACITY_PERCENT, MAX_GLASS_OPACITY_PERCENT) / 100f
}

fun glassOpacityPercent(opacity: Float): Int =
    (sanitizeGlassOpacity(opacity) * 100f).roundToInt()

fun glassContainerColor(surface: Color, opacity: Float, isDarkTheme: Boolean): Color {
    val alpha = sanitizeGlassOpacity(opacity)
    val tintAmount = (if (isDarkTheme) 0.5f else 0.15f) * (1f - alpha)
    return lerp(surface, Color.Black, tintAmount).copy(alpha = alpha)
}
