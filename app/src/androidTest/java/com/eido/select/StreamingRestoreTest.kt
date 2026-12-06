/*
 * Copyright (c) 2026 EIDO AUTOMATION S.L.
 * All rights reserved.
 *
 * Purpose: Provide streaming restore test for EIDO Select.
 * Responsibility: Verify Android behavior using isolated synthetic fixtures and explicit test prerequisites.
 */

package com.eido.select

import androidx.room.Room
import androidx.test.platform.app.InstrumentationRegistry
import com.eido.select.data.EidoDatabase
import com.eido.select.data.LocalRepository
import com.eido.select.data.RoomBackupStore
import com.eido.select.domain.BackupManifest
import com.eido.select.domain.BackupRecord
import com.eido.select.domain.Contact
import com.eido.select.domain.Fact
import com.eido.select.domain.Field
import com.eido.select.domain.Interaction
import com.eido.select.domain.StreamingBackup
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.IOException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test

/** Real Room transactions against isolated synthetic storage, never the owner's databases. */
class StreamingRestoreTest {
    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    private val password = "synthetic-password".toCharArray()

    /**
     * Regression: authenticated round trip preserves data and revokes per contact sharing.
     */
    @Test fun authenticatedRoundTripPreservesDataAndRevokesPerContactSharing() = runBlocking {
        fixture { source, target ->
            val contact = Contact(
                name = "Synthetic archive owner",
                notes = "Private fixture",
                assistantVisible = true,
                lastInteraction = 777L,
                facts = listOf(Fact(Field.SKILL, "Kotlin"))
            )
            val profile = Contact(name = "Synthetic profile")
            val event = Interaction(contactId = contact.id, kind = "meeting", summary = "Synthetic", at = 100L)
            source.stage(BackupRecord.Profile(profile))
            source.stage(BackupRecord.Person(contact))
            source.stage(BackupRecord.Event(event))
            val bytes = ByteArrayOutputStream().also { source.export(it, password) {} }.toByteArray()
            val stageDb = database()
            try {
                val staging = RoomBackupStore(stageDb)
                StreamingBackup.read(ByteArrayInputStream(bytes), password) { staging.stage(it) }
                val counts = mutableListOf<Int>()
                target.restore(staging) { counts.add(it.completed) }
                assertEquals(listOf(1, 2, 3), counts)
                val restored = mutableListOf<BackupRecord>()
                target.records { restored.add(it) }
                assertEquals(BackupRecord.Profile(profile), restored[0])
                assertEquals(BackupRecord.Person(contact.copy(assistantVisible = false)), restored[1])
                assertEquals(BackupRecord.Event(event), restored[2])
            } finally {
                stageDb.close()
            }
        }
    }

    /**
     * Regression: cancellation rolls back replacement.
     */
    @Test fun cancellationRollsBackReplacement() = runBlocking {
        rollback { throw CancellationException("Synthetic cancellation") }
    }

    /**
     * Regression: storage failure rolls back replacement.
     */
    @Test fun storageFailureRollsBackReplacement() = runBlocking {
        rollback { throw IOException("Synthetic storage failure") }
    }

    /**
     * Regression: staging rejects duplicate contacts and missing interaction owners.
     */
    @Test fun stagingRejectsDuplicateContactsAndMissingInteractionOwners() = runBlocking {
        fixture { source, _ ->
            val contact = Contact(name = "Synthetic duplicate")
            source.stage(BackupRecord.Person(contact))
            try {
                source.stage(BackupRecord.Person(contact))
                fail("Duplicate accepted")
            } catch (_: IllegalArgumentException) { }
            try {
                val orphan = Interaction(contactId = Contact(name = "Missing").id, kind = "call", summary = "Synthetic")
                source.stage(BackupRecord.Event(orphan))
                fail("Broken reference accepted")
            } catch (_: IllegalArgumentException) { }
            assertEquals(BackupManifest(1, 0, false), source.manifest())
        }
    }

    /** Throws after the first inserted replacement and checks original profile, contact and FTS survive. */
    private suspend fun rollback(failure: () -> Unit) {
        val sourceDb = database()
        val targetDb = database()
        try {
            val source = RoomBackupStore(sourceDb)
            val target = RoomBackupStore(targetDb)
            val original = Contact(name = "Original synthetic architect", notes = "Keep")
            val profile = Contact(name = "Original synthetic profile")
            target.stage(BackupRecord.Person(original))
            target.stage(BackupRecord.Profile(profile))
            source.stage(BackupRecord.Person(Contact(name = "Replacement synthetic")))
            try {
                target.restore(source) { failure() }
                fail("Restore unexpectedly completed")
            } catch (expected: Exception) {
                assertTrue(expected is IOException || expected is CancellationException)
            }
            val repository = LocalRepository(targetDb)
            assertEquals(listOf(original), repository.contacts())
            assertEquals(profile, repository.profile())
            assertTrue(original.id in repository.fullText("architect"))
            assertFalse(repository.fullText("replacement").isNotEmpty())
        } finally {
            sourceDb.close()
            targetDb.close()
        }
    }

    /**
     * Creates an independent in-memory Room instance; the surrounding fixture must close it.
     */
    private fun database(): EidoDatabase = Room.inMemoryDatabaseBuilder(context, EidoDatabase::class.java).build()

    /**
     * Provides isolated synthetic input and ensures owned resources are released by the surrounding
     * test fixture.
     */
    private suspend fun fixture(block: suspend (RoomBackupStore, RoomBackupStore) -> Unit) {
        val source = database()
        val target = database()
        try {
            block(RoomBackupStore(source), RoomBackupStore(target))
        } finally {
            source.close()
            target.close()
        }
    }
}
