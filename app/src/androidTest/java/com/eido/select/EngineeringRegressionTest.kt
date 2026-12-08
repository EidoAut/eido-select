/*
 * Copyright (c) 2026 EIDO AUTOMATION S.L.
 * All rights reserved.
 *
 * Purpose: Provide engineering regression test for EIDO Select.
 * Responsibility: Verify Android behavior using isolated synthetic fixtures and explicit test prerequisites.
 */

package com.eido.select

import android.content.Intent
import android.net.Uri
import androidx.lifecycle.ViewModelStore
import androidx.test.platform.app.InstrumentationRegistry
import com.eido.select.data.ContactStores
import com.eido.select.data.Settings
import com.eido.select.domain.Archive
import com.eido.select.domain.Contact
import com.eido.select.domain.Interaction
import com.eido.select.domain.ManagedContactRepository
import com.eido.select.execution.ExecutionDispatchers
import com.eido.select.integrations.CardImages
import com.eido.select.integrations.ImportPreparer
import com.eido.select.integrations.IncomingFiles
import com.eido.select.ui.NetworkViewModel
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.merge
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import kotlinx.coroutines.yield
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Test

/** Disposable emulator only. All repository records in this suite are in-memory synthetic fixtures. */
class EngineeringRegressionTest {
    private val context get() = InstrumentationRegistry.getInstrumentation().targetContext

    /**
     * Regression: consuming an older intent preserves the new selection.
     */
    @Test fun consumingAnOlderIntentPreservesTheNewSelection() {
        val older = Uri.parse("content://example.test/older")
        val newer = Uri.parse("content://example.test/newer")
        try {
            IncomingFiles.accept(Intent(Intent.ACTION_VIEW, older))
            IncomingFiles.accept(Intent(Intent.ACTION_VIEW, newer))
            IncomingFiles.consumed(older)
            assertEquals(newer, IncomingFiles.pending.value)
            IncomingFiles.consumed(newer)
            assertNull(IncomingFiles.pending.value)
        } finally {
            IncomingFiles.consumed(IncomingFiles.pending.value)
        }
    }

    /**
     * Regression: later shares cannot replace earlier granted bytes.
     */
    @Test fun laterSharesCannotReplaceEarlierGrantedBytes() = runBlocking {
        withContext(Dispatchers.IO) {
            val first = CardImages.prepareShare(context, "first synthetic card".toByteArray(), "eido-card.vcf")
            val second = CardImages.prepareShare(context, "second synthetic card".toByteArray(), "eido-card.vcf")
            try {
                assertNotEquals(first, second)
                assertEquals("first synthetic card", first.readText())
                assertEquals("second synthetic card", second.readText())
                assertThrows(IllegalArgumentException::class.java) {
                    CardImages.prepareShare(context, byteArrayOf(1), "../escape.vcf")
                }
            } finally {
                first.delete()
                second.delete()
            }
        }
        Unit
    }

    /**
     * Regression: in flight save cannot publish into another mode.
     */
    @Test fun inFlightSaveCannotPublishIntoAnotherMode() = runBlocking {
        val settings = Settings(context)
        val previousMode = settings.demoMode()
        val demoStore = SyntheticStore(Contact(name = "Demo owner"), pauseSave = true)
        val real = SyntheticStore(Contact(name = "Real-mode synthetic owner"))
        val stores = object : ContactStores {
            override val demo = demoStore

            /**
             * Returns the explicitly selected synthetic test store without changing captured operation
             * ownership.
             */
            override fun get(demoMode: Boolean): ManagedContactRepository = if (demoMode) demoStore else real
        }
        val lifetime = ViewModelStore()
        settings.setDemo(true)
        val vm = withContext(Dispatchers.Main) {
            NetworkViewModel(stores, settings, ImportPreparer(), ExecutionDispatchers(Dispatchers.IO)).also {
                lifetime.put("engineering-test", it)
            }
        }
        try {
            withTimeout(10000) { vm.state.first { it.demo && it.profile == demoStore.owner } }
            val changed = Contact(name = "Saved in original mode")
            withContext(Dispatchers.Main) { vm.save(changed, profile = true) }
            withTimeout(10000) { demoStore.started.await() }
            settings.setDemo(false)
            withTimeout(10000) { vm.state.first { !it.demo && it.profile == real.owner } }
            demoStore.resume.complete(Unit)
            withTimeout(10000) { demoStore.finished.await() }
            withContext(Dispatchers.Main) { yield() }
            assertEquals(changed, demoStore.owner)
            assertEquals(real.owner, vm.state.value.profile)
            assertNotEquals(changed, real.owner)
        } finally {
            demoStore.resume.complete(Unit)
            withContext(Dispatchers.Main) { lifetime.clear() }
            settings.setDemo(previousMode)
        }
    }

    /** Operations issued in the constructor turn must wait for the initial preference snapshot. */
    @Test fun immediateSaveWaitsForInitialStore() = runBlocking {
        val settings = Settings(context)
        val previous = settings.demoMode()
        settings.setDemo(false)
        val base = SyntheticStore(Contact(name = "Before startup"))
        val stores = object : ContactStores {
            override val demo = base

            /** Isolates every write in the same synthetic repository. */
            override fun get(demoMode: Boolean): ManagedContactRepository = base
        }
        val lifetime = ViewModelStore()
        val changed = Contact(name = "First action")
        val completed = CompletableDeferred<Unit>()
        try {
            withContext(Dispatchers.Main) {
                val vm = NetworkViewModel(stores, settings, ImportPreparer(), ExecutionDispatchers(Dispatchers.IO))
                lifetime.put("startup-action", vm)
                vm.save(changed, true) { completed.complete(Unit) }
            }
            withTimeout(10000) { completed.await() }
            assertEquals(changed, base.owner)
        } finally {
            withContext(Dispatchers.Main) { lifetime.clear() }
            settings.setDemo(previous)
        }
    }

    /** A failed write cannot close the editor; the same draft can be submitted after storage recovers. */
    @Test fun failedSaveNeverConfirmsAndCanRetry() = runBlocking {
        val settings = Settings(context)
        val previous = settings.demoMode()
        settings.setDemo(false)
        val base = SyntheticStore(Contact(name = "Before"))
        var failSave = true
        val failing = object : ManagedContactRepository by base {
            /** Injects a storage failure until the fixture explicitly enables successful persistence. */
            override suspend fun saveProfile(contact: Contact) {
                if (failSave) throw java.io.IOException("Synthetic storage failure")
                base.saveProfile(contact)
            }
        }
        val stores = object : ContactStores {
            override val demo = base

            /** Returns only the isolated test repository for either mode. */
            override fun get(demoMode: Boolean): ManagedContactRepository = failing
        }
        val lifetime = ViewModelStore()
        val vm = withContext(Dispatchers.Main) {
            NetworkViewModel(stores, settings, ImportPreparer(), ExecutionDispatchers(Dispatchers.IO)).also {
                lifetime.put("failed-save-test", it)
            }
        }
        var confirmed = false
        val draft = Contact(name = "Edited")
        try {
            withTimeout(10000) { vm.state.first { it.profile == base.owner } }
            withContext(Dispatchers.Main) { vm.save(draft, true) { confirmed = true } }
            withTimeout(10000) { vm.state.first { it.error && !it.busy } }
            org.junit.Assert.assertFalse(confirmed)
            assertEquals("Before", base.owner.name)
            failSave = false
            withContext(Dispatchers.Main) { vm.save(draft, true) { confirmed = true } }
            withTimeout(10000) { vm.state.first { it.profile == draft && !it.busy } }
            org.junit.Assert.assertTrue(confirmed)
        } finally {
            withContext(Dispatchers.Main) { lifetime.clear() }
            settings.setDemo(previous)
        }
    }

    /**
     * Regression scenarios for synthetic store using explicitly controlled test inputs.
     */
    private class SyntheticStore(
        var owner: Contact,
        val pauseSave: Boolean = false
    ) : ManagedContactRepository {
        val started = CompletableDeferred<Unit>()
        val resume = CompletableDeferred<Unit>()
        val finished = CompletableDeferred<Unit>()

        /**
         * Exposes the fixture's deterministic contact snapshot to the tested observer.
         */
        override fun observeContacts(): Flow<List<Contact>> = flowOf(emptyList())

        /**
         * Returns the test-controlled contact view, including deliberate permission changes configured
         * by this fixture.
         */
        override suspend fun contacts(): List<Contact> = emptyList()

        /**
         * Returns the test-controlled owner-card view so callers must recheck sharing after
         * asynchronous work.
         */
        override suspend fun profile(): Contact = owner

        /**
         * Applies the fixture's explicit profile-write behavior; forbidden writes fail instead of
         * touching real storage.
         */
        override suspend fun saveProfile(contact: Contact) {
            started.complete(Unit)
            if (pauseSave) resume.await()
            owner = contact
            finished.complete(Unit)
        }

        /**
         * Returns the fixture's configured search identifiers without accessing an external database.
         */
        override suspend fun fullText(query: String): List<String> = emptyList()

        /**
         * Returns the fixture's synthetic private activity view.
         */
        override suspend fun interactions(id: String): List<Interaction> = emptyList()

        /**
         * Returns the fixture snapshot without writing a file or exposing production records.
         */
        override suspend fun backup(): Archive = Archive(contacts = emptyList(), profile = owner)

        /**
         * Rejects unexpected mutation of this read-only synthetic repository.
         */
        override suspend fun save(contact: Contact): Unit = error("Unexpected test write")

        /**
         * Rejects unexpected deletion from this read-only synthetic repository.
         */
        override suspend fun delete(id: String): Unit = error("Unexpected test write")

        /**
         * Rejects unexpected activity writes in this read-only synthetic repository.
         */
        override suspend fun addInteraction(interaction: Interaction): Unit = error("Unexpected test write")

        /**
         * Rejects unexpected import into this read-only synthetic repository.
         */
        override suspend fun importContacts(
            contacts: List<Contact>,
            merge: Boolean
        ): com.eido.select.domain.ImportReport = error("Unexpected test write")

        /**
         * Rejects unexpected restore into this read-only synthetic repository.
         */
        override suspend fun restore(archive: Archive): Unit = error("Unexpected test write")

        /**
         * Rejects unexpected clearing of this read-only synthetic repository.
         */
        override suspend fun clear(): Unit = error("Unexpected test write")
    }
}
