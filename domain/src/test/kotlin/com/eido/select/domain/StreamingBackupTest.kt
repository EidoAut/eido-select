/*
 * Copyright (c) 2026 EIDO AUTOMATION S.L.
 * All rights reserved.
 *
 * Purpose: Provide streaming backup test for EIDO Select.
 * Responsibility: Verify deterministic domain contracts without Android or user-owned data.
 */

package com.eido.select.domain

import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.DataOutputStream
import java.nio.file.Files
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Regression scenarios for streaming backup using explicitly controlled test inputs.
 */
class StreamingBackupTest {
    private val password = "synthetic-password".toCharArray()
    private val person = Contact(name = "Synthetic backup", notes = "Private fixture", assistantVisible = true)

    /**
     * Regression: streams collections larger than legacy limit.
     */
    @Test fun streamsCollectionsLargerThanLegacyLimit() = runBlocking {
        val file = Files.createTempFile("eido-stream-test-", ".eidobak")
        try {
            Files.newOutputStream(file).use { output ->
                StreamingBackup.write(output, password, BackupManifest(1000, 0, false)) { emit ->
                    repeat(1000) { number ->
                        emit(BackupRecord.Person(Contact(name = "Fixture $number", notes = "x".repeat(Limits.TEXT))))
                    }
                }
            }
            assertTrue(Files.size(file) > Limits.FILE_BYTES)
            var received = 0
            var progress = BackupProgress(0, 0)
            Files.newInputStream(file).use { input ->
                val manifest = StreamingBackup.read(input, password, { progress = it }) { record ->
                    assertEquals("Fixture ${received++}", (record as BackupRecord.Person).value.name)
                    assertEquals(Limits.TEXT, record.value.notes.length)
                }
                assertEquals(1000, manifest.contacts)
            }
            assertEquals(1000, received)
            assertEquals(BackupProgress(1000, 1000), progress)
        } finally {
            Files.deleteIfExists(file)
        }
    }

    /**
     * Regression: preserves profile media and interactions.
     */
    @Test fun preservesProfileMediaAndInteractions() = runBlocking {
        val rich = person.copy(appearance = CardAppearance(photo = "AQID", logo = "BAUG", backdrop = "BwgJ"))
        val event = Interaction(contactId = rich.id, kind = "meeting", summary = "Synthetic history")
        val records = listOf(BackupRecord.Profile(rich), BackupRecord.Person(rich), BackupRecord.Event(event))
        val output = ByteArrayOutputStream()
        StreamingBackup.write(output, password, BackupManifest(1, 1, true)) { emit -> records.forEach { emit(it) } }
        val restored = mutableListOf<BackupRecord>()
        StreamingBackup.read(output.toByteArray().inputStream(), password) { restored += it }
        assertEquals(records, restored)
    }

    /**
     * Regression: wrong password and changed ciphertext fail authentication.
     */
    @Test fun wrongPasswordAndChangedCiphertextFailAuthentication() {
        val bytes = archive()
        assertThrows(Exception::class.java) { read(bytes, "wrong-password".toCharArray()) }
        val changed = bytes.copyOf().apply { this[lastIndex] = (this[lastIndex].toInt() xor 1).toByte() }
        assertThrows(Exception::class.java) { read(changed) }
    }

    /**
     * Regression: truncation and appended data are rejected.
     */
    @Test fun truncationAndAppendedDataAreRejected() {
        val bytes = archive()
        assertThrows(Exception::class.java) { read(bytes.copyOf(bytes.size - 1)) }
        assertThrows(Exception::class.java) { read(bytes + byteArrayOf(1)) }
    }

    /**
     * Regression: header mutation and frame reordering fail authentication.
     */
    @Test fun headerMutationAndFrameReorderingFailAuthentication() {
        val bytes = archive()
        val changedHeader = bytes.copyOf().apply { this[12] = (this[12].toInt() xor 1).toByte() }
        assertThrows(Exception::class.java) { read(changedHeader) }
        val firstEnd = BackupFrames.HEADER_BYTES + Int.SIZE_BYTES +
            java.nio.ByteBuffer.wrap(bytes, BackupFrames.HEADER_BYTES, Int.SIZE_BYTES).int
        val secondEnd = firstEnd + Int.SIZE_BYTES + java.nio.ByteBuffer.wrap(bytes, firstEnd, Int.SIZE_BYTES).int
        val reordered = bytes.copyOfRange(0, BackupFrames.HEADER_BYTES) +
            bytes.copyOfRange(firstEnd, secondEnd) + bytes.copyOfRange(BackupFrames.HEADER_BYTES, firstEnd) +
            bytes.copyOfRange(secondEnd, bytes.size)
        assertThrows(Exception::class.java) { read(reordered) }
    }

    /**
     * Regression: oversized frame is rejected before allocation.
     */
    @Test fun oversizedFrameIsRejectedBeforeAllocation() {
        val output = ByteArrayOutputStream()
        DataOutputStream(output).apply {
            write(BackupFrames.newHeader())
            writeInt(Int.MAX_VALUE)
        }
        assertThrows(IllegalArgumentException::class.java) { read(output.toByteArray()) }
    }

    /**
     * Regression: manifest counts and record order are enforced.
     */
    @Test fun manifestCountsAndRecordOrderAreEnforced() {
        assertThrows(IllegalArgumentException::class.java) {
            runBlocking {
                StreamingBackup.write(ByteArrayOutputStream(), password, BackupManifest(1, 0, false)) { }
            }
        }
        assertThrows(IllegalArgumentException::class.java) {
            runBlocking {
                StreamingBackup.write(ByteArrayOutputStream(), password, BackupManifest(1, 0, true)) {
                    it(BackupRecord.Person(person))
                }
            }
        }
        assertThrows(IllegalArgumentException::class.java) {
            BackupManifest(Int.MAX_VALUE, 0, false).validate()
        }
    }

    /**
     * Regression: cancellation never produces acomplete archive.
     */
    @Test fun cancellationNeverProducesACompleteArchive() {
        val output = ByteArrayOutputStream()
        assertThrows(CancellationException::class.java) {
            runBlocking {
                StreamingBackup.write(output, password, BackupManifest(1, 0, false)) {
                    it(BackupRecord.Person(person))
                    throw CancellationException("Synthetic cancellation")
                }
            }
        }
        assertThrows(Exception::class.java) { read(output.toByteArray()) }
    }

    /**
     * Regression: empty archive has authenticated completion.
     */
    @Test fun emptyArchiveHasAuthenticatedCompletion() = runBlocking {
        val output = ByteArrayOutputStream()
        StreamingBackup.write(output, password, BackupManifest(0, 0, false)) { }
        val restored = StreamingBackup.read(output.toByteArray().inputStream(), password) {
            error("Empty archive must not emit records")
        }
        assertEquals(0, restored.records)
    }

    /** Small fixture helper; production export uses a file stream rather than a whole-archive byte array. */
    private fun archive(): ByteArray = runBlocking {
        val output = ByteArrayOutputStream()
        StreamingBackup.write(output, password, BackupManifest(1, 0, false)) { it(BackupRecord.Person(person)) }
        output.toByteArray()
    }

    /**
     * Decodes an encrypted byte fixture through the real streaming reader and propagates validation
     * failures.
     */
    private fun read(bytes: ByteArray, secret: CharArray = password) = runBlocking {
        StreamingBackup.read(ByteArrayInputStream(bytes), secret) { }
    }
}
