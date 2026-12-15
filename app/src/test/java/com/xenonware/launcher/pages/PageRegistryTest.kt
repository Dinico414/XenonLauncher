package com.xenonware.launcher.pages

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

private class FakePagePreferences(
    override var pageOrder: List<String> = emptyList(),
    override var disabledPageIds: Set<String> = emptySet(),
    override var homePageId: String? = null,
) : PagePreferences

class PageRegistryTest {

    // ── Ordering ──────────────────────────────────────────────────────────────────────────────

    @Test
    fun `default order is used when nothing is stored`() {
        val registry = PageRegistry.build(FakePagePreferences())
        assertEquals(listOf("media", "notifications", "widgets"), registry.pages.map { it.id })
    }

    @Test
    fun `stored order wins`() {
        val registry = PageRegistry.build(
            FakePagePreferences(pageOrder = listOf("widgets", "media", "notifications"))
        )
        assertEquals(listOf("widgets", "media", "notifications"), registry.pages.map { it.id })
    }

    @Test
    fun `pages missing from the stored order are appended`() {
        val registry = PageRegistry.build(FakePagePreferences(pageOrder = listOf("widgets")))
        assertEquals("widgets", registry.pages.first().id)
        assertEquals(3, registry.count)
    }

    @Test
    fun `disabled pages are dropped from the pager`() {
        val registry = PageRegistry.build(
            FakePagePreferences(disabledPageIds = setOf("media"))
        )
        assertEquals(listOf("notifications", "widgets"), registry.pages.map { it.id })
    }

    @Test
    fun `the pager always keeps at least one page`() {
        val registry = PageRegistry.build(
            FakePagePreferences(disabledPageIds = setOf("media", "notifications", "widgets"))
        )
        assertTrue(registry.count >= 1)
    }

    @Test
    fun `moving a page persists the new order`() {
        val prefs = FakePagePreferences(pageOrder = listOf("media", "notifications", "widgets"))
        val registry = PageRegistry.build(prefs)

        prefs.movePage(0, 2, registry)

        assertEquals(listOf("notifications", "widgets", "media"), prefs.pageOrder)
    }

    @Test
    fun `moving out of range is ignored`() {
        val prefs = FakePagePreferences(pageOrder = listOf("media", "notifications", "widgets"))
        val registry = PageRegistry.build(prefs)

        prefs.movePage(0, 9, registry)

        assertEquals(listOf("media", "notifications", "widgets"), prefs.pageOrder)
    }

    // ── Home page choice ──────────────────────────────────────────────────────────────────────

    @Test
    fun `home falls back to the built-in default when unset`() {
        val registry = PageRegistry.build(FakePagePreferences())
        assertEquals("notifications", registry.pages[registry.homeIndex].id)
    }

    @Test
    fun `home follows the stored id`() {
        val registry = PageRegistry.build(FakePagePreferences(homePageId = "widgets"))
        assertEquals("widgets", registry.pages[registry.homeIndex].id)
        assertTrue(registry.isHomePage(HomePage.Widgets))
        assertFalse(registry.isHomePage(HomePage.Notifications))
    }

    @Test
    fun `reordering keeps home on the same page`() {
        val prefs = FakePagePreferences(
            pageOrder = listOf("media", "notifications", "widgets"),
            homePageId = "widgets",
        )
        val before = PageRegistry.build(prefs)
        assertEquals(2, before.homeIndex)

        prefs.movePage(2, 0, before)
        val after = PageRegistry.build(prefs)

        assertEquals("widgets", after.pages[after.homeIndex].id)
        assertEquals(0, after.homeIndex)
    }

    @Test
    fun `home falls back when the chosen page is disabled`() {
        val registry = PageRegistry.build(
            FakePagePreferences(homePageId = "widgets", disabledPageIds = setOf("widgets"))
        )
        assertTrue(registry.homeIndex in registry.pages.indices)
        assertFalse(registry.isHomePage(HomePage.Widgets))
    }

    @Test
    fun `home falls back when the stored id does not resolve`() {
        val registry = PageRegistry.build(FakePagePreferences(homePageId = "uninstalled.plugin/page"))
        assertTrue(registry.homeIndex in registry.pages.indices)
        assertEquals("notifications", registry.pages[registry.homeIndex].id)
    }

    @Test
    fun `setting home page persists the id`() {
        val prefs = FakePagePreferences()

        assertTrue(prefs.homePageId == null)
        prefs.setHomePage(HomePage.Media)
        assertEquals("media", prefs.homePageId)

        val rebuilt = PageRegistry.build(prefs)
        assertEquals("media", rebuilt.pages[rebuilt.homeIndex].id)
        assertEquals(0, rebuilt.homeIndex)
    }

    // ── The dialog shows disabled pages too ──────────────────────────────────────────────────

    @Test
    fun `a disabled page still appears in the dialog order`() {
        val registry = PageRegistry.build(
            FakePagePreferences(disabledPageIds = setOf("media"))
        )

        assertEquals(listOf("notifications", "widgets", "media"), registry.dialogOrder())
    }

    @Test
    fun `disabled pages are listed after the enabled ones`() {
        val registry = PageRegistry.build(
            FakePagePreferences(disabledPageIds = setOf("notifications", "widgets"))
        )

        assertEquals(listOf("media", "notifications", "widgets"), registry.dialogOrder())
    }

    @Test
    fun `dialog order contains every page exactly once`() {
        val registry = PageRegistry.build(
            FakePagePreferences(disabledPageIds = setOf("widgets"))
        )

        val order = registry.dialogOrder()
        assertEquals(order.size, order.distinct().size)
        assertEquals(BuiltInPages.map { it.id }.toSet(), order.toSet())
    }

    @Test
    fun `saving the dialog order preserves which pages are disabled`() {
        val registry = PageRegistry.build(
            FakePagePreferences(disabledPageIds = setOf("media"))
        )
        val order = registry.dialogOrder()
        val enabled = order.filter { it !in registry.disabledIds() }.toSet()

        val disabledAfterSave = order.filter { it !in enabled }.toSet()

        assertEquals(setOf("media"), disabledAfterSave)
        assertEquals(listOf("notifications", "widgets"), PageRegistry.build(
            FakePagePreferences(pageOrder = order, disabledPageIds = disabledAfterSave)
        ).pages.map { it.id })
    }

    // ── The landing page cannot be disabled ───────────────────────────────────────────────────

    @Test
    fun `the landing page cannot be switched off`() {
        val prefs = FakePagePreferences(homePageId = "media")
        val registry = PageRegistry.build(prefs)

        prefs.setPageEnabled(HomePage.Media, enabled = false, registry = registry)

        assertFalse("media" in prefs.disabledPageIds)
        val after = PageRegistry.build(prefs)
        assertEquals("media", after.pages[after.homeIndex].id)
    }

    @Test
    fun `any other page can still be switched off`() {
        val prefs = FakePagePreferences(homePageId = "media")
        val registry = PageRegistry.build(prefs)

        prefs.setPageEnabled(HomePage.Widgets, enabled = false, registry = registry)

        assertTrue("widgets" in prefs.disabledPageIds)
        assertEquals(2, PageRegistry.build(prefs).count)
    }

    @Test
    fun `choosing a page as landing page re-enables it`() {
        val prefs = FakePagePreferences(
            pageOrder = listOf("media", "notifications", "widgets"),
            disabledPageIds = setOf("widgets"),
        )

        prefs.setHomePage(HomePage.Widgets)

        assertFalse("widgets" in prefs.disabledPageIds)
        val registry = PageRegistry.build(prefs)
        assertTrue(registry.isHomePage(HomePage.Widgets))
    }

    @Test
    fun `home survives being moved to the last position`() {
        val prefs = FakePagePreferences(homePageId = "media")
        val registry = PageRegistry.build(prefs)
        assertEquals(0, registry.homeIndex)

        prefs.movePage(0, 2, registry)
        val after = PageRegistry.build(prefs)

        assertEquals(2, after.homeIndex)
        assertTrue(after.isHomePage(HomePage.Media))
    }
}
