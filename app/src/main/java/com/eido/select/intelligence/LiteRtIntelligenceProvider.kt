/*
 * Copyright (c) 2026 EIDO AUTOMATION S.L.
 * All rights reserved.
 *
 * Purpose: Provide lite rt intelligence provider for EIDO Select.
 * Responsibility: Provide bounded local intelligence infrastructure without remote inference.
 */

package com.eido.select.intelligence

import android.content.Context
import android.os.SystemClock
import com.eido.select.domain.GenerationEvent
import com.eido.select.domain.GenerationRequest
import com.eido.select.domain.InferenceBackend
import com.eido.select.domain.InitializationResult
import com.eido.select.domain.IntelligenceLimits
import com.eido.select.domain.LocalIntelligenceProvider
import com.eido.select.domain.ModelCapabilities
import com.eido.select.domain.ModelConfiguration
import com.eido.select.domain.ModelStatus
import com.google.ai.edge.litertlm.Backend
import com.google.ai.edge.litertlm.Contents
import com.google.ai.edge.litertlm.ConversationConfig
import com.google.ai.edge.litertlm.Engine
import com.google.ai.edge.litertlm.EngineConfig
import com.google.ai.edge.litertlm.ExperimentalApi
import com.google.ai.edge.litertlm.ExperimentalFlags
import com.google.ai.edge.litertlm.LogSeverity
import com.google.ai.edge.litertlm.Message
import com.google.ai.edge.litertlm.MessageCallback
import com.google.ai.edge.litertlm.ResponseFormat
import com.google.ai.edge.litertlm.SamplerConfig
import com.google.ai.edge.litertlm.benchmark
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.concurrent.Executors
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.asCoroutineDispatcher
import kotlinx.coroutines.cancel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout

/** A single native owner thread; cancellation waits for the native completion callback before close. */
@OptIn(ExperimentalApi::class)
class LiteRtIntelligenceProvider @Inject constructor(
    @ApplicationContext
    private val context: Context
) : LocalIntelligenceProvider {
    private val dispatcher = Executors.newSingleThreadExecutor { r ->
        Thread(r, "eido-inference")
    }.asCoroutineDispatcher()
    private val mutex = Mutex()
    private val pendingReleases = java.util.concurrent.atomic.AtomicInteger()

    @Volatile private var disposed = false
    private var engine: Engine? = null
    private var active: com.google.ai.edge.litertlm.Conversation? = null

    /**
     * Reads the latest native lifecycle state without loading or generating.
     */

    @Volatile private var status = ModelStatus.UNLOADED

    @Volatile private var capabilities = ModelCapabilities()

    /**
     * Returns the current native lifecycle snapshot without initializing or invoking the engine.
     */
    override fun getStatus() = status

    /**
     * Returns the active model capability descriptor without making quality guarantees.
     */
    override fun getCapabilities() = capabilities

    /**
     * Verifies the pinned model and initializes its CPU engine exclusively on the native owner thread.
     */
    override suspend fun initialize(configuration: ModelConfiguration): InitializationResult = withContext(dispatcher) {
        exclusive {
            verifyConfiguration(configuration)
            check(active == null)
            engine?.close()
            engine = null
            status = ModelStatus.INITIALIZING
            val start = SystemClock.elapsedRealtime()
            try {
                DeviceCapabilityDetector(context).requireCapacity(configuration.descriptor)
                engine = loadCpu(configuration)
                currentCoroutineContext().ensureActive()
                capabilities = configuration.descriptor.capabilities
                status = ModelStatus.READY
                InitializationResult(InferenceBackend.CPU, SystemClock.elapsedRealtime() - start, false)
            } catch (e: Exception) {
                engine?.close()
                engine = null
                status = if (e is CancellationException) ModelStatus.UNLOADED else ModelStatus.ERROR
                throw e
            }
        }
    }

    /** Every load checks the pinned product identity, private path and complete file hash. */
    private suspend fun verifyConfiguration(configuration: ModelConfiguration) {
        require(configuration.descriptor == IntegratedModel.descriptor)
        require(configuration.backend == InferenceBackend.CPU)
        val store = ModelStore(context)
        val expected = store.file(configuration.descriptor).canonicalFile
        require(java.io.File(configuration.path).canonicalFile == expected)
        store.verify(configuration.descriptor)
    }

    /** CPU is the only supported backend; failed initialization retains no orphaned native handle. */
    private fun loadCpu(configuration: ModelConfiguration): Engine {
        Engine.setNativeMinLogSeverity(LogSeverity.INFINITY)
        ExperimentalFlags.enableBenchmark = true
        val candidate = Engine(
            EngineConfig(
                configuration.path,
                backend = Backend.CPU(),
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

    /**
     * Streams bounded native output while holding exclusive ownership until native completion and
     * close.
     */

    override fun generate(request: GenerationRequest): Flow<GenerationEvent> = flow {
        exclusive {
            check(status == ModelStatus.READY) { "Intelligence is not ready" }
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

                            /**
                             * Offers bounded output without blocking a native callback; overflow fails
                             * the consumer.
                             */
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

                            /**
                             * Signals native completion and closes the output stream.
                             */
                            override fun onDone() {
                                chunks.close()
                                completed.complete(Unit)
                            }

                            /**
                             * Preserves the native failure and signals completion so owner cleanup can
                             * proceed.
                             */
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
                    conversation.close()
                    active = null
                    chunks.cancel()
                }
            }
        }
    }.flowOn(dispatcher)

    /**
     * Requests native cancellation on its owner dispatcher without closing an active conversation.
     */
    override suspend fun cancel() = withContext(dispatcher) {
        active?.cancelProcess()
        Unit
    }

    /** Rejects queued generations: a caller must retry after the current native owner becomes idle. */
    @Suppress("TooGenericExceptionCaught") // Native boundary: mark failure and rethrow; never swallow it.
    private suspend fun <T> exclusive(block: suspend () -> T): T {
        check(!disposed && pendingReleases.get() == 0) { "Intelligence is shutting down" }
        check(mutex.tryLock()) { "Intelligence is busy" }
        return try {
            block()
        } catch (unavailable: LinkageError) {
            status = ModelStatus.ERROR
            throw IllegalStateException("Native runtime is unavailable", unavailable)
        } catch (failure: Exception) {
            if (failure !is CancellationException) status = ModelStatus.ERROR
            throw failure
        } finally {
            mutex.unlock()
        }
    }

    /** Stops admission before cancelling; native completion is awaited before engine destruction. */
    override suspend fun release() {
        pendingReleases.incrementAndGet()
        try {
            withContext(NonCancellable + dispatcher) {
                active?.cancelProcess()
                mutex.withLock {
                    check(active == null) { "Native completion has not been confirmed" }
                    engine?.close()
                    engine = null
                    status = ModelStatus.UNLOADED
                }
            }
        } finally {
            pendingReleases.decrementAndGet()
        }
    }

    /** Final process-owner cleanup. This provider cannot be reused after dispatcher shutdown. */
    suspend fun dispose() {
        disposed = true
        release()
        dispatcher.close()
    }
}
