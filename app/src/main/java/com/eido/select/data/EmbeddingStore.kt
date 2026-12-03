package com.eido.select.data

/** Private vector cache boundary. Inference cannot mutate contacts through this interface. */
interface EmbeddingStore {
    suspend fun embeddings(modelId: String): List<ContactEmbeddingRow>
    suspend fun embedding(row: ContactEmbeddingRow)
    suspend fun clearEmbedding(id: String)
    suspend fun clearEmbeddings()
}

internal class RoomEmbeddingStore(private val dao: NetworkDao) : EmbeddingStore {
    override suspend fun embeddings(modelId: String): List<ContactEmbeddingRow> = dao.embeddings(modelId)
    override suspend fun embedding(row: ContactEmbeddingRow) = dao.embedding(row)
    override suspend fun clearEmbedding(id: String) = dao.clearEmbedding(id)
    override suspend fun clearEmbeddings() = dao.clearEmbeddings()
}
