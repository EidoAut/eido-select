# Phase V validation record

## Scope and provenance

Base revision: `b8fca23a2f877ef0af2ab0b25bad6fc88c2b42ae` (0.6.0). Changes are isolated on `feature/phase-five-professional-intelligence`, version 0.7.0 / code 9. Pinned engineering standards: `f2b3c8b0d372b2f844d14db91ab7f5a802f8d577`; adoption is not certification. Final source and artifact hashes are recorded in the accompanying evidence manifest.

JDK 21.0.8, Gradle 9.3.1, cached Android SDK. All builds used `--offline`; analysis tools were already pinned and cached. No models were downloaded. The physical S110 remained connected through its original tethering/USB setup. No production signing keys were generated.

## Observed checks

- Domain: 74 JVM tests passed. `:app:testDebugUnitTest` has no source and is not counted as additional tests.
- Android: the complete pre-logo suite passed 39 tests in 225.74 seconds after correcting two test issues. This includes migrations, projections/consent, bounded imports/images, cropping, navigation, criterion edits and foreground notification lifecycle through Activity recreation.
- Native CPU: baseline 52/54 and refined 53/54 retrieval/tool checks; generated explanations accepted 0/11 and 1/11 nonempty attempts. See [performance and reliability](PERFORMANCE.md), raw synthetic reports and APK provenance. This is not a full native validation of the final cosmetic build.
- Physical notification: Android reported EIDO notification 702 on `local_intelligence_results`, importance HIGH, private visibility and generic finished text. The phone relocked before foreground task-bar inspection. Audible delivery, screen-on visual state and startup latency were not measured.
- Default ktlint/Detekt passed. The debt baseline was not regenerated. Raw findings are archived separately and reviewed below.

## Raw analysis review

The starting raw Detekt report contained 488 findings. The intermediate report also contained 488, but category-level comparison exposed two new occurrences of the existing navigation index. These were replaced with a named shared constant, including older equivalent usages. Subsequent raw output contained 483 findings. New task/session, professional analysis, criteria and timeline components did not introduce raw findings. The raw checkstyle formatter produced an empty XML despite console findings; the console report is the evidence, not that empty XML. Existing wildcard imports, long methods/protocol strings, broad catches and legacy constants remain tracked debt. The committed baseline is unchanged.

## Failures and rejected evidence

- The first complete Android run had two failures: asynchronous notification removal was asserted too early; a provenance selector matched four category buttons. A bounded removal wait and unique category accessibility labels corrected these without removing assertions.
- Initial 320 dp/font 150% baseline fixture preparation timed out; those screenshots were rejected.
- A system-compositor screenshot captured an old loading frame despite settled Compose semantics. That batch was rejected and component capture changed to the synchronized Compose root. Route screenshots and component screenshots are labelled separately.
- Concurrent Gradle invocations caused an intermediate file lock. Subsequent builds were serialized. Lint traversal also stalled during an interrupted working-tree validation; only identified build processes were stopped, never ADB or networking. Final checks are recorded independently from these incomplete attempts.

## Acceptance boundaries

Manual TalkBack/switch access, reduced-motion use, Android 10 device testing, measured branch coverage, large-database thermal/energy/peak-memory benchmarks, OEM process-kill recovery and production foreground-service store approval are not established by these checks. Direct AppFunctions registry tests are not Gemini acceptance; the physical API 33 phone cannot provide AppFunctions. The optional graph is a synthetic standalone study, not a shipped feature. No real contact screenshots or data are published.

## Delivery cutoff requested by the owner

The owner explicitly requested immediate installation and Git delivery before leaving. The final debug and instrumented-test APKs compiled successfully in 3 minutes, including the new supplied logo and synchronized root-capture code. ADB installed 0.7.0 (9) successfully on S110 and launched MainActivity. The final APK hash is in `evidence/delivery.json`.

The 39-test run and route screenshots precede the final logo, named navigation constant and screenshot-capture adjustment. The earlier debug/release APK/AAB build passed in 5m27s; lint passed with 0 errors and 34 warnings. The later combined rebuild was interrupted during lint traversal and is not a pass. Final full instrumented rerun, final release/lint rebuild, synchronized visual matrix, launcher-mask visual inspection and current AppFunctions registry smoke remain pending. No final release artifact is presented as validated. These are explicit delivery exceptions, not suppressed findings.

Final source revision: `7a0250b7ee1c35d93110c4fa27f6e361e8f81350`. Final ktlint and baseline-adjusted Detekt both passed after the logo/capture changes. The raw archived report is from the preceding navigation-constant revision; the baseline file was never modified.
