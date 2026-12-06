/*
 * Copyright (c) 2026 EIDO AUTOMATION S.L.
 * All rights reserved.
 *
 * Purpose: Provide search requests for EIDO Select.
 * Responsibility: Own domain rules and immutable contracts independently of Android adapters.
 */

package com.eido.select.domain

/** Shared interpretation of the conventional filter form for retrieval and evidence presentation. */
object SearchRequests {
    /**
     * Builds bounded deterministic criteria from explicitly supplied search fields.
     */
    fun manual(query: String, skill: String, certification: String, language: String, country: String): SearchRequest {
        val required = listOf(
            Field.SKILL to skill,
            Field.CERTIFICATION to certification,
            Field.LANGUAGE to language,
            Field.COUNTRY to country
        ).filter { it.second.isNotBlank() }.map { (field, value) ->
            Requirement(field, value, verifiedOnly = field == Field.CERTIFICATION)
        }
        return SearchRequest(query, required, maxResults = Limits.RESULTS)
    }
}
