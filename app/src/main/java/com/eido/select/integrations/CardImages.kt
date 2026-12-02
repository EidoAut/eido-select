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
        val matrix = QRCodeWriter().encode(CardCodec.qr(contact), BarcodeFormat.QR_CODE, size, size, mapOf(EncodeHintType.CHARACTER_SET to "UTF-8", EncodeHintType.MARGIN to 4))
        return Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888).apply { val pixels = IntArray(size * size) { i -> if (matrix[i % size, i / size]) Color.BLACK else Color.WHITE }; setPixels(pixels, 0, size, 0, 0, size, size) }
    }
    fun png(contact: Contact, brand: String): ByteArray {
        val shared = contact.shared(); require(shared.name.isNotBlank())
        val image = Bitmap.createBitmap(1200, 720, Bitmap.Config.ARGB_8888); val canvas = Canvas(image)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        paint.shader = LinearGradient(0f, 0f, 1200f, 720f, intArrayOf(Color.rgb(38, 40, 45), Color.rgb(11, 11, 13)), null, Shader.TileMode.CLAMP)
        canvas.drawRoundRect(0f, 0f, 1200f, 720f, 40f, 40f, paint); paint.shader = null; paint.color = Color.rgb(232, 233, 237)
        paint.textSize = 34f; canvas.drawText(brand, 70f, 100f, paint)
        paint.textSize = 48f; canvas.drawText(shared.name.take(28), 70f, 330f, paint)
        paint.textSize = 28f; canvas.drawText(shared.role.take(42), 70f, 385f, paint); canvas.drawText(shared.company.take(42), 70f, 430f, paint)
        val qr = qr(contact, 320); canvas.drawBitmap(qr, 830f, 340f, paint)
        return ByteArrayOutputStream().use { image.compress(Bitmap.CompressFormat.PNG, 100, it); it.toByteArray() }
    }
    suspend fun share(context: Context, contact: Contact) {
        val directory = File(context.cacheDir, "cards").apply { mkdirs() }
        val file = File(directory, "eido-card.vcf").apply { writeText(CardCodec.vcard(contact)) }
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.files", file)
        withContext(Dispatchers.Main) { context.startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).setType("text/vcard").putExtra(Intent.EXTRA_STREAM, uri).addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION), null)) }
    }
}
