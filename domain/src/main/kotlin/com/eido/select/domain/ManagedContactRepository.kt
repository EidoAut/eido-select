package com.eido.select.domain

/** Editing operations needed by presentation, beyond the shared repository contract. */
interface ManagedContactRepository : ContactRepository {
    /** Bounded literal candidate IDs; ranking remains the domain engine's responsibility. */
    suspend fun fullText(query: String): List<String>

    /** Entire batch commits atomically; ambiguous merges fail without writes. */
    suspend fun importContacts(contacts: List<Contact>, merge: Boolean)
}
