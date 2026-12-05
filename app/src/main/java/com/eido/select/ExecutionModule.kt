/*
 * Copyright (c) 2026 EIDO AUTOMATION S.L.
 * All rights reserved.
 *
 * Purpose: Provide execution module for EIDO Select.
 * Responsibility: Wire Android entry points and application-owned dependencies.
 */

package com.eido.select

import com.eido.select.intelligence.LiteRtIntelligenceProvider
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

data class ExecutionDispatchers(val io: CoroutineDispatcher)

@Module
@InstallIn(SingletonComponent::class)
object ExecutionModule {
    @Provides
    fun dispatchers(): ExecutionDispatchers = ExecutionDispatchers(Dispatchers.IO)
}

/** Process-owned cleanup survives ViewModel cancellation; native work still awaits completion. */
@Singleton
class NativeCleanup @Inject constructor() {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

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
