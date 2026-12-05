# ADR 0018: Category cards and a fresh two-contact demo

Date: 2026-12-05
Status: Accepted

## Presentation

Professional facts use a decorative category icon, a readable heading and wrapping
value tags. Emerald, blue, amber and violet distinguish categories; they never
represent confidence, verification or ranking. Text labels remain the authoritative
meaning. Padding is shared through design tokens. Tabs fill the available width at
normal font scale and retain horizontal scrolling for enlarged text.

## Demonstration data

The owner explicitly requested a fresh sample, including deletion of edited old
demo contacts. On the first curated-demo upgrade, replace every contact in the
demo repository with two fictional identities. Never pass the real repository to
this operation. Preserve the separate own-card profile. Predecode/validate the new
portraits before deleting contacts; mark completion only after both saves succeed.
An interrupted reset is retried on the next entry; normal work errors remain visible.
Subsequent launches preserve new demo edits. Explicitly enabling an empty demo
reseeds the two defaults. No production schema migration is involved.

Photos are bundled generated assets, processed on the existing IO dispatcher.
Social links are service homepages, not claims about real people. All demo access
remains subject to independent assistant consent and explicit field projection.
The larger deterministic domain corpus remains a separate test fixture.

## Video

An opt-in Android test drives actual application screens against the demo store on
an emulator. A test-only caption overlay explains the steps in Spanish. Android
records and decodes the MP4; sampled frames and metadata are retained for review.
The guide demonstrates deterministic local search, not an unmeasured model chat.
