/*
 * Copyright (c) 2026 EIDO AUTOMATION S.L.
 * All rights reserved.
 *
 * Purpose: Provide local images for EIDO Select.
 * Responsibility: Adapt explicit application operations to validated Android platform boundaries.
 */

package com.eido.select.media

import android.content.Context
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.net.Uri
import com.eido.select.domain.ImageCrop
import com.eido.select.domain.MediaLimits
import com.google.zxing.BarcodeFormat
import com.google.zxing.BinaryBitmap
import com.google.zxing.DecodeHintType
import com.google.zxing.MultiFormatReader
import com.google.zxing.RGBLuminanceSource
import com.google.zxing.common.HybridBinarizer
import java.io.ByteArrayOutputStream
import java.nio.ByteBuffer
import java.util.Base64

/** ImageDecoder applies orientation; re-encoding strips EXIF/location and external URI references. */
object LocalImages {

    /**
     * Reads a user-selected image URI within the configured byte bound.
     */
    fun read(
        context: Context,
        uri: Uri
    ): ByteArray = requireNotNull(context.contentResolver.openInputStream(uri)).use { input ->
        input.readBoundedBytes(MediaLimits.INPUT_BYTES)
    }

    /**
     * Decodes image bytes under the pixel and target-edge limits.
     */
    fun decode(bytes: ByteArray, maxEdge: Int = MediaLimits.MAX_EDGE): Bitmap {
        require(bytes.size <= MediaLimits.INPUT_BYTES)
        return ImageDecoder.decodeBitmap(ImageDecoder.createSource(ByteBuffer.wrap(bytes))) { decoder, info, _ ->
            require(info.size.width.toLong() * info.size.height <= MediaLimits.MAX_PIXELS)
            val scale = minOf(1.0, maxEdge.toDouble() / maxOf(info.size.width, info.size.height))
            decoder.setTargetSize(
                (info.size.width * scale).toInt().coerceAtLeast(1),
                (info.size.height * scale).toInt().coerceAtLeast(1)
            )
            decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
        }
    }

    /**
     * Re-encodes a bounded image to strip metadata while respecting the requested shape and alpha
     * policy.
     */
    fun sanitize(
        bytes: ByteArray,
        square: Boolean,
        focusX: Float = .5f,
        focusY: Float = .5f,
        preserveAlpha: Boolean = false,
        crop: ImageCrop? = null
    ): String {
        var bitmap = decode(
            bytes,
            if (crop == null &&
                (square || preserveAlpha)
            ) {
                MediaLimits.AVATAR_EDGE
            } else {
                MediaLimits.MAX_EDGE
            }
        )
        if (crop != null) {
            val bounds = crop.pixels(bitmap.width, bitmap.height)
            val cropped = Bitmap.createBitmap(bitmap, bounds.left, bounds.top, bounds.width, bounds.height)
            if (cropped !== bitmap) bitmap.recycle()
            bitmap = cropped
            val maxEdge = if (square) MediaLimits.AVATAR_EDGE else MediaLimits.MAX_EDGE
            val scale = minOf(1f, maxEdge.toFloat() / maxOf(bitmap.width, bitmap.height))
            if (scale < 1f) {
                val resized = Bitmap.createScaledBitmap(
                    bitmap,
                    (bitmap.width * scale).toInt().coerceAtLeast(1),
                    (
                        bitmap.height *
                            scale
                        ).toInt().coerceAtLeast(1),
                    true
                )
                if (resized !== bitmap) bitmap.recycle()
                bitmap = resized
            }
        } else if (square) {
            val edge = minOf(bitmap.width, bitmap.height)
            val cropped = Bitmap.createBitmap(
                bitmap,
                ((bitmap.width - edge) * focusX.coerceIn(0f, 1f)).toInt(),
                (
                    (
                        bitmap.height -
                            edge
                        ) *
                        focusY.coerceIn(0f, 1f)
                    ).toInt(),
                edge,
                edge
            )
            if (cropped !== bitmap) bitmap.recycle()
            bitmap = cropped
        }
        try {
            if (preserveAlpha) {
                while (true) {
                    val out = ByteArrayOutputStream()
                    bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
                    if (out.size() <=
                        MediaLimits.ENCODED_BYTES
                    ) {
                        return Base64.getEncoder().encodeToString(out.toByteArray())
                    }
                    require(minOf(bitmap.width, bitmap.height) > 1) { "Image cannot fit storage limit" }
                    val smaller = Bitmap.createScaledBitmap(
                        bitmap,
                        (bitmap.width / 2).coerceAtLeast(1),
                        (
                            bitmap.height /
                                2
                            ).coerceAtLeast(1),
                        true
                    )
                    bitmap.recycle()
                    bitmap = smaller
                }
            }
            for (quality in listOf(88, 75, 60, 45, 30)) {
                val out = ByteArrayOutputStream()
                bitmap.compress(Bitmap.CompressFormat.JPEG, quality, out)
                if (out.size() <=
                    MediaLimits.ENCODED_BYTES
                ) {
                    return Base64.getEncoder().encodeToString(out.toByteArray())
                }
            }
            throw IllegalArgumentException("Image cannot fit storage limit")
        } finally {
            bitmap.recycle()
        }
    }

    /**
     * Decodes an embedded card image for local rendering.
     */
    fun bitmap(encoded: String): Bitmap? = if (encoded.isBlank()) null else decode(Base64.getDecoder().decode(encoded))

    /**
     * Decodes supported QR content from bounded local image bytes.
     */
    fun qr(bytes: ByteArray): String {
        val bitmap = decode(bytes, 2000)
        try {
            val pixels = IntArray(bitmap.width * bitmap.height)
            bitmap.getPixels(pixels, 0, bitmap.width, 0, 0, bitmap.width, bitmap.height)
            val source = RGBLuminanceSource(bitmap.width, bitmap.height, pixels)
            return MultiFormatReader().decode(
                BinaryBitmap(HybridBinarizer(source)),
                mapOf(
                    DecodeHintType.POSSIBLE_FORMATS to listOf(BarcodeFormat.QR_CODE),
                    DecodeHintType.CHARACTER_SET to "UTF-8",
                    DecodeHintType.TRY_HARDER to true
                )
            ).text
        } finally {
            bitmap.recycle()
        }
    }
}
