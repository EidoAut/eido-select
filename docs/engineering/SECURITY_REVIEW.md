> Historical engineering assessment. Current Phase VI evidence is in [phase6](phase6/IMPLEMENTATION_REPORT.md); this document is not a current release claim.

# Security and privacy review

Scope: engineering branch, local-first Android app. This is a source review and
regression exercise, not penetration testing, legal advice or certification.

## Assets and trust boundaries

| Boundary | Assets / threat | Existing and revised control |
|---|---|---|
| External content URI / QR / address-book selection | Malformed payloads, oversized images, injected text | Bounded reads, validated codecs, metadata stripping, content-only pending intents, transactional import; a newer selection is not erased by older completion. |
| Real versus demo storage | Cross-mode writes or stale UI | Separate Room files; captured repository and generation; isolated synthetic tests. |
| Local AI / vector cache | Private fields, untrusted instructions, stale permissions | Explicit independent consent, restricted read tools, projection rechecks, hash-keyed vector cache, fresh projection before embedding, pinned model hashes. |
| Native runtime | Unbounded output, lifecycle corruption | Token/prompt/schema/character/queue limits; single owner threads; initialize failure cleanup; cancel and await before close. |
| External AppFunctions | Unauthorized or stale professional data | Platform service permission, disabled default, rate limiting, mode and consent rechecks, same read-only tools. App lock is a UI gate, not a second assistant permission. |
| Shared cache / document destination | New exports replacing earlier URI contents | Unique cache paths, private FileProvider scope, bounded bytes, read grants only; user-selected full backups remain deliberately sensitive. |
| Device or filesystem compromise | Contacts, vectors, optional history | App-private storage and Android file encryption, disabled OS backup, optional credential gate; no rooted-device or forensic-erasure guarantee. |

No account, telemetry, remote inference, cloud database or new permission is added.
INTERNET remains available only to the existing explicit model-download flow. Tests
do not disable the user's network or alter USB tethering. Imported content cannot
grant consent or verified provenance. Encryption algorithms and migrations remain
unchanged; no production signing key is generated.

## Retention and deletion

Contacts/profile/interactions persist until user deletion or replacement restore.
Deleting contacts cascades dependent facts/interactions/vectors. Revoking local
consent clears vectors in both stores and optional conversation history. History is
opt-in, limited to 12 messages / 100 KB, and can be cleared; it is not training data.
Model files remain until explicit removal. Share cache pruning occurs on the next
share: retain at most 20 files, remove entries older than 24 hours, use unique paths.
The OS may evict cache earlier. An app that already copied a shared file retains its
own copy; deletion/revocation is not retroactive external erasure. Manual backups
and exports in user-selected locations are outside automatic app retention.

## Diagnostics and incident response

UI failure categories omit exception messages, prompts, record content and paths.
Native cleanup logs only the exception class. Native runtime logging remains
disabled. Benchmark exports are explicit and synthetic test outputs stay separate.
No crash-upload service is introduced.

Maintainers own incident triage: reproduce with synthetic input; preserve minimal
version/device/error-category evidence; revoke affected assistant access or stop
distribution when warranted; assess data exposure and organizational notification
obligations with qualified reviewers; patch and rerun boundary tests. Never request
real contact databases, passwords or model prompts as a default diagnostic artifact.

## Dependency review and remaining risk

Runtime dependencies are unchanged and explicitly versioned (Compose uses its
pinned BOM). Review surfaces include AndroidX/Room/CameraX/AppFunctions, Hilt,
Kotlin/coroutines/serialization, ZXing, libphonenumber and LiteRT-LM native binaries.
Model provenance/licenses/hashes remain in MODEL_LICENSES.md and ModelCatalog.
ktlint and Detekt are new development-only artifacts pinned by version and SHA-256;
the latter is a Kotlin-compatible alpha CLI and runs light analysis, not compiler
type resolution. Their binaries and the internal standards clone are not committed.

This task does not establish a current vulnerability-database clearance, complete
transitive license audit, independent cryptographic review or commercial release
approval. These remain explicit release prerequisites. Tool hash pinning protects
repeatability; it does not prove upstream software is vulnerability-free.
