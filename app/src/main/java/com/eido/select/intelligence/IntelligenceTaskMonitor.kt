/*
 * Copyright (c) 2026 EIDO AUTOMATION S.L.
 * All rights reserved.
 *
 * Purpose: Provide intelligence task monitor for EIDO Select.
 * Responsibility: Provide bounded local intelligence infrastructure without remote inference.
 */

package com.eido.select.intelligence

import android.content.Context
import android.content.Intent
import androidx.core.content.ContextCompat
import com.eido.select.domain.IntelligenceState
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

data class IntelligenceTaskStatus(
    val sequence: Long = 0,
    val active: Boolean = false,
    val phase: IntelligenceState = IntelligenceState.IDLE
)

object IntelligenceTaskLimits {
    const val TIMEOUT_MILLIS: Long = 600_000L
}

/** Notification metadata contains no query, contact, result, model output or private field. */
@Singleton
class IntelligenceTaskMonitor @Inject constructor(@ApplicationContext private val context: Context) {
    private val mutable = MutableStateFlow(IntelligenceTaskStatus())
    val state = mutable.asStateFlow()
    private var cancellation: (() -> Unit)? = null

    fun begin(cancel: () -> Unit) {
        cancellation = cancel
        mutable.value = IntelligenceTaskStatus(mutable.value.sequence + 1, true, IntelligenceState.INITIALIZING)
        ContextCompat.startForegroundService(context, Intent(context, IntelligenceTaskService::class.java))
    }

    fun phase(value: IntelligenceState) {
        if (mutable.value.active) mutable.value = mutable.value.copy(phase = value)
    }

    fun finish(value: IntelligenceState) {
        mutable.value = mutable.value.copy(active = false, phase = value)
        cancellation = null
    }

    fun cancel() {
        cancellation?.invoke()
    }
}
