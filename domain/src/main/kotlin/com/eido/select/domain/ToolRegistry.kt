package com.eido.select.domain

/** Shared read-only application boundary. Consent and field projection apply on every call. */
class ToolRegistry(
    private val repository: ContactRepository,
    private val consent: suspend () -> Boolean,
    private val semantic: (suspend (String, List<Contact>) -> Map<String, Double>)? = null
) {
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
    suspend fun authorized(): List<Contact> {
        check(consent()) { "Consent revoked" }
        val contacts = repository.contacts()
        check(consent()) { "Consent revoked" }
        return AssistantPolicy.contacts(true, contacts)
    }

    private suspend fun sharedProfile(): List<Contact> = listOfNotNull(
        repository.profile()?.shared()?.copy(appearance = CardAppearance(), extraVcard = emptyList())
            ?.takeIf { it.name.isNotBlank() }
    )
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
                val due = repository.contacts().filter {
                    !it.archived &&
                        it.followUp?.let { due -> due <= System.currentTimeMillis() } == true
                }.sortedBy { it.followUp }.map { it.id }
                ToolResult(request.tool, due.mapNotNull { id -> selected.find { it.id == id } }.take(args.maxResults))
            }

            else -> {
                if (request.tool == "compareContacts") require(args.contactIds.size in 2..5)
                val search = args.toSearchRequest().let { if (objective == null) it else it.copy(query = objective) }
                val semanticQuery = objective ?: args.query.ifBlank { args.preferred.joinToString(" ") { it.value } }
                val similarities = if (semanticQuery.isBlank()) {
                    emptyMap()
                } else {
                    semantic?.invoke(
                        semanticQuery,
                        selected
                    ).orEmpty()
                }
                val rankingContacts = if (objective == null) selected else selected.map { it.copy(description = "") }
                val ranked = NetworkingIntelligenceEngine().search(
                    rankingContacts,
                    search,
                    similarities,
                    requireQueryEvidence =
                        objective != null
                )
                ToolResult(request.tool, ranked.map { it.contact }, ranked)
            }
        }
        // A suspension (including native retrieval) may outlive per-field consent or a record edit.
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
fun ToolArguments.toSearchRequest() = SearchRequest(
    query,
    required.map {
        Requirement(it.field, it.value, it.verifiedOnly)
    },
    preferred.map { Requirement(it.field, it.value, it.verifiedOnly) },
    maxResults
)
