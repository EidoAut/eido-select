# Phase VII executed validation

Date: 2026-12-05. Source candidate: `c58979ec276ca6ed813b37e27f095a6f5e326ce5`.
This section is the historical first candidate. The closure pass changed source; see
[final closure evidence](closure/TEST_RESULTS.md) for subsequent revisions and results.
JDK 21.0.8, Gradle 9.3.1, SDK compile 37, build-tools 36.0.0; offline, one Gradle worker.
Disposable API 37 x86_64 emulator `emulator-5556`. Physical S110/API 33 was detected
but not modified or used for this phase's tests. No network/tethering settings changed.

## Results

| Check | Observed result |
| --- | --- |
| Domain tests | 94 discovered, 93 passed, 1 opt-in benchmark skipped, 0 failures/errors |
| Protocol regression | Evaluated response schema and responder prompt SHA-256 assertions passed |
| Debug and instrumented APK | Built successfully |
| Optimized release APK and AAB | Built successfully; distribution outputs remain unsigned |
| Android lint | 0 errors, 0 fatal, 41 warnings |
| ktlint / baseline-aware Detekt | Passed; baseline was not regenerated |
| Raw Detekt | Expected nonzero exit; 193 findings retained in evidence |
| Physical source gate | 180 files, 0 violations, no active line-length exceptions |
| Python engineering/package tests | 13 passed |
| Ruff check and formatting | Passed; 20 Python files formatted |
| Node / PowerShell syntax | Passed / 0 parser errors |
| Workflow YAML parse | Both workflows parsed; this is not GitHub execution evidence |
| Bounded working-tree/history scanner | 0 findings; 1,863 paths and 2,590 historical blobs at invocation |
| Default Android instrumentation | 79 discovered, 60 passed, 19 assumption-skipped, 0 failures; 74.159 seconds |
| Opt-in visual regression | 5 passed, 0 failures/skips; 28.394 seconds; 24 fresh PNGs |
| Optimized release installation/startup | Passed using the existing Android Debug certificate solely on the emulator |
| Optimized release navigation | Overview, Network, Scan, Search and My Card opened; no app crash observed |

## Release artifact distinction

The tested optimized APK contains R8 release code, versionName 0.1.0-beta.1/code 18,
minSdk 29/targetSdk 36 and no application-debuggable flag. It was signed with the
**existing Android Debug key only for emulator testing**. Its certificate and startup/
navigation observations are retained. It is not the authorized distributable beta.
No production signing key was generated. Owner-signed installation, final distributable
APK and SHA256SUMS remain blocked on the authorized certificate. Build-artifacts.json
records hashes of unsigned release/AAB and debug outputs; these are not release approval.

## Visual review and coverage limits

Fresh screenshot filenames were removed only from the disposable emulator before capture.
English destination/profile/card/settings states and English/Spanish long-record fixtures
were captured. Network, profile, skills, assistant, scanner, card presets, settings and
compact editor were manually inspected. The EIDO logo is preserved and its Git blob hash
matches the baseline. This is representative visual coverage, not exhaustive TalkBack,
all font scales, dark-theme/OEM or minimum-API acceptance. Raster card previews still show
small-text pixelation at this narrow emulator width. An open keyboard reduces visible
empty-state content; the automated recovery-action test passes.

## Skipped and unexecuted prerequisites

The 19 default Android skips include opt-in visual, real-model and specialist diagnostics;
the separate visual run exercises its explicitly selected classes. Native inference,
physical camera optics, Gemini invocation, OEM background killing and authorized-release
end-to-end flows were not rerun here. Historical latency/security evidence retains its
original revision and is not relabeled as this candidate's measurement. No model was
downloaded or token throughput inferred. Test counts are not coverage percentages.

The full build command and outputs, per-suite domain counts, raw instrumentation stream,
raw analyzer findings, metrics and fresh screenshots are in evidence/. ADB's OK(79)
includes skipped assumptions: it must not be reported as 79 passes.
