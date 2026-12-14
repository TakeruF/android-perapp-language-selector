package com.takeruf.perapplocale.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LocaleBackupTest {
    private val owner = AppInfo("com.example.app", 0, 0, false, "Test", false)
    private val clone = owner.copy(userId = 999, userSerialNumber = 23, isClone = true)
    private val system = owner.copy(packageName = "com.example.system", isSystemApp = true)
    private val entries = mapOf(owner.backupTarget to "ja", clone.backupTarget to "zh-Hant-TW,en-US")

    @Test fun recordedSnapshotKeepsProfilesWithoutAnInstalledAppScan() {
        val records = mapOf("s41:com.example.app" to "ja", "s73:com.example.app" to "zh-Hant-TW,en-US")
        assertEquals(Snapshot(entries, 0), recordedSnapshot(records, 41))
    }

    @Test fun offlineExportExcludesInvalidAndAmbiguousRecords() {
        val records = mapOf(
            owner.assignmentKey to "ja", clone.assignmentKey to "fr",
            "s45:com.example.app" to "es", "s0:bad/name" to "en", system.assignmentKey to "en_US",
        )
        assertEquals(Snapshot(mapOf(owner.backupTarget to "ja"), 4), recordedSnapshot(records, 0))
    }

    @Test fun offlineImportHoldsEverythingUntilReviewedAgain() {
        val offline = planRestore(entries, emptyList())
        assertEquals(entries.size, offline.waiting)
        assertTrue(offline.applyTo(listOf(owner, clone), "") { _, _ ->
            throw AssertionError("Reconnection must not automatically apply queued entries")
        }.applied.isEmpty())
        val connected = planRestore(entries, listOf(owner, clone))
        val restored = connected.applyTo(listOf(owner, clone), "") { _, _ -> true }
        assertEquals(entries, recordedSnapshot(restored.applied, 0).entries)
    }

    @Test fun snapshotUsesLiveOverridesAndCountsReadFailures() {
        val result = snapshot(listOf(owner.copy(localeTag = "de"), system, clone)) {
            when {
                it.isClone -> error("not accessible")
                it.isSystemApp -> "fr-FR,en"
                else -> ""
            }
        }
        assertEquals(mapOf(system.backupTarget to "fr-FR,en"), result.entries)
        assertEquals(1, result.skipped)
    }

    @Test fun missingCloneIsNeverAppliedToOwnerAndCanBeRetriedOnAnotherProfile() {
        val first = planRestore(entries, listOf(owner))
        assertEquals(1, first.waiting)
        val newClone = clone.copy(userId = 31, userSerialNumber = 74)
        val installed = listOf(owner, newClone)
        assertEquals(mapOf(owner.assignmentKey to "ja"), first.applyTo(installed, "") { _, _ -> true }.applied)
        val retry = planRestore(entries - owner.backupTarget, installed)
        assertEquals(0, retry.waiting)
        val result = retry.applyTo(installed, "") { app, tags ->
            assertEquals(newClone, app)
            assertEquals("zh-Hant-TW,en-US", tags)
            true
        }
        assertEquals(mapOf("s74:com.example.app" to "zh-Hant-TW,en-US"), result.applied)
    }

    @Test fun ambiguousClonesAreNeverGuessed() {
        val apps = listOf(owner, clone, clone.copy(userId = 27, userSerialNumber = 38))
        assertEquals(2, snapshot(apps) { "ko" }.skipped)
        assertEquals(mapOf(owner.backupTarget to owner), planRestore(entries, apps).installed)
    }

    @Test fun disappearingOrReplacedProfileStaysPending() {
        val plan = planRestore(entries, listOf(owner, clone))
        val result = plan.applyTo(listOf(clone.copy(userSerialNumber = 45)), "") { _, _ ->
            throw AssertionError("Installation changed")
        }
        assertTrue(result.applied.isEmpty())
    }

    @Test fun selfLastAndOnlyVerifiedChangesRecorded() {
        val apps = listOf(owner, clone, system)
        val plan = planRestore(entries + (system.backupTarget to "de"), apps)
        val attempted = mutableListOf<AppInfo>()
        val result = plan.applyTo(apps, owner.packageName) { app, _ ->
            attempted += app
            if (app.isClone) error("write failed")
            !app.isSystemApp
        }
        assertEquals(listOf(clone, system, owner), attempted)
        assertEquals(mapOf(owner.assignmentKey to "ja"), result.applied)
        assertEquals(2, result.failed)
    }

    @Test fun rejectsInvalidOrDuplicateTagsInsteadOfResettingLanguage() {
        for (tags in listOf("", "ja,", "en_US", "ja,JA", "en-!", "x-private", "und", "123")) {
            assertTrue(tags, runCatching { checkedTags(tags) }.isFailure)
        }
    }
}
