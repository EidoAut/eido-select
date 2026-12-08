/*
 * Copyright (c) 2026 EIDO AUTOMATION S.L.
 * All rights reserved.
 *
 * Purpose: Provide tool registry for EIDO Select.
 * Responsibility: Own domain rules and immutable contracts independently of Android adapters.
 */

package com.eido.select.domain

/** Shared read-only application boundary. Consent and field projection apply on every call. */
class ToolRegistry(private val repository: ContactRepository, private val consent: suspend () -> Boolean) {
    /**
     * Shared constants and construction rules for ToolRegistry; no per-instance mutable user state.
     */
    companion object {
        val definitions = listOf(
            ToolDefinition("searchContacts", "Search professional criteria"),
            ToolDefinition("findBestContact", "Rank contacts for an objective"),
            ToolDefinition("getContactProfile", "Read one authorized profile"),
            ToolDefinition("compareContacts", "Compare two to five previous candidates"),
            ToolDefinition("findBusinessPartners", "Find complementary professional services"),
            ToolDefinition("getFollowUpContacts", "Read due follow-ups"),
            ToolDefinition("getMyProfessionalCard", "Read the shared personal card")
        )
    }

    /**
     * Rechecks consent around the suspended repository read and returns only approved field
     * projections.
     */
    suspend fun authorized(): List<Contact> {
        check(consent()) { "Consent revoked" }
        val contacts = repository.summaries()
        check(consent()) { "Consent revoked" }
        return AssistantPolicy.contacts(true, contacts)
    }

    /**
     * Reads only shared owner-card fields and strips image/extension payloads from assistant context.
     */

    private suspend fun sharedProfile(): List<Contact> = listOfNotNull(
        repository.profile()?.shared()?.copy(appearance = CardAppearance(), extraVcard = emptyList())
            ?.takeIf { it.name.isNotBlank() }
    )

    /**
     * Validates a read-only request, executes deterministic policy and rejects revoked or changed
     * evidence before return.
     */
    suspend fun execute(request: ToolRequest, objective: String? = null): ToolResult {
        validate(request)
        check(consent()) { "Consent revoked" }
        val args = request.arguments
        val visible = authorized()
        require(args.contactIds.all { id -> visible.any { it.id == id } }) { "Unknown or unauthorized identifier" }
        val selected = visible.filter {
            it.id !in args.excludeIds &&
                (args.contactIds.isEmpty() || it.id in args.contactIds)
        }
        val result = when (request.tool) {
            "getContactProfile" -> {
                require(args.contactIds.size == 1)
                ToolResult(request.tool, selected)
            }

            "getMyProfessionalCard" -> ToolResult(
                request.tool,
                listOfNotNull(
                    repository.profile()?.shared()?.copy(
                        appearance = CardAppearance(),
                        extraVcard = emptyList()
                    )?.takeIf {
                        it.name.isNotBlank()
                    }
                )
            )

            "getFollowUpContacts" -> {
                val due = repository.summaries().filter {
                    !it.archived &&
                        it.followUp?.let { due -> due <= System.currentTimeMillis() } == true
                }.sortedBy { it.followUp }.map { it.id }
                ToolResult(request.tool, due.mapNotNull { id -> selected.find { it.id == id } }.take(args.maxResults))
            }

            else -> {
                if (request.tool == "compareContacts") require(args.contactIds.size in 2..5)
                val search = args.toSearchRequest().let { if (objective == null) it else it.copy(query = objective) }
                val rankingContacts = if (objective == null) selected else selected.map { it.copy(description = "") }
                val ranked = NetworkingIntelligenceEngine().search(
                    rankingContacts,
                    search
                )
                ToolResult(request.tool, ranked.map { it.contact }, ranked)
            }
        }
        // A suspended repository read may outlive per-field consent or a record edit.
        // Reject stale evidence rather than silently returning a partly outdated recommendation.
        if (request.tool == "getMyProfessionalCard") {
            check(result.contacts == sharedProfile()) { "Shared profile changed" }
        } else {
            val fresh = authorized().associateBy { it.id }
            val original = visible.associateBy { it.id }
            check(result.contacts.all { fresh[it.id] != null && fresh[it.id] == original[it.id] }) {
                "Authorized projection changed"
            }
        }
        check(consent()) { "Consent revoked" }
        return result
    }

    /**
     * Rejects unsupported tools, malformed identifiers and requests exceeding bounded argument limits.
     */
    fun validate(request: ToolRequest) {
        require(definitions.any { it.name == request.tool }) { "Unknown tool" }
        val a = request.arguments
        require(a.query.length <= Limits.QUERY && a.maxResults in 1..Limits.RESULTS)
        require(a.contactIds.size <= IntelligenceLimits.CANDIDATES && a.contactIds.distinct().size == a.contactIds.size)
        require(a.excludeIds.size <= Limits.RESULTS)
        require((a.required + a.preferred).size <= 30)
        require(
            (a.required + a.preferred).all {
                it.value.isNotBlank() && it.value.length <= IntelligenceLimits.REQUIREMENT_CHARS &&
                    '\u0000' !in it.value
            }
        )
        require((a.contactIds + a.excludeIds).all { runCatching { java.util.UUID.fromString(it) }.isSuccess })
    }
}

/**
 * Maps validated tool criteria to deterministic search requirements without changing their mandatory
 * status.
 */
fun ToolArguments.toSearchRequest() = SearchRequest(
    query,
    required.map {
        Requirement(it.field, it.value, it.verifiedOnly)
    },
    preferred.map { Requirement(it.field, it.value, it.verifiedOnly) },
    maxResults
)
