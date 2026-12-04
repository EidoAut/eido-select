> Historical snapshot before Phase VI. Not current product or release evidence.

# Local intelligence

Phase II adds an optional LiteRT-LM provider to the existing two-module application. No cloud inference endpoint, account, API key or telemetry is used. Models live in private application storage, outside the APK. Conventional search remains available from the Search destination whenever local AI is unavailable.

Domain/application contracts, validated tools, conversation state and ranking live in `domain`. Android owns the native runtime, HTTP model downloads, Room vector persistence and Compose presentation. LiteRT-LM 0.20.0 requires Kotlin 2.4 metadata; Kotlin was upgraded to pinned 2.4.21. Hilt remains 2.60.1.

The runtime owner is a single background executor. Every turn has a fresh bounded native conversation; structured previous criteria and ordered candidate IDs carry context across turns. No model executes Kotlin callbacks, SQL or system commands. A compiled runtime is not proof of useful model quality. See MODEL_EVALUATION.md and INTELLIGENCE_BENCHMARKS.md for evidence.

0.3.0: ordinary activation lives in Settings > Local intelligence; model/backend/index/benchmark controls remain in Advanced. Fully consumed recorded skill/service/language queries skip generation. Other queries retain ADR 0005 interpretation, deterministic retrieval and optional compact writing. Result cards arrive before prose. Explanations failing conservative vocabulary/reference validation are withheld, not presented as verified text. Incremental indexing follows changes to authorized contacts; revocation clears vectors. See validation/refinement/PERFORMANCE.md for physical measurements.

Exact owner-card and follow-up commands bypass inference even after a previous search. Explicit speech requirements are added back if the interpreter omits them. Unvalidated streaming prose is withheld; engine cards remain visible first. Complex interpretation and free-form writing remain experimental and must be judged against the recorded corpus outcomes.
