/*
 * Copyright (c) 2026 EIDO AUTOMATION S.L.
 * All rights reserved.
 *
 * Purpose: Provide ocr models for EIDO Select.
 * Responsibility: Support optional local business-card recognition without transmitting photographs.
 */

package com.eido.select.ocr

import android.content.Context
import com.eido.select.media.readBoundedBytes
import java.io.File
import java.net.HttpURLConnection
import java.net.URI
import java.security.MessageDigest
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive

/** Optional, pinned OCR data. Photos are never sent over the network. */
object OcrModels {
    private const val REVISION = "87416418657359cb625c412a48b6e1d6d41c29bd"
    private const val TIMEOUT_MS = 30_000

    /**
     * Pinned OCR language artifact metadata used for size and digest verification before installation.
     */
    private data class Weight(val language: String, val size: Int, val sha256: String)
    private val weights = listOf(
        Weight("eng", 4113088, "7d4322bd2a7749724879683fc3912cb542f19906c83bcc1a52132556427170b2"),
        Weight("spa", 2294433, "6f2e04d02774a18f01bed44b1111f2cd7f3ba7ac9dc4373cd3f898a40ea6b464")
    )

    /**
     * Returns the private no-backup directory for optional OCR reader data.
     */
    fun root(context: Context): File = File(context.noBackupFilesDir, "ocr")

    /**
     * Returns the pinned language-data path within the owned reader directory.
     */
    private fun file(context: Context, weight: Weight) = File(root(context), "tessdata/${weight.language}.traineddata")

    /**
     * Checks every required language file against its pinned size and hash.
     */

    fun ready(context: Context): Boolean = weights.all { weight ->
        val file = file(context, weight)
        file.isFile && file.length() == weight.size.toLong() && valid(file.readBytes(), weight)
    }

    /**
     * Installs verified fixed-revision language data after explicit user action; no photographs are
     * transmitted.
     */

    suspend fun install(context: Context) {
        for (weight in weights) {
            currentCoroutineContext().ensureActive()
            val target = file(context, weight)
            if (target.isFile && target.length() == weight.size.toLong() && valid(target.readBytes(), weight)) continue
            val url = "https://raw.githubusercontent.com/tesseract-ocr/tessdata_fast/$REVISION/" +
                "${weight.language}.traineddata"
            val connection = URI(url).toURL().openConnection() as HttpURLConnection
            try {
                connection.connectTimeout = TIMEOUT_MS
                connection.readTimeout = TIMEOUT_MS
                connection.instanceFollowRedirects = false
                check(connection.responseCode == HttpURLConnection.HTTP_OK)
                val bytes = connection.inputStream.use { it.readBoundedBytes(weight.size) }
                currentCoroutineContext().ensureActive()
                check(valid(bytes, weight)) { "Invalid OCR data" }
                check(target.parentFile!!.mkdirs() || target.parentFile!!.isDirectory)
                val pending = File(target.parentFile, "${weight.language}.part")
                try {
                    pending.writeBytes(bytes)
                    check(pending.renameTo(target)) { "Cannot install OCR data" }
                } finally {
                    pending.delete()
                }
            } finally {
                connection.disconnect()
            }
        }
    }

    /**
     * Deletes only the known language weight files and reports deletion failures.
     */

    fun remove(context: Context) {
        weights.forEach { weight ->
            val target = file(context, weight)
            check(!target.exists() || target.delete()) { "Cannot remove OCR data" }
        }
    }

    /**
     * Compares the bounded data bytes with the pinned size and SHA-256 digest.
     */

    private fun valid(bytes: ByteArray, weight: Weight): Boolean = bytes.size == weight.size &&
        MessageDigest.getInstance("SHA-256").digest(bytes).joinToString("") { "%02x".format(it) } == weight.sha256
}
