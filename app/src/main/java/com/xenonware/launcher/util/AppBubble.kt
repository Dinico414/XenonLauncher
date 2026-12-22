package com.xenonware.launcher.util

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.concurrent.TimeUnit

object AppBubble {

    private const val CACHE_TTL_MS = 10 * 60 * 1000L

    private const val STATUS_BAR_COMMAND = "cmd statusbar wmshell-passthrough bubbles"

    private const val WM_SHELL_COMMAND = "wm shell bubbles"

    private val PROBES = listOf(
        STATUS_BAR_COMMAND to "$STATUS_BAR_COMMAND 2>&1 | grep -q addBubble",
        WM_SHELL_COMMAND to "wm shell help 2>&1 | grep -q addBubble",
    )

    @Volatile private var commandPrefix: String? = null
    @Volatile private var probedAt: Long = 0L

    @Volatile private var surfaceExists: Boolean? = null
    @Volatile private var surfaceProbedAt: Long = 0L

    fun isSupported(): Boolean = resolveCommand() != null

    fun isSurfaceAvailable(): Boolean = localCommandExists() ?: true

    private fun localCommandExists(): Boolean? {
        if (surfaceProbedAt > 0L && System.currentTimeMillis() - surfaceProbedAt < CACHE_TTL_MS) {
            return surfaceExists
        }

        val result = runCatching {
            val script = $$"out=$($$STATUS_BAR_COMMAND 2>&1); rc=$?; echo \"rc=$rc\"; echo \"$out\""
            val process = Runtime.getRuntime().exec(arrayOf("sh", "-c", script))
            val finished = process.waitFor(5, TimeUnit.SECONDS)
            val output = if (finished) {
                process.inputStream.bufferedReader().readText()
            } else {
                ""
            }
            process.destroy()
            if (!finished) return@runCatching null

            val rc = Regex("rc=(\\d+)").find(output)?.groupValues?.getOrNull(1)?.toIntOrNull()
            when (rc) {
                0 if output.contains("addBubble") -> true
                0 -> false
                else -> null
            }
        }.getOrNull()

        surfaceExists = result
        surfaceProbedAt = System.currentTimeMillis()
        return result
    }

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
        surfaceExists = null
        surfaceProbedAt = 0L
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
