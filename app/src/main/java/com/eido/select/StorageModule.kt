/*
 * Copyright (c) 2026 EIDO AUTOMATION S.L.
 * All rights reserved.
 *
 * Purpose: Provide storage module for EIDO Select.
 * Responsibility: Wire Android entry points and application-owned dependencies.
 */

package com.eido.select

import android.app.Application
import android.content.Context
import androidx.room.Room
import com.eido.select.data.ContactStores
import com.eido.select.data.EidoDatabase
import com.eido.select.data.LocalRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.HiltAndroidApp
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object StorageModule {
    @Provides @Singleton
    fun databases(@ApplicationContext context: Context): RepositoryProvider = RepositoryProvider(context)

    @Provides
    fun contactStores(provider: RepositoryProvider): ContactStores = provider
}
class RepositoryProvider(context: Context) : ContactStores {
    val real =
        LocalRepository(
            Room.databaseBuilder(
                context,
                EidoDatabase::class.java,
                "eido.db"
            ).addMigrations(EidoDatabase.MIGRATION_1_2, EidoDatabase.MIGRATION_2_3, EidoDatabase.MIGRATION_3_4).build()
        )
    override val demo =
        LocalRepository(
            Room.databaseBuilder(
                context,
                EidoDatabase::class.java,
                "eido-demo.db"
            ).addMigrations(EidoDatabase.MIGRATION_1_2, EidoDatabase.MIGRATION_2_3, EidoDatabase.MIGRATION_3_4).build()
        )
    override fun get(demoMode: Boolean): LocalRepository = if (demoMode) demo else real
}
