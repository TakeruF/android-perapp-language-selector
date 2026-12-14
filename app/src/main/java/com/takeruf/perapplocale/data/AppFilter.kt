package com.takeruf.perapplocale.data

import java.util.Locale

/** Only the list groups by language. Keep the original tag for display, writes and backups. */
private fun languageOf(tag: String): String {
    if (tag.isEmpty()) return ""
    val language = Locale.forLanguageTag(tag.replace('_', '-')).toLanguageTag().substringBefore('-')
    return if (language == "und" || language == "x") tag else language
}

sealed interface AppFilter {
    data object ALL : AppFilter
    data object CONFIGURED : AppFilter
    data object UNCONFIGURED : AppFilter
    data class Language(val tag: String) : AppFilter {
        val language = languageOf(tag)
    }

    fun matches(app: AppInfo): Boolean = when (this) {
        ALL -> true
        CONFIGURED -> app.isConfigured
        // An unread locale is not evidence that the app follows the system default.
        UNCONFIGURED -> app.localeKnown && !app.isConfigured
        is Language -> app.isConfigured && languageOf(app.localeTag) == language
    }
}

data class AppFilterCounts(
    val configured: Int,
    val unconfigured: Int,
    val languages: Map<String, Int>,
) {
    fun availableFilter(filter: AppFilter): AppFilter =
        if (filter is AppFilter.Language && filter.language !in languages) AppFilter.ALL else filter
}

/** Count before searching, so typing a query does not remove the selected language tab. */
internal fun List<AppInfo>.filterCounts(): AppFilterCounts = AppFilterCounts(
    configured = count { it.isConfigured },
    unconfigured = count { AppFilter.UNCONFIGURED.matches(it) },
    languages = filter { it.isConfigured }.groupingBy { languageOf(it.localeTag) }.eachCount().toSortedMap(),
)
