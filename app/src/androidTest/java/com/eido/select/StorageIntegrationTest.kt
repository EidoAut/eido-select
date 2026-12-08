/*
 * Copyright (c) 2026 EIDO AUTOMATION S.L.
 * All rights reserved.
 *
 * Purpose: Provide storage integration test for EIDO Select.
 * Responsibility: Verify Android behavior using isolated synthetic fixtures and explicit test prerequisites.
 */

package com.eido.select

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.eido.select.data.EidoDatabase
import com.eido.select.data.LocalRepository
import com.eido.select.domain.Archive
import com.eido.select.domain.CardCodec
import com.eido.select.domain.Contact
import com.eido.select.domain.Fact
import com.eido.select.domain.Field
import com.eido.select.domain.Interaction
import com.eido.select.integrations.CardImages
import com.google.zxing.BinaryBitmap
import com.google.zxing.MultiFormatReader
import com.google.zxing.RGBLuminanceSource
import com.google.zxing.common.HybridBinarizer
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Regression scenarios for storage integration using explicitly controlled test inputs.
 */
@RunWith(AndroidJUnit4::class)
class StorageIntegrationTest {
    private lateinit var db: EidoDatabase
    private lateinit var repository: LocalRepository

    /**
     * Creates the in-memory Room database used exclusively by the current test.
     */
    @Before fun setup() {
        db =
            Room.inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext(), EidoDatabase::class.java).build()
        repository =
            LocalRepository(db)
    }

    /**
     * Closes the in-memory Room fixture after each test.
     */
    @After fun close() {
        db.close()
    }

    /**
     * Regression: contact crud and fts.
     */
    @Test fun contactCrudAndFts() = runBlocking {
        val c = Contact(name = "María Test", facts = listOf(Fact(Field.SKILL, "Siemens TIA Portal")))
        repository.save(c)
        assertEquals(c, repository.contacts().single())
        assertEquals(listOf(c.id), repository.fullText("Siemens"))
        repository.save(c.copy(name = "Updated", facts = listOf(Fact(Field.SKILL, "Fanuc"))))
        assertTrue(repository.fullText("Siemens").isEmpty())
        assertEquals(listOf(c.id), repository.fullText("Fanuc"))
        repository.delete(c.id)
        assertTrue(repository.contacts().isEmpty())
        assertTrue(repository.fullText("Fanuc").isEmpty())
        assertTrue(db.dao().facts().isEmpty())
    }

    /**
     * Regression: profile and backup restore.
     */
    @Test fun profileAndBackupRestore() = runBlocking {
        val contact = Contact(name = "Test", assistantVisible = true)
        repository.save(contact)
        repository.saveProfile(contact)
        repository.addInteraction(Interaction(contactId = contact.id, kind = "meeting", summary = "Synthetic meeting"))
        val archive = repository.backup()
        repository.clear()
        repository.restore(archive)
        assertEquals(contact, repository.profile())
        assertEquals(1, repository.interactions(contact.id).size)
        assertFalse(repository.contacts().single().assistantVisible)
    }

    /**
     * Regression: restore rejects broken references without deleting data.
     */
    @Test fun restoreRejectsBrokenReferencesWithoutDeletingData() = runBlocking {
        repository.save(Contact(name = "Keep"))
        try {
            repository.restore(
                Archive(
                    contacts = emptyList(),
                    interactions = listOf(Interaction(contactId = "missing", kind = "meeting", summary = "bad"))
                )
            )
            fail()
        } catch (
            _: IllegalArgumentException
        ) { }
        assertEquals("Keep", repository.contacts().single().name)
    }

    /**
     * Regression: qr generation and decoding.
     */
    @Test fun qrGenerationAndDecoding() {
        val contact = Contact(name = "QR María", company = "Example", sharedFields = setOf("name", "company"))
        val bitmap = CardImages.qr(contact)
        val pixels = IntArray(bitmap.width * bitmap.height)
        bitmap.getPixels(pixels, 0, bitmap.width, 0, 0, bitmap.width, bitmap.height)
        val decoded = MultiFormatReader().decode(
            BinaryBitmap(HybridBinarizer(RGBLuminanceSource(bitmap.width, bitmap.height, pixels)))
        ).text
        assertEquals(contact.name, CardCodec.decode(decoded).contacts.single().name)
    }

    /**
     * Regression: file database persists across reopen.
     */
    @Test fun fileDatabasePersistsAcrossReopen() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val name = "persistence-test.db"
        context.deleteDatabase(name)
        val first = Room.databaseBuilder(context, EidoDatabase::class.java, name).build()
        LocalRepository(first).save(Contact(name = "Persistent"))
        first.close()
        val second = Room.databaseBuilder(context, EidoDatabase::class.java, name).build()
        assertEquals("Persistent", LocalRepository(second).contacts().single().name)
        second.close()
        context.deleteDatabase(name)
        Unit
    }

    /**
     * Regression: migration one to two preserves records.
     */
    // Keep the historical schema and preservation assertions together for migration review.
    @Suppress("LongMethod")
    @Test
    fun migrationOneToTwoPreservesRecords() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val name = "migration-test.db"
        context.deleteDatabase(name)
        val old = context.openOrCreateDatabase(name, Context.MODE_PRIVATE, null)
        old.execSQL(
            (
                "CREATE TABLE contacts (id TEXT NOT NULL PRIMARY KEY, name TEXT NOT NULL, email " +
                    "TEXT NOT NULL, payload TEXT NOT NULL)"
                )
        )
        old.execSQL(
            (
                "CREATE TABLE facts (contactId TEXT NOT NULL, field TEXT NOT NULL, value TEXT " +
                    "NOT NULL, provenance TEXT NOT NULL, PRIMARY KEY(contactId, field, value), " +
                    "FOREIGN KEY(contactId) REFERENCES contacts(id) ON UPDATE NO ACTION ON DELETE " +
                    "CASCADE)"
                )
        )
        old.execSQL("CREATE INDEX index_facts_field_value ON facts(field, value)")
        old.execSQL("CREATE VIRTUAL TABLE contact_search USING FTS4(contactId TEXT NOT NULL, text TEXT NOT NULL)")
        old.execSQL("CREATE TABLE profile (`key` INTEGER NOT NULL PRIMARY KEY, payload TEXT NOT NULL)")
        old.execSQL(
            (
                "CREATE TABLE interactions (id TEXT NOT NULL PRIMARY KEY, contactId TEXT NOT " +
                    "NULL, kind TEXT NOT NULL, summary TEXT NOT NULL, at INTEGER NOT NULL, FOREIGN " +
                    "KEY(contactId) REFERENCES contacts(id) ON UPDATE NO ACTION ON DELETE CASCADE)"
                )
        )
        old.execSQL("CREATE INDEX index_interactions_contactId ON interactions(contactId)")
        old.execSQL(
            "INSERT INTO contacts VALUES (?, ?, ?, ?)",
            arrayOf("test-id", "Keep", "", """{"id":"test-id","name":"Keep"}""")
        )
        old.version = 1
        old.close()
        val migrated = Room.databaseBuilder(
            context,
            EidoDatabase::class.java,
            name
        ).addMigrations(
            EidoDatabase.MIGRATION_1_2,
            EidoDatabase.MIGRATION_2_3,
            EidoDatabase.MIGRATION_3_4,
            EidoDatabase.MIGRATION_4_5
        ).build()
        assertEquals("Keep", migrated.dao().contacts().single().name)
        migrated.close()
        context.deleteDatabase(name)
        Unit
    }
}
