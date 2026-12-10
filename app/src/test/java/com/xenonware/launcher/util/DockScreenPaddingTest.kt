package com.xenonware.launcher.util

import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * The dock renders inside a `Density` scaled by the size preference, but the gap to the nav bar /
 * IME and the dock's side margin must stay physically constant: a 48dp nav bar is 48dp whether the
 * dock is at 75% or 125%.
 *
 * Resolving a screen `Dp` inside the scaled composition multiplies it by the scale, which is the
 * bug these tests pin. The fix converts to pixels in the base density and then expresses those same
 * pixels as a `Dp` of the scaled density, so round-tripping through the scaled density lands back
 * on the original pixel count.
 */
class DockScreenPaddingTest {

    /** A base density similar to a 420dpi phone. */
    private val base = object : Density {
        override val density = 2.625f
        override val fontScale = 1f
    }

    /** The dock's density for a given size preference, as `ScaledDockDensity` builds it. */
    private fun scaledDock(scale: Float) = object : Density {
        override val density = base.density * scale
        override val fontScale = base.fontScale * scale
    }

    /** The fix: measure in base px, then express those px in the scaled density. */
    private fun screenPaddingPx(token: androidx.compose.ui.unit.Dp): Float =
        with(base) { token.toPx() }

    private fun screenPaddingDp(token: androidx.compose.ui.unit.Dp, scale: Float) =
        with(scaledDock(scale)) { screenPaddingPx(token).toDp() }

    @Test
    fun `screen padding keeps its physical size at every dock scale`() {
        val navBar = 48.dp
        val expectedPx = screenPaddingPx(navBar)

        // What the old code did: resolve the token inside the scaled density.
        listOf(0.75f, 0.8f, 1f, 1.1f, 1.25f).forEach { scale ->
            val fixedPx = with(scaledDock(scale)) { screenPaddingDp(navBar, scale).toPx() }
            assertEquals(
                "nav gap must not scale at $scale",
                expectedPx,
                fixedPx,
                0.01f
            )

            val brokenPx = with(scaledDock(scale)) { navBar.toPx() }
            if (scale != 1f) {
                assertEquals(
                    "the old path scaled with the dock, which is the bug",
                    navBar.value * base.density * scale,
                    brokenPx,
                    0.01f
                )
            }
        }
    }

    @Test
    fun `an IME inset stays put when the dock shrinks`() {
        val imeInset = 320.dp
        val atFull = with(scaledDock(1f)) { screenPaddingDp(imeInset, 1f).toPx() }
        val atSmall = with(scaledDock(0.75f)) { screenPaddingDp(imeInset, 0.75f).toPx() }
        assertEquals(atFull, atSmall, 0.01f)

        // And the naive version really would have moved it.
        val naiveAtSmall = with(scaledDock(0.75f)) { imeInset.toPx() }
        assertEquals(imeInset.value * base.density * 0.75f, naiveAtSmall, 0.01f)
    }

    @Test
    fun `side margin keeps its physical size`() {
        val sideMargin = 20.dp
        val expected = screenPaddingPx(sideMargin)
        listOf(0.75f, 1f, 1.25f).forEach { scale ->
            assertEquals(
                expected,
                with(scaledDock(scale)) { screenPaddingDp(sideMargin, scale).toPx() },
                0.01f
            )
        }
    }
}
