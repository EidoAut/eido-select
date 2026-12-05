/*
 * Copyright (c) 2026 EIDO AUTOMATION S.L.
 * All rights reserved.
 *
 * Purpose: Provide demo profiles test for EIDO Select.
 * Responsibility: Verify Android behavior using isolated synthetic fixtures and explicit test prerequisites.
 */

package com.eido.select

import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.room.Room
import androidx.test.platform.app.InstrumentationRegistry
import com.eido.select.data.DemoProfiles
import com.eido.select.data.EidoDatabase
import com.eido.select.data.LocalRepository
import com.eido.select.data.settingsStore
import com.eido.select.domain.Contact
import com.eido.select.domain.DemoData
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/** Migration checks use a disposable in-memory store, never the owner's databases. */
class DemoProfilesTest {
    private val context get() = InstrumentationRegistry.getInstrumentation().targetContext
    private val key = booleanPreferencesKey("curated_demo_v1")
    private var previous: Boolean? = null
    private val resetting = booleanPreferencesKey("curated_demo_resetting")
    private var previousResetting: Boolean? = null
    private lateinit var db: EidoDatabase

    /**
     * Establishes the test-specific settings and synthetic fixture before executing assertions.
     */
    @Before fun prepare() = runBlocking {
        previous = context.settingsStore.data.first()[key]
        previousResetting = context.settingsStore.data.first()[resetting]
        context.settingsStore.edit {
            it.remove(key)
            it.remove(resetting)
        }
        db = Room.inMemoryDatabaseBuilder(context, EidoDatabase::class.java).build()
    }

    /**
     * Releases the fixture database and restores any settings explicitly saved by the test setup.
     */
    @After fun close() = runBlocking {
        db.close()
        context.settingsStore.edit { preferences ->
            previous?.let { preferences[key] = it } ?: preferences.remove(key)
            previousResetting?.let { preferences[resetting] = it } ?: preferences.remove(resetting)
        }
        Unit
    }

    /**
     * Regression: two profiles have photos and example channels.
     */
    @Test fun twoProfilesHavePhotosAndExampleChannels() = runBlocking(Dispatchers.IO) {
        val profiles = DemoProfiles(context).contacts()
        assertEquals(2, profiles.size)
        assertEquals(2, profiles.map { it.id }.toSet().size)
        profiles.forEach {
            it.validate()
            assertTrue(it.appearance.photo.isNotBlank())
            assertEquals("https://www.linkedin.com/", it.linkedIn)
            assertTrue(it.email.endsWith("@example.com"))
        }
    }

    /**
     * Regression: migration replaces all old demo contacts once.
     */
    @Test fun migrationReplacesAllOldDemoContactsOnce() = runBlocking(Dispatchers.IO) {
        val repository = LocalRepository(db)
        val legacy = DemoData.contacts().take(2)
        val edited = legacy.first().copy(notes = "Keep this demo note")
        val added = Contact(name = "Custom demo contact")
        repository.save(edited)
        repository.save(legacy.last())
        repository.save(added)
        DemoProfiles(context).ensure(repository, seedIfEmpty = false)
        val result = repository.contacts()
        assertEquals(2, result.size)
        assertTrue(result.none { it.id in setOf(edited.id, added.id, legacy.last().id) })
        DemoProfiles(context).ensure(repository, seedIfEmpty = false)
        assertEquals(result.toSet(), repository.contacts().toSet())
    }

    /**
     * Regression: interrupted reset recovers even when demo is empty.
     */
    @Test fun interruptedResetRecoversEvenWhenDemoIsEmpty() = runBlocking(Dispatchers.IO) {
        context.settingsStore.edit {
            it[key] = true
            it[resetting] = true
        }
        val repository = LocalRepository(db)
        DemoProfiles(context).ensure(repository, seedIfEmpty = false)
        assertEquals(2, repository.contacts().size)
        assertEquals(null, context.settingsStore.data.first()[resetting])
    }
}
