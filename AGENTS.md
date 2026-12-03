# EIDO Select engineering rules

Adopt EIDO-STD-001, 003, 006, 007, 008 and 009 from the private standards repository
at `f2b3c8b0d372b2f844d14db91ab7f5a802f8d577`. Read the applicable originals when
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
