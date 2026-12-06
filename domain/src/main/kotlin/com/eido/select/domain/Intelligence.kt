/*
 * Copyright (c) 2026 EIDO AUTOMATION S.L.
 * All rights reserved.
 *
 * Purpose: Provide intelligence for EIDO Select.
 * Responsibility: Own domain rules and immutable contracts independently of Android adapters.
 */

package com.eido.select.domain

import kotlinx.coroutines.flow.Flow
import kotlinx.serialization.Serializable

/**
 * Central bounds for prompt/history sizes, model resources and native inference work.
 */
object IntelligenceLimits {
    const val CONTEXT_TOKENS = 4096
    const val OUTPUT_TOKENS = 512
    const val PROMPT_CHARS = 10000
    const val OUTPUT_CHARS = 6000
    const val STREAM_BUFFER_CHUNKS = 64
    const val HISTORY_MESSAGES = 12
    const val CANDIDATES = 5
    const val REQUIREMENT_CHARS = 200
    const val EXPLANATION_CONTACTS = 1
    const val EXPLANATION_FACTS = 4
    const val EXPLANATION_TOKENS = 256
    const val MODEL_BYTES = 4L * 1024 * 1024 * 1024
    const val MEMORY_RESERVE = 1024L * 1024 * 1024
    const val INFERENCE_TIMEOUT_MS = 180000L
}

/**
 * Backend identifiers understood by local runtime configuration; supported choices come from the
 * catalog.
 */
@Serializable enum class InferenceBackend { CPU, GPU }

/**
 * Declared adapter features; these flags do not measure model quality or throughput.
 */
@Serializable data class ModelCapabilities(
    val streaming: Boolean = true,
    val nativeTools: Boolean = false,
    val structuredExtraction: Boolean = true
)

/**
 * Pinned model identity, artifact hash, resource requirements and upstream licensing metadata.
 */
@Serializable data class ModelDescriptor(
    val id: String,
    val displayName: String,
    val version: String,
    val architecture: String,
    val parameterCount: String,
    val quantization: String,
    val fileSize: Long,
    val downloadUrl: String,
    val sha256: String,
    val license: String,
    val licenseUrl: String,
    val supportedLanguages: List<String>,
    val supportedBackends: List<InferenceBackend>,
    val contextLength: Int,
    val recommendedMemory: Long,
    val capabilities: ModelCapabilities = ModelCapabilities()
)

/**
 * One verified model file and requested backend passed to the native adapter.
 */
data class ModelConfiguration(val descriptor: ModelDescriptor, val path: String, val backend: InferenceBackend)

/**
 * Native engine lifecycle state, independent of the current conversation's retrieval stage.
 */
enum class ModelStatus { UNLOADED, INITIALIZING, READY, ERROR }

/**
 * Observed initialization backend and duration in milliseconds, including backend fallback status.
 */
data class InitializationResult(val backend: InferenceBackend, val loadMillis: Long, val fallback: Boolean)

/**
 * Bounded model input and optional schema; construction rejects excessive text or token limits.
 */
data class GenerationRequest(
    val system: String,
    val prompt: String,
    val maxTokens: Int = IntelligenceLimits.OUTPUT_TOKENS,
    val jsonSchema: String? = null
) {
    init {
        require(maxTokens in 1..IntelligenceLimits.OUTPUT_TOKENS)
        require(system.length.toLong() + prompt.length <= IntelligenceLimits.PROMPT_CHARS)
        require(jsonSchema == null || jsonSchema.length <= IntelligenceLimits.PROMPT_CHARS)
    }
}

/**
 * Streaming model output or terminal observed timing, emitted by the owning inference adapter.
 */
sealed interface GenerationEvent {
    /**
     * One incremental model text chunk; callers must retain the aggregate output limit.
     */
    data class Text(val text: String) : GenerationEvent

    /**
     * Observed generation timing; null throughput means unavailable measurement, never inferred
     * performance.
     */
    data class Finished(
        val elapsedMillis: Long,
        val firstTokenMillis: Long?,
        val decodeTokensPerSecond: Double? = null,
        val prefillTokensPerSecond: Double? = null
    ) : GenerationEvent
}

/**
 * Local native engine contract: serialize ownership and await cancellation before releasing resources.
 */
interface LocalIntelligenceProvider {
    /**
     * Verifies and loads the configured local model; failure must not retain an orphan native engine.
     */
    suspend fun initialize(configuration: ModelConfiguration): InitializationResult

    /**
     * Produces bounded generation events; the caller owns collection and cooperative cancellation.
     */
    fun generate(request: GenerationRequest): Flow<GenerationEvent>

    /**
     * Requests cancellation of current native work without releasing resources still in use.
     */
    suspend fun cancel()

    /**
     * Stops admission, cancels and awaits active native work before releasing the model.
     */
    suspend fun release()

    /**
     * Returns the latest observed lifecycle state without loading a model.
     */
    fun getStatus(): ModelStatus

    /**
     * Returns the configured model capabilities without asserting measured quality.
     */
    fun getCapabilities(): ModelCapabilities
}

/**
 * Untrusted extracted search parameters; ToolRegistry validates and authorizes before deterministic
 * execution.
 */
@Serializable data class ToolArguments(
    val query: String = "",
    val required: List<ToolRequirement> = emptyList(),
    val preferred: List<ToolRequirement> = emptyList(),
    val contactIds: List<String> = emptyList(),
    val excludeIds: List<String> = emptyList(),
    val maxResults: Int = IntelligenceLimits.CANDIDATES
)

/**
 * One extracted professional criterion; mandatory semantics are established by its argument
 * collection.
 */
@Serializable data class ToolRequirement(val field: Field, val value: String, val verifiedOnly: Boolean = false)

/**
 * Model-proposed read-only operation and arguments, not an executable capability grant.
 */
@Serializable data class ToolRequest(val tool: String, val arguments: ToolArguments = ToolArguments())

/**
 * Name and description of a supported read-only operation for bounded planner context.
 */
data class ToolDefinition(val name: String, val description: String)

/**
 * Authorized deterministic result projection and optional match evidence in engine-owned order.
 */
data class ToolResult(val tool: String, val contacts: List<Contact>, val matches: List<Recommendation> = emptyList())

/**
 * Stored user/assistant turn; an absent verified count differs from a zero-result search.
 */
@Serializable data class ConversationMessage(
    val user: Boolean,
    val text: String,
    val verifiedResultCount: Int? = null,
    val explanationRequested: Boolean = true
)

/**
 * Bounded conversational context; restored identifiers must be reauthorized before retrieval or
 * writing.
 */
@Serializable data class Conversation(
    val messages: List<ConversationMessage> = emptyList(),
    val lastRequest: ToolRequest? = null,
    val candidateIds: List<String> = emptyList(),
    val objective: String = ""
)

/**
 * One completed engine result with validated writing status and measured elapsed milliseconds.
 */
data class IntelligenceResponse(
    val text: String,
    val result: ToolResult,
    val explanationValidated: Boolean,
    val toolMillis: Long = 0,
    val endToEndMillis: Long = 0,
    val generationSkipped: Boolean = false
)

/**
 * Presentation-visible stages of local preparation, interpretation, retrieval, writing and
 * termination.
 */
enum class IntelligenceState {
    IDLE,
    INITIALIZING,
    INTERPRETING,
    EXECUTING_TOOL,
    GENERATING,
    COMPLETED,
    CANCELLED,
    ERROR
}
