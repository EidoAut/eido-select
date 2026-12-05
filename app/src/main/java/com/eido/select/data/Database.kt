/*
 * Copyright (c) 2026 EIDO AUTOMATION S.L.
 * All rights reserved.
 *
 * Purpose: Provide database for EIDO Select.
 * Responsibility: Manage app-private persistence and distinguish real records from synthetic demo data.
 */

package com.eido.select.data

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Fts4
import androidx.room.Index
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.RoomDatabase
import androidx.room.Upsert
import androidx.room.execSQL
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.eido.select.domain.Limits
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
    @Query("SELECT id FROM contacts WHERE id > :after ORDER BY id LIMIT :limit")
    suspend fun contactIdsAfter(after: String, limit: Int): List<String>

    @Query("SELECT * FROM interactions WHERE id > :after ORDER BY id LIMIT :limit")
    suspend fun interactionsAfter(after: String, limit: Int): List<InteractionRow>

    @Query("SELECT COUNT(*) FROM interactions")
    suspend fun interactionCount(): Int

    @Query("SELECT * FROM interactions WHERE id = :id")
    suspend fun interactionById(id: String): InteractionRow?

    @Query("SELECT COUNT(*) FROM contacts")
    suspend fun contactCount(): Int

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

    @Query("SELECT contactId FROM contact_search WHERE text MATCH :query LIMIT :limit")
    suspend fun search(query: String, limit: Int = Limits.FTS_CANDIDATES): List<String>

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

@Database(
    entities = [ContactRow::class, FactRow::class, SearchRow::class, ProfileRow::class, InteractionRow::class],
    version = 4,
    exportSchema = true
)
abstract class EidoDatabase : RoomDatabase() {
    abstract fun dao(): NetworkDao
    companion object {
        /** Retires generated vectors only; all user-owned tables and payloads remain unchanged. */
        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("DROP TABLE IF EXISTS contact_embeddings")
            }
        }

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
