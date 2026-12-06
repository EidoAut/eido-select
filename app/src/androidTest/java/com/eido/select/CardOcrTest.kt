/*
 * Copyright (c) 2026 EIDO AUTOMATION S.L.
 * All rights reserved.
 *
 * Purpose: Provide card ocr test for EIDO Select.
 * Responsibility: Verify Android behavior using isolated synthetic fixtures and explicit test prerequisites.
 */

package com.eido.select

import android.content.ContextWrapper
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.net.Uri
import androidx.test.platform.app.InstrumentationRegistry
import com.eido.select.ocr.CardOcr
import java.io.File
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Test

/** Real native recognition; weights are staged explicitly into isolated test storage, never downloaded here. */
class CardOcrTest {
    private val target = InstrumentationRegistry.getInstrumentation().targetContext
    private val isolated = object : ContextWrapper(target) {
        /**
         * Regression: get no backup files dir.
         */
        override fun getNoBackupFilesDir(): File = File(target.filesDir, "ocr-test")
    }

    /**
     * Regression: recognizes synthetic card with pinned native engine.
     */
    @Test fun recognizesSyntheticCardWithPinnedNativeEngine() = runBlocking {
        assumeTrue(
            "Native OCR requires explicitly staged weights and -e ocr true",
            InstrumentationRegistry.getArguments().getString("ocr") == "true"
        )
        assertTrue("Stage pinned eng/spa weights in files/ocr-test/ocr/tessdata", CardOcr.ready(isolated))
        val file = syntheticCard()
        try {
            val started = System.nanoTime()
            val draft = CardOcr.read(isolated, Uri.fromFile(file))
            val elapsedMs = (System.nanoTime() - started) / NANOS_PER_MS
            assertEquals("Alex Morgan", draft.contact.name)
            assertEquals("alex@example.com", draft.contact.email)
            assertEquals("+12025550143", draft.contact.phone)
            assertEquals("https://www.example.com", draft.contact.website)
            assertTrue(draft.contact.sharedFields.isEmpty())
            assertFalse(draft.contact.assistantVisible)
            val evidence = "Synthetic OCR: ${elapsedMs}ms\n${draft.recognizedText}"
            File(target.filesDir, "ocr-test-result.txt").writeText(evidence)
        } finally {
            file.delete()
        }
    }

    /**
     * Regression: corrupt model cannot load.
     */
    @Test fun corruptModelCannotLoad() = runBlocking {
        val broken = object : ContextWrapper(target) {
            /**
             * Redirects OCR storage to the test-owned directory so installed user weights are not
             * mutated.
             */
            override fun getNoBackupFilesDir(): File = File(target.cacheDir, "ocr-invalid-test")
        }
        val file = File(broken.noBackupFilesDir, "ocr/tessdata/eng.traineddata")
        file.parentFile!!.mkdirs()
        try {
            file.writeBytes(ByteArray(ENGLISH_WEIGHT_BYTES))
            assertFalse(CardOcr.ready(broken))
        } finally {
            file.delete()
        }
    }

    /**
     * Creates a deterministic printed-card image for native OCR without photographing personal data.
     */
    private fun syntheticCard(): File {
        val bitmap = Bitmap.createBitmap(WIDTH, HEIGHT, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        canvas.drawColor(Color.WHITE)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.BLACK
            textSize = TEXT_SIZE
        }
        listOf(
            "Alex Morgan",
            "Automation engineer",
            "Example Engineering Ltd",
            "alex@example.com",
            "+1 202 555 0143",
            "www.example.com"
        ).forEachIndexed { index, text ->
            canvas.drawText(text, MARGIN, MARGIN + index * LINE_HEIGHT, paint)
        }
        val file = File(target.cacheDir, "ocr-synthetic-card.png")
        try {
            file.outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, PNG_QUALITY, it) }
        } finally {
            bitmap.recycle()
        }
        return file
    }

    /**
     * Bounds and deterministic constants for this test fixture; no production configuration is
     * changed.
     */
    private companion object {
        const val ENGLISH_WEIGHT_BYTES = 4113088
        const val WIDTH = 1400
        const val HEIGHT = 800
        const val TEXT_SIZE = 48f
        const val MARGIN = 100f
        const val LINE_HEIGHT = 100f
        const val PNG_QUALITY = 100
        const val NANOS_PER_MS = 1_000_000
    }
}
