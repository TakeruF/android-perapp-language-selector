package com.takeruf.perapplocale.data

import android.app.LocaleConfig
import android.app.LocaleManager
import android.content.res.Configuration
import android.view.View
import androidx.test.platform.app.InstrumentationRegistry
import com.takeruf.perapplocale.R
import com.takeruf.perapplocale.ui.SheetRow
import com.takeruf.perapplocale.ui.buildRows
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Locale

class LanguageSupportTest {
    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    private val uiTags = "en zh-CN zh-TW es pt-BR id ja ru hi de fr tr vi ko ar th uk pl it bn fa ms nl ur fil".split(' ')

    private fun localized(tag: String) = context.createConfigurationContext(
        Configuration(context.resources.configuration).apply { setLocale(Locale.forLanguageTag(tag)) },
    )

    @Test fun declaredLanguagesLoadFromTheApkWithTheExpectedDirection() {
        val config = LocaleConfig(context)
        assertEquals(LocaleConfig.STATUS_SUCCESS, config.status)
        val tags = requireNotNull(config.supportedLocales).toLanguageTags().split(',')
        assertEquals(uiTags.toSet(), tags.toSet())
        assertEquals(uiTags.size, tags.size)
        val english = localized("en")
        for (tag in uiTags) {
            val local = localized(tag)
            val rtl = tag in setOf("ar", "fa", "ur")
            assertEquals(tag, if (rtl) View.LAYOUT_DIRECTION_RTL else View.LAYOUT_DIRECTION_LTR,
                local.resources.configuration.layoutDirection)
            for (id in listOf(R.string.app_subtitle, R.string.backup_import_body, R.string.setup_install_body)) {
                if (tag != "en") assertNotEquals(tag, english.getString(id), local.getString(id))
            }
            assertTrue(tag, local.getString(R.string.bulk_change_partial, 2, 3, 1).isNotBlank())
        }
        assertNotEquals(localized("zh-CN").getString(R.string.search_apps), localized("zh-TW").getString(R.string.search_apps))
    }

    @Test fun setupReferencesAndBadgesUseTheSameDigits() {
        for (tag in uiTags) {
            val local = localized(tag)
            fun step(number: Int) = local.getString(R.string.step_number, number)
            fun checkSteps(id: Int, vararg numbers: Int) {
                val message = local.getString(id, *numbers.toTypedArray())
                assertEquals("$tag: $message", numbers.joinToString("") { step(it) }, message.filter { it.isDigit() })
            }
            checkSteps(R.string.shizuku_not_installed_short_body, 1)
            checkSteps(R.string.shizuku_installed_not_running_body, 2, 3)
            checkSteps(R.string.setup_reboot_body, 2, 3)
            checkSteps(R.string.waiting_for_permission_body, 4)
        }
    }

    @Test fun singleSelectionAndPartialResultsAvoidPluralCountsAfterOne() {
        val pluralAfterOne = Regex("""\b1\s+(?:apps|applis|ایپس)\b""", RegexOption.IGNORE_CASE)
        for (tag in listOf("en", "de", "es", "fr", "nl", "pt-BR", "ur")) {
            val local = localized(tag)
            val messages = listOf(
                local.getString(R.string.selected_apps_count, 1),
                local.getString(R.string.bulk_sheet_title, 1),
                local.getString(R.string.bulk_confirmation_title, 1),
                local.getString(R.string.bulk_confirmation_body, "Japanese", 1),
                local.getString(R.string.bulk_change_complete, 1),
                local.getString(R.string.bulk_change_failed, 1),
                local.getString(R.string.bulk_change_partial, 1, 2, 1),
                local.getString(R.string.reset_all_complete, 1),
                local.getString(R.string.reset_all_partial, 1, 1),
            )
            for (message in messages) {
                assertTrue("$tag: $message", !pluralAfterOne.containsMatchIn(message))
            }
        }
    }

    @Test fun catalogAndPickerRetainRegionsOutsideTheUiLanguageList() {
        val catalog = LocaleCatalog.entries(context)
        val system = context.getSystemService(LocaleManager::class.java).systemLocales
        assertEquals(system[0].toLanguageTag(), catalog.first { !it.isSystemDefault }.tag)
        val label = localized("ar").getString(R.string.system_default)
        for (support in listOf(SupportedLocales.NotDeclared, SupportedLocales.Declared(uiTags))) {
            fun results(query: String) = buildRows(catalog, query, "", support, label)
                .filterIsInstance<SheetRow.Item>().map { it.entry.tag }
            val tags = results("")
            assertEquals(tags.size, tags.distinct().size)
            for (tag in listOf("en-GB", "en-US", "pt-PT", "pt-BR", "zh-CN", "zh-TW", "zh-HK", "es-MX", "sw-KE")) {
                assertTrue(tag, tag in tags)
                assertTrue(tag, tag in results(tag))
            }
            assertTrue("" in results(label))
        }
    }

    @Test fun pickerSegmentsRestartAtEachHeaderAndRecomputeAfterSearch() {
        val catalog = LocaleCatalog.entries(context)
        val support = SupportedLocales.Declared(listOf("fr-FR", "fr-CA", "zh-TW"))
        for (query in listOf("", "fr", "fr-CA", "zh-TW")) {
            val rows = buildRows(catalog, query, "", support, "System default")
            val headers = rows.indices.filter { rows[it] is SheetRow.Header }
            assertTrue(headers.isNotEmpty())
            for ((header, end) in (headers + rows.size).zipWithNext()) {
                val group = rows.subList(header + 1, end)
                assertTrue(group.isNotEmpty())
                group.forEachIndexed { index, item ->
                    assertEquals(index, (item as SheetRow.Item).index)
                    assertEquals(group.size, item.count)
                }
            }
        }
    }

    @Test fun androidLanguageAliasesUseTheSameTab() {
        val app = AppInfo("example.test", 0, 0, false, "Test", false, "id-ID")
        assertEquals(mapOf("id" to 2), listOf(app, app.copy(localeTag = "in")).filterCounts().languages)
    }
}
