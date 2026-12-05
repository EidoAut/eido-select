# Phase VII engineering audit

Owner: EIDO AUTOMATION S.L. Date: 2026-12-05. Baseline `08654e567134700d30002bd482aa47476115ba1b` (0.12.0, code 17). Branch `feature/phase-seven-beta-release`. Standards: private `review/engineering-standards-2.1` at `42be6f8fcef9eb77df7e3df012d7934520dd5470`. All sixteen originals, README and AGENTS were read; internal contents are not redistributed. Draft adoption is not certification.

## Architecture and ownership

Two Gradle modules: Android `app` depends on pure Kotlin `domain`; domain has no Android/UI/Room imports. Hilt wires platform adapters. Room owns durable records; state holders coordinate operations; Compose owns rendering. Search policy, evidence validation and interchange codecs are deterministic domain code. There is no contact backend or mandatory account.

The package graph is not fully acyclic: `intelligence.IntelligenceSession` imports `ui.IntelligenceViewModel`, which imports intelligence adapters. The session is a process-owned presentation lifecycle holder and belongs beside its state holder. `data.DemoProfiles` imports media helpers in `integrations`, while backup/AppFunctions integrations import data; these coarse packages contain distinct responsibilities. Move reusable local image boundaries into a cohesive media package rather than introducing a new abstraction.

`EidoApp.kt` (617 lines) combines destination orchestration, Android result launchers, import preview, phone entry and editing dialogs. `ProfessionalComponents.kt` (508) mixes branding/navigation, search composer and profile/evidence rendering. `IntelligenceViewModel.kt` (472) includes benchmark records, measurement/export and task orchestration. Split along these actual responsibilities, retaining lifecycle and public behavior. No Gradle module cycle was found. Lexical graph limitations are in `evidence/structure.json`.

## Source quality

163 tracked first-party code/build/script files: 18,795 physical lines, 17,894 nonblank; 112 physical lines exceed 120; none has the exact required corporate header. No wildcard imports. These are counts, not a quality score. Raw Detekt reports 269 findings: 29 cyclomatic-complexity triggers, 41 long methods, 60 line-length findings, 91 numeric literals and other tracked issues. The physical checker also includes scripts/build files that Detekt does not cover. Review thresholds are not mechanical splitting mandates.

Documentation is uneven: native lifecycle, backup and recent security boundaries have useful contracts, while UI, core data types, DAO methods and test helpers lack KDoc. Semantic spacing is often compressed despite formatter success. Several unused imports remain; Android Lint identifies unused resources. Four normalized eight-line duplicate windows are candidates, primarily related UI construction, not a validated duplication percentage. Review before extracting shared behavior.

## Intelligence

One supported conversational model: Qwen3 0.6B INT8, 613,722,264 bytes, pinned revision/hash in IntegratedModel; LiteRT-LM 0.20.0 CPU. OCR has separate optional English/Spanish recognition data, not a second conversational model. No embeddings or remote fallback. Deterministic literal search avoids inference; ambiguous queries use interpretation and optional grounded writing. Native engine/conversations use one owner dispatcher, bounded output/context, cancellation and await-before-close. A stuck native callback remains an unbounded cleanup limitation; coroutine timeout does not forcibly kill native execution.

The historical physical latency report measured 112 ms for literal search and roughly 23–29 seconds for interpreted queries on S110, with only a few examples. These are not new measurements or population percentiles. Memory checks are advisory admission checks, not a hard process-memory ceiling. This audit must not claim speed or memory improvements from source restructuring. Existing cached-model tests can be rerun in isolated synthetic storage; no weight download is authorized.

## Security, UX and testing

See SECURITY_AUDIT.md and BASELINE_TEST_RESULTS.md. Existing limits, consent checks and schema 4 migrations are retained. The UI preserves EIDO assets, EN/ES strings, light/dark themes and large-text behavior. Actual current captures are taken from the emulator, not generated mockups. Full TalkBack, minimum-API device, OEM process-kill, low-storage and physical camera validation remain incomplete.

## Decision

No confirmed Critical vulnerability was found in the reviewed scope; this does not establish absence of vulnerabilities. Public distribution is blocked by missing authorized signing material, unapproved public license/branding decisions and incomplete independent release assurance. Refactor the identified responsibilities and enforce source conventions without changing data formats, dependencies or model behavior. Track unresolved requirements individually, never silently regenerate debt baselines or call a debug-signed APK a distribution release.
