/*
 * Copyright (c) 2026 EIDO AUTOMATION S.L.
 * All rights reserved.
 *
 * Purpose: Provide card text parser for EIDO Select.
 * Responsibility: Own domain rules and immutable contracts independently of Android adapters.
 */

package com.eido.select.domain

/** An untrusted, editable suggestion. Recognition never writes a contact or grants consent. */
@kotlinx.serialization.Serializable
data class CardTextDraft(val contact: Contact, val recognizedText: String)

/**
 * Bounds for untrusted OCR text and extracted candidate fields.
 */
object CardTextLimits {
    const val CHANNEL_CHARACTERS = 320
    const val CHARACTERS = 8000
    const val LINES = 100
    const val NAME_CHARACTERS = 200
    const val MIN_PHONE_DIGITS = 7
    const val MAX_PHONE_DIGITS = 15
    const val MIN_NAME_WORDS = 2
    const val MAX_NAME_WORDS = 5
}

/** Conservative extraction: literal addresses/numbers and labelled identity fields take priority. */
object CardTextParser {
    private val email = Regex("""[A-Za-z0-9.!#$%&'*+/=?^_`{|}~-]+@[A-Za-z0-9-]+(?:\.[A-Za-z0-9-]+)+""")
    private val website = Regex(
        """(?i)(?:https?://|www\.)[^\s<>]+|(?:[a-z0-9-]+\.)+(?:com|net|org|io|es|de|fr|co|uk)(?:/[^\s<>]*)?"""
    )
    private val phone = Regex("""(?<![\p{L}\d])\+?\d[\d ().-]{5,}\d(?![\p{L}\d])""")
    private val company = Regex("""(?i)\b(?:s\.?l\.?|s\.?a\.?|ltd|limited|inc|llc|gmbh|corp|corporation)\b""")
    private val role = Regex(
        """(?i)\b(?:director|directora|engineer|ingeniero|ingeniera|consultant|consultor|consultora|""" +
            "manager|sales|ventas|ceo|cto|founder|fundador|fundadora|architect|arquitecto|arquitecta|" +
            """designer|diseñador|diseñadora)\b"""
    )

    /**
     * Parses bounded OCR text into an editable contact draft without persistence or assistant
     * permission.
     */

    fun parse(text: String): CardTextDraft {
        require(text.length <= CardTextLimits.CHARACTERS) { "Too much recognized text" }
        require('\u0000' !in text) { "Invalid recognized text" }
        val lines = text.lines().map(String::trim).filter(String::isNotBlank)
        require(lines.size <= CardTextLimits.LINES) { "Too many recognized lines" }
        val emails = email.findAll(text).map { it.value }.filter { it.length <= CardTextLimits.CHANNEL_CHARACTERS }
            .distinct().take(MediaLimits.CHANNELS).toList()
        val withoutEmails = email.replace(text, " ")
        val links = website.findAll(withoutEmails).map { normalizeLink(it.value) }
            .filter { it.length <= Limits.TEXT }.distinct()
            .take(MediaLimits.CHANNELS).toList()
        val phones = extractPhones(website.replace(withoutEmails, " "))
        val linkedIn = links.firstOrNull { isLinkedIn(it) }.orEmpty()
        val identity = identity(lines)
        return CardTextDraft(
            Contact(
                name = identity.name,
                role = identity.role,
                company = identity.company,
                email = emails.firstOrNull().orEmpty(),
                emails = emails.drop(1),
                phone = phones.firstOrNull().orEmpty(),
                phones = phones.drop(1),
                website = links.firstOrNull { !isLinkedIn(it) }.orEmpty(),
                linkedIn = linkedIn,
                source = "ocr",
                sharedFields = emptySet(),
                assistantVisible = false
            ),
            text.trim()
        )
    }

    /**
     * Intermediate name, role and company candidates extracted from OCR lines before user review.
     */
    private data class Identity(val name: String, val role: String, val company: String)

    /**
     * Selects plausible name, role and company lines without inventing missing fields.
     */

    private fun identity(lines: List<String>): Identity {
        val companyLine = labelled(lines, "company", "empresa")
            ?: lines.firstOrNull { company.containsMatchIn(it) }.orEmpty()
        val roleLine = labelled(lines, "role", "title", "cargo", "puesto")
            ?: lines.firstOrNull { role.containsMatchIn(it) && it != companyLine }.orEmpty()
        val name = labelled(lines, "name", "nombre") ?: lines.firstOrNull {
            it != companyLine && it != roleLine && looksLikeName(it)
        }.orEmpty()
        return Identity(
            name.take(CardTextLimits.NAME_CHARACTERS),
            roleLine.take(Limits.TEXT),
            companyLine.take(Limits.TEXT)
        )
    }

    /**
     * Finds a supported explicitly labelled value in recognized text.
     */

    private fun labelled(lines: List<String>, vararg labels: String): String? = lines.firstNotNullOfOrNull { line ->
        if (':' in line && labels.any { it.equals(line.substringBefore(':').trim(), ignoreCase = true) }) {
            line.substringAfter(':').trim().takeIf(String::isNotBlank)
        } else {
            null
        }
    }

    /**
     * Applies conservative textual checks before proposing a name candidate.
     */

    private fun looksLikeName(value: String): Boolean {
        val words = value.split(Regex("""\s+"""))
        return words.size in CardTextLimits.MIN_NAME_WORDS..CardTextLimits.MAX_NAME_WORDS &&
            value.all { it.isLetter() || it in " '-.’" } &&
            words.all { it.firstOrNull()?.isUpperCase() == true || it in setOf("de", "del", "la", "van", "von") }
    }

    /**
     * Extracts bounded plausible phone candidates for user review.
     */

    private fun extractPhones(text: String): List<String> = phone.findAll(text).map { it.value.trim() }
        .filter { it.count(Char::isDigit) in CardTextLimits.MIN_PHONE_DIGITS..CardTextLimits.MAX_PHONE_DIGITS }
        .map { PhoneNumbers.normalize(it, "ZZ") ?: it }.distinct().take(MediaLimits.CHANNELS).toList()

    /**
     * Normalizes an extracted web value for the review draft.
     */

    private fun normalizeLink(value: String): String {
        val trimmed = value.trimEnd('.', ',', ';', ')')
        return if (trimmed.startsWith("http", ignoreCase = true)) trimmed else "https://$trimmed"
    }

    /**
     * Recognizes the LinkedIn host without treating arbitrary link text as a verified identity.
     */

    private fun isLinkedIn(value: String): Boolean {
        val host = runCatching { java.net.URI(value).host.orEmpty().lowercase(java.util.Locale.ROOT) }.getOrDefault("")
        return host == "linkedin.com" || host.endsWith(".linkedin.com")
    }
}
