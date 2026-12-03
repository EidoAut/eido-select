package com.eido.select.data

import androidx.room.*
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "contacts", indices = [Index("email")])
data class ContactRow(@PrimaryKey val id: String, val name: String, val email: String, val payload: String)

@Entity(
    tableName = "facts",
    primaryKeys = ["contactId", "field", "value"],
    foreignKeys = [
        ForeignKey(
            entity = ContactRow::class,
            parentColumns = ["id"],
            childColumns = ["contactId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["field", "value"])]
)
data class FactRow(val contactId: String, val field: String, val value: String, val provenance: String)

@Fts4
@Entity(tableName = "contact_search")
data class SearchRow(val contactId: String, val text: String)

@Entity(tableName = "profile")
data class ProfileRow(@PrimaryKey val key: Int = 1, val payload: String)

@Entity(
    tableName = "interactions",
    foreignKeys = [
        ForeignKey(
            entity = ContactRow::class,
            parentColumns = ["id"],
            childColumns = ["contactId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("contactId")]
)
data class InteractionRow(
    @PrimaryKey val id: String,
    val contactId: String,
    val kind: String,
    val summary: String,
    val at: Long
)

@Dao
interface NetworkDao {
    @Query("SELECT COUNT(*) FROM contacts")
    suspend fun contactCount(): Int

    @Query("SELECT * FROM contact_embeddings WHERE modelId = :modelId")
    suspend fun embeddings(modelId: String): List<ContactEmbeddingRow>

    @Upsert suspend fun embedding(row: ContactEmbeddingRow)

    @Query("DELETE FROM contact_embeddings WHERE contactId = :id")
    suspend fun clearEmbedding(id: String)

    @Query("DELETE FROM contact_embeddings")
    suspend fun clearEmbeddings()

    @Query("SELECT * FROM contacts ORDER BY name")
    fun observe(): Flow<List<ContactRow>>

    @Query("SELECT * FROM contacts ORDER BY name")
    suspend fun contacts(): List<ContactRow>

    @Query("SELECT * FROM contacts WHERE id = :id")
    suspend fun contact(id: String): ContactRow?

    @Query("SELECT * FROM facts WHERE contactId = :id")
    suspend fun contactFacts(id: String): List<FactRow>

    @Upsert suspend fun upsert(row: ContactRow)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun facts(rows: List<FactRow>)

    @Query("SELECT * FROM facts")
    suspend fun facts(): List<FactRow>

    @Query("DELETE FROM facts WHERE contactId = :id")
    suspend fun clearFacts(id: String)

    @Query("DELETE FROM contact_search WHERE contactId = :id")
    suspend fun clearSearch(id: String)

    @Insert suspend fun index(row: SearchRow)

    @Query("SELECT contactId FROM contact_search WHERE text MATCH :query LIMIT 1000")
    suspend fun search(query: String): List<String>

    @Query("DELETE FROM contacts WHERE id = :id")
    suspend fun delete(id: String)

    @Query("SELECT * FROM profile WHERE `key` = 1")
    suspend fun profile(): ProfileRow?

    @Upsert suspend fun profile(row: ProfileRow)

    @Query("SELECT * FROM interactions WHERE contactId = :id ORDER BY at DESC")
    suspend fun interactions(id: String): List<InteractionRow>

    @Query("SELECT * FROM interactions")
    suspend fun allInteractions(): List<InteractionRow>

    @Upsert suspend fun interaction(row: InteractionRow)

    @Query("DELETE FROM contacts")
    suspend fun clearContacts()

    @Query("DELETE FROM contact_search")
    suspend fun clearSearch()

    @Query("DELETE FROM profile")
    suspend fun clearProfile()
}

@Entity(
    tableName = "contact_embeddings",
    primaryKeys = ["contactId", "modelId"],
    foreignKeys = [
        ForeignKey(
            entity = ContactRow::class,
            parentColumns = ["id"],
            childColumns = ["contactId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class ContactEmbeddingRow(
    val contactId: String,
    val modelId: String,
    val modelVersion: String,
    val dimensions: Int,
    val embedding: ByteArray,
    val sourceHash: String,
    val generatedAt: Long
)

@Database(
    entities = [ContactRow::class, FactRow::class, SearchRow::class, ProfileRow::class, InteractionRow::class, ContactEmbeddingRow::class],
    version = 3,
    exportSchema = true
)
abstract class EidoDatabase : RoomDatabase() {
    abstract fun dao(): NetworkDao
    companion object {
        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS contact_embeddings (contactId TEXT NOT NULL, modelId TEXT NOT NULL, modelVersion TEXT NOT NULL, dimensions INTEGER NOT NULL, embedding BLOB NOT NULL, sourceHash TEXT NOT NULL, generatedAt INTEGER NOT NULL, PRIMARY KEY(contactId, modelId), FOREIGN KEY(contactId) REFERENCES contacts(id) ON UPDATE NO ACTION ON DELETE CASCADE)"
                )
            }
        }
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("CREATE INDEX IF NOT EXISTS index_contacts_email ON contacts(email)")
            }
        }
    }
}
