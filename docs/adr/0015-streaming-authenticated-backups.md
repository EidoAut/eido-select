# ADR 0015: Bounded authenticated backup and staged restoration

Status: implemented; domain and targeted Room validation recorded in `docs/engineering/phase6/STREAMING_BACKUP.md`. Independent protocol review remains pending.

## Problem

EIDOSEC1 encrypts one materialized JSON archive with a 2 MiB plaintext limit. Raising that limit would increase both serialization and authenticated-decryption memory. Some GCM providers buffer a whole message until authentication, so wrapping one unbounded GCM message in a stream is not sufficient.

## Decision

Introduce EIDOSEC2, a versioned framed archive using the existing platform AES-256-GCM and PBKDF2-HMAC-SHA256 primitives. A random salt derives one key per archive; a random nonce prefix plus a strictly increasing frame counter produces unique per-key IVs. Header, frame length and expected position are authenticated. An authenticated final frame and exact end-of-stream check reject truncation, reordering and appended data. No compression is used; decompression bombs and path extraction are excluded. Plaintext is bounded per record and total ciphertext/record counts have explicit limits.

The first encrypted record declares bounded contact/interaction counts and profile presence. Subsequent typed records preserve user fields and media. Export iterates a consistent database snapshot rather than materializing an Archive. Restore validates authenticated records into a disposable private staging database, validates counts and references, and only then replaces the selected real/demo database in a single transaction after explicit confirmation. Wrong passwords, corruption, missing final frames, malformed records and cancellation before commit leave the target database unchanged. Neither path logs records or passwords.

Legacy EIDOSEC1 and bounded plaintext JSON remain readable through the existing bounded decoder. New exports always use version 2. UI progress reports actual records processed against authenticated totals; preparation and unknown-size work are indeterminate. Password arrays are cleared by their owner after work. Temporary staging data is removed on success/cancellation/error and stale private staging storage is cleaned on the next operation after process death.

## Alternatives and tradeoffs

A whole-file AES-GCM stream may retain unbounded plaintext in the provider. A ZIP archive adds compression/path traversal concerns without solving cryptographic buffering. A new crypto dependency could offer streaming AEAD but adds unreviewed download, compatibility and supply-chain cost. The selected framing uses vetted cryptographic primitives; it remains a protocol requiring independent security review before a production-readiness claim.

Snapshot exports may hold a database read transaction for a long user-selected destination write; cancellation and an archive size bound are necessary. Staged restore needs temporary storage proportional to archive contents, but only bounded memory. Android UI locking is not independent database encryption: staging stays in app-private storage protected by the device/app sandbox and device encryption, with explicit cleanup. A code downgrade cannot reverse a schema migration; rollback uses a supported backup and compatible app version.
