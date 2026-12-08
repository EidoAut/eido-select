# EIDO Select 1.0.1

A maintenance update focused on reliable contact capture, editing and local search.

## Improvements

- Larger QR camera view with matching preview and detection regions, clearer recovery states and CameraX 1.5.2 compatibility for Android 17.
- Contact and card drafts survive screen recreation. Failed saves retain the form and allow retry.
- Duplicate imports correctly distinguish new, merged and skipped records, with counts before and after saving.
- Search and contact lists use image-free summaries; photos load when needed. Returning from a profile preserves list position.
- The first action during startup waits for the selected contact store instead of being silently dropped.
- Local AI explanations use validated evidence belonging to each returned contact. Setup shows how many contacts are eligible for AI.
- Model downloads check compatibility and storage first, retain resumable partials and are no longer interrupted by the inference time limit.
- Backup export recovers the selected destination after recreation without retaining passwords in saved state.

## Updating

Android 10 or later is required. Install the signed APK over the existing official version; the same distribution certificate and higher version code allow an in-place update. Back up important contacts before updating. Schema 5 adds search summaries while preserving original records and media. AI and OCR downloads remain optional and outside the APK.

## Validation and limits

The source passed build, lint, domain tests and instrumented Android API 29/37 checks. The release preparation separately verifies the signing certificate and exercises the signed APK in an isolated emulator. Signature hashes and source identity are included in the release assets.

Physical QR/OCR acceptance, performance on broader device classes and assistive-technology checks remain documented work. Compilation and emulator tests do not establish native-model quality or speed on your phone. See KNOWN_ISSUES.md and PRIVACY.md supplied with the release.
