package com.takeruf.perapplocale.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AppFilterTest {
    private fun app(tag: String = "", known: Boolean = true, userId: Int = 0) =
        AppInfo("example.app", userId, userId.toLong(), userId != 0, "Example", false, tag, known)

    @Test fun unconfiguredRequiresAConfirmedSystemDefault() {
        assertTrue(AppFilter.UNCONFIGURED.matches(app()))
        assertFalse(AppFilter.UNCONFIGURED.matches(app(known = false)))
        assertFalse(AppFilter.UNCONFIGURED.matches(app("ja-JP")))
        assertTrue(AppFilter.CONFIGURED.matches(app("ja-JP", known = false)))
    }

    @Test fun languageTabsIncludeOnlyAppliedLocalesAndCountProfilesSeparately() {
        val counts = listOf(app("ja-JP"), app("ja-JP", userId = 999), app("en-US"), app(), app(known = false))
            .filterCounts()
        assertEquals(3, counts.configured)
        assertEquals(1, counts.unconfigured)
        assertEquals(mapOf("ja" to 2, "en" to 1), counts.languages)
        assertFalse("fr" in counts.languages)
    }

    @Test fun regionalLocalesShareATabWithoutChangingAssignments() {
        val apps = listOf(app("en-US"), app("en-GB"), app("en"), app("pt-BR"), app("pt-PT"))
        val english = AppFilter.Language("en")
        assertEquals(mapOf("en" to 3, "pt" to 2), apps.filterCounts().languages)
        assertEquals(listOf("en-US", "en-GB", "en"), apps.filter(english::matches).map { it.localeTag })
        assertEquals(english, apps.drop(1).filterCounts().availableFilter(english))
        assertFalse(english.matches(app()))
        assertFalse(english.matches(app("eng")))
    }

    @Test fun scriptsAndExtensionsAreIgnoredOnlyWhenFiltering() {
        val apps = listOf(app("zh-CN"), app("zh-Hant-TW"), app("zh-Hans-SG"), app("ZH_hk"), app("de-DE-u-co-phonebk"))
        assertEquals(mapOf("zh" to 4, "de" to 1), apps.filterCounts().languages)
        assertEquals(4, apps.count(AppFilter.Language("zh")::matches))
        assertEquals("zh-Hant-TW", apps[1].localeTag)
    }

    @Test fun changingRegionKeepsSelectedTabUntilLastLanguageIsRemoved() {
        val selected = AppFilter.Language("pt")
        val changed = listOf(app("pt-BR")).withLocaleFor(app().target, "pt-PT")
        assertEquals(selected, changed.filterCounts().availableFilter(selected))
        assertTrue(selected.matches(changed.single()))
        assertEquals(AppFilter.ALL, listOf(app("es")).filterCounts().availableFilter(selected))
    }

    @Test fun androidIndonesianAliasIsOneLanguage() {
        assertEquals(mapOf("id" to 2), listOf(app("id-ID"), app("in")).filterCounts().languages)
    }

    @Test fun removingLastAssignmentRemovesTabAndReturnsToAll() {
        val original = listOf(app("ja-JP"), app("en-US", userId = 999))
        val selected = AppFilter.Language("ja")
        assertEquals(selected, original.filterCounts().availableFilter(selected))
        val updated = original.withLocaleFor(original[0].target, "")
        assertEquals(mapOf("en" to 1), updated.filterCounts().languages)
        assertEquals(AppFilter.ALL, updated.filterCounts().availableFilter(selected))
        assertEquals(AppFilter.UNCONFIGURED, updated.filterCounts().availableFilter(AppFilter.UNCONFIGURED))
    }
}
