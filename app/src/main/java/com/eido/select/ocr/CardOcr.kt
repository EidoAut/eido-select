/*
 * Copyright (c) 2026 EIDO AUTOMATION S.L.
 * All rights reserved.
 *
 * Purpose: Provide card ocr for EIDO Select.
 * Responsibility: Support optional local business-card recognition without transmitting photographs.
 */

package com.eido.select.ocr

import android.content.Context
import android.net.Uri
import com.eido.select.domain.CardTextDraft
import com.eido.select.domain.CardTextParser
import com.eido.select.media.LocalImages
import com.googlecode.tesseract.android.TessBaseAPI
import java.util.concurrent.Executors
import kotlinx.coroutines.asCoroutineDispatcher
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.isActive
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

/** All native calls, including progress cancellation and disposal, use one owner thread. */
object CardOcr {
    private const val IMAGE_EDGE = 2000
    private const val RECOGNITION_NANOS = 45_000_000_000L
    private val owner = Executors.newSingleThreadExecutor { task -> Thread(task, "card-ocr") }.asCoroutineDispatcher()
    private val lock = Mutex()

    /**
     * Checks pinned reader files on the native owner thread without downloading.
     */

    suspend fun ready(context: Context): Boolean = withContext(owner) { lock.withLock { OcrModels.ready(context) } }

    /**
     * Serializes an explicit reader-data installation on the OCR owner thread.
     */
    suspend fun install(context: Context) = withContext(owner) { lock.withLock { OcrModels.install(context) } }

    /**
     * Serializes reader-data removal after prior OCR work has finished.
     */
    suspend fun remove(context: Context) = withContext(owner) { lock.withLock { OcrModels.remove(context) } }

    /**
     * Recognizes a bounded local image and returns an editable draft; cancellation is cooperative and
     * no contact is saved.
     */
    suspend fun read(context: Context, uri: Uri): CardTextDraft = withContext(owner) {
        lock.withLock {
            check(OcrModels.ready(context)) { "OCR data unavailable" }
            val bitmap = LocalImages.decode(LocalImages.read(context, uri), IMAGE_EDGE)
            val operation = currentCoroutineContext()
            val start = System.nanoTime()
            lateinit var engine: TessBaseAPI
            engine = TessBaseAPI {
                if (!operation.isActive || System.nanoTime() - start > RECOGNITION_NANOS) engine.stop()
            }
            try {
                check(engine.init(OcrModels.root(context).absolutePath, "eng+spa")) { "OCR initialization failed" }
                operation.ensureActive()
                engine.setImage(bitmap)
                engine.getHOCRText(0)
                operation.ensureActive()
                check(System.nanoTime() - start <= RECOGNITION_NANOS) { "OCR timed out" }
                val text = engine.getUTF8Text().orEmpty()
                check(text.isNotBlank()) { "No text recognized" }
                CardTextParser.parse(text)
            } finally {
                engine.recycle()
                bitmap.recycle()
            }
        }
    }
}
