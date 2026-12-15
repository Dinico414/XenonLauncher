package com.xenonware.launcher.pages

import org.junit.Assert.assertEquals
import org.junit.Test

class PageMotionTest {

    private val types = listOf(
        PageType.Card,        // media
        PageType.Default,     // notifications
        PageType.OverlayCard, // widgets
    )


    @Test
    fun `distance wraps across the loop boundary`() {
        val n = types.size
        assertEquals(1f, signedDistance(0f, 2, n), 0.0001f)
        assertEquals(-1f, signedDistance(2f, 0, n), 0.0001f)
    }

    @Test
    fun `distance is unaffected by the repeat count`() {
        val n = types.size
        assertEquals(0.5f, signedDistance(0.5f, 0, n), 0.0001f)
        assertEquals(0.5f, signedDistance(n * 750f + 0.5f, 0, n), 0.0001f)
        assertEquals(0.5f, signedDistance(n * 750f + 0.5f, n * 750, n), 0.0001f)
    }

    @Test
    fun `a page is never more than half a loop away`() {
        val n = types.size
        for (i in 0 until n) {
            val d = signedDistance(1f, i, n)
            assert(d >= -n.toFloat() / 2f && d <= n.toFloat() / 2f) { "distance $d out of range" }
        }
    }

    // ── Card progress (dynamic corner radius) ──────────────────────────────────────────────────

    @Test
    fun `card progress is full only when the card is centred`() {
        val n = types.size
        assertEquals(1f, cardProgress(0f, 0, n), 0.0001f)
        assertEquals(1f, cardProgress(n * 750f, 0, n), 0.0001f)
    }

    @Test
    fun `card progress falls off in both directions`() {
        val n = types.size
        assertEquals(0.5f, cardProgress(0.5f, 0, n), 0.0001f)
        assertEquals(0.5f, cardProgress(-0.5f, 0, n), 0.0001f)
        assertEquals(0f, cardProgress(1f, 0, n), 0.0001f)
    }

    @Test
    fun `card progress is not tied to index zero`() {
        val n = types.size
        assertEquals(1f, cardProgress(2f, 2, n), 0.0001f)
        assertEquals(1f, cardProgress(n * 750f + 2f, n * 750 + 2, n), 0.0001f)
        assertEquals(0f, cardProgress(0f, 2, n), 0.0001f)
    }

    // ── Blur ───────────────────────────────────────────────────────────────────────────────────

    @Test
    fun `blur follows the page type that is settled`() {
        val n = types.size
        assertEquals(1f, wallpaperBlurFraction(0f, types), 0.0001f)   // card
        assertEquals(0f, wallpaperBlurFraction(1f, types), 0.0001f)   // default
        assertEquals(0f, wallpaperBlurFraction(2f, types), 0.0001f)   // overlay
    }

    @Test
    fun `blur ramps between pages while swiping`() {
        assertEquals(0.5f, wallpaperBlurFraction(0.5f, types), 0.0001f) // card -> default
    }

    @Test
    fun `blur is identical under the repeat count`() {
        val n = types.size
        for (i in 0 until n) {
            assertEquals(
                wallpaperBlurFraction(i.toFloat(), types),
                wallpaperBlurFraction(n * 750f + i, types),
                0.0001f,
            )
        }
    }

    @Test
    fun `a plain page at a large infinite-scroll position stays sharp`() {
        val n = types.size
        assertEquals(0f, wallpaperBlurFraction(n * 750f + 1f, types), 0.0001f)
        assertEquals(0f, wallpaperBlurFraction(n * 750f + 2f, types), 0.0001f)
    }

    // ── Type properties ───────────────────────────────────────────────────────────────────────

    @Test
    fun `card does not move and is never clipped`() {
        assertEquals(0f, PageType.Card.parallaxFraction, 0.0001f)
        assertEquals(0f, PageType.Card.scaleDelta, 0.0001f)
        assertEquals(false, PageType.Card.moves)
        assert(PageType.Card.elevation > 0f) { "card must sit above its neighbours" }
    }

    @Test
    fun `ordinary pages move`() {
        assertEquals(true, PageType.Default.moves)
        assertEquals(true, PageType.OverlayCard.moves)
        assertEquals(true, PageType.Blur.moves)
    }
}