/*
 * Copyright (c) 2026 EIDO AUTOMATION S.L.
 * All rights reserved.
 *
 * Purpose: Provide card photo view model for EIDO Select.
 * Responsibility: Present local application state and coordinate explicit user actions.
 */

package com.eido.select.ui

import android.content.Context
import android.net.Uri
import androidx.core.content.FileProvider
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.eido.select.R
import com.eido.select.domain.CardTextDraft
import com.eido.select.ocr.CardOcr
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Immutable OCR workflow snapshot including selected image, extracted draft and recoverable failure.
 */
internal data class CardPhotoState(
    val ready: Boolean = false,
    val busy: Boolean = false,
    val status: Int = R.string.ocr_busy,
    val error: Int? = null,
    val draft: CardTextDraft? = null,
    val capture: Uri? = null
)

/**
 * Owns cancellable OCR preparation and editable draft state; explicit acceptance is required to save.
 */
@HiltViewModel
internal class CardPhotoViewModel @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val saved: SavedStateHandle
) : ViewModel() {
    private val mutable = MutableStateFlow(
        CardPhotoState(
            draft = saved.get<String>(DRAFT)?.let {
                kotlinx.serialization.json.Json.decodeFromString<com.eido.select.domain.CardTextDraft>(it)
            }
        )
    )
    val state = mutable.asStateFlow()
    private var operation: Job? = null

    init {
        viewModelScope.launch {
            try {
                val ready = CardOcr.ready(context)
                mutable.update { it.copy(ready = ready) }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                error()
            }
        }
    }

    /**
     * Runs the explicitly requested optional OCR-data installation.
     */

    fun install() = work(R.string.ocr_downloading) {
        CardOcr.install(context)
        mutable.update { it.copy(ready = true) }
    }

    /**
     * Removes optional reader data through the serialized OCR owner.
     */
    fun remove() = work(R.string.ocr_removing) {
        CardOcr.remove(context)
        mutable.update { it.copy(ready = false) }
    }

    /**
     * Discards the recognition draft and its owned temporary capture.
     */
    fun discard() {
        saved.remove<String>(DRAFT)
        mutable.update { it.copy(draft = null) }
    }

    /**
     * Requests cancellation of the current recognition or reader operation.
     */
    fun cancel() {
        operation?.cancel()
    }

    /**
     * Publishes a sanitized capture/recognition error without retaining photo contents in diagnostics.
     */
    fun error() {
        mutable.update { it.copy(error = R.string.ocr_error) }
    }

    /**
     * Records that the system camera owns the pending capture operation.
     */
    fun captureLaunched() {
        mutable.update { it.copy(capture = null) }
    }

    /**
     * Prepares an app-owned temporary image destination before opening the camera.
     */

    fun prepareCapture() = work(R.string.ocr_camera_preparing) {
        val file = withContext(Dispatchers.IO) {
            val directory = File(context.cacheDir, "cards/ocr")
            check(directory.mkdirs() || directory.isDirectory)
            directory.listFiles()?.filter { it.isFile }?.forEach { check(it.delete()) }
            File.createTempFile("capture-", ".jpg", directory)
        }
        saved[CAPTURE] = file.name
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.files", file)
        mutable.update { it.copy(capture = uri) }
    }

    /**
     * Handles the camera result and recognizes only a completed capture.
     */

    fun captured(success: Boolean) = work {
        val name = saved.get<String>(CAPTURE) ?: return@work
        require(name == File(name).name && name.startsWith("capture-") && name.endsWith(".jpg"))
        val file = File(context.cacheDir, "cards/ocr/$name")
        try {
            if (success) recognize(FileProvider.getUriForFile(context, "${context.packageName}.files", file))
        } finally {
            saved.remove<String>(CAPTURE)
            withContext(NonCancellable + Dispatchers.IO) { file.delete() }
        }
    }

    /**
     * Recognizes an explicitly selected image without saving a contact automatically.
     */
    fun read(uri: Uri) = work { recognize(uri) }

    /**
     * Runs local recognition and exposes its editable draft after successful completion.
     */
    private suspend fun recognize(uri: Uri) {
        val draft = CardOcr.read(context, uri)
        saved[DRAFT] = kotlinx.serialization.json.Json.encodeToString(draft)
        mutable.update { it.copy(draft = draft) }
    }

    /**
     * Serializes recognition UI work, reports actual operation status and preserves cancellation.
     */
    private fun work(status: Int = R.string.ocr_busy, block: suspend () -> Unit) {
        if (operation?.isActive == true) return
        mutable.update { it.copy(busy = true, error = null, status = status) }
        operation = viewModelScope.launch {
            try {
                block()
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                error()
            } finally {
                mutable.update { it.copy(busy = false) }
            }
        }
    }

    /**
     * Shared constants and construction rules for CardPhotoViewModel; no per-instance mutable user
     * state.
     */
    private companion object {
        const val DRAFT = "ocr_draft"
        const val CAPTURE = "ocr_capture"
    }
}
