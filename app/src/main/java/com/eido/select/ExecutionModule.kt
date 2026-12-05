/*
 * Copyright (c) 2026 EIDO AUTOMATION S.L.
 * All rights reserved.
 *
 * Purpose: Provide execution module for EIDO Select.
 * Responsibility: Wire Android entry points and application-owned dependencies.
 */

package com.eido.select

import com.eido.select.execution.ExecutionDispatchers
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

/**
 * Provides dispatcher and native-cleanup ownership to injected application components.
 */
@Module
@InstallIn(SingletonComponent::class)
object ExecutionModule {

    /**
     * Supplies the application IO dispatcher at the composition boundary.
     */
    @Provides
    fun dispatchers(): ExecutionDispatchers = ExecutionDispatchers(Dispatchers.IO)
}
