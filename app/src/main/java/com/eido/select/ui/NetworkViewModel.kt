package com.eido.select.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.eido.select.RepositoryProvider
import com.eido.select.data.Settings
import com.eido.select.domain.*
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*

data class NetworkState(
    val contacts: List<Contact> = emptyList(),
    val profile: Contact? = null,
    val demo: Boolean = false,
    val consent: Boolean = false,
    val results: List<Recommendation> = emptyList(),
    val searched: Boolean = false,
    val error: Boolean = false,
    val busy: Boolean = false,
    val imported: Archive? = null,
    val restoring: Boolean = false,
    val interactions: List<Interaction> = emptyList()
)

@HiltViewModel
class NetworkViewModel @Inject constructor(private val providers: RepositoryProvider, val settings: Settings) : ViewModel() {
    private val mutable = MutableStateFlow(NetworkState())
    val state = mutable.asStateFlow()
    private val repository get() = providers.get(mutable.value.demo)
    private val engine = NetworkingIntelligenceEngine()
    private val operationMutex = kotlinx.coroutines.sync.Mutex()
    private var observation: Job? = null
    init {
        viewModelScope.launch {
            settings.demo.collect { enabled ->
                observation?.cancel()
                mutable.update { NetworkState(demo = enabled, consent = it.consent) }
                observation =
                    launch {
                        providers.get(enabled).observeContacts().collect { contacts ->
                            mutable.update { it.copy(contacts = contacts) }
                        }
                    }
                val profile = withContext(Dispatchers.IO) { providers.get(enabled).profile() }
                mutable.update { it.copy(profile = profile) }
            }
        }
        viewModelScope.launch { settings.consent.collect { allowed -> mutable.update { it.copy(consent = allowed) } } }
    }
    private fun work(block: suspend () -> Unit) {
        viewModelScope.launch {
            mutable.update { it.copy(busy = true, error = false) }
            try {
                operationMutex.lock()
                try {
                    withContext(Dispatchers.IO) { block() }
                } finally {
                    operationMutex.unlock()
                }
            } catch (
                e: CancellationException
            ) {
                throw e
            } catch (
                e: IllegalArgumentException
            ) {
                mutable.update { it.copy(error = true) }
            } catch (
                e: java.io.IOException
            ) {
                mutable.update { it.copy(error = true) }
            } catch (
                e: android.database.SQLException
            ) {
                mutable.update { it.copy(error = true) }
            } finally {
                mutable.update { it.copy(busy = false) }
            }
        }
    }
    fun save(contact: Contact, profile: Boolean = false) = work {
        if (profile) {
            repository.saveProfile(contact)
            mutable.update { it.copy(profile = contact) }
        } else {
            repository.save(contact)
        }
    }
    fun delete(contact: Contact) = work { repository.delete(contact.id) }
    fun search(
        query: String,
        requiredSkill: String = "",
        certification: String = "",
        language: String = "",
        country: String = "",
        compareIds: Set<String> = emptySet()
    ) = work {
        val required = listOf(
            Field.SKILL to requiredSkill,
            Field.CERTIFICATION to certification,
            Field.LANGUAGE to language,
            Field.COUNTRY to country
        ).filter { it.second.isNotBlank() }.map {
            Requirement(
                it.first,
                it.second,
                it.first == Field.CERTIFICATION
            )
        }
        // FTS provides literal candidates; the deterministic engine also evaluates synonym matches.
        val ftsIds = repository.fullText(query).toSet()
        val all = repository.contacts().filter { compareIds.isEmpty() || it.id in compareIds }.sortedByDescending {
            it.id in
                ftsIds
        }
        val request = SearchRequest(query, required, maxResults = Limits.RESULTS)
        val results = if (compareIds.size >= 2) engine.compare(all, request) else engine.search(all, request)
        mutable.update { it.copy(results = results, searched = true) }
    }
    fun demo(enabled: Boolean) = work {
        if (enabled && providers.demo.contacts().isEmpty()) DemoData.contacts().forEach { providers.demo.save(it) }
        settings.setDemo(enabled)
    }
    fun consent(enabled: Boolean) = work {
        // Persist revocation before changing OS discoverability; each invocation checks this value.
        settings.setConsent(enabled)
    }
    fun preview(text: String, restoring: Boolean = false) = work {
        val archive = CardCodec.decode(text).let { decoded ->
            fun sanitized(c: Contact): Contact {
                val a = c.appearance
                fun clean(value: String, square: Boolean, alpha: Boolean = false): String = if (value.isBlank()) {
                    ""
                } else {
                    com.eido.select.integrations.LocalImages.sanitize(
                        java.util.Base64.getDecoder().decode(value),
                        square,
                        preserveAlpha = alpha
                    )
                }
                return c.copy(
                    appearance = a.copy(
                        photo = clean(a.photo, true),
                        logo = clean(a.logo, false, true),
                        backdrop = clean(a.backdrop, false)
                    )
                )
            }
            decoded.copy(contacts = decoded.contacts.map(::sanitized), profile = decoded.profile?.let(::sanitized))
        }
        mutable.update { it.copy(imported = archive, restoring = restoring) }
    }
    fun cancelImport() {
        mutable.update { it.copy(imported = null) }
    }
    fun confirmImport(merge: Boolean) = work {
        val archive = mutable.value.imported ?: return@work
        if (mutable.value.restoring) {
            settings.setConsent(false)
            settings.setLocalConsent(false)
            repository.restore(archive)
            mutable.update { it.copy(profile = archive.profile) }
        } else {
            repository.importContacts(archive.contacts, merge)
        }
        mutable.update { it.copy(imported = null) }
    }
    suspend fun exportBackup() = withContext(Dispatchers.IO) { CardCodec.backup(repository.backup()) }
    suspend fun exportCsv() = withContext(Dispatchers.IO) { CardCodec.csv(repository.contacts()) }
    fun loadInteractions(id: String) = work { mutable.update { it.copy(interactions = repository.interactions(id)) } }
    fun addInteraction(id: String, kind: String, summary: String) = work {
        repository.addInteraction(Interaction(contactId = id, kind = kind, summary = summary))
        mutable.update { it.copy(interactions = repository.interactions(id)) }
    }
    fun clear() = work {
        settings.setConsent(false)
        settings.setLocalConsent(false)
        repository.clear()
        mutable.update { it.copy(profile = null, results = emptyList()) }
    }
    fun error() {
        mutable.update { it.copy(error = true) }
    }
    fun dismissError() {
        mutable.update { it.copy(error = false) }
    }
}
