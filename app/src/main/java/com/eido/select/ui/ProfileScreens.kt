package com.eido.select.ui
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.eido.select.R
import com.eido.select.domain.*
import com.eido.select.integrations.CardImages
import java.time.*
import kotlinx.coroutines.*
@Composable fun ProfileEditor(original: Contact, profile: Boolean, dismiss: () -> Unit, save: (Contact) -> Unit) {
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
                    androidx.compose.foundation.Image(
                        androidx.compose.ui.res.painterResource(R.drawable.eido_logo),
                        stringResource(R.string.eido_logo),
                        Modifier.size(EidoTokens.LogoWidth, EidoTokens.LogoHeight)
                    )
                    TextButton(enabled = valid, onClick = {
                        save(candidate)
                    }) { Text(stringResource(R.string.save)) }
                }
                Column(
                    Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = EidoTokens.Page),
                    verticalArrangement = Arrangement.spacedBy(EidoTokens.Compact)
                ) {
                    Text(
                        stringResource(if (profile) R.string.professional_profile else R.string.profile_edit),
                        style = MaterialTheme.typography.headlineLarge
                    )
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
        }?.let { Text(it.value, color = EidoTokens.Positive, style = MaterialTheme.typography.labelMedium) }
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
                EidoEvidence(it)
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
            ProfileFactSection(
                R.string.profile_competencies,
                contact.facts.filter {
                    it.field in
                        setOf(Field.SKILL, Field.CERTIFICATION, Field.PRODUCT, Field.SERVICE, Field.LANGUAGE)
                }
            )
            if (contact.facts.none {
                    it.field in
                        setOf(Field.SKILL, Field.CERTIFICATION, Field.PRODUCT, Field.SERVICE, Field.LANGUAGE)
                }
            ) {
                Text(stringResource(R.string.no_expertise), color = EidoTokens.Silver)
            }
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
                if (state.interactions.none {
                        it.contactId == contact.id
                    }
                ) {
                    Text(stringResource(R.string.no_interactions))
                }
                state.interactions.filter { it.contactId == contact.id }.forEach {
                    Text(it.kind + " · " + Instant.ofEpochMilli(it.at).atZone(ZoneId.systemDefault()).toLocalDate())
                    Text(it.summary)
                }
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
    Surface(color = EidoTokens.Carbon, shape = MaterialTheme.shapes.medium) {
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
    Disclosure(R.string.fact_provenance) {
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
