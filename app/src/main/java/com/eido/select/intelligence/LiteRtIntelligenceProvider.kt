package com.eido.select.intelligence

import android.content.Context
import android.os.SystemClock
import com.eido.select.domain.*
import com.google.ai.edge.litertlm.*
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.concurrent.Executors
import javax.inject.Inject
import kotlinx.coroutines.*
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/** A single native owner thread; cancellation waits for the native completion callback before close. */
@OptIn(ExperimentalApi::class)
class LiteRtIntelligenceProvider @Inject constructor(@ApplicationContext private val context: Context) : LocalIntelligenceProvider {
    private val dispatcher = Executors.newSingleThreadExecutor { r ->
        Thread(r, "eido-inference")
    }.asCoroutineDispatcher()
    private val mutex = Mutex()
    private var engine: Engine? = null
    private var active: com.google.ai.edge.litertlm.Conversation? = null

    @Volatile private var status = ModelStatus.UNLOADED

    @Volatile private var capabilities = ModelCapabilities()
    override fun getStatus() = status
    override fun getCapabilities() = capabilities
    override suspend fun initialize(configuration: ModelConfiguration): InitializationResult = withContext(dispatcher) {
        mutex.withLock {
            check(active == null)
            engine?.close()
            engine = null
            status = ModelStatus.INITIALIZING
            val start = SystemClock.elapsedRealtime()
            var fallback = false
            var backend = configuration.backend
            fun load(selected: InferenceBackend): Engine {
                Engine.setNativeMinLogSeverity(LogSeverity.INFINITY)
                ExperimentalFlags.enableBenchmark = true
                val candidate = Engine(
                    EngineConfig(
                        configuration.path,
                        backend = if (selected == InferenceBackend.GPU) Backend.GPU() else Backend.CPU(),
                        maxNumTokens = minOf(IntelligenceLimits.CONTEXT_TOKENS, configuration.descriptor.contextLength),
                        cacheDir = context.cacheDir.resolve("inference").apply { mkdirs() }.path
                    )
                )
                var initialized = false
                return try {
                    candidate.initialize()
                    initialized = true
                    candidate
                } finally {
                    if (!initialized) candidate.close()
                }
            }
            try {
                DeviceCapabilityDetector(context).requireCapacity(configuration.descriptor)
                engine = try {
                    load(backend)
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    if (backend != InferenceBackend.GPU ||
                        InferenceBackend.CPU !in configuration.descriptor.supportedBackends
                    ) {
                        throw e
                    }
                    DeviceCapabilityDetector(context).requireCapacity(configuration.descriptor)
                    backend = InferenceBackend.CPU
                    fallback = true
                    load(backend)
                }
                currentCoroutineContext().ensureActive()
                capabilities = configuration.descriptor.capabilities
                status = ModelStatus.READY
                InitializationResult(backend, SystemClock.elapsedRealtime() - start, fallback)
            } catch (e: Exception) {
                engine?.close()
                engine = null
                status = if (e is CancellationException) ModelStatus.UNLOADED else ModelStatus.ERROR
                throw e
            }
        }
    }
    override fun generate(request: GenerationRequest): Flow<GenerationEvent> = flow {
        mutex.withLock {
            require(request.prompt.length + request.system.length <= IntelligenceLimits.PROMPT_CHARS)
            val conversation = checkNotNull(engine).createConversation(
                ConversationConfig(
                    systemInstruction = Contents.of(request.system),
                    automaticToolCalling = false,
                    enableResponseFormat = request.jsonSchema != null,
                    samplerConfig = SamplerConfig(topK = 1, topP = 1.0, temperature = 0.0),
                    maxOutputToken = request.maxTokens,
                    extraContext = mapOf("enable_thinking" to false)
                )
            )
            active = conversation
            val completed = CompletableDeferred<Unit>()
            val chunks = Channel<String>(IntelligenceLimits.STREAM_BUFFER_CHUNKS)
            val received = java.util.concurrent.atomic.AtomicInteger()
            val start = SystemClock.elapsedRealtime()
            var first: Long? = null
            var chars = 0
            try {
                try {
                    conversation.sendMessageAsync(
                        request.prompt,
                        object : MessageCallback {
                            override fun onMessage(message: Message) {
                                val text = message.toString()
                                if (text.length > IntelligenceLimits.OUTPUT_CHARS ||
                                    received.addAndGet(text.length) > IntelligenceLimits.OUTPUT_CHARS ||
                                    chunks.trySend(text).isFailure
                                ) {
                                    // Never block a native callback. The consumer fails, cancels and
                                    // awaits native completion in finally before releasing its owner.
                                    chunks.close(IllegalStateException("Generation output limit exceeded"))
                                }
                            }
                            override fun onDone() {
                                chunks.close()
                                completed.complete(Unit)
                            }
                            override fun onError(throwable: Throwable) {
                                chunks.close(throwable)
                                completed.complete(Unit)
                            }
                        },
                        responseFormat = request.jsonSchema?.let { ResponseFormat.json(it) }
                    )
                } catch (
                    e: Exception
                ) {
                    completed.complete(Unit)
                    throw e
                }
                withTimeout(IntelligenceLimits.INFERENCE_TIMEOUT_MS) {
                    for (chunk in chunks) {
                        chars += chunk.length
                        require(chars <= IntelligenceLimits.OUTPUT_CHARS)
                        if (chunk.isNotEmpty()) {
                            if (first ==
                                null
                            ) {
                                first = SystemClock.elapsedRealtime() - start
                            }
                            emit(GenerationEvent.Text(chunk))
                        }
                    }
                }
                val benchmark = conversation.getBenchmarkInfo()
                emit(
                    GenerationEvent.Finished(
                        SystemClock.elapsedRealtime() - start,
                        first,
                        benchmark.lastDecodeTokensPerSecond.takeIf { it.isFinite() && it > 0 },
                        benchmark.lastPrefillTokensPerSecond.takeIf { it.isFinite() && it > 0 }
                    )
                )
            } finally {
                withContext(NonCancellable) {
                    if (!completed.isCompleted) {
                        conversation.cancelProcess()
                        completed.await()
                    }
                    active = null
                    conversation.close()
                    chunks.cancel()
                }
            }
        }
    }.flowOn(dispatcher)
    override suspend fun cancel() = withContext(dispatcher) {
        active?.cancelProcess()
        Unit
    }
    override suspend fun release() {
        cancel()
        withContext(dispatcher) {
            mutex.withLock {
                engine?.close()
                engine = null
                status = ModelStatus.UNLOADED
            }
        }
    }
    suspend fun dispose() {
        release()
        dispatcher.close()
    }
}
