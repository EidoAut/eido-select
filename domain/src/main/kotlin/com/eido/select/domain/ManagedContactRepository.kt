/*
 * Copyright (c) 2026 EIDO AUTOMATION S.L.
 * All rights reserved.
 *
 * Purpose: Provide managed contact repository for EIDO Select.
 * Responsibility: Own domain rules and immutable contracts independently of Android adapters.
 */

package com.eido.select.domain

/** Editing operations needed by presentation, beyond the shared repository contract. */
interface ManagedContactRepository : ContactRepository {
    /** Bounded literal candidate IDs; ranking remains the domain engine's responsibility. */
    suspend fun fullText(query: String): List<String>

    /** Accepted records commit atomically; duplicates and ambiguous matches follow the shared import policy. */
    suspend fun importContacts(contacts: List<Contact>, merge: Boolean): ImportReport
}
