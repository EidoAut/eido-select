# Phase VI release-readiness assessment

This branch is a private **0.8.0 (10) development candidate**, not an approved production/public release. Application changes are complete subject to the actual checks in [TEST_REPORT.md](TEST_REPORT.md). Debug APK is installable; release APK and AAB are intentionally unsigned. No production key, public source license, release publication, repository visibility change or main merge was performed.

## Production blockers

- Independent review of EIDOSEC2 authenticated framing, resource bounds and restore ownership.
- Human engineering/security acceptance and closure or explicit approval of the remaining standards exceptions.
- Project licensing decision, bundled-native/transitive license coverage, missing javax.inject POM license metadata, attribution and asset redistribution rights.
- Signing-key custody/distribution plan selected by the owner; unsigned release artifacts cannot be installed as a production update.
- Broader physical-device accessibility, notification/background, process-death, low-memory, thermal and hostile-provider validation.
- CI execution outcome and coverage measurement must be reviewed; local success does not imply remote CI success.

## Known product limits

Only the pinned Qwen3 0.6B INT8 CPU model is supported. First-text latency and approximately 1.8 GiB sampled native process PSS make this an optional local assistant with visible progress/cancellation, not an instant search requirement. The deterministic search works independently. The 54-query intermediate quality run passed 53, with a conservative Android/Kotlin field-classification failure. This does not justify weakening mandatory evidence.

Production contact capacity is 10,000. The 50,000 experiment covers only the pure JVM engine. A 10,000-record, roughly 46.7 MB synthetic archive was measured separately on an emulator; it does not establish a maximum-size media backup guarantee. Legacy archives retain their original 2 MiB bound. UI contact materialization and long large-data restore times remain performance debt.

## Distribution decision

Retain the private branch for owner review. Do not publish, merge, select a license or sign automatically. Use the artifact manifest and evidence revision when reviewing this candidate. Follow-up fixes require the affected boundary tests and renewed artifact hashes.
