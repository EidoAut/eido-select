> Historical snapshot before Phase VI. Not current product or release evidence.

> Historical 0.1.0 evidence follows. Current 0.3.0 evidence: [refinement report](../../validation/refinement/REPORT.md).

# Validation report — 2026-12-02

## Executed successfully

| Check | Result | Evidence |
| --- | --- | --- |
| Pure JVM domain suite | 35 tests, 0 failures, 0 errors | validation/domain-tests.xml |
| Android instrumented suite, API 36 | 9 tests, 0 failures | validation/android-tests.txt |
| Android instrumented suite, API 37 | 9 tests, 0 failures | validation/android-api37-tests.txt |
| Debug APK compilation | Passed | validation/build.txt |
| Android test APK compilation | Passed | Gradle assembleDebugAndroidTest |
| Release APK with R8 | Passed, unsigned | deliverables/EIDO-Select-0.1.0-release-unsigned.apk |
| Release Android App Bundle | Passed, unsigned | deliverables/EIDO-Select-0.1.0-release-unsigned.aab |
| Android Lint | 0 errors; warnings retained in report | validation/lint.txt |
| Debug APK signature | Verified, APK v2 signature, one development signer | Android apksigner verify |
| APK install and launch on API 36 emulator | Passed | Explicit adb install and am start |
| KSP AppFunctions schema packaging | Seven functions, disabled by default | validation/appfunctions-schema.xml |
| Android API 37 registry discovery | All seven functions indexed | validation/appfunctions-registry.json |
| Android API 37 OS-dispatched functions | Seven functions passed; default limit, private-field filtering and invalid-limit error verified | validation/appfunctions-dispatch.json |
| Consent denial through Android service | Denied with structured error code 1000 | validation/appfunctions-denied.txt |
| Official AppFunctions Testing Agent | Built, installed, discovered EIDO and executed getMyProfessionalCard manually | screenshots/official-agent-result.png |

Domain tests cover 50 isolated synthetic contacts, TIA Portal, Fanuc, China suppliers, German-language automation, retrofit synonyms, impossible certifications, unknown optional evidence, deterministic ordering, archived contacts, privacy projection, consent, rate limiting, vCard/MECARD/JSON, Unicode folding, malformed input, QR size limits, duplicates, conservative merges and CSV formula escaping.

Android tests cover Room CRUD, FTS updates, referential cleanup, transaction rollback, profile and backup round-trip, persistence across database reopen, migration 1→2, actual QR bitmap encode/decode, seven direct AppFunctions with privacy checks, screen navigation and creating/deleting a contact through Compose UI.

## Corrections made during validation

- Optional AppFunctions query changed to nullable to satisfy the real compiler.
- Runtime availability uses the generated 1.0.0 service constants rather than outdated documentation names.
- Fixed cross-module nullable timestamp handling and repository Unit return type.
- Replaced API-33-only stream reading with a bounded API-29-compatible reader.
- Split Android 12 splash attributes into version-qualified resources.
- Corrected configuration-aware resource use and local SDK property escaping.
- Added explicit cloud/device-transfer exclusions.
- Corrected JUnit methods that accidentally returned Boolean and ambiguous Compose test selectors.
- Visual inspection found a variable-font weight issue and dark status icons; bundled explicit Manrope weights and forced dark-system-bar styling.
- The additional API 37 small-screen UI test needed an explicit search and a non-editable result selector; otherwise an off-screen row or the search input itself was selected. The corrected nine-test suite passed on API 37.

## Official Testing Agent

Built the unmodified standard-debug agent from Google's `android/appfunctions` repository at commit `19833c58c565b9f5e59d1066d00f06eec880c4ca`. Its own build used Gradle 9.9.1, SDK 37.2 and its pinned AppFunctions 1.1.0 snapshot; these are test-tool dependencies, not EIDO dependencies. Build completed successfully. Used its documented `startAppFunctionTestingAgent` script with the explicit disposable emulator serial, then selected EIDO Select in Debug and ran `getMyProfessionalCard`. The result displayed Alex Demo 1, Siemens TIA Portal and Example Automation 1, with withheld fields empty. Screenshot evidence is included. No Gemini API key, account or remote LLM request was used. This validates manual discovery/execution through the official tool, not natural-language agent selection or Gemini.

## What these results do not prove

Android OS discovery/dispatch was validated independently of direct adapter tests. Gemini is not validated. Real camera acquisition, Android 10 runtime, full accessibility, large datasets and commercial privacy/security review remain open. See LIMITATIONS.md for the complete scope difference from the brief.

The original API 36 emulator reported no `app_function` shell implementation and did not index the modern service. API 37 subsequently passed native discovery and dispatch. Its initial setup failed because old avdmanager generated `target=android-0`; correcting this to `android-37.0` resolved the SurfaceFlinger crash loop. The app code was unchanged for that correction. Environment failures were not counted as application test passes.
