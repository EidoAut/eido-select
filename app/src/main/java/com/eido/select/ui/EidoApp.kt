package com.eido.select.ui

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.ContactsContract
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.eido.select.R
import com.eido.select.domain.*
import com.eido.select.integrations.*
import kotlinx.coroutines.*
import java.time.*

fun fieldLabel(field: Field) = when (field) {
    Field.SKILL -> R.string.field_skill; Field.SERVICE -> R.string.field_service; Field.INDUSTRY -> R.string.field_industry
    Field.COUNTRY -> R.string.field_country; Field.CITY -> R.string.field_city; Field.MARKET -> R.string.field_market
    Field.LANGUAGE -> R.string.field_language; Field.CERTIFICATION -> R.string.field_certification; Field.TAG -> R.string.field_tag
    Field.PRODUCT -> R.string.field_product; Field.INTEREST -> R.string.field_interest; Field.COLLABORATION -> R.string.field_collaboration; Field.AVAILABILITY -> R.string.field_availability
}
val basicLabels = linkedMapOf("name" to R.string.name, "role" to R.string.role, "company" to R.string.company, "description" to R.string.description, "email" to R.string.email, "phone" to R.string.phone, "website" to R.string.website, "linkedIn" to R.string.linkedin)

@OptIn(ExperimentalMaterial3Api::class)
@Composable fun EidoApp(vm: NetworkViewModel) {
    val state by vm.state.collectAsStateWithLifecycle()
    var tab by rememberSaveable { mutableIntStateOf(0) }
    var settings by rememberSaveable { mutableStateOf(false) }
    var editing by remember { mutableStateOf<Contact?>(null) }
    var editingProfile by remember { mutableStateOf(false) }
    var detailId by rememberSaveable { mutableStateOf<String?>(null) }
    var comparison by remember { mutableStateOf(setOf<String>()) }
    val context = LocalContext.current; val scope = rememberCoroutineScope()
    val brand = stringResource(R.string.brand)
    var exportKind by remember { mutableStateOf("backup") }; var restore by remember { mutableStateOf(false) }
    val importer = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) scope.launch {
            try { val text = withContext(Dispatchers.IO) { requireNotNull(context.contentResolver.openInputStream(uri)).use { it.readCardText() } }; vm.preview(text, restore) }
            catch (e: java.io.IOException) { vm.error() } catch (e: IllegalArgumentException) { vm.error() } catch (e: SecurityException) { vm.error() }
        }
    }
    val exporter = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/octet-stream")) { uri ->
        if (uri != null) scope.launch {
            try { withContext(Dispatchers.IO) {
                val profile = state.profile
                val bytes = when (exportKind) {
                    "csv" -> vm.exportCsv().toByteArray(); "card" -> CardCodec.enriched(requireNotNull(profile)).toByteArray()
                    "png" -> CardImages.png(requireNotNull(profile), brand)
                    else -> vm.exportBackup().toByteArray()
                }
                context.contentResolver.openOutputStream(uri, "wt")!!.use { it.write(bytes) }
            } } catch (e: java.io.IOException) { vm.error() } catch (e: IllegalArgumentException) { vm.error() } catch (e: SecurityException) { vm.error() }
        }
    }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickContact()) { uri ->
        if (uri != null) scope.launch { try {
            val contact = withContext(Dispatchers.IO) { context.contentResolver.query(uri, arrayOf(ContactsContract.Contacts.DISPLAY_NAME_PRIMARY), null, null, null)?.use { cursor -> if (cursor.moveToFirst()) Contact(name = cursor.getString(0), source = "android") else null } }
            if (contact != null) vm.preview(CardCodec.backup(Archive(contacts = listOf(contact))))
        } catch (e: SecurityException) { vm.error() } }
    }
    fun importFile(isRestore: Boolean) { restore = isRestore; importer.launch(arrayOf("*/*")) }
    fun export(kind: String, filename: String) { exportKind = kind; exporter.launch(filename) }
    fun editProfile() { editingProfile = true; editing = state.profile ?: Contact(name = "") }
    BackHandler(settings || detailId != null || editing != null) { when { editing != null -> editing = null; detailId != null -> detailId = null; else -> settings = false } }
    Scaffold(
        topBar = { TopAppBar(title = { Column { Text(stringResource(R.string.brand), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold); Text(stringResource(R.string.private_local), style = MaterialTheme.typography.labelSmall, color = EidoTokens.Titanium) } }, navigationIcon = { if (settings || detailId != null) IconButton(onClick = { settings = false; detailId = null }) { Icon(Icons.Outlined.ArrowBack, stringResource(R.string.back)) } }, actions = { IconButton(onClick = { settings = true; detailId = null }) { Icon(Icons.Outlined.Settings, stringResource(R.string.settings)) } }) },
        bottomBar = { if (!settings && detailId == null) NavigationBar(containerColor = EidoTokens.Carbon) {
            val labels = listOf(R.string.overview, R.string.network, R.string.scan, R.string.intelligence, R.string.my_card)
            val icons = listOf(Icons.Outlined.Dashboard, Icons.Outlined.PeopleOutline, Icons.Outlined.QrCodeScanner, Icons.Outlined.TravelExplore, Icons.Outlined.CreditCard)
            labels.forEachIndexed { index, label -> NavigationBarItem(selected = tab == index, onClick = { tab = index }, icon = { Icon(icons[index], stringResource(label)) }, label = { Text(stringResource(label), maxLines = 1, style = MaterialTheme.typography.labelSmall) }) }
        } },
    ) { padding -> Column(Modifier.padding(padding).fillMaxSize()) {
        if (state.demo) Text(stringResource(R.string.demo_active), Modifier.fillMaxWidth().background(EidoTokens.Graphite).padding(8.dp), style = MaterialTheme.typography.labelSmall)
        if (state.busy) LinearProgressIndicator(Modifier.fillMaxWidth())
        val selected = state.contacts.firstOrNull { it.id == detailId }
        when {
            settings -> SettingsScreen(state, vm, { importFile(false) }, { importFile(true) }, { export("backup", "eido-backup.json") }, { export("csv", "eido-contacts.csv") }, { picker.launch(null) })
            selected != null -> DetailScreen(selected, state, vm, { editingProfile = false; editing = selected }, { detailId = null })
            tab == 0 -> OverviewScreen(state, ::editProfile, { tab = 2 }, { tab = 3 }, { detailId = it })
            tab == 1 -> NetworkScreen(state.contacts, { editingProfile = false; editing = Contact(name = "") }, { detailId = it }, comparison, { comparison = it }, { tab = 3 })
            tab == 2 -> ScannerScreen({ vm.preview(it); tab = 1 }, { importFile(false) }, vm::error)
            tab == 3 -> IntelligenceChatScreen(detail = { detailId = it }, conventional = { IntelligenceScreen(state, comparison, { q, s, c, l, country -> vm.search(q, s, c, l, country, comparison) }, { detailId = it }, { comparison = emptySet() }) })
            else -> CardScreen(state.profile, ::editProfile, { contact -> scope.launch { try { withContext(Dispatchers.IO) { CardImages.share(context, contact) } } catch (e: java.io.IOException) { vm.error() } catch (e: IllegalArgumentException) { vm.error() } } }, { export("card", "eido-card.json") }, { export("png", "eido-card.png") })
        }
    } }
    editing?.let { contact -> ProfileEditor(contact, editingProfile, { editing = null }) { changed -> vm.save(changed, editingProfile); editing = null } }
    state.imported?.let { archive ->
        val duplicateCount = archive.contacts.count { Duplicates.find(it, state.contacts).isNotEmpty() }
        AlertDialog(onDismissRequest = vm::cancelImport, title = { Text(stringResource(R.string.import_preview)) }, text = { Column(Modifier.verticalScroll(rememberScrollState()).heightIn(max = 400.dp)) {
            Text(stringResource(R.string.import_count, archive.contacts.size, duplicateCount)); Text(stringResource(if (state.restoring) R.string.restore_warning else R.string.import_help))
            archive.contacts.take(50).forEach { Text(it.name, Modifier.padding(top = 8.dp)); Text(listOf(it.role, it.company, it.email).filter(String::isNotBlank).joinToString(" · "), style = MaterialTheme.typography.bodySmall) }
        } }, confirmButton = { TextButton(onClick = { vm.confirmImport(true) }, enabled = !state.busy) { Text(stringResource(if (state.restoring) R.string.confirm else R.string.merge)) } }, dismissButton = { Row { if (!state.restoring) TextButton(onClick = { vm.confirmImport(false) }) { Text(stringResource(R.string.import_new)) }; TextButton(onClick = vm::cancelImport) { Text(stringResource(R.string.cancel)) } } })
    }
    if (state.error) AlertDialog(onDismissRequest = vm::dismissError, text = { Text(stringResource(R.string.error)) }, confirmButton = { TextButton(onClick = vm::dismissError) { Text(stringResource(R.string.dismiss)) } })
}

@Composable private fun OverviewScreen(state: NetworkState, edit: () -> Unit, scan: () -> Unit, intelligence: () -> Unit, detail: (String) -> Unit) {
    val active = state.contacts.filterNot { it.archived }
    val due = active.filter { it.followUp?.let { date -> date <= System.currentTimeMillis() } == true }
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(20.dp)) {
        item { Text(stringResource(R.string.welcome), style = MaterialTheme.typography.headlineLarge) }
        item { ProfessionalCard(state.profile, false, edit) }
        item { Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) { Text(stringResource(R.string.contacts_count, active.size)); Text(stringResource(R.string.sectors_count, active.flatMap { it.facts }.filter { it.field == Field.INDUSTRY }.map { normalize(it.value) }.distinct().size)) } }
        item { Button(onClick = intelligence, modifier = Modifier.fillMaxWidth()) { Icon(Icons.Outlined.TravelExplore, null); Spacer(Modifier.width(8.dp)); Text(stringResource(R.string.search)) } }
        if (active.isEmpty()) item { EmptyNetwork(scan) }
        if (due.isNotEmpty()) { item { Text(stringResource(R.string.followups_count, due.size), style = MaterialTheme.typography.titleLarge) }; items(due.take(3), key = { "due-${it.id}" }) { ContactTile(it) { detail(it.id) } } }
        if (active.isNotEmpty()) item { Text(stringResource(R.string.recent_contacts), style = MaterialTheme.typography.titleLarge) }
        items(active.sortedByDescending { it.createdAt }.take(5), key = { it.id }) { ContactTile(it) { detail(it.id) } }
        item { Text(stringResource(R.string.tagline), color = EidoTokens.Titanium) }
    }
}
@Composable private fun EmptyNetwork(action: () -> Unit) { Column(verticalArrangement = Arrangement.spacedBy(12.dp)) { Text(stringResource(R.string.empty_network), style = MaterialTheme.typography.titleLarge); Text(stringResource(R.string.empty_help), color = EidoTokens.Silver); OutlinedButton(onClick = action) { Text(stringResource(R.string.scan)) } } }
@Composable fun ContactTile(contact: Contact, onClick: () -> Unit) {
    OutlinedCard(onClick = onClick, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(EidoTokens.Radius)) { Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
        Surface(shape = RoundedCornerShape(14.dp), color = EidoTokens.Graphite) { Text(contact.name.split(' ').take(2).mapNotNull { it.firstOrNull() }.joinToString(""), Modifier.padding(14.dp), fontWeight = FontWeight.SemiBold) }
        Spacer(Modifier.width(14.dp)); Column(Modifier.weight(1f)) { Text(contact.name, fontWeight = FontWeight.SemiBold); Text(contact.role, style = MaterialTheme.typography.bodyMedium, color = EidoTokens.Silver); if (contact.company.isNotBlank()) Text(contact.company, style = MaterialTheme.typography.bodySmall, color = EidoTokens.Titanium) }
        Icon(Icons.Outlined.ChevronRight, null)
    } }
}
@Composable private fun NetworkScreen(contacts: List<Contact>, add: () -> Unit, detail: (String) -> Unit, selected: Set<String>, select: (Set<String>) -> Unit, compare: () -> Unit) {
    var query by rememberSaveable { mutableStateOf("") }; var tag by rememberSaveable { mutableStateOf("") }; var archived by rememberSaveable { mutableStateOf(false) }; var sort by rememberSaveable { mutableIntStateOf(0) }
    val filtered = contacts.filter { it.archived == archived && (query.isBlank() || normalize("${it.name} ${it.company} ${it.role} ${it.facts.joinToString { f -> f.value }}").contains(normalize(query))) && (tag.isBlank() || it.facts.any { f -> f.field == Field.TAG && normalize(f.value).contains(normalize(tag)) }) }.let { list -> when (sort) { 1 -> list.sortedByDescending { it.createdAt }; 2 -> list.sortedBy { it.followUp ?: Long.MAX_VALUE }; else -> list.sortedBy { normalize(it.name) } } }
    LazyColumn(contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) { Text(stringResource(R.string.network), style = MaterialTheme.typography.headlineLarge); FilledTonalIconButton(onClick = add) { Icon(Icons.Outlined.Add, stringResource(R.string.add_contact)) } } }
        item { Input(query, { query = it }, R.string.search_hint); Input(tag, { tag = it }, R.string.filter_tag) }
        item { Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) { listOf(R.string.sort_name, R.string.sort_recent, R.string.sort_followup).forEachIndexed { i, label -> FilterChip(selected = sort == i, onClick = { sort = i }, label = { Text(stringResource(label)) }) } }; Toggle(R.string.show_archived, archived) { archived = it } }
        if (selected.isNotEmpty()) item { Button(onClick = compare) { Text(stringResource(R.string.compare, selected.size)) } }
        items(filtered, key = { it.id }) { contact -> Row(verticalAlignment = Alignment.CenterVertically) { Checkbox(checked = contact.id in selected, onCheckedChange = { select(if (it) (selected + contact.id).take(5).toSet() else selected - contact.id) }); Box(Modifier.weight(1f)) { ContactTile(contact) { detail(contact.id) } } } }
        if (filtered.isEmpty()) item { Text(stringResource(R.string.empty_help)) }
    }
}
@Composable private fun IntelligenceScreen(state: NetworkState, selected: Set<String>, search: (String, String, String, String, String) -> Unit, detail: (String) -> Unit, clear: () -> Unit) {
    var query by rememberSaveable { mutableStateOf("") }; var skill by rememberSaveable { mutableStateOf("") }; var certification by rememberSaveable { mutableStateOf("") }; var language by rememberSaveable { mutableStateOf("") }; var country by rememberSaveable { mutableStateOf("") }
    LazyColumn(contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        item { Text(stringResource(R.string.local_engine), style = MaterialTheme.typography.headlineLarge); Text(stringResource(R.string.engine_help), Modifier.padding(top = 12.dp), color = EidoTokens.Silver) }
        if (selected.isNotEmpty()) item { AssistChip(onClick = clear, label = { Text(stringResource(R.string.compare, selected.size)) }, trailingIcon = { Icon(Icons.Outlined.Close, stringResource(R.string.cancel)) }) }
        item { Input(query, { query = it.take(Limits.QUERY) }, R.string.objective); Input(skill, { skill = it }, R.string.required_skill); Input(certification, { certification = it }, R.string.required_certification); Input(language, { language = it }, R.string.required_language); Input(country, { country = it }, R.string.required_country); Button(onClick = { search(query, skill, certification, language, country) }, enabled = !state.busy && listOf(query, skill, certification, language, country).any(String::isNotBlank), modifier = Modifier.fillMaxWidth().padding(top = 12.dp)) { Text(stringResource(R.string.search)) } }
        if (state.searched && state.results.isEmpty()) item { Text(stringResource(R.string.no_results)) }
        items(state.results, key = { it.contact.id }) { result -> OutlinedCard { Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            ContactTile(result.contact) { detail(result.contact.id) }; Text(stringResource(R.string.score, result.score.toInt()), fontWeight = FontWeight.SemiBold)
            result.matched.forEach { evidence -> Text(evidence.actual + " · " + stringResource(if (evidence.provenance == Provenance.VERIFIED) R.string.verified else R.string.declared), style = MaterialTheme.typography.bodyMedium) }
            if (result.unknown.isNotEmpty()) Text(stringResource(R.string.unknown) + ": " + result.unknown.joinToString())
            if (result.unmet.isNotEmpty()) Text(stringResource(R.string.unmet) + ": " + result.unmet.joinToString())
        } } }
    }
}
@Composable fun Input(value: String, change: (String) -> Unit, label: Int) { OutlinedTextField(value = value, onValueChange = { change(it.take(Limits.TEXT)) }, label = { Text(stringResource(label)) }, modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), shape = RoundedCornerShape(12.dp)) }
@Composable fun Toggle(label: Int, checked: Boolean, change: (Boolean) -> Unit) { Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) { Text(stringResource(label), Modifier.weight(1f)); Switch(checked = checked, onCheckedChange = change) } }
