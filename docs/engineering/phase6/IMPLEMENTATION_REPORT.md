# Phase VI implementation report

## Executive summary

EIDO Select 0.8.0 (10) is a private development candidate with a single optional local interpreter/writer, deterministic evidence-based search, schema-preserving removal of generated vectors, and authenticated streaming backup with explicit staged confirmation and atomic restore. Approved EIDO branding and existing professional/contact/card features are retained. The branch is `refactor/phase-six-engineering-hardening`; no main merge, public visibility change, release publication, production signing key or new project license is authorized or performed.

This report separates completed implementation from production approval. See [release readiness](RELEASE_READINESS.md) for outstanding independent reviews and device/coverage limitations. There is no claim of certification or complete EIDO standards compliance.

## Initial assessment and baseline

Baseline: `4c545b37afeab296807a2568020e36d04e48d994`, 0.7.0 (9). History, source, applicable standards and checks were reviewed before application edits. Baseline had three model entries, vector persistence/ranking paths and a materialized 2 MiB backup. Domain tests: 74 passing; recovered emulator regression: 39 passing; debug/release artifacts and lint built. Initial emulator Broken pipe / DeadObject failure is preserved. Raw Detekt: 483; lint: 35 warnings, zero errors. [ASSESSMENT.md](ASSESSMENT.md) records the original assessment rather than retroactively rewriting it as final evidence.

## Architectural changes

- Fixed Qwen3 0.6B INT8 descriptor and CPU backend. Local consent, availability, voluntary download, progress/cancel/retry/removal remain; obsolete model/backend/tier selection is removed. Installed-model autoload is preserved, subject to consent. No weights are bundled in APK/Git or downloaded during this phase.
- Native engine operations remain on one owner thread. Admission is fail-fast, release prevents new admission, cancellation is awaited before owner-thread close, and integrity is verified at the loading boundary. Engine reuse after disposal is rejected.
- The model interprets and optionally writes; read-only assistant tools recheck consent and project only permitted fields. The deterministic engine remains authoritative for mandatory evidence and ranking. Conventional search works without loading AI.
- Room schema 4 drops only generated contact embeddings. Explicit 1→2→3→4 upgrades preserve contacts, profile, facts, media, interactions, notes, FTS behavior and preferences. Cleanup targets only exact retired generated model/cache artifacts.
- EIDOSEC2 uses bounded authenticated records and explicit archive/count limits. AES-256-GCM/PBKDF2 are platform primitives. Decode authenticates into a private Room staging transaction. The user reviews the manifest and explicitly confirms replacement; consent is revoked before a single atomic target transaction. Legacy encrypted/plain archives retain their original bounds. Corruption/cancellation does not partially replace the target.
- BackupService owns IO and stage lifecycle; BackupViewModel owns transient state/password/job/confirmation; BackupWorkflow owns resource-backed dialogs/progress. Cleanup failure is distinguishable from restore failure. Passwords are not saved across recreation.

[Architecture diagrams](../../ARCHITECTURE.md), [ADR 0014/0015](../../adr), [single-model stage](SINGLE_MODEL.md) and [streaming stage](STREAMING_BACKUP.md) give the contracts and decisions.

## Removed and preserved functionality

Removed: Gemma/EmbeddingGemma catalog paths, vector index/store/similarity ranking, model/backend/tier selection and obsolete model URI import. No retired weights are carried in source history by this change.

Preserved: real/demo separation, consent independence, user card personalization/media/crop behavior, contacts/interactions/notes, conventional search, evidence matrix/comparison/editable criteria, AppFunctions permission boundary, app lock, EN/ES resources, automatic installed-model loading, background task status/cancellation and completion notification. Approved emerald logo is unchanged and used by the current launcher/header/splash path.

## Standards and maintainability

Reviewed applicable originals/handbooks at private standards revision `1e13f0da568d9f873fc43813a1bdbc8108f2c100` (2.0.0 Draft). The [control matrix](COMPLIANCE_MATRIX.md) maps actual requirement IDs to scoped evidence, exceptions and incomplete work; it does not reproduce the normative documents. Kotlin wildcard imports are eliminated; raw Detekt decreases 483→281 with the existing baseline unchanged. Large Compose/protocol functions and legacy contract documentation remain tracked debt.

## Security and supply chain

[Security review](../../SECURITY.md) covers URI/image/import limits, backup framing, model HTTPS/hash/size verification, consent revocation, generated-file cleanup, logs/notifications, biometric lock scope, Android storage encryption and signing. A transitive Guava advisory was corrected with a strict cached 33.7.2-android constraint. The resolved Maven inventory covers 146 artifacts including the local domain module; OSV returned no advisory for 145 external coordinates after the fix. License metadata is explicitly missing for javax.inject:1 and native subcomponent/legal coverage remains pending. Offline history scanning is bounded and does not claim exhaustive credential or privacy detection.

CI actions are SHA-pinned, tokens are read-only, checkout credentials are not persisted, and build/domain/lint/static/hygiene/advisory checks plus actual emulator instrumentation are configured. The first remote run exposed a retired SDK `tools` package in setup defaults; the workflow now requests platform-tools explicitly. See [test report](TEST_REPORT.md) for final remote status, including failures rather than inferred success.

## Measurements and validation

[Performance](PERFORMANCE.md) reports desktop deterministic engine sizes 50/100/1k/10k/50k, disk-backed emulator backup/restore through 10k, physical CPU first-text/load/cancel/release and sampled memory. Intermediate interpreter quality is 53/54, with an Android/Kotlin field-classification false negative retained. No unmeasured token throughput or final writer-accuracy claim is made.

[Test report](TEST_REPORT.md) records exact execution scopes, failures, skips and artifact revisions. [Visual review](VISUAL_REVIEW.md) contains before/after actual synthetic screenshots and the 16-configuration EN/ES width/font matrix. Compilation is never equated with device, Gemini, cryptographic or accessibility validation.

## Debt, risks and next steps

[Technical debt](TECHNICAL_DEBT.md) records raw findings and reviewed component boundaries. Priority follow-up: independent backup/security review; licensing/asset/native attribution and signing custody; broader OEM/background/process-death/TalkBack/thermal coverage; quantified code coverage; paginated UI and large-data ranking; multilingual interpreter/writer quality. Keep mandatory evidence semantics and conservative fallback intact.

## Revisions and artifacts

Core application implementation: `cd260d52649a5f7b140887873962cd994b009a74`. Final unused-resource cleanup: `d1872e592990d91eaba8c0c8bbbe72215f457513`. Domain fixture portability: `7e4e66f54e7b6cabdd0855b307d35bbcfe6b0196`. Existing-profile navigation fixture: `d2a692cfc35be048d34bb6c58e08b5727a2422b9`. Isolated model-test fixture: `91eec67`. CI gate implementation: `6b2b23e`; SDK package correction: `381a1f8`; API 37.0 emulator correction: `077e686`. Subsequent documentation/evidence commits do not change production code. The final repository commit is the head containing this report (resolve with `git rev-parse HEAD` or the branch link); an exact delivery snapshot is recorded separately to avoid a self-referential commit hash.

Artifacts: `app/build/outputs/apk/debug/app-debug.apk`, `app/build/outputs/apk/release/app-release-unsigned.apk`, `app/build/outputs/bundle/release/app-release.aab`. Local delivery copies and SHA-256/signing checks are recorded in `evidence/artifacts.json`. Binaries and weights remain outside Git. Source, synthetic screenshots and reports are committed on the private branch.
