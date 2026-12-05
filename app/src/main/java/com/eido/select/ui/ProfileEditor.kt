/*
 * Copyright (c) 2026 EIDO AUTOMATION S.L.
 * All rights reserved.
 *
 * Purpose: Provide profile editor for EIDO Select.
 * Responsibility: Present local application state and coordinate explicit user actions.
 */

package com.eido.select.ui
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.toString
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.eido.select.R
import com.eido.select.domain.Contact
import com.eido.select.domain.Fact
import com.eido.select.domain.Field
import com.eido.select.domain.ProfessionalLink
import com.eido.select.integrations.CardImages
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.cancel
import kotlinx.coroutines.withContext
@Composable fun ProfileEditor(
    original: Contact,
    profile: Boolean,
    dismiss: () -> Unit,
    save: (Contact) -> Unit,
    reviewText: String? = null
) {
    var draft by remember { mutableStateOf(original) }
    var date by remember {
        mutableStateOf(
            original.followUp?.let {
                Instant.ofEpochMilli(it).atZone(ZoneId.systemDefault()).toLocalDate().toString()
            }.orEmpty()
        )
    }
    val facts =
        remember {
            mutableStateMapOf<Field, String>().apply {
                Field.entries.forEach { field ->
                    put(
                        field,
                        original.facts.filter {
                            it.field ==
                                field
                        }.joinToString(", ") { it.value }
                    )
                }
            }
        }
    val parsedDate = if (date.isBlank()) {
        null
    } else {
        runCatching {
            LocalDate.parse(date).atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
        }.getOrNull()
    }
    val newFacts = facts.flatMap { (field, values) ->
        values.split(',').map(String::trim).filter(String::isNotBlank).distinct().map { value ->
            original.facts.firstOrNull {
                it.field ==
                    field &&
                    it.value == value
            }
                ?: Fact(field, value)
        }
    }
    val candidate = draft.copy(facts = newFacts, followUp = parsedDate)
    val valid by produceState(false, candidate, date) {
        value = false
        value =
            withContext(Dispatchers.Default) {
                runCatching { candidate.validate() }.isSuccess &&
                    (date.isBlank() || parsedDate != null)
            }
    }
    var confirmDiscard by remember { mutableStateOf(false) }
    val dirty =
        draft != original || newFacts.toSet() != original.facts.toSet() ||
            date !=
            original.followUp?.let {
                Instant.ofEpochMilli(it).atZone(ZoneId.systemDefault()).toLocalDate().toString()
            }.orEmpty()
    fun requestDismiss() {
        if (dirty) confirmDiscard = true else dismiss()
    }
    Dialog(onDismissRequest = ::requestDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        BackHandler { requestDismiss() }
        Surface(Modifier.fillMaxSize()) {
            Column(Modifier.safeDrawingPadding().imePadding()) {
                Row(
                    Modifier.fillMaxWidth().padding(EidoTokens.Small),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = ::requestDismiss) { Text(stringResource(R.string.cancel)) }
                    EidoBrandMark()
                    TextButton(enabled = valid, onClick = {
                        save(candidate)
                    }) { Text(stringResource(R.string.save)) }
                }
                Column(
                    Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = EidoTokens.Page),
                    verticalArrangement = Arrangement.spacedBy(EidoTokens.Compact)
                ) {
                    Text(
                        stringResource(
                            when {
                                reviewText != null -> R.string.ocr_review_title
                                profile -> R.string.professional_profile
                                else -> R.string.profile_edit
                            }
                        ),
                        style = MaterialTheme.typography.headlineLarge
                    )
                    reviewText?.let { CardTextReview(it) }
                    if (profile) CardCustomization(draft) { draft = it }
                    EidoSectionHeader(R.string.profile_identity)
                    Input(draft.name, { draft = draft.copy(name = it.take(200)) }, R.string.name)
                    Input(draft.role, { draft = draft.copy(role = it) }, R.string.role)
                    Input(draft.company, { draft = draft.copy(company = it) }, R.string.company)
                    if (!profile) {
                        Input(draft.description, {
                            draft = draft.copy(description = it)
                        }, R.string.description)
                    }
                    EidoSectionHeader(R.string.profile_channels)
                    Input(draft.email, { draft = draft.copy(email = it) }, R.string.email)
                    Input(draft.phone, { draft = draft.copy(phone = it) }, R.string.phone)
                    if (profile) {
                        Disclosure(R.string.card_optional_details) {
                            Input(draft.description, { draft = draft.copy(description = it) }, R.string.description)
                            Input(draft.website, { draft = draft.copy(website = it) }, R.string.website)
                            Input(draft.linkedIn, { draft = draft.copy(linkedIn = it) }, R.string.linkedin)
                        }
                    } else {
                        Input(draft.website, { draft = draft.copy(website = it) }, R.string.website)
                        Input(draft.linkedIn, { draft = draft.copy(linkedIn = it) }, R.string.linkedin)
                    }
                    Disclosure(R.string.professional_links) {
                        Input(draft.phones.joinToString("\n"), {
                            draft =
                                draft.copy(phones = it.lines().filter(String::isNotBlank))
                        }, R.string.additional_phones)
                        Input(draft.emails.joinToString("\n"), {
                            draft =
                                draft.copy(emails = it.lines().filter(String::isNotBlank))
                        }, R.string.additional_emails)
                        Input(draft.links.joinToString("\n") { it.url }, {
                            draft =
                                draft.copy(
                                    links = it.lines().filter(String::isNotBlank).map { url ->
                                        ProfessionalLink("", url)
                                    }
                                )
                        }, R.string.professional_links)
                    }
                    if (!profile) Disclosure(R.string.appearance) { CardCustomization(draft) { draft = it } }
                    Disclosure(R.string.facts_help) {
                        Text(stringResource(R.string.facts_help), color = EidoTokens.Silver)
                        Field.entries.forEach { field ->
                            Input(facts[field].orEmpty(), { facts[field] = it }, fieldLabel(field))
                        }
                    }
                    if (!profile) {
                        EidoSectionHeader(R.string.profile_relationship)
                        Input(draft.notes, { draft = draft.copy(notes = it) }, R.string.notes)
                        Input(draft.metAt, { draft = draft.copy(metAt = it) }, R.string.met_at)
                        Text(stringResource(R.string.relationship))
                        Slider(value = draft.relationship.toFloat(), onValueChange = {
                            draft =
                                draft.copy(relationship = it.toInt())
                        }, valueRange = 0f..5f, steps = 4)
                        Input(date, { date = it }, R.string.followup_date)
                        if (date.isNotBlank() &&
                            parsedDate == null
                        ) {
                            Text(stringResource(R.string.date_invalid), color = MaterialTheme.colorScheme.error)
                        }
                    }
                    Disclosure(R.string.shared_fields) {
                        Text(stringResource(R.string.privacy_help))
                        (
                            basicLabels +
                                mapOf(
                                    "links" to R.string.professional_links,
                                    "photo" to R.string.photo,
                                    "logo" to R.string.logo,
                                    "backdrop" to R.string.backdrop,
                                    "extensions" to R.string.extensions
                                ) +
                                Field.entries.associate { it.name to fieldLabel(it) }
                            ).forEach { (key, label) ->
                            Toggle(
                                label,
                                key in draft.sharedFields
                            ) { enabled ->
                                draft =
                                    draft.copy(
                                        sharedFields = if (enabled) {
                                            draft.sharedFields + key
                                        } else {
                                            draft.sharedFields -
                                                key
                                        }
                                    )
                            }
                        }
                        if (!profile) {
                            Toggle(R.string.assistant_contact, draft.assistantVisible) {
                                draft =
                                    draft.copy(assistantVisible = it)
                            }
                        }
                    }
                    if (!valid) {
                        Text(
                            stringResource(R.string.validation_help),
                            color = EidoTokens.Warning,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                    Spacer(Modifier.height(EidoTokens.Section))
                }
            }
        }
    }
    if (confirmDiscard &&
        LocalAppUnlocked.current
    ) {
        AlertDialog(onDismissRequest = {
            confirmDiscard = false
        }, title = {
            Text(stringResource(R.string.discard_title))
        }, text = {
            Text(stringResource(R.string.discard_help))
        }, confirmButton = {
            TextButton(onClick = dismiss) { Text(stringResource(R.string.discard_changes)) }
        }, dismissButton = {
            TextButton(onClick = {
                confirmDiscard =
                    false
            }) { Text(stringResource(R.string.keep_editing)) }
        })
    }
}
