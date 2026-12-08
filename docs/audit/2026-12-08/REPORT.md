# EIDO Select product audit: capture and core-flow review

Date: 2026-12-08. Source revision: 48e345e46a76045b6453abcb1f9acbabf2f854cc. Published APK: v1.0.0,
source 6dafd202d21700b069bda75c5b8fbb2f16f5071a. Subsequent commits affect documentation only.
This is a focused first-pass product/code audit, not a full security certification or a
claim that every screen/device is validated. No production code, APK, phone data or
connectivity was changed. No models or dependencies were downloaded.

## Findings, in priority order

### QR-01 â€” P1: the preview was reduced to 30% of its available height

Confirmed in ScannerScreen.kt:245-271 and DesignSystem.kt:75-77. Commit 03b2c2a
replaced a remaining-space weight with max(120 dp, available height * 0.3).
ContactCaptureScreen already allocates space for its QR/photo tabs before this calculation.
The guide then subtracts 28 dp on each side of the shorter preview dimension.

For a hypothetical 600 dp scanner viewport, preview height is 180 dp and clear guide
height is only 124 dp (assuming sufficient width). At the minimum preview height,
the guide is 64 dp. These are exact layout calculations, not measured phone dimensions.
The regression was introduced to keep controls reachable with enlarged text; that
accessibility objective does not justify compressing the primary capture task globally.

Recommended correction: make the camera the primary region, using width-aware portrait
geometry and an accessible compact controls area. Preserve scrolling/fallback controls for
short landscapes and large fonts. Do not merely enlarge the decorative border inside the
same small preview. Acceptance: record preview and guide bounds at 320/360/393 dp widths,
portrait/landscape, 100/150/200% font scale, with granted and denied camera permission.

### QR-02 â€” P2: the visible guide does not delimit the detection area

ScannerViewfinder.kt:70-87 draws a mask only. ScannerScreen.kt:180-190 gives ZXing the
entire analysis frame (offset 0,0 and full width/height). The preview and analysis use cases
have no shared explicit viewport/mapped region of interest. Therefore the instruction
"Place a contact QR code inside the frame" does not enforce which code is selected when
multiple cards are visible. A QR outside the guide can be considered by the reader.

Recommended correction: define the intended behavior explicitly. For targeted scanning,
map the guide to analysis coordinates accounting for crop, rotation and preview transform;
validate with two distinct QR codes. Do not blindly crop sensor pixels using screen pixels.
Current evidence proves full-frame analysis, not a reproduced wrong-contact selection.

### QR-03 â€” P2: success is announced before card validation; invalid QR requires manual retry

ScannerScreen.kt:193-204 sets consumed=true, success=true and haptic feedback before
onScan(result). EidoApp.kt:415 delegates to asynchronous NetworkViewModel.preview;
ImportPreparer/CardCodec subsequently reject unsupported payloads. A readable URL QR thus
enters "Card read" before an import error. Since imported remains null, previewOpen stays
false and LaunchedEffect(previewOpen) does not reset consumed. The existing "Scan again"
button provides recovery, but the scanner does not automatically resume and success is
misleading. Gallery import validates CardCodec before announcing success, so paths differ.

Recommended correction: separate detection, validation, review and failure states; show
success only after compatible-card validation and resume scanning after a recoverable
failure with a clear unsupported-card message. Acceptance: valid EIDO/vCard/MECARD,
plain URL, malformed payload, dismissal and consecutive-card scans. This finding is
established by code-path inspection; live optical reproduction remains pending.

### QR-04 â€” P2: camera startup failure has no dedicated recovery state

ScannerScreen.kt:102-106 stores permission separately from camera readiness. The viewfinder
uses cameraActive=allowed (line 272); bind errors only call the generic onError callback.
A granted permission with a failed/busy/unavailable back camera still renders the active
frame over a nonfunctional preview. There is no camera retry control or readiness-specific
message. The permission flag is also only initialized or updated by its request callback,
not explicitly refreshed on returning from external app settings.

Recommended correction: model permission/loading/ready/error separately; expose retry and
file/gallery alternatives. Test busy/unavailable camera, permanent denial, settings return,
background/foreground and app lock. Camera/OEM behavior requires device confirmation.

### QA-01 â€” P2: passing scanner regression does not protect its primary task

ProductPolishTest.kt:131-139 asserts gallery/import control height and click behavior after
scrolling. It never asserts preview/guide bounds, opens no optical QR sequence and does not
exercise valid-to-invalid-to-valid recovery. The closure report itself records that visual
compression survived earlier passing tests. Add interaction/geometry assertions tied to
QR-01 through QR-04; retain the touch-target checks rather than replacing them.

## Other inspected paths and retained boundaries

- Imported contacts pass bounded CardCodec validation and media sanitization before preview;
  storage requires explicit confirmation. NetworkViewModel performs this work on IO with
  captured-store generation guards. This review found no automatic-save path in that flow.
- Business-card OCR returns an editable draft; ProfileEditor save is explicit. CardOcr uses
  a serialized native owner and finally cleanup. Physical camera optics/OCR quality were
  not tested, and no new OCR/model download was performed.
- Local intelligence retains deterministic search and repeated consent checks in
  IntelligenceOrchestrator. This audit does not establish model accuracy, current latency,
  or external Gemini invocation. Physical-model tests remain opt-in with synthetic storage.
- Sample profiles remain separate from real storage and disabled by default; no change was
  requested to that decision.
- Existing raw complexity/style debt remains 191 findings. Most relevant here is a scanner
  composable owning permission, camera lifecycle, decoding, gallery and presentation, which
  makes independent behavioral testing harder. Baseline has not been regenerated.

## Validation and limitations

JDK 21; pinned local Gradle 9.3.1; offline dependency mode. Debug/release builds and lint
passed (3m36s, including cached tasks). Domain task passed up-to-date: no fresh domain test
execution is claimed. Source convention check: 185 files, zero violations. Documentation
check: 154 Kotlin and 24 Python files, zero missing contracts. Python regression suite:
18 passed. ktlint and baseline-aware Detekt passed; raw Detekt reports 191 findings and
returns nonzero as expected. Logs are retained alongside this report.

Gradle connectedDebugAndroidTest could not start tests because the local offline cache
lacks com.android.tools.utp:android-test-plugin-host-additional-test-output:32.1.1.
A direct AndroidJUnitRunner execution on isolated emulator-5556/API37 is recorded separately.
No tests were installed or executed on the owner's S110 phone. API29, actual QR optics,
OEM permissions, human accessibility, local-model latency and external assistants are not
newly validated by this audit. Historical CI evidence is not substituted for these gaps.

Direct runner result: 79 discovered, 59 passed, 20 skipped by prerequisite/assumption, 0 failed; elapsed 54.135 seconds. The runner reports OK. This bypasses only the unavailable Gradle UTP host dependency, not test assertions.

## Comprehensive follow-up

See [the full cross-system audit](full/FULL_AUDIT.md) for all 18 prioritized findings, fresh
domain/visual checks, executable defect reproductions and distribution/security review.
