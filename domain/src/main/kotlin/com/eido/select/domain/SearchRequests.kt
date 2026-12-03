package com.eido.select.domain

/** Shared interpretation of the conventional filter form for retrieval and evidence presentation. */
object SearchRequests {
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
