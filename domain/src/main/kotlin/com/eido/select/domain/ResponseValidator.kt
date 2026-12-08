/*
 * Copyright (c) 2026 EIDO AUTOMATION S.L.
 * All rights reserved.
 *
 * Purpose: Provide response validator for EIDO Select.
 * Responsibility: Own domain rules and immutable contracts independently of Android adapters.
 */

package com.eido.select.domain

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/** Model output selects evidence positions within each explicitly identified contact. */
@Serializable private data class EvidenceSelection(val contacts: List<PersonEvidence>)

/** Indexes have meaning only within the accompanying contact identity. */
@Serializable private data class PersonEvidence(val id: String, val facts: List<Int>)

/**
 * Parses bounded model output and rejects plans or prose that violate the read-only result contract.
 */
object ResponseValidator {
    /** Resolves per-person fact indexes; no generated prose is accepted as verified evidence. */
    fun groundedAnswer(text: String, contacts: List<Contact>): String {
        val selected = json.decodeFromString<EvidenceSelection>(clean(text))
        require(selected.contacts.map { it.id } == contacts.map { it.id }) { "Result order or identity changed" }
        return selected.contacts.zip(contacts).joinToString("\n") { (selection, contact) ->
            require(selection.facts.size <= IntelligenceLimits.EXPLANATION_FACTS)
            require(selection.facts.distinct() == selection.facts)
            require(selection.facts.all { it in contact.facts.indices }) { "Unknown person-owned fact" }
            val identity = listOf(contact.name, contact.role, contact.company).filter(String::isNotBlank)
                .joinToString(" · ")
            val facts = selection.facts.map { contact.facts[it].value }.joinToString("; ")
            if (facts.isBlank()) identity else "$identity: $facts"
        }
    }
    private val json = Json { ignoreUnknownKeys = false }

    /**
     * Parses and validates the bounded generated tool schema before any tool execution.
     */
    fun parsePlan(text: String): ToolRequest = json.decodeFromString(clean(text))

    /**
     * Removes only supported generated-output wrappers before structural validation.
     */
    fun clean(text: String): String {
        require(text.length <= IntelligenceLimits.OUTPUT_CHARS)
        return text.trim().removePrefix("```json").removePrefix("```").removeSuffix("```").trim()
    }
}
