/*
 * Copyright (c) 2026 EIDO AUTOMATION S.L.
 * All rights reserved.
 *
 * Purpose: Provide backup workflow for EIDO Select.
 * Responsibility: Present local application state and coordinate explicit user actions.
 */

package com.eido.select.ui

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.eido.select.R
import com.eido.select.domain.BackupLimits

/** Coordinates document grants and transient password input; archive ownership stays in the view model. */
// This coordinator keeps document-result callbacks and their transient password ownership together.
// Splitting the lifecycle closure would obscure cancellation/recreation cleanup; reviewed in ADR 0015.
@Suppress("LongMethod", "CyclomaticComplexMethod")
@Composable
internal fun backupWorkflow(vm: BackupViewModel = viewModel()): BackupActions {
    val state by vm.state.collectAsStateWithLifecycle()
    var exporting by rememberSaveable { mutableStateOf(false) }
    var sourceText by rememberSaveable { mutableStateOf<String?>(null) }
    var destination by rememberSaveable { mutableStateOf<String?>(null) }
    val source = sourceText?.let(Uri::parse)
    var password by remember { mutableStateOf("") }
    var repeated by remember { mutableStateOf("") }
    val create = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/octet-stream")) {
        destination = it?.toString()
        exporting = it != null
    }
    val open = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { sourceText = it?.toString() }

    /**
     * Closes the current backup dialog without authorizing a restore.
     */
    fun dismiss() {
        exporting = false
        sourceText = null
        destination = null
        password = ""
        repeated = ""
    }
    if (LocalAppUnlocked.current && (exporting || source != null)) {
        BackupPasswordDialog(
            exporting,
            password,
            repeated,
            { password = it.take(BackupLimits.PASSWORD_MAX) },
            { repeated = it.take(BackupLimits.PASSWORD_MAX) },
            {
                destination?.let { vm.abandon(Uri.parse(it)) }
                dismiss()
            }
        ) {
            val secret = password.toCharArray()
            val selected = source
            val writing = exporting
            val output = destination?.let(Uri::parse)
            dismiss()
            if (writing) {
                if (output != null) vm.export(output, secret) else secret.fill('\u0000')
            } else if (selected != null) {
                vm.prepare(selected, secret)
            } else {
                secret.fill('\u0000')
            }
        }
    }
    if (LocalAppUnlocked.current && state.phase == BackupPhase.CONFIRMATION) {
        AlertDialog(
            onDismissRequest = vm::cancel,
            title = { Text(stringResource(R.string.restore)) },
            text = {
                Column {
                    state.manifest?.let {
                        Text(stringResource(R.string.backup_contents, it.contacts, it.interactions))
                    }
                    Text(stringResource(R.string.restore_warning))
                }
            },
            confirmButton = { TextButton(onClick = vm::confirm) { Text(stringResource(R.string.confirm)) } },
            dismissButton = { TextButton(onClick = vm::cancel) { Text(stringResource(R.string.cancel)) } }
        )
    }
    return BackupActions(
        state,
        { if (!state.busy) create.launch("eido-backup.eidobak") },
        { if (!state.busy) open.launch(arrayOf("*/*")) },
        { if (!state.busy) sourceText = it.toString() },
        vm::cancel
    )
}

/** Password text is never saved across recreation; plaintext legacy imports may leave it empty. */
@Composable
private fun BackupPasswordDialog(
    exporting: Boolean,
    password: String,
    repeated: String,
    passwordChanged: (String) -> Unit,
    repeatedChanged: (String) -> Unit,
    dismiss: () -> Unit,
    submit: () -> Unit
) {
    AlertDialog(
        onDismissRequest = dismiss,
        title = { Text(stringResource(if (exporting) R.string.backup else R.string.restore)) },
        text = {
            Column {
                Text(stringResource(if (exporting) R.string.backup_help else R.string.backup_restore_help))
                OutlinedTextField(
                    password,
                    passwordChanged,
                    label = { Text(stringResource(R.string.backup_password)) },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true
                )
                if (exporting) {
                    OutlinedTextField(
                        repeated,
                        repeatedChanged,
                        label = { Text(stringResource(R.string.backup_confirm)) },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = submit,
                enabled = if (exporting) {
                    password.length >= BackupLimits.PASSWORD_MIN && password == repeated
                } else {
                    password.isEmpty() || password.length >= BackupLimits.PASSWORD_MIN
                }
            ) { Text(stringResource(R.string.confirm)) }
        },
        dismissButton = { TextButton(onClick = dismiss) { Text(stringResource(R.string.cancel)) } }
    )
}

/** Shows actual processed records; no fabricated percentage is shown before the manifest is authenticated. */
@Composable
internal fun BackupStatus(state: BackupUiState, dismiss: () -> Unit) {
    if (!state.cleanupFailed && (state.phase == BackupPhase.IDLE || state.phase == BackupPhase.CONFIRMATION)) return
    Surface(color = MaterialTheme.colorScheme.surfaceContainer) {
        Column(Modifier.fillMaxWidth().padding(EidoTokens.Small)) {
            Text(stringResource(backupPhaseLabel(state.phase)))
            if (state.cleanupFailed) Text(stringResource(R.string.backup_cleanup_failed))
            state.failure?.let { Text(stringResource(it.message)) }
            if (state.busy) BackupProgressIndicator(state.progress)
            TextButton(onClick = dismiss) {
                Text(stringResource(if (state.busy) R.string.cancel else R.string.dismiss))
            }
        }
    }
}

/** Separates indeterminate preparation from authenticated record counts. */
@Composable
private fun BackupProgressIndicator(progress: com.eido.select.domain.BackupProgress?) {
    if (progress != null && progress.total > 0) {
        LinearProgressIndicator(
            progress = { progress.completed.toFloat() / progress.total },
            modifier = Modifier.fillMaxWidth()
        )
        Text(stringResource(R.string.backup_progress, progress.completed, progress.total))
    } else {
        LinearProgressIndicator(Modifier.fillMaxWidth())
    }
}

/**
 * Maps the actual archive phase to a localized status resource.
 */

private fun backupPhaseLabel(phase: BackupPhase): Int = when (phase) {
    BackupPhase.EXPORTING -> R.string.backup_exporting
    BackupPhase.PREPARING -> R.string.backup_preparing
    BackupPhase.RESTORING -> R.string.backup_restoring
    BackupPhase.COMPLETED -> R.string.backup_completed
    else -> R.string.error
}
