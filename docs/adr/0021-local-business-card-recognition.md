# ADR 0021: Local business card recognition with mandatory review

Status: accepted for implementation at the owner's request, 2026-12-05.

## Decision

Use Tesseract4Android 4.9.0 (standard single-threaded build) with pinned tessdata_fast English and Spanish data at 87416418657359cb625c412a48b6e1d6d41c29bd. This is a task-specific optical character reader, not a second conversational assistant. Qwen's existing assistant role is unchanged. ML Kit was considered; its telemetry and bundled/downloaded data lifecycle did not fit the existing local-only data boundary as well.

The owner explicitly authorized the OCR component download in this chat. The runtime is part of the application. The 6,407,521 bytes of language data remain outside the APK/Git, in private no-backup storage, with exact size and SHA-256 verified before publication and every load. Installation is voluntary and reversible in the business-card screen; the only OCR network requests fetch fixed HTTPS weight URLs with redirects disabled. No image, OCR text, contact or diagnostics are uploaded.

## Flow and boundaries

Scan > Business card opens the system camera through TakePicture/FileProvider, or the selected-photo picker. Only the app's cache/cards/ocr directory is used for capture cleanup. Captured photos are removed after recognition or cancellation; stale files after process termination are removed at the next capture. Selected gallery photos are not modified. No image is stored as a contact avatar. Pending capture filenames survive activity recreation; unsaved recognized drafts are intentionally transient and are lost after process death.

Local recognition produces untrusted text. A platform-independent bounded parser suggests literal channels and conservative identity fields. Ambiguous values remain editable, missing fields remain empty, and the original recognized text can be inspected. Existing ProfileEditor validation gates the explicit Save action. Recognition and opening/cancelling the draft never invoke the repository. No assistant or sharing consent is granted by importing the card. User-selected assistant/sharing options remain explicit in the editor.

## Resource and lifecycle constraints

Input uses the existing 12 MiB / 32-megapixel limits and orientation-aware software decoding, then scales to a 2,000-pixel maximum edge. Recognized text is limited to 8,000 characters and 100 lines. A singleton owner thread and mutex serialize native initialization, recognition, cancellation callbacks, disposal and data lifecycle. Cancellation is observed in native progress callbacks using the interruptible HOCR recognition API, and native completion precedes disposal. A 45-second recognition deadline is checked in progress and on return; this is cooperative, not a guarantee of interrupting native initialization/layout before the next callback. Network connection/read timeouts are 30 seconds; cancellation discards a pending download before publication. No native engine is closed concurrently.

## Limits and evidence

Printed Spanish/English cards are supported; handwriting, glare, skew, complex layouts and unsupported languages can reduce accuracy. This feature does not verify identity, infer missing contact data, fetch linked websites or automatically merge duplicates. Saving a card uses the same explicit contact creation path as manual entry. Validation evidence and prerequisites are recorded in docs/engineering/card-ocr; synthetic recognition does not establish accuracy on all real-world cards.
