# ADR 0018 — Evidence-bound explanations and recoverable interaction state

Date: 2026-12-08. Status: implemented on codex/audit-remediation; validation tracked separately.

## Context

The complete audit of 48e345e46a76045b6453abcb1f9acbabf2f854cc reproduced lost drafts, incorrect import choices and cross-person prose accepted by a global vocabulary guard. Other findings covered scan geometry, transfer lifetime, memory and distribution gates.

## Decisions

- The optional local writer selects ordered per-contact fact indexes. The application resolves those indexes under their owner and renders the associated literals. Arbitrary generated prose is not displayed as verified evidence. Invalid selections fall back to the existing deterministic result presentation. Planner, ranking and revocable consent remain separate.
- Editor drafts retain raw dates/facts and full media in an app-private atomic checkpoint outside Android backup. Only editor identity enters navigation saved state. IO runs off main; failed checkpoint writes are visible. A checkpoint is recovery state, not a committed contact. Save closes only after the operation-specific success callback. Explicit discard and successful save erase the checkpoint. A sudden kill can lose edits newer than the last completed checkpoint; no synchronous main-thread storage is introduced.
- QR preview is square and width-driven. CameraX preview and analysis share a square viewport; the drawn and decoded centered guide share one fraction. Unsupported codes produce no success haptic and scanning continues. Hardware optical behavior still requires device acceptance.
- Downloads are user-owned resumable work without the inference ten-minute deadline. Native initialization and queries retain the deadline. Cancellation preserves a bounded partial; Remove deletes it. A full pinned hash is mandatory before load. Stable/volatile capability checks precede download and native initialization, respectively.
- Schema 5 adds a media-free search-summary payload. Migration iterates one original row at a time and leaves authoritative payloads untouched. Search/list observation avoids full images; visible avatars and detail load one full record on IO. Text matching remains exhaustive to preserve synonym/mandatory-evidence parity. Physical image-rich heap/jank measurements remain acceptance work; this is not a claim that arbitrary 10,000-record datasets fit every phone.
- Import preview and commit share one planner; commit recomputes under the transaction. Add-only skips existing identities, ambiguous matches are skipped, within-batch matches are simulated, and accepted changes are atomic with capacity validation. Counts are visible before and after confirmation.
- Backup destination selection precedes password input. Only non-secret URI/operation state survives recreation; abandoning a newly created document attempts deletion and reports failure.
- Release metadata has one source. Prepared 1.0.1/code20 is distinct from published 1.0.0; the live download stays valid until publication. GitHub enforces existing checks and PR integration on main, prevents force push/deletion and requires owner approval for distribution signing. A single maintainer can approve their deployment; independent review is not falsely claimed.

## Standards and existing debt

Applicable project-adopted controls reference EIDO standards 2.1.0 Draft at 42be6f8fcef9eb77df7e3df012d7934520dd5470. No certification is claimed or private text reproduced. The Detekt baseline is unchanged. The existing large EidoApp navigation owner moved behind a media-loader provider; its existing size/complexity debt is explicitly suppressed at the moved function, not silently added to a regenerated baseline.

## Acceptance

See docs/audit/2026-12-08/remediation for actual source revision, commands and results. Model/OCR downloads and physical-user storage are excluded from engineering tests. Synthetic adapters establish boundary behavior, not native model quality or throughput. A new release, signing or main merge is outside this change request.

## Additional verified compatibility defect

The API37 emulator exposed dynamic-range profile 8192, causing CameraX 1.5.1 to throw during binding. Google confirms this affects Android17 devices exposing newer profiles and fixes it in 1.5.2: https://issuetracker.google.com/issues/519796838. All three direct CameraX dependencies are pinned to 1.5.2; the camera boundary also reports unsupported vendor failures instead of crashing. Only build dependencies are fetched; no model download is involved.
