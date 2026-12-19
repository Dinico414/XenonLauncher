package com.xenonware.launcher.util

object AppBubble {

    fun isSupported(): Boolean = PrivilegedShell.isUsable()

    fun open(packageName: String): Boolean {
        if (packageName.isBlank()) return false
        val command = "cmd statusbar wmshell-passthrough bubbles addBubble ${quote(packageName)}"
        return PrivilegedShell.run(command)
    }

    suspend fun openAsync(packageName: String): Boolean =
        PrivilegedShell.runAsync("cmd statusbar wmshell-passthrough bubbles addBubble ${quote(packageName)}")

    private fun quote(value: String): String = "'" + value.replace("'", "'\\''") + "'"
}
