/*
 * Copyright (c) 2026 EIDO AUTOMATION S.L.
 * All rights reserved.
 *
 * Purpose: Provide professional evidence for EIDO Select.
 * Responsibility: Own domain rules and immutable contracts independently of Android adapters.
 */

package com.eido.select.domain

/**
 * Distinguishes verified, declared, missing and unsupported criterion evidence for honest
 * presentation.
 */
enum class EvidenceStatus { VERIFIED, SELF_REPORTED, UNKNOWN, UNSUPPORTED_CRITERION }

/**
 * One requested criterion's observed evidence status and matching recorded facts.
 */
data class CriterionEvidence(
    val requirement: Requirement,
    val mandatory: Boolean,
    val status: EvidenceStatus,
    val facts: List<Fact>
) {
    val supported: Boolean get() = status == EvidenceStatus.VERIFIED || status == EvidenceStatus.SELF_REPORTED
}

/** Read-only analysis for the owner UI. This does not grant assistants access to these contacts. */
data class NetworkInsights(
    val activeContacts: Int,
    val companies: Int,
    val distributions: Map<Field, Map<String, Int>>,
    val missing: Map<Field, Int>,
    val dueFollowUps: Int,
    val futureFollowUps: Int
)

/**
 * Pure evidence and aggregate-network analysis using stored facts rather than model inference.
 */
object ProfessionalAnalysis {
    val matrixFields: List<Field> = listOf(
        Field.SKILL,
        Field.SERVICE,
        Field.CERTIFICATION,
        Field.INDUSTRY,
        Field.LANGUAGE,
        Field.COUNTRY,
        Field.AVAILABILITY
    )
    const val DISPLAY_GROUPS: Int = 20
    const val COMPARISON_MIN: Int = 2
    const val COMPARISON_MAX: Int = 5

    /**
     * Derives deterministic network summaries from the supplied records.
     */

    fun insights(contacts: List<Contact>, now: Long): NetworkInsights {
        val active = contacts.filterNot { it.archived }
        return NetworkInsights(
            active.size,
            active.map { normalize(it.company) }.filter(String::isNotBlank).distinct().size,
            matrixFields.associateWith { field -> distribution(active, field) },
            matrixFields.associateWith { field -> active.count { c -> c.facts.none { it.field == field } } },
            active.count { it.followUp?.let { date -> date <= now } == true },
            active.count { it.followUp?.let { date -> date > now } == true }
        )
    }

    /**
     * Counts the supplied professional categories without filling missing values with fabricated data.
     */

    private fun distribution(contacts: List<Contact>, field: Field): Map<String, Int> = contacts
        .flatMap { contact ->
            contact.facts.filter { it.field == field }.map { normalize(it.value) }.filter(String::isNotBlank).distinct()
        }.groupingBy { it }.eachCount().toList()
        .sortedWith(compareByDescending<Pair<String, Int>> { it.second }.thenBy { it.first }).toMap()
}
