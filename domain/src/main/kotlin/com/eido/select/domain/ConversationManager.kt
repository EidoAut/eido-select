/*
 * Copyright (c) 2026 EIDO AUTOMATION S.L.
 * All rights reserved.
 *
 * Purpose: Provide conversation manager for EIDO Select.
 * Responsibility: Own domain rules and immutable contracts independently of Android adapters.
 */

package com.eido.select.domain

/** Preserve explicit constraints for clear refinement/comparison turns independently of model omissions. */
object ConversationManager {
    private val refinements =
        listOf(
            "solo ",
            "solamente ",
            "only ",
            "descarta ",
            "exclude ",
            "compara ",
            "compare ",
            "ahora ",
            "now ",
            "por que ",
            "why "
        )

    /**
     * Detects supported follow-up phrasing relative to an existing conversation.
     */
    fun isRefinement(
        query: String,
        plan: ToolRequest
    ) = plan.tool == "compareContacts" || refinements.any { normalize(query).startsWith(it) }

    /**
     * Combines a validated follow-up request with retained conversation criteria and candidate
     * context.
     */
    fun refine(
        plan: ToolRequest,
        previous: ToolRequest?,
        query: String,
        candidateIds: List<String> = emptyList()
    ): ToolRequest {
        if (previous == null || !isRefinement(query, plan)) return plan
        val original = previous.arguments
        val current = plan.arguments
        val replaceable = setOf(Field.LANGUAGE, Field.COUNTRY, Field.CITY)
        val replaced = current.required.map { it.field }.filter { it in replaceable }.toSet()
        var result = plan.copy(
            arguments = current.copy(
                query = current.query.ifBlank { original.query },
                required = (original.required.filterNot { it.field in replaced } + current.required).distinct(),
                preferred = (original.preferred + current.preferred).distinct(),
                excludeIds = (original.excludeIds + current.excludeIds).distinct()
            )
        )
        val text = normalize(query)
        val compare = text.contains("compara") || text.contains("compare")
        val excludeFirst = text.contains("descarta al primero") || text.contains("exclude the first")
        if (compare && excludeFirst &&
            candidateIds.size >= 3
        ) {
            result =
                result.copy(
                    tool = "compareContacts",
                    arguments = result.arguments.copy(
                        contactIds = candidateIds.drop(1).take(2),
                        excludeIds = (
                            result.arguments.excludeIds +
                                candidateIds.first()
                            ).distinct()
                    )
                )
        }
        return result
    }

    /** Recheck unambiguous speech clauses against authorized vocabulary, without inferring nationality. */
    fun anchorExplicitLanguages(plan: ToolRequest, query: String, contacts: List<Contact>): ToolRequest {
        if (plan.tool !in
            setOf("searchContacts", "findBestContact", "findBusinessPartners", "compareContacts")
        ) {
            return plan
        }
        val text = canonicalProfessionalText(query, NetworkingIntelligenceEngine.DEFAULT_SYNONYMS)
        // Negation/disjunction needs the interpreter; never turn it into an unconditional AND filter.
        if (text.split(' ').any { it in setOf("not", "no", "sin", "without", "or", "o") }) return plan
        val explicit = contacts.flatMap {
            it.facts
        }.filter { it.field == Field.LANGUAGE }.distinctBy { normalize(it.value) }.filter { fact ->
            val language = canonicalProfessionalText(fact.value, NetworkingIntelligenceEngine.DEFAULT_SYNONYMS)
            text.contains(language) &&
                Regex(
                    "(?:^| )(?:speaks?|habla|hable|hablen|hablan|idioma|language) (?:en )?${Regex.escape(
                        language
                    )}(?: |$)"
                ).containsMatchIn(text)
        }.map { ToolRequirement(Field.LANGUAGE, it.value) }
        if (explicit.isEmpty()) return plan
        // Preserve every interpreted requirement; the guard can only add a missing explicit constraint.
        return plan.copy(arguments = plan.arguments.copy(required = (plan.arguments.required + explicit).distinct()))
    }

    /** Inferred capabilities and locations cannot become mandatory without an explicit objective clause. */
    fun anchorSkills(plan: ToolRequest, objective: String): ToolRequest {
        /**
         * Normalizes professional vocabulary using the shared deterministic synonym policy.
         */
        fun canonical(text: String) = canonicalProfessionalText(text, NetworkingIntelligenceEngine.DEFAULT_SYNONYMS)
        val text = " ${canonical(objective)} "
        val inferred = plan.arguments.required.filter {
            it.field in setOf(Field.SKILL, Field.SERVICE, Field.COUNTRY, Field.CITY) &&
                !text.contains(" ${canonical(it.value)} ") && !explicitProgramming(text, it)
        }
        return plan.copy(
            arguments = plan.arguments.copy(
                required = plan.arguments.required - inferred.toSet(),
                preferred = (
                    plan.arguments.preferred +
                        inferred
                    ).distinct()
            )
        )
    }

    /** A literal programming clause may use a verb where the recorded skill uses a noun. */
    private fun explicitProgramming(text: String, criterion: ToolRequirement): Boolean {
        if (criterion.field != Field.SKILL ||
            text.trim().split(' ').any { it in setOf("not", "no", "sin", "without", "or", "o") }
        ) {
            return false
        }
        val skill = canonicalProfessionalText(criterion.value, NetworkingIntelligenceEngine.DEFAULT_SYNONYMS)
        return programmingClause.findAll(text).any { match ->
            val target = match.groupValues[1]
            skill in setOf("$target programming", "programming $target", "$target programmer")
        }
    }

    private val programmingClause = Regex(
        "(?:^| )(?:programar|programe|programen|program|programs) ([a-z0-9]+)(?: |$)"
    )
}
