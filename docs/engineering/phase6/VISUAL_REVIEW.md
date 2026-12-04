# Phase VI visual regression review

Actual Compose screenshots, synthetic fixtures only. Baseline revision `4c545b37afeab296807a2568020e36d04e48d994`; current production implementation `cd260d52649a5f7b140887873962cd994b009a74`. No physical-phone contact screenshots were collected or committed.

## Executed matrix

16 configurations: English and Spanish × 320/360/393/412 dp × font scale 1.0/1.5, height 852 dp. Each configuration runs two fixture tests and captures nine actual production component states: evidence matrix, comparison, insights, editable criteria, background AI task, backup preparing/progress/failure/completed. Total: 32 fixture test executions and 144 PNGs. Each directory includes its configuration and JUnit output. Components are captured from the synchronized Compose root, avoiding a stale system compositor frame. Emulator geometry/density/font scale are reset by the capture script.

Representative images were visually inspected at 320 dp/150% (English backup progress and evidence; Spanish storage failure), 393 dp/100% (before/after evidence and Spanish background task), and 412 dp/150% (Spanish comparison). Text wraps, progress/close/cancel remain legible, and evidence categories retain their hierarchy. The comparison intentionally scrolls horizontally; its viewport shows partial adjacent columns. Long pages scroll vertically. A viewport screenshot does not prove every off-screen control is reachable or TalkBack order is correct.

## Before / after: preserved evidence presentation

| Baseline 393 dp / 100% | Phase VI 393 dp / 100% |
| --- | --- |
| ![Before evidence](visual/before-393-font100/phase5-matrix.png) | ![After evidence](visual/after/en/393-font100/phase5-matrix.png) |

The approved cards, spacing and evidence terminology are intentionally preserved; Phase VI is not a new art direction. No fabricated redesign comparison is implied.

## New operation feedback and scale checks

| English 320 dp / 150% | Spanish 320 dp / 150% |
| --- | --- |
| ![Actual backup progress](visual/after/en/320-font150/phase6-progress.png) | ![Storage failure](visual/after/es/320-font150/phase6-failure.png) |

| Spanish background AI task | Spanish comparison at large font |
| --- | --- |
| ![Background task](visual/after/es/393-font100/phase5-background-task.png) | ![Comparison](visual/after/es/412-font150/phase5-comparison.png) |

The emerald logo is unchanged: SHA-256 `9d4dcf5e4ef18a381fdd5eedb422ccfd0ab424345deb4b430fa0e176fd9b32ec`. Android 12+ splash now references the approved launcher asset. No image generation, replacement branding or network asset fetching was used.

## Limits

The matrix mounts production components with controlled states; it does not pretend to execute a real 1,000-record export for every image. Real storage/cipher behavior has separate tests. Full navigation, state restoration and background notification behavior have separate emulator regression evidence. TalkBack, contrast instrumentation, every OEM, all font scales, landscape/tablet behavior and physical-device background inference remain explicit follow-up checks.

## Full application navigation captures

The recovered regression also captured 22 synthetic EN/ES application screens in `visual/full-app-after/` at the emulator default 320×640 viewport. Settings and intelligence screens were visually inspected: the approved header remains, no model selector is exposed, and conventional results remain available while local AI is inactive. These captures complement the component matrix, not a physical-device usability study.

| Settings | Conventional intelligence results |
| --- | --- |
| ![Settings](visual/full-app-after/refinement-en-settings.png) | ![Intelligence](visual/full-app-after/refinement-es-intelligence.png) |
