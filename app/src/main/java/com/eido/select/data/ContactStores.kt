/*
 * Copyright (c) 2026 EIDO AUTOMATION S.L.
 * All rights reserved.
 *
 * Purpose: Provide contact stores for EIDO Select.
 * Responsibility: Manage app-private persistence and distinguish real records from synthetic demo data.
 */

package com.eido.select.data

import com.eido.select.domain.ManagedContactRepository

/** Captures the real/demo storage choice before asynchronous editing starts. */
interface ContactStores {
    val demo: ManagedContactRepository

    /**
     * Returns the captured real or synthetic store without mutating its records.
     */
    fun get(demoMode: Boolean): ManagedContactRepository
}
