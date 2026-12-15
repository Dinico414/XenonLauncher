package com.xenonware.launcher.util

import org.junit.Assert.assertEquals
import org.junit.Test

class DefaultDockAppsTest {

    @Test
    fun `defaults keep phone sms browser camera order`() {
        assertEquals(
            listOf("dialer", "sms", "browser", "camera"),
            orderedDefaultDockPackages("dialer", "sms", "browser", "camera")
        )
    }

    @Test
    fun `a role without a default is skipped, not substituted`() {
        assertEquals(
            listOf("dialer", "sms", "camera"),
            orderedDefaultDockPackages("dialer", "sms", null, "camera")
        )
    }

    @Test
    fun `an empty resolution yields an empty dock`() {
        assertEquals(emptyList<String>(), orderedDefaultDockPackages(null, null, null, null))
    }

    @Test
    fun `one app filling two roles keeps only its first slot`() {
        assertEquals(
            listOf("googledialer", "browser"),
            orderedDefaultDockPackages("googledialer", "googledialer", "browser", null)
        )
    }

    @Test
    fun `blank package names are dropped`() {
        assertEquals(
            listOf("dialer", "camera"),
            orderedDefaultDockPackages("dialer", "", "   ", "camera")
        )
    }

    @Test
    fun `surrounding whitespace is trimmed`() {
        assertEquals(listOf("dialer"), orderedDefaultDockPackages(" dialer ", null, null, null))
    }

    @Test
    fun `the dock never exceeds the number of default roles`() {
        val extra = (1..8).map { "app$it" }.toTypedArray()
        assertEquals(DefaultDockRole.entries.size, orderedDefaultDockPackages(*extra).size)
    }
}
