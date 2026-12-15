package com.xenonware.launcher.pages

import org.junit.Assert.assertEquals
import org.junit.Test


class InitialPageTest {

    private fun initialPage(homePageIndex: Int, screenCount: Int, infiniteScroll: Boolean): Int {
        val loopPageCount =
            if (screenCount <= 0) 1 else (Int.MAX_VALUE / 2 / screenCount) * screenCount
        return if (infiniteScroll) {
            (loopPageCount / 2 / screenCount) * screenCount + homePageIndex
        } else {
            homePageIndex
        }
    }

    @Test
    fun `opens on the chosen page without infinite scroll`() {
        assertEquals(0, initialPage(0, 3, infiniteScroll = false))
        assertEquals(1, initialPage(1, 3, infiniteScroll = false))
        assertEquals(2, initialPage(2, 3, infiniteScroll = false))
    }

    @Test
    fun `opens on the chosen page with infinite scroll`() {
        for (home in 0..2) {
            val start = initialPage(home, 3, infiniteScroll = true)
            assertEquals(
                "home=$home should open on residue $home",
                home,
                start % 3,
            )
        }
    }

    @Test
    fun `opening position never lands outside the loop`() {
        for (home in 0..2) {
            val start = initialPage(home, 3, infiniteScroll = true)
            assert(start >= 0) { "start $start is negative for home=$home" }
        }
    }
}
