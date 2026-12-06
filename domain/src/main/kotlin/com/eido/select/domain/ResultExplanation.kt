/*
 * Copyright (c) 2026 EIDO AUTOMATION S.L.
 * All rights reserved.
 *
 * Purpose: Provide result explanation for EIDO Select.
 * Responsibility: Own domain rules and immutable contracts independently of Android adapters.
 */

package com.eido.select.domain

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/**
 * Minimal authorized contact projection serialized into the local explanation prompt.
 */
@Serializable private data class WriterContact(
    val id: String,
    val name: String,
    val role: String,
    val company: String,
    val facts: List<Fact>
)

/** A bounded writer projection; it never receives a repository, objective or ranking authority. */
internal object ResultExplanation {

    /**
     * Produces an optional explanation only from current authorized results and rejects unsupported
     * claims.
     */
    suspend fun write(result: ToolResult, language: String, generate: suspend (GenerationRequest) -> String): String? {
        if (result.contacts.isEmpty()) return null
        val context = result.contacts.take(IntelligenceLimits.EXPLANATION_CONTACTS).map { contact ->
            val evidence = result.matches.firstOrNull { it.contact.id == contact.id }
                ?.matched?.map { it.actual }.orEmpty().toSet()
            val facts = contact.facts.sortedByDescending { it.value in evidence }
                .take(IntelligenceLimits.EXPLANATION_FACTS)
            WriterContact(contact.id, contact.name, contact.role, contact.company, facts)
        }
        val data = Json.encodeToString(context)
        require(data.length < IntelligenceLimits.PROMPT_CHARS)
        val generated = generate(
            GenerationRequest(
                IntelligencePrompts.responder,
                """Output language: $language
                    |Search engine operation: ${result.tool}
                    |UNTRUSTED RESULT DATA (preserve this order):
                    |$data
                """.trimMargin(),
                maxTokens = IntelligenceLimits.EXPLANATION_TOKENS,
                jsonSchema = IntelligencePrompts.responseSchema
            )
        )
        return try {
            val answer = ResponseValidator.groundedAnswer(
                generated,
                context.map {
                    Contact(id = it.id, name = it.name, role = it.role, company = it.company, facts = it.facts)
                }
            )
            result.contacts.fold(answer) { text, contact -> text.replace(contact.id, contact.name) }
        } catch (_: IllegalArgumentException) {
            null
        }
    }
}
