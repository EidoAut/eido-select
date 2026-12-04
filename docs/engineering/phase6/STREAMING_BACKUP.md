# Streaming backup implementation evidence

Base: `fef3f21` plus the streaming-backup commit containing this report.

## Behavior and boundaries

EIDOSEC2 uses independently authenticated bounded records, ordered counters, an authenticated manifest and final marker. It retains a maximum 2 MiB plaintext record rather than a complete archive. The ciphertext cap is 2 GiB; production contact capacity remains 10,000 and archive interaction capacity is 100,000. These are rejection limits, not claims of measured device capacity.

Export reads a consistent Room transaction in pages of 128 identifiers. Restore validates into a private staging database, checks image decoding, duplicates, references, counts and authentication, and requests explicit confirmation. Replacement runs in one target transaction. Both assistant consents and per-contact assistant visibility are revoked. Legacy EIDOSEC1/plain archives retain their original bounded decoder.

A cancelled or failed export can leave an incomplete document at the user-selected provider. That document is not a valid complete archive and must not be used as a backup. Arbitrary content providers may block their stream operations; cancellation is checked between records and cannot guarantee an interruptible provider call. Staging requires proportional disk space and a 256 MiB reserve, with cleanup on completion, cancellation and next backup operation after process death. Process destruction during confirmation requires selecting the archive again. Passwords are not persisted across activity recreation; document selection may need repeating.

## Actual checks

- Domain suite: 80 tests, zero failures. New cases cover >2 MiB streaming, rich field roundtrip, wrong password, changed ciphertext, truncation, appended bytes, oversized length, manifest/order bounds, cancellation and empty authenticated archives.
- Debug/test APK compilation succeeded after correcting two stale call signatures and one missing synthetic test field. Latest build: 22 seconds; log in `evidence/streaming-backup-build.txt`.
- API 37 emulator: 8 targeted instrumented tests passed, zero ignored, 3.307 seconds. Four real Room backup tests cover roundtrip, cancellation rollback, I/O failure rollback and duplicate/broken-reference rejection. Three historical schema migrations and retired-file cleanup also passed. Log in `evidence/streaming-restore-android.txt`.
- No model downloads or phone connectivity changes. These are synthetic emulator tests, not physical-model validation.
- Final aggregate lint, release builds, visual and physical performance checks belong to the subsequent release gate and are not implied by this report.

## Reviewed local exceptions

The document-launcher/password coordinator intentionally exceeds the 40-line/complexity-10 review triggers: its callbacks share transient password ownership and disposal. A local documented suppression keeps that ownership visible; it is not added to the Detekt debt baseline. Terminal asynchronous UI/cleanup boundaries catch `Exception` to report sanitized categories and preserve coroutine cancellation; they do not capture messages or user data. Cleanup failure is surfaced separately because a committed restore cannot be truthfully reported as rolled back.

Independent review of the new framing protocol remains required before a production-readiness claim. Platform AES-GCM/PBKDF2 primitives alone do not constitute a protocol security audit.
