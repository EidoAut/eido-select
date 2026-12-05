/*
 * Copyright (c) 2026 EIDO AUTOMATION S.L.
 * All rights reserved.
 *
 * Purpose: Provide backup frames for EIDO Select.
 * Responsibility: Own domain rules and immutable contracts independently of Android adapters.
 */

package com.eido.select.domain

import java.io.DataInputStream
import java.io.DataOutputStream
import java.nio.ByteBuffer
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.PBEKeySpec
import javax.crypto.spec.SecretKeySpec

/** AES-GCM framing prevents provider buffering from growing with the entire archive. See ADR 0015. */
internal class BackupFrames(password: CharArray, private val header: ByteArray) {
    private val key = deriveKey(password, header.copyOfRange(MAGIC.size, MAGIC.size + SALT_BYTES))
    private var sequence = 0
    private var bytes = HEADER_BYTES.toLong()

    /** Writes one independently authenticated bounded frame; never closes the caller's stream. */
    fun write(output: DataOutputStream, plain: ByteArray) {
        require(plain.size <= BackupLimits.RECORD_BYTES)

        val length = plain.size + TAG_BYTES
        account(length)

        val encrypted = cipher(Cipher.ENCRYPT_MODE, length).doFinal(plain)

        output.writeInt(length)
        output.write(encrypted)
        sequence++
    }

    /** Rejects untrusted lengths before allocation, then authenticates header, position and frame size. */
    fun read(input: DataInputStream): ByteArray {
        val length = input.readInt()

        require(length in TAG_BYTES..BackupLimits.RECORD_BYTES + TAG_BYTES)
        account(length)

        val encrypted = ByteArray(length)
        input.readFully(encrypted)
        val plain = cipher(Cipher.DECRYPT_MODE, length).doFinal(encrypted)
        sequence++

        return plain
    }

    /** Counter and archive bounds prevent nonce wrap and unbounded adversarial streams. */
    private fun account(length: Int) {
        require(sequence <= BackupLimits.RECORDS + 1)

        bytes += Int.SIZE_BYTES + length
        require(bytes <= BackupLimits.ARCHIVE_BYTES)
    }

    /** Each archive gets a fresh derived key and nonce prefix; sequence is never reused with that key. */
    private fun cipher(mode: Int, length: Int): Cipher {
        val iv = ByteBuffer.allocate(IV_BYTES)
            .put(header, MAGIC.size + SALT_BYTES, PREFIX_BYTES).putInt(sequence).array()
        val aad = ByteBuffer.allocate(HEADER_BYTES + Int.SIZE_BYTES * 2)
            .put(header).putInt(sequence).putInt(length).array()

        return Cipher.getInstance("AES/GCM/NoPadding").apply {
            init(mode, key, GCMParameterSpec(TAG_BYTES * Byte.SIZE_BITS, iv))
            updateAAD(aad)
        }
    }

    /**
     * Shared constants and construction rules for BackupFrames; no per-instance mutable user state.
     */
    companion object {
        val MAGIC: ByteArray = "EIDOSEC2".toByteArray(Charsets.US_ASCII)
        private const val SALT_BYTES = 16
        private const val PREFIX_BYTES = 8
        private const val IV_BYTES = PREFIX_BYTES + Int.SIZE_BYTES
        private const val TAG_BYTES = 16
        private const val ITERATIONS = 210_000
        private const val KEY_BITS = 256
        const val HEADER_BYTES = 32

        /** Creates a fresh format header; randomness is obtained only from the platform CSPRNG. */
        fun newHeader(): ByteArray = MAGIC + ByteArray(SALT_BYTES + PREFIX_BYTES).also(SecureRandom()::nextBytes)

        /** Fixed KDF cost prevents attacker-controlled iteration counts. Caller owns password erasure. */
        private fun deriveKey(password: CharArray, salt: ByteArray): SecretKeySpec {
            require(password.size in BackupLimits.PASSWORD_MIN..BackupLimits.PASSWORD_MAX)

            val spec = PBEKeySpec(password, salt, ITERATIONS, KEY_BITS)

            return try {
                val encoded = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).encoded
                try {
                    SecretKeySpec(encoded, "AES")
                } finally {
                    encoded.fill(0)
                }
            } finally {
                spec.clearPassword()
            }
        }
    }
}
