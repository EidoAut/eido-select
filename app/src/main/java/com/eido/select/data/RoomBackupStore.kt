/*
 * Copyright (c) 2026 EIDO AUTOMATION S.L.
 * All rights reserved.
 *
 * Purpose: Provide room backup store for EIDO Select.
 * Responsibility: Manage app-private persistence and distinguish real records from synthetic demo data.
 */

package com.eido.select.data

import androidx.room.withTransaction
import com.eido.select.domain.BackupLimits
import com.eido.select.domain.BackupManifest
import com.eido.select.domain.BackupProgress
import com.eido.select.domain.BackupRecord
import com.eido.select.domain.Interaction
import com.eido.select.domain.StreamingBackup
import com.eido.select.domain.validateInteraction
import java.io.OutputStream
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive

/** Snapshot/restore adapter. Iteration retains only identifier pages and one contact payload at a time. */
internal class RoomBackupStore(private val database: EidoDatabase) {
    private val repository = LocalRepository(database)
    private val dao = database.dao()

    /** Keeps one consistent Room snapshot while the bounded encrypted archive is written. */
    suspend fun export(output: OutputStream, password: CharArray, progress: (BackupProgress) -> Unit) {
        database.withTransaction {
            StreamingBackup.write(output, password, manifest(), progress) { emit -> records(emit) }
        }
    }

    /** Counts describe persisted records, not a byte estimate or simulated progress. */
    suspend fun manifest(): BackupManifest = BackupManifest(
        dao.contactCount(),
        dao.interactionCount(),
        dao.profile() != null
    ).validate()

    /** Emits canonical profile/contact/event order. Staging callers must prevent writes while this runs. */
    suspend fun records(emit: suspend (BackupRecord) -> Unit) {
        repository.profile()?.let { emit(BackupRecord.Profile(it)) }
        var after = ""
        do {
            currentCoroutineContext().ensureActive()
            val ids = dao.contactIdsAfter(after, BackupLimits.ID_PAGE)
            for (id in ids) emit(BackupRecord.Person(checkNotNull(repository.contact(id))))
            after = ids.lastOrNull().orEmpty()
        } while (after.isNotEmpty())
        emitInteractions(emit)
    }

    /** Reads bounded interaction pages without materializing the full history. */
    private suspend fun emitInteractions(emit: suspend (BackupRecord) -> Unit) {
        var after = ""
        do {
            currentCoroutineContext().ensureActive()
            val rows = dao.interactionsAfter(after, BackupLimits.ID_PAGE)
            for (row in rows) {
                emit(BackupRecord.Event(Interaction(row.id, row.contactId, row.kind, row.summary, row.at)))
            }
            after = rows.lastOrNull()?.id.orEmpty()
        } while (after.isNotEmpty())
    }

    /** Accepts one already authenticated staging record, rejecting duplicates and broken references. */
    suspend fun stage(record: BackupRecord) {
        when (record) {
            is BackupRecord.Profile -> {
                require(repository.profile() == null) { "Duplicate profile" }
                repository.saveProfile(record.value)
            }

            is BackupRecord.Person -> {
                require(repository.contact(record.value.id) == null) { "Duplicate contact" }
                repository.save(record.value)
            }

            is BackupRecord.Event -> {
                val value = record.value
                validateInteraction(value)
                require(dao.interactionById(value.id) == null) { "Duplicate interaction" }
                require(dao.contact(value.contactId) != null) { "Invalid interaction reference" }
                dao.interaction(InteractionRow(value.id, value.contactId, value.kind, value.summary, value.at))
            }
        }
    }

    /** Replaces user data atomically only from a fully authenticated, immutable staging database. */
    suspend fun restore(source: RoomBackupStore, progress: (BackupProgress) -> Unit) {
        val total = source.manifest().records
        database.withTransaction {
            repository.clear()
            var completed = 0
            source.records { record ->
                currentCoroutineContext().ensureActive()
                val safe = if (record is BackupRecord.Person) {
                    record.copy(value = record.value.copy(assistantVisible = false))
                } else {
                    record
                }
                stage(safe)
                progress(BackupProgress(++completed, total))
            }
            require(completed == total)
        }
    }
}
