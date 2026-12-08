/*
 * Copyright (c) 2026 EIDO AUTOMATION S.L.
 * All rights reserved.
 *
 * Purpose: Provide backup view model for EIDO Select.
 * Responsibility: Present local application state and coordinate explicit user actions.
 */

package com.eido.select.ui

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.eido.select.data.Settings
import com.eido.select.domain.BackupManifest
import com.eido.select.domain.BackupProgress
import com.eido.select.integrations.BackupService
import com.eido.select.integrations.PreparedRestore
import dagger.hilt.android.lifecycle.HiltViewModel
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
 * Mutually exclusive backup lifecycle stages used to render progress and confirmation controls.
 */
enum class BackupPhase { IDLE, EXPORTING, PREPARING, CONFIRMATION, RESTORING, COMPLETED, FAILED }

/**
 * Immutable backup progress/error snapshot; a prepared restore is not yet committed user data.
 */
data class BackupUiState(
    val phase: BackupPhase = BackupPhase.IDLE,
    val progress: BackupProgress? = null,
    val manifest: BackupManifest? = null,
    val failure: OperationFailure? = null,
    val cleanupFailed: Boolean = false
) {
    val busy: Boolean get() = phase in setOf(BackupPhase.EXPORTING, BackupPhase.PREPARING, BackupPhase.RESTORING)
}

/** Owns one archive operation and one prepared restore. Passwords never enter renderable or saved state. */
@HiltViewModel
class BackupViewModel @Inject constructor(
    @dagger.hilt.android.qualifiers.ApplicationContext private val context: android.content.Context,
    private val service: BackupService,
    private val settings: Settings
) : ViewModel() {
    private val mutable = MutableStateFlow(BackupUiState())
    val state = mutable.asStateFlow()
    private var operation: Job? = null
    private var prepared: PreparedRestore? = null
    private var preparedDemo = false

    /** Reports provider cleanup failure instead of silently leaving an empty export behind. */
    fun abandon(uri: Uri) = work(BackupPhase.EXPORTING) {
        withContext(Dispatchers.IO) {
            check(android.provider.DocumentsContract.deleteDocument(context.contentResolver, uri)) {
                "Cannot remove abandoned export"
            }
        }
        BackupPhase.IDLE
    }

    /** Captures the selected data mode and clears the caller-owned password after success or failure. */
    fun export(uri: Uri, password: CharArray) = work(BackupPhase.EXPORTING, password) {
        discardPrepared()
        service.export(uri, settings.demoMode(), password, ::progress)
        BackupPhase.COMPLETED
    }

    /** Validates into staging; replacement always requires a second, explicit confirmation. */
    fun prepare(uri: Uri, password: CharArray) = work(BackupPhase.PREPARING, password) {
        discardPrepared()
        preparedDemo = settings.demoMode()
        val result = service.prepare(uri, password, ::progress)
        prepared = result
        mutable.update { it.copy(manifest = result.manifest) }
        BackupPhase.CONFIRMATION
    }

    /** Mode changes invalidate confirmation. Consent is revoked before the atomic replacement starts. */
    fun confirm() = work(BackupPhase.RESTORING) {
        check(settings.demoMode() == preparedDemo) { "Data mode changed" }
        val source = checkNotNull(prepared)
        settings.setConsent(false)
        settings.setLocalConsent(false)
        service.commit(source, preparedDemo, ::progress)
        discardPrepared()
        BackupPhase.COMPLETED
    }

    /** Cancels active work or discards the authenticated staging database without replacing user records. */
    fun cancel() {
        val cancelled = operation
        cancelled?.cancel()
        viewModelScope.launch {
            cancelled?.join()
            if (operation === cancelled) {
                discardPrepared()
                mutable.value = BackupUiState(cleanupFailed = mutable.value.cleanupFailed)
            }
        }
    }

    /** Serializes submissions; only a successfully prepared archive remains open after the operation. */
    // Terminal UI/cleanup boundary: classify failures without retaining sensitive exception messages.
    @Suppress("TooGenericExceptionCaught")
    private fun work(phase: BackupPhase, password: CharArray? = null, block: suspend () -> BackupPhase) {
        if (operation?.isActive == true) {
            password?.fill('\u0000')
            return
        }
        operation = viewModelScope.launch {
            mutable.value = BackupUiState(phase)
            try {
                val completed = block()
                mutable.update { it.copy(phase = completed) }
            } catch (cancelled: CancellationException) {
                mutable.value = BackupUiState()
                throw cancelled
            } catch (failure: Exception) {
                mutable.update { it.copy(phase = BackupPhase.FAILED, failure = OperationFailure.from(failure)) }
            } finally {
                password?.fill('\u0000')
                if (mutable.value.phase != BackupPhase.CONFIRMATION) discardPrepared()
            }
        }
    }

    /** Receives actual processed-record counts from the storage/format boundary, including from IO. */
    private fun progress(value: BackupProgress) {
        mutable.update { it.copy(progress = value) }
    }

    /** Cleanup outlives cancellation; no database close or file deletion occurs on the main thread. */
    // Terminal UI/cleanup boundary: classify failures without retaining sensitive exception messages.
    @Suppress("TooGenericExceptionCaught")
    private suspend fun discardPrepared() {
        val previous = prepared
        prepared = null
        try {
            withContext(NonCancellable + Dispatchers.IO) { previous?.close() }
        } catch (failure: Exception) {
            mutable.update { it.copy(cleanupFailed = true) }
            android.util.Log.e("EidoBackupCleanup", "Staging cleanup failed: ${failure.javaClass.simpleName}")
        }
    }

    /**
     * Discards a prepared staging database when presentation ownership ends.
     */

    override fun onCleared() {
        val active = operation?.isActive == true
        operation?.cancel()
        if (!active) {
            prepared?.let(service::discardLater)
            prepared = null
        }
    }
}
