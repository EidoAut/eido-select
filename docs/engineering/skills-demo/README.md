# Expertise cards, fresh demo and usage guide — 0.9.1

## Scope and data boundary

Production implementation: `9a74f440e412ac55fadc6b91ff5e7f00404f095c`.
Recording/test refinement: `b203de68e2cd2d3e01a0004941b0995a141a7e63`.

Expertise cards now have category icons, accessible category colors, wrapping
value tags and consistent internal spacing. Profile content uses 24 dp margins.
Normal-sized profile tabs fill the available width; large text retains horizontal
scrolling. The approved EIDO logo is unchanged.

The owner explicitly requested a fresh sample even when old demo contacts were
edited. On the first eligible launch of this revision, every contact in the
isolated demo repository is replaced with exactly two fictional profiles:
Lucía Romero and Daniel Weber. Edited legacy contacts and manually added demo
contacts are included in that replacement. Real contacts and the separate own
card are not deleted. A persistent reset marker allows an interrupted replacement
to recover. Later launches preserve edits to the new sample.

Both profiles include bundled synthetic portraits, professional descriptions,
skills and example contact channels. LinkedIn and GitHub URLs point to service
homepages, not fabricated personal accounts. Portrait generation prompts and
provenance are recorded in [the asset manifest](../../../app/src/main/assets/demo/README.md).
The older domain benchmark corpus remains a test fixture, not the app's sample.

## Validation

JDK 21.0.8, Gradle 9.3.1, offline mode, one worker. See `build-summary.json`
and `build.txt` for the final domain/debug/release/AAB/lint gate (passed in 2m 54s).
Domain results: 81 passes and one opt-in benchmark skip, reused unchanged tests.
Android lint: zero errors and 36 warnings. No production
signing credentials were generated. Compilation is not physical-model validation.

Ktlint and baseline-adjusted Detekt pass. Raw Detekt reports 274 tracked findings;
the baseline was not regenerated. None belongs to the new demo/card/video files.
Strict UTF-8 reads passed for 134 Kotlin/XML source files.

| Isolated API 37 emulator configuration | Passed cases |
| --- | ---: |
| Light, 320 dp, normal text: navigation, profiles, notes, assistant drafts, demo reset/recovery, sharing regressions | 20 |
| Dark, 393 dp, normal text: profiles and presentation components | 4 |
| Light, 320 dp, 150% text: presentation components | 3 |
| Light, 320 dp, 150% text: long profiles, skills and tabs | 1 |

The 28 regression cases pass. The guide interaction and actual MP4 decoding add
two opt-in checks. Captures in `visual/` cover long identities, both palettes and
large text. Fixtures are isolated from the owner's contacts.

An initial emulator streamed install timed out before tests ran. Only the owned
Eido_API37 emulator process was restarted; the first restart needed the correct
workspace SDK root. A later redundant install failed between large-text runs;
the already installed identical APK completed the remaining profile test directly.
No ADB server restart, phone connection change or data wipe was used. The initial
emulator diagnostic is retained in `emulator-install-issue.txt`.

## Guide and phone

[Spanish usage video](../../demos/EIDO-Select-guia-es.mp4) is native Android screen
recording, with test-only Spanish captions and no audio. It demonstrates the
contact list, profile, category cards, adding a private note, deterministic search,
the search engine screen and the personal-card entry point. It does not claim a
local-model conversation. `video.json`, interaction/decoder logs and decoded
frames retain the actual artifact evidence. The first recording was reviewed and
its initial screen setup was moved before recording; frame review now requests
the closest decoded frame instead of only a nearby keyframe.

Version 0.9.1 (code 12) was installed with `adb install -r` on the S110 / Android 13
and launched. The installed base APK SHA-256 matches the local debug APK; see
`phone-install.json`. Real phone contacts were not inspected. No model downloads,
network/tethering changes or physical-model tests were performed.

Independent release gates remain in
[Phase VI release readiness](../phase6/RELEASE_READINESS.md); this report does not
claim certification, production signing or remote CI success.
