package com.xenonware.launcher.util

object AppFreeform {

    private const val WINDOWING_MODE_FREEFORM = 5
    private const val WIDTH_FRACTION = 0.78f
    private const val HEIGHT_FRACTION = 0.62f
    private val REQUIRED_SETTINGS = listOf(
        "settings put global enable_freeform_support 1",
        "settings put global force_resizable_activities 1",
    )

    suspend fun openAsync(packageName: String): Boolean {
        if (packageName.isBlank()) return false
        if (!PrivilegedShell.isUsable()) return false

        REQUIRED_SETTINGS.forEach { PrivilegedShell.runAsync(it) }

        val display = displayBounds() ?: return false
        val pkg = packageName.substringBefore("/")

        PrivilegedShell.runAsync(
            "am start --windowingMode $WINDOWING_MODE_FREEFORM ${launchArgs(packageName)}"
        )

        val taskId = resolveLaunchedTask(pkg) ?: return false
        val bounds = windowBounds(display)
        PrivilegedShell.runAsync("am task resize $taskId $bounds")
        return isFloating(taskId)
    }
    private suspend fun displayBounds(): IntArray? {
        val output = PrivilegedShell.query("wm size") ?: return null
        return output.lineSequence()
            .mapNotNull { line ->
                val match = SIZE_OVERRIDE.find(line) ?: SIZE_PHYSICAL.find(line)
                match?.let { intArrayOf(it.groupValues[1].toInt(), it.groupValues[2].toInt()) }
            }
            .lastOrNull()
    }
    private suspend fun resolveLaunchedTask(pkg: String): Int? {
        val output = PrivilegedShell.query("am stack list") ?: return null
        return output.lineSequence()
            .firstOrNull { it.contains("taskId=") && it.contains("$pkg/") }
            ?.let { TASK_ID.find(it)?.groupValues?.get(1)?.toIntOrNull() }
    }
    private suspend fun isFloating(taskId: Int): Boolean {
        val output = PrivilegedShell.query("dumpsys window windows") ?: return false
        val block = output.lineSequence()
            .dropWhile { !it.contains("taskId=$taskId") }
            .take(60)
            .joinToString("\n")
        return block.contains("mWindowingMode=freeform")
    }

    private fun windowBounds(display: IntArray): String {
        val screenW = display[0]
        val screenH = display[1]
        val width = (screenW * WIDTH_FRACTION).toInt()
        val height = (screenH * HEIGHT_FRACTION).toInt()
        val left = (screenW - width) / 2
        // Keep clear of the status bar so the window title area stays grabbable.
        val top = (screenH * 0.12f).toInt()
        return "$left $top ${left + width} ${top + height}"
    }

    private fun launchArgs(packageName: String): String {
        val target = if (packageName.contains("/")) {
            "-n ${quote(packageName)}"
        } else {
            "-p ${quote(packageName)}"
        }
        return "-a android.intent.action.MAIN " +
            "-c android.intent.category.LAUNCHER " +
            "-f 0x10000000 " +
            target
    }

    private fun quote(value: String): String = "'" + value.replace("'", "'\\''") + "'"

    private val SIZE_OVERRIDE = Regex("""Override size:\s*(\d+)x(\d+)""")
    private val SIZE_PHYSICAL = Regex("""Physical size:\s*(\d+)x(\d+)""")
    private val TASK_ID = Regex("""taskId=(\d+)""")
}
