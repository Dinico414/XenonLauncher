package com.xenonware.launcher.util

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Opens apps in WMShell bubbles through the privileged shell.
 *
 * The bubbles command moved between releases, and both paths have to be probed because the older
 * one does not fail loudly where it is missing - it just prints nothing:
 *
 * | Android | `cmd statusbar wmshell-passthrough bubbles` | `wm shell bubbles`          |
 * |---------|--------------------------------------------|-----------------------------|
 * | 12      | absent (`wmshell-passthrough` itself gone)  | `Unknown command: shell`    |
 * | 13-16   | silent empty output                         | stub or invalid, no addBubble |
 * | 17+     | silent empty output                         | `addBubble <packageName>` ✅ |
 *
 * Measured on emulators for API 31/35/36/37. Because the `statusbar` path returns empty output
 * rather than an error on every emulator, probing only that path reports bubbles as unsupported even
 * on Android 17 where they work. Physical Pixels expose the `statusbar` path and do work, so both
 * are tried and whichever answers first is used for the actual command.
 */
object AppBubble {

    private const val CACHE_TTL_MS = 10 * 60 * 1000L

    /** Older path, still what physical Pixels expose. */
    private const val STATUS_BAR_COMMAND = "cmd statusbar wmshell-passthrough bubbles"

    /** Android 17+ path, and the only one the emulators implement. */
    private const val WM_SHELL_COMMAND = "wm shell bubbles"

    /**
     * Probes for `addBubble` in the output of each path. `grep -q` keeps this to one privileged
     * process per path.
     *
     * The two paths answer differently, which is easy to get wrong: the `statusbar` one prints its
     * usage (including `addBubble`) when called bare, but `wm shell bubbles` with no sub-command
     * prints **nothing at all** on Android 17 - a silent success - so the `wm shell` path has to be
     * probed through `wm shell help` instead. Measured output sizes with no sub-command:
     * API 35 -> 128 bytes of usage, API 36 -> 36 bytes of error, API 37 -> 0 bytes.
     */
    private val PROBES = listOf(
        STATUS_BAR_COMMAND to "$STATUS_BAR_COMMAND 2>&1 | grep -q addBubble",
        WM_SHELL_COMMAND to "wm shell help 2>&1 | grep -q addBubble",
    )

    /** The command prefix that answered the probe, or null when bubbles are unavailable. */
    @Volatile private var commandPrefix: String? = null
    @Volatile private var probedAt: Long = 0L

    /**
     * Whether this device can create bubbles at all. Requires privileged shell access, so this
     * must not be called on the main thread; the view models call it from IO.
     */
    fun isSupported(): Boolean = resolveCommand() != null

    private fun resolveCommand(): String? {
        if (!PrivilegedShell.isUsable()) return null
        commandPrefix?.let {
            if (System.currentTimeMillis() - probedAt < CACHE_TTL_MS) return it
        }
        val found = PROBES.firstOrNull { (_, probe) ->
            runCatching { PrivilegedShell.run(probe) }.getOrDefault(false)
        }?.first
        commandPrefix = found
        probedAt = System.currentTimeMillis()
        return found
    }

    /** Drops the cached probe, for when privileged access is granted or revoked. */
    fun invalidate() {
        commandPrefix = null
        probedAt = 0L
    }

    fun open(packageName: String): Boolean {
        if (packageName.isBlank()) return false
        val prefix = resolveCommand() ?: return false
        return PrivilegedShell.run("$prefix addBubble ${quote(packageName)}")
    }

    suspend fun openAsync(packageName: String): Boolean {
        if (packageName.isBlank()) return false
        val prefix = withContext(Dispatchers.IO) { resolveCommand() } ?: return false
        return PrivilegedShell.runAsync("$prefix addBubble ${quote(packageName)}")
    }

    private fun quote(value: String): String = "'" + value.replace("'", "'\\''") + "'"
}
