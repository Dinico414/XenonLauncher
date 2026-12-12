package com.xenonware.launcher.ui.layouts.main

import com.xenonware.launcher.model.SearchResult

sealed interface SearchSubmitAction {

    data class Open(val result: SearchResult) : SearchSubmitAction

    data class OpenUrl(val url: String) : SearchSubmitAction

    data class WebSearch(val query: String) : SearchSubmitAction

    data object None : SearchSubmitAction
}

private val UrlSchemeRegex = Regex("^[a-zA-Z][a-zA-Z0-9+.\\-]*://\\S+$")

private val BareSchemeRegex = Regex("^[a-zA-Z][a-zA-Z0-9+.\\-]*://")

private val BareHostRegex = Regex(
    "^(?:[a-zA-Z0-9](?:[a-zA-Z0-9-]*[a-zA-Z0-9])?\\.)+" + // one or more host labels
            "(?:[a-zA-Z]{2,}|xn--[a-zA-Z0-9-]+)" +        // the TLD
            "(?::\\d{1,5})?" +                            // optional port
            "(?:[/?#]\\S*)?$"                              // optional path / query / fragment
)

private val Ipv4Regex = Regex(
    "^(?:(?:25[0-5]|2[0-4]\\d|1\\d\\d|[1-9]?\\d)\\.){3}" +
            "(?:25[0-5]|2[0-4]\\d|1\\d\\d|[1-9]?\\d)" +
            "(?::\\d{1,5})?(?:[/?#]\\S*)?$"
)

fun looksLikeUrl(query: String): Boolean {
    val trimmed = query.trim()
    return !(trimmed.isEmpty() || trimmed.any { it.isWhitespace() }) && (UrlSchemeRegex.matches(trimmed) ||
            BareHostRegex.matches(trimmed) ||
            Ipv4Regex.matches(trimmed))
}

fun withDefaultScheme(url: String): String =
    if (BareSchemeRegex.containsMatchIn(url)) url else "https://$url"

fun resolveSearchSubmit(
    query: String,
    category: SearchType,
    results: List<SearchResult>,
): SearchSubmitAction {
    val trimmed = query.trim()
    if (trimmed.isEmpty()) return SearchSubmitAction.None

    if (category == SearchType.Web) {
        return if (looksLikeUrl(trimmed)) SearchSubmitAction.OpenUrl(trimmed)
        else SearchSubmitAction.WebSearch(trimmed)
    }

    if (results.isEmpty()) return SearchSubmitAction.WebSearch(trimmed)

    if (category == SearchType.Apps && results.size > 1) return SearchSubmitAction.None

    return SearchSubmitAction.Open(results.first())
}
