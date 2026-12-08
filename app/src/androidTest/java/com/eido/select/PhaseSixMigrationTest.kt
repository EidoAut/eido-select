/*
 * Copyright (c) 2026 EIDO AUTOMATION S.L.
 * All rights reserved.
 *
 * Purpose: Provide phase six migration test for EIDO Select.
 * Responsibility: Verify Android behavior using isolated synthetic fixtures and explicit test prerequisites.
 */

package com.eido.select

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.room.Room
import androidx.test.platform.app.InstrumentationRegistry
import com.eido.select.data.EidoDatabase
import com.eido.select.data.LocalRepository
import com.eido.select.domain.CardAppearance
import com.eido.select.domain.Contact
import com.eido.select.domain.Fact
import com.eido.select.domain.Field
import com.eido.select.domain.Interaction
import com.eido.select.domain.Provenance
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

/** Historical SQL fixtures use only synthetic data and exercise Room's real schema validation. */
class PhaseSixMigrationTest {
    /**
     * Regression: version one preserves user owned data.
     */
    @Test fun versionOnePreservesUserOwnedData() = runBlocking { migrate(1) }

    /**
     * Regression: version two preserves user owned data.
     */
    @Test fun versionTwoPreservesUserOwnedData() = runBlocking { migrate(2) }

    /**
     * Regression: version three retires only vectors.
     */
    @Test fun versionThreeRetiresOnlyVectors() = runBlocking { migrate(3) }

    /** Builds a single synthetic timeline entry shared by historical migration cases. */
    private fun syntheticInteraction(id: String) = Interaction(
        contactId = id,
        kind = "meeting",
        summary = "Synthetic history",
        at = 50L
    )

    /** Schema four gains summaries without changing any original record or media bytes. */
    @Test fun versionFourPreservesMedia() = runBlocking { migrate(4) }

    /** Rich synthetic payload checks that migrations preserve media and private fields. */
    private fun syntheticContact() = Contact(
        name = "Synthetic migration owner",
        email = "fixture@example.invalid",
        notes = "Private synthetic note",
        followUp = 100L,
        lastInteraction = 50L,
        assistantVisible = true,
        sharedFields = setOf("name", "SKILL"),
        facts = listOf(Fact(Field.SKILL, "PLC", Provenance.VERIFIED)),
        appearance = CardAppearance(photo = "AQID", logo = "BAUG", backdrop = "BwgJ", accent = "#123456")
    )

    /** Checks rich payloads, identifiers, facts, profile, interactions and FTS after each supported upgrade. */
    private suspend fun migrate(version: Int) {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val name = "phase6-migration-$version.db"
        val contact = syntheticContact()
        val interaction = syntheticInteraction(contact.id)
        context.deleteDatabase(name)
        try {
            seedHistoricalDatabase(context, name, version, contact, interaction)
            val migrated = Room.databaseBuilder(context, EidoDatabase::class.java, name)
                .addMigrations(
                    EidoDatabase.MIGRATION_1_2,
                    EidoDatabase.MIGRATION_2_3,
                    EidoDatabase.MIGRATION_3_4,
                    EidoDatabase.MIGRATION_4_5
                ).build()
            try {
                val repository = LocalRepository(migrated)
                assertEquals(listOf(contact), repository.contacts())
                assertEquals("", repository.summaries().single().appearance.photo)
                assertEquals(contact, repository.profile())
                assertEquals(listOf(interaction), repository.interactions(contact.id))
                assertEquals(listOf(contact.id), repository.fullText("PLC"))
                migrated.openHelper.readableDatabase.query(
                    "SELECT name FROM sqlite_master WHERE name = 'contact_embeddings'"
                ).use { assertFalse(it.moveToFirst()) }
            } finally {
                migrated.close()
            }
        } finally {
            context.deleteDatabase(name)
        }
    }

    /** Creates the pre-upgrade user records and a disposable retired vector where that schema supports it. */
    private fun seedHistoricalDatabase(
        context: Context,
        name: String,
        version: Int,
        contact: Contact,
        interaction: Interaction
    ) {
        context.openOrCreateDatabase(name, Context.MODE_PRIVATE, null).use { old ->
            createHistoricalSchema(old, version)
            old.execSQL(
                "INSERT INTO contacts VALUES (?, ?, ?, ?)",
                arrayOf<Any>(
                    contact.id,
                    contact.name,
                    contact.email,
                    Json.encodeToString(contact.copy(facts = emptyList()))
                )
            )
            old.execSQL(
                "INSERT INTO facts VALUES (?, ?, ?, ?)",
                arrayOf<Any>(contact.id, "SKILL", "PLC", "VERIFIED")
            )
            old.execSQL("INSERT INTO contact_search VALUES (?, ?)", arrayOf<Any>(contact.id, "plc"))
            old.execSQL("INSERT INTO profile VALUES (1, ?)", arrayOf<Any>(Json.encodeToString(contact)))
            old.execSQL(
                "INSERT INTO interactions VALUES (?, ?, ?, ?, ?)",
                arrayOf<Any>(
                    interaction.id,
                    contact.id,
                    interaction.kind,
                    interaction.summary,
                    interaction.at
                )
            )
            if (version == 3) {
                old.execSQL(
                    "INSERT INTO contact_embeddings VALUES (?, ?, ?, ?, ?, ?, ?)",
                    arrayOf<Any>(contact.id, "retired-fixture", "1", 1, byteArrayOf(0), "synthetic", 0L)
                )
            }
            old.version = version
        }
    }

    /** Version 1 predates exported snapshots; it is version 2 without the email index, as migration 1→2 records. */
    private fun createHistoricalSchema(database: SQLiteDatabase, version: Int) {
        val assets = InstrumentationRegistry.getInstrumentation().context.assets
        val source = assets.open("com.eido.select.data.EidoDatabase/${version.coerceAtLeast(2)}.json")
            .bufferedReader().use { it.readText() }
        val entities = Json.parseToJsonElement(source).jsonObject
            .getValue("database").jsonObject.getValue("entities").jsonArray
        for (entry in entities) {
            val entity = entry.jsonObject
            val table = entity.getValue("tableName").jsonPrimitive.content
            database.execSQL(entity.getValue("createSql").jsonPrimitive.content.replace("\${TABLE_NAME}", table))
            for (index in entity["indices"]?.jsonArray.orEmpty()) {
                val sql = index.jsonObject.getValue("createSql").jsonPrimitive.content
                if (version != 1 || !sql.contains("index_contacts_email")) {
                    database.execSQL(sql.replace("\${TABLE_NAME}", table))
                }
            }
        }
    }
}
