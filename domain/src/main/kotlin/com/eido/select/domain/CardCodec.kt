/*
 * Copyright (c) 2026 EIDO AUTOMATION S.L.
 * All rights reserved.
 *
 * Purpose: Provide card codec for EIDO Select.
 * Responsibility: Own domain rules and immutable contracts independently of Android adapters.
 */

package com.eido.select.domain

import java.util.UUID
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

/**
 * Validated EIDO/vCard interchange boundary; imported data receives conservative sharing defaults.
 */
object CardCodec {
    private val json = Json {
        ignoreUnknownKeys = false
        encodeDefaults = true
    }

    /**
     * Serializes the bounded version-one archive representation, including private fields when
     * supplied.
     */
    fun backup(archive: Archive): String = json.encodeToString(archive)

    /**
     * Serializes a shared personal-card representation without granting assistant access.
     */
    fun enriched(contact: Contact): String = backup(Archive(contacts = listOf(contact.shared())))

    /**
     * Detects supported interchange formats and validates all records before returning an unpersisted
     * archive.
     */
    fun decode(text: String): Archive {
        require(text.toByteArray().size <= Limits.FILE_BYTES) { "File is too large" }
        val trimmed = text.trim().removePrefix("\uFEFF")
        val archive = when {
            trimmed.startsWith("{") -> json.decodeFromString<Archive>(trimmed)
            trimmed.startsWith("BEGIN:VCARD", true) -> Archive(contacts = parseVcards(trimmed))
            trimmed.startsWith("MECARD:", true) -> Archive(contacts = listOf(parseMecard(trimmed)))
            else -> throw IllegalArgumentException("Unsupported card format")
        }
        require(archive.format == "eido-select" && archive.version == 1) { "Unsupported version" }
        require(
            archive.contacts.size <= Limits.CONTACTS &&
                archive.contacts.map {
                    it.id
                }.distinct().size == archive.contacts.size
        ) { "Invalid contact collection" }
        archive.contacts.forEach { it.validate() }
        archive.profile?.validate()
        require(archive.interactions.size <= Limits.CONTACTS * 10)
        require(
            archive.interactions.map {
                it.id
            }.distinct().size == archive.interactions.size
        ) { "Duplicate interaction identifiers" }
        val ids = archive.contacts.map { it.id }.toSet()
        require(
            archive.interactions.all {
                it.contactId in ids && it.summary.length <= Limits.TEXT &&
                    it.kind.length <= 100 &&
                    runCatching { UUID.fromString(it.id) }.isSuccess
            }
        ) { "Invalid interactions" }
        return archive
    }

    /**
     * Creates a new local identity and clears assistant visibility/sharing inherited from untrusted
     * input.
     */
    fun imported(contact: Contact): Contact = contact.copy(
        id = UUID.randomUUID().toString(),
        notes = "",
        source = "import",
        assistantVisible = false,
        sharedFields = setOf("name", "role", "company"),
        facts = contact.facts.map {
            it.copy(provenance = Provenance.DECLARED)
        }
    )

    /**
     * Decodes the supported interchange escapes without interpreting executable content.
     */
    private fun unescape(s: String) = s.replace(Regex("\\\\([nN,;\\\\])")) {
        if (it.groupValues[1].equals(
                "n",
                true
            )
        ) {
            "\n"
        } else {
            it.groupValues[1]
        }
    }

    /**
     * Encodes the explicitly shared fields using the supported vCard interchange adapter.
     */
    fun vcard(contact: Contact): String = VCardCodec.encode(contact.shared())

    /**
     * Encodes a compact shared card within QR capacity or rejects oversize content.
     */
    fun qr(contact: Contact): String = VCardCodec.encode(contact.shared(), includePhoto = false).also {
        require(it.toByteArray().size <= Limits.QR_BYTES) { "Card too large for QR; share a file" }
    }

    /**
     * Decodes supported vCards to validated contacts without persisting or granting consent.
     */
    private fun parseVcards(text: String): List<Contact> = VCardCodec.decode(text)

    /**
     * Parses a bounded MECARD payload into a new untrusted contact draft.
     */
    private fun parseMecard(text: String): Contact {
        val values = text.substringAfter(':').split(Regex("(?<!\\\\);")).filter { ':' in it }.associate {
            it.substringBefore(':').uppercase() to
                unescape(it.substringAfter(':'))
        }
        return Contact(
            name = values["N"].orEmpty().replace(',', ' '),
            phone = values["TEL"].orEmpty(),
            email = values["EMAIL"].orEmpty(),
            company = values["ORG"].orEmpty(),
            source = "mecard"
        ).validate()
    }

    /**
     * Exports the supplied contacts as escaped CSV cells; caller owns which records may be exported.
     */
    fun csv(contacts: List<Contact>): String {
        /**
         * Escapes CSV delimiters and quotes while guarding spreadsheet formula prefixes.
         */
        fun cell(value: String): String {
            val safe = if (value.trimStart().firstOrNull() in
                listOf('=', '+', '-', '@', '\t', '\r')
            ) {
                "'$value"
            } else {
                value
            }
            return "\"${safe.replace("\"", "\"\"")}\""
        }
        return "name,role,company,email,phone\r\n" + contacts.joinToString("\r\n") { c ->
            val s = c.shared()
            listOf(s.name, s.role, s.company, s.email, s.phone).joinToString(",", transform = ::cell)
        }
    }
}
