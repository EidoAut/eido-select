/*
 * Copyright (c) 2026 EIDO AUTOMATION S.L.
 * All rights reserved.
 *
 * Purpose: Provide intelligence view model for EIDO Select.
 * Responsibility: Present local application state and coordinate explicit user actions.
 */

package com.eido.select.ui

import android.content.Context
import android.net.Uri
import android.os.Debug
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.eido.select.RepositoryProvider
import com.eido.select.data.Settings
import com.eido.select.domain.Contact
import com.eido.select.domain.Conversation
import com.eido.select.domain.ConversationMessage
import com.eido.select.domain.GenerationEvent
import com.eido.select.domain.GenerationRequest
import com.eido.select.domain.InferenceBackend
import com.eido.select.domain.InitializationResult
import com.eido.select.domain.IntelligenceLimits
import com.eido.select.domain.IntelligenceOrchestrator
import com.eido.select.domain.IntelligenceState
import com.eido.select.domain.ModelConfiguration
import com.eido.select.domain.Recommendation
import com.eido.select.domain.ToolRegistry
import com.eido.select.domain.ToolRequest
import com.eido.select.intelligence.ConversationStore
import com.eido.select.intelligence.DeviceCapabilities
import com.eido.select.intelligence.DeviceCapabilityDetector
import com.eido.select.intelligence.IntegratedModel
import com.eido.select.intelligence.IntelligenceTaskLimits
import com.eido.select.intelligence.IntelligenceTaskMonitor
import com.eido.select.intelligence.LiteRtIntelligenceProvider
import com.eido.select.intelligence.ModelStore
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancel
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.cancel
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.count
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.isActive
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

@Serializable data class IntelligenceBenchmark(
    val modelId: String,
    val backend: String,
    val loadMillis: Long,
    val firstTokenMillis: Long?,
    val generationMillis: Long,
    val sampledPssKb: Int,
    val device: DeviceCapabilities,
    val tokensPerSecond: Double? = null,
    val promptTokensPerSecond: Double? = null,
    val processLifetimePeakRssKb: Long? = null,
    val lastToolMillis: Long? = null,
    val lastEndToEndMillis: Long? = null
)
data class IntelligenceUiState(
    val consent: Boolean = false,
    val busy: Boolean = false,
    val silentWarmup: Boolean = false,
    val ready: Boolean = false,
    val installed: Boolean = false,
    val phase: IntelligenceState = IntelligenceState.IDLE,
    val messages: List<ConversationMessage> = emptyList(),
    val results: List<Contact> = emptyList(),
    val matches: List<Recommendation> = emptyList(),
    val error: Boolean = false,
    val failure: OperationFailure? = null,
    val progress: Float? = null,
    val draft: String = "",
    val backend: InferenceBackend = InferenceBackend.CPU,
    val fallback: Boolean = false,
    val benchmark: IntelligenceBenchmark? = null,
    val rememberHistory: Boolean = false,
    val plan: ToolRequest? = null
)

@HiltViewModel
class IntelligenceViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val repositories: RepositoryProvider,
    private val settings: Settings,
    private val provider: LiteRtIntelligenceProvider,
    private val store: ModelStore,
    private val history: ConversationStore,
    private val taskMonitor: IntelligenceTaskMonitor,
    private val cleanup: com.eido.select.NativeCleanup
) : ViewModel() {
    private val mutable = MutableStateFlow(IntelligenceUiState())
    val state = mutable.asStateFlow()
    private var orchestrator: IntelligenceOrchestrator? = null
    private var operation: Job? = null
    private var loading: InitializationResult? = null
    private var lastToolMillis: Long? = null
    private var lastEndToEndMillis: Long? = null
    private var contactObservation: Job? = null
    init {
        viewModelScope.launch { state.map { it.phase }.distinctUntilChanged().collect(taskMonitor::phase) }
        viewModelScope.launch { refresh() }
        viewModelScope.launch {
            settings.localHistory.collect { enabled -> mutable.update { it.copy(rememberHistory = enabled) } }
        }
        viewModelScope.launch {
            settings.localConsent.collect { allowed ->
                mutable.update { it.copy(consent = allowed) }
                if (!allowed) {
                    this@IntelligenceViewModel.cancel()
                    operation?.join()
                    provider.release()
                    mutable.update { it.copy(ready = false) }
                    history.clear()
                    mutable.update {
                        it.copy(
                            messages = emptyList(),
                            results = emptyList(),
                            matches = emptyList(),
                            plan = null
                        )
                    }
                    orchestrator =
                        null
                }
            }
        }
        viewModelScope.launch {
            settings.demo.drop(1).collect {
                this@IntelligenceViewModel.cancel()
                operation?.join()
                orchestrator = null
                mutable.update {
                    it.copy(
                        messages = emptyList(),
                        results = emptyList(),
                        matches = emptyList(),
                        plan = null
                    )
                }
            }
        }
        viewModelScope.launch {
            settings.demo.collect { demo ->
                contactObservation?.cancelAndJoin()
                contactObservation = launch {
                    repositories.get(demo).observeContacts().drop(1).collect {
                        this@IntelligenceViewModel.cancel()
                        operation?.join()
                        orchestrator = null
                        history.clear()
                        mutable.update { state ->
                            state.copy(
                                messages = emptyList(),
                                results = emptyList(),
                                matches = emptyList(),
                                plan = null,
                                draft = ""
                            )
                        }
                    }
                }
            }
        }
    }

    // Terminal UI/cleanup boundary: classify failures without retaining sensitive exception messages.
    @Suppress("TooGenericExceptionCaught")
    private suspend fun refresh() {
        val installed = withContext(Dispatchers.IO) {
            try {
                store.cleanupLegacy()
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (failure: Exception) {
                mutable.update { it.copy(error = true, failure = OperationFailure.from(failure)) }
            }
            store.installed(IntegratedModel.descriptor)
        }
        mutable.update { it.copy(installed = installed) }
    }
    private suspend fun executeWork(background: Boolean, block: suspend () -> Unit) {
        if (background) {
            mutable.update { it.copy(phase = IntelligenceState.INITIALIZING) }
            taskMonitor.begin(::cancel)
        }
        withContext(Dispatchers.IO) {
            if (background || mutable.value.silentWarmup) {
                withTimeout(IntelligenceTaskLimits.TIMEOUT_MILLIS) { block() }
            } else {
                block()
            }
        }
    }
    private fun work(background: Boolean = false, silent: Boolean = false, block: suspend () -> Unit) {
        if (operation?.isActive == true) return
        operation = viewModelScope.launch {
            mutable.update { it.copy(busy = true, silentWarmup = silent, error = false, failure = null) }
            try {
                executeWork(background, block)
            } catch (
                e: CancellationException
            ) {
                mutable.update { it.copy(phase = IntelligenceState.CANCELLED) }
                throw e
            } catch (
                e: Exception
            ) {
                mutable.update { it.copy(error = true, failure = OperationFailure.from(e), phase = IntelligenceState.ERROR) }
            } catch (
                e: LinkageError
            ) {
                mutable.update { it.copy(error = true, failure = OperationFailure.UNAVAILABLE, ready = false, phase = IntelligenceState.ERROR) }
            } finally {
                mutable.update { it.copy(busy = false, silentWarmup = false, progress = null, draft = "") }
                if (background) {
                    taskMonitor.finish(
                        when (mutable.value.phase) {
                            IntelligenceState.CANCELLED -> IntelligenceState.CANCELLED
                            IntelligenceState.ERROR -> IntelligenceState.ERROR
                            else -> IntelligenceState.COMPLETED
                        }
                    )
                }
                refresh()
            }
        }
    }
    fun activate(download: Boolean, silent: Boolean = false) = work(background = !silent, silent = silent) {
        check(settings.localConsented()) { "Local processing consent is required" }
        mutable.update { it.copy(ready = false) }
        val model = IntegratedModel.descriptor
        if (!store.installed(model)) {
            check(download)
            store.download(model) { count ->
                mutable.update {
                    it.copy(
                        progress =
                            count.toFloat() / model.fileSize
                    )
                }
            }
        }
        check(settings.localConsented())
        val initialized = provider.initialize(ModelConfiguration(model, store.file(model).path, InferenceBackend.CPU))
        check(settings.localConsented())
        loading = initialized
        mutable.update {
            it.copy(
                backend = initialized.backend,
                fallback = initialized.fallback,
                ready = true,
                phase = IntelligenceState.IDLE
            )
        }
    }
    fun autoActivate() {
        viewModelScope.launch {
            if (!settings.intelligence.autoLoad.first() || !settings.localConsented()) return@launch
            if (!mutable.value.ready && !mutable.value.busy) {
                val model = IntegratedModel.descriptor
                if (withContext(Dispatchers.IO) { store.installed(model) }) activate(false, silent = true)
            }
        }
    }
    fun setAutoLoad(enabled: Boolean) {
        viewModelScope.launch { settings.intelligence.setAutoLoad(enabled) }
    }
    fun consent(enabled: Boolean) {
        viewModelScope.launch { settings.setLocalConsent(enabled) }
    }
    fun rememberHistory(enabled: Boolean) = work {
        settings.setRememberHistory(enabled)
        if (!enabled) history.clear()
    }

    /** Releases the native owner before removing only the integrated model and optional history. */
    fun removeIntelligence() = work(background = true) {
        provider.release()
        store.remove(IntegratedModel.descriptor)
        settings.setLocalConsent(false)
        history.clear()
        orchestrator = null
        mutable.update {
            it.copy(ready = false, messages = emptyList(), results = emptyList(), matches = emptyList(), plan = null)
        }
    }
    fun send(query: String, language: String) = work(background = true) {
        check(mutable.value.ready && settings.localConsented())
        val demo = settings.demoMode()
        val consent = suspend { settings.localConsented() && settings.demoMode() == demo }
        val repository = repositories.get(demo)
        val previous = orchestrator?.conversation ?: if (settings.rememberHistory()) history.read(demo) else null
        val current = IntelligenceOrchestrator(
            provider,
            ToolRegistry(repository, consent),
            false,
            consent
        ).also {
            previous?.let(it::restore)
            orchestrator = it
        }
        mutable.update {
            it.copy(
                messages = (
                    it.messages + ConversationMessage(
                        true,
                        query
                    )
                    ).takeLast(IntelligenceLimits.HISTORY_MESSAGES),
                results = emptyList(),
                matches = emptyList(),
                plan = null
            )
        }
        coroutineScope {
            val observation = launch { current.state.collect { phase -> mutable.update { it.copy(phase = phase) } } }
            try {
                val response = current.ask(query, language, onResults = { result ->
                    mutable.update { it.copy(results = result.contacts, matches = result.matches) }
                }) { draft ->
                    val content = Regex("\"summary\"\\s*:\\s*\"((?:[^\"\\\\]|\\\\.)*)").find(draft)?.groupValues?.get(1)
                    val preview = content?.let {
                        runCatching { Json.decodeFromString<String>("\"$it\"") }.getOrNull()
                    }.orEmpty()
                    mutable.update { it.copy(draft = preview) }
                }
                lastToolMillis = response.toolMillis
                lastEndToEndMillis = response.endToEndMillis
                if (settings.rememberHistory() && consent()) history.save(demo, current.conversation)
                mutable.update {
                    it.copy(
                        messages = current.conversation.messages,
                        results = response.result.contacts,
                        matches = response.result.matches,
                        plan = current.conversation.lastRequest
                    )
                }
            } finally {
                observation.cancel()
            }
        }
    }
    fun explainResults(language: String) = work(background = true) {
        check(mutable.value.ready && settings.localConsented())
        val current = checkNotNull(orchestrator)
        val demo = settings.demoMode()
        mutable.update { it.copy(phase = IntelligenceState.GENERATING) }
        val response = current.explainLastResult(language)
        check(settings.localConsented() && settings.demoMode() == demo)
        if (settings.rememberHistory()) history.save(demo, current.conversation)
        mutable.update {
            it.copy(
                messages = current.conversation.messages,
                results = response.result.contacts,
                matches = response.result.matches,
                phase = IntelligenceState.COMPLETED
            )
        }
    }

    fun applyCriteria(plan: ToolRequest) = work(background = true) {
        val demo = settings.demoMode()
        val consent = suspend { settings.localConsented() && settings.demoMode() == demo }
        val tools = ToolRegistry(repositories.get(demo), consent)
        mutable.update {
            it.copy(
                phase = IntelligenceState.EXECUTING_TOOL,
                results = emptyList(),
                matches = emptyList()
            )
        }
        val result = tools.execute(plan)
        check(consent())
        val conversation = Conversation(
            listOf(ConversationMessage(false, "", result.contacts.size, explanationRequested = false)),
            plan,
            result.contacts.map { it.id },
            plan.arguments.query
        )
        orchestrator = IntelligenceOrchestrator(provider, tools, consent).also { it.restore(conversation) }
        if (settings.rememberHistory()) history.save(demo, conversation)
        check(consent())
        mutable.update {
            it.copy(
                plan = plan,
                results = result.contacts,
                matches = result.matches,
                messages = conversation.messages,
                phase = IntelligenceState.COMPLETED
            )
        }
    }
    fun newConversation() = work {
        orchestrator?.reset()
        history.clear()
        mutable.update {
            it.copy(
                messages = emptyList(),
                results = emptyList(),
                matches = emptyList(),
                plan = null,
                error = false
            )
        }
    }
    fun cancel() {
        operation?.cancel()
        viewModelScope.launch { provider.cancel() }
    }
    fun benchmark() = work {
        check(mutable.value.ready)
        var first: Long? = null
        var elapsed = 0L
        var decode: Double? = null
        var prefill: Double? = null
        provider.generate(
            GenerationRequest("Respond briefly.", "Translate to Spanish: professional networking", 64)
        ).collect {
            if (it is GenerationEvent.Finished) {
                first =
                    it.firstTokenMillis
                elapsed = it.elapsedMillis
                decode = it.decodeTokensPerSecond
                prefill =
                    it.prefillTokensPerSecond
            }
        }
        val memory = Debug.MemoryInfo()
        Debug.getMemoryInfo(memory)
        val peak = java.io.File("/proc/self/status").useLines { lines ->
            lines.firstOrNull { it.startsWith("VmHWM:") }?.split(Regex("\\s+"))?.getOrNull(1)?.toLongOrNull()
        }
        mutable.update {
            it.copy(
                benchmark = IntelligenceBenchmark(
                    IntegratedModel.descriptor.id, it.backend.name,
                    loading?.loadMillis ?: 0, first, elapsed, memory.totalPss,
                    DeviceCapabilityDetector(
                        context
                    ).detect(),
                    decode, prefill, peak, lastToolMillis, lastEndToEndMillis
                )
            )
        }
    }
    fun exportBenchmark(uri: Uri) = work {
        context.contentResolver.openOutputStream(uri)?.bufferedWriter()?.use {
            it.write(Json.encodeToString(checkNotNull(mutable.value.benchmark)))
        }
            ?: error("Cannot write diagnostics")
    }
    override fun onCleared() {
        operation?.cancel()
        cleanup.release(provider)
    }
}
