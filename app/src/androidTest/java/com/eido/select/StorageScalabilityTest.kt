/*
 * Copyright (c) 2026 EIDO AUTOMATION S.L.
 * All rights reserved.
 *
 * Purpose: Provide storage scalability test for EIDO Select.
 * Responsibility: Verify Android behavior using isolated synthetic fixtures and explicit test prerequisites.
 */

package com.eido.select

import android.os.Build
import android.os.Debug
import android.os.SystemClock
import androidx.room.Room
import androidx.room.withTransaction
import androidx.test.platform.app.InstrumentationRegistry
import com.eido.select.data.EidoDatabase
import com.eido.select.data.LocalRepository
import com.eido.select.data.RoomBackupStore
import com.eido.select.domain.Contact
import com.eido.select.domain.Fact
import com.eido.select.domain.Field
import com.eido.select.domain.Limits
import com.eido.select.domain.NetworkingIntelligenceEngine
import com.eido.select.domain.SearchRequest
import com.eido.select.domain.StreamingBackup
import java.util.UUID
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import org.junit.Assert.assertEquals
import org.junit.Assume.assumeTrue
import org.junit.Test

/** Disk-backed synthetic Room measurements. Runs only with explicit opt-in on a disposable emulator. */
class StorageScalabilityTest {
    private val context = InstrumentationRegistry.getInstrumentation().targetContext

    /**
     * Regression: disk backed search and backup measurements.
     */
    @Test fun diskBackedSearchAndBackupMeasurements() = runBlocking {
        assumeTrue(InstrumentationRegistry.getArguments().getString("storageBenchmark") == "true")
        assumeTrue(Build.FINGERPRINT.contains("generic") || Build.MODEL.contains("sdk"))
        val results = mutableListOf<JsonObject>()
        for (size in listOf(50, 100, 1000, 10000)) {
            results.add(measure(size))
            context.filesDir.resolve("phase6-storage-scalability.json").writeText(JsonArray(results).toString())
        }
    }

    /** Each size owns three named fixture databases, which are always closed and deleted. */
    private suspend fun measure(size: Int): JsonObject {
        val names = List(3) { "phase6-scale-${UUID.randomUUID()}.db" }
        val databases = names.map { Room.databaseBuilder(context, EidoDatabase::class.java, it).build() }
        val output = context.cacheDir.resolve("phase6-scale-${UUID.randomUUID()}.eidobak")
        try {
            val source = LocalRepository(databases[0])
            val stores = databases.map(::RoomBackupStore)
            val password = "synthetic-password".toCharArray()
            val importMillis = elapsed { populate(databases[0], size) }
            val searchMillis = elapsed {
                assertEquals(minOf(size, Limits.FTS_CANDIDATES), source.fullText("Siemens").size)
            }
            val rankingMillis = elapsed {
                assertEquals(5, NetworkingIntelligenceEngine().search(source.contacts(), SearchRequest("Siemens")).size)
            }
            val exportMillis = elapsed { output.outputStream().buffered().use { stores[0].export(it, password) {} } }
            val stagingMillis = elapsed { stageArchive(output, databases[1], stores[1], password) }
            val restoreMillis = elapsed { stores[2].restore(stores[1]) {} }
            assertEquals(size, stores[2].manifest().contacts)
            password.fill('\u0000')
            return buildJsonObject {
                put("contacts", size)
                put("batchImportMillis", importMillis)
                put("ftsMillis", searchMillis)
                put("materializeAndRankMillis", rankingMillis)
                put("encryptedBackupMillis", exportMillis)
                put("encryptedBackupBytes", output.length())
                put("authenticateAndStageMillis", stagingMillis)
                put("transactionalRestoreMillis", restoreMillis)
                put("processPssKbAfterRun", Debug.MemoryInfo().also(Debug::getMemoryInfo).totalPss)
            }
        } finally {
            databases.forEach(EidoDatabase::close)
            names.forEach(context::deleteDatabase)
            output.delete()
        }
    }

    /** Matches production staging: authenticate into one private transaction before target replacement. */
    private suspend fun stageArchive(
        file: java.io.File,
        database: EidoDatabase,
        store: RoomBackupStore,
        password: CharArray
    ) {
        file.inputStream().buffered().use { input ->
            database.withTransaction { StreamingBackup.read(input, password) { store.stage(it) } }
        }
    }

    /** Batch import uses the same repository validation and FTS updates, with one outer transaction. */
    private suspend fun populate(database: EidoDatabase, size: Int) {
        val repository = LocalRepository(database)
        database.withTransaction {
            repeat(size) { index ->
                repository.save(
                    Contact(
                        name = "Synthetic engineer $index",
                        notes = "n".repeat(Limits.TEXT),
                        facts = listOf(Fact(Field.SKILL, "Siemens TIA Portal"))
                    )
                )
            }
        }
    }

    /**
     * Measures the supplied suspending operation with a monotonic clock and returns elapsed
     * milliseconds.
     */
    private suspend fun elapsed(block: suspend () -> Unit): Long {
        val start = SystemClock.elapsedRealtime()
        block()
        return SystemClock.elapsedRealtime() - start
    }
}
