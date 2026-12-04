package com.eido.select.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.eido.select.R
import com.eido.select.domain.Contact
import com.eido.select.domain.Field

/** Identity stays readable without truncation, including at enlarged font sizes. */
@Composable
internal fun ProfileIdentity(contact: Contact, modifier: Modifier = Modifier) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(EidoTokens.Tiny)) {
        Text(contact.name, style = MaterialTheme.typography.titleLarge)
        if (contact.role.isNotBlank()) Text(contact.role, style = MaterialTheme.typography.bodyMedium)
        if (contact.company.isNotBlank()) {
            Text(contact.company, style = MaterialTheme.typography.bodyMedium, color = EidoTokens.Silver)
        }
        val location = contact.facts.filter { it.field in setOf(Field.CITY, Field.COUNTRY) }
            .map { it.value }.distinct().joinToString(" · ")
        if (location.isNotBlank()) {
            Text(location, style = MaterialTheme.typography.bodySmall, color = EidoTokens.Silver)
        }
    }
}

/** Notes are edited explicitly; cancelling never writes contact data. */
@Composable
internal fun ProfileNoteDialog(initial: String, dismiss: () -> Unit, save: (String) -> Unit) {
    var note by rememberSaveable { mutableStateOf(initial) }
    AlertDialog(
        onDismissRequest = dismiss,
        title = { Text(stringResource(R.string.profile_private)) },
        text = {
            Column {
                Text(stringResource(R.string.private_notes_help), style = MaterialTheme.typography.bodySmall)
                Input(note, { note = it }, R.string.profile_private)
            }
        },
        confirmButton = { TextButton(onClick = { save(note) }) { Text(stringResource(R.string.save)) } },
        dismissButton = { TextButton(onClick = dismiss) { Text(stringResource(R.string.cancel)) } }
    )
}

/** Suggestions only populate the composer; sending remains an explicit action. */
@Composable
internal fun AssistantWelcome(select: (String) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(EidoTokens.Small)) {
        Text(stringResource(R.string.intelligence_find_people), style = MaterialTheme.typography.headlineSmall)
        Text(
            stringResource(R.string.assistant_welcome_help),
            style = MaterialTheme.typography.bodyMedium,
            color = EidoTokens.Silver
        )
        listOf(
            R.string.intelligence_suggestion,
            R.string.assistant_suggestion_skills,
            R.string.assistant_suggestion_language
        ).forEach { resource ->
            val suggestion = stringResource(resource)
            OutlinedButton(onClick = { select(suggestion) }, modifier = Modifier.fillMaxWidth()) {
                Text(suggestion, modifier = Modifier.fillMaxWidth())
            }
        }
    }
}

/** Actions wrap instead of disappearing beyond the edge on small displays. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun ProfileActionRow(content: @Composable () -> Unit) {
    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(EidoTokens.Compact),
        verticalArrangement = Arrangement.spacedBy(EidoTokens.Tiny)
    ) { content() }
}
