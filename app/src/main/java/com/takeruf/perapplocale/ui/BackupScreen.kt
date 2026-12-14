package com.takeruf.perapplocale.ui

import android.content.ActivityNotFoundException
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts.CreateDocument
import androidx.activity.result.contract.ActivityResultContracts.OpenDocument
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.takeruf.perapplocale.R
import com.takeruf.perapplocale.data.BackupTarget
import com.takeruf.perapplocale.data.LocaleBackup
import java.time.LocalDate

@Composable
internal fun BackupScreen(
    controller: BackupController,
    ready: Boolean,
    snackbarHostState: SnackbarHostState,
    onBack: () -> Unit,
) {
    val state by controller.state.collectAsStateWithLifecycle()
    val pending by controller.pendingCount.collectAsStateWithLifecycle()
    val save = rememberLauncherForActivityResult(CreateDocument("application/json"), controller::save)
    val open = rememberLauncherForActivityResult(OpenDocument()) { uri ->
        if (uri != null) controller.preview(uri)
    }
    var pickerMissing by remember { mutableStateOf(false) }
    fun launchPicker(launch: () -> Unit) {
        pickerMissing = false
        try {
            launch()
        } catch (_: ActivityNotFoundException) {
            controller.dismiss()
            pickerMissing = true
        }
    }

    var clearing by remember { mutableStateOf(false) }
    val busy = state == BackupState.Busy
    val back = {
        if (!busy) {
            controller.dismiss()
            onBack()
        }
    }
    BackHandler { back() }

    DocScaffold(
        title = stringResource(R.string.backup_title),
        subtitle = stringResource(R.string.app_name),
        onBack = back,
        snackbarHostState = snackbarHostState,
    ) {
        if (pickerMissing) DocBody(stringResource(R.string.backup_picker_error))
        if (busy) LinearProgressIndicator(Modifier.fillMaxWidth())
        (state as? BackupState.Notice)?.let {
            Text(stringResource(it.message, *it.counts.toTypedArray()), style = MaterialTheme.typography.bodyMedium)
        }
        DocSection(stringResource(R.string.backup_export), painterResource(R.drawable.ic_backup_export)) {
            if (!ready) DocBody(stringResource(R.string.backup_recorded_only))
            DocBody(stringResource(R.string.backup_export_body))
            ActionButton(
                stringResource(R.string.backup_save), controller::prepareExport,
                modifier = Modifier.fillMaxWidth(),
                enabled = !busy, outlined = true,
            )
        }
        DocSection(stringResource(R.string.backup_import), painterResource(R.drawable.ic_backup_import)) {
            DocBody(stringResource(if (ready) R.string.backup_import_body else R.string.backup_import_offline))
            ActionButton(
                stringResource(R.string.backup_open),
                modifier = Modifier.fillMaxWidth(),
                onClick = {
                    launchPicker { open.launch(arrayOf("application/json", "text/plain", "application/octet-stream")) }
                },
                enabled = !busy,
            )
        }
        if (pending > 0) {
            DocSection(stringResource(R.string.backup_pending, pending), painterResource(R.drawable.ic_backup_pending)) {
                DocBody(stringResource(R.string.backup_pending_body))
                ActionButton(
                    stringResource(R.string.backup_retry), { controller.preview() },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = ready && !busy,
                )
                TextButton(onClick = { clearing = true }, enabled = !busy) {
                    Text(stringResource(R.string.backup_clear))
                }
            }
        }
    }

    when (val current = state) {
        is BackupState.Save -> BackupDialog(
            title = stringResource(R.string.backup_export),
            summary = buildString {
                if (current.recordedOnly) appendLine(stringResource(R.string.backup_recorded_only))
                append(stringResource(R.string.backup_saving, current.snapshot.entries.size, current.snapshot.skipped))
            },
            entries = current.snapshot.entries,
            confirm = stringResource(R.string.backup_save),
            onConfirm = { launchPicker { save.launch("per-app-language-${LocalDate.now()}.json") } },
            onCancel = controller::dismiss,
        )
        is BackupState.Preview -> {
            val plan = current.plan
            val queueOnly = !ready || plan.installed.isEmpty()
            BackupDialog(
                title = stringResource(R.string.backup_import),
                summary = if (queueOnly) {
                    stringResource(R.string.backup_queue_preview, plan.entries.size)
                } else {
                    stringResource(R.string.backup_preview, plan.installed.size, plan.waiting)
                },
                entries = plan.entries,
                installed = if (queueOnly) emptySet() else plan.installed.keys,
                confirm = stringResource(if (queueOnly) R.string.backup_queue else R.string.backup_confirm),
                onConfirm = { controller.restore(queueOnly) },
                onCancel = controller::dismiss,
            )
        }
        else -> Unit
    }

    if (clearing) {
        AlertDialog(
            onDismissRequest = { clearing = false },
            title = { Text(stringResource(R.string.backup_clear)) },
            text = { DocBody(stringResource(R.string.backup_clear_body, pending)) },
            confirmButton = {
                TextButton(onClick = { clearing = false; controller.clearPending() }) {
                    Text(stringResource(R.string.backup_clear))
                }
            },
            dismissButton = {
                TextButton(onClick = { clearing = false }) { Text(stringResource(R.string.cancel)) }
            },
        )
    }
}

@Composable
private fun BackupDialog(
    title: String,
    summary: String,
    entries: LocaleBackup,
    confirm: String,
    onConfirm: () -> Unit,
    onCancel: () -> Unit,
    installed: Set<BackupTarget> = entries.keys,
) {
    val rows = remember(entries) { entries.toList() }
    AlertDialog(
        onDismissRequest = onCancel,
        title = { Text(title) },
        text = {
            LazyColumn(
                modifier = Modifier.heightIn(max = 360.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                item { DocBody(summary) }
                items(rows.size) { index ->
                    val (key, locales) = rows[index]
                    Column {
                        Text(key.packageName, style = MaterialTheme.typography.bodyMedium)
                        val clone = if (key.clone) " · " + stringResource(R.string.cloned_app) else ""
                        val pending = if (key !in installed) " · " + stringResource(R.string.backup_waiting) else ""
                        Text(bidiWrap(locales) + clone + pending, color = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        },
        confirmButton = { ActionButton(confirm, onConfirm) },
        dismissButton = { TextButton(onCancel) { Text(stringResource(R.string.cancel)) } },
    )
}
