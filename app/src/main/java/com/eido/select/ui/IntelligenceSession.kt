/*
 * Copyright (c) 2026 EIDO AUTOMATION S.L.
 * All rights reserved.
 *
 * Purpose: Provide intelligence session for EIDO Select.
 * Responsibility: Own the process-lived presentation model and explicit navigation requests.
 */

package com.eido.select.ui

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.viewmodel.CreationExtras
import com.eido.select.intelligence.IntelligenceTaskMonitor
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Process-owned state: leaving or recreating an Activity does not cancel an explicit AI task. */
@Singleton
class IntelligenceSession @Inject constructor(val tasks: IntelligenceTaskMonitor) {
    private val store = ViewModelStore()
    private val navigation = MutableStateFlow(false)
    val openRequested = navigation.asStateFlow()

    /**
     * Queues navigation to intelligence without exposing result data through the notification intent.
     */

    fun requestOpen() {
        navigation.value = true
    }

    /**
     * Acknowledges the pending navigation request so recreation does not replay it.
     */
    fun consumeOpen() {
        navigation.value = false
    }

    /**
     * Returns the process-owned presentation model using the caller-supplied Hilt factory and creation
     * extras.
     */

    fun model(
        factory: ViewModelProvider.Factory,
        extras: CreationExtras = CreationExtras.Empty
    ): IntelligenceViewModel = ViewModelProvider(
        store,
        factory,
        extras
    )[IntelligenceViewModel::class.java]
}
