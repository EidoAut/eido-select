/*
 * Copyright (c) 2026 EIDO AUTOMATION S.L.
 * All rights reserved.
 *
 * Purpose: Provide streaming backup for EIDO Select.
 * Responsibility: Own domain rules and immutable contracts independently of Android adapters.
 */

package com.eido.select.domain

import java.io.DataInputStream
import java.io.DataOutputStream
import java.io.InputStream
import java.io.OutputStream
import java.nio.ByteBuffer
import java.nio.charset.CodingErrorAction
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.serialization.json.Json

/** Portable EIDOSEC2 archive. Authentication completes before callers may commit staged records. */
object StreamingBackup {
    private val json = Json { encodeDefaults = true }

    /** Streams a consistent producer snapshot with bounded per-record memory and real record progress. */
    suspend fun write(
        output: OutputStream,
        password: CharArray,
        manifest: BackupManifest,
        progress: (BackupProgress) -> Unit = {},
        produce: suspend (suspend (BackupRecord) -> Unit) -> Unit
    ) {
        manifest.validate()
        val stream = DataOutputStream(output)
        val header = BackupFrames.newHeader()
        val frames = BackupFrames(password, header)
        val tracker = BackupRecordTracker(manifest)
        stream.write(header)
        frames.write(stream, json.encodeToString(manifest).toByteArray(Charsets.UTF_8))
        progress(tracker.progress)
        produce { record ->
            currentCoroutineContext().ensureActive()
            tracker.accept(record)
            val plain = json.encodeToString<BackupRecord>(record).toByteArray(Charsets.UTF_8)
            try {
                frames.write(stream, plain)
            } finally {
                plain.fill(0)
            }
            progress(tracker.progress)
        }
        currentCoroutineContext().ensureActive()
        tracker.complete()
        frames.write(stream, byteArrayOf())
        stream.flush()
    }

    /** Emits authenticated records for staging only; truncation or any failure invalidates the entire archive. */
    suspend fun read(
        input: InputStream,
        password: CharArray,
        progress: (BackupProgress) -> Unit = {},
        accept: suspend (BackupRecord) -> Unit
    ): BackupManifest {
        val stream = DataInputStream(input)
        val header = ByteArray(BackupFrames.HEADER_BYTES).also(stream::readFully)
        require(isCurrentFormat(header)) { "Unsupported encrypted backup version" }
        val frames = BackupFrames(password, header)
        val manifest = json.decodeFromString<BackupManifest>(decode(frames.read(stream))).validate()
        val tracker = BackupRecordTracker(manifest)
        progress(tracker.progress)
        while (true) {
            currentCoroutineContext().ensureActive()
            val plain = frames.read(stream)
            if (plain.isEmpty()) break
            val record = json.decodeFromString<BackupRecord>(decode(plain))
            tracker.accept(record)
            accept(record)
            progress(tracker.progress)
        }
        tracker.complete()
        require(stream.read() == -1) { "Unexpected trailing archive data" }
        return manifest
    }

    /** Prefix probing does not parse or trust unverified archive metadata. */
    fun isCurrentFormat(prefix: ByteArray): Boolean = prefix.size >= BackupFrames.MAGIC.size &&
        prefix.copyOfRange(0, BackupFrames.MAGIC.size).contentEquals(BackupFrames.MAGIC)

    /** Strict UTF-8 rejects invalid encodings; plaintext byte buffers are cleared after conversion. */
    private fun decode(bytes: ByteArray): String = try {
        Charsets.UTF_8.newDecoder().onMalformedInput(CodingErrorAction.REPORT)
            .onUnmappableCharacter(CodingErrorAction.REPORT).decode(ByteBuffer.wrap(bytes)).toString()
    } finally {
        bytes.fill(0)
    }
}
