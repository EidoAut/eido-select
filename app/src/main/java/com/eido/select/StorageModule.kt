/*
 * Copyright (c) 2026 EIDO AUTOMATION S.L.
 * All rights reserved.
 *
 * Purpose: Provide storage module for EIDO Select.
 * Responsibility: Wire Android entry points and application-owned dependencies.
 */

package com.eido.select

import android.content.Context
import com.eido.select.data.ContactStores
import com.eido.select.data.RepositoryProvider
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Wires independent real/demo repositories and preferences into Hilt consumers.
 */
@Module
@InstallIn(SingletonComponent::class)
object StorageModule {

    /**
     * Creates the process-owned pair of real and demo repositories.
     */
    @Provides @Singleton
    fun databases(@ApplicationContext context: Context): RepositoryProvider = RepositoryProvider(context)

    /**
     * Exposes repository selection through its existing testable contract.
     */

    @Provides
    fun contactStores(provider: RepositoryProvider): ContactStores = provider
}
