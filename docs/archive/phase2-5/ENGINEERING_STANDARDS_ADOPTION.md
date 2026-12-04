> Historical assessment, superseded by Phase VI. Relative references describe the original engineering folder; use Git history for that layout.

# Engineering standards adoption

Status: internal draft adoption for review; not certification. Date: 2026-12-03.

Reference: private repository `EidoAut/eido-engineering-standards`, exact revision
`f2b3c8b0d372b2f844d14db91ab7f5a802f8d577`. Read directly from that repository.
Applicable documents: EIDO-STD-001, 003, 006, 007, 008 and 009. Their full contents
are intentionally not redistributed. Project-specific decisions below adapt the
architecture, ADR, agent and PR templates and Kotlin tooling guidance.

Application baseline: `b3a78364f8ea57e42f8217b919b8bfcb77e2c1cf` on
`feature/phase-four-premium-ui`. Review branch: `refactor/eido-engineering-compliance`.
No merge or production release is authorized by this exercise.

## Scope and method

The audit inventories both modules, Kotlin sources and tests, resources, manifest,
Room schemas/migrations, build configuration, CI, existing ADRs, model catalog,
privacy/security documentation and historical visual/device evidence. Runtime
behavior is assessed separately from compilation. Existing evidence is not renamed
as a fresh test. The compliance matrix was recorded before application edits.

Domain remains Android-independent. Infrastructure belongs in data, integrations
and intelligence; Compose renders state and dispatches events. Two separate Room
stores preserve real/demo isolation. No schema or card-format break is intended.
AI interprets and writes; deterministic tools own retrieval, permissions and ranking.

## Review policy

Critical invariants are permission revocation, projection, import bounds and
transactionality, migration preservation, native ownership/cancellation and absence
of external inference. Changes to these need regression evidence. Method length
and complexity thresholds are review signals; arbitrary splitting is not a goal.
Static baselines must remain visible as debt, never presented as zero findings.
Coverage percentages require an actual measurement; test counts are not coverage.

No model download, phone network change, production key, cloud account, telemetry,
destructive migration or production fixture is introduced. Device tests that own
preferences/data run only on a disposable emulator. Physical inference tests must
use isolated synthetic storage and already installed verified models.

## Baseline (before application changes)

- JDK 21.0.8, Gradle 9.3.1, AGP 9.1.1, Kotlin 2.4.21; pinned existing dependencies.
- Offline domain test, debug lint, debug/test APK, release APK and release bundle
  command succeeded in 2m28s (148 tasks; 38 executed, 110 up-to-date).
- Existing JVM reports: 64 tests, no failures. Baseline task reused unchanged results.
- Android Lint: 0 errors, 26 warnings.
- ktlint 1.8.0, unconfigured full Kotlin source/build scan: 13,700 findings.
- Detekt 2.0.0-alpha.7 standalone light analysis: 1,198 findings. No type-resolution
  claim. This Kotlin-compatible CLI avoids changing the Android Gradle plugin.
- Fresh API 37 emulator suite: 32 tests, 1 failure in AppLockTest accessibility-window
  assertion. Isolated two-test retry also failed that assertion. This is a baseline
  failure requiring investigation, not a passing privacy test.
- Fresh synthetic before captures are collected at 360x800/font 1.0 and
  320x800/font 1.5, density 160. The same fixtures/configurations must be used after.

See COMPLIANCE_MATRIX.md for initial findings and REFACTOR_REPORT.md for final
evidence, exceptions and review limitations.
