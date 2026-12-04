# Testing

Run domain JUnit tests with `:domain:test`. Tests exercise acceptance queries, normalization, deterministic ordering, strict requirements, unknown data, evidence provenance, limits, privacy projection, consent, rate limiting, card escaping/folding, JSON versions, malformed input, duplicate matching, conservative merging and CSV formula injection.

Android instrumented tests use real Room, SQLite FTS, DataStore and QR codecs. They exercise CRUD, profile persistence, rollback, migration, reopen persistence, backup/restore, QR encode/decode, all seven assistant methods and Compose navigation. Run only on a disposable emulator: assistant tests own and clear the demo database. A test of direct service methods is not a registry-dispatch test.

Run `:app:lintDebug`, `:app:assembleDebug` and `:app:assembleDebugAndroidTest`. Use `ANDROID_SERIAL` or explicit `adb -s` to avoid touching an unrelated connected phone. If the device is unauthorized, do not assume permission or install to it.

Manual acceptance: create a profile, configure shared fields, export QR/vCard and inspect on another reader; add and edit contacts; confirm duplicates; scan printed QR; import oversized/malicious files; run queries with mandatory verified certification; archive/delete; create and complete follow-up; export/restore; restart the app; switch demo mode off and confirm real records are unchanged. Test large font, TalkBack, rotation, camera denial and low storage. Track results in TEST_RESULTS.md; do not mark unexecuted checks as passing.

Device matrix still needs Android 10, a current release device and a current AppFunctions-compatible agent environment. Use the official Testing Agent and approved Gemini access for the additional integration milestone.

## Refinement suites

`ProductRefinementTest` adds cipher authentication, vCard multichannel/encodings, private-media projection, phone identity, cross-language matching, conservative writer grounding and fast-path boundaries. `ProductIntegrationTest` uses real Android image codecs/QR/rendering/Room to test alpha preservation, consistent PNG, old payload compatibility and atomic batch failure.

`ProfessionalCorpusTest` is explicitly opt-in (`-e class com.eido.select.ProfessionalCorpusTest -e corpus true`) and requires the already installed pinned Qwen model. It creates an in-memory synthetic database, never changes user contacts/consents, and writes measured JSON. Without `caseIds`, JUnit checks that all 54 entries are attempted; `-e caseIds q30,q53` selects a diagnostic subset. Missing language metadata falls back to English, as the application contract specifies. inspect each `passed` field separately for quality acceptance. Do not equate process completion with 54 quality passes.

`RefinementVisualTest` is emulator-only, opt-in `-e visual true`; it owns synthetic demo data and captures all six main/settings screens in English/Spanish. Never run navigation/assistant/visual suites against a user's production dataset. Exclude LocalIntelligenceTest, ProfessionalCorpusTest and RefinementVisualTest from the ordinary disposable-emulator suite unless explicitly configuring their prerequisites.

AppLockTest additionally completes an import while locked, verifies that no preview is exposed, and verifies that the same preview is retained for unlock. Settings flows are distinct to prevent unrelated preferences resetting that state. Android image tests verify actual EXIF orientation handling and location metadata removal, not just bitmap dimensions.


Phase III adds `PhaseThreeUiTest`: search/filter/scroll restoration after profile navigation and activity recreation, explicit discard of dirty editor changes, and opt-in synthetic conversation/evidence rendering. The first two own the emulator demo database. Only `syntheticConversationAndStressCapture` is storage-independent and may run on an authorized phone: it mounts production UI components with clearly synthetic records, performs no inference and changes no contacts/consents. Do not run the whole class on a real user's dataset.

For final emulator UI validation, enable `-e visual true` and exclude only LocalIntelligenceTest and ProfessionalCorpusTest. `RefinementVisualTest` now also captures search results, filters, profile, editor and deterministic recommendations in both languages. These screenshots do not prove native AI accuracy. Preserve phase II corpus evidence separately.

## Phase VI validation

Only the pinned Qwen model is supported. `NativeLifecycleTest` requires `-e nativeLifecycle true`; `ProfessionalCorpusTest` requires `-e corpus true`. Both use synthetic input, never download weights and never open real contact storage. The former records first-process/warm load, first text, repeated generation, sampled process PSS/RSS, concurrent admission and cancellation/reuse. A process-warm load is not a reboot-cold benchmark.

`StreamingRestoreTest`, `BackupCompatibilityTest`, `PhaseSixMigrationTest` and `LegacyIntelligenceCleanupTest` cover framing integration, legacy preparation, rollback and supported upgrades. New domain tests reject wrong passwords, header/ciphertext changes, frame reordering, truncation, appended data and malicious sizes. Passwords and file cleanup have explicit ownership.

Set `EIDO_BENCHMARK=1` to opt into `ScalabilityBenchmarkTest` on the JVM. `StorageScalabilityTest` requires `-e storageBenchmark true` and a disposable emulator. The former includes a 50k pure-engine experiment; persisted production capacity remains 10k. Do not equate JVM latency with phone/UI latency.

`scripts/capture_phase6.py --adb <path>` captures actual synthetic Compose components at EN/ES, widths 320/360/393/412 dp, and font scales 1.0/1.5. Its serial guard prohibits physical phones. Failed captures are rejected. The script resets emulator geometry/font scale after execution.

CI now executes `connectedDebugAndroidTest`, not just test compilation. Physical-model and visual opt-ins remain explicit. Coverage percentage is not currently measured; counts and passing checks are not a substitute. Keep the lack of a coverage agent/report visible in release assessment.
