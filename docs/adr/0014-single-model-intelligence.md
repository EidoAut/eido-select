# ADR 0014: Integrated single-model intelligence

Status: accepted for implementation by the Phase VI owner request; supersedes embedding/model-selection portions of ADR 0004 and ADR 0011.

## Context

The installed Qwen3 0.6B INT8 revision already provides structured interpretation. Dedicated embeddings add storage, native ownership, model installation and ranking complexity without authority to establish mandatory evidence. The owner requires one integrated model and conventional search without inference.

## Decision

Retain the pinned Qwen artifact and LiteRT-LM runtime. CPU is the only supported production backend until measured evidence justifies acceleration. Keep the provider boundary for lifecycle tests, but remove model purpose/tier selection, embedding runtime, vector persistence and similarity-ranking inputs. The existing normalized FTS and curated multilingual deterministic matcher remain responsible for retrieval and evidence. No fuzzy matching is introduced without a measured need.

Room schema 4 drops only `contact_embeddings`; versions 1 and 2 upgrade through their existing migrations before 3→4. User contacts, facts, profile payloads, interactions and preferences are untouched. Obsolete generated weights/caches are deleted only through a fixed allowlist in private app storage, never through broad file-name matching over user documents. Cleanup is idempotent and reports failure; it cannot trigger a download.

The normal UI exposes enabled/consent, availability, download/remove, progress, cancel and retry. Diagnostic measurements remain secondary. Consent revocation cancels the current operation, awaits native completion and releases the engine; it does not fabricate completion or promise a hard native timeout. Conventional search and external assistant consent remain independent.

## Alternatives and consequences

Retaining dormant multi-model abstractions would preserve unnecessary test and security surface and violate the owner request. Replacing local inference with remote services is excluded. Removing the provider test boundary would make lifecycle failure testing harder. Native stalls remain a runtime risk: cancellation requests are bounded in orchestration but cannot safely force-close an active native call. Physical evidence and explicit release limitations are required.

## Verification

Current-stage evidence lives in `docs/engineering/phase6`. Required checks include all historical migration paths, single-model catalog/integrity, denied and revoked consent, deterministic search without inference, malformed structured output, concurrent/cancelled native work and real CPU measurements. No result is asserted by this ADR.
