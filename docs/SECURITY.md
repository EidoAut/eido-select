# Security review — Phase VI

Scope: version 0.8.0 development branch. This is a source/dependency review with synthetic tests, not penetration testing or certification.

| Boundary | Threat | Implemented control and evidence |
| --- | --- | --- |
| Exported entry points | Untrusted incoming files or assistant calls | MainActivity is the file/navigation entry point; IncomingFiles accepts supported content URIs. AppFunctions uses its platform service permission and repeated consent/projection checks. No writable assistant tools exist. |
| Content URIs, QR, JSON, vCard | Oversized or malicious records | Bounded stream/image reads, strict versions/types, field/count/identifier limits, import preview and transactional commit. Interoperability and malicious-input regression tests exercise real adapters. |
| Images | Large pixel allocation, metadata leakage | Byte/pixel limits and bounded decoding; imported shared imagery is sanitized. Full backups validate decoding without silently re-encoding user media. |
| FileProvider | Private-file exposure | Provider is not exported, grants read access to a restricted share-cache path, and uses unique files. User-selected full exports intentionally include private data. |
| Room and staging | Unauthorized database access, partial restore | App-private paths, distinct real/demo files, schema 4 migrations and atomic target restore. Staging is disposable private SQLite, not an independently encrypted database. |
| Biometric lock | Unattended UI access | Device credential/biometric UI gate; no claim of root/OS compromise protection or assistant permission. AppLock tests cover hidden deferred imports. |
| Local/external assistants | Private-field leakage, stale consent, prompt injection | Independent consent, per-contact projection, read-only tools, rechecks before publication, validated bounded plans, deterministic evidence and guarded writing. |
| Model transport | Substituted/truncated weights or downgrade redirects | Fixed HTTPS artifact/revision/hash/size, no URI model import UI, no credential/non-HTTPS/nonstandard-port redirects, bounded redirect count, bounded resumable partial file, hash before atomic install and every load. |
| Native execution | Concurrency, use-after-close, runaway output | One owner dispatcher, bounded callback channel/text/tokens, fail-fast admission, cancel/await before close. Real CPU lifecycle test covers reuse and cancellation; stalled-runtime termination is not guaranteed. |
| Logs and notifications | Prompt or contact leakage | Sanitized failure categories; cleanup logs only exception class; native logs disabled; notifications contain generic task information. No crash upload or telemetry. |
| Repository and supply chain | Credentials, weights, mutable dependencies | Offline high-confidence working-tree/history scan, resolved artifact hashes, pinned CI action commits, OSV query for exact Maven versions. |

## Dependency finding and remediation

OSV identified `GHSA-xxph-c9ww-hj94` in transitive `com.google.guava:guava:33.5.0-android`. The runtime graph now strictly constrains `33.7.2-android`, the patched Android version identified by the [upstream advisory](https://github.com/google/guava/security/advisories/GHSA-xxph-c9ww-hj94). Project source has no Java ObjectInputStream/readObject entry point; the dependency was updated anyway. The corrected artifact was already cached, so no model or new model-related download occurred.

The subsequent OSV batch query returned no advisory for the 145 external resolved Maven coordinates. This is a dated database observation, not proof of absence of vulnerabilities. Bundled native subcomponents and ecosystem coverage require additional review. Cached POM license metadata is missing for javax.inject:javax.inject:1; this is explicitly tracked, not assigned an invented license. The 146th artifact is the project's domain module.

The offline hygiene scan checked 1,085 tracked paths and 1,355 historical blobs with no high-confidence pattern findings at that snapshot. Binary payloads/text above 16 MiB and unrecognized credential formats are outside its text rules. The final staged snapshot scanned 1,365 paths and 1,425 historical blobs with no findings; see the dated hygiene JSON for its scope. No secret values are printed.

## Encryption decision

Retain Android file encryption and the app sandbox for Room. Adding SQLCipher without a separately protected key and recovery lifecycle would not address a compromised unlocked process, while adding migration, performance and key-loss risks. No requirement or demonstrated threat justifies implementing it in this phase. Biometric UI locking is described accurately rather than presented as database encryption.

Full backups use platform AES-256-GCM and PBKDF2-HMAC-SHA256 with bounded authenticated framing; no custom cipher/KDF algorithm is introduced. Header/order/count/final-tag checks and staging protect atomicity, but independent protocol review remains a production prerequisite. Passwords are not persisted. A failed/cancelled export can leave an invalid incomplete destination document.

## Residual risks and response

Do not treat deletion as forensic erasure, an authorized external recipient as revocable storage, or a coroutine deadline as native termination. Low-storage, OEM process-kill, thermal pressure and hostile document-provider behavior need broader device testing. On a suspected issue, stop affected distribution, reproduce with synthetic input, preserve only version/device/error-category evidence, patch and rerun boundary tests. Never request real contact databases or passwords as default diagnostics.
