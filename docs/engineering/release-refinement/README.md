# Release presentation refinement — 0.12.0

Validated on 2026-12-05. Version code 17. Final production implementation: `68a247164232b0251ac7ba96a9ea3eb3d76a8ea7`; final build and test revision: `40816289b639625f665fdaf6087559b25ac0bba7` (the additional commit only updates a presentation assertion). Artifact hashes are in [artifacts.json](artifacts.json). This is presentation hardening of a private build, not a public release or certification.

## Changes

- Consistent page headings, gutters, card borders, navigation selection and typography, retaining the approved EIDO logo.
- Clearer contact rows with separate role/company lines, colored competency cards, profile channel icons and actionable empty search results.
- Assistant suggestions precede optional setup controls; search mode choices stack at large text sizes. Failed queries can be recovered in the composer. Automatic model warmup stays quiet.
- Icon-led settings, readable status/error notices, full-row switches with a single toggle action, and appropriate form keyboards.
- Expandable card preview and style presets keep identity fields and the photo action accessible. Preview cards no longer imply an unavailable action.
- Scanner camera permission action sits outside the viewfinder; OCR progress describes the actual operation. English and Spanish copy is maintained in resources.

No dependency, database schema, search algorithm, consent or model changes. No models or tools were downloaded. The two curated demo contacts remain unchanged; stress fixtures use isolated emulator storage.

## Build and static checks

JDK 21.0.8, cached Gradle 9.3.1, Android SDK 37.0 / Build Tools 36.0.0. Final offline command, with one worker:

```text
:domain:test :app:assembleDebug :app:assembleDebugAndroidTest :app:assembleRelease :app:bundleRelease :app:lint
```

[Build report](build-checks.txt): successful. Domain result: 93 tests, zero failures/errors, one pre-existing opt-in benchmark skipped; unchanged domain tasks were up to date. Lint: zero errors and 41 warnings. Debug APK, unsigned release APK and release AAB were built; no production signing key was created. Archive inspection found no `.traineddata`, `.litertlm`, `.gguf` or `.tflite` weights.

[Kotlin checks](kotlin-checks.txt): ktlint and baseline-aware Detekt pass. [Raw Detekt](detekt-raw.txt): 269 tracked findings, down from 271; the debt baseline was not regenerated. [Repository scan](repository-check.txt) records its limited high-confidence/history checks, not a comprehensive security audit.

## Instrumented and visual evidence

Disposable API 37 x86_64 emulator; native UI test fixtures are synthetic and separately gated. [Final suite](final-instrumented.txt): **33 tests passed**, covering navigation, presentation, product polish, background state, demo isolation, regression, legacy cleanup, OCR/review, customization and refinement. The [initial run](initial-instrumented.txt) failed one obsolete assertion expecting role/company in one text node. The UI deliberately separates them; the assertion now checks each field and the complete suite passes.

| Visual configuration | Evidence | Result |
| --- | --- | --- |
| English, light, 320 × 852 dp, font 1.0 | [light-en](light-en), final suite | 33 tests passed |
| Spanish, dark, 320 × 852 dp, font 1.0 | [dark-es](dark-es), [report](visual-dark.txt) | 3 tests passed |
| Spanish, dark, 320 × 852 dp, font 1.5 | [dark-es-large](dark-es-large), [report](visual-dark-large.txt) | 3 tests passed |
| Long profiles, missing fields, many skills, EN/ES | [stress](stress), [report](long-profile-stress.txt) | 1 test passed |

The dark runs use production revision `68a2471`; the final light and stress runs use `4081628`. Screenshots were inspected for wrapping, clipping, hierarchy, touch controls and empty/error states. `visual-light.txt` is an earlier intermediate run; the final English screenshots come from the final suite. [Contrast calculations](contrast.json) cover 18 semantic normal-text pairs, all at least 4.5:1. This is not a full accessibility audit. Conversation stress screenshots validate rendering with synthetic data, not live inference quality.

## Phone installation and native OCR

Physical S110, Android 13 / API 33: **0.12.0 / 17 installed**, existing OCR data preserved ([installation record](phone-install.txt)). [Native OCR tests](physical-native.txt): **2 passed**, using isolated synthetic images and separately copied cached English/Spanish reader data. Isolated test copies were removed afterward. [Recognition output](physical-recognition.txt) is retained. The source matches the final production implementation; the later commit changes only a UI test assertion.

No connection, tethering or USB settings were changed. No physical camera optics test or new Qwen latency/quality evaluation was performed in this refinement. The emulator camera feed was black; review/gallery UI evidence does not establish real-camera capture quality. Prior OCR and inference evidence retains its original scope in [card OCR](../card-ocr/README.md) and [latency](../latency/README.md).

After stress testing, the emulator was restored to the two curated demo contacts; the destination/profile check passed again ([restoration report](emulator-restore.txt)). The physical phone data was not replaced.
