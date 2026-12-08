/*
 * Copyright (c) 2026 EIDO AUTOMATION S.L.
 * All rights reserved.
 * Purpose: Own the separate real and synthetic Room databases.
 * Responsibility: Select a stable repository without crossing data-store identities.
 */

package com.eido.select.data

import android.content.Context
import androidx.room.Room

/** Process-lived repositories with explicit non-destructive schema migrations and separate files. */
class RepositoryProvider(context: Context) : ContactStores {
    val real =
        LocalRepository(
            Room.databaseBuilder(
                context,
                EidoDatabase::class.java,
                "eido.db"
            ).addMigrations(
                EidoDatabase.MIGRATION_1_2,
                EidoDatabase.MIGRATION_2_3,
                EidoDatabase.MIGRATION_3_4,
                EidoDatabase.MIGRATION_4_5
            ).build()
        )
    override val demo =
        LocalRepository(
            Room.databaseBuilder(
                context,
                EidoDatabase::class.java,
                "eido-demo.db"
            ).addMigrations(
                EidoDatabase.MIGRATION_1_2,
                EidoDatabase.MIGRATION_2_3,
                EidoDatabase.MIGRATION_3_4,
                EidoDatabase.MIGRATION_4_5
            ).build()
        )

    /** Captures the selected store; subsequent preference changes do not redirect this instance. */
    override fun get(demoMode: Boolean): LocalRepository = if (demoMode) demo else real
}
