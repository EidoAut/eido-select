# Product refinement — 0.10.0

Date: 2026-12-05. Final implementation: `727dcd15b13540b8bfcc983ec7f79d9da2d617e7`. Version code: 15.
Previous increments: `ac282b9` (profile icons), `74ba9f5` (product controls),
`bfc325c` (explicit-route navigation tests), `54dc518` (centered QR framing).
See [ADR 0020](../../adr/0020-discoverable-local-intelligence-and-card-presets.md).

## Delivered behavior

- Contact dossiers show phone, email, website, LinkedIn and available additional
  channel icons; a dedicated note icon opens the existing private-note dialog.
  Contact details are grouped in an icon-led surface; biographies are justified.
- The approved square logo sits on a circular launch background. Its source PNG
  is unchanged. Query notifications carry the logo without contact/query content.
- AI and advanced-filter routes are explicit in the network and AI destinations.
  Filters work without installed weights or local-AI consent.
- The AI device-model panel exposes consent, the catalog-derived download size,
  explicit install/activate, progress/cancel and confirmed removal. The model
  remains outside APK/Git. Removal explains saved-history deletion and keeps
  contacts; installation can be repeated voluntarily. No download was performed.
- Automatic loading of installed, consented weights is bounded and silent. It
  does not start a foreground service or emit task progress/completion notices.
  Explicit query lifecycle/cancellation remains unchanged.
- QR scanning has a centered outlined target with dimmed exterior. The bright
  frame and dark outline remain distinguishable on changing preview backgrounds.
  This is an aiming guide; it does not crop the decoding region or change autofocus.
- Four editable card presets use existing template/color fields and a shared
  preview/export renderer. Presets preserve identity, photo, logo and sharing
  choices; choosing a preset clears a custom backdrop within the editable draft.

## Build and static evidence

JDK 21; pinned Gradle; offline dependencies; one Gradle worker. Final command:
`:domain:test :app:assembleDebug :app:assembleDebugAndroidTest :app:assembleRelease
:app:bundleRelease :app:lintDebug --offline --max-workers=1`.
See `delivery-build.txt`, `lint.txt`, `domain-results.json` and
`artifacts-and-install.json` for actual outputs, sizes and hashes.

Domain results: 88 tests, 0 failures/errors, 1 opt-in benchmark skipped; unchanged
code uses cached passing domain results. ktlint and baselined Detekt pass. Raw
Detekt has 271 tracked findings, reviewed; baseline was not regenerated. New UI
components have no raw findings. Lint has 0 errors and 41 warnings, including
advisory KTX suggestions for the decorative background color parser. These
warnings remain visible in the report; no warning-free or certification claim.

The APK ZIP inventories contain no `.litertlm`, `.gguf`, `.tflite` or
`.safetensors` weights. The installed model is still 613,722,264 bytes on the S110.
Release outputs are unsigned; no production signing material or public release.

## Device and visual evidence

Physical S110 / Android 13 / API 33: replacement installation succeeds and package
manager confirms 0.10.0 (15). No owner data reset, network/tethering change or
model deletion/download. We did not open external contact apps or send messages.

Disposable Eido_API37 / x86_64 emulator: regression selection covers navigation,
contact create/delete, note save/cancel, optional AI/filter selection, icon
availability, consent-gated download controls, canceling removal confirmation,
preset data preservation, quiet warmup UI, notification logo/completion, demo
reset and cleanup boundaries. `ui-delivery.txt` is the final run: all 20 tests pass in 27.147 seconds. Earlier
`ui-final.txt` preserves two failures from tests expecting implicit filter routing;
the tests were corrected to choose the now-visible filter route, then all 20
passed in `ui-final-corrected.txt` before the final contrast-only change.

Visual matrix at `54dc518` (before the contrast-only adjustment): 320x640 / font 1.0 / light and 320x852 / font 1.5 / dark, with
English/Spanish synthetic fixtures. Five product tests plus the dossier visual
flow passed in the enlarged-text matrix. Screenshots are under `visual`:
`final-light` and `final-dark-large`; earlier top-level component captures are
preliminary. The final light camera-guide capture was refreshed at the final revision. Full card PNGs use the actual export renderer. The camera layer is
black in emulator captures; frame geometry is visible, but those captures do not
prove physical-camera recognition. The user reported scanning on the phone;
we did not count that as an instrumented QR-decoding test. Startup capture shows
the actual system launch screen and circular background.

Emulator blockers were isolated from the phone: the former 2 GB data partition
ran out of space. The disposable AVD at `.tools/avd37` was reset with an 8 GB data
partition; no phone storage was reset. An attempted system `-partition-size 8192`
argument was rejected by the old emulator and removed. The device then booted
and all subsequent installs worked. Earlier Settings Services overlays required
recapture. Viewport/font/theme/locale and temporary camera permission were
restored after the visual matrix.

## External contact compatibility

Verified from `CardCodec`, `VCardCodec`, `ImportPreparer`, the Android contact
picker, and existing domain tests: third-party vCard `.vcf` files, contact QRs
containing vCard or MECARD, and selected Android address-book contacts can be
imported. Imported files/QR data are reviewed before confirmation; validation and
sharing consent are not bypassed. Image import reads a QR from the image, not
printed text. A URL-only QR is not followed to fetch a contact. CSV is export-only;
OCR, arbitrary website scraping and universal vendor-format compatibility are
not implemented. No new remote-network import path was added.

## Limits

No model download/removal or inference was performed against the owner's model.
Presentation tests do not establish native warmup timing, inference quality or
new throughput. Existing model verification/cancellation logic is unchanged.
Historical latency evidence remains in `../latency`. Large-font justification can
produce wide inter-word spacing as requested; tabs scroll at enlarged text sizes.
This is private validation evidence, not public-production or accessibility
certification.
