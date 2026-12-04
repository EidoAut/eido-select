# ADR 0017: Coherent professional presentation

Date: 2026-12-04
Status: Accepted for implementation

## Decision

Use a shared, system-following light/dark palette and emerald accent across the
application. Keep the owner-approved raster logo unchanged. Resolve semantic
tokens through a composition local so existing components follow the same theme;
do not alter stored card artwork or user-selected card colors.

Contact summaries display identity, occupation/company and one supporting fact.
Names wrap rather than truncate. Profiles give identity the full available width below the avatar and
offer labelled contact and private-note actions. Sharing lives in the profile menu.
Actions wrap on narrow screens. Tabs use their intrinsic label widths and scroll
horizontally. At large font sizes, contact summaries stack below the avatar to
retain the full available text width.
Absent data remains absent in browsing; editors retain their existing fields.

Assistant suggestions fill a draft and require an explicit send. Criteria are
available under an expandable search adjustment section. Results retain engine
evidence but do not repeat it below each card. The application-level task bar owns
ordinary chat progress and cancellation; diagnostic settings retain their progress.

Private notes use the existing bounded input and contact save path, only while the
app is unlocked. Cancellation performs no write. No assistant receives note data.

## Scope and consequences

System appearance controls the palette; there is no separate application theme
preference. Search ranking, mandatory evidence, model lifecycle and consent remain
unchanged. No network request or model download is added. UI consistency does not
close the independent release-readiness gates recorded for Phase VI.
