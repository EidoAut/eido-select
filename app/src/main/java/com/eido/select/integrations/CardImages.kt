package com.eido.select.integrations

import android.content.Context
import android.content.Intent
import android.graphics.*
import androidx.core.content.FileProvider
import com.eido.select.domain.*
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.QRCodeWriter
import java.io.ByteArrayOutputStream
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object CardImages {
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
    suspend fun shareBytes(context: Context, bytes: ByteArray, filename: String, mime: String) {
        val directory = File(context.cacheDir, "cards").apply { mkdirs() }
        val file = File(directory, filename).apply { writeBytes(bytes) }
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.files", file)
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
    suspend fun share(context: Context, contact: Contact) = shareBytes(context, CardCodec.vcard(contact).toByteArray(), "eido-card.vcf", "text/vcard")
}
