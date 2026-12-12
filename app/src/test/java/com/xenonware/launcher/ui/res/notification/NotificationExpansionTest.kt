package com.xenonware.launcher.ui.res.notification

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Unit tests for [canExpandNotification], the rule that decides whether a notification card shows
 * an expander. The regression these guard against is an expander that reveals nothing: a
 * notification with no actions, no clipped text and no picture used to qualify purely because it
 * carried a surrogate icon.
 */
class NotificationExpansionTest {

    @Test
    fun `notification with nothing hidden shows no expander`() {
        assertFalse(
            canExpandNotification(
                hasActions = false,
                titleTruncated = false,
                bodyTruncated = false,
                hasExpandablePicture = false
            )
        )
    }

    @Test
    fun `actions alone justify an expander`() {
        assertTrue(
            canExpandNotification(
                hasActions = true,
                titleTruncated = false,
                bodyTruncated = false,
                hasExpandablePicture = false
            )
        )
    }

    @Test
    fun `clipped title justifies an expander`() {
        assertTrue(
            canExpandNotification(
                hasActions = false,
                titleTruncated = true,
                bodyTruncated = false,
                hasExpandablePicture = false
            )
        )
    }

    @Test
    fun `clipped body justifies an expander`() {
        assertTrue(
            canExpandNotification(
                hasActions = false,
                titleTruncated = false,
                bodyTruncated = true,
                hasExpandablePicture = false
            )
        )
    }

    @Test
    fun `a real picture justifies an expander`() {
        assertTrue(
            canExpandNotification(
                hasActions = false,
                titleTruncated = false,
                bodyTruncated = false,
                hasExpandablePicture = true
            )
        )
    }

    @Test
    fun `every reason combined still expands`() {
        assertTrue(
            canExpandNotification(
                hasActions = true,
                titleTruncated = true,
                bodyTruncated = true,
                hasExpandablePicture = true
            )
        )
    }
}
