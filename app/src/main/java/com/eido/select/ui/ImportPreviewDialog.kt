/*
 * Copyright (c) 2026 EIDO AUTOMATION S.L.
 * All rights reserved.
 *
 * Purpose: Render the validated contact import preview and explicit commit actions.
 * Responsibility: Present local application state and coordinate explicit user actions.
 */

package com.eido.select.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.eido.select.R
import com.eido.select.domain.Duplicates
import kotlinx.coroutines.cancel

/** Shows a prepared import; confirmation and persistence remain with the existing state owner. */
// Cohesive confirmation dialog: preview and all commit/cancel actions must share the same snapshot.
@Suppress("LongMethod")
@Composable
internal fun ImportPreviewDialog(state: NetworkState, vm: NetworkViewModel) {
    state.imported?.let { archive ->
        val duplicateCount = archive.contacts.count { Duplicates.find(it, state.contacts).isNotEmpty() }
        AlertDialog(onDismissRequest = vm::cancelImport, title = {
            Text(stringResource(R.string.import_preview))
        }, text = {
            Column(Modifier.verticalScroll(rememberScrollState()).heightIn(max = 400.dp)) {
                Text(stringResource(R.string.import_count, archive.contacts.size, duplicateCount))
                Text(stringResource(if (state.restoring) R.string.restore_warning else R.string.import_help))
                if (archive.contacts.any {
                        it.source in setOf("vcard", "android")
                    }
                ) {
                    Text(stringResource(R.string.interchange_labels), style = MaterialTheme.typography.bodySmall)
                }
                archive.contacts.take(EidoTokens.ImportPreviewContacts).forEach {
                    if (it.extraVcard.isNotEmpty()) Text(stringResource(R.string.extra_imported))
                    Text(it.name, Modifier.padding(top = EidoTokens.Compact))
                    Text(
                        listOf(it.role, it.company, it.email).filter(String::isNotBlank).joinToString(" · "),
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }, confirmButton = {
            TextButton(onClick = {
                vm.confirmImport(true)
            }, enabled = !state.busy) {
                Text(stringResource(if (state.restoring) R.string.confirm else R.string.merge))
            }
        }, dismissButton = {
            Row {
                if (!state.restoring) {
                    TextButton(onClick = {
                        vm.confirmImport(false)
                    }) { Text(stringResource(R.string.import_new)) }
                }
                TextButton(onClick = vm::cancelImport) { Text(stringResource(R.string.cancel)) }
            }
        })
    }
}
