# Release refinement design specification

2026-12-05. Baseline 9e6df25e9950d6379017560aa97bb2afe588cd44. Scope: presentation and interaction polish across all existing destinations; no replacement logo, new model, data migration or production publishing.

## Reference and visual direction

Retain the approved owner logo, existing Manrope typography, emerald accent and professional profile/category-card language. High-fidelity starting references are the rendered product-polish final-light/final-dark-large screenshots and card-ocr/ocr-review.png. The latest OCR review sets the form hierarchy; profile category cards set the settings/container hierarchy. Consolidate these patterns instead of adding decorative artwork.

- One page heading with a short supporting sentence; 20 dp outer gutter, 16 dp group padding, 12–16 dp corner radii, 1 dp subtle outlines.
- Contact cards remain compact, with full names and a clear navigation affordance; selection is expressed by a filled navigation indicator and semantics, not color alone.
- Profile identity gets a stronger name hierarchy and larger portrait; skills retain labeled category icons, restrained color and readable wrapping.
- Settings use icon-led grouped surfaces. Destructive controls remain confirmed and visually distinct; no permission or data behavior changes.
- Empty search/network states explain the next action and provide it. AI suggestions are actionable rows that only populate the composer. Loading/error notices remain truthful and accessible.
- Forms use appropriate email/phone/web keyboards and row-wide switch targets. Draft validation and explicit save boundaries remain unchanged.
- My card and OCR provide concise instructions; disclosure handles secondary details. Preserve every existing export, model, sharing and privacy control.

## Acceptance matrix

Review home/network/profile/assistant/card/scanner/settings and empty/error/OCR states in English light and Spanish dark at 320 dp, plus 150% font scale. Include long names and missing fields. Verify navigation, search clearing, draft cancellation, toggle semantics and suggestion selection. Run domain tests, debug/release builds, lint, baseline/raw Kotlin checks and available instrumented tests; capture actual screenshots with synthetic data. Full accessibility certification, real-world OCR accuracy and store/public-signing approval remain outside aesthetic acceptance.
