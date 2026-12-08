/*
 * Copyright (c) 2026 EIDO AUTOMATION S.L.
 * All rights reserved.
 *
 * Purpose: Provide intelligence availability for EIDO Select.
 * Responsibility: Present local application state and coordinate explicit user actions.
 */

package com.eido.select.ui

import android.text.format.Formatter
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import com.eido.select.R
import com.eido.select.intelligence.IntegratedModel

/** Integrated intelligence controls; installation is always a deliberate user action. */
@Composable
internal fun IntelligenceAvailability(state: IntelligenceUiState, model: IntelligenceViewModel) {
    var removing by remember { mutableStateOf(false) }
    Text(
        stringResource(
            R.string.ai_model_size,
            IntegratedModel.descriptor.displayName,
            Formatter.formatShortFileSize(LocalContext.current, IntegratedModel.descriptor.fileSize)
        )
    )
    Text(stringResource(if (state.installed) R.string.ai_model_installed else R.string.ai_model_not_installed))
    Text(stringResource(R.string.ai_requirements))
    if (!state.ready) {
        Button(enabled = state.consent && !state.busy, onClick = { model.activate(!state.installed) }) {
            Icon(Icons.Outlined.Download, null)
            Text(stringResource(if (state.installed) R.string.activate_installed else R.string.download_activate))
        }
    }
    if (!state.busy) {
        TextButton(enabled = !state.busy, onClick = { removing = true }) {
            Icon(Icons.Outlined.DeleteOutline, null)
            Text(stringResource(R.string.ai_remove_data))
        }
    }
    if (removing) {
        RemoveModelDialog({ removing = false }) {
            removing = false
            model.removeIntelligence()
        }
    }

    ModelOperationProgress(state, model::cancel)
}

/**
 * Requests explicit confirmation before delegating deletion of optional local model files.
 */
@Composable
private fun RemoveModelDialog(dismiss: () -> Unit, remove: () -> Unit) {
    AlertDialog(
        onDismissRequest = dismiss,
        title = { Text(stringResource(R.string.ai_remove_data)) },
        text = { Text(stringResource(R.string.ai_remove_model_confirm)) },
        confirmButton = { TextButton(onClick = remove) { Text(stringResource(R.string.delete)) } },
        dismissButton = { TextButton(onClick = dismiss) { Text(stringResource(R.string.cancel)) } }
    )
}

/**
 * Shows actual model-file operation progress and a user cancellation action.
 */
@Composable
private fun ModelOperationProgress(state: IntelligenceUiState, cancel: () -> Unit) {
    if (state.busy && !state.silentWarmup) {
        val progress = state.progress
        if (progress == null) LinearProgressIndicator() else LinearProgressIndicator(progress = { progress })
        TextButton(onClick = cancel) { Text(stringResource(R.string.cancel)) }
    }
}
