package com.xenonware.launcher.util

import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Unit tests for the dock width helpers.
 *
 * The dock renders inside a `Density` scaled by the size preference, so the available room has to
 * be expressed in dock dp: a 400dp screen holds 400 screen dp but 500 dock dp at 80%. These tests
 * pin that relationship, since getting it wrong made the max-width cap a no-op on phones.
 */
class DockSizeTest {

    @Test
    fun `available width equals screen width at full scale`() {
        assertEquals(400.dp, availableDockWidthDp(400.dp, 1f))
    }

    @Test
    fun `shrinking the dock frees up dock dp`() {
        // 400 screen dp at 80% -> the scaled density fits 500 dock dp into the same space.
        assertEquals(500.dp, availableDockWidthDp(400.dp, 0.8f))
    }

    @Test
    fun `growing the dock reduces the available dock dp`() {
        assertEquals(320.dp, availableDockWidthDp(400.dp, 1.25f))
    }

    @Test
    fun `available width tolerance for float scale`() {
        // 5% steps of a 1000dp screen must not drift.
        assertEquals(1250f, availableDockWidthDp(1000.dp, 0.8f).value, 0.01f)
    }

    @Test
    fun `width cap uses the user preference when it fits`() {
        // 400 screen dp at 100% leaves 400 dock dp, so a 320dp cap binds.
        assertEquals(320.dp, dockWidthCapDp(400.dp, 1f, 320))
    }

    @Test
    fun `width cap binds on a phone once the dock is shrunk`() {
        // The bug: at 80% a 400dp screen offers 500 dock dp, so a 420dp cap must still narrow the
        // pill. Previously the cap was clamped to the screen width in screen dp first, which made
        // every value below 400dp look identical.
        assertEquals(420.dp, dockWidthCapDp(400.dp, 0.8f, 420))
    }

    @Test
    fun `width cap above the available room falls back to the screen`() {
        // 500 dock dp available on that same phone, so an 840dp cap cannot widen past the window.
        assertEquals(500.dp, dockWidthCapDp(400.dp, 0.8f, 840))
    }

    @Test
    fun `width cap never exceeds the window`() {
        val cap = dockWidthCapDp(360.dp, 1.25f, 840)
        assertEquals(288.dp, cap)
        assertEquals(true, cap <= 360.dp)
    }

    @Test
    fun `out of range values are sanitized before scaling`() {
        // A corrupt scale must not produce a division by zero or a negative width: 0% clamps to the
        // 75% floor and NaN falls back to 100%.
        assertEquals(533.33f, availableDockWidthDp(400.dp, 0f).value, 0.01f)
        assertEquals(400.dp, availableDockWidthDp(400.dp, Float.NaN))
        assertEquals(
            availableDockWidthDp(400.dp, MIN_DOCK_SIZE_SCALE),
            availableDockWidthDp(400.dp, 0f)
        )
    }

    @Test
    fun `max width preference is clamped to the supported range`() {
        assertEquals(MIN_DOCK_MAX_WIDTH, sanitizeDockMaxWidth(10))
        assertEquals(MAX_DOCK_MAX_WIDTH, sanitizeDockMaxWidth(99_999))
        assertEquals(DEFAULT_DOCK_MAX_WIDTH, sanitizeDockMaxWidth(DEFAULT_DOCK_MAX_WIDTH))
    }

    @Test
    fun `the default width is a value the slider can actually land on`() {
        // The settings tile compares the stored value against DEFAULT_DOCK_MAX_WIDTH to show the
        // "(default)" marker. If the default were not a slider stop, the quantizer would move the
        // stored value off it and the marker would never appear.
        assertEquals(DEFAULT_DOCK_MAX_WIDTH, quantizeDockMaxWidth(DEFAULT_DOCK_MAX_WIDTH))
        assertEquals(
            0,
            (DEFAULT_DOCK_MAX_WIDTH - MIN_DOCK_MAX_WIDTH) % DOCK_MAX_WIDTH_STEP
        )
    }

    @Test
    fun `the default width sits inside the supported range`() {
        assertEquals(
            DEFAULT_DOCK_MAX_WIDTH,
            sanitizeDockMaxWidth(DEFAULT_DOCK_MAX_WIDTH)
        )
    }

    @Test
    fun `the default scale is a value the slider can actually land on`() {
        // The settings tile compares the shown percent against DEFAULT_DOCK_SIZE_PERCENT to decide
        // whether to render "(default)". Plumbing the constant through the preference's fallback
        // and the quantizer must all agree on one value, or the marker would never appear.
        assertEquals(1f, DEFAULT_DOCK_SIZE_SCALE, 0f)
        assertEquals(DEFAULT_DOCK_SIZE_SCALE, quantizeDockSizeScale(DEFAULT_DOCK_SIZE_SCALE), 0f)
        assertEquals(DEFAULT_DOCK_SIZE_PERCENT, dockSizePercent(DEFAULT_DOCK_SIZE_SCALE))
        assertEquals(
            0,
            (DEFAULT_DOCK_SIZE_PERCENT - MIN_DOCK_SIZE_PERCENT) % DOCK_SIZE_STEP_PERCENT
        )
    }

    @Test
    fun `the default scale sits inside the supported range`() {
        assertEquals(
            DEFAULT_DOCK_SIZE_SCALE,
            sanitizeDockSizeScale(DEFAULT_DOCK_SIZE_SCALE),
            0f
        )
    }

    @Test
    fun `the default scale is unaffected by the width helpers`() {
        // The dock has exactly the window width available at the stock size, so the default reads
        // as "the whole screen" on every device.
        assertEquals(411.dp, availableDockWidthDp(411.dp, DEFAULT_DOCK_SIZE_SCALE))
    }
}
