/*
 * Copyright (c) 2026 EIDO AUTOMATION S.L.
 * All rights reserved.
 *
 * Purpose: Provide card images for EIDO Select.
 * Responsibility: Adapt explicit application operations to validated Android platform boundaries.
 */

package com.eido.select.integrations

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Color
import androidx.core.content.FileProvider
import com.eido.select.domain.CardCodec
import com.eido.select.domain.Contact
import com.eido.select.domain.MediaLimits
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.QRCodeWriter
import java.io.ByteArrayOutputStream
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Bounded image import adapter that sanitizes selected content before storing card media.
 */
object CardImages {
    private const val SHARE_RETENTION_MILLIS = 24 * 60 * 60 * 1000L
    private const val SHARE_CACHE_FILES = 20

    /**
     * Renders the bounded shared-card QR representation.
     */
    fun qr(contact: Contact, size: Int = 640): Bitmap {
        val matrix = QRCodeWriter().encode(
            CardCodec.qr(contact),
            BarcodeFormat.QR_CODE,
            size,
            size,
            mapOf(EncodeHintType.CHARACTER_SET to "UTF-8", EncodeHintType.MARGIN to 4)
        )
        return Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888).apply {
            val pixels = IntArray(size * size) { i ->
                if (matrix[
                        i %
                            size, i / size
                    ]
                ) {
                    Color.BLACK
                } else {
                    Color.WHITE
                }
            }
            setPixels(pixels, 0, size, 0, 0, size, size)
        }
    }

    /**
     * Renders the approved card appearance to exportable PNG bytes.
     */
    fun png(context: Context, contact: Contact): ByteArray {
        val image = CardRenderer.render(context, contact)
        return try {
            ByteArrayOutputStream().use {
                image.compress(Bitmap.CompressFormat.PNG, 100, it)
                it.toByteArray()
            }
        } finally {
            image.recycle()
        }
    }

    /**
     * Encodes the generated QR image as PNG without persisting contact data.
     */
    fun qrPng(contact: Contact): ByteArray {
        val image = qr(contact)
        return try {
            ByteArrayOutputStream().use {
                image.compress(Bitmap.CompressFormat.PNG, 100, it)
                it.toByteArray()
            }
        } finally {
            image.recycle()
        }
    }

    /**
     * Writes the requested export to the restricted sharing cache and opens explicit Android sharing.
     */
    suspend fun shareBytes(context: Context, bytes: ByteArray, filename: String, mime: String) {
        require(mime in setOf("text/vcard", "image/png"))
        val uri = withContext(Dispatchers.IO) {
            val file = prepareShare(context, bytes, filename)
            FileProvider.getUriForFile(context, "${context.packageName}.files", file)
        }
        withContext(Dispatchers.Main) {
            context.startActivity(
                Intent.createChooser(
                    Intent(
                        Intent.ACTION_SEND
                    ).setType(mime).putExtra(Intent.EXTRA_STREAM, uri).addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION),
                    null
                )
            )
        }
    }

    /** Caller owns IO dispatch. Unique paths keep earlier grants from exposing a later export. */
    @Synchronized
    internal fun prepareShare(context: Context, bytes: ByteArray, filename: String): File {
        require(filename.matches(Regex("[A-Za-z0-9._-]{1,80}")) && !filename.startsWith('.'))
        require(bytes.isNotEmpty() && bytes.size <= MediaLimits.INPUT_BYTES)
        val directory = File(context.cacheDir, "cards")
        if (!directory.isDirectory && !directory.mkdirs()) throw java.io.IOException("Cannot create export cache")
        val existing = directory.listFiles()?.filter { it.isFile }?.sortedByDescending { it.lastModified() }.orEmpty()
        val cutoff = System.currentTimeMillis() - SHARE_RETENTION_MILLIS
        existing.forEachIndexed { index, file ->
            if (index >= SHARE_CACHE_FILES - 1 || file.lastModified() < cutoff) {
                if (!file.delete()) throw java.io.IOException("Cannot prune export cache")
            }
        }
        return File(directory, "${java.util.UUID.randomUUID()}-$filename").apply { writeBytes(bytes) }
    }

    /**
     * Shares the selected contact as a vCard through the restricted cache provider.
     */
    suspend fun share(
        context: Context,
        contact: Contact
    ) = shareBytes(
        context,
        CardCodec.vcard(contact).toByteArray(),
        "eido-card.vcf",
        "text/vcard"
    )
}
