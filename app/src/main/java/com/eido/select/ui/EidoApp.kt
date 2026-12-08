/*
 * Copyright (c) 2026 EIDO AUTOMATION S.L.
 * All rights reserved.
 *
 * Purpose: Provide eido app for EIDO Select.
 * Responsibility: Present local application state and coordinate explicit user actions.
 */

package com.eido.select.ui

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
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
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.runtime.toString
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.eido.select.R
import com.eido.select.domain.Archive
import com.eido.select.domain.BackupCipher
import com.eido.select.domain.CardCodec
import com.eido.select.domain.Contact
import com.eido.select.domain.Limits
import com.eido.select.domain.PhoneNumbers
import com.eido.select.domain.StreamingBackup
import com.eido.select.integrations.AndroidContacts
import com.eido.select.integrations.CardImages
import com.eido.select.integrations.IncomingFiles
import com.eido.select.media.LocalImages
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private const val INTELLIGENCE_TAB = 3

/**
 * Composes navigation and modal workflow owners around immutable network state and explicit user
 * actions.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EidoApp(vm: NetworkViewModel) {
    val state by vm.state.collectAsStateWithLifecycle()
    val loader: suspend (String) -> Contact? = remember(vm, state.demo) { { id -> vm.contact(id) } }
    androidx.compose.runtime.CompositionLocalProvider(LocalContactLoader provides loader) { EidoAppContent(vm) }
}

/** Owns navigation while the local record loader remains scoped to the selected store. */
@OptIn(ExperimentalMaterial3Api::class)
// Existing navigation-owner debt moved without expanding its responsibilities; baseline stays unchanged.
@Suppress("LongMethod", "CyclomaticComplexMethod")
@Composable
private fun EidoAppContent(vm: NetworkViewModel) {
    val state by vm.state.collectAsStateWithLifecycle()
    val intelligence: IntelligenceViewModel = LocalIntelligenceModel.current ?: viewModel()
    IntelligenceStartup(intelligence, vm.settings)
    val destinationState = rememberSaveableStateHolder()
    val matchFlow = remember(intelligence) { intelligence.state.map { it.matches }.distinctUntilChanged() }
    val intelligenceMatches by matchFlow.collectAsStateWithLifecycle(initialValue = emptyList())
    var tab by rememberSaveable { mutableIntStateOf(0) }
    var searchFilters by rememberSaveable { mutableStateOf(false) }
    var advanced by rememberSaveable { mutableStateOf(false) }
    var adding by rememberSaveable { mutableStateOf(false) }
    var numberMatches by remember { mutableStateOf<List<Contact>>(emptyList()) }
    var phoneAdding by rememberSaveable { mutableStateOf(false) }
    var phoneNumber by rememberSaveable { mutableStateOf("") }
    var region by rememberSaveable { mutableStateOf(java.util.Locale.getDefault().country) }
    var settings by rememberSaveable { mutableStateOf(false) }
    val draftOwner: EditorDraftViewModel = viewModel()
    var editing by rememberSaveable(
        stateSaver = androidx.compose.runtime.saveable.Saver<Contact?, List<String>>(
            save = { it?.let { contact -> listOf(contact.id, contact.name) } ?: emptyList() },
            restore = { if (it.isEmpty()) null else Contact(id = it[0], name = it[1]) }
        )
    ) { mutableStateOf<Contact?>(null) }
    var editingProfile by rememberSaveable { mutableStateOf(false) }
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
    val backups = backupWorkflow()
    var exportKind by remember { mutableStateOf("card") }
    var permissionInfo by remember { mutableStateOf(false) }
    var permissionLookup by remember { mutableStateOf(false) }

    /**
     * Reads a user-selected import on IO and exposes review or restore without automatic persistence.
     */
    fun receive(uri: Uri) {
        scope.launch {
            try {
                val encrypted = withContext(Dispatchers.IO) {
                    context.contentResolver.openInputStream(uri)?.use { input ->
                        val prefix = ByteArray(8)
                        var read = 0
                        while (read < prefix.size) {
                            val count = input.read(prefix, read, prefix.size - read)
                            if (count < 0) break
                            read += count
                        }
                        BackupCipher.isEncrypted(prefix) || StreamingBackup.isCurrentFormat(prefix)
                    } ?: error("Cannot open import")
                }
                if (encrypted) {
                    backups.receive(uri)
                } else {
                    val bytes = withContext(Dispatchers.IO) { LocalImages.read(context, uri) }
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
                    vm.preview(text, false)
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
                receive(it)
                IncomingFiles.consumed(it)
            }
        }
    }
    val importer =
        rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
            uri?.let { receive(it) }
        }
    val exporter =
        rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/octet-stream")) { uri ->
            if (uri != null) {
                scope.launch {
                    try {
                        withContext(Dispatchers.IO) {
                            val profile = state.profile
                            val bytes = when (exportKind) {
                                "csv" -> vm.exportCsv().toByteArray()
                                "card" -> CardCodec.enriched(requireNotNull(profile)).toByteArray()
                                "png" -> CardImages.png(context, requireNotNull(profile))
                                else -> error("Unknown export kind")
                            }
                            requireNotNull(context.contentResolver.openOutputStream(uri, "wt")).use { it.write(bytes) }
                        }
                    } catch (
                        e: CancellationException
                    ) {
                        throw e
                    } catch (_: Exception) {
                        vm.error()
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

    /**
     * Prepares explicit address-book number matches for review.
     */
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

    /**
     * Requests only the address-book permission needed by the selected import action.
     */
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

    /**
     * Opens the system document picker for an explicit import.
     */
    fun importFile() {
        importer.launch(arrayOf("*/*"))
    }

    /**
     * Captures the requested export kind before opening the destination picker.
     */
    fun export(kind: String, filename: String) {
        exportKind = kind
        exporter.launch(filename)
    }

    /**
     * Opens the owner-card draft without persisting until Save.
     */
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
            BackupStatus(backups.state, backups.cancel)
            if (state.demo) {
                Text(
                    stringResource(R.string.demo_active),
                    Modifier.fillMaxWidth().background(EidoTokens.Graphite).padding(EidoTokens.Compact),
                    style = MaterialTheme.typography.labelSmall
                )
            }
            if (state.busy) LinearProgressIndicator(Modifier.fillMaxWidth())
            val summary = state.contacts.firstOrNull { it.id == detailId }
            val selected by androidx.compose.runtime.produceState<Contact?>(null, summary, state.demo) {
                value = null
                value = summary?.let { vm.contact(it.id) }
            }
            val route = when {
                advanced -> "advanced"
                settings -> "settings"
                selected != null -> "detail-${selected?.id}"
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

                    settings -> SettingsScreen(
                        state, vm, ::importFile, backups.restore, backups.export,
                        { export("csv", "eido-contacts.csv") }, { pickContact() }, { advanced = true }, ::editProfile
                    )

                    selected != null -> DetailScreen(
                        checkNotNull(selected),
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
                            it.contact.id == selected?.id &&
                                it.contact.facts == selected?.facts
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
                    }, { tab = INTELLIGENCE_TAB }, { filters ->
                        searchFilters = filters
                        tab = INTELLIGENCE_TAB
                    })

                    tab == 2 -> ContactCaptureScreen(
                        { vm.preview(it) },
                        { importFile() },
                        vm::error,
                        state.imported != null,
                        { contact, saved -> vm.save(contact, onSuccess = saved) },
                        saving = state.busy
                    )

                    tab == INTELLIGENCE_TAB -> IntelligenceChatScreen(detail = {
                        detailId = it
                    }, forceConventional = comparison.isNotEmpty(), initialFilters = searchFilters, conventional = {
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
            ContactCreationList(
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
                    R.string.import_file to { importFile() }
                )
            ) { adding = false }
        }
    }
    if (phoneAdding) {
        PhoneContactDialog(
            phoneNumber,
            region,
            { phoneNumber = it },
            { region = it },
            lookup = { number ->
                phoneNumber = number
                pickContact(true)
            },
            confirm = { number ->
                val found = state.contacts.filter { contact ->
                    (listOf(contact.phone) + contact.phones).any { PhoneNumbers.matches(it, number, region) }
                }

                when (found.size) {
                    0 -> {
                        editingProfile = false
                        editing = Contact(name = "", phone = number)
                    }

                    1 -> detailId = found.single().id

                    else -> numberMatches = found
                }
            },
            dismiss = { phoneAdding = false }
        )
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
    editing?.let { contact ->
        val original = if (editingProfile) state.profile?.takeIf { it.id == contact.id } ?: contact else contact
        ProfileEditor(original, editingProfile, { editing = null }, save = { changed ->
            vm.save(changed, editingProfile) {
                draftOwner.finish()
                editing = null
            }
        }, saving = state.busy)
    }
    if (appUnlocked) ImportPreviewDialog(state, vm)

    if (appUnlocked &&
        state.error
    ) {
        AlertDialog(onDismissRequest = vm::dismissError, text = {
            Text(stringResource(state.failure?.message ?: R.string.error))
        }, confirmButton = { TextButton(onClick = vm::dismissError) { Text(stringResource(R.string.dismiss)) } })
    }
}
