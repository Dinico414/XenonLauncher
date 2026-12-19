package com.xenonware.launcher.pages

import org.junit.Assert.assertEquals
import org.junit.Test

class PageMotionTest {

    // media = card, notifications = default, widgets = default
    private val types = listOf(
        PageType.Card,
        PageType.Default,
        PageType.Default,
    )

    private val cardIndex = 0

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

    // ── Swipe pair ────────────────────────────────────────────────────────────────────────────

    @Test
    fun `swipe pair follows the settled page`() {
        val n = types.size
        assertEquals(0 to 1, swipePair(0f, n))
        assertEquals(1 to 2, swipePair(1.25f, n))
        assertEquals(2 to 0, swipePair(2.9f, n)) // wraps
    }

    @Test
    fun `swipe pair is identical under the repeat count`() {
        val n = types.size
        assertEquals(swipePair(1.25f, n), swipePair(n * 750f + 1.25f, n))
    }

    // ── Recede rule: only a swipe involving the card moves anything ───────────────────────────

    @Test
    fun `the card never recedes`() {
        val n = types.size
        for (position in listOf(0f, 0.5f, 1f, 1.5f, 2f, n * 750f + 0.5f)) {
            assertEquals(
                "card must stay put at $position",
                0f,
                cardRecedeProgress(position, cardIndex, n, cardIndex),
                0.0001f,
            )
        }
    }

    @Test
    fun `the plain page recedes while the card is swiped over`() {
        val n = types.size
        // 0 -> 1: page 1 comes in over the card
        assertEquals(0.5f, cardRecedeProgress(0.5f, 1, n, cardIndex), 0.0001f)
        // 2 -> 0: page 2 leaves as the card comes back
        assertEquals(0.5f, cardRecedeProgress(2.5f, 2, n, cardIndex), 0.0001f)
    }

    @Test
    fun `a plain to plain swipe is completely static`() {
        val n = types.size
        // Pages 1 and 2 are both plain; neither may move.
        for (position in listOf(1f, 1.25f, 1.5f, 1.75f, 2f)) {
            for (index in listOf(1, 2)) {
                assertEquals(
                    "page $index must not move at $position",
                    0f,
                    cardRecedeProgress(position, index, n, cardIndex),
                    0.0001f,
                )
            }
        }
    }

    @Test
    fun `a settled plain page is never transformed`() {
        val n = types.size
        for (index in 0 until n) {
            assertEquals(0f, cardRecedeProgress(index.toFloat(), index, n, cardIndex), 0.0001f)
        }
    }

    @Test
    fun `no card means no motion at all`() {
        val n = types.size
        // e.g. the media page is disabled -> every page is plain
        for (position in listOf(0f, 0.5f, 1.5f, 2.5f)) {
            for (index in 0 until n) {
                assertEquals(0f, cardRecedeProgress(position, index, n, -1), 0.0001f)
            }
        }
    }

    // ── Endless pager: the position must stay wrapped ─────────────────────────────────────────

    private val loopPageCount =
        if (types.size <= 0) 1 else (Int.MAX_VALUE / 2 / types.size) * types.size
    private val loopStart = (loopPageCount / 2 / types.size) * types.size

    @Test
    fun `wrapped position never leaves the page range`() {
        val n = types.size
        for (offset in listOf(0f, 0.5f, 0.999f)) {
            for (page in listOf(0, 1, 2, loopStart, loopStart + 1, loopStart + 2)) {
                val p = wrapPagePosition(page, offset, n)
                assert(p >= 0f && p < n) { "position $p out of range for page=$page offset=$offset" }
            }
        }
    }

    @Test
    fun `an endless index produces the same transitions as a plain one`() {
        val n = types.size
        for (page in 0 until n) {
            for (offset in listOf(0f, 0.25f, 0.5f, 0.75f)) {
                val plain = page + offset
                val endless = wrapPagePosition(loopStart + page, offset, n)
                assertEquals("page=$page offset=$offset", plain, endless, 0.0001f)
            }
        }
    }

    @Test
    fun `the endless index does not collapse pages onto one position`() {
        val n = types.size
        // At billions a float step is 64.0, so every page used to land on the same value.
        val positions = (0 until n).map { wrapPagePosition(loopStart + it, 0.5f, n) }
        assertEquals(n, positions.distinct().size)
    }

    @Test
    fun `signed distance stays exact while endless`() {
        val n = types.size
        // The index is in the billions but the distance must be a small wrapped value.
        val position = wrapPagePosition(loopStart, 0.5f, n)
        for (page in 0 until n) {
            val d = signedDistance(position, loopStart + page, n)
            assert(d >= -n.toFloat() / 2f && d <= n.toFloat() / 2f) {
                "page $page distance $d out of range"
            }
        }
    }

    @Test
    fun `recede progress matches the plain pager while endless`() {
        val n = types.size
        // This is the regression that killed the card effect: with the raw index, every
        // recede value came out as 0.0 while infinite scrolling was on.
        for (page in 0 until n) {
            for (offset in listOf(0f, 0.25f, 0.5f, 0.75f)) {
                val plain = recedeProgress(page + offset, page, n)
                val endless = recedeProgress(wrapPagePosition(loopStart + page, offset, n), loopStart + page, n)
                assertEquals("page=$page offset=$offset", plain, endless, 0.0001f)
            }
        }
    }

    @Test
    fun `the card effect is actually produced while endless`() {
        val n = types.size
        // Swiping from the card towards the next page: the neighbour must visibly recede.
        val position = wrapPagePosition(loopStart + cardIndex, 0.5f, n)
        val neighbour = (cardIndex + 1).mod(n)
        val p = cardRecedeProgress(position, loopStart + neighbour, n, cardIndex)
        assertEquals(0.5f, p, 0.0001f)
        assert(p > 0f) { "card effect must not be dead while infinite scrolling" }
    }

    @Test
    fun `the card transition still works while endless`() {
        val n = types.size
        // settled on the card, swiping towards the next page
        val position = wrapPagePosition(loopStart + cardIndex, 0.5f, n)
        assertEquals(0.5f, cardRecedeProgress(position, cardIndex + 1, n, cardIndex), 0.0001f)
        assertEquals(0f, cardRecedeProgress(position, cardIndex, n, cardIndex), 0.0001f)
    }

    @Test
    fun `plain to plain stays static while endless`() {
        val n = types.size
        val position = wrapPagePosition(loopStart + 1, 0.5f, n)
        assertEquals(0f, cardRecedeProgress(position, 1, n, cardIndex), 0.0001f)
        assertEquals(0f, cardRecedeProgress(position, 2, n, cardIndex), 0.0001f)
    }

    // ── Blur ───────────────────────────────────────────────────────────────────────────────────

    @Test
    fun `blur follows the page type that is settled`() {
        val n = types.size
        assertEquals(1f, wallpaperBlurFraction(0f, types), 0.0001f)   // card
        assertEquals(0f, wallpaperBlurFraction(1f, types), 0.0001f)   // default
        assertEquals(0f, wallpaperBlurFraction(2f, types), 0.0001f)   // default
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
    fun `card does not move and sits above its neighbours`() {
        assertEquals(0f, PageType.Card.parallaxFraction, 0.0001f)
        assertEquals(0f, PageType.Card.scaleDelta, 0.0001f)
        assertEquals(false, PageType.Card.fades)
        assertEquals(true, PageType.Card.isCard)
        assert(PageType.Card.elevation > 0f) { "card must sit above its neighbours" }
    }

    @Test
    fun `only the card is a card`() {
        assertEquals(false, PageType.Default.isCard)
        assertEquals(false, PageType.Blur.isCard)
    }
}
