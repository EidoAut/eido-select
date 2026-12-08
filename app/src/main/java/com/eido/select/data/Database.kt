/*
 * Copyright (c) 2026 EIDO AUTOMATION S.L.
 * All rights reserved.
 *
 * Purpose: Provide database for EIDO Select.
 * Responsibility: Manage app-private persistence and distinguish real records from synthetic demo data.
 */

package com.eido.select.data

import androidx.room.ColumnInfo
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
import com.eido.select.domain.Contact
import com.eido.select.domain.Limits
import com.eido.select.domain.withoutMedia
import kotlinx.coroutines.flow.Flow
import kotlinx.serialization.json.Json

/**
 * Persisted contact payload keyed by stable identity; facts and search terms have separate tables.
 */
@Entity(tableName = "contacts", indices = [Index("email")])
data class ContactRow(
    @PrimaryKey val id: String,
    val name: String,
    val email: String,
    val payload: String,
    @ColumnInfo(defaultValue = "''") val summary: String = ""
)

/**
 * Persisted professional fact owned by one contact, including its declared or verified provenance.
 */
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

/**
 * Full-text index payload rebuilt from validated contact data; never an authorization boundary.
 */
@Fts4
@Entity(tableName = "contact_search")
data class SearchRow(val contactId: String, val text: String)

/**
 * Singleton owner-card payload stored separately from network contacts.
 */
@Entity(tableName = "profile")
data class ProfileRow(@PrimaryKey val key: Int = 1, val payload: String)

/**
 * Private interaction history linked to a contact and expressed in epoch milliseconds.
 */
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

/**
 * Room access primitives; callers own transactions, validation and assistant field projection.
 */
@Dao
interface NetworkDao {

    /**
     * Reads a bounded stable-ID page for streaming archive traversal.
     */
    @Query("SELECT id FROM contacts WHERE id > :after ORDER BY id LIMIT :limit")
    suspend fun contactIdsAfter(after: String, limit: Int): List<String>

    /**
     * Reads a bounded interaction page for streaming archive traversal.
     */

    @Query("SELECT * FROM interactions WHERE id > :after ORDER BY id LIMIT :limit")
    suspend fun interactionsAfter(after: String, limit: Int): List<InteractionRow>

    /**
     * Counts persisted interaction rows without materializing payloads.
     */

    @Query("SELECT COUNT(*) FROM interactions")
    suspend fun interactionCount(): Int

    /**
     * Returns the matching interaction row or null.
     */

    @Query("SELECT * FROM interactions WHERE id = :id")
    suspend fun interactionById(id: String): InteractionRow?

    /**
     * Counts contacts for storage-capacity admission.
     */

    @Query("SELECT COUNT(*) FROM contacts")
    suspend fun contactCount(): Int

    /**
     * Observes contact rows ordered by display name.
     */

    @Query("SELECT id FROM contacts ORDER BY name")
    fun observe(): Flow<List<String>>

    /** Reads media-free payloads for search and visible-list snapshots. */
    @Query("SELECT id, name, email, summary AS payload, summary FROM contacts ORDER BY name")
    suspend fun summaries(): List<ContactRow>

    /**
     * Reads contact rows ordered by display name.
     */

    @Query("SELECT * FROM contacts ORDER BY name")
    suspend fun contacts(): List<ContactRow>

    /**
     * Reads a contact row by stable identity or returns null.
     */

    @Query("SELECT * FROM contacts WHERE id = :id")
    suspend fun contact(id: String): ContactRow?

    /**
     * Reads normalized facts owned by one contact.
     */

    @Query("SELECT * FROM facts WHERE contactId = :id")
    suspend fun contactFacts(id: String): List<FactRow>

    /**
     * Inserts or updates the contact row using Room conflict semantics.
     */

    @Upsert suspend fun upsert(row: ContactRow)

    /**
     * Reads professional facts matching the supplied Room query without applying assistant
     * authorization.
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun facts(rows: List<FactRow>)

    /**
     * Reads or writes normalized fact rows within the caller-owned transaction.
     */

    @Query("SELECT * FROM facts")
    suspend fun facts(): List<FactRow>

    /**
     * Deletes only the selected contact facts before replacement.
     */

    @Query("DELETE FROM facts WHERE contactId = :id")
    suspend fun clearFacts(id: String)

    /**
     * Deletes the selected or complete generated full-text index as requested.
     */

    @Query("DELETE FROM contact_search WHERE contactId = :id")
    suspend fun clearSearch(id: String)

    /**
     * Adds a generated full-text row for deterministic literal candidate retrieval.
     */

    @Insert suspend fun index(row: SearchRow)

    /**
     * Queries the full-text index and returns matching stable contact identifiers.
     */
    @Query("SELECT contactId FROM contact_search WHERE text MATCH :query LIMIT :limit")
    suspend fun search(query: String, limit: Int = Limits.FTS_CANDIDATES): List<String>

    /**
     * Deletes the selected contact; schema foreign keys own dependent-row cleanup.
     */

    @Query("DELETE FROM contacts WHERE id = :id")
    suspend fun delete(id: String)

    /**
     * Reads or replaces the singleton owner-card row.
     */

    @Query("SELECT * FROM profile WHERE `key` = 1")
    suspend fun profile(): ProfileRow?

    /**
     * Reads or replaces the singleton owner-card row.
     */

    @Upsert suspend fun profile(row: ProfileRow)

    /**
     * Observes or reads private activity rows for the selected contact.
     */
    @Query("SELECT * FROM interactions WHERE contactId = :id ORDER BY at DESC")
    suspend fun interactions(id: String): List<InteractionRow>

    /**
     * Reads all private interaction rows for the legacy bounded archive.
     */

    @Query("SELECT * FROM interactions")
    suspend fun allInteractions(): List<InteractionRow>

    /**
     * Inserts or updates a private timeline row.
     */

    @Upsert suspend fun interaction(row: InteractionRow)

    /**
     * Deletes contact rows within the caller-owned clear/restore transaction.
     */
    @Query("DELETE FROM contacts")
    suspend fun clearContacts()

    /**
     * Deletes the selected or complete generated full-text index as requested.
     */

    @Query("DELETE FROM contact_search")
    suspend fun clearSearch()

    /**
     * Deletes the singleton owner-card row from this database.
     */

    @Query("DELETE FROM profile")
    suspend fun clearProfile()
}

/**
 * Versioned Room storage with explicit data-preserving migrations and no destructive fallback.
 */
@Database(
    entities = [ContactRow::class, FactRow::class, SearchRow::class, ProfileRow::class, InteractionRow::class],
    version = 5,
    exportSchema = true
)
abstract class EidoDatabase : RoomDatabase() {

    /**
     * Exposes the Room-generated query adapter for this database instance.
     */
    abstract fun dao(): NetworkDao

    /**
     * Shared constants and construction rules for Database; no per-instance mutable user state.
     */
    companion object {
        /** Backfills one record at a time; original payloads and all media remain byte-for-byte intact. */
        val MIGRATION_4_5 = object : Migration(4, 5) {
            /** Backfills media-free summaries without rewriting authoritative contact payloads. */
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE contacts ADD COLUMN summary TEXT NOT NULL DEFAULT ''")
                db.query("SELECT id, payload FROM contacts").use { rows ->
                    while (rows.moveToNext()) {
                        val contact = Json.decodeFromString<Contact>(rows.getString(1))
                        db.execSQL(
                            "UPDATE contacts SET summary = ? WHERE id = ?",
                            arrayOf(Json.encodeToString(contact.withoutMedia()), rows.getString(0))
                        )
                    }
                }
            }
        }

        /** Retires generated vectors only; all user-owned tables and payloads remain unchanged. */
        val MIGRATION_3_4 = object : Migration(3, 4) {

            /**
             * Applies this historical schema transition without rewriting user contact payloads.
             */
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("DROP TABLE IF EXISTS contact_embeddings")
            }
        }

        val MIGRATION_2_3 = object : Migration(2, 3) {

            /**
             * Applies this historical schema transition without rewriting user contact payloads.
             */
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    (
                        "CREATE TABLE IF NOT EXISTS contact_embeddings (contactId TEXT NOT NULL, modelId " +
                            "TEXT NOT NULL, modelVersion TEXT NOT NULL, dimensions INTEGER NOT NULL, " +
                            "embedding BLOB NOT NULL, sourceHash TEXT NOT NULL, generatedAt INTEGER NOT " +
                            "NULL, PRIMARY KEY(contactId, modelId), FOREIGN KEY(contactId) REFERENCES " +
                            "contacts(id) ON UPDATE NO ACTION ON DELETE CASCADE)"
                        )
                )
            }
        }
        val MIGRATION_1_2 = object : Migration(1, 2) {

            /**
             * Applies this historical schema transition without rewriting user contact payloads.
             */
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("CREATE INDEX IF NOT EXISTS index_contacts_email ON contacts(email)")
            }
        }
    }
}
