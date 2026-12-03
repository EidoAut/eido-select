package com.eido.select.ui

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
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
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.eido.select.R
import com.eido.select.domain.*
import com.eido.select.integrations.*
import java.time.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

fun fieldLabel(field: Field) = when (field) {
    Field.SKILL -> R.string.field_skill
    Field.SERVICE -> R.string.field_service
    Field.INDUSTRY -> R.string.field_industry
    Field.COUNTRY -> R.string.field_country
    Field.CITY -> R.string.field_city
    Field.MARKET -> R.string.field_market
    Field.LANGUAGE -> R.string.field_language
    Field.CERTIFICATION -> R.string.field_certification
    Field.TAG -> R.string.field_tag
    Field.PRODUCT -> R.string.field_product
    Field.INTEREST -> R.string.field_interest
    Field.COLLABORATION -> R.string.field_collaboration
    Field.AVAILABILITY -> R.string.field_availability
}
val basicLabels = linkedMapOf(
    "name" to R.string.name,
    "role" to R.string.role,
    "company" to R.string.company,
    "description" to R.string.description,
    "email" to R.string.email,
    "phone" to R.string.phone,
    "website" to R.string.website,
    "linkedIn" to R.string.linkedin
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EidoApp(vm: NetworkViewModel) {
    val state by vm.state.collectAsStateWithLifecycle()
    val intelligence: IntelligenceViewModel = viewModel()
    val destinationState = rememberSaveableStateHolder()
    val matchFlow = remember(intelligence) { intelligence.state.map { it.matches }.distinctUntilChanged() }
    val intelligenceMatches by matchFlow.collectAsStateWithLifecycle(initialValue = emptyList())
    var tab by rememberSaveable { mutableIntStateOf(0) }
    var advanced by rememberSaveable { mutableStateOf(false) }
    var adding by rememberSaveable { mutableStateOf(false) }
    var numberMatches by remember { mutableStateOf<List<Contact>>(emptyList()) }
    var phoneAdding by rememberSaveable { mutableStateOf(false) }
    var phoneNumber by rememberSaveable { mutableStateOf("") }
    var region by rememberSaveable { mutableStateOf(java.util.Locale.getDefault().country) }
    var settings by rememberSaveable { mutableStateOf(false) }
    var editing by remember { mutableStateOf<Contact?>(null) }
    var editingProfile by remember { mutableStateOf(false) }
    var detailId by rememberSaveable { mutableStateOf<String?>(null) }
    var comparison by remember { mutableStateOf(setOf<String>()) }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var exportKind by remember { mutableStateOf("backup") }
    var restore by remember { mutableStateOf(false) }
    var backupDialog by remember { mutableStateOf(false) }
    var password by remember { mutableStateOf("") }
    var repeated by remember { mutableStateOf("") }
    var exportPassword by remember { mutableStateOf<CharArray?>(null) }
    var encryptedImport by remember { mutableStateOf<ByteArray?>(null) }
    var permissionInfo by remember { mutableStateOf(false) }
    var permissionLookup by remember { mutableStateOf(false) }
    fun receive(uri: Uri, restoring: Boolean) {
        scope.launch {
            try {
                val bytes = withContext(Dispatchers.IO) { LocalImages.read(context, uri) }
                if (BackupCipher.isEncrypted(bytes)) {
                    encryptedImport = bytes
                    password = ""
                } else {
                    val text =
                        withContext(Dispatchers.IO) {
                            if (context.contentResolver.getType(uri)?.startsWith("image/") ==
                                true
                            ) {
                                LocalImages.qr(bytes)
                            } else {
                                require(bytes.size <= Limits.FILE_BYTES)
                                bytes.toString(Charsets.UTF_8)
                            }
                        }
                    vm.preview(text, restoring)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                vm.error()
            }
        }
    }
    val incoming by IncomingFiles.pending.collectAsStateWithLifecycle()
    val appUnlocked = LocalAppUnlocked.current
    LaunchedEffect(incoming, appUnlocked) {
        if (appUnlocked) {
            incoming?.let {
                receive(it, false)
                IncomingFiles.pending.value =
                    null
            }
        }
    }
    val importer =
        rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
            uri?.let { receive(it, restore) }
        }
    val exporter =
        rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/octet-stream")) { uri ->
            val secret = exportPassword
            exportPassword = null
            if (uri == null) {
                secret?.fill('\u0000')
            } else {
                scope.launch {
                    try {
                        withContext(Dispatchers.IO) {
                            val profile = state.profile
                            val bytes = when (exportKind) {
                                "csv" -> vm.exportCsv().toByteArray()
                                "card" -> CardCodec.enriched(requireNotNull(profile)).toByteArray()
                                "png" -> CardImages.png(context, requireNotNull(profile))
                                else -> BackupCipher.encrypt(vm.exportBackup().toByteArray(), requireNotNull(secret))
                            }
                            requireNotNull(context.contentResolver.openOutputStream(uri, "wt")).use { it.write(bytes) }
                        }
                    } catch (
                        e: CancellationException
                    ) {
                        throw e
                    } catch (_: Exception) {
                        vm.error()
                    } finally {
                        secret?.fill('\u0000')
                    }
                }
            }
        }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickContact()) { uri ->
        if (uri != null) {
            scope.launch {
                try {
                    val contact = withContext(Dispatchers.IO) { AndroidContacts.selected(context, uri) }
                    if (contact !=
                        null
                    ) {
                        vm.preview(CardCodec.backup(Archive(contacts = listOf(contact))))
                    } else {
                        vm.error()
                    }
                } catch (e: CancellationException) {
                    throw e
                } catch (_: Exception) {
                    vm.error()
                }
            }
        }
    }
    fun lookupNumber() {
        scope.launch {
            try {
                val contacts = withContext(Dispatchers.IO) { AndroidContacts.number(context, phoneNumber) }
                vm.preview(
                    CardCodec.backup(
                        Archive(
                            contacts = contacts.ifEmpty {
                                listOf(Contact(name = phoneNumber, phone = phoneNumber))
                            }
                        )
                    )
                )
                phoneAdding = false
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                vm.error()
            }
        }
    }
    val contactsPermission =
        rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { allowed ->
            if (allowed) {
                if (permissionLookup) lookupNumber() else picker.launch(null)
            } else {
                vm.error()
            }
        }
    fun pickContact(lookup: Boolean = false) {
        permissionLookup = lookup
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.READ_CONTACTS) ==
            PackageManager.PERMISSION_GRANTED
        ) {
            if (lookup) lookupNumber() else picker.launch(null)
        } else {
            permissionInfo =
                true
        }
    }
    fun importFile(isRestore: Boolean) {
        restore = isRestore
        importer.launch(arrayOf("*/*"))
    }
    fun export(kind: String, filename: String) {
        exportKind = kind
        exporter.launch(filename)
    }
    fun editProfile() {
        editingProfile = true
        editing = state.profile ?: Contact(name = "")
    }
    BackHandler((settings || advanced || detailId != null) && editing == null) {
        when {
            detailId != null ->
                detailId =
                    null

            advanced -> advanced = false

            else -> settings = false
        }
    }
    Scaffold(
        topBar = {
            EidoTopAppBar(
                back = if (settings || advanced ||
                    detailId != null
                ) {
                    (
                        {
                            if (detailId !=
                                null
                            ) {
                                detailId = null
                            } else if (advanced) {
                                advanced = false
                            } else {
                                settings = false
                            }
                        }
                        )
                } else {
                    null
                },
                settings = if (!settings &&
                    !advanced
                ) {
                    (
                        {
                            settings = true
                            detailId = null
                        }
                        )
                } else {
                    null
                }
            )
        },
        bottomBar = { if (!settings && !advanced && detailId == null) EidoNavigation(tab) { tab = it } }
    ) { padding ->
        Column(Modifier.padding(padding).fillMaxSize()) {
            if (state.demo) {
                Text(
                    stringResource(R.string.demo_active),
                    Modifier.fillMaxWidth().background(EidoTokens.Graphite).padding(EidoTokens.Compact),
                    style = MaterialTheme.typography.labelSmall
                )
            }
            if (state.busy) LinearProgressIndicator(Modifier.fillMaxWidth())
            val selected = state.contacts.firstOrNull { it.id == detailId }
            val route = when {
                advanced -> "advanced"
                settings -> "settings"
                selected != null -> "detail-${selected.id}"
                else -> "tab-$tab"
            }
            val keyboard = LocalSoftwareKeyboardController.current
            val focus = LocalFocusManager.current
            LaunchedEffect(route) {
                focus.clearFocus()
                keyboard?.hide()
            }
            destinationState.SaveableStateProvider(route) {
                when {
                    advanced -> IntelligenceChatScreen(detail = {
                        detailId = it
                    }, conventional = {}, advanced = true, vm = intelligence)

                    settings -> SettingsScreen(state, vm, { importFile(false) }, { importFile(true) }, {
                        password = ""
                        repeated =
                            ""
                        backupDialog = true
                    }, { export("csv", "eido-contacts.csv") }, { pickContact() }, { advanced = true }, ::editProfile)

                    selected != null -> DetailScreen(
                        selected,
                        state,
                        vm,
                        {
                            editingProfile = false
                            editing = selected
                        },
                        {
                            detailId =
                                null
                        },
                        (state.results + intelligenceMatches).firstOrNull {
                            it.contact.id == selected.id &&
                                it.contact.facts == selected.facts
                        }
                    )

                    tab == 0 -> OverviewScreen(state, {
                        if (state.profile ==
                            null
                        ) {
                            editProfile()
                        } else {
                            tab = 4
                        }
                    }, { tab = 2 }, { tab = 3 }, { detailId = it })

                    tab == 1 -> NetworkScreen(state.contacts, { adding = true }, { detailId = it }, comparison, {
                        comparison =
                            it
                    }, { tab = 3 })

                    tab == 2 -> ScannerScreen(
                        { vm.preview(it) },
                        { importFile(false) },
                        vm::error,
                        state.imported != null
                    )

                    tab == 3 -> IntelligenceChatScreen(detail = {
                        detailId = it
                    }, forceConventional = comparison.isNotEmpty(), conventional = {
                        IntelligenceScreen(state, comparison, { q, s, c, l, country ->
                            vm.search(q, s, c, l, country, comparison)
                        }, {
                            detailId =
                                it
                        }, { comparison = emptySet() })
                    })

                    else -> CardScreen(state.profile, ::editProfile, { contact ->
                        scope.launch {
                            try {
                                withContext(Dispatchers.IO) { CardImages.share(context, contact) }
                            } catch (e: java.io.IOException) {
                                vm.error()
                            } catch (e: IllegalArgumentException) {
                                vm.error()
                            }
                        }
                    }, { export("card", "eido-card.json") }, { export("png", "eido-card.png") })
                }
            }
        }
    }
    if (adding) {
        ModalBottomSheet(onDismissRequest = { adding = false }) {
            listOf(
                R.string.add_manual to {
                    editingProfile = false
                    editing = Contact(name = "")
                },
                R.string.import_android to { pickContact() },
                R.string.add_phone to { phoneAdding = true },
                R.string.scan to {
                    tab = 2
                },
                R.string.import_file to { importFile(false) }
            ).forEach { (label, action) ->
                TextButton(onClick = {
                    adding =
                        false
                    action()
                }, modifier = Modifier.fillMaxWidth()) { Text(stringResource(label)) }
            }
            Spacer(Modifier.height(EidoTokens.Large))
        }
    }
    if (phoneAdding) {
        AlertDialog(onDismissRequest = {
            phoneAdding = false
        }, title = { Text(stringResource(R.string.add_phone)) }, text = {
            Column {
                Input(phoneNumber, {
                    phoneNumber =
                        it.take(100)
                }, R.string.phone)
                Input(region, { region = it.take(2).uppercase() }, R.string.phone_region)
                if (phoneNumber.isNotBlank() &&
                    PhoneNumbers.normalize(phoneNumber, region) == null
                ) {
                    Text(stringResource(R.string.phone_invalid))
                }
                TextButton(
                    enabled =
                        PhoneNumbers.normalize(phoneNumber, region) != null,
                    onClick = {
                        phoneNumber =
                            PhoneNumbers.normalize(phoneNumber, region)!!
                        pickContact(true)
                    }
                ) { Text(stringResource(R.string.lookup_phone)) }
            }
        }, confirmButton = {
            TextButton(
                enabled =
                    PhoneNumbers.normalize(phoneNumber, region) != null,
                onClick = {
                    val number = PhoneNumbers.normalize(phoneNumber, region)!!
                    val found = state.contacts.filter { c ->
                        (
                            listOf(c.phone) +
                                c.phones
                            ).any { PhoneNumbers.matches(it, number, region) }
                    }
                    if (found.size ==
                        1
                    ) {
                        detailId = found.single().id
                    } else if (found.size >
                        1
                    ) {
                        numberMatches = found
                    } else {
                        editingProfile = false
                        editing =
                            Contact(name = "", phone = number)
                    }
                    phoneAdding = false
                }
            ) { Text(stringResource(R.string.confirm)) }
        }, dismissButton = {
            TextButton(onClick = {
                phoneAdding =
                    false
            }) { Text(stringResource(R.string.cancel)) }
        })
    }
    if (numberMatches.isNotEmpty()) {
        ModalBottomSheet(onDismissRequest = { numberMatches = emptyList() }) {
            numberMatches.forEach { contact ->
                TextButton(onClick = {
                    detailId =
                        contact.id
                    numberMatches = emptyList()
                }, modifier = Modifier.fillMaxWidth()) { Text(contact.name) }
            }
        }
    }
    if (permissionInfo) {
        AlertDialog(onDismissRequest = {
            permissionInfo = false
        }, text = { Text(stringResource(R.string.contacts_permission_help)) }, confirmButton = {
            TextButton(onClick = {
                permissionInfo =
                    false
                contactsPermission.launch(Manifest.permission.READ_CONTACTS)
            }) { Text(stringResource(R.string.contacts_permission)) }
        }, dismissButton = {
            TextButton(onClick = {
                permissionInfo =
                    false
            }) { Text(stringResource(R.string.cancel)) }
        })
    }
    if (appUnlocked &&
        (backupDialog || encryptedImport != null)
    ) {
        AlertDialog(onDismissRequest = {
            backupDialog = false
            encryptedImport =
                null
            password = ""
            repeated = ""
        }, title = { Text(stringResource(if (backupDialog) R.string.backup else R.string.backup_open)) }, text = {
            Column {
                Text(stringResource(R.string.backup_help))
                OutlinedTextField(password, {
                    password =
                        it.take(256)
                }, label = {
                    Text(stringResource(R.string.backup_password))
                }, visualTransformation = PasswordVisualTransformation())
                if (backupDialog) {
                    OutlinedTextField(repeated, {
                        repeated =
                            it.take(256)
                    }, label = {
                        Text(stringResource(R.string.backup_confirm))
                    }, visualTransformation = PasswordVisualTransformation())
                }
            }
        }, confirmButton = {
            TextButton(
                enabled =
                    password.length >= 10 && (!backupDialog || password == repeated),
                onClick = {
                    val secret = password.toCharArray()
                    password = ""
                    repeated = ""
                    if (backupDialog) {
                        backupDialog = false
                        exportPassword = secret
                        export("backup", "eido-backup.eidobak")
                    } else {
                        val data = encryptedImport!!
                        encryptedImport = null
                        scope.launch {
                            try {
                                val text = withContext(Dispatchers.IO) {
                                    BackupCipher.decrypt(data, secret).toString(Charsets.UTF_8)
                                }
                                vm.preview(text, true)
                            } catch (
                                e: CancellationException
                            ) {
                                throw e
                            } catch (_: Exception) {
                                vm.error()
                            } finally {
                                secret.fill('\u0000')
                            }
                        }
                    }
                }
            ) { Text(stringResource(R.string.confirm)) }
        }, dismissButton = {
            TextButton(onClick = {
                backupDialog = false
                encryptedImport =
                    null
                password = ""
                repeated = ""
            }) { Text(stringResource(R.string.cancel)) }
        })
    }
    editing?.let { contact ->
        ProfileEditor(contact, editingProfile, { editing = null }) { changed ->
            vm.save(changed, editingProfile)
            editing =
                null
        }
    }
    state.imported?.takeIf { appUnlocked }?.let { archive ->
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
                archive.contacts.take(50).forEach {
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
    if (appUnlocked &&
        state.error
    ) {
        AlertDialog(onDismissRequest = vm::dismissError, text = {
            Text(stringResource(R.string.error))
        }, confirmButton = { TextButton(onClick = vm::dismissError) { Text(stringResource(R.string.dismiss)) } })
    }
}

@Composable private fun OverviewScreen(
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
        item { Text(stringResource(R.string.overview), style = MaterialTheme.typography.headlineLarge) }
        item { ProfessionalCard(state.profile, false, edit) }
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(EidoTokens.Section)) {
                Column(Modifier.weight(1f)) {
                    Text(active.size.toString(), style = MaterialTheme.typography.headlineLarge)
                    Text(
                        stringResource(R.string.network),
                        style = MaterialTheme.typography.bodySmall,
                        color = EidoTokens.Silver
                    )
                }
                Column(Modifier.weight(1f)) {
                    Text(due.size.toString(), style = MaterialTheme.typography.headlineLarge)
                    Text(
                        stringResource(R.string.pending_followups),
                        style = MaterialTheme.typography.bodySmall,
                        color = EidoTokens.Silver
                    )
                }
            }
        }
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

@Composable private fun EmptyNetwork(action: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(EidoTokens.Small)) {
        Text(stringResource(R.string.no_contacts), style = MaterialTheme.typography.titleLarge)
        OutlinedButton(onClick = action) { Text(stringResource(R.string.scan)) }
    }
}

@Composable fun ContactTile(contact: Contact, onClick: () -> Unit) = EidoContactCard(contact, onClick)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun NetworkScreen(
    contacts: List<Contact>,
    add: () -> Unit,
    detail: (String) -> Unit,
    selected: Set<String>,
    select: (Set<String>) -> Unit,
    compare: () -> Unit
) {
    var query by rememberSaveable { mutableStateOf("") }
    var tag by rememberSaveable { mutableStateOf("") }
    var archived by rememberSaveable { mutableStateOf(false) }
    var sort by rememberSaveable { mutableIntStateOf(0) }
    var filters by rememberSaveable { mutableStateOf(false) }
    var selecting by rememberSaveable { mutableStateOf(false) }
    val filtered = remember(contacts, query, tag, archived, sort) {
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
    LazyColumn(
        Modifier.testTag("network-list"),
        contentPadding = PaddingValues(EidoTokens.Page),
        verticalArrangement = Arrangement.spacedBy(EidoTokens.Tiny)
    ) {
        item {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    stringResource(R.string.network),
                    Modifier.weight(1f),
                    style = MaterialTheme.typography.headlineLarge
                )
                FilledTonalIconButton(onClick = add, shape = RoundedCornerShape(EidoTokens.Compact)) {
                    Icon(Icons.Outlined.Add, stringResource(R.string.add_contact))
                }
            }
        }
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
                EidoEmptyState(if (contacts.isEmpty()) R.string.no_contacts else R.string.no_match)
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

@Composable private fun IntelligenceScreen(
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
        if (state.searched && state.results.isEmpty()) item { Text(stringResource(R.string.no_results)) }
        items(state.results, key = {
            it.contact.id
        }) { result -> EidoIntelligenceResult(result.contact, result, detail) }
    }
}

@Composable fun Input(value: String, change: (String) -> Unit, label: Int) {
    OutlinedTextField(
        value = value,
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

@Composable fun Toggle(label: Int, checked: Boolean, change: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(stringResource(label), Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = change)
    }
}
