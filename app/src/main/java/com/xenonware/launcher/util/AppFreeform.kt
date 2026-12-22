package com.xenonware.launcher.util

/**
 * Opens apps in a floating, resizable window through the privileged shell.
 *
 * There is no public API to *force* an activity into freeform: `ActivityOptions#setLaunchBounds`
 * is ignored unless the task is already freeform, and `setLaunchWindowMode` is @hide and gated by
 * MANAGE_ACTIVITY_TASKS. The activity manager shell command exposes the needed primitives, so this
 * reuses the same root/Shizuku channel as [AppBubble].
 *
 * Two things are needed, and both are easy to miss:
 *
 * 1. **The freeform developer settings must be on.** Without them the platform silently ignores both
 *    `--windowingMode 5` and `task resize`, so the app just opens full screen. They are written here
 *    because a device may never have had the Developer options toggle flipped.
 * 2. **The task must be resized after launching.** `am start --windowingMode 5` only tags the *task*
 *    as freeform; the window is still laid out full screen. It becomes a real floating window only
 *    after `am task resize`.
 *
 * Version differences, measured on emulators for API 31/35/36/37:
 * - Android 13+ honours `--windowingMode` for the created window, then honours `task resize`.
 * - Android 12 ignores `--windowingMode` for the window layout, but still honours `task resize`, so
 *   the resize is what produces the float there.
 *
 * Either way the sequence is the same: apply the settings, launch into freeform, resolve the
 * resulting task id, then resize it into the target bounds.
 */
object AppFreeform {

    /** `WindowConfiguration.WINDOWING_MODE_FREEFORM`; the shell command takes the raw int. */
    private const val WINDOWING_MODE_FREEFORM = 5

    /**
     * Fraction of the display the floating window occupies. Windows are anchored towards the top
     * end so they do not cover the dock, and they leave a margin so the resize handles stay
     * reachable.
     */
    private const val WIDTH_FRACTION = 0.78f
    private const val HEIGHT_FRACTION = 0.62f

    /**
     * Both flags are required on every version tested. `enable_freeform_support` gates whether the
     * platform will build a freeform task at all, and `force_resizable_activities` makes activities
     * whose manifest omits `resizeableActivity` still accept the resize. Writing them is idempotent,
     * so this is done on each launch rather than once, since a reboot or a user toggling Developer
     * options can turn them back off.
     */
    private val REQUIRED_SETTINGS = listOf(
        "settings put global enable_freeform_support 1",
        "settings put global force_resizable_activities 1",
    )

    /**
     * Launches [packageName] in a floating window. [packageName] may be `pkg` or `pkg/className`.
     * Returns false when the shell could not be driven at all, so the caller can fall back to a
     * normal launch instead of leaving the user with nothing.
     */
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

        // On Android 12 the resize is the only thing that produces the float, and it can be dropped
        // if the task was still starting, so confirm the window actually left full screen.
        return isFloating(taskId)
    }

    /**
     * Reads the display size from `wm size`, which prints both the physical and the override size.
     * The last match wins so an active `wm size` override is respected.
     */
    private suspend fun displayBounds(): IntArray? {
        val output = PrivilegedShell.query("wm size") ?: return null
        return output.lineSequence()
            .mapNotNull { line ->
                val match = SIZE_OVERRIDE.find(line) ?: SIZE_PHYSICAL.find(line)
                match?.let { intArrayOf(it.groupValues[1].toInt(), it.groupValues[2].toInt()) }
            }
            .lastOrNull()
    }

    /**
     * Finds the task the launch just created. `am stack list` marks each task with `taskId=N:` and
     * lists the focused task first on every version checked, so the first task belonging to
     * [pkg] is the one we started.
     */
    private suspend fun resolveLaunchedTask(pkg: String): Int? {
        val output = PrivilegedShell.query("am stack list") ?: return null
        return output.lineSequence()
            .firstOrNull { it.contains("taskId=") && it.contains("$pkg/") }
            ?.let { TASK_ID.find(it)?.groupValues?.get(1)?.toIntOrNull() }
    }

    /**
     * Whether [taskId] is genuinely in freeform, read from the window rather than the task list.
     * `am stack list` reports freeform bounds on Android 12 even when the window is still full
     * screen, so the window configuration is the only trustworthy source.
     */
    private suspend fun isFloating(taskId: Int): Boolean {
        val output = PrivilegedShell.query("dumpsys window windows") ?: return false
        // Only the block for this task matters; the dump lists every window including the launcher.
        val block = output.lineSequence()
            .dropWhile { !it.contains("taskId=$taskId") }
            .take(60)
            .joinToString("\n")
        return block.contains("mWindowingMode=freeform")
    }

    /** Window rectangle in the same `left top right bottom` form `am task resize` expects. */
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
