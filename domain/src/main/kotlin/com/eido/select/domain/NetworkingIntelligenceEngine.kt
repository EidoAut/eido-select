package com.eido.select.domain

import java.text.Normalizer
import java.util.Locale

fun normalize(value: String): String = Normalizer.normalize(value, Normalizer.Form.NFD)
    .replace(Regex("\\p{M}+"), "").lowercase(Locale.ROOT).replace(Regex("[^\\p{L}\\p{N}]+"), " ").trim()

/** Local, deterministic ranking. Scores measure weighted evidence, never commercial success. */
class NetworkingIntelligenceEngine(
    private val weights: Map<Field, Double> = DEFAULT_WEIGHTS,
    private val synonyms: Map<String, String> = DEFAULT_SYNONYMS,
) {
    init { require(weights.values.all { it.isFinite() && it >= 0 } && weights.values.sum() > 0) }
    private fun canonical(value: String): String {
        var result = normalize(value)
        synonyms.entries.sortedByDescending { it.key.length }.forEach { (from, to) ->
            result = result.replace(Regex("(?<![a-z0-9])${Regex.escape(normalize(from))}(?![a-z0-9])"), normalize(to))
        }
        return result
    }
    private fun matches(a: String, b: String): Boolean {
        val left = canonical(a); val right = canonical(b)
        return left == right || (right.length >= 3 && " $left ".contains(" $right "))
    }
    fun search(contacts: List<Contact>, request: SearchRequest, semantic: Map<String, Double> = emptyMap(), requireQueryEvidence: Boolean = false): List<Recommendation> {
        require(request.query.length <= Limits.QUERY && request.maxResults in 1..Limits.RESULTS)
        require((request.required + request.preferred).size <= Limits.FACTS)
        val query = canonical(request.query)
        val tokens = query.split(' ').filter { it.length > 2 && it !in STOP_WORDS }.distinct()
        return contacts.asSequence().filterNot { it.archived }.mapNotNull { contact ->
            val matched = mutableListOf<Evidence>(); val unmet = mutableListOf<String>(); val unknown = mutableListOf<String>()
            fun evaluate(r: Requirement): Boolean {
                val facts = contact.facts.filter { it.field == r.field }
                val hit = facts.firstOrNull { matches(it.value, r.value) && (!r.verifiedOnly || it.provenance == Provenance.VERIFIED) }
                when {
                    hit != null -> matched.add(Evidence(r.field.name, r.value, hit.value, hit.provenance))
                    facts.isEmpty() -> unknown.add("${r.field.name}: ${r.value}")
                    else -> unmet.add("${r.field.name}: ${r.value}")
                }
                return hit != null
            }
            // Unknown mandatory evidence is ineligible, not a claim of incompatibility.
            val eligible = request.required.map(::evaluate).all { it }
            if (!eligible) return@mapNotNull null
            request.preferred.forEach(::evaluate)
            contact.facts.forEach { fact ->
                val value = canonical(fact.value)
                if (tokens.any { matches(value, it) } || (value.isNotEmpty() && query.contains(value))) {
                    matched.add(Evidence(fact.field.name, request.query, fact.value, fact.provenance))
                }
            }
            val identity = canonical("${contact.name} ${contact.role} ${contact.company} ${contact.description}")
            val identityHit = tokens.any { matches(identity, it) }
            val matchedTokens = tokens.count { token -> matches(identity, token) || contact.facts.any { matches(it.value, token) } }
            val similarity = semantic[contact.id]?.takeIf { it.isFinite() && it >= SEMANTIC_THRESHOLD }
            // Similarity may rank local-assistant results, but cannot establish a professional capability.
            if (tokens.isNotEmpty() && matchedTokens == 0 && (requireQueryEvidence || similarity == null)) return@mapNotNull null
            if (similarity != null) matched.add(Evidence("SEMANTIC", request.query, contact.role, Provenance.DECLARED))
            if (identityHit) matched.add(Evidence("TEXT", request.query, contact.name, Provenance.DECLARED))
            if (matched.isEmpty()) return@mapNotNull null
            val applicable = (request.required + request.preferred).map { it.field }.toSet() +
                contact.facts.filter { f -> tokens.any { matches(f.value, it) } }.map { it.field }
            val denominator = applicable.sumOf { weights[it] ?: 5.0 }.coerceAtLeast(1.0)
            val fields = matched.mapNotNull { runCatching { Field.valueOf(it.field) }.getOrNull() }.toSet()
            val coverage = if (tokens.isEmpty()) 1.0 else matchedTokens.toDouble() / tokens.size
            val score = (fields.sumOf { weights[it] ?: 5.0 } / denominator * 100 * coverage).coerceIn(0.0, 100.0)
            val lexical = if (identityHit && fields.isEmpty()) 10.0 else score
            val combined = if (similarity == null) lexical else lexical * (1 - SEMANTIC_WEIGHT) + similarity * 100 * SEMANTIC_WEIGHT
            Recommendation(contact, combined, matched.distinct(), unmet, unknown)
        }.sortedWith(compareByDescending<Recommendation> { it.score }.thenBy { normalize(it.contact.name) }.thenBy { it.contact.id })
            .take(request.maxResults).toList()
    }
    companion object {
        // Conservative initial retrieval threshold; not a calibrated probability. See model evaluation.
        const val SEMANTIC_THRESHOLD = 0.65
        const val SEMANTIC_WEIGHT = 0.25
        val DEFAULT_WEIGHTS = mapOf(Field.SKILL to 30.0, Field.SERVICE to 20.0, Field.INDUSTRY to 15.0, Field.COUNTRY to 10.0, Field.MARKET to 10.0, Field.CITY to 10.0, Field.INTEREST to 10.0, Field.LANGUAGE to 5.0, Field.AVAILABILITY to 5.0)
        val DEFAULT_SYNONYMS = mapOf("automatización" to "automation", "industrial automation" to "automation", "automatisierung" to "automation", "alemania" to "germany", "deutschland" to "germany", "alemán" to "german", "deutsch" to "german", "robótica" to "robotics", "retrofit" to "modernization", "componentes" to "components", "disponible" to "available", "internacional" to "international", "programador" to "programmer")
        private val STOP_WORDS = setOf("the", "and", "for", "who", "with", "find", "busca", "buscar", "para", "que", "con", "mis", "contactos", "profesional", "proyecto", "desarrollar", "podria", "quien", "necesito", "proyectos", "especialista", "trabaje")
    }
}

object Duplicates {
    fun find(candidate: Contact, contacts: List<Contact>): List<Contact> = contacts.filter { existing ->
        existing.id == candidate.id ||
            (candidate.email.isNotBlank() && candidate.email.trim().equals(existing.email.trim(), true)) ||
            (candidate.phone.filter(Char::isDigit).length >= 7 && candidate.phone.filter(Char::isDigit) == existing.phone.filter(Char::isDigit)) ||
            (normalize(candidate.name) == normalize(existing.name) && candidate.company.isNotBlank() && normalize(candidate.company) == normalize(existing.company))
    }
    /** Existing private information and sharing choices always win. */
    fun merge(existing: Contact, incoming: Contact): Contact = existing.copy(
        role = existing.role.ifBlank { incoming.role }, company = existing.company.ifBlank { incoming.company },
        description = existing.description.ifBlank { incoming.description }, email = existing.email.ifBlank { incoming.email },
        phone = existing.phone.ifBlank { incoming.phone }, website = existing.website.ifBlank { incoming.website },
        linkedIn = existing.linkedIn.ifBlank { incoming.linkedIn }, facts = (existing.facts + incoming.facts).distinctBy { it.field to normalize(it.value) },
    ).validate()
}
