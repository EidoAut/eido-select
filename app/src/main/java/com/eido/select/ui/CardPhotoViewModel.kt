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

internal data class CardPhotoState(
    val ready: Boolean = false,
    val busy: Boolean = false,
    val status: Int = R.string.ocr_busy,
    val error: Int? = null,
    val draft: CardTextDraft? = null,
    val capture: Uri? = null
)

@HiltViewModel
internal class CardPhotoViewModel @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val saved: SavedStateHandle
) : ViewModel() {
    private val mutable = MutableStateFlow(CardPhotoState())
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

    fun install() = work(R.string.ocr_downloading) {
        CardOcr.install(context)
        mutable.update { it.copy(ready = true) }
    }
    fun remove() = work(R.string.ocr_removing) {
        CardOcr.remove(context)
        mutable.update { it.copy(ready = false) }
    }
    fun discard() {
        mutable.update { it.copy(draft = null) }
    }
    fun cancel() {
        operation?.cancel()
    }
    fun error() {
        mutable.update { it.copy(error = R.string.ocr_error) }
    }
    fun captureLaunched() {
        mutable.update { it.copy(capture = null) }
    }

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
    fun read(uri: Uri) = work { recognize(uri) }
    private suspend fun recognize(uri: Uri) {
        val draft = CardOcr.read(context, uri)
        mutable.update { it.copy(draft = draft) }
    }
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
    private companion object {
        const val CAPTURE = "ocr_capture"
    }
}
