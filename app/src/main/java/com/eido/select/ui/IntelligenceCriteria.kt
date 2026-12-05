/*
 * Copyright (c) 2026 EIDO AUTOMATION S.L.
 * All rights reserved.
 *
 * Purpose: Provide intelligence criteria for EIDO Select.
 * Responsibility: Present local application state and coordinate explicit user actions.
 */

package com.eido.select.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.eido.select.R
import com.eido.select.domain.IntelligenceLimits
import com.eido.select.domain.Limits
import com.eido.select.domain.ToolRequest
import com.eido.select.domain.ToolRequirement

/** Editing never invokes inference: the confirmed plan goes through the authorized tool registry. */
@Composable internal fun IntelligenceCriteria(plan: ToolRequest, enabled: Boolean, apply: (ToolRequest) -> Unit) {
    var draft by remember(plan) { mutableStateOf(plan) }
    var editing by remember(plan) { mutableStateOf<Pair<Boolean, Int>?>(null) }
    Column(verticalArrangement = Arrangement.spacedBy(EidoTokens.Small)) {
        EidoSectionHeader(R.string.interpreted_criteria)
        Input(
            draft.arguments.query,
            { draft = draft.copy(arguments = draft.arguments.copy(query = it.take(Limits.QUERY))) },
            R.string.objective,
            enabled = enabled
        )
        CriterionRows(draft, enabled, { mandatory, index -> editing = mandatory to index }) { mandatory, index ->
            draft = replaceCriterion(draft, mandatory, index, null)
        }
        if (draft != plan) Text(stringResource(R.string.criteria_pending), style = MaterialTheme.typography.bodySmall)
        OutlinedButton(onClick = { apply(draft) }, enabled = enabled && draft != plan) {
            Text(stringResource(R.string.apply_criteria))
        }
    }
    editing?.let { (mandatory, index) ->
        val criterion = (if (mandatory) draft.arguments.required else draft.arguments.preferred)[index]
        CriterionDialog(criterion, mandatory, { editing = null }) { replacement, required ->
            draft = reviseCriterion(draft, mandatory, index, replacement, required)
            editing = null
        }
    }
}

/**
 * Displays editable mandatory/preferred search criteria without evaluating contacts in composition.
 */
@Composable private fun CriterionRows(
    draft: ToolRequest,
    enabled: Boolean,
    edit: (Boolean, Int) -> Unit,
    remove: (Boolean, Int) -> Unit
) {
    listOf(true, false).forEach { mandatory ->
        val rows = if (mandatory) draft.arguments.required else draft.arguments.preferred
        rows.forEachIndexed { index, criterion ->
            Row {
                TextButton(
                    onClick = { edit(mandatory, index) },
                    enabled = enabled,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        stringResource(fieldLabel(criterion.field)) + " · " + criterion.value + " · " +
                            stringResource(
                                if (mandatory) {
                                    R.string.criterion_mandatory
                                } else {
                                    R.string.criterion_preferred
                                }
                            )
                    )
                }
                IconButton(onClick = { remove(mandatory, index) }, enabled = enabled) {
                    Icon(Icons.Outlined.Close, stringResource(R.string.remove_criterion) + ": " + criterion.value)
                }
            }
        }
    }
}

/**
 * Returns a revised criteria collection while retaining unrelated entries.
 */

private fun replaceCriterion(
    plan: ToolRequest,
    mandatory: Boolean,
    index: Int,
    replacement: ToolRequirement?
): ToolRequest {
    val args = plan.arguments
    val rows = (if (mandatory) args.required else args.preferred).toMutableList()
    if (replacement == null) rows.removeAt(index) else rows[index] = replacement
    return plan.copy(arguments = if (mandatory) args.copy(required = rows) else args.copy(preferred = rows))
}

/**
 * Applies the edited criterion to the requested mandatory or preferred collection.
 */

private fun reviseCriterion(
    plan: ToolRequest,
    mandatory: Boolean,
    index: Int,
    replacement: ToolRequirement,
    required: Boolean
): ToolRequest {
    if (mandatory == required) return replaceCriterion(plan, mandatory, index, replacement)
    val removed = replaceCriterion(plan, mandatory, index, null)
    val args = removed.arguments
    return removed.copy(
        arguments = if (required) {
            args.copy(required = args.required + replacement)
        } else {
            args.copy(preferred = args.preferred + replacement)
        }
    )
}

/**
 * Collects a single criterion draft and emits confirmation only from the user's action.
 */
@Composable private fun CriterionDialog(
    criterion: ToolRequirement,
    mandatory: Boolean,
    dismiss: () -> Unit,
    save: (ToolRequirement, Boolean) -> Unit
) {
    var required by remember(criterion) { mutableStateOf(mandatory) }
    var value by remember(criterion) { mutableStateOf(criterion.value) }
    if (!LocalAppUnlocked.current) return
    AlertDialog(
        onDismissRequest = dismiss,
        title = { Text(stringResource(R.string.edit_criterion)) },
        text = {
            Column {
                Input(value, { value = it.take(IntelligenceLimits.REQUIREMENT_CHARS) }, R.string.criterion_value)
                Toggle(R.string.criterion_mandatory, required) { required = it }
            }
        },
        confirmButton = {
            TextButton(
                onClick = { save(criterion.copy(value = value.trim()), required) },
                enabled = value.isNotBlank()
            ) {
                Text(stringResource(R.string.save))
            }
        },
        dismissButton = { TextButton(onClick = dismiss) { Text(stringResource(R.string.cancel)) } }
    )
}
