package com.xenonware.launcher.pages

import androidx.compose.runtime.Immutable

@Immutable
data class PageRegistry(
    val pages: List<HomePage>,
    val homePageId: String? = null,
) {
    val count: Int get() = pages.size

    val homeIndex: Int get() {
        val stored = homePageId?.let { id -> pages.indexOfFirst { it.id == id } } ?: -1
        if (stored >= 0) return stored
        return pages.homeIndex()
    }

    companion object {

        fun build(prefs: PagePreferences): PageRegistry {
            val byId = HashMap<String, HomePage>()
            BuiltInPages.forEach { byId[it.id] = it }

            val storedOrder = prefs.pageOrder
            val disabled = prefs.disabledPageIds.toSet()
            val ordered = mutableListOf<HomePage>()

            storedOrder.forEach { id ->
                val page = byId[id] ?: return@forEach
                if (id in disabled) return@forEach
                if (ordered.none { it.id == id }) ordered += page
            }

            BuiltInPages.forEach { page ->
                if (page.id !in disabled && ordered.none { it.id == page.id }) ordered += page
            }

            val safe = ordered.ifEmpty { BuiltInPages }

            return PageRegistry(pages = safe, homePageId = prefs.homePageId)
        }
    }
}

fun PageRegistry.disabledIds(): List<String> =
    BuiltInPages.map { it.id }.filter { id -> pages.none { it.id == id } }


fun PageRegistry.dialogOrder(): List<String> = pages.map { it.id } + disabledIds()

