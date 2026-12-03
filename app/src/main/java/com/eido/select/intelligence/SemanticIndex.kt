package com.eido.select.intelligence

import android.content.Context
import com.eido.select.data.*
import com.eido.select.domain.*
import com.google.ai.edge.litertlm.*
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.concurrent.Executors
import kotlinx.coroutines.*

/** Index only the current authorized projection. Old hashes are never used after revocation/edit. */
class SemanticIndex(
    private val context: Context,
    private val repository: ContactRepository,
    private val cache: EmbeddingStore,
    private val consent: suspend () -> Boolean
) {
    companion object {
        const val DIMENSIONS = 256
    }
    suspend fun synchronize(contacts: List<Contact>, progress: (Int, Int) -> Unit = { _, _ -> }) = withContext(Dispatchers.IO) {
        require(contacts.size <= Limits.CONTACTS)
        withEngine { engine, model ->
            val dao = cache
            val cached = dao.embeddings(model.id).associateBy { it.contactId }
            cached.keys.filter { id -> contacts.none { it.id == id } }.forEach { dao.clearEmbedding(it) }
            contacts.forEachIndexed { index, contact ->
                ensureActive()
                check(consent())
                val source = SemanticVectors.text(contact)
                val hash = SemanticVectors.hash(source)
                val permitted = AssistantPolicy.contacts(true, listOfNotNull(repository.contact(contact.id))).firstOrNull()
                check(consent())
                if (permitted == null || SemanticVectors.hash(SemanticVectors.text(permitted)) != hash) {
                    dao.clearEmbedding(contact.id)
                    return@forEachIndexed
                }
                val old = cached[contact.id]
                if (old?.sourceHash != hash || old.modelVersion != model.version) {
                    val vector = embed(engine, "title: ${contact.role} | text: $source")
                    check(consent())
                    val fresh = AssistantPolicy.contacts(
                        true,
                        listOfNotNull(repository.contact(contact.id))
                    ).firstOrNull()
                    if (fresh != null && SemanticVectors.hash(SemanticVectors.text(fresh)) == hash) {
                        dao.embedding(
                            ContactEmbeddingRow(
                                contact.id,
                                model.id,
                                model.version,
                                vector.size,
                                encode(vector),
                                hash,
                                System.currentTimeMillis()
                            )
                        )
                    }
                }
                progress(index + 1, contacts.size)
            }
        }
    }
    suspend fun similarities(query: String, contacts: List<Contact>): Map<String, Double> = withContext(Dispatchers.IO) {
        require(query.length <= Limits.QUERY && contacts.size <= Limits.CONTACTS)
        if (query.isBlank()) return@withContext emptyMap()
        withEngine { engine, model ->
            check(consent())
            val queryVector = embed(engine, "task: search result | query: $query")
            val projections = contacts.associateBy { it.id }
            cache.embeddings(model.id).mapNotNull { row ->
                val contact = projections[row.contactId] ?: return@mapNotNull null
                if (row.modelVersion != model.version ||
                    row.sourceHash != SemanticVectors.hash(SemanticVectors.text(contact))
                ) {
                    return@mapNotNull null
                }
                row.contactId to SemanticVectors.cosine(queryVector, decode(row))
            }.toMap().also { check(consent()) }
        }
    }
    private suspend fun <T> withEngine(block: suspend (EmbeddingEngine, ModelDescriptor) -> T): T {
        val model = ModelCatalog.models.first { it.purpose == ModelPurpose.EMBEDDING }
        val store = ModelStore(context)
        withContext(Dispatchers.IO) { store.verify(model) }
        check(consent())
        DeviceCapabilityDetector(context).requireCapacity(model)
        // Suspensions in Room/consent resume on this same owner, never an arbitrary IO worker.
        Executors.newSingleThreadExecutor { Thread(it, "eido-embedding") }.asCoroutineDispatcher().use { owner ->
            return withContext(owner) {
                Engine.setNativeMinLogSeverity(LogSeverity.INFINITY)
                val cache = context.cacheDir.resolve("models/${model.id}").apply { mkdirs() }
                val engine = EmbeddingEngine(
                    EmbeddingEngineConfig(
                        modelPath = store.file(model).path,
                        backend = Backend.CPU(),
                        maxInputLength = IntelligenceLimits.EMBEDDING_INPUT_TOKENS,
                        cacheDir = cache.path
                    )
                )
                try {
                    engine.initialize()
                    currentCoroutineContext().ensureActive()
                    block(engine, model)
                } finally {
                    engine.close()
                }
            }
        }
    }

    private fun embed(engine: EmbeddingEngine, text: String): FloatArray = engine.computeEmbedding(
        listOf(InputData.Text(text.take(Limits.TEXT))),
        EmbeddingOptions(normalize = true, outputSize = DIMENSIONS)
    ).embedding.also {
        require(it.size == DIMENSIONS && it.all(Float::isFinite))
    }
    private fun encode(vector: FloatArray): ByteArray = ByteBuffer.allocate(vector.size * Float.SIZE_BYTES).order(ByteOrder.LITTLE_ENDIAN).apply {
        vector.forEach { putFloat(it) }
    }.array()
    private fun decode(row: ContactEmbeddingRow): FloatArray {
        require(row.dimensions == DIMENSIONS && row.embedding.size == DIMENSIONS * Float.SIZE_BYTES)
        val buffer = ByteBuffer.wrap(row.embedding).order(ByteOrder.LITTLE_ENDIAN)
        return FloatArray(DIMENSIONS) { buffer.float }
    }
}
