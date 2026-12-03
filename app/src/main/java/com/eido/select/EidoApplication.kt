package com.eido.select

import android.app.Application
import android.content.Context
import androidx.room.Room
import com.eido.select.data.*
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.HiltAndroidApp
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@HiltAndroidApp class EidoApplication : Application()

@Module
@InstallIn(SingletonComponent::class)
object StorageModule {
    @Provides @Singleton
    fun databases(@ApplicationContext context: Context): RepositoryProvider = RepositoryProvider(context)
}
class RepositoryProvider(context: Context) {
    val real =
        LocalRepository(
            Room.databaseBuilder(
                context,
                EidoDatabase::class.java,
                "eido.db"
            ).addMigrations(EidoDatabase.MIGRATION_1_2, EidoDatabase.MIGRATION_2_3).build()
        )
    val demo =
        LocalRepository(
            Room.databaseBuilder(
                context,
                EidoDatabase::class.java,
                "eido-demo.db"
            ).addMigrations(EidoDatabase.MIGRATION_1_2, EidoDatabase.MIGRATION_2_3).build()
        )
    fun get(demoMode: Boolean) = if (demoMode) demo else real
}
