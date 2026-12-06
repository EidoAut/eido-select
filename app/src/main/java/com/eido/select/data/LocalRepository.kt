/*
 * Copyright (c) 2026 EIDO AUTOMATION S.L.
 * All rights reserved.
 *
 * Purpose: Provide local repository for EIDO Select.
 * Responsibility: Manage app-private persistence and distinguish real records from synthetic demo data.
 */

package com.eido.select.data

import androidx.room.withTransaction
import com.eido.select.domain.Archive
import com.eido.select.domain.CardCodec
import com.eido.select.domain.Contact
import com.eido.select.domain.Duplicates
import com.eido.select.domain.Fact
import com.eido.select.domain.Field
import com.eido.select.domain.Interaction
import com.eido.select.domain.Limits
import com.eido.select.domain.ManagedContactRepository
import com.eido.select.domain.Provenance
import com.eido.select.domain.normalize
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

/**
 * Room-backed validated contact storage; assistant authorization remains the caller's responsibility.
 */
class LocalRepository(private val db: EidoDatabase) : ManagedContactRepository {
    /** Shares the existing database owner with the streaming backup adapter. */
    internal fun backupStore(): RoomBackupStore = RoomBackupStore(db)

    private val dao = db.dao()
    private val json = Json { encodeDefaults = true }

    /**
     * Reconstructs contacts and their normalized facts within the caller-owned Room transaction.
     */
    private suspend fun materialize(rows: List<ContactRow>): List<Contact> {
        val facts = dao.facts().groupBy { it.contactId }
        return rows.map { row ->
            json.decodeFromString<Contact>(row.payload).copy(
                facts = facts[row.id].orEmpty().map {
                    Fact(Field.valueOf(it.field), it.value, Provenance.valueOf(it.provenance))
                }
            )
        }
    }

    /**
     * Observes consistent contact snapshots and materializes them on IO.
     */
    override fun observeContacts(): Flow<List<Contact>> = dao.observe().map { contacts() }.flowOn(Dispatchers.IO)

    /**
     * Reads a transactionally consistent snapshot of contacts and facts.
     */
    override suspend fun contacts(): List<Contact> = db.withTransaction { materialize(dao.contacts()) }

    /**
     * Reads one contact and its facts atomically, returning null when absent.
     */
    override suspend fun contact(id: String): Contact? = db.withTransaction {
        dao.contact(id)?.let { row ->
            json.decodeFromString<Contact>(row.payload).copy(
                facts = dao.contactFacts(id).map {
                    Fact(Field.valueOf(it.field), it.value, Provenance.valueOf(it.provenance))
                }
            )
        }
    }

    /**
     * Validates and atomically updates the contact payload, facts and full-text index under the
     * capacity bound.
     */
    override suspend fun save(contact: Contact) = db.withTransaction {
        contact.validate()
        val previous = this@LocalRepository.contact(contact.id)
        require(previous != null || dao.contactCount() < Limits.CONTACTS) { "Contact capacity exceeded" }
        dao.upsert(
            ContactRow(contact.id, contact.name, contact.email, json.encodeToString(contact.copy(facts = emptyList())))
        )
        dao.clearFacts(contact.id)
        dao.facts(
            contact.facts.distinctBy {
                it.field to it.value
            }.map { FactRow(contact.id, it.field.name, it.value, it.provenance.name) }
        )
        dao.clearSearch(contact.id)
        dao.index(
            SearchRow(
                contact.id,
                normalize(
                    listOf(contact.name, contact.role, contact.company, contact.description).plus(
                        contact.facts.map {
                            it.value
                        }
                    ).joinToString(" ")
                )
            )
        )
    }

    /**
     * Escapes bounded query tokens and returns limited literal candidate identifiers.
     */
    override suspend fun fullText(query: String): List<String> {
        val tokens = normalize(query).split(' ').filter(String::isNotBlank).take(20)
        return if (tokens.isEmpty()) emptyList() else dao.search(tokens.joinToString(" OR ") { "\"$it\"*" })
    }

    /**
     * Atomically removes the contact and its full-text row; schema cascades own dependent records.
     */
    override suspend fun delete(id: String) = db.withTransaction {
        dao.delete(id)
        dao.clearSearch(id)
    }

    /**
     * Reads the owner-card payload independently of the contact list.
     */
    override suspend fun profile(): Contact? = dao.profile()?.let { json.decodeFromString(it.payload) }

    /**
     * Validates and stores the owner-card payload using the singleton profile row.
     */
    override suspend fun saveProfile(contact: Contact) {
        dao.profile(ProfileRow(payload = json.encodeToString(contact.validate())))
    }

    /**
     * Maps private timeline rows for the selected contact to domain records.
     */
    override suspend fun interactions(id: String): List<Interaction> = dao.interactions(id).map {
        Interaction(
            it.id,
            it.contactId,
            it.kind,
            it.summary,
            it.at
        )
    }

    /**
     * Atomically persists an interaction and advances the referenced contact timestamp.
     */
    override suspend fun addInteraction(interaction: Interaction) = db.withTransaction {
        require(interaction.summary.length <= Limits.TEXT && interaction.kind.length <= 100)
        dao.interaction(
            InteractionRow(interaction.id, interaction.contactId, interaction.kind, interaction.summary, interaction.at)
        )
        contact(interaction.contactId)?.let { save(it.copy(lastInteraction = interaction.at)) }
        Unit
    }

    /**
     * Reads contacts, profile and private interactions within one consistent transaction.
     */
    override suspend fun backup(): Archive = db.withTransaction {
        Archive(
            contacts = contacts(),
            profile = profile(),
            interactions = dao.allInteractions().map {
                Interaction(it.id, it.contactId, it.kind, it.summary, it.at)
            }
        )
    }

    /** All-or-nothing preview-confirmed import, including ambiguity and capacity checks. */
    override suspend fun importContacts(contacts: List<Contact>, merge: Boolean) = db.withTransaction {
        require(contacts.size <= Limits.CONTACTS)
        val current = this@LocalRepository.contacts().associateBy { it.id }.toMutableMap()
        val writes = linkedMapOf<String, Contact>()
        contacts.forEach { raw ->
            raw.validate()
            val incoming = CardCodec.imported(raw)
            val matches = Duplicates.find(raw, current.values.toList())
            val next = if (!merge || matches.isEmpty()) {
                incoming
            } else {
                require(matches.size == 1) { "Ambiguous duplicate; import separately or select a contact" }
                Duplicates.merge(matches.single(), incoming)
            }.validate()
            current[next.id] = next
            writes[next.id] = next
            require(current.size <= Limits.CONTACTS)
        }
        writes.values.forEach { save(it) }
    }

    /**
     * Validates the legacy archive before an atomic replacement and disables restored assistant
     * visibility.
     */
    override suspend fun restore(archive: Archive) = db.withTransaction {
        CardCodec.decode(CardCodec.backup(archive))
        clear()
        archive.contacts.forEach { save(it.copy(assistantVisible = false)) }
        archive.profile?.let { saveProfile(it) }
        archive.interactions.forEach { addInteraction(it) }
    }

    /**
     * Clears this database only; schema cascades remove owned dependent records.
     */
    override suspend fun clear() = db.withTransaction {
        dao.clearContacts()
        dao.clearSearch()
        dao.clearProfile()
    }
}
