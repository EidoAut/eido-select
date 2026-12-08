/*
 * Copyright (c) 2026 EIDO AUTOMATION S.L.
 * All rights reserved.
 *
 * Purpose: Provide network view model for EIDO Select.
 * Responsibility: Present local application state and coordinate explicit user actions.
 */

package com.eido.select.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.eido.select.data.Settings
import com.eido.select.domain.Archive
import com.eido.select.domain.CardCodec
import com.eido.select.domain.Contact
import com.eido.select.domain.Interaction
import com.eido.select.domain.ManagedContactRepository
import com.eido.select.domain.NetworkingIntelligenceEngine
import com.eido.select.domain.Recommendation
import com.eido.select.domain.SearchRequests
import dagger.hilt.android.lifecycle.HiltViewModel
import java.util.concurrent.atomic.AtomicLong
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.all
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.merge
import kotlinx.coroutines.flow.toSet
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

/**
 * Immutable selected-store snapshot including records, preferences and operation feedback.
 */
data class NetworkState(
    val contacts: List<Contact> = emptyList(),
    val profile: Contact? = null,
    val demo: Boolean = false,
    val consent: Boolean = false,
    val results: List<Recommendation> = emptyList(),
    val searched: Boolean = false,
    val error: Boolean = false,
    val failure: OperationFailure? = null,
    val busy: Boolean = false,
    val imported: Archive? = null,
    val importReport: com.eido.select.domain.ImportReport? = null,
    val restoring: Boolean = false,
    val interactions: List<Interaction> = emptyList()
)

/**
 * Coordinates selected-store operations on injected dispatchers and publishes immutable presentation
 * state.
 */
@HiltViewModel
class NetworkViewModel @Inject constructor(
    private val providers: com.eido.select.data.ContactStores,
    val settings: Settings,
    private val importPreparer: com.eido.select.integrations.ImportPreparer,
    private val dispatchers: com.eido.select.execution.ExecutionDispatchers
) : ViewModel() {
    private val mutable = MutableStateFlow(NetworkState())
    val state = mutable.asStateFlow()
    private val repository get() = providers.get(mutable.value.demo)
    private val engine = NetworkingIntelligenceEngine()
    private val operationMutex = kotlinx.coroutines.sync.Mutex()
    private val generation = AtomicLong()
    private val initialized = CompletableDeferred<Unit>()
    init {
        viewModelScope.launch {
            settings.demo.collectLatest { enabled ->
                generation.incrementAndGet()
                mutable.update { NetworkState(demo = enabled, consent = it.consent) }
                if (enabled) prepareDemo()
                coroutineScope {
                    launch {
                        providers.get(enabled).observeContacts().collect { contacts ->
                            mutable.update { it.copy(contacts = contacts) }
                        }
                    }
                    val profile = withContext(dispatchers.io) { providers.get(enabled).profile() }
                    mutable.update { it.copy(profile = profile) }
                    initialized.complete(Unit)
                    awaitCancellation()
                }
            }
        }
        viewModelScope.launch { settings.consent.collect { allowed -> mutable.update { it.copy(consent = allowed) } } }
    }

    /**
     * Captures one operation's selected store and generation so later navigation cannot redirect its
     * writes.
     */
    private inner class Operation(val repository: ManagedContactRepository, val version: Long) {
        /**
         * Applies an operation result only while its captured real/demo generation is still current.
         */
        fun update(change: (NetworkState) -> NetworkState) {
            mutable.update { if (generation.get() == version) change(it) else it }
        }
    }

    /**
     * Serializes captured-store operations on IO and ignores state updates from a superseded store
     * generation.
     */

    private fun work(onSuccess: () -> Unit = {}, block: suspend Operation.() -> Unit) {
        val captured = if (initialized.isCompleted) Operation(repository, generation.get()) else null
        viewModelScope.launch {
            initialized.await()
            val operation = captured ?: Operation(repository, generation.get())
            operationMutex.withLock {
                if (operation.version != generation.get()) return@withLock
                operation.update { it.copy(busy = true, error = false, failure = null) }
                try {
                    withContext(dispatchers.io) { operation.block() }
                    if (operation.version == generation.get()) onSuccess()
                } catch (e: CancellationException) {
                    throw e
                } catch (e: IllegalArgumentException) {
                    operation.update { it.copy(error = true, failure = OperationFailure.from(e)) }
                } catch (e: java.io.IOException) {
                    operation.update { it.copy(error = true, failure = OperationFailure.from(e)) }
                } catch (e: android.database.SQLException) {
                    operation.update { it.copy(error = true, failure = OperationFailure.from(e)) }
                } finally {
                    operation.update { it.copy(busy = false) }
                }
            }
        }
    }

    /**
     * Queues a validated contact or owner-card save in the captured real/demo store.
     */
    fun save(contact: Contact, profile: Boolean = false, onSuccess: () -> Unit = {}) = work(onSuccess) {
        if (profile) {
            repository.saveProfile(contact)
            update { it.copy(profile = contact) }
        } else {
            repository.save(contact)
        }
    }

    /**
     * Queues deletion for the selected contact after the caller has confirmed the action.
     */
    fun delete(contact: Contact) = work { repository.delete(contact.id) }

    /**
     * Evaluates literal and synonym candidates with deterministic mandatory criteria; never invokes a
     * model.
     */
    fun search(
        query: String,
        requiredSkill: String = "",
        certification: String = "",
        language: String = "",
        country: String = "",
        compareIds: Set<String> = emptySet()
    ) = work {
        // FTS provides literal candidates; the deterministic engine also evaluates synonym matches.
        val ftsIds = repository.fullText(query).toSet()
        val all = repository.summaries().filter { compareIds.isEmpty() || it.id in compareIds }.sortedByDescending {
            it.id in
                ftsIds
        }
        val request = SearchRequests.manual(query, requiredSkill, certification, language, country)
        val results = if (compareIds.size >= 2) engine.compare(all, request) else engine.search(all, request)
        update { it.copy(results = results, searched = true) }
    }

    /**
     * Applies the isolated demo fixture version without populating an intentionally empty demo store.
     */
    private fun prepareDemo() = work { settings.demoProfiles.ensure(providers.demo, seedIfEmpty = false) }

    /**
     * Selects the real/demo store and optionally seeds only the synthetic demonstration database.
     */
    fun demo(enabled: Boolean) = work {
        if (enabled) settings.demoProfiles.ensure(providers.demo, seedIfEmpty = true)
        settings.setDemo(enabled)
    }

    /**
     * Persists external-assistant permission before any platform discoverability update.
     */
    fun consent(enabled: Boolean) = work {
        // Persist revocation before changing OS discoverability; each invocation checks this value.
        settings.setConsent(enabled)
    }

    /**
     * Parses and sanitizes an import on IO, exposing a draft without persisting contacts.
     */
    fun preview(text: String, restoring: Boolean = false) = work {
        val archive = importPreparer.decode(text)
        update { it.copy(imported = archive, restoring = restoring) }
    }

    /**
     * Discards the prepared import preview without changing stored contacts.
     */
    fun dismissImportReport() {
        mutable.update { it.copy(importReport = null) }
    }

    /** Discards only the current preview. */
    fun cancelImport() {
        mutable.update { it.copy(imported = null) }
    }

    /**
     * Commits the preview under explicit merge/restore policy and revokes assistants before full
     * restore.
     */
    fun confirmImport(merge: Boolean) {
        val snapshot = mutable.value
        val archive = snapshot.imported ?: return
        work {
            if (snapshot.restoring) {
                settings.setConsent(false)
                settings.setLocalConsent(false)
                repository.restore(archive)
                update { it.copy(profile = archive.profile) }
            } else {
                val report = repository.importContacts(archive.contacts, merge)
                update { it.copy(importReport = report) }
            }
            update { if (it.imported == archive) it.copy(imported = null) else it }
        }
    }

    /**
     * Reads the captured repository archive on IO; caller owns the selected output and encryption
     * policy.
     */
    suspend fun exportBackup(): String {
        val selected = repository
        return withContext(dispatchers.io) { CardCodec.backup(selected.backup()) }
    }

    /** Loads one full card on IO; a mode switch cannot redirect this read. */
    suspend fun contact(id: String): Contact? {
        val selected = repository
        return withContext(dispatchers.io) { selected.contact(id) }
    }

    /**
     * Reads the captured contact store on IO and returns escaped CSV for explicit export.
     */
    suspend fun exportCsv(): String {
        val selected = repository
        return withContext(dispatchers.io) { CardCodec.csv(selected.contacts()) }
    }

    /**
     * Loads private timeline records for the selected contact into presentation state.
     */
    fun loadInteractions(id: String) = work {
        val interactions = repository.interactions(id)
        update { it.copy(interactions = interactions) }
    }

    /**
     * Saves a private interaction and refreshes the selected timeline after persistence succeeds.
     */
    fun addInteraction(id: String, kind: String, summary: String) = work {
        repository.addInteraction(Interaction(contactId = id, kind = kind, summary = summary))
        val interactions = repository.interactions(id)
        update { it.copy(interactions = interactions) }
    }

    /**
     * Revokes both assistant consents and clears only the captured real/demo store.
     */
    fun clear() = work {
        settings.setConsent(false)
        settings.setLocalConsent(false)
        repository.clear()
        update { it.copy(profile = null, results = emptyList()) }
    }

    /**
     * Exposes a sanitized internal-error category without retaining sensitive exception messages.
     */
    fun error() {
        mutable.update { it.copy(error = true, failure = OperationFailure.INTERNAL) }
    }

    /**
     * Clears transient error feedback without changing stored records.
     */
    fun dismissError() {
        mutable.update { it.copy(error = false, failure = null) }
    }
}
