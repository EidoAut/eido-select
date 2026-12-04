# Professional presentation refinement — 0.9.0

Date: 2026-12-04. Final source: `a59e56ebccf83794c2df0df03670180fe1100168`.
Baseline: `ee1016078d089478b8f892a6842a42bc91bf6797`.

## Delivered behavior

- Shared light/dark palette follows Android appearance, with emerald accents and
  unchanged owner-approved EIDO artwork. System bar icons follow the theme.
- Contact cards show identity, occupation/company and one supporting fact.
  Large-font cards place text below the avatar to preserve reading width.
- Profiles give names the full available width, offer labelled Contact and Add
  note actions, and move sharing into the profile menu. Missing-field prompts are
  omitted from browsing. Professional section cards remain available.
- Profile tabs keep whole labels and scroll horizontally when needed. Actions
  wrap instead of disappearing beyond the screen edge.
- Assistant welcome offers three editable draft suggestions. Criteria live under
  Adjust search. Results retain engine evidence without a second duplicate block.
  Ordinary chat uses the existing application-level background task indicator.
- Private notes use the existing bounded save path. Cancelling never saves;
  suggestions never send automatically. No domain, consent or model logic changes.

See [ADR 0017](../../adr/0017-coherent-professional-presentation.md).

## Verification

JDK 21.0.8; pinned Gradle 9.3.1; offline builds with one worker. Final domain gate,
debug APK, test APK, unsigned release APK/AAB and Android lint pass in 3m 7s.
Lint: zero errors, 36 warnings. Domain source is unchanged: cached test results
contain 81 passes and one opt-in benchmark skip. No application JVM test source
set is present.

Formatting and baseline-adjusted Detekt pass. Reviewed raw Detekt reports 274
tracked findings; the debt baseline is unchanged. Strict UTF-8 validation passes
for 127 Kotlin/XML files. English and Spanish contain 303 matching unique keys.
See `static-analysis.json`, `build-summary.json` and the retained reports.

All final UI runs below use the same source revision on an isolated API 37
emulator. Fixtures are synthetic and never imported into the owner's database.

| Configuration | Coverage | Passed | Seconds |
| --- | --- | ---: | ---: |
| Light, 320 dp, 100% font | Navigation, search restoration, editors, EN/ES profiles, criteria, note save/cancel, assistant drafts | 14 | 59.653 |
| Dark, 393 dp, 100% font | EN/ES profile browsing and presentation components | 4 | 26.392 |
| Light, 320 dp, 150% font | Spanish assistant, contact cards, note save/cancel | 3 | 14.298 |
| Light, 320 dp, 150% font | EN/ES profile tabs, long skills list and private activity | 1 | 19.819 |

The 22 final cases pass. Emulator size, density, font, night mode and app locale
were restored after capture. Visual review covered both palettes, long identities,
incomplete profiles and large text. Assistant welcome captures are actual isolated
production components; they are not evidence of a physical model conversation.

An intermediate review exposed cramped long names, a wrapped tab label at 150%,
and an invalidly encoded occupation separator. These were corrected and recaptured;
the presentation test now checks the complete occupation text. A navigation fixture
initially failed after tabs gained horizontal scrolling: it now returns through
the vertical profile before scrolling the tab strip, preserving the assertion that
private activity is reachable. The intermediate failure is retained in
`nested-scroll-fixture-failure.txt` (source `758086f`).

## Device and release scope

Version 0.9.0 (code 11) is installed on the S110 / Android 13 using `adb install -r`.
The installed base APK SHA-256 matches the local debug APK; see `phone-install.json`.
Installation preserves app data. No phone network/USB configuration was changed and
no model was downloaded. No physical-model inference was run for these UI changes.

Logo SHA-256 remains
`9d4dcf5e4ef18a381fdd5eedb422ccfd0ab424345deb4b430fa0e176fd9b32ec`.
No production signing credentials or public release were created. These are local
validation results, not a claim of remote CI success. Independent security,
licensing, signing, accessibility/OEM and other release gates remain tracked in
[Phase VI release readiness](../phase6/RELEASE_READINESS.md).

## Actual synthetic captures

| Contact list, light | Profile, light |
| --- | --- |
| ![Contact list](visual/light-320-font100/phase4-es-long-network.png) | ![Profile](visual/light-320-font100/phase4-es-dossier.png) |

| Profile, dark | Assistant welcome, dark |
| --- | --- |
| ![Dark profile](visual/dark-393-font100/phase4-es-dossier.png) | ![Dark assistant welcome](visual/dark-393-font100/presentation-assistant.png) |

[Large-text captures](visual/light-320-font150) include the Spanish assistant,
stacked contact cards, horizontally scrolling tabs and professional details.
