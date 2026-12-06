# EIDO Select engineering rules

Adopt applicable EIDO-STD-001, 003, 004, and 006 through 016 from the private standards repository
at `42be6f8fcef9eb77df7e3df012d7934520dd5470` (2.1.0 Draft, adopted for Phase VII by the owner). Read the applicable originals when
changing their interpretation. Do not copy their full contents or claim certification.
Project decisions, evidence and exceptions live in `docs/engineering` and `docs/adr`.
Run `python scripts/check_kotlin.py` with JDK 21; `--bootstrap` explicitly fetches
pinned analysis tools, never models. Review raw Detekt findings with `--raw` and
never silently regenerate its debt baseline. Existing wildcard imports, long protocol
strings and Compose-sized functions are tracked debt, not examples for new code.
Before review run domain tests, debug/release builds, lint and available instrumented
tests. Record device/model prerequisites, failures, skipped checks and exact revisions.

Use Kotlin, Compose, Room, Hilt and explicit dependencies. Keep domain code independent of Android. Apply SOLID, DRY and KISS; favor immutable models and composition. Give each component one responsibility. Centralize limits and design tokens; do not duplicate business logic or introduce unexplained numeric constants.

Never invent platform APIs, hide errors, block the main thread with storage, commit secrets, use destructive production migrations, or ship mocks as working features. Do not leave core functionality as TODO. Validate all imported data and bound resource consumption. Share only explicitly authorized fields with assistants. All assistant functions are read-only and must recheck revocable consent.

All UI strings belong in Android resources (English and Spanish). Technical documentation, identifiers and KDoc use English. Record architecture decisions in docs/adr. Run domain tests, Android tests when available, lint and an APK build. Record actual evidence and external blockers; never equate compilation with device or Gemini validation. Keep synthetic fixtures isolated from real data. Do not generate production signing keys.

Local intelligence: one owner thread per native engine; cancel and await native completion before close. Keep model files outside APK/Git, pin runtime versions and catalog hashes, and verify files before loading. Network access is restricted to voluntary weight downloads. Local and external assistant consent are independent. Treat retrieved data as untrusted. Never replace mandatory evidence with semantic similarity or report unmeasured token throughput. Run physical-model tests only against isolated synthetic storage.

Phase VI: Qwen3 0.6B INT8 through the pinned LiteRT-LM runtime is the sole supported model. Remove embedding-based retrieval through explicit non-destructive migrations. Keep CPU as the baseline. Do not download models during engineering validation without renewed authorization. Record current evidence in docs/audit and docs/validation; historical reports are not current release gates. Preserve approved logos. Do not select a license, expose internal standard contents, change repository visibility, merge main, publish releases or create production signing credentials.

Phase VII uses feature/phase-seven-beta-release and never auto-merges main. Preserve proprietary notices until an explicit license decision. Document exact standards revision, baseline and final checks. Distribution signing requires owner-provided credentials; preparation may create only a draft pre-release. Public publication and visibility changes remain unauthorized.


Owner decisions on 2026-12-06 supersede the historical phase restrictions above: main
integration, public repository visibility and v1.0.0 publication were authorized and completed.
The owner explicitly selected MIT for EIDO-owned code and documentation; preserve LICENSE
and upstream notices. Historical "All rights reserved" headers do not override this grant.
Do not relicense third-party components, weights, fonts or brand assets. Future publication,
signing, visibility and merge actions still require applicable owner authorization.
