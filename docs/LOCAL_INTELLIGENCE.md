# Local intelligence

Phase II adds an optional LiteRT-LM provider to the existing two-module application. No cloud inference endpoint, account, API key or telemetry is used. Models live in private application storage, outside the APK. Conventional search remains available from Intelligence > Structured search.

Domain/application contracts, validated tools, conversation state and ranking live in `domain`. Android owns the native runtime, HTTP model downloads, Room vector persistence and Compose presentation. LiteRT-LM 0.20.0 requires Kotlin 2.4 metadata; Kotlin was upgraded to pinned 2.4.21. Hilt remains 2.60.1.

The runtime owner is a single background executor. Every turn has a fresh bounded native conversation; structured previous criteria and ordered candidate IDs carry context across turns. No model executes Kotlin callbacks, SQL or system commands. A compiled runtime is not proof of useful model quality. See MODEL_EVALUATION.md and INTELLIGENCE_BENCHMARKS.md for evidence.
