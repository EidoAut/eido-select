# Phase VI initial assessment

Owner: EIDO Automation. Date: 2026-12-04. Baseline: `4c545b37afeab296807a2568020e36d04e48d994`, version 0.7.0 (9). Branch: `refactor/phase-six-engineering-hardening`.

## Repository and history

The Phase V branch is the latest implementation, descended from the engineering refactor and earlier product/UI branches. Main remains separate. The working tree was clean before this assessment. The latest debug artifact was installed; final Phase V release/lint and visual checks were explicitly deferred. Historical evidence is preserved, not reclassified as current validation.

Two Gradle modules separate pure Kotlin domain from Android adapters. Room schema 3 has explicit migrations 1→2→3. Local and external assistant consent are independent. The process-owned intelligence session, foreground task service and native owner dispatcher already exist. The deterministic engine evaluates mandatory evidence, but an optional embedding similarity still influences retrieval/ranking. Three catalog entries and advanced model/backend selection remain. The UI ViewModel also maintains vector state. These are Phase VI removal targets.

Backup currently materializes all records and an encrypted byte array, with a 2 MiB plaintext ceiling. Raising this number alone would violate the bounded-memory requirement. A versioned authenticated streaming archive and transactional staged restore are required. Existing data/profile/media/interaction identities and sharing preferences must remain intact.

## Standards review

Authoritative standards were fetched from the configured private repository. Latest reviewed revision: `1e13f0da568d9f873fc43813a1bdbc8108f2c100`, version 2.0.0 Draft. Applicable originals and implementation handbooks read: 001, 003, 004, 006–016. Industrial PLC/C++ standards are outside the maintained application/source scope. Third-party native binaries remain a supply-chain review responsibility. Owner adoption does not confer certification; internal normative contents are not copied into this repository.

## Baseline execution

See `evidence/baseline-*`. Default analysis passes with the unchanged debt baseline. Raw findings are separately retained. Debug/test/release build and domain tests are executing. Initial emulator instrumentation could not start: Android system services returned Broken pipe / DeadObjectException. The disposable API 37 emulator was restarted without restarting ADB or changing phone/tethering settings. This failure is retained, and the recovered run will have a separate report. No model download was requested or performed.

## Coherent implementation stages

1. Establish baseline and current control mapping.
2. Remove model selection/embedding retrieval, migrate schema and clean only known obsolete generated assets; preserve deterministic search and consent.
3. Audit native lifecycle and simplify intelligence state/UI; characterize cancellation and recovery.
4. Add authenticated streaming backup with explicit bounds, atomic restore and backward compatibility.
5. Reduce reviewed source debt and improve CI/security/release documentation.
6. Execute synthetic regression, scalability, physical-model and actual visual validation; record artifacts and remaining release blockers.

## Critical regression plan

| Risk | Expected evidence |
| --- | --- |
| Schema retirement loses contacts/media | Upgrade fixtures for schemas 1, 2 and 3 with identities, rich fields and interactions unchanged |
| Wrong-password/corrupt backup mutates data | Authenticated bounded stream tests and transactional Room restore rollback |
| Revocation returns stale data | Local/external consent and projection tests during suspended operations |
| Native cancellation closes active engine | Single-owner lifecycle tests plus actual CPU cancellation timing; no timeout termination claim |
| AI removal breaks search | Conventional, multilingual synonym and mandatory verified-evidence regression tests |
| New UI clips or alters logo | Actual EN/ES screenshots at narrow/normal widths and enlarged fonts |
| Public preparation discloses private material | Working tree/history hygiene, dependency/asset/license inventory, no visibility/license mutation |

## Completed baseline

At baseline `4c545b3`, domain report: 74 tests / 0 failures; recovered API 37 instrumentation: 39 tests / 0 failures / 0 ignored, 97.006 seconds. Debug, test APK, unsigned release APK and AAB build succeeded in 2m53s. Debug lint succeeded in 1m14s, 0 errors / 35 warnings. Raw Detekt reports 483 findings; baseline-adjusted Detekt and ktlint pass. Initial DeadObjectException is retained as an environment failure, not silently discarded.
