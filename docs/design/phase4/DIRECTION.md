# Phase IV — art direction

## Audit before implementation

Baseline: `218a75e`, `feature/phase-three-ui`, version 0.4.0. All 75 existing Phase III captures were reviewed in the five [audit contact sheets](audit/). The baseline was also run on the API 37 emulator using the opt-in visual test; [running capture](audit/running-v040.png). A four-width baseline matrix is retained under `before/`.

The principal problem is composition: approximately 200 dp outlined result cards, competing skill chips, oversized default actions, disconnected recommendation evidence and a generic navigation pill. At 320 dp only one complete result fits in the original 640 dp capture. Profile provenance repeats inside every competency. Large-font navigation can split words. Root-layer editor captures can include the underlying profile; final review must distinguish these capture artifacts from actual window composition.

Reference review on 2026-12-03: [EIDO](https://www.eidoautomation.com/), [Linear](https://linear.app/), [Raycast](https://www.raycast.com/), [Vercel](https://vercel.com/). Pages were visually inspected. EIDO's live computed CSS defines `--accent: #60c0e0`, `--accent-strong: #80dcff`, `--bg: #001020`, `--bg-deep: #00070c`, `--ok: #37ff8b`, `--radius: 8px`. Use its blue for interaction, retain a quieter green for positive states. Keep the original raster unmodified. Linear informs typographic hierarchy; Raycast informs integrated command controls; Vercel informs restrained geometry, without borrowing their brands.

## Alternatives produced before production edits

These are static, synthetic art-direction studies, not screenshots or evidence of working inference. Reproduce with `python docs/design/phase4/render_proposals.py` (Pillow and the repository's existing Manrope fonts).

### Obsidian
![Obsidian](proposals/obsidian.png)

Editorial monochrome, text-led results without portraits, broad negative space. Excellent readability and low visual noise, but weak differentiation from other dark professional tools. More vertical whitespace limits density. Navigation remains clear; monochrome interaction needs stronger non-color cues.

### Titanium
![Titanium](proposals/titanium.png)

Industrial workspace labels and rectangular result panels. Predictable grouping and strong hierarchy, but repeated labels and panels compete with professional identity. Good precision, adequate density, excessive administrative character for an everyday relationship tool.

### EIDO Signature — selected
![EIDO Signature](proposals/eido-signature.png)

Compact portrait-led rows, original logo with aligned SELECT, corporate blue, integrated conversation results, understated active-navigation rule. Best combination of corporate identity, useful density, recognition and professional tone. The profile uses progressive disclosure; secondary operations do not dominate identity. Accessibility must be verified in Compose: the art boards establish direction, not final font scaling or touch-target compliance. Implement adaptive content height and 48 dp actions rather than fixed mockup dimensions.

## Implementation decisions

- Manrope remains the reading face. Screen titles, professional names, roles and metadata receive explicit type scales.
- Blue is interaction; muted green is positive status. Evidence retains textual distinctions in addition to color.
- List results use separators rather than rounded outlined cards. Portraits support recognition; context is selective and expandable in the profile.
- Profile navigation separates overview, expertise and activity; private notes remain local and consent behavior is unchanged.
- User messages use a small filled surface; assistant text is editorial. A recommendation and its evidence share one visual container.
- Counts derive from real stored contacts and pending follow-ups. No invented analytical metrics.
- No domain, ranking, model, sharing-consent or database changes are part of this visual direction.
