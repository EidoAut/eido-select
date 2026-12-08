/*
 * Copyright (c) 2026 EIDO AUTOMATION S.L.
 * SPDX-License-Identifier: MIT
 * Purpose: Guard defects reproduced during the complete audit.
 * Responsibility: Exercise isolated persistence and draft restoration behavior.
 */
package com.eido.select

import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performTextReplacement
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.eido.select.data.EidoDatabase
import com.eido.select.data.LocalRepository
import com.eido.select.domain.Contact
import com.eido.select.ui.EidoTheme
import com.eido.select.ui.ProfileEditor
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

/** Regression coverage for import policy and editor restoration. */
class AuditRegressionTest {
    @get:Rule val compose = createComposeRule()

    /** An existing identity is skipped by add-only import without creating a duplicate. */
    @Test fun addOnlyNewSkipsExistingIdentity() = runBlocking {
        val db = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            EidoDatabase::class.java
        ).build()
        try {
            val repository = LocalRepository(db)
            repository.save(Contact(name = "Audit existing", email = "same@example.invalid"))
            repository.importContacts(listOf(Contact(name = "Audit incoming", email = "same@example.invalid")), false)
            assertEquals(1, repository.contacts().size)
        } finally {
            db.close()
        }
    }

    /** Ambiguous records are skipped while unrelated accepted records commit together. */
    @Test fun ambiguousMergeSkipsOnlyAmbiguousContact() = runBlocking {
        val db = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            EidoDatabase::class.java
        ).build()
        try {
            val repository = LocalRepository(db)
            repository.save(Contact(name = "Audit first", email = "same@example.invalid"))
            repository.save(Contact(name = "Audit second", email = "same@example.invalid"))
            var rejected = false
            try {
                repository.importContacts(
                    listOf(
                        Contact(name = "Audit new", email = "new@example.invalid"),
                        Contact(name = "Audit ambiguous", email = "same@example.invalid")
                    ),
                    true
                )
            } catch (_: IllegalArgumentException) {
                rejected = true
            }
            assertTrue(!rejected)
            assertEquals(3, repository.contacts().size)
        } finally {
            db.close()
        }
    }

    /** Raw edits survive Compose saved-state restoration without saving the contact. */
    @Test fun editorDraftSurvivesStateRestoration() {
        val restoration = StateRestorationTester(compose)
        val original = Contact(name = "Audit original")
        restoration.setContent {
            EidoTheme { ProfileEditor(original, false, {}, {}) }
        }
        compose.waitUntil(5_000) {
            compose.onAllNodes(androidx.compose.ui.test.hasText("Audit original")).fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithText("Audit original").performTextReplacement("Audit edited")
        compose.onNodeWithText("Audit edited").assertExists()
        restoration.emulateSavedInstanceStateRestore()
        compose.onNodeWithText("Audit original").assertDoesNotExist()
        compose.onNodeWithText("Audit edited").assertExists()
    }

    /** Search observation retains text but never the full embedded media payload. */
    @Test fun summariesExcludeMediaWithoutChangingStoredCards() = runBlocking {
        val db = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            EidoDatabase::class.java
        ).build()
        try {
            val repository = LocalRepository(db)
            val photo = java.util.Base64.getEncoder().encodeToString(ByteArray(64 * 1024))
            val contact = Contact(
                name = "Synthetic media owner",
                appearance = com.eido.select.domain.CardAppearance(photo = photo),
                facts = listOf(com.eido.select.domain.Fact(com.eido.select.domain.Field.SKILL, "PLC"))
            )
            repository.save(contact)
            assertEquals("", repository.summaries().single().appearance.photo)
            assertEquals(contact.facts, repository.summaries().single().facts)
            assertEquals(contact, repository.contact(contact.id))
            assertEquals(listOf(contact.id), repository.fullText("PLC"))
        } finally {
            db.close()
        }
    }
}
