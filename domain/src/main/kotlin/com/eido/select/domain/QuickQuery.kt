/*
 * Copyright (c) 2026 EIDO AUTOMATION S.L.
 * All rights reserved.
 *
 * Purpose: Provide quick query for EIDO Select.
 * Responsibility: Own domain rules and immutable contracts independently of Android adapters.
 */

package com.eido.select.domain

/** Fast path only when every meaningful word is explained by an authorized recorded fact. */
object QuickQuery {
    /** Exact read-only commands are independent of prior search context. */
    fun command(query: String): ToolRequest? = when (normalize(query)) {
        "show my professional card",
        "show my card",
        "muestrame mi tarjeta profesional",
        "muestrame mi tarjeta",
        "mostrar mi tarjeta" -> ToolRequest(
            "getMyProfessionalCard"
        )

        "who should i follow up with",
        "show my follow ups",
        "show follow ups",
        "muestrame mis seguimientos",
        "a quien debo hacer seguimiento" -> ToolRequest(
            "getFollowUpContacts"
        )

        else -> null
    }

    private val scaffolding = normalize(
        (
            "a an the i my who has have knows need find want help improve improving review " +
                "reviewing with for and in of un una el la los las mi yo quien tiene conoce " +
                "necesito busco busca buscar quiero ayuda mejorar revisar con para y en de del " +
                "que hable hablen speaks speak specialist especialista programmer programador " +
                "developer desarrollador consultant consultor suppliers supplier proveedor " +
                "proveedores"
            )
    ).split(' ').toSet() + setOf(
        "alguien", "persona", "personas", "someone", "somebody", "person", "people",
        "programar", "programe", "programen", "programa", "program", "programs", "to", "can"
    )

    /**
     * Accepts only conservative literal queries; ambiguous or unsupported clauses require
     * interpretation.
     */
    fun parse(query: String, contacts: List<Contact>): ToolRequest? {
        var remainder = " ${canonical(query)} "
        if (remainder.trim().split(' ').any { it in complexOperators }) return null
        val requirements = mutableListOf<ToolRequirement>()
        val candidates = recognizedTerms(contacts)
        candidates.forEach { fact ->
            val phrase = " ${canonical(fact.value)} "
            if (phrase.trim().isNotEmpty() && remainder.contains(phrase)) {
                requirements += ToolRequirement(fact.field, fact.value)
                remainder = remainder.replace(phrase, " ")
            }
        }
        if (requirements.none { it.field in setOf(Field.SKILL, Field.SERVICE) }) return null
        if (remainder.trim().split(' ').filter(String::isNotBlank).any { it !in scaffolding }) return null
        return ToolRequest("findBestContact", ToolArguments(required = requirements))
    }

    /** Subphrases use exactly the engine's recorded-word matching, never inferred capabilities. */
    private fun recognizedTerms(contacts: List<Contact>): List<ToolRequirement> = contacts.flatMap { it.facts }
        .filter { it.field in setOf(Field.SKILL, Field.SERVICE, Field.LANGUAGE) }
        .flatMap { fact ->
            val phrase = canonical(fact.value)
            val words = if (fact.field == Field.LANGUAGE) {
                emptyList()
            } else {
                phrase.split(' ')
                    .filter { it.length >= MIN_TERM_LENGTH && it !in scaffolding }
            }
            (listOf(phrase) + words).map { ToolRequirement(fact.field, it) }
        }.distinct().groupBy { it.value }.values
        .filter { terms -> terms.map { it.field }.distinct().size == 1 }
        .map { it.first() }.sortedByDescending { it.value.length }

    private const val MIN_TERM_LENGTH = 3
    private val complexOperators = setOf("no", "not", "sin", "without", "or", "o", "ni", "except", "excepto", "salvo")

    /**
     * Applies the shared professional vocabulary normalization policy.
     */
    private fun canonical(value: String): String = canonicalProfessionalText(
        value,
        NetworkingIntelligenceEngine.DEFAULT_SYNONYMS
    )
}

/**
 * One professional-language synonym rule used by deterministic query normalization.
 */
private data class ProfessionalReplacement(val source: String, val target: String, val pattern: Regex)

/**
 * Orders synonym replacements from longer phrases to shorter ones to avoid partial shadowing.
 */
private fun replacements(
    synonyms: Map<
        String,
        String
        >
) = synonyms.entries.sortedByDescending { it.key.length }.map { (
    from,
    to
) ->
    val source = normalize(from)
    ProfessionalReplacement(source, normalize(to), Regex("(?<![a-z0-9])${Regex.escape(source)}(?![a-z0-9])"))
}
private val defaultProfessionalReplacements by lazy { replacements(NetworkingIntelligenceEngine.DEFAULT_SYNONYMS) }

/**
 * Applies deterministic phrase normalization without model inference.
 */

fun canonicalProfessionalText(value: String, synonyms: Map<String, String>): String {
    var result = normalize(value)
    val prepared = if (synonyms ==
        NetworkingIntelligenceEngine.DEFAULT_SYNONYMS
    ) {
        defaultProfessionalReplacements
    } else {
        replacements(synonyms)
    }
    prepared.forEach { replacement ->
        if (result.contains(replacement.source)) result = result.replace(replacement.pattern, replacement.target)
    }
    return result
}
