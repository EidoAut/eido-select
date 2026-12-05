/*
 * Copyright (c) 2026 EIDO AUTOMATION S.L.
 * All rights reserved.
 *
 * Purpose: Provide intelligence session for EIDO Select.
 * Responsibility: Provide bounded local intelligence infrastructure without remote inference.
 */

package com.eido.select.intelligence

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.viewmodel.CreationExtras
import com.eido.select.ui.IntelligenceViewModel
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

    fun requestOpen() {
        navigation.value = true
    }
    fun consumeOpen() {
        navigation.value = false
    }

    fun model(
        factory: ViewModelProvider.Factory,
        extras: CreationExtras = CreationExtras.Empty
    ): IntelligenceViewModel = ViewModelProvider(
        store,
        factory,
        extras
    )[IntelligenceViewModel::class.java]
}
