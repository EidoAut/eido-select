# Security

INTERNET is restricted by architecture to voluntary model downloads in ModelStore. No inference uploads, telemetry SDK, advertising SDK, background contact upload, server account or API key. Runtime camera access is requested only in Scan. Android contact import uses the system picker and its URI grant, without broad READ_CONTACTS permission. Only the selected display name is currently imported; richer address-book fields are a documented limitation.

Room uses bound parameters. External QR and JSON content is data, never instructions. Links are displayed as text and never opened automatically. Input size, UUIDs, text lengths, fact count, archive version, contact count and interaction references are validated. Imports cannot confer assistant consent or verified provenance. CSV export neutralizes formula prefixes.

AppFunctions are read-only, disabled by default, protected by the platform BIND_APP_FUNCTION_SERVICE permission and gated again in each invocation. Revocation is rechecked before returning results. Projection occurs before assistant ranking. Requests are limited to 30 per process-minute and 20 returned contacts. This is an abuse guard, not a cross-reboot quota.

Android app-private storage and device file-based encryption protect normal local storage. The database is **not additionally encrypted with SQLCipher**. A compromised/unlocked/rooted device or exported backup can expose data. Adding SQLCipher would require key lifecycle, recovery, migration, ABI distribution and performance testing. Android Keystore should protect a random database key if that feature is adopted; deriving it from a hard-coded password is prohibited.

Cloud/OS backup is disabled. User-created JSON backup files are plaintext and include private data. No production signing keys are generated. Optional biometric app lock is not yet implemented. No contact data is logged by application code. Errors shown to the UI are resource-based messages and do not echo private payloads.

Commercial hardening needs dependency scanning, exported-component review, malicious-file fuzzing, backup encryption, contact-volume profiling and an independent security review. Compilation and unit tests do not establish security certification.
