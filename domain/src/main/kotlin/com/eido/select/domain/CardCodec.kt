package com.eido.select.domain

import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.util.UUID

object CardCodec {
    private val json = Json { ignoreUnknownKeys = false; encodeDefaults = true }
    fun backup(archive: Archive): String = json.encodeToString(archive)
    fun enriched(contact: Contact): String = backup(Archive(contacts = listOf(contact.shared())))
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
        require(archive.contacts.size <= Limits.CONTACTS && archive.contacts.map { it.id }.distinct().size == archive.contacts.size) { "Invalid contact collection" }
        archive.contacts.forEach { it.validate() }; archive.profile?.validate()
        require(archive.interactions.size <= Limits.CONTACTS * 10)
        require(archive.interactions.map { it.id }.distinct().size == archive.interactions.size) { "Duplicate interaction identifiers" }
        val ids = archive.contacts.map { it.id }.toSet()
        require(archive.interactions.all { it.contactId in ids && it.summary.length <= Limits.TEXT && it.kind.length <= 100 && runCatching { UUID.fromString(it.id) }.isSuccess }) { "Invalid interactions" }
        return archive
    }
    fun imported(contact: Contact): Contact = contact.copy(
        id = UUID.randomUUID().toString(), notes = "", source = "import", assistantVisible = false,
        sharedFields = setOf("name", "role", "company"), facts = contact.facts.map { it.copy(provenance = Provenance.DECLARED) },
    )
    private fun escape(s: String) = s.replace("\\", "\\\\").replace("\r", "").replace("\n", "\\n").replace(";", "\\;").replace(",", "\\,")
    private fun unescape(s: String) = s.replace(Regex("\\\\([nN,;\\\\])")) { if (it.groupValues[1].equals("n", true)) "\n" else it.groupValues[1] }
    fun vcard(contact: Contact): String {
        val c = contact.shared()
        require(c.name.isNotBlank()) { "A shared name is required" }
        val lines = mutableListOf("BEGIN:VCARD", "VERSION:3.0", "FN:${escape(c.name)}", "N:;${escape(c.name)};;;")
        listOf("ORG" to c.company, "TITLE" to c.role, "EMAIL" to c.email, "TEL" to c.phone, "URL" to c.website, "NOTE" to c.description).filter { it.second.isNotBlank() }.forEach { lines.add("${it.first}:${escape(it.second)}") }
        lines.add("END:VCARD")
        return lines.joinToString("\r\n") { line ->
            val chunks = mutableListOf<String>(); var part = ""
            line.codePoints().forEach { cp ->
                val ch = String(Character.toChars(cp))
                if ((part + ch).toByteArray().size > 72) { chunks.add(part); part = " " }
                part += ch
            }; chunks.add(part); chunks.joinToString("\r\n")
        } + "\r\n"
    }
    fun qr(contact: Contact): String = vcard(contact).also { require(it.toByteArray().size <= Limits.QR_BYTES) { "Card too large for QR; share a file" } }
    private fun parseVcards(text: String): List<Contact> {
        val unfolded = text.replace(Regex("\\r?\\n[ \\t]"), "")
        val cards = Regex("BEGIN:VCARD\\s*(.*?)END:VCARD", setOf(RegexOption.DOT_MATCHES_ALL, RegexOption.IGNORE_CASE)).findAll(unfolded).toList()
        require(cards.isNotEmpty() && cards.size <= Limits.CONTACTS)
        return cards.map { match ->
            val properties = match.groupValues[1].lines().filter { ':' in it }.associate { line -> line.substringBefore(':').substringBefore(';').uppercase() to unescape(line.substringAfter(':').trimEnd()) }
            require(properties["VERSION"] in setOf("2.1", "3.0", "4.0")) { "Unsupported vCard version" }
            require(!match.value.contains("ENCODING=", true)) { "Encoded legacy vCard is unsupported" }
            Contact(name = properties["FN"] ?: properties["N"]?.replace(';', ' ')?.trim().orEmpty(), role = properties["TITLE"].orEmpty(), company = properties["ORG"].orEmpty(), email = properties["EMAIL"].orEmpty(), phone = properties["TEL"].orEmpty(), website = properties["URL"].orEmpty(), description = properties["NOTE"].orEmpty(), source = "vcard").validate()
        }
    }
    private fun parseMecard(text: String): Contact {
        val values = text.substringAfter(':').split(Regex("(?<!\\\\);")).filter { ':' in it }.associate { it.substringBefore(':').uppercase() to unescape(it.substringAfter(':')) }
        return Contact(name = values["N"].orEmpty().replace(',', ' '), phone = values["TEL"].orEmpty(), email = values["EMAIL"].orEmpty(), company = values["ORG"].orEmpty(), source = "mecard").validate()
    }
    fun csv(contacts: List<Contact>): String {
        fun cell(value: String): String {
            val safe = if (value.trimStart().firstOrNull() in listOf('=', '+', '-', '@', '\t', '\r')) "'$value" else value
            return "\"${safe.replace("\"", "\"\"")}\""
        }
        return "name,role,company,email,phone\r\n" + contacts.joinToString("\r\n") { c ->
            val s = c.shared(); listOf(s.name, s.role, s.company, s.email, s.phone).joinToString(",", transform = ::cell)
        }
    }
}
