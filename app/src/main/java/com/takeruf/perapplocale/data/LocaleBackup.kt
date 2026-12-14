package com.takeruf.perapplocale.data

import java.util.Locale

/** Profile IDs and serials are local to a device. Never import either as a destination. */
internal data class BackupTarget(val packageName: String, val clone: Boolean)
internal val AppInfo.backupTarget get() = BackupTarget(packageName, isClone)
internal typealias LocaleBackup = Map<BackupTarget, String>

internal data class Snapshot(val entries: LocaleBackup, val skipped: Int)

private val packagePattern = Regex("[a-zA-Z][a-zA-Z0-9_]*(?:\\.[a-zA-Z][a-zA-Z0-9_]*)*")
internal fun isBackupPackage(pkg: String) = pkg.length in 1..255 && packagePattern.matches(pkg)

/** The assignment store contains only the current user and the clone profiles we support.
 * Use recorded keys directly, since a disconnected scan cannot enumerate clones.
 */
internal fun recordedSnapshot(assignments: Map<String, String>, currentSerial: Long): Snapshot {
    require(currentSerial >= 0)
    val entries = mutableMapOf<BackupTarget, String>()
    val seen = mutableSetOf<BackupTarget>()
    for ((key, tags) in assignments) {
        val serial = key.substringBefore(':').removePrefix("s").toLongOrNull() ?: continue
        val pkg = key.substringAfter(':', "")
        if (!key.startsWith("s") || serial < 0 || !isBackupPackage(pkg)) continue
        val target = BackupTarget(pkg, clone = serial != currentSerial)
        // As with a live snapshot, skip all ambiguous matches, even if their tags agree.
        if (!seen.add(target)) {
            entries.remove(target)
            continue
        }
        runCatching { checkedTags(tags) }.onSuccess { entries[target] = it }
    }
    return Snapshot(entries, assignments.size - entries.size)
}

internal fun snapshot(apps: List<AppInfo>, read: (AppInfo) -> String): Snapshot {
    val entries = mutableMapOf<BackupTarget, String>()
    var skipped = 0
    for ((target, matches) in apps.groupBy { it.backupTarget }) {
        // Two clones with the same package cannot be matched reliably on a different phone.
        val app = matches.singleOrNull()
        if (app == null) {
            skipped += matches.size
            continue
        }
        try {
            val tags = read(app)
            if (tags.isNotEmpty()) entries[target] = checkedTags(tags)
        } catch (e: Exception) {
            skipped++
        }
    }
    return Snapshot(entries, skipped)
}

internal fun checkedTags(tags: String): String {
    require(tags.length in 1..1024)
    val locales = tags.split(',').map {
        require(it.length in 1..255)
        Locale.Builder().setLanguageTag(it).build().also { locale ->
            require(locale.language.isNotEmpty())
        }.toLanguageTag()
    }
    require(locales.distinct().size == locales.size)
    return locales.joinToString(",")
}

internal data class RestorePlan(val entries: LocaleBackup, val installed: Map<BackupTarget, AppInfo>) {
    val waiting get() = entries.size - installed.size
}

internal fun planRestore(entries: LocaleBackup, apps: List<AppInfo>): RestorePlan {
    val matches = apps.groupBy { it.backupTarget }
    val installed = entries.keys.mapNotNull { key ->
        matches[key]?.singleOrNull()?.let { key to it }
    }.toMap()
    return RestorePlan(entries, installed)
}

internal data class RestoreResult(val applied: Map<String, String>, val failed: Int)

/** Apply only installations that were shown as available when the user confirmed. */
internal fun RestorePlan.applyTo(
    apps: List<AppInfo>,
    ownPackage: String,
    writeAndVerify: (AppInfo, String) -> Boolean,
): RestoreResult {
    val current = planRestore(entries, apps).installed
    val applied = mutableMapOf<String, String>()
    var failed = 0
    for ((key, app) in installed.entries.sortedBy { !it.key.clone && it.key.packageName == ownPackage }) {
        if (current[key]?.assignmentKey != app.assignmentKey || current[key]?.target != app.target) continue
        val tags = entries.getValue(key)
        try {
            if (writeAndVerify(app, tags)) {
                applied[app.assignmentKey] = tags
            } else failed++
        } catch (e: Exception) {
            failed++
        }
    }
    return RestoreResult(applied, failed)
}
