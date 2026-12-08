/*
 * Copyright (c) 2026 EIDO AUTOMATION S.L.
 * All rights reserved.
 *
 * Purpose: Provide network screens for EIDO Select.
 * Responsibility: Present local application state and coordinate explicit user actions.
 */

package com.eido.select.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.add
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.TravelExplore
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import com.eido.select.R
import com.eido.select.domain.Contact
import com.eido.select.domain.Field
import com.eido.select.domain.Limits
import com.eido.select.domain.NetworkingIntelligenceEngine
import com.eido.select.domain.ProfessionalAnalysis
import com.eido.select.domain.SearchRequests
import com.eido.select.domain.normalize
import kotlinx.coroutines.cancel

/**
 * Displays network summary and entry actions from the supplied snapshot without querying storage in
 * composition.
 */
@Composable internal fun OverviewScreen(
    state: NetworkState,
    edit: () -> Unit,
    scan: () -> Unit,
    intelligence: () -> Unit,
    detail: (String) -> Unit
) {
    val active = state.contacts.filterNot { it.archived }
    val due = active.filter { it.followUp?.let { date -> date <= System.currentTimeMillis() } == true }
    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(EidoTokens.Page),
        verticalArrangement = Arrangement.spacedBy(EidoTokens.Page)
    ) {
        item { PageHeading(R.string.overview, R.string.home_intro) }
        item { ProfessionalCard(state.profile, false, edit) }
        item { NetworkMetrics(active.size, due.size) }
        if (active.isNotEmpty()) item { NetworkInsightsPanel(state.contacts) }
        if (active.isNotEmpty()) {
            item {
                FilledTonalButton(
                    onClick = intelligence,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(EidoTokens.Compact)
                ) {
                    Icon(Icons.Outlined.TravelExplore, null)
                    Spacer(Modifier.width(EidoTokens.Compact))
                    Text(stringResource(R.string.intelligence_title))
                }
            }
        }
        if (active.isEmpty()) item { EmptyNetwork(scan) }
        if (due.isNotEmpty()) {
            item {
                Text(stringResource(R.string.followups_count, due.size), style = MaterialTheme.typography.titleLarge)
            }
            items(due.take(3), key = { "due-${it.id}" }) { ContactTile(it) { detail(it.id) } }
        }
        if (active.isNotEmpty()) {
            item {
                Text(stringResource(R.string.recent_contacts), style = MaterialTheme.typography.titleLarge)
            }
        }
        items(active.sortedByDescending { it.createdAt }.take(5), key = { it.id }) { ContactTile(it) { detail(it.id) } }
    }
}

/**
 * Explains the empty network and exposes contact-creation callbacks.
 */
@Composable private fun EmptyNetwork(action: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(EidoTokens.Small)) {
        EidoEmptyState(R.string.no_contacts, R.string.empty_network_help)
        OutlinedButton(onClick = action) { Text(stringResource(R.string.scan)) }
    }
}

/**
 * Renders a compact actionable contact summary using the shared contact-card component.
 */
@Composable fun ContactTile(contact: Contact, onClick: () -> Unit) = EidoContactCard(contact, onClick)

/**
 * Renders searchable contact results, filters and empty recovery controls; the parent owns persistent
 * records.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun NetworkScreen(
    contacts: List<Contact>,
    add: () -> Unit,
    detail: (String) -> Unit,
    selected: Set<String>,
    select: (Set<String>) -> Unit,
    compare: () -> Unit,
    search: (Boolean) -> Unit = { compare() }
) {
    var query by rememberSaveable { mutableStateOf("") }
    var tag by rememberSaveable { mutableStateOf("") }
    var archived by rememberSaveable { mutableStateOf(false) }
    var sort by rememberSaveable { mutableIntStateOf(0) }
    var filters by rememberSaveable { mutableStateOf(false) }
    var selecting by rememberSaveable { mutableStateOf(false) }
    val prepared by androidx.compose.runtime.produceState<List<Contact>?>(
        null,
        contacts,
        query,
        tag,
        archived,
        sort
    ) {
        value = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
            contacts.filter {
                it.archived == archived &&
                    (
                        query.isBlank() ||
                            normalize(
                                "${it.name} ${it.company} ${it.role} ${it.facts.joinToString { f ->
                                    f.value
                                }}"
                            ).contains(normalize(query))
                        ) &&
                    (
                        tag.isBlank() ||
                            it.facts.any { f -> f.field == Field.TAG && normalize(f.value).contains(normalize(tag)) }
                        )
            }.let { list ->
                when (sort) {
                    1 -> list.sortedByDescending { it.createdAt }

                    2 -> list.sortedBy {
                        it.followUp
                            ?: Long.MAX_VALUE
                    }

                    else -> list.sortedBy { normalize(it.name) }
                }
            }
        }
    }
    val filtered = prepared
    if (filtered == null) {
        androidx.compose.material3.LinearProgressIndicator(Modifier.fillMaxWidth())
        return
    }
    LazyColumn(
        Modifier.testTag("network-list"),
        contentPadding = PaddingValues(EidoTokens.Page),
        verticalArrangement = Arrangement.spacedBy(EidoTokens.Small)
    ) {
        item {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                PageHeading(R.string.network, R.string.network_intro, Modifier.weight(1f))
                FilledTonalIconButton(onClick = add, shape = RoundedCornerShape(EidoTokens.Compact)) {
                    Icon(Icons.Outlined.Add, stringResource(R.string.add_contact))
                }
            }
        }
        item { SearchModeChoice(null, search) }
        item { EidoSearchBar(query, { query = it }, { filters = true }, tag.isNotBlank() || archived || sort != 0) }
        item {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    stringResource(R.string.professional_count, filtered.size),
                    Modifier.weight(1f),
                    style = MaterialTheme.typography.bodySmall,
                    color = EidoTokens.Silver
                )
                TextButton(onClick = { filters = true }) {
                    Text(
                        stringResource(listOf(R.string.sort_name, R.string.sort_recent, R.string.sort_followup)[sort]),
                        style = MaterialTheme.typography.labelMedium
                    )
                    Icon(Icons.Outlined.ExpandMore, null)
                }
            }
        }
        if (tag.isNotBlank() || archived ||
            sort != 0
        ) {
            item {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        stringResource(R.string.active_filters),
                        Modifier.weight(1f),
                        style = MaterialTheme.typography.labelMedium,
                        color = EidoTokens.EidoAccent
                    )
                    TextButton(onClick = {
                        tag = ""
                        archived = false
                        sort = 0
                    }) { Text(stringResource(R.string.reset_filters), style = MaterialTheme.typography.labelMedium) }
                }
            }
        }
        if (selecting) {
            item {
                Row {
                    TextButton(onClick = {
                        selecting = false
                        select(emptySet())
                    }) { Text(stringResource(R.string.cancel)) }
                    Button(
                        onClick = compare,
                        enabled =
                            selected.size >= 2
                    ) { Text(stringResource(R.string.compare, selected.size)) }
                }
            }
        }
        items(filtered, key = { it.id }) { contact ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (selecting) {
                    Checkbox(checked = contact.id in selected, onCheckedChange = {
                        select(
                            if (it) {
                                (
                                    selected +
                                        contact.id
                                    ).take(5).toSet()
                            } else {
                                selected - contact.id
                            }
                        )
                    })
                }
                Box(Modifier.weight(1f)) { ContactTile(contact) { detail(contact.id) } }
            }
        }
        if (filtered.isEmpty()) {
            item {
                EidoEmptyState(
                    if (contacts.isEmpty()) R.string.no_contacts else R.string.no_match,
                    if (contacts.isEmpty()) R.string.empty_network_help else R.string.empty_search_help
                )
                Button(onClick = {
                    if (contacts.isEmpty()) {
                        add()
                    } else {
                        query = ""
                        tag = ""
                        archived = false
                        sort = 0
                    }
                }, modifier = Modifier.fillMaxWidth()) {
                    Text(
                        stringResource(if (contacts.isEmpty()) R.string.add_contact else R.string.clear_search_filters)
                    )
                }
            }
        }
    }
    if (filters) {
        ModalBottomSheet(onDismissRequest = {
            filters = false
        }, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)) {
            Column(Modifier.verticalScroll(rememberScrollState()).imePadding().padding(EidoTokens.Page)) {
                EidoSectionHeader(R.string.filters)
                Input(tag, { tag = it }, R.string.filter_tag)
                listOf(R.string.sort_name, R.string.sort_recent, R.string.sort_followup).forEachIndexed {
                        index,
                        label
                    ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(sort == index, onClick = { sort = index })
                        TextButton(onClick = { sort = index }) { Text(stringResource(label)) }
                    }
                }
                Toggle(R.string.show_archived, archived) { archived = it }
                TextButton(onClick = {
                    filters = false
                    selecting = true
                }) { Text(stringResource(R.string.selection_mode)) }
                TextButton(onClick = {
                    tag = ""
                    archived = false
                    sort = 0
                }) { Text(stringResource(R.string.reset_filters)) }
                Button(onClick = {
                    filters = false
                }, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.confirm)) }
            }
        }
    }
}

/**
 * Coordinates the assistant entry surface, criteria and conversation controls from the supplied owner
 * state.
 */
@Composable internal fun IntelligenceScreen(
    state: NetworkState,
    selected: Set<String>,
    search: (String, String, String, String, String) -> Unit,
    detail: (String) -> Unit,
    clear: () -> Unit
) {
    var query by rememberSaveable { mutableStateOf("") }
    var skill by rememberSaveable { mutableStateOf("") }
    var certification by rememberSaveable { mutableStateOf("") }
    var language by rememberSaveable { mutableStateOf("") }
    var country by rememberSaveable { mutableStateOf("") }
    val request = SearchRequests.manual(query, skill, certification, language, country)
    LazyColumn(
        contentPadding = PaddingValues(EidoTokens.Page),
        verticalArrangement = Arrangement.spacedBy(EidoTokens.Space)
    ) {
        item { Text(stringResource(R.string.intelligence_title), style = MaterialTheme.typography.headlineLarge) }
        if (selected.isNotEmpty()) {
            item {
                AssistChip(onClick = clear, label = {
                    Text(stringResource(R.string.compare, selected.size))
                }, trailingIcon = { Icon(Icons.Outlined.Close, stringResource(R.string.cancel)) })
            }
        }
        item {
            EidoComposer(
                query,
                { query = it },
                { search(query, skill, certification, language, country) },
                enabled =
                    !state.busy &&
                        (
                            selected.size >= 2 ||
                                listOf(query, skill, certification, language, country).any(String::isNotBlank)
                            ),
                hint = R.string.objective,
                sendLabel = R.string.search
            )
            Disclosure(R.string.filters) {
                Input(skill, { skill = it }, R.string.required_skill)
                Input(certification, {
                    certification =
                        it
                }, R.string.required_certification)
                Input(language, { language = it }, R.string.required_language)
                Input(country, {
                    country =
                        it
                }, R.string.required_country)
            }
        }
        if (selected.size >= ProfessionalAnalysis.COMPARISON_MIN) {
            item {
                ComparisonMatrix(
                    state.contacts.filter { it.id in selected && !it.archived },
                    request,
                    detail
                )
            }
        }
        if (state.searched && state.results.isEmpty()) item { Text(stringResource(R.string.no_results)) }
        items(state.results, key = {
            it.contact.id
        }) { result ->
            EidoIntelligenceResult(result.contact, result, detail)
            result.request?.let { MatchCoverage(NetworkingIntelligenceEngine().evidence(result.contact, it)) }
        }
    }
}

/**
 * Renders a labeled text control and forwards edits; validation and persistence belong to its caller.
 */
@Composable fun Input(value: String, change: (String) -> Unit, label: Int, enabled: Boolean = true) {
    OutlinedTextField(
        value = value,
        enabled = enabled,
        keyboardOptions = inputKeyboard(label),
        singleLine = singleLineInput(label),
        onValueChange = {
            change(it.take(Limits.TEXT))
        },
        label = {
            Text(stringResource(label))
        },
        modifier = Modifier.fillMaxWidth().padding(
            vertical = EidoTokens.Tiny
        ),
        shape = RoundedCornerShape(EidoTokens.Small)
    )
}

/**
 * Makes the labeled setting row one toggle action so tapping the switch cannot apply the change twice.
 */
@Composable fun Toggle(label: Int, checked: Boolean, change: (Boolean) -> Unit) {
    Row(
        Modifier.fillMaxWidth().heightIn(min = EidoTokens.TouchTarget)
            .toggleable(value = checked, role = Role.Switch, onValueChange = change)
            .padding(vertical = EidoTokens.Tiny),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(EidoTokens.Small)
    ) {
        Text(stringResource(label), Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = null)
    }
}
