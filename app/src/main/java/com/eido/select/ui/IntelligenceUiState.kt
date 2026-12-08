/*
 * Copyright (c) 2026 EIDO AUTOMATION S.L.
 * All rights reserved.
 *
 * Purpose: Provide intelligence view model for EIDO Select.
 * Responsibility: Present local application state and coordinate explicit user actions.
 */

package com.eido.select.ui

import com.eido.select.domain.Contact
import com.eido.select.domain.ConversationMessage
import com.eido.select.domain.InferenceBackend
import com.eido.select.domain.IntelligenceState
import com.eido.select.domain.Recommendation
import com.eido.select.domain.ToolRequest
import com.eido.select.intelligence.DeviceCapabilities
import kotlinx.serialization.Serializable

/** Observed process/model measurements; nullable values mean that metric was not measured. */
@Serializable data class IntelligenceBenchmark(
    val modelId: String,
    val backend: String,
    val loadMillis: Long,
    val firstTokenMillis: Long?,
    val generationMillis: Long,
    val sampledPssKb: Int,
    val device: DeviceCapabilities,
    val tokensPerSecond: Double? = null,
    val promptTokensPerSecond: Double? = null,
    val processLifetimePeakRssKb: Long? = null,
    val lastToolMillis: Long? = null,
    val lastEndToEndMillis: Long? = null
)

/** Immutable presentation snapshot; native resources remain with their lifecycle owner. */
data class IntelligenceUiState(
    val consent: Boolean = false,
    val eligibleContacts: Int = 0,
    val totalContacts: Int = 0,
    val busy: Boolean = false,
    val silentWarmup: Boolean = false,
    val ready: Boolean = false,
    val installed: Boolean = false,
    val phase: IntelligenceState = IntelligenceState.IDLE,
    val messages: List<ConversationMessage> = emptyList(),
    val results: List<Contact> = emptyList(),
    val matches: List<Recommendation> = emptyList(),
    val error: Boolean = false,
    val failure: OperationFailure? = null,
    val progress: Float? = null,
    val draft: String = "",
    val backend: InferenceBackend = InferenceBackend.CPU,
    val fallback: Boolean = false,
    val benchmark: IntelligenceBenchmark? = null,
    val rememberHistory: Boolean = false,
    val plan: ToolRequest? = null
)
