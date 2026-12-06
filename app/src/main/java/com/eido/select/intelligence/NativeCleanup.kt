/*
 * Copyright (c) 2026 EIDO AUTOMATION S.L.
 * All rights reserved.
 * Purpose: Finish native disposal after presentation-owner cancellation.
 * Responsibility: Preserve await-before-close and sanitized cleanup diagnostics.
 */

package com.eido.select.intelligence

import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/** Process-owned cleanup survives ViewModel cancellation; native work still awaits completion. */
@Singleton
class NativeCleanup @Inject constructor() {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    /** Schedules final disposal; failure logging omits paths, prompts and contact values. */
    @Suppress("TooGenericExceptionCaught") // Terminal cleanup boundary logs category only; never reports success.
    fun release(provider: LiteRtIntelligenceProvider) {
        scope.launch {
            try {
                provider.dispose()
            } catch (cancelled: kotlinx.coroutines.CancellationException) {
                throw cancelled
            } catch (failure: Exception) {
                // Deliberately omit exception messages, paths, prompts and professional data.
                android.util.Log.e("EidoNativeCleanup", "Native release failed: ${failure.javaClass.simpleName}")
            }
        }
    }
}
