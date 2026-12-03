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

private const val INTELLIGENCE_TAB = 3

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
    val intelligence: IntelligenceViewModel = LocalIntelligenceModel.current ?: viewModel()
    IntelligenceStartup(intelligence, vm.settings)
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
    val session = LocalIntelligenceSession.current
    session?.let {
        val requested by it.openRequested.collectAsStateWithLifecycle()
        LaunchedEffect(requested) {
            if (requested) {
                tab = INTELLIGENCE_TAB
                detailId = null
                settings = false
                advanced = false
                it.consumeOpen()
            }
        }
    }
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
                IncomingFiles.consumed(it)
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
            IntelligenceTaskBar(intelligence) {
                tab = INTELLIGENCE_TAB
                detailId = null
                settings = false
                advanced = false
            }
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
                    }, { tab = 2 }, { tab = INTELLIGENCE_TAB }, { detailId = it })

                    tab == 1 -> NetworkScreen(state.contacts, { adding = true }, { detailId = it }, comparison, {
                        comparison =
                            it
                    }, { tab = INTELLIGENCE_TAB })

                    tab == 2 -> ScannerScreen(
                        { vm.preview(it) },
                        { importFile(false) },
                        vm::error,
                        state.imported != null
                    )

                    tab == INTELLIGENCE_TAB -> IntelligenceChatScreen(detail = {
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
            Text(stringResource(state.failure?.message ?: R.string.error))
        }, confirmButton = { TextButton(onClick = vm::dismissError) { Text(stringResource(R.string.dismiss)) } })
    }
}
