package com.xenonware.launcher.util

import com.xenonware.launcher.model.WidgetItem

const val MAX_WIDGET_PAGE_COUNT = 5

fun List<WidgetItem>.widgetPageCount(): Int = (maxOfOrNull { it.page } ?: 0) + 1

fun List<WidgetItem>.compactWidgetPages(): List<WidgetItem> {
    if (isEmpty()) return this

    val occupied = asSequence().map { it.page }.distinct().sorted().toList()
    if (occupied.size == (occupied.last() + 1)) return this

    val renumbered = occupied.withIndex().associate { (index, page) -> page to index }
    return map { it.copy(page = renumbered.getValue(it.page)) }
}
