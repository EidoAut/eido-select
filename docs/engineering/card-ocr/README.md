# Business-card OCR — 0.11.0 / code 16

Date: 2026-12-05. Final implementation: `d962504af140befdaf27e3ae6ab46a4d701b2167` (including `13433d67dfb05b7c420fa78afd265147d7c712db` and `a1a6e6156270f8ab3254b932c2ca3909ec18ede2`). This is engineering evidence, not certification or a public release approval.

## Behavior

Scan > Business card > Photograph a card (or Choose a photo) produces an editable contact draft through local OCR. The recognized text is available for comparison. Missing data stay empty; only an explicit Save invokes contact persistence. Cancel creates no contact. Assistant visibility and shared fields start disabled. Native recognition does not use Qwen, retrieve contacts or send images/text over the network. The optional English/Spanish data can be downloaded and removed from the same screen. The installed phone already has both data files verified.

See ADR 0021 for capture retention, bounded parsing, native lifecycle and cooperative cancellation constraints. Recognition is optimized for printed cards; complex layouts, handwriting, lighting and skew remain accuracy limitations.

## Prerequisites and validation

- JDK 21.0.8, pinned Gradle 9.3.1, workspace Android SDK. Builds use `--offline --max-workers=1` after the owner-authorized OCR dependency/data download.
- `:domain:test`, debug APK, debug instrumentation APK, unsigned release APK, release AAB and lint: see `build-checks.txt`. Domain: 93 tests, zero failures/errors, one pre-existing opt-in benchmark skipped.
- Physical S110 / Android 13 API 33: real Tesseract recognition only against an isolated synthetic card and isolated model root. `final-physical-tests.txt` covers native recognition and rejection of a same-sized corrupt weight file. No owner contacts, card or photos were read/used as fixtures.
- API 37 x86_64 emulator: `final-emulator-tests.txt` includes the 20 existing navigation/presentation/storage/UI regressions plus 2 native OCR and 3 review/capture-mode tests. Review tests prove that editing reaches the saved value, no save occurs before confirmation, and cancelling saves nothing.
- `ocr-review.png` and `ocr-photo-mode.png` are synthetic component screenshots from the final UI checks, not photos of the owner's phone or contacts.
- Baseline-aware ktlint/Detekt: passing; raw Detekt retains 271 tracked findings, no new OCR findings and no baseline regeneration. Lint: zero errors, 41 existing warnings. Native debug packaging warns that the supplied OCR native libraries are not stripped; this is recorded rather than hidden.
- Repository/history gate checks tracked files and high-confidence secret/model patterns. `.traineddata` is now both ignored and forbidden by the repository gate.

## Artifact and device evidence

`artifacts.json` records final APK/AAB hashes, sizes, source revision and absence of weight files in their ZIP contents. The native reader runtime is bundled; language weights remain outside APK/Git. `phone-install.txt` records version 0.11.0/code16 and both installed SHA-256 values. No production signing key or public release was created. GitHub repository visibility was not changed.

English data: 4,113,088 bytes, SHA-256 `7d4322bd2a7749724879683fc3912cb542f19906c83bcc1a52132556427170b2`.
Spanish data: 2,294,433 bytes, SHA-256 `6f2e04d02774a18f01bed44b1111f2cd7f3ba7ac9dc4373cd3f898a40ea6b464`.
Revision: tessdata_fast `87416418657359cb625c412a48b6e1d6d41c29bd`. Both downloads were verified against pinned Git blob metadata, then SHA-256; subsequent installs/loads verify size and SHA-256. Phone transfer reused these authorized downloads; no additional conversational models were fetched and no tethering/USB/network settings were changed.

## Measured scope and limitations

`physical-recognition.txt` / `emulator-recognition.txt` contain the measured recognition latency and recognized synthetic text. These are one-card samples, not population accuracy or throughput claims. System-camera behavior on every vendor, real-world card accuracy, adversarial image decoder fuzzing, process-kill recovery and native cancellation before the next progress callback are not established by these tests. The emulator camera stream is black, so physical camera optics were not validated with a real business card. System TakePicture and selected-photo inputs are implemented; the native photo recognition and explicit review/save boundary are validated independently.

The first `initial-native-tests.txt` run failed its model prerequisite because binary stdin staging produced truncated test files. Switching staging to ADB push/copy, verifying sizes and rerunning resolved it; this was not a recognition success and is retained as failed evidence. Other non-final reports are intermediate runs and must not be substituted for the final revision reports.

Final offline dependency inventory: 147 resolved artifacts, 146 external coordinates, two missing cached Maven license records (see dependency-audit.json). OSV was not queried, so the empty vulnerability list is not a vulnerability clearance. Bundled native-component legal/security review remains a public-distribution prerequisite. The phone's isolated test weight copies were removed after evidence collection; installed reader weights in no-backup storage remain available.
