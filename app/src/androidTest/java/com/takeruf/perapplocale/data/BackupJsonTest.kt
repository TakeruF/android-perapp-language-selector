package com.takeruf.perapplocale.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Exercise the platform JsonReader and Android's language-tag normalisation. */
class BackupJsonTest {
    private val entry = """{"package":"com.example.app","clone":false,"locales":"ja"}"""
    private val file = """{"version":1,"apps":[$entry]}"""

    @Test fun roundTripKeepsProfilesAndLanguageOrder() {
        val entries = mapOf(
            BackupTarget("com.example.app", false) to "zh-Hant-TW,ja,en-US",
            BackupTarget("com.example.app", true) to "es-419",
        )
        assertEquals(entries, BackupJson.read(BackupJson.encode(entries).byteInputStream()))
        assertEquals(mapOf(BackupTarget("com.example.app", false) to "ja"), BackupJson.decode(file))
    }

    @Test fun rejectsMalformedOrAmbiguousDocuments() {
        for (bad in listOf(
            file.dropLast(1), file + "[]", file.replace("1", "2"),
            file.replace("1", "\"1\""), file.replace("1", "1,\"version\":1"),
            file.replace(entry, "$entry,$entry"), file.replace("false", "0"),
            file.replace("false", "false,\"userId\":999"), file.replace("com.", "s42:com."),
            file.replace("ja", "en_US"), file.replace("ja", ""),
        )) {
            assertTrue(bad, runCatching { BackupJson.decode(bad) }.isFailure)
        }
    }

    @Test fun rejectsExcessiveInputBeforeParsing() {
        val bytes = (file + " ".repeat(2 * 1024 * 1024)).byteInputStream()
        assertTrue(runCatching { BackupJson.read(bytes) }.isFailure)
    }
}
