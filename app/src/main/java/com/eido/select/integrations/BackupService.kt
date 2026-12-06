/*
 * Copyright (c) 2026 EIDO AUTOMATION S.L.
 * All rights reserved.
 *
 * Purpose: Provide backup service for EIDO Select.
 * Responsibility: Adapt explicit application operations to validated Android platform boundaries.
 */

package com.eido.select.integrations

import android.content.Context
import android.net.Uri
import androidx.room.Room
import androidx.room.withTransaction
import com.eido.select.data.EidoDatabase
import com.eido.select.data.RepositoryProvider
import com.eido.select.data.RoomBackupStore
import com.eido.select.domain.BackupCipher
import com.eido.select.domain.BackupManifest
import com.eido.select.domain.BackupProgress
import com.eido.select.domain.BackupRecord
import com.eido.select.domain.CardCodec
import com.eido.select.domain.Contact
import com.eido.select.domain.Limits
import com.eido.select.domain.StreamingBackup
import com.eido.select.media.LocalImages
import com.eido.select.media.readBoundedBytes
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.BufferedInputStream
import java.io.DataInputStream
import java.io.IOException
import java.util.Base64
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** Owns a validated private staging database until explicit commit or discard. */
class PreparedRestore internal constructor(
    val manifest: BackupManifest,
    internal val store: RoomBackupStore,
    private val database: EidoDatabase,
    private val cleanup: () -> Unit
) : AutoCloseable {

    /**
     * Closes the private staging database and removes its owned files.
     */
    override fun close() {
        database.close()
        cleanup()
    }
}

/** User-selected URI boundary. Streams backups without retaining complete archives or passwords. */
@Singleton
class BackupService @Inject constructor(
    @ApplicationContext private val context: Context,
    private val repositories: RepositoryProvider
) {
    private val activeStages = ConcurrentHashMap.newKeySet<String>()
    private val cleanupScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    /** Process-owned cleanup is used only when the UI owner is destroyed before explicit discard. */
    // Terminal UI/cleanup boundary: classify failures without retaining sensitive exception messages.
    @Suppress("TooGenericExceptionCaught")
    fun discardLater(prepared: PreparedRestore) {
        cleanupScope.launch {
            try {
                prepared.close()
            } catch (failure: Exception) {
                android.util.Log.e("EidoBackupCleanup", "Staging cleanup failed: ${failure.javaClass.simpleName}")
            }
        }
    }

    /** Exports the captured real/demo store; only the caller's selected document is written. */
    suspend fun export(
        uri: Uri,
        demo: Boolean,
        password: CharArray,
        progress: (BackupProgress) -> Unit
    ) = withContext(Dispatchers.IO) {
        clearStaleStages()
        val output = context.contentResolver.openOutputStream(uri, "wt") ?: throw IOException("Cannot open backup")
        output.buffered().use { repositories.get(demo).backupStore().export(it, password, progress) }
    }

    /** Ensures cancellation during dispatcher handoff cannot leak a newly prepared database. */
    suspend fun prepare(uri: Uri, password: CharArray, progress: (BackupProgress) -> Unit): PreparedRestore {
        var prepared: PreparedRestore? = null
        try {
            return withContext(Dispatchers.IO) {
                prepareOnIo(uri, password, progress).also { prepared = it }
            }
        } catch (cancelled: CancellationException) {
            withContext(NonCancellable + Dispatchers.IO) { prepared?.close() }
            throw cancelled
        }
    }

    /** Authenticates into isolated storage on IO; no destination database mutation occurs here. */
    private suspend fun prepareOnIo(
        uri: Uri,
        password: CharArray,
        progress: (BackupProgress) -> Unit
    ): PreparedRestore {
        clearStaleStages()
        val name = "$STAGING_PREFIX${UUID.randomUUID()}.db"
        activeStages.add(name)
        val database = Room.databaseBuilder(context, EidoDatabase::class.java, name).build()
        val store = RoomBackupStore(database)
        var retained = false
        return try {
            val input = context.contentResolver.openInputStream(uri) ?: throw IOException("Cannot open backup")
            val manifest = input.buffered().use { stream ->
                // The staging database is private to this operation; one transaction avoids per-record fsync.
                database.withTransaction { read(stream, password, store, progress) }
            }
            require(store.manifest() == manifest)
            PreparedRestore(manifest, store, database) { deleteStage(name) }.also { retained = true }
        } finally {
            if (!retained) {
                database.close()
                deleteStage(name)
            }
        }
    }

    /**
     * The caller must revoke assistant consent before committing; the target transaction rolls back on
     * cancellation.
     */
    suspend fun commit(
        prepared: PreparedRestore,
        demo: Boolean,
        progress: (BackupProgress) -> Unit
    ) = withContext(Dispatchers.IO) {
        repositories.get(demo).backupStore().restore(prepared.store, progress)
    }

    /** Detects only the format prefix. Version 1 remains bounded to its original supported archive size. */
    private suspend fun read(
        input: BufferedInputStream,
        password: CharArray,
        store: RoomBackupStore,
        progress: (BackupProgress) -> Unit
    ): BackupManifest {
        input.mark(PREFIX_BYTES)
        val prefix = ByteArray(PREFIX_BYTES).also { DataInputStream(input).readFully(it) }
        input.reset()
        return if (StreamingBackup.isCurrentFormat(prefix)) {
            StreamingBackup.read(input, password, progress) { stage(store, it) }
        } else {
            readLegacy(input, password, store, progress)
        }
    }

    /** Backward-compatible decoder for bounded legacy encrypted and plaintext EIDO archives. */
    private suspend fun readLegacy(
        input: BufferedInputStream,
        password: CharArray,
        store: RoomBackupStore,
        progress: (BackupProgress) -> Unit
    ): BackupManifest {
        val bytes = input.readBoundedBytes(BackupCipher.MAX_BYTES)
        val plain = if (BackupCipher.isEncrypted(bytes)) BackupCipher.decrypt(bytes, password) else bytes
        val archive = try {
            CardCodec.decode(plain.toString(Charsets.UTF_8))
        } finally {
            plain.fill(0)
        }
        val manifest = BackupManifest(archive.contacts.size, archive.interactions.size, archive.profile != null)
        var completed = 0

        /**
         * Stages one authenticated legacy record and publishes actual completed-record progress.
         */
        suspend fun accept(record: BackupRecord) {
            stage(store, record)
            progress(BackupProgress(++completed, manifest.records))
        }
        archive.profile?.let { accept(BackupRecord.Profile(it)) }
        archive.contacts.forEach { accept(BackupRecord.Person(it)) }
        archive.interactions.forEach { accept(BackupRecord.Event(it)) }
        return manifest.validate()
    }

    /** Validates image decoding bounds without lossy re-encoding a user's existing backup images. */
    private suspend fun stage(store: RoomBackupStore, record: BackupRecord) {
        currentCoroutineContext().ensureActive()
        check(context.filesDir.usableSpace >= Limits.STORAGE_RESERVE) { "Insufficient restore storage" }
        when (record) {
            is BackupRecord.Person -> validateMedia(record.value)
            is BackupRecord.Profile -> validateMedia(record.value)
            is BackupRecord.Event -> Unit
        }
        store.stage(record)
    }

    /** Each image is size-checked by the domain record and decoded with bounded pixel dimensions. */
    private fun validateMedia(contact: Contact) {
        contact.validate()
        val appearance = contact.appearance
        for (encoded in listOf(appearance.photo, appearance.logo, appearance.backdrop).filter(String::isNotEmpty)) {
            LocalImages.decode(Base64.getDecoder().decode(encoded)).recycle()
        }
    }

    /** Removes only known staging databases left by process death, excluding every live prepared restore. */
    private fun clearStaleStages() {
        context.databaseList().filter {
            it.startsWith(STAGING_PREFIX) && it.endsWith(".db") && it !in activeStages
        }.forEach(::deleteStage)
    }

    /** SQLite's platform deletion also handles sidecar files; no user database names enter this method. */
    private fun deleteStage(name: String) {
        check(name.startsWith(STAGING_PREFIX) && name.endsWith(".db"))
        if (context.getDatabasePath(name).exists() && !context.deleteDatabase(name)) {
            throw IOException("Restore staging cleanup failed")
        }
        activeStages.remove(name)
    }

    /**
     * Shared constants and construction rules for BackupService; no per-instance mutable user state.
     */
    private companion object {
        const val PREFIX_BYTES = 8
        const val STAGING_PREFIX = "eido-restore-"
    }
}
