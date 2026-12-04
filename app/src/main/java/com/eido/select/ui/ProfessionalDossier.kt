package com.eido.select.ui
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.MoreHoriz
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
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
import com.eido.select.domain.NetworkingIntelligenceEngine
import com.eido.select.domain.Provenance
import com.eido.select.domain.Recommendation
import com.eido.select.integrations.CardImages
import java.time.Instant
import java.time.ZoneId
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
@Composable fun DetailScreen(
    contact: Contact,
    state: NetworkState,
    vm: NetworkViewModel,
    edit: () -> Unit,
    deleted: () -> Unit,
    match: Recommendation? = null
) {
    var confirm by remember { mutableStateOf(false) }
    var summary by remember { mutableStateOf("") }
    var kind by remember { mutableStateOf("") }
    var shareError by remember { mutableStateOf(false) }
    var addingInteraction by remember { mutableStateOf(false) }
    var section by rememberSaveable(contact.id) { mutableIntStateOf(0) }
    var operations by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    LaunchedEffect(contact.id) { vm.loadInteractions(contact.id) }
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(EidoTokens.Page),
        verticalArrangement = Arrangement.spacedBy(EidoTokens.Space)
    ) {
        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            ContactAvatar(contact, EidoTokens.AvatarLarge)
            Box {
                IconButton(onClick = {
                    operations = true
                }) { Icon(Icons.Outlined.MoreHoriz, stringResource(R.string.profile_operations)) }
                DropdownMenu(operations, { operations = false }) {
                    DropdownMenuItem(text = { Text(stringResource(R.string.edit)) }, onClick = {
                        operations = false
                        edit()
                    })
                    DropdownMenuItem(text = {
                        Text(stringResource(if (contact.archived) R.string.unarchive else R.string.archive))
                    }, onClick = {
                        operations =
                            false
                        vm.save(contact.copy(archived = !contact.archived))
                    })
                    DropdownMenuItem(text = {
                        Text(stringResource(R.string.delete), color = EidoTokens.Error)
                    }, onClick = {
                        operations =
                            false
                        confirm = true
                    })
                }
            }
        }
        Column(verticalArrangement = Arrangement.spacedBy(EidoTokens.Tiny)) {
            Text(contact.name, style = MaterialTheme.typography.headlineLarge)
            if (contact.role.isNotBlank()) Text(contact.role, style = MaterialTheme.typography.bodyLarge)
            if (contact.company.isNotBlank()) {
                Text(
                    contact.company,
                    style = MaterialTheme.typography.bodyMedium,
                    color = EidoTokens.Silver
                )
            }
        }
        val location = contact.facts.filter {
            it.field in setOf(Field.CITY, Field.COUNTRY)
        }.joinToString(" · ") { it.value }
        if (location.isNotBlank()) Text(location, color = EidoTokens.Silver)
        contact.facts.firstOrNull {
            it.field == Field.AVAILABILITY
        }?.let { Text(it.value, color = EidoTokens.Silver, style = MaterialTheme.typography.labelMedium) }
        Row(
            Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ContactActions(contact, expanded = true)
            IconButton(onClick = {
                scope.launch {
                    try {
                        withContext(Dispatchers.IO) { CardImages.share(context, contact) }
                    } catch (
                        e: CancellationException
                    ) {
                        throw e
                    } catch (_: Exception) {
                        shareError =
                            true
                    }
                }
            }) { Icon(Icons.Outlined.Share, stringResource(R.string.share)) }
        }
        Row(Modifier.fillMaxWidth()) {
            listOf(
                R.string.profile_overview_tab,
                R.string.profile_expertise_tab,
                R.string.profile_activity_tab
            ).forEachIndexed {
                    index,
                    label
                ->
                Tab(
                    selectedContentColor = EidoTokens.EidoAccent,
                    unselectedContentColor = EidoTokens.Silver,
                    selected =
                        section == index,
                    onClick = {
                        section = index
                    },
                    modifier = Modifier.weight(1f).heightIn(min = EidoTokens.TouchTarget)
                ) {
                    Text(
                        stringResource(label),
                        Modifier.padding(horizontal = EidoTokens.Tiny, vertical = EidoTokens.Small),
                        style = MaterialTheme.typography.labelMedium
                    )
                    Box(
                        Modifier.fillMaxWidth().height(EidoTokens.Hairline)
                            .background(if (section == index) EidoTokens.Titanium else EidoTokens.Border)
                    )
                }
            }
        }
        HorizontalDivider(color = EidoTokens.Border)
        if (section == 0) {
            if (contact.description.isNotBlank()) {
                EidoSectionHeader(R.string.profile_overview)
                Text(contact.description)
            }

            ProfileFactSection(
                R.string.profile_experience,
                contact.facts.filter {
                    it.field in
                        setOf(Field.INDUSTRY, Field.SERVICE, Field.MARKET)
                }
            )
            ProfileFactSection(
                R.string.profile_mobility,
                contact.facts.filter {
                    it.field in
                        setOf(Field.CITY, Field.COUNTRY, Field.AVAILABILITY)
                }
            )
            ProfileFactSection(
                R.string.profile_intelligence,
                contact.facts.filter {
                    it.field in
                        setOf(Field.INTEREST, Field.COLLABORATION, Field.TAG)
                }
            )
            match?.let {
                EidoSectionHeader(R.string.intelligence_evidence)
                val evidence = it.request?.let { request ->
                    NetworkingIntelligenceEngine().evidence(it.contact, request)
                }.orEmpty()
                if (evidence.isEmpty()) EidoEvidence(it) else MatchCoverage(evidence)
            }
            val missing = listOf(Field.SKILL, Field.LANGUAGE, Field.AVAILABILITY).filter { field ->
                contact.facts.none {
                    it.field ==
                        field
                }
            }
            if (missing.isNotEmpty()) {
                Disclosure(R.string.known_gaps) {
                    missing.forEach { Text(stringResource(fieldLabel(it)), color = EidoTokens.Silver) }
                }
            }
            val channels = (
                listOf(contact.email, contact.phone, contact.website, contact.linkedIn) + contact.phones +
                    contact.emails +
                    contact.links.map { it.url }
                ).filter(String::isNotBlank).distinct()
            if (channels.isNotEmpty()) Disclosure(R.string.profile_channels) { channels.forEach { Text(it) } }
            if (contact.extraVcard.isNotEmpty()) {
                Disclosure(R.string.extensions) {
                    contact.extraVcard.forEach { Text(it) }
                }
            }
        }
        if (section == 1) {
            CompetencyMatrix(contact)
        }
        if (section == 2) {
            TextButton(onClick = { addingInteraction = true }) {
                Icon(Icons.Outlined.Add, null)
                Text(stringResource(R.string.add_interaction))
            }
            EidoSectionHeader(R.string.profile_relationship)
            Text(stringResource(R.string.relationship_value, contact.relationship), color = EidoTokens.Silver)
            if (contact.metAt.isNotBlank()) Text(stringResource(R.string.met_at) + ": " + contact.metAt)
            contact.followUp?.let { due ->
                Text(
                    stringResource(R.string.followup_date) + " · " +
                        Instant.ofEpochMilli(due).atZone(ZoneId.systemDefault()).toLocalDate()
                )
                OutlinedButton(onClick = {
                    vm.save(contact.copy(followUp = null))
                }) { Text(stringResource(R.string.complete_followup)) }
            }
            Disclosure(R.string.interactions) {
                InteractionTimeline(state.interactions, contact.id)
            }
            if (contact.notes.isNotBlank()) {
                EidoSectionHeader(R.string.profile_private)
                Text(
                    stringResource(R.string.private_notes_help),
                    style = MaterialTheme.typography.bodySmall,
                    color = EidoTokens.Silver
                )
                Text(contact.notes)
            }
        }
    }
    if (confirm &&
        LocalAppUnlocked.current
    ) {
        AlertDialog(onDismissRequest = {
            confirm = false
        }, text = { Text(stringResource(R.string.delete_confirm)) }, confirmButton = {
            TextButton(onClick = {
                vm.delete(contact)
                confirm =
                    false
                deleted()
            }) { Text(stringResource(R.string.delete)) }
        }, dismissButton = {
            TextButton(onClick = {
                confirm =
                    false
            }) { Text(stringResource(R.string.cancel)) }
        })
    }
    if (addingInteraction &&
        LocalAppUnlocked.current
    ) {
        AlertDialog(onDismissRequest = {
            addingInteraction = false
        }, title = { Text(stringResource(R.string.add_interaction)) }, text = {
            Column {
                Input(kind, {
                    kind =
                        it.take(100)
                }, R.string.interaction_kind)
                Input(summary, { summary = it }, R.string.interaction_summary)
            }
        }, confirmButton = {
            TextButton(
                enabled =
                    kind.isNotBlank() && summary.isNotBlank(),
                onClick = {
                    vm.addInteraction(contact.id, kind, summary)
                    summary =
                        ""
                    addingInteraction = false
                }
            ) { Text(stringResource(R.string.save)) }
        }, dismissButton = {
            TextButton(onClick = {
                addingInteraction =
                    false
            }) { Text(stringResource(R.string.cancel)) }
        })
    }
    if (shareError &&
        LocalAppUnlocked.current
    ) {
        AlertDialog(onDismissRequest = {
            shareError = false
        }, text = { Text(stringResource(R.string.error)) }, confirmButton = {
            TextButton(onClick = {
                shareError =
                    false
            }) { Text(stringResource(R.string.dismiss)) }
        })
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun ProfileFactSection(title: Int, facts: List<Fact>) {
    if (facts.isEmpty()) return
    val stacked = LocalDensity.current.fontScale >= EidoTokens.FactTableStackedFontScale
    EidoSectionHeader(title)
    Surface(
        color = EidoTokens.Carbon,
        shape = androidx.compose.foundation.shape.RoundedCornerShape(EidoTokens.RadiusMedium),
        border = androidx.compose.foundation.BorderStroke(EidoTokens.Hairline, EidoTokens.Border)
    ) {
        Column(Modifier.fillMaxWidth()) {
            facts.groupBy { it.field }.entries.forEachIndexed { index, (field, values) ->
                if (index > 0) HorizontalDivider(color = EidoTokens.Border)
                val label: @Composable (
                    Modifier
                ) -> Unit = { modifier ->
                    Text(
                        stringResource(fieldLabel(field)),
                        modifier,
                        style = MaterialTheme.typography.labelLarge,
                        color = EidoTokens.Silver
                    )
                }
                val content: @Composable (
                    Modifier
                ) -> Unit = { modifier ->
                    Column(modifier, verticalArrangement = Arrangement.spacedBy(EidoTokens.Compact)) {
                        values.forEach { Text(it.value, style = MaterialTheme.typography.bodyMedium) }
                    }
                }
                if (stacked) {
                    Column(
                        Modifier.fillMaxWidth().padding(EidoTokens.Small),
                        verticalArrangement = Arrangement.spacedBy(EidoTokens.Compact)
                    ) {
                        label(Modifier)
                        content(Modifier.fillMaxWidth())
                    }
                } else {
                    Row(
                        Modifier.fillMaxWidth().padding(EidoTokens.Small),
                        horizontalArrangement = Arrangement.spacedBy(EidoTokens.Small)
                    ) {
                        label(Modifier.weight(EidoTokens.FactTableLabelWeight))
                        content(Modifier.weight(1f - EidoTokens.FactTableLabelWeight))
                    }
                }
            }
        }
    }
    Disclosure(
        R.string.fact_provenance,
        accessibilityLabel = stringResource(R.string.fact_sources_for, stringResource(title))
    ) {
        facts.groupBy { it.provenance }.forEach { (provenance, items) ->
            Text(
                stringResource(
                    if (provenance ==
                        Provenance.VERIFIED
                    ) {
                        R.string.verified_information
                    } else {
                        R.string.self_reported_information
                    }
                ),
                style = MaterialTheme.typography.labelLarge,
                color = EidoTokens.Silver
            )
            items.forEach { Text(it.value, style = MaterialTheme.typography.bodySmall) }
        }
    }
}
