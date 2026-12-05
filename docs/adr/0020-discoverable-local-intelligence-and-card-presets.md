# ADR 0020 — Discoverable local intelligence and reusable card designs

Status: Accepted for implementation, 2026-12-05.

## Context

The owner requested visible AI/filter choices, an optional downloadable model
with removal, a quiet automatic warmup, branded query notifications and richer
card customization. Contact shortcuts must remain icons; notes need a dedicated
button. The supplied EIDO artwork remains authoritative.

## Decision

Expose model installation and removal within the AI destination, with download
size and separate local consent. Keep the existing pinned Qwen3 manifest,
verification and cancellation pipeline. No weights are packaged in the APK.
Removal requires confirmation and explains saved conversation deletion; contact
storage is untouched. Reinstallation is an explicit voluntary download.

Automatic warmup is a bounded, best-effort process-owned operation without a
foreground service, progress banner or completion notification. It never fetches
missing weights. The operating system may kill the process while backgrounded;
a later foreground session can initialize again. Explicit queries keep the
existing foreground service and cancellation protocol. Native ownership and
cancel-before-close rules are unchanged. Notification branding contains no
contact or query data. User-initiated downloads still use foreground progress.

Both deterministic filters and AI remain visible as search routes, even when
no model is installed. No retrieval or inference prompt behavior changes.

Card presets compose the existing template/color fields. Background drawing is
shared between preview and PNG export; no new serialized field, migration or
remote artwork is needed. Selecting a preset replaces custom backdrop selection
but preserves portrait, logo, identity and sharing settings. Imported card
background images still take precedence over the decorative preset background.

## Validation and limits

Use synthetic UI/notification tests, render every preset and inspect narrow
screens and text scaling. Verify APK contents separately from model delivery.
Do not download or remove the owner's model for validation. No renewed inference
quality or throughput claim follows from presentation tests.
