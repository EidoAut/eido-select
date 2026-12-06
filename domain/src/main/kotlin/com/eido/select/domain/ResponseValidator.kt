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

/**
 * Writer output accepted only after validating candidate references and textual grounding.
 */
@Serializable private data class GroundedAnswer(val references: List<String>, val summary: String)

/**
 * Parses bounded model output and rejects plans or prose that violate the read-only result contract.
 */
object ResponseValidator {
    /** Conservative vocabulary grounding, not a proof of arbitrary natural-language entailment. */
    fun groundedAnswer(text: String, contacts: List<Contact>): String {
        val answer = answer(text, contacts.map { it.id }.toSet())
        val evidence = contacts.flatMap { c ->
            listOf(c.id, c.name, c.role, c.company, c.email, c.phone, c.website, c.linkedIn) +
                c.facts.map { it.value }
        }
            .flatMap { normalize(it).split(' ') }.toSet()
        val connective = normalize(
            (
                "the a an and or with in at of for from this these their has have is are " +
                    "recorded profile profiles contact contacts skill skills service services " +
                    "language languages company role information shows listed named two three one el " +
                    "la los las un una unos unas y o con en de del para por este esta estos estas su " +
                    "sus tiene tienen es son registrado registrada registrados perfil perfiles " +
                    "contacto contactos habilidad habilidades competencia competencias servicio " +
                    "servicios idioma idiomas empresa cargo informacion muestra indica datos consta " +
                    "constan dos tres uno una habla hablan"
                )
        ).split(' ').toSet()
        val unsupported = normalize(answer).split(' ').filter { it.length > 2 && it !in evidence && it !in connective }
        require(unsupported.isEmpty()) { "Explanation contains unsupported terms" }
        require(
            normalize(answer).split(' ').none {
                it in setOf("not", "never", "without", "no", "nunca", "sin")
            }
        ) { "Explanation changes recorded evidence" }
        return answer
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

    /**
     * Decodes the bounded writer response and its explicit reference identifiers.
     */
    fun answer(text: String, allowed: Set<String>): String {
        val parsed = json.decodeFromString<GroundedAnswer>(clean(text))
        require(parsed.references.all { it in allowed }) { "Ungrounded reference" }
        require(parsed.references.isNotEmpty() == allowed.isNotEmpty()) { "Response contradicts retrieved results" }
        if (allowed.isNotEmpty()) {
            require(
                !Regex(
                    (
                        "no suitable contact|no matching contact|no contacts? found|no hay " +
                            "contactos?|ningun contacto|no se encontraron contactos?"
                        )
                ).containsMatchIn(normalize(parsed.summary))
            ) {
                "Response denies retrieved results"
            }
        }
        require(parsed.summary.length <= IntelligenceLimits.OUTPUT_CHARS)
        val ids = Regex("[a-fA-F0-9]{8}(?:-[a-fA-F0-9]{4}){3}-[a-fA-F0-9]{12}").findAll(parsed.summary).map { it.value }
        require(ids.all { it in allowed })
        return parsed.summary
    }
}
