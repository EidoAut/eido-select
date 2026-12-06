/*
 * Copyright (c) 2026 EIDO AUTOMATION S.L.
 * All rights reserved.
 *
 * Purpose: Provide networking intelligence engine for EIDO Select.
 * Responsibility: Own domain rules and immutable contracts independently of Android adapters.
 */

package com.eido.select.domain

import java.text.Normalizer
import java.util.Locale

private val diacritics = Regex("\\p{M}+")
private val nonWords = Regex("[^\\p{L}\\p{N}]+")

/**
 * Produces the deterministic accent/case-normalized search representation.
 */
fun normalize(value: String): String = Normalizer.normalize(value, Normalizer.Form.NFD)
    .replace(diacritics, "").lowercase(Locale.ROOT).replace(nonWords, " ").trim()

/** Local, deterministic ranking. Scores measure weighted evidence, never commercial success. */
class NetworkingIntelligenceEngine(
    private val weights: Map<Field, Double> = DEFAULT_WEIGHTS,
    private val synonyms: Map<String, String> = DEFAULT_SYNONYMS
) {
    init {
        require(weights.values.all { it.isFinite() && it >= 0 } && weights.values.sum() > 0)
    }

    /**
     * Applies the configured professional synonym mapping to normalized text.
     */
    private fun canonical(value: String): String = canonicalProfessionalText(value, synonyms)

    /**
     * Tests the requested professional value against the supported canonical vocabulary.
     */
    private fun matches(a: String, b: String): Boolean {
        val left = canonical(a)
        val right = canonical(b)
        return left == right || (right.length >= 3 && " $left ".contains(" $right "))
    }

    /** Uses the same matcher as retrieval; missing evidence never proves inability. */
    fun evidence(contact: Contact, request: SearchRequest): List<CriterionEvidence> {
        val criteria = request.required.map { it to true } + request.preferred.map { it to false }
        return criteria.distinct().map { (requirement, mandatory) ->
            val facts = contact.facts.filter { it.field == requirement.field }
            val matching = facts.filter {
                matches(it.value, requirement.value) &&
                    (!requirement.verifiedOnly || it.provenance == Provenance.VERIFIED)
            }
            val status = when {
                matching.any { it.provenance == Provenance.VERIFIED } -> EvidenceStatus.VERIFIED
                matching.isNotEmpty() -> EvidenceStatus.SELF_REPORTED
                facts.isEmpty() -> EvidenceStatus.UNKNOWN
                else -> EvidenceStatus.UNSUPPORTED_CRITERION
            }
            CriterionEvidence(requirement, mandatory, status, matching.ifEmpty { facts })
        }
    }

    /**
     * Evaluates the selected contacts against the same criteria without substituting generated
     * judgments.
     */
    fun compare(contacts: List<Contact>, request: SearchRequest): List<Recommendation> {
        require(contacts.size in 2..IntelligenceLimits.CANDIDATES)
        return if (request.query.isBlank() && request.required.isEmpty() &&
            request.preferred.isEmpty()
        ) {
            contacts.filterNot {
                it.archived
            }.map { c ->
                Recommendation(
                    c,
                    0.0,
                    c.facts.map {
                        Evidence(it.field.name, "", it.value, it.provenance)
                    },
                    emptyList(),
                    emptyList()
                )
            }
        } else {
            search(contacts, request)
        }
    }

    /**
     * Ranks bounded candidates while enforcing mandatory evidence and reporting unknown fields
     * explicitly.
     */
    fun search(contacts: List<Contact>, request: SearchRequest): List<Recommendation> {
        require(request.query.length <= Limits.QUERY && request.maxResults in 1..Limits.RESULTS)
        require((request.required + request.preferred).size <= Limits.FACTS)
        val query = canonical(request.query)
        val tokens = query.split(' ').filter { it.length > 2 && it !in STOP_WORDS }.distinct()
        return contacts.asSequence().filterNot { it.archived }.mapNotNull { contact ->
            val matched = mutableListOf<Evidence>()
            val unmet = mutableListOf<String>()
            val unknown = mutableListOf<String>()

            /**
             * Builds one contact assessment from recorded evidence and the requested criteria.
             */
            fun evaluate(r: Requirement): Boolean {
                val row = evidence(contact, SearchRequest(required = listOf(r))).single()
                val hit = row.facts.firstOrNull { !r.verifiedOnly || it.provenance == Provenance.VERIFIED }
                when {
                    row.supported &&
                        hit != null -> matched.add(
                        Evidence(
                            r.field.name,
                            r.value,
                            hit.value,
                            hit.provenance
                        )
                    )

                    row.status == EvidenceStatus.UNKNOWN -> unknown.add("${r.field.name}: ${r.value}")

                    else -> unmet.add("${r.field.name}: ${r.value}")
                }
                return row.supported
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
            val matchedTokens = tokens.count { token ->
                matches(identity, token) ||
                    contact.facts.any { matches(it.value, token) }
            }
            // Only recorded lexical evidence can support a query, never model similarity.
            if (tokens.isNotEmpty() && matchedTokens == 0) return@mapNotNull null
            if (identityHit) matched.add(Evidence("TEXT", request.query, contact.name, Provenance.DECLARED))
            if (matched.isEmpty()) return@mapNotNull null
            val applicable = (request.required + request.preferred).map { it.field }.toSet() +
                contact.facts.filter { f -> tokens.any { matches(f.value, it) } }.map { it.field }
            val denominator = applicable.sumOf { weights[it] ?: 5.0 }.coerceAtLeast(1.0)
            val fields = matched.mapNotNull { runCatching { Field.valueOf(it.field) }.getOrNull() }.toSet()
            val coverage = if (tokens.isEmpty()) 1.0 else matchedTokens.toDouble() / tokens.size
            val score = (fields.sumOf { weights[it] ?: 5.0 } / denominator * 100 * coverage).coerceIn(0.0, 100.0)
            val lexical = if (identityHit && fields.isEmpty()) 10.0 else score
            Recommendation(contact, lexical, matched.distinct(), unmet, unknown, request)
        }.sortedWith(
            compareByDescending<Recommendation> {
                it.score
            }.thenBy { normalize(it.contact.name) }.thenBy { it.contact.id }
        )
            .take(request.maxResults).toList()
    }

    /**
     * Shared constants and construction rules for NetworkingIntelligenceEngine; no per-instance
     * mutable user state.
     */
    companion object {
        val DEFAULT_WEIGHTS = mapOf(
            Field.SKILL to 30.0, Field.SERVICE to 20.0, Field.INDUSTRY to 15.0,
            Field.COUNTRY to 10.0, Field.MARKET to 10.0, Field.CITY to 10.0, Field.INTEREST to 10.0,
            Field.LANGUAGE to 5.0, Field.AVAILABILITY to 5.0
        )
        val DEFAULT_SYNONYMS = mapOf(
            "cadena de suministro" to "supply chain",
            "planificación financiera" to "financial planning", "asesoramiento estratégico" to "strategy",
            "contratar personal" to "recruitment", "recruiting staff" to "recruitment",
            "estrategia de marca" to "brand strategy", "marca" to "brand",
            "componentes industriales" to "industrial components",
            "industrial component" to "industrial components",
            "contratos comerciales" to "commercial contracts",
            "programador de autómatas" to "plc programmer",
            "programación de autómatas" to "plc programming", "autómatas" to "plc",
            "modernizar" to "modernization", "modernize" to "modernization",
            "puesta en marcha" to "commissioning", "mantenimiento" to "maintenance",
            "inglés" to "english", "español" to "spanish",
            "ingeniero" to "engineer", "programación" to "programming",
            "automatización" to "automation",
            "industrial automation" to "automation",
            "automatisierung" to "automation",
            "alemania" to "germany",
            "deutschland" to "germany",
            "alemán" to "german",
            "deutsch" to "german",
            "robótica" to "robotics",
            "retrofit" to
                "modernization",
            "componentes" to
                "components",
            "disponible" to
                "available",
            "internacional" to
                "international",
            "programador" to
                "programmer"
        )
        private val STOP_WORDS =
            setOf(
                "the",
                "and",
                "for",
                "who",
                "with",
                "find",
                "busca",
                "buscar",
                "para",
                "que",
                "con",
                "mis",
                "contactos",
                "profesional",
                "proyecto",
                "desarrollar",
                "podria",
                "quien",
                "necesito",
                "proyectos",
                "especialista",
                "trabaje"
            )
    }
}

/**
 * Deterministic duplicate matching and explicit merge rules that preserve user-owned contact
 * information.
 */
object Duplicates {

    /**
     * Finds duplicate identity candidates from the explicit contact fields without persisting a merge.
     */
    fun find(candidate: Contact, contacts: List<Contact>): List<Contact> = contacts.filter { existing ->
        existing.id == candidate.id ||
            (candidate.email.isNotBlank() && candidate.email.trim().equals(existing.email.trim(), true)) ||
            (
                (listOf(candidate.phone) + candidate.phones).any { a ->
                    (listOf(existing.phone) + existing.phones).any { b -> PhoneNumbers.matches(a, b) }
                }
                ) ||
            (
                normalize(candidate.name) == normalize(existing.name) && candidate.company.isNotBlank() &&
                    normalize(candidate.company) == normalize(existing.company)
                )
    }

    /** Existing private information and sharing choices always win. */
    fun merge(existing: Contact, incoming: Contact): Contact = existing.copy(
        role = existing.role.ifBlank { incoming.role }, company = existing.company.ifBlank { incoming.company },
        description = existing.description.ifBlank {
            incoming.description
        },
        email = existing.email.ifBlank { incoming.email },
        phone = existing.phone.ifBlank { incoming.phone },
        phones = (
            existing.phones + incoming.phones +
                incoming.phone.takeIf {
                    it.isNotBlank() && it != existing.phone
                }.orEmpty()
            ).filter(String::isNotBlank).distinct(),
        emails = (
            existing.emails + incoming.emails +
                incoming.email.takeIf {
                    it.isNotBlank() && it != existing.email
                }.orEmpty()
            ).filter(String::isNotBlank).distinct(),
        links = (existing.links + incoming.links).distinctBy { it.url },
        appearance = existing.appearance.copy(
            photo = existing.appearance.photo.ifBlank {
                incoming.appearance.photo
            },
            logo = existing.appearance.logo.ifBlank {
                incoming.appearance.logo
            },
            backdrop = existing.appearance.backdrop.ifBlank { incoming.appearance.backdrop }
        ),
        extraVcard = (existing.extraVcard + incoming.extraVcard).distinct(),
        website = existing.website.ifBlank { incoming.website },
        linkedIn = existing.linkedIn.ifBlank {
            incoming.linkedIn
        },
        facts = (existing.facts + incoming.facts).distinctBy {
            it.field to
                normalize(it.value)
        }
    ).validate()
}
