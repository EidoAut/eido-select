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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.eido.select.R
import com.eido.select.domain.ImportPlanner
import com.eido.select.domain.ImportReport
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.cancel
import kotlinx.coroutines.withContext

/** Optional add-only and merge estimates for the same input snapshot. */
private typealias ImportCounts = Pair<ImportReport?, ImportReport?>

/** Shows a prepared import; confirmation and persistence remain with the existing state owner. */
// Cohesive confirmation dialog: preview and all commit/cancel actions must share the same snapshot.
@Suppress("LongMethod")
@Composable
internal fun ImportPreviewDialog(state: NetworkState, vm: NetworkViewModel) {
    ImportCompletion(state, vm)
    state.imported?.let { archive ->
        val result = importPlans(archive, state.contacts)
        val plans = result.first
        val duplicateCount = duplicateCount(plans.first)
        AlertDialog(onDismissRequest = vm::cancelImport, title = {
            Text(stringResource(R.string.import_preview))
        }, text = {
            Column(Modifier.verticalScroll(rememberScrollState()).heightIn(max = 400.dp)) {
                Text(stringResource(R.string.import_count, archive.contacts.size, duplicateCount))
                ImportPreviewStatus(state.restoring, plans, result.second)
                Text(stringResource(if (state.restoring) R.string.restore_warning else R.string.import_help))
                if (archive.contacts.any {
                        it.source in setOf("vcard", "android")
                    }
                ) {
                    Text(stringResource(R.string.interchange_labels), style = MaterialTheme.typography.bodySmall)
                }
                ImportContactSummary(archive)
            }
        }, confirmButton = {
            TextButton(onClick = {
                vm.confirmImport(true)
            }, enabled = !state.busy && (state.restoring || plans.second != null)) {
                Text(stringResource(if (state.restoring) R.string.confirm else R.string.merge))
            }
        }, dismissButton = {
            Row {
                if (!state.restoring) {
                    TextButton(enabled = !state.busy && plans.first != null, onClick = {
                        vm.confirmImport(false)
                    }) { Text(stringResource(R.string.import_new)) }
                }
                TextButton(onClick = vm::cancelImport) { Text(stringResource(R.string.cancel)) }
            }
        })
    }
}

/** Both choices use the same policy as the transaction; concurrent edits are rechecked on commit. */
@Composable
private fun ImportPlanSummary(
    plans: ImportCounts
) {
    plans.first?.let { Text(stringResource(R.string.import_plan_new, it.added, it.skipped)) }
    plans.second?.let { Text(stringResource(R.string.import_plan_merge, it.added, it.merged, it.skipped)) }
}

/** Computes preview decisions off main, using the same planner as transactional persistence. */
@Composable
private fun importPlans(
    archive: com.eido.select.domain.Archive,
    contacts: List<com.eido.select.domain.Contact>
): Pair<ImportCounts, Boolean> {
    var failed by remember(archive, contacts) { mutableStateOf(false) }
    val plans by produceState<ImportCounts>(
        null to null,
        archive,
        contacts
    ) {
        value = withContext(Dispatchers.Default) {
            val add = runCatching { ImportPlanner.prepare(archive.contacts, contacts, false).report }
            val merge = runCatching { ImportPlanner.prepare(archive.contacts, contacts, true).report }
            failed = add.isFailure || merge.isFailure
            add.getOrNull() to merge.getOrNull()
        }
    }
    return plans to failed
}

/** Reports actual commit counts; preview estimates never masquerade as completed writes. */
@Composable
private fun ImportCompletion(state: NetworkState, vm: NetworkViewModel) {
    state.importReport?.let { report ->
        AlertDialog(
            onDismissRequest = vm::dismissImportReport,
            text = { Text(stringResource(R.string.import_completed, report.added, report.merged, report.skipped)) },
            confirmButton = {
                TextButton(onClick = vm::dismissImportReport) { Text(stringResource(R.string.dismiss)) }
            }
        )
    }
}

/** Shows bounded imported identities without changing the commit policy. */
@Composable
private fun ImportContactSummary(archive: com.eido.select.domain.Archive) {
    archive.contacts.take(EidoTokens.ImportPreviewContacts).forEach {
        if (it.extraVcard.isNotEmpty()) Text(stringResource(R.string.extra_imported))
        Text(it.name, Modifier.padding(top = EidoTokens.Compact))
        Text(
            listOf(it.role, it.company, it.email).filter(String::isNotBlank).joinToString(" · "),
            style = MaterialTheme.typography.bodySmall
        )
    }
}

/** Counts rejected duplicates for the add-only preview. */
private fun duplicateCount(report: ImportReport?): Int = report?.skipped ?: 0

/** Separates planning failures from the confirmation actions. */
@Composable
private fun ImportPreviewStatus(restoring: Boolean, plans: ImportCounts, failed: Boolean) {
    if (!restoring) {
        ImportPlanSummary(plans)
        if (failed) Text(stringResource(R.string.import_preview_failed))
    }
}
