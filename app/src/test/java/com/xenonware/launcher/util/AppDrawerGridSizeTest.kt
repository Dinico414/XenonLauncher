package com.xenonware.launcher.util

import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Unit tests for the app drawer column presets, covering the phone and tablet mappings and the
 * fallback used when a persisted value is unknown.
 */
class AppDrawerGridSizeTest {

    @Test
    fun `phone resolves to 3 4 5 columns`() {
        assertEquals(3, AppDrawerGridSize.LESS.portraitColumns(isTablet = false))
        assertEquals(4, AppDrawerGridSize.DEFAULT.portraitColumns(isTablet = false))
        assertEquals(5, AppDrawerGridSize.MORE.portraitColumns(isTablet = false))
    }

    @Test
    fun `tablet resolves to 4 6 8 columns`() {
        assertEquals(4, AppDrawerGridSize.LESS.portraitColumns(isTablet = true))
        assertEquals(6, AppDrawerGridSize.DEFAULT.portraitColumns(isTablet = true))
        assertEquals(8, AppDrawerGridSize.MORE.portraitColumns(isTablet = true))
    }

    @Test
    fun `column counts increase with every preset`() {
        AppDrawerGridSize.entries.zipWithNext { lower, higher ->
            assert(lower.phoneColumns < higher.phoneColumns) { "phone columns must increase" }
            assert(lower.tabletColumns < higher.tabletColumns) { "tablet columns must increase" }
        }
    }

    @Test
    fun `fromId round-trips every preset`() {
        AppDrawerGridSize.entries.forEach { size ->
            assertEquals(size, AppDrawerGridSize.fromId(size.id))
        }
    }

    @Test
    fun `fromId falls back to default for unknown values`() {
        assertEquals(AppDrawerGridSize.DEFAULT, AppDrawerGridSize.fromId(-1))
        assertEquals(AppDrawerGridSize.DEFAULT, AppDrawerGridSize.fromId(99))
    }
}
