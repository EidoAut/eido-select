# Phase VII closure validation

Date: 2026-12-05. Final application source: `20f3ab7adfba5db750ac75eae6c26ba6ffb04d7a`.
The following evidence commit adds reports only. JDK 21.0.8, Gradle 9.3.1, compile API 37,
build-tools 36.0.0. Local Gradle runs used offline mode and one worker. Disposable
API 37 emulator only; no physical phone, tethering settings or production storage changed.

| Check | Observed result |
| --- | --- |
| Domain regression | 93 passed, 1 opt-in benchmark skipped, no failure |
| ktlint / baseline-aware Detekt | Passed; original baseline retained |
| Raw Detekt review | 191 findings, down from 269 before Phase VII; debt retained and reviewed in REVIEW.md |
| Source conventions | 183 files, zero overlong lines or missing headers |
| Documentation gate | 154 Kotlin and 22 Python files, zero missing contracts; five parser regressions passed |
| Python packaging/gate regressions | 14 passed |
| Android lint | Zero errors/fatal, 41 warnings |
| Closure default instrumentation (c3878d7) | 60 passed, 19 opt-in skips, no failure; instrumented.txt |
| Final large-font/dark UI | 8 passed, no skips/failures; dark-large-fixed/, 24.384 s |
| Native OCR, explicitly opted in | 2 passed, no skips/failures; ocr-opt-in.txt, 1.019 s |
| Bounded repository/history scan | No findings; 2,049 paths / 2,850 historical blobs at invocation |

## Evidence interpretation

`dark-large/` is the earlier rendering that exposed clipped scanner controls and a wrapped
navigation label despite passing older assertions. `dark-large-fixed/` is the corrected
rendering at 320 dp width, 150% font scale and dark theme. The scanner content scrolls and
its import actions now meet the shared 48 dp minimum, asserted after scrolling into view.
Navigation retains full accessibility labels while truncating visible labels on narrow screens.

OCR used already staged, verified English/Spanish weights in emulator-owned `files/ocr-test`.
No model was downloaded. The explicit `ocr=true` opt-in fails if its files are missing or
invalid; general CI records this native recognition test as skipped without that opt-in.
Corrupt-file rejection remains in the general suite. AppFunctions integration requires API36;
its skip on API29 is a platform prerequisite, not evidence that Android10 supports AppFunctions.
No new physical local-LLM or Gemini acceptance is asserted.

## CI and release scope

GitHub validation exercises the full default suite on API29 and API37 plus builds, lint,
domain tests, documentation, dependency/OSV and repository checks. See the latest PR checks
for the exact evidence-commit run; a local build is not reported as a successful GitHub run.
Runs 47522534894 and 47524553290 retain the initial infrastructure/prerequisite failures;
REVIEW.md records their causes and corrections. No failing assertion was weakened.

No production key was generated, no release was published, and main was not merged.
Independent backup-security review, owner licensing/signing decisions, camera optics,
OEM background behavior and human TalkBack acceptance remain external public-release gates.
This branch is not a claim of full EIDO certification or public-distribution approval.

## Final package and release smoke

The optimized APK installs and cold-starts on the isolated API37 emulator without an
observed app crash (`release-smoke/startup.json`, `screen.png`). Only the pre-existing
Android Debug certificate was used to make this local test copy installable. It is not
a distribution artifact and is not committed. Unsigned APK/AAB hashes and sizes are in
`artifacts.json`; their third-party notice integrity and absence of bundled optional
weights were verified by the packaging guard. No signing key was created.

Final debug/test APK build passed (13 s after the touch-size correction). Domain tests,
optimized release APK/AAB and lint completed successfully (3 min 6 s; release-build.txt).
Ruff check/format passed for all 22 Python files. Baseline-aware ktlint/Detekt passed after
the final scanner edit. Original debt baseline was not regenerated.

The corrected recreation regression passed three separate local invocations on API37
(13.122 s, 11.111 s, 10.979 s; recreation-1/2/3.txt). Test APK compilation and ktlint /
baseline-aware Detekt passed. This is supplementary evidence, not an API29 claim.
Application source and the APK/AAB evidence above remain at 20f3ab7; the subsequent
commit changes only synchronization in the test and these review records.
