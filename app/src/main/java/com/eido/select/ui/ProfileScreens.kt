package com.eido.select.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.eido.select.R
import com.eido.select.domain.*
import java.time.*
import kotlinx.coroutines.*

@Composable fun ProfileEditor(original: Contact, profile: Boolean, dismiss: () -> Unit, save: (Contact) -> Unit) {
    var draft by remember { mutableStateOf(original) }
    var date by remember { mutableStateOf(original.followUp?.let { Instant.ofEpochMilli(it).atZone(ZoneId.systemDefault()).toLocalDate().toString() }.orEmpty()) }
    val facts = remember { mutableStateMapOf<Field, String>().apply { Field.entries.forEach { field -> put(field, original.facts.filter { it.field == field }.joinToString(", ") { it.value }) } } }
    val parsedDate = if (date.isBlank()) null else runCatching { LocalDate.parse(date).atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli() }.getOrNull()
    val newFacts = facts.flatMap { (field, values) -> values.split(',').map(String::trim).filter(String::isNotBlank).distinct().map { value -> original.facts.firstOrNull { it.field == field && it.value == value } ?: Fact(field, value) } }
    val candidate = draft.copy(facts = newFacts, followUp = parsedDate)
    val valid by produceState(false, candidate, date) { value = false; value = withContext(Dispatchers.Default) { runCatching { candidate.validate() }.isSuccess && (date.isBlank() || parsedDate != null) } }
    Dialog(onDismissRequest = dismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(Modifier.fillMaxSize()) { Column(Modifier.safeDrawingPadding()) {
            Row(Modifier.fillMaxWidth().padding(EidoTokens.Small), horizontalArrangement = Arrangement.SpaceBetween) { TextButton(onClick = dismiss) { Text(stringResource(R.string.cancel)) }; TextButton(enabled = valid, onClick = {
                save(candidate)
            }) { Text(stringResource(R.string.save)) } }
            Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = EidoTokens.Page), verticalArrangement = Arrangement.spacedBy(EidoTokens.Compact)) {
                Text(stringResource(if (profile) R.string.professional_profile else R.string.add_contact), style = MaterialTheme.typography.headlineLarge)
                if (profile) CardCustomization(draft) { draft = it }
                Input(draft.name, { draft = draft.copy(name = it.take(200)) }, R.string.name)
                Input(draft.role, { draft = draft.copy(role = it) }, R.string.role)
                Input(draft.company, { draft = draft.copy(company = it) }, R.string.company)
                Input(draft.description, { draft = draft.copy(description = it) }, R.string.description)
                Input(draft.email, { draft = draft.copy(email = it) }, R.string.email)
                Input(draft.phone, { draft = draft.copy(phone = it) }, R.string.phone)
                Input(draft.website, { draft = draft.copy(website = it) }, R.string.website)
                Input(draft.linkedIn, { draft = draft.copy(linkedIn = it) }, R.string.linkedin)
                Disclosure(R.string.professional_links) {
                    Input(draft.phones.joinToString("\n"), { draft = draft.copy(phones = it.lines().filter(String::isNotBlank)) }, R.string.additional_phones)
                    Input(draft.emails.joinToString("\n"), { draft = draft.copy(emails = it.lines().filter(String::isNotBlank)) }, R.string.additional_emails)
                    Input(draft.links.joinToString("\n") { it.url }, { draft = draft.copy(links = it.lines().filter(String::isNotBlank).map { url -> ProfessionalLink("", url) }) }, R.string.professional_links)
                }
                if (!profile) Disclosure(R.string.appearance) { CardCustomization(draft) { draft = it } }
                Disclosure(R.string.facts_help) {
                Text(stringResource(R.string.facts_help), color = EidoTokens.Silver)
                Field.entries.forEach { field -> Input(facts[field].orEmpty(), { facts[field] = it }, fieldLabel(field)) }
                }
                if (!profile) {
                    Input(draft.notes, { draft = draft.copy(notes = it) }, R.string.notes)
                    Input(draft.metAt, { draft = draft.copy(metAt = it) }, R.string.met_at)
                    Text(stringResource(R.string.relationship)); Slider(value = draft.relationship.toFloat(), onValueChange = { draft = draft.copy(relationship = it.toInt()) }, valueRange = 0f..5f, steps = 4)
                    Input(date, { date = it }, R.string.followup_date)
                    if (date.isNotBlank() && parsedDate == null) Text(stringResource(R.string.date_invalid), color = MaterialTheme.colorScheme.error)
                }
                Disclosure(R.string.shared_fields) { Text(stringResource(R.string.privacy_help))
                (basicLabels + mapOf("links" to R.string.professional_links, "photo" to R.string.photo, "logo" to R.string.logo, "backdrop" to R.string.backdrop, "extensions" to R.string.extensions) + Field.entries.associate { it.name to fieldLabel(it) }).forEach { (key, label) -> Toggle(label, key in draft.sharedFields) { enabled -> draft = draft.copy(sharedFields = if (enabled) draft.sharedFields + key else draft.sharedFields - key) } }
                if (!profile) Toggle(R.string.assistant_contact, draft.assistantVisible) { draft = draft.copy(assistantVisible = it) }
                }
                Spacer(Modifier.height(EidoTokens.Section))
            }
        } }
    }
}
@Composable fun DetailScreen(contact: Contact, state: NetworkState, vm: NetworkViewModel, edit: () -> Unit, deleted: () -> Unit) {
    var confirm by remember { mutableStateOf(false) }; var summary by remember { mutableStateOf("") }; var kind by remember { mutableStateOf("") }
    LaunchedEffect(contact.id) { vm.loadInteractions(contact.id) }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(EidoTokens.Page), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        ContactAvatar(contact); Text(contact.name, style = MaterialTheme.typography.headlineLarge); if (contact.role.isNotBlank()) Text(contact.role, style = MaterialTheme.typography.titleLarge); if (contact.company.isNotBlank()) Text(contact.company, color = EidoTokens.Silver); ContactActions(contact)
        Row { Button(onClick = edit) { Text(stringResource(R.string.edit)) }; TextButton(onClick = { vm.save(contact.copy(archived = !contact.archived)) }) { Text(stringResource(if (contact.archived) R.string.unarchive else R.string.archive)) } }
        listOf(R.string.description to contact.description, R.string.email to contact.email, R.string.phone to contact.phone, R.string.website to contact.website, R.string.linkedin to contact.linkedIn, R.string.met_at to contact.metAt).filter { it.second.isNotBlank() }.forEach { (label, value) -> Text(stringResource(label), style = MaterialTheme.typography.labelLarge); Text(value) }
        (contact.phones + contact.emails + contact.links.map { it.url }).forEach { Text(it) }
        if (contact.extraVcard.isNotEmpty()) Disclosure(R.string.extensions) { contact.extraVcard.forEach { Text(it) } }
        contact.facts.groupBy { it.field }.forEach { (field, values) -> Text(stringResource(fieldLabel(field)), style = MaterialTheme.typography.titleMedium); values.forEach { Text(it.value + " · " + stringResource(if (it.provenance == Provenance.VERIFIED) R.string.verified else R.string.declared)) } }
        if (contact.notes.isNotBlank()) { HorizontalDivider(); Text(stringResource(R.string.notes), style = MaterialTheme.typography.titleMedium); Text(contact.notes) }
        contact.followUp?.let { due -> Text(Instant.ofEpochMilli(due).atZone(ZoneId.systemDefault()).toLocalDate().toString()); OutlinedButton(onClick = { vm.save(contact.copy(followUp = null)) }) { Text(stringResource(R.string.complete_followup)) } }
        Disclosure(R.string.interactions) {
        if (state.interactions.isEmpty()) Text(stringResource(R.string.no_interactions))
        state.interactions.forEach { Text(it.kind + " · " + Instant.ofEpochMilli(it.at).atZone(ZoneId.systemDefault()).toLocalDate()); Text(it.summary) }
        Input(kind, { kind = it.take(100) }, R.string.interaction_kind); Input(summary, { summary = it }, R.string.interaction_summary)
        OutlinedButton(onClick = { vm.addInteraction(contact.id, kind, summary); summary = "" }, enabled = kind.isNotBlank() && summary.isNotBlank()) { Text(stringResource(R.string.add_interaction)) }
        }
        TextButton(onClick = { confirm = true }) { Text(stringResource(R.string.delete), color = MaterialTheme.colorScheme.error) }
    }
    if (confirm) AlertDialog(onDismissRequest = { confirm = false }, text = { Text(stringResource(R.string.delete_confirm)) }, confirmButton = { TextButton(onClick = { vm.delete(contact); confirm = false; deleted() }) { Text(stringResource(R.string.delete)) } }, dismissButton = { TextButton(onClick = { confirm = false }) { Text(stringResource(R.string.cancel)) } })
}
