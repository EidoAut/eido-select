/*
 * Copyright (c) 2026 EIDO AUTOMATION S.L.
 * All rights reserved.
 *
 * Purpose: Provide models for EIDO Select.
 * Responsibility: Own domain rules and immutable contracts independently of Android adapters.
 */

package com.eido.select.domain

import java.util.UUID
import kotlinx.coroutines.flow.Flow
import kotlinx.serialization.Serializable

/**
 * Central domain bounds for untrusted records, search requests and interchange payloads.
 */
object Limits {
    const val STORAGE_RESERVE = 256L * 1024 * 1024
    const val TEXT = 4000
    const val QUERY = 1000
    const val RESULTS = 20
    const val DEFAULT_RESULTS = 5
    const val FILE_BYTES = 2 * 1024 * 1024
    const val QR_BYTES = 900
    const val CONTACTS = 10000
    const val FTS_CANDIDATES = 1000
    const val FACTS = 150
}

/**
 * Supported professional fact categories used consistently by search, sharing and interchange.
 */
@Serializable enum class Field {
    SKILL,
    SERVICE,
    INDUSTRY,
    COUNTRY,
    CITY,
    MARKET,
    LANGUAGE,
    CERTIFICATION,
    TAG,
    PRODUCT,
    INTEREST,
    COLLABORATION,
    AVAILABILITY
}

/**
 * Recorded evidence origin; declared data must not be presented as independently verified.
 */
@Serializable enum class Provenance { DECLARED, VERIFIED }

/**
 * One professional value and its recorded provenance; retrieval cannot infer unsupported
 * qualifications.
 */
@Serializable data class Fact(val field: Field, val value: String, val provenance: Provenance = Provenance.DECLARED)

/**
 * Immutable professional record with explicit sharing and assistant-visibility policy; validate at
 * persistence boundaries.
 */
@Serializable data class Contact(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val role: String = "",
    val company: String = "",
    val description: String = "",
    val email: String = "",
    val phone: String = "",
    val website: String = "",
    val linkedIn: String = "",
    val phones: List<String> = emptyList(),
    val emails: List<String> = emptyList(),
    val links: List<ProfessionalLink> = emptyList(),
    val appearance: CardAppearance = CardAppearance(),
    val extraVcard: List<String> = emptyList(),
    val facts: List<Fact> = emptyList(),
    val notes: String = "",
    val source: String = "manual",
    val metAt: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val lastInteraction: Long? = null,
    val followUp: Long? = null,
    val relationship: Int = 0,
    val archived: Boolean = false,
    val sharedFields: Set<String> = setOf("name", "role", "company"),
    val assistantVisible: Boolean = false
) {
    /**
     * Rejects invalid identifiers, sizes, media and sharing fields; returns this unchanged contact on
     * success.
     */
    fun validate(): Contact {
        require(runCatching { UUID.fromString(id) }.isSuccess) { "Invalid identifier" }
        require(name.isNotBlank() && name.length <= 200) { "Name required (maximum 200 characters)" }
        require(
            listOf(role, company, description, email, phone, website, linkedIn, notes, source, metAt).all {
                it.length <=
                    Limits.TEXT &&
                    '\u0000' !in it
            }
        ) { "Invalid text size" }
        require(
            facts.size <= Limits.FACTS && facts.all {
                it.value.isNotBlank() && it.value.length <= 200
            }
        ) { "Invalid facts" }
        appearance.validate()
        require(
            extraVcard.size <= Limits.FACTS &&
                extraVcard.all { it.length <= Limits.TEXT && '\u0000' !in it && '\n' !in it && '\r' !in it }
        )
        require(
            listOf(phones, emails).all {
                it.size <= MediaLimits.CHANNELS &&
                    it.all { value ->
                        value.isNotBlank() && value.length <= 320 && '\u0000' !in value && '\n' !in value &&
                            '\r' !in value
                    }
            }
        )
        require(
            links.size <= MediaLimits.CHANNELS &&
                links.all {
                    it.label.length <= 80 && it.url.length <= 2000 &&
                        runCatching {
                            java.net.URI(it.url).let { uri ->
                                uri.scheme in setOf("https", "http") &&
                                    !uri.host.isNullOrBlank()
                            }
                        }.getOrDefault(false)
                }
        )
        require(relationship in 0..5) { "Invalid relationship level" }
        require(sharedFields.all { it in SHAREABLE }) { "Invalid sharing field" }
        return this
    }

    /** Strict projection for both card exchange and external assistants. */
    fun shared(): Contact = Contact(
        id = id, name = if ("name" in sharedFields) name else "",
        role = if ("role" in sharedFields) role else "",
        company = if ("company" in sharedFields) company else "",
        description = if ("description" in sharedFields) description else "",
        email = if ("email" in sharedFields) email else "",
        phone = if ("phone" in sharedFields) phone else "",
        website = if ("website" in sharedFields) website else "",
        linkedIn = if ("linkedIn" in sharedFields) linkedIn else "",
        phones = if ("phone" in sharedFields) phones else emptyList(),
        emails = if ("email" in sharedFields) emails else emptyList(),
        links = if ("links" in sharedFields) links else emptyList(),
        extraVcard = if ("extensions" in sharedFields) extraVcard else emptyList(),
        appearance = appearance.copy(
            photo = if ("photo" in
                sharedFields
            ) {
                appearance.photo
            } else {
                ""
            },
            logo = if ("logo" in
                sharedFields
            ) {
                appearance.logo
            } else {
                ""
            },
            backdrop = if ("backdrop" in
                sharedFields
            ) {
                appearance.backdrop
            } else {
                ""
            }
        ),
        facts = facts.filter { it.field.name in sharedFields }, createdAt = 0,
        sharedFields = sharedFields, source = "eido"
    )

    /**
     * Shared constants and construction rules for Models; no per-instance mutable user state.
     */
    companion object {
        val SHAREABLE =
            setOf(
                "name",
                "role",
                "company",
                "description",
                "email",
                "phone",
                "website",
                "linkedIn",
                "links",
                "photo",
                "logo",
                "backdrop",
                "extensions"
            ) +
                Field.entries.map { it.name }
    }
}

/**
 * Private contact activity with a stable identifier and epoch-millisecond timestamp.
 */
@Serializable data class Interaction(
    val id: String = UUID.randomUUID().toString(),
    val contactId: String,
    val kind: String,
    val summary: String,
    val at: Long = System.currentTimeMillis()
)

/**
 * Versioned interchange snapshot; decoding and restore must validate all records before persistence.
 */
@Serializable data class Archive(
    val format: String = "eido-select",
    val version: Int = 1,
    val contacts: List<Contact>,
    val profile: Contact? = null,
    val interactions: List<Interaction> = emptyList()
)

/**
 * Professional search criterion with optional verified-only evidence policy.
 */
data class Requirement(val field: Field, val value: String, val verifiedOnly: Boolean = false)

/**
 * Deterministic query with mandatory/preferred criteria and a bounded result limit.
 */
data class SearchRequest(
    val query: String = "",
    val required: List<Requirement> = emptyList(),
    val preferred: List<Requirement> = emptyList(),
    val maxResults: Int = Limits.DEFAULT_RESULTS
)

/**
 * Recorded fact matched to a requested value, including original provenance.
 */
data class Evidence(val field: String, val requested: String, val actual: String, val provenance: Provenance)

/**
 * Ranked contact with explicit matched, unmet and unknown evidence; score is not success probability.
 */
data class Recommendation(
    val contact: Contact,
    val score: Double,
    val matched: List<Evidence>,
    val unmet: List<String>,
    val unknown: List<String>,
    val request: SearchRequest? = null
)

/**
 * Storage contract for records and private history; assistant callers must apply revocable field
 * authorization.
 */
interface ContactRepository {
    /**
     * Observes snapshots in the selected store; collectors do not own or mutate persistence.
     */
    fun observeContacts(): Flow<List<Contact>>

    /**
     * Reads stored contacts; callers must apply assistant authorization before exposing results.
     */
    suspend fun contacts(): List<Contact>

    /** Text-only search/list snapshot; authoritative media remains available through contact(id). */
    suspend fun summaries(): List<Contact> = contacts().map { it.withoutMedia() }

    /**
     * Returns the stored identifier match, or null when absent; does not create records.
     */
    suspend fun contact(id: String): Contact? = contacts().firstOrNull { it.id == id }

    /**
     * Persists a validated contact under its stable identifier; storage failures propagate.
     */
    suspend fun save(contact: Contact)

    /**
     * Removes a contact and its owned dependent records from the selected store.
     */
    suspend fun delete(id: String)

    /**
     * Reads the owner card, returning null when no profile has been saved.
     */
    suspend fun profile(): Contact?

    /**
     * Validates and persists the owner card independently of the contact list.
     */
    suspend fun saveProfile(contact: Contact)

    /**
     * Reads private interaction records for the supplied contact identifier.
     */
    suspend fun interactions(id: String): List<Interaction>

    /**
     * Persists a private interaction and updates the contact interaction timestamp.
     */
    suspend fun addInteraction(interaction: Interaction)

    /**
     * Replaces the selected store from a validated archive; implementations must preserve atomicity on
     * failure.
     */
    suspend fun restore(archive: Archive)

    /**
     * Reads a consistent archive including private records; the caller owns export authorization and
     * encryption.
     */
    suspend fun backup(): Archive

    /**
     * Clears only this repository instance; callers own destructive-action confirmation and consent
     * revocation.
     */
    suspend fun clear()
}

/** Removes binary media from search snapshots without changing consent or professional evidence. */
fun Contact.withoutMedia(): Contact = copy(appearance = appearance.copy(photo = "", logo = "", backdrop = ""))
