package com.xenonware.launcher.util

import android.os.Build
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object AppBubble {

    private const val CACHE_TTL_MS = 10 * 60 * 1000L

    private const val STATUS_BAR_COMMAND = "cmd statusbar wmshell-passthrough bubbles"

    private const val WM_SHELL_COMMAND = "wm shell bubbles"

    private val PROBES = listOf(
        STATUS_BAR_COMMAND to "cmd statusbar wmshell-passthrough help 2>&1 | grep -q addBubble",
        WM_SHELL_COMMAND to "wm shell help 2>&1 | grep -q addBubble",
    )

    val isPlatformSupported: Boolean
        get() = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU

    @Volatile private var commandPrefix: String? = null
    @Volatile private var probedAt: Long = 0L

    fun isSupported(): Boolean = isPlatformSupported && resolveCommand() != null

    fun isDeviceSupported(privilegedUsable: Boolean): Boolean =
        isPlatformSupported && (!privilegedUsable || isSupported())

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
