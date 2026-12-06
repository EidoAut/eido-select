# Stable draft preparation validation

Date: 2026-12-06. Owner-authorized main integration and signed draft; no public publication.
Local checks cover the working-tree changes included in this commit, based on Phase VII
revision b8bf5776902e7711c8516dffd613618015391e79. The eventual main push validation run
and release PROVENANCE identify the exact revision of the APK used for distribution.

* VersionName 1.0.0, versionCode19; no application behavior, schema, model or runtime change.
* JDK21.0.8 / Gradle9.3.1, offline, one Gradle worker: domain tests, debug/test APK,
  optimized release APK/AAB and lint passed (9m2s, local-build.txt).
* Domain: 93 passed, one opt-in benchmark skipped, zero failures/errors.
* API37 disposable emulator: 79 discovered, 59 passed, 20 explicit prerequisite skips,
  zero failures; 120.161 seconds. Native-model/visual opt-ins were not enabled.
* Python packaging and CI-origin gate: 18 passed. Ruff check/format passed.
* Source conventions: 185 files, zero violations. Documentation: 154 Kotlin/24 Python
  files, zero missing contracts, five parser regression checks passed.
* ktlint and baseline-aware Detekt passed; raw review remains 191 findings. Baseline unchanged.
* Lint: zero errors/fatal, 41 warnings. Both workflow YAML files parsed.
* Distribution signature and signed installation are not claimed here: the protected manual
  workflow must perform them after successful exact-revision main CI and owner credentials.

Artifact reuse rejects failed/incomplete, PR, foreign, wrong-workflow and stale-revision runs.
The signing job remains main-only and creates an unpublished stable draft. ADR0023 records
the unavailable required-reviewer rule and the retained environment branch protection.
No models were downloaded and no physical-phone storage/network setting was changed.
