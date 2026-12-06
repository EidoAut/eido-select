/*
 * Copyright (c) 2026 EIDO AUTOMATION S.L.
 * All rights reserved.
 *
 * Purpose: Provide backup cipher for EIDO Select.
 * Responsibility: Own domain rules and immutable contracts independently of Android adapters.
 */

package com.eido.select.domain

import java.nio.ByteBuffer
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.PBEKeySpec
import javax.crypto.spec.SecretKeySpec

/** Portable password-protected backup. Fixed work factor prevents attacker-selected KDF exhaustion. */
object BackupCipher {
    private val magic = "EIDOSEC1".toByteArray(Charsets.US_ASCII)
    private const val SALT_BYTES = 16
    private const val IV_BYTES = 12
    private const val ITERATIONS = 210_000
    private const val TAG_BITS = 128
    const val MAX_BYTES = Limits.FILE_BYTES + 128

    /**
     * Derives the legacy backup key using the pinned password-based KDF parameters.
     */
    private fun key(password: CharArray, salt: ByteArray): SecretKeySpec {
        require(password.size in 10..256)
        val spec = PBEKeySpec(password, salt, ITERATIONS, 256)
        return try {
            SecretKeySpec(SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).encoded, "AES")
        } finally {
            spec.clearPassword()
        }
    }

    /**
     * Encrypts a bounded legacy archive using the platform authenticated cipher.
     */
    fun encrypt(plain: ByteArray, password: CharArray): ByteArray {
        require(plain.size <= Limits.FILE_BYTES)
        val random = SecureRandom()
        val salt = ByteArray(SALT_BYTES).also(random::nextBytes)
        val iv = ByteArray(IV_BYTES).also(random::nextBytes)
        val header = magic + salt + iv
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, key(password, salt), GCMParameterSpec(TAG_BITS, iv))
        cipher.updateAAD(header)
        return header + cipher.doFinal(plain)
    }

    /**
     * Authenticates and decrypts a bounded legacy archive, rejecting a wrong password or malformed
     * data.
     */
    fun decrypt(encrypted: ByteArray, password: CharArray): ByteArray {
        require(encrypted.size in (magic.size + SALT_BYTES + IV_BYTES + TAG_BITS / 8)..MAX_BYTES)
        val input = ByteBuffer.wrap(encrypted)
        val actual = ByteArray(magic.size).also(input::get)
        require(actual.contentEquals(magic))
        val salt = ByteArray(SALT_BYTES).also(input::get)
        val iv = ByteArray(IV_BYTES).also(input::get)
        val header = encrypted.copyOfRange(0, input.position())
        val ciphertext = ByteArray(input.remaining()).also(input::get)
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.DECRYPT_MODE, key(password, salt), GCMParameterSpec(TAG_BITS, iv))
        cipher.updateAAD(header)
        return cipher.doFinal(ciphertext)
    }

    /**
     * Recognizes the legacy encrypted prefix without claiming payload authenticity.
     */
    fun isEncrypted(bytes: ByteArray) = bytes.size >= magic.size && bytes.copyOfRange(
        0,
        magic.size
    ).contentEquals(magic)
}
