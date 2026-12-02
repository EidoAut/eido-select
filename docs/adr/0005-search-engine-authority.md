# ADR 0005: Search engine authority, interpretation and writing only

Status: accepted. Date: 2026-12-02.

## Context

The user requires generative AI to interpret intent and write understandable results, while the domain engine controls retrieval, mandatory filters, ranking and evidence. A physical regression showed a nuclear query receiving an unrelated Fanuc contact through semantic retrieval, followed by an unsupported generated capability claim.

## Decision

The interpreter emits a schema-validated request. Domain tools enforce consent, authorized projections, original-objective anchoring, mandatory filters and deterministic ordering. For local assistant searches, embedding similarity alone cannot admit a contact lacking a lexical match to the original objective; it may still contribute to ordering eligible contacts. The conventional engine API retains its explicit opt-in behavior through the local caller's requireQueryEvidence flag.

The writer receives only the bounded ordered result projection, the engine operation and an output language derived from UI locale. It does not receive the user's requested capability, cannot invoke tools and cannot change returned cards, scores or order. Empty results skip writing. Generated text remains subject to reference validation and consent/data rechecks.

Both stages currently reuse the installed Qwen3 model sequentially. This is separation of responsibilities, not a claim that two distinct model weights are installed. EmbeddingGemma remains a retrieval component. No new models or remote inference are introduced.

## Consequences

This intentionally sacrifices recall for paraphrases lacking known lexical overlap. Similarity is not proof of a capability. Lexical overlap is also not a universal factuality guarantee: structured required criteria, better intent extraction, broader regression coverage and factuality evaluation remain necessary. Free-form writing can still misstate supplied facts; valid reference IDs do not certify every assertion. Keep the experimental label.
