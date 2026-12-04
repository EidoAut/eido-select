> Historical snapshot before Phase VI. Not current product or release evidence.

# Architecture

Engineering refactor: see [ADR 0011](../../adr/0011-engineering-boundaries-and-revocation.md)
and the [before/after assessment](../../engineering/REFACTOR_REPORT.md). ContactStores and
ManagedContactRepository isolate editing from storage construction; EmbeddingStore
replaces DAO access from inference. Native embeddings have a dedicated owner thread,
and every tool return rechecks the authorized projection after suspended retrieval.

EIDO Select is a professional card and local contact directory. Two explicit modules keep the domain independent of Android: `domain` contains immutable models, codecs, authenticated backup encryption, libphonenumber normalization, search, privacy and AI orchestration; `app` owns Compose, Room, Hilt, device integrations and native inference.

`NetworkViewModel` dispatches bounded IO work to transactional repositories. JSON materialization runs on IO. `IntelligenceViewModel` owns the native provider, consent, cancellation and incremental vector maintenance. A single native executor serializes runtime work. Both local AI and external assistants use the same validated, read-only tools. Projection precedes retrieval; revocable consent is checked during inference and before returning results.

ADR 0005 separates interpretation, deterministic selection/ranking and optional wording. Completely recognized skill/service/language queries can bypass generation; any unconsumed requirement goes to the interpreter. Engine results are published before the writer finishes. Generated text must pass conservative reference/vocabulary checks or the UI retains factual result cards with an explicit fallback. This is not a general factuality proof.

Two physical databases isolate real and synthetic data. Preview never writes. Confirmed imports preflight an entire batch in a transaction; ambiguous merges fail without partial writes. Restore validates first and revokes both assistant consents. No destructive migration is configured.

Five top-level destinations retain their order, with Scan central. Settings, details, editor and advanced diagnostics are subordinate. Per-app language uses AppCompatDelegate. Optional BiometricPrompt/device-credential protection gates UI and incoming files; it does not encrypt Room. Image decoding, crop, metadata removal and compression run off the main thread. `CardRenderer` is the single composition source for preview and PNG.

Media is bounded inline data inside the private contact payload, never a persistent gallery URI. `CardAppearance` belongs to each contact, allowing future multiple owner cards without a new global styling model. Today the profile table intentionally stores one owner card. See ADR 0006 for the refinement decisions and tradeoffs.


Phase III adds shared professional presentation components and scoped saveable navigation state (ADR 0007). EidoContactCard and EidoIntelligenceResult are used by both discovery modes; EidoEvidence reads Recommendation rather than reconstructing ranking logic. Details collect distinct match updates through lifecycle-aware Flow, and do not display a prior recommendation when stored facts differ. Contact editing and interaction registration remain explicit separate dialogs. No persistence/domain/model changes accompany this UI iteration.
