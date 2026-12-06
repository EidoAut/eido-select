# Phase VII baseline test results

Source `08654e567134700d30002bd482aa47476115ba1b`. JDK 21.0.8, Gradle 9.3.1, SDK 37.0 / Build Tools 36.0.0, offline single-worker builds. API 37 x86_64 disposable emulator. Phone S110 Android 13 available, but not used for production-data tests.

- Debug APK, instrumented APK, unsigned release APK, AAB and lint: successful (`evidence/baseline-build.txt`).
- Domain tests explicitly rerun: 93 discovered, **92 passed, 1 opt-in benchmark skipped**, zero failures/errors (`evidence/baseline-domain.txt`).
- Default instrumentation: 79 discovered, **60 passed, 19 assumption-skipped**, zero failures, 63.677 seconds (`evidence/baseline-instrumented.txt` and command/revision JSON). JUnit's OK(79) includes skipped tests; it is not 79 passes.
- ktlint and baseline-adjusted Detekt pass. Raw Detekt: **269 findings** (`evidence/baseline-detekt.txt`); debt baseline unchanged.
- Android lint: **0 errors, 41 warnings**. Physical source scan: 163 files, 18,795 lines, 112 lines over 120, 163 missing corporate headers; see baseline-metrics.json.
- Public OSV metadata query: 146 Maven coordinates, no returned advisories, two missing cached license metadata records. Native subcomponent/legal scope remains incomplete.
- Working-tree/history high-confidence repository scan: no findings within documented scanner scope.

Visual opt-in captures and result are recorded separately in baseline-visual.txt. No new model throughput, latency, physical camera or distribution-signed release evidence is inferred from this baseline. Prior measurements remain attached to their original revisions.

One evidence-copy command initially requested a nonexistent detekt-raw.txt filename; the analyzer writes detekt.txt even in raw mode. The actual raw output and XML were then copied without rerunning or suppressing findings. This was an evidence collection error, not a test failure.

Fresh visual run: 4 passed, zero skipped/failed, 28.939-second class sequence (see baseline-visual-fresh.txt for exact duration); prior screenshot files were removed from the disposable emulator first to prevent stale capture reuse. The screenshots directory contains only files produced by this run.
