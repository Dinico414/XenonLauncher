package com.xenonware.launcher.util

import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Unit tests for the app icon size scaling helpers.
 *
 * Verifies bounds clamping, quantization, percentage calculations, Dp scaling, and default value integrity.
 */
class AppIconSizeTest {

    @Test
    fun `sanitization clamps out-of-range scale`() {
        assertEquals(MIN_APP_ICON_SIZE_SCALE, sanitizeAppIconSizeScale(0.5f), 0f)
        assertEquals(MAX_APP_ICON_SIZE_SCALE, sanitizeAppIconSizeScale(1.5f), 0f)
        assertEquals(DEFAULT_APP_ICON_SIZE_SCALE, sanitizeAppIconSizeScale(Float.NaN), 0f)
    }

    @Test
    fun `quantization rounds to nearest step`() {
        assertEquals(0.75f, quantizeAppIconSizeScale(0.74f), 0f)
        assertEquals(0.80f, quantizeAppIconSizeScale(0.78f), 0f)
        assertEquals(1.00f, quantizeAppIconSizeScale(1.02f), 0f)
        assertEquals(1.25f, quantizeAppIconSizeScale(1.26f), 0f)
    }

    @Test
    fun `appIconSizePercent converts scale to whole percentage`() {
        assertEquals(75, appIconSizePercent(0.75f))
        assertEquals(100, appIconSizePercent(1.00f))
        assertEquals(125, appIconSizePercent(1.25f))
    }

    @Test
    fun `scaledByAppIcon multiplies Dp by scale`() {
        assertEquals(64.dp, 64.dp.scaledByAppIcon(1.0f))
        assertEquals(48.dp, 64.dp.scaledByAppIcon(0.75f))
        assertEquals(80.dp, 64.dp.scaledByAppIcon(1.25f))
    }

    @Test
    fun `default scale is valid and aligns with slider steps`() {
        assertEquals(1.0f, DEFAULT_APP_ICON_SIZE_SCALE, 0f)
        assertEquals(DEFAULT_APP_ICON_SIZE_SCALE, quantizeAppIconSizeScale(DEFAULT_APP_ICON_SIZE_SCALE), 0f)
        assertEquals(DEFAULT_APP_ICON_PERCENT, appIconSizePercent(DEFAULT_APP_ICON_SIZE_SCALE))
        assertEquals(
            0,
            (DEFAULT_APP_ICON_PERCENT - MIN_APP_ICON_PERCENT) % APP_ICON_SIZE_STEP_PERCENT
        )
    }
}
