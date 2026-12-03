# ADR 0006: Product refinement with bounded local identity and progressive disclosure

Date: 2026-12-03. Status: accepted for feature branch; product/brand approval remains separate.

## Context

The primary product is a professional card and contact directory. Technical model controls had become prominent, interchange lost multichannel/media data, and plain backups exposed full private archives. ADR 0005 remains authoritative for AI selection and ranking.

## Decision

Retain the five navigation destinations and dark Manrope design. Use contextual sheets/menus and expandable settings, with model diagnostics behind Advanced. Keep conventional search without model installation. Use a documented provisional muted green until official green assets are supplied; never recolor the published blue logo and claim it official.

Add `CardAppearance` and bounded channels/media to the immutable contact payload, with backward-compatible defaults and no Room table migration. One renderer serves Compose bitmap preview and PNG. Photo Picker supplies temporary inputs, then bounded local decoding/re-encoding strips metadata and URI dependencies. PNG logos retain transparency. Individual sharing keys govern every media field; assistant projections strip all media/extensions.

Use libphonenumber for regional/international number identity. Selected address-book extraction and entered-number lookup require explicit READ_CONTACTS authorization. Incoming files always go through validation and confirmation. Batch import is atomic and ambiguous merge is an explicit failure.

Use AndroidX per-app locales and BiometricPrompt/device credentials. Gate UI and incoming files when locked; do not imply database encryption. Encrypt new full backups with standard AES-GCM and PBKDF2-HMAC-SHA256 using fresh random salt/nonce. Keep legacy import. Password recovery and streaming large backups are outside this bounded implementation.

Publish deterministic search results before optional writer completion. Permit a generation-free path only when the entire query is consumed by authorized recorded skills/services/languages and harmless scaffolding. Negation, geography, certification or other unrecognized requirements use the interpreter. Keep writer input small and validate against authorized facts, with explicit fallback. Incrementally refresh invalidated vectors and delete them on consent revocation.

## Consequences

The app is simpler to operate without removing technical capabilities. Media makes the existing 2 MiB archive limit more noticeable; oversized backup fails, and a future streaming format needs its own design. Fixed card artwork cannot follow system text scaling, so accessible textual details remain important. Vocabulary grounding is conservative but cannot prove arbitrary natural-language entailment. Physical measurements and quality failures must remain visible in validation reports.

## Validation-driven refinements

A complete-query command matcher routes exact owner-card/follow-up requests directly to their existing read-only tools, including after a prior search. Compound or negative requests do not match these aliases. Explicit speech clauses are rechecked against authorized language facts after model interpretation; this guard only adds constraints and does not infer nationality. It does not claim general natural-language equivalence.

CPU is the simple activation backend after a physical GPU run stalled. Advanced still exposes GPU. Native cancellation can wait indefinitely for a completion callback; isolated-process inference remains future runtime hardening. Unvalidated writer drafts are not displayed.

Settings flows use distinctUntilChanged so changing a privacy preference does not masquerade as a demo-mode change, clear import previews or cancel unrelated inference. App lock retains an authenticated session after its enable prompt, covers subordinate windows, defers asynchronous import/crop/error dialogs until unlock, and suspends the scanner while locked. Native device-credential behavior and the deferred-import gate have separate validation evidence.
