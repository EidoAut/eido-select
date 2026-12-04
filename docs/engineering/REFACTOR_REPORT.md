> Historical engineering assessment. Current Phase VI evidence is in [phase6](phase6/IMPLEMENTATION_REPORT.md); this document is not a current release claim.

# Engineering refactor report

Scope: `refactor/eido-engineering-compliance`, based on
`b3a78364f8ea57e42f8217b919b8bfcb77e2c1cf`. Standards revision:
`f2b3c8b0d372b2f844d14db91ab7f5a802f8d577`. Internal draft adoption only.
See STANDARDS_ADOPTION.md, COMPLIANCE_MATRIX.md and ADR 0011.

## Architecture before and after

| Area | Before | Refactored behavior |
|---|---|---|
| Domain intelligence | One compressed file mixed contracts, tools, prompts, validation, conversation and vector math | Separate cohesive files, unchanged package/public contracts; generation requests validate token, prompt and schema bounds. |
| Tool privacy | Initial projection plus final global consent check | Consent after suspended reads; returned records/profile must match fresh authorized projection; external calls capture mode. Changed evidence fails closed. |
| Editor operations | Repository chosen dynamically during queued work; busy lifetime outside mutex | Repository/generation captured at submission; stale queued work skipped, old-mode results cannot update the new screen; busy lifetime serialized. |
| Storage | Concrete repository/DAO exposed to callers; observed facts could come from a different snapshot | Editing contract and ContactStores seam; vector-cache interface; transactional observed snapshots; direct interaction lookup and manual capacity enforcement. |
| Native inference | Pool-based embedding lifecycle and unlimited callback channel | Dedicated embedding owner, verified model, cleanup on failed initialization; bounded callback queue/output; cancellation propagation and safe completion-before-close. |
| Dependency ownership | ViewModel constructs runtime/store/history and ad hoc cleanup scope | Hilt supplies collaborators; process-owned native cleanup survives ViewModel disposal; imported-image preparation extracted from presentation. |
| External files | Public mutable pending flow and reused shared filenames | Read-only pending state with compare-and-consume; unique bounded exports written on IO, explicit cache retention. |
| Failure state | Boolean only | Sanitized typed category with EN/ES messages; no raw prompt/contact/error text in UI diagnostics. |
| Presentation | Navigation, destination rendering and profile form/dossier coupled | Destination and dossier/editor files separated; smaller framed brand mark; bordered fact tables, selected-tab indicator, disclosure state and named crop sliders. |
| Governance | Build/lint CI, no formatter/Detekt gate or adoption matrix | Pinned hash-verified CLI tools, baseline-aware static gate, release compilation in CI, adapted agent/PR instructions, security/debt/decision records. |

No Room schema migration, format change, mandatory account, telemetry, external
inference, scoring change or model download was introduced. User-defined card
colors remain independent. Existing Android min/target/compile levels and runtime
dependencies remain pinned. Release artifacts remain unsigned; no production key.

## Finding disposition

- E01–E05, E07–E09: concrete boundary/race/resource corrections implemented with
  focused regression coverage. Native and device results must be assessed separately.
- E06: narrow repository/vector/DI seams introduced; no speculative module framework.
- E10: mechanical formatting and cohesive file extraction completed. Legacy wildcard
  imports, long methods and numeric literals remain visible static debt.
- E11: typed failures and cleanup ownership added; broader state-machine and draft
  persistence work remains in TECHNICAL_DEBT.md.
- E12/E17: framed branding and control/accessibility refinements; full assistive-tech
  validation remains a release prerequisite.
- E13/E14: project-specific tooling, governance and threat/retention review recorded.
  Complete dependency vulnerability/license clearance is not claimed.
- E15: baseline failure traced to an emulator System UI ANR dialog above the app.
  After dismissing that emulator dialog, the unchanged baseline passed all 32 tests.
  Obscured captures were rejected and regenerated; no test assertion was weakened.
- E16: actual results and external limitations are reported below. No measured
  coverage percentage, Gemini approval or commercial certification is inferred.

## Evidence interpretation

Baseline build succeeded; 64 existing JVM results were reused. Baseline lint had
0 errors/26 warnings. The initial raw formatter scan had 13,700 findings and the
default Detekt scan 1,198. The adopted Detekt configuration uses stricter method
length (40) and complexity (10) review thresholds and permits Compose function names;
its counts are not a controlled same-configuration comparison with the initial scan.

Before/after fixtures use the same API 37 emulator, density 160, 360x800/font 1.0
and 320x800/font 1.5, EN/ES synthetic data. Status-bar times may differ. Screenshot
fixtures demonstrate rendering, not real-model quality. Native tests use only
already installed models and isolated in-memory synthetic repositories on S110.

## Final executed evidence

- Offline `:domain:test :app:lintDebug :app:assembleDebug :app:assembleDebugAndroidTest :app:assembleRelease :app:bundleRelease`: passed. Functional build 13m41s; final unused-resource/helper/import cleanup rebuild 3m14s.
- JVM: 68 tests, zero failures/errors. Android: 35 tests, zero failures, including migration, CRUD, QR, privacy, navigation, crop and new boundary regressions.
- Physical S110 / Android 13: three real-model tests passed in 239.634 seconds. Qwen3 0.6B CPU generation/conversation/cancellation; GPU five-case professional acceptance 5/5; EmbeddingGemma CPU indexing/reuse/retrieval passed. No accepted generated explanation in those acceptance cases; deterministic results/fallback remain essential.
- AppFunctions: all seven functions dispatched through the API 37 OS registry; omitted defaults, private-field filtering and invalid-limit rejection passed. This is not Gemini approval.
- Visual matrix: 3 fixture tests at each of two configurations before and after; 74 synthetic images per side including crop/palette captures. Reviewed normal and large-font discovery, dossier, editor and evidence; no horizontal clipping in inspected captures. Full TalkBack testing is not claimed.
- ktlint: pass. Detekt: baseline-adjusted pass; raw 488 findings / 457 baseline identifiers remain visible. Light analysis only. Android lint: 0 errors, 27 warnings, including an unused legacy brand string; no lint baseline.
- Debug APK 0.6.0 installed by replacement on the phone; test package removed. Install preserved app data/models and did not change Internet/USB configuration. Artifact hashes: `evidence/artifacts.json`.

The 35 Android tests, visual matrix and native tests ran on the functional APK before a final nonfunctional cleanup (unused variable font, unused codec helper and redundant imports). Domain tests, lint and all APK/AAB builds were rerun after cleanup; the delivered APK is that final build. Native logic and visible UI are unchanged by cleanup.

## User-requested early finish

The user explicitly requested installation and upload even with pending tests. The full physical 54-query corpus was stopped at that request: **29 completed cases, 29 retrieval/tool passes; 25 not completed**. `physical-corpus-partial.json` is partial evidence, not a 54-case pass. The instrumentation stop is intentional. No more model or device tests were started. Final remote CI status is not yet verified.

Remaining checks include the rest of the corpus, generated-writing quality, measured critical-path coverage, full accessibility/device matrix, dependency vulnerability/license review and approved external-agent/Gemini validation. No automatic merge or production release was performed.
