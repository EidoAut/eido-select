package com.eido.select.domain

import kotlinx.coroutines.flow.Flow
import kotlinx.serialization.Serializable

object IntelligenceLimits {
    const val CONTEXT_TOKENS = 4096
    const val OUTPUT_TOKENS = 512
    const val PROMPT_CHARS = 10000
    const val OUTPUT_CHARS = 6000
    const val STREAM_BUFFER_CHUNKS = 64
    const val EMBEDDING_INPUT_TOKENS = 512
    const val HISTORY_MESSAGES = 12
    const val CANDIDATES = 5
    const val REQUIREMENT_CHARS = 200
    const val EXPLANATION_CONTACTS = 1
    const val EXPLANATION_FACTS = 4
    const val EXPLANATION_TOKENS = 256
    const val VECTOR_DIMENSIONS = 4096
    const val MODEL_BYTES = 4L * 1024 * 1024 * 1024
    const val MEMORY_RESERVE = 1024L * 1024 * 1024
    const val STORAGE_RESERVE = 256L * 1024 * 1024
    const val INFERENCE_TIMEOUT_MS = 180000L
}

@Serializable enum class InferenceBackend { CPU, GPU }

@Serializable enum class ModelPurpose { GENERATION, EMBEDDING }

@Serializable data class ModelCapabilities(
    val streaming: Boolean = true,
    val nativeTools: Boolean = false,
    val structuredExtraction: Boolean = true
)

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
    val purpose: ModelPurpose = ModelPurpose.GENERATION,
    val capabilities: ModelCapabilities = ModelCapabilities(),
    val tier: String = "Lite"
)
data class ModelConfiguration(val descriptor: ModelDescriptor, val path: String, val backend: InferenceBackend)
enum class ModelStatus { UNLOADED, INITIALIZING, READY, ERROR }
data class InitializationResult(val backend: InferenceBackend, val loadMillis: Long, val fallback: Boolean)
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
sealed interface GenerationEvent {
    data class Text(val text: String) : GenerationEvent
    data class Finished(
        val elapsedMillis: Long,
        val firstTokenMillis: Long?,
        val decodeTokensPerSecond: Double? = null,
        val prefillTokensPerSecond: Double? = null
    ) : GenerationEvent
}
interface LocalIntelligenceProvider {
    suspend fun initialize(configuration: ModelConfiguration): InitializationResult
    fun generate(request: GenerationRequest): Flow<GenerationEvent>
    suspend fun cancel()
    suspend fun release()
    fun getStatus(): ModelStatus
    fun getCapabilities(): ModelCapabilities
}

@Serializable data class ToolArguments(
    val query: String = "",
    val required: List<ToolRequirement> = emptyList(),
    val preferred: List<ToolRequirement> = emptyList(),
    val contactIds: List<String> = emptyList(),
    val excludeIds: List<String> = emptyList(),
    val maxResults: Int = IntelligenceLimits.CANDIDATES
)

@Serializable data class ToolRequirement(val field: Field, val value: String, val verifiedOnly: Boolean = false)

@Serializable data class ToolRequest(val tool: String, val arguments: ToolArguments = ToolArguments())
data class ToolDefinition(val name: String, val description: String)
data class ToolResult(val tool: String, val contacts: List<Contact>, val matches: List<Recommendation> = emptyList())

@Serializable data class ConversationMessage(
    val user: Boolean,
    val text: String,
    val verifiedResultCount: Int? = null,
    val explanationRequested: Boolean = true
)

@Serializable data class Conversation(
    val messages: List<ConversationMessage> = emptyList(),
    val lastRequest: ToolRequest? = null,
    val candidateIds: List<String> = emptyList(),
    val objective: String = ""
)
data class IntelligenceResponse(
    val text: String,
    val result: ToolResult,
    val explanationValidated: Boolean,
    val toolMillis: Long = 0,
    val endToEndMillis: Long = 0,
    val generationSkipped: Boolean = false
)
enum class IntelligenceState { IDLE, INITIALIZING, INTERPRETING, EXECUTING_TOOL, GENERATING, COMPLETED, CANCELLED, ERROR }
