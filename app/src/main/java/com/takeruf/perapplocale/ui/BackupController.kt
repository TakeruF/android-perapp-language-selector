package com.takeruf.perapplocale.ui

import android.app.Application
import android.app.LocaleManager
import android.net.Uri
import android.os.LocaleList
import com.takeruf.perapplocale.R
import com.takeruf.perapplocale.core.LocaleGateway
import com.takeruf.perapplocale.data.AppInfo
import com.takeruf.perapplocale.data.AppRepository
import com.takeruf.perapplocale.data.BackupJson
import com.takeruf.perapplocale.data.RestorePlan
import com.takeruf.perapplocale.data.SettingsStore
import com.takeruf.perapplocale.data.Snapshot
import com.takeruf.perapplocale.data.applyTo
import com.takeruf.perapplocale.data.planRestore
import com.takeruf.perapplocale.data.snapshot
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

internal sealed interface BackupState {
    data object Idle : BackupState
    data object Busy : BackupState
    data class Save(val snapshot: Snapshot, val recordedOnly: Boolean) : BackupState
    data class Preview(val plan: RestorePlan) : BackupState
    data class Notice(val message: Int, val counts: List<Int> = emptyList()) : BackupState
}

/** Retained by MainViewModel across document pickers and our own locale change. */
internal class BackupController(
    private val context: Application,
    private val scope: CoroutineScope,
    private val apps: AppRepository,
    private val store: SettingsStore,
    private val canStart: () -> Boolean,
    private val connected: () -> Boolean,
    private val refresh: () -> Unit,
) {
    private val status = MutableStateFlow<BackupState>(BackupState.Idle)
    val state = status.asStateFlow()
    val pendingCount = store.pending
        .map { it.size }
        .catch { status.value = BackupState.Notice(R.string.backup_restore_error) }
        .stateIn(scope, SharingStarted.WhileSubscribed(), 0)
    val busy get() = status.value == BackupState.Busy

    fun dismiss() {
        if (!busy) status.value = BackupState.Idle
    }

    fun prepareExport() = runTask(R.string.backup_save_error) {
        val recordedOnly = !connected()
        val snapshot = if (recordedOnly) {
            store.recordedSnapshot()
        } else {
            snapshot(apps.loadInstalledApps()) { read(it).toLanguageTags() }
        }
        when {
            snapshot.entries.isNotEmpty() -> BackupState.Save(snapshot, recordedOnly)
            recordedOnly && snapshot.skipped == 0 -> BackupState.Notice(R.string.backup_no_records)
            else -> BackupState.Notice(R.string.backup_empty, listOf(snapshot.skipped))
        }
    }

    fun save(uri: Uri?) {
        val snapshot = (status.value as? BackupState.Save)?.snapshot ?: return
        if (uri == null) return dismiss()
        runTask(R.string.backup_save_error) {
            require(uri.scheme == "content")
            val bytes = BackupJson.encode(snapshot.entries).toByteArray()
            checkNotNull(context.contentResolver.openOutputStream(uri, "wt")).use { it.write(bytes) }
            BackupState.Notice(R.string.backup_saved, listOf(snapshot.entries.size, snapshot.skipped))
        }
    }

    /** A null URI here means the explicit retry action. Picker cancellation never calls this. */
    fun preview(uri: Uri? = null) = runTask(R.string.backup_read_error) {
        val entries = if (uri == null) store.pending.first() else {
            require(uri.scheme == "content")
            checkNotNull(context.contentResolver.openInputStream(uri)).use(BackupJson::read)
        }
        require(entries.isNotEmpty())
        val installed = if (connected()) apps.loadInstalledApps() else emptyList()
        BackupState.Preview(planRestore(entries, installed))
    }

    fun restore(queueOnly: Boolean) {
        val plan = (status.value as? BackupState.Preview)?.plan ?: return
        // Reconnecting must never turn a queue-only confirmation into an immediate write.
        val applyNow = !queueOnly && plan.installed.isNotEmpty() && connected()
        runTask(R.string.backup_restore_error, refreshAfter = applyNow) {
            store.queueRestore(plan.entries)
            if (!applyNow || !connected()) {
                return@runTask BackupState.Notice(R.string.backup_queued, listOf(plan.entries.size))
            }
            val installed = apps.loadInstalledApps()
            val result = plan.applyTo(installed, context.packageName) { app, tags ->
                val locales = LocaleList.forLanguageTags(tags)
                if (read(app) == locales) return@applyTo true
                if (isSelf(app)) {
                    context.getSystemService(LocaleManager::class.java).applicationLocales = locales
                } else {
                    LocaleGateway.setApplicationLocales(app.packageName, app.userId, locales)
                }
                read(app) == locales
            }
            store.finishRestore(plan, result)
            BackupState.Notice(
                R.string.backup_result,
                listOf(result.applied.size, plan.entries.size - result.applied.size, result.failed),
            )
        }
    }

    fun clearPending() = runTask(R.string.backup_restore_error) {
        store.clearPending()
        BackupState.Idle
    }

    private fun isSelf(app: AppInfo) = !app.isClone && app.packageName == context.packageName

    private fun read(app: AppInfo): LocaleList = if (isSelf(app)) {
        context.getSystemService(LocaleManager::class.java).applicationLocales
    } else LocaleGateway.getApplicationLocales(app.packageName, app.userId)

    private fun runTask(
        errorMessage: Int,
        refreshAfter: Boolean = false,
        block: suspend () -> BackupState,
    ) {
        if (busy || !canStart()) return
        status.value = BackupState.Busy
        scope.launch {
            status.value = try {
                withContext(Dispatchers.IO) { block() }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                BackupState.Notice(errorMessage)
            }
            if (refreshAfter) refresh()
        }
    }
}
