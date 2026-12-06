# Phase VII security and privacy audit

Source baseline: 08654e567134700d30002bd482aa47476115ba1b. Scope: authorized local source, cached dependency inventory, public vulnerability metadata and isolated synthetic tests. No production data was exported. No penetration-testing or legal-compliance certification is claimed.

| Boundary | Review and evidence | Residual risk |
| --- | --- | --- |
| Android permissions | CAMERA for QR/OCR, READ_CONTACTS for explicit import/lookup, USE_BIOMETRIC, INTERNET for voluntary fixed-weight downloads, POST_NOTIFICATIONS, WAKE_LOCK and foreground special-use service for user tasks | OEM/OS behavior and release store policy need independent review |
| Exported components | MainActivity accepts content URIs; IncomingFiles defers processing until unlocked. AppFunctions requires platform binding permission; FileProvider is non-exported with explicit URI grants to cards cache | External provider hostility and actual Gemini invocation are not fully validated |
| Storage | Separate real/demo Room databases, schema 4, explicit historical migrations; backup disabled in manifest and extraction rules | Sandbox/device encryption is not independent database encryption; root/unlocked-process compromise outside guarantee |
| Biometric lock | Device credential/biometric UI gate relocks on stop, hides subordinate dialogs and protects window capture when enabled | Does not authorize external assistants; does not encrypt the database |
| Import/QR/OCR | Bounded bytes/pixels/records, explicit review before save, metadata stripping, synthetic fixtures, no photo upload | Physical camera quality and malicious-provider exhaustive testing incomplete |
| Export/backup | User-selected destination, encrypted authenticated backup, staged validation and atomic transaction, passwords not persisted | Independent cryptographic protocol review pending; failed writes can leave incomplete destination files |
| Assistant | Independent revocable consent, field projection before ranking, fresh authorization before publication, read-only tools, grounded output checks | Small model can fail/abstain; no calibrated confidence or correctness guarantee |
| Native ownership | Single owner thread, bounded admission/output; cancel and await before close | Native callback stalls cannot be forcibly terminated safely in-process |
| Transport | Fixed HTTPS weight URLs, pinned hashes/sizes, bounded redirects/timeouts; no prompt/contact transport | TLS/CDN availability; update requires reviewed catalog |
| Logs | Sanitized errors and generic notifications; no telemetry/crash uploads | Exhaustive OEM/native-log assurance not established |
| Repository | High-confidence working-tree/history scan records no findings | Binary/large-text/unrecognized secret formats are outside scanner coverage |

## Dependency and license review

Current resolved Maven inventory: 146 external coordinates. OSV batch query completed with no reported vulnerable coordinates; timestamp and artifacts in evidence/dependency-audit.json. This does not cover every bundled native component or prove vulnerability absence. Cached POM license metadata is missing for tesseract4android 4.9.0 and javax.inject 1; retain their provenance and verify notices separately before public distribution. Runtime versions remain pinned; no dependency update is justified merely by age.

No distribution key is configured in the project. Only debug signing has been used locally. Do not generate a production key or substitute debug signing for owner authorization. No project MIT license has been approved. User authorization covers preparing a beta and draft distribution, not public repository visibility or final publication.

## Findings and follow-up

High: VII-01, VII-02, VII-10. Medium: VII-08, VII-09. No confirmed Critical finding in this scoped review. Release authorization must explicitly evaluate these remaining gates. On a confirmed incident, stop affected distribution, preserve minimal sanitized evidence, rotate compromised credentials, repair and rerun boundary tests; do not request real contact databases as routine diagnostics.
