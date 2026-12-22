package com.xenonware.launcher.model

import android.content.pm.ShortcutInfo
import android.graphics.drawable.Drawable

data class AppInfo(
    val name: String,
    val packageName: String,
    val icon: Drawable? = null,
    val label: String = name,
    val isCustomized: Boolean = false,
    val color: Int? = null,
    val className: String = "",
    val shortcutInfo: ShortcutInfo? = null,
)

val AppInfo.isPinnedShortcut: Boolean
    get() = shortcutInfo != null

val AppInfo.key: String
    get() = when {
        shortcutInfo != null -> "$packageName/${ShortcutKeys.PREFIX}${shortcutInfo.id}"
        className.isNotEmpty() -> "$packageName/$className"
        else -> packageName
    }

object ShortcutKeys {
    const val PREFIX = "@shortcut/"
}

data class WidgetItem(
    val id: Int,
    val page: Int,
    val x: Int,
    val y: Int,
    val width: Int,
    val height: Int,
    val type: String = "widget",
    val shortcutIntent: String? = null,
    val shortcutLabel: String? = null,
    val shortcutIconRes: String? = null
)
