package com.xenonware.launcher.pages

import androidx.compose.runtime.Immutable

@Immutable
sealed interface HomePage {

    val id: String
    val label: String

    val isDefaultHome: Boolean get() = false

    val dockBehavior: DockBehavior get() = DockBehavior.RespectScroll

    val type: PageType get() = PageType.Default
    data object Media : HomePage {
        override val id: String = "media"
        override val label: String = "Media"
        override val dockBehavior: DockBehavior = DockBehavior.AutoHide
        override val type: PageType = PageType.Card
    }
    data object Notifications : HomePage {
        override val id: String = "notifications"
        override val label: String = "Notifications"
        override val isDefaultHome: Boolean = true
        override val dockBehavior: DockBehavior = DockBehavior.Always
    }

    data object Widgets : HomePage {
        override val id: String = "widgets"
        override val label: String = "Widgets"
        override val dockBehavior: DockBehavior = DockBehavior.AutoHide
    }
}

/** Index of the single card page, or -1 when no page is a card. */
fun List<HomePage>.cardIndex(): Int = indexOfFirst { it.type.isCard }

enum class DockBehavior {
    Always,
    AutoHide,
    RespectScroll,
}

val BuiltInPages: List<HomePage> = listOf(
    HomePage.Media,
    HomePage.Notifications,
    HomePage.Widgets,
)

fun List<HomePage>.homeIndex(): Int {
    val explicit = indexOfFirst { it.isDefaultHome }
    if (explicit >= 0) return explicit
    return (size / 2).coerceIn(0, (size - 1).coerceAtLeast(0))
}

fun List<HomePage>.indexOfPage(id: String): Int = indexOfFirst { it.id == id }
