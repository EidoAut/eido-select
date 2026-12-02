# Testing

Run domain JUnit tests with `:domain:test`. Tests exercise acceptance queries, normalization, deterministic ordering, strict requirements, unknown data, evidence provenance, limits, privacy projection, consent, rate limiting, card escaping/folding, JSON versions, malformed input, duplicate matching, conservative merging and CSV formula injection.

Android instrumented tests use real Room, SQLite FTS, DataStore and QR codecs. They exercise CRUD, profile persistence, rollback, migration, reopen persistence, backup/restore, QR encode/decode, all seven assistant methods and Compose navigation. Run only on a disposable emulator: assistant tests own and clear the demo database. A test of direct service methods is not a registry-dispatch test.

Run `:app:lintDebug`, `:app:assembleDebug` and `:app:assembleDebugAndroidTest`. Use `ANDROID_SERIAL` or explicit `adb -s` to avoid touching an unrelated connected phone. If the device is unauthorized, do not assume permission or install to it.

Manual acceptance: create a profile, configure shared fields, export QR/vCard and inspect on another reader; add and edit contacts; confirm duplicates; scan printed QR; import oversized/malicious files; run queries with mandatory verified certification; archive/delete; create and complete follow-up; export/restore; restart the app; switch demo mode off and confirm real records are unchanged. Test large font, TalkBack, rotation, camera denial and low storage. Track results in TEST_RESULTS.md; do not mark unexecuted checks as passing.

Device matrix still needs Android 10, a current release device and a current AppFunctions-compatible agent environment. Use the official Testing Agent and approved Gemini access for the additional integration milestone.
