# Remediation validation

Implementation: `4a6811f123310976efedc1fa76bb2de34aadeaca` on `codex/audit-remediation`.
Evidence-only follow-up commit does not change application sources. Date: 2026-12-08.
Windows 11, JDK 21.0.8, Gradle 9.3.1, owned API37 x86_64 emulator `Eido_API37` / `emulator-5556`.
The physical phone was never targeted. No model or OCR data downloaded.

## Executed locally

| Check | Observed result |
| --- | --- |
| `:domain:test` | 95 passed, 1 opt-in benchmark skipped, 0 failures |
| `:app:assembleDebug :app:assembleDebugAndroidTest :app:lintDebug :app:assembleRelease :app:bundleRelease` | Passed; unsigned distribution preparation only |
| `python scripts/check_kotlin.py` after formatting | ktlint and baseline Detekt passed |
| `python scripts/check_kotlin.py --raw` | Expected nonzero raw gate: 186 tracked-debt findings reviewed; baseline unchanged |
| `python scripts/check_source.py` | 190 tracked first-party files, 0 violations |
| `python scripts/check_documentation.py` | 158 Kotlin / 25 Python files, 0 missing contracts |
| Ruff check and format check | Passed, 25 files formatted |
| `python -m unittest discover -s scripts -p 'test_*.py'` | 18 passed |
| `python scripts/check_repository.py --history` | 0 configured-pattern findings; not a full secret audit |
| `python scripts/check_release_metadata.py` | Prepared 1.0.1/code20; published download stays 1.0.0 |
| Direct AndroidJUnitRunner full suite | 66 passed, 20 explicit prerequisite skips, 0 failures (86 discovered) |
| Scanner geometry/actions at 200% font | 1 passed; square width-driven preview and reachable import actions |
| Dark 320 dp / 150% font visual walkthrough | 3 passed; synthetic fixtures only |
| `scripts/smoke_release.py` exercised against debug APK | Installation, startup and all five navigation routes passed; actual signed-release invocation belongs to future authorized distribution |
| Resolved dependency inventory and OSV | 146 external Maven components; no returned advisories; 2 explicitly missing POM license metadata entries retained |
| GitHub settings GET verification | Required checks/admin protection, private security reporting and signing reviewer verified |

Full Android execution: `adb -s emulator-5556 shell am instrument -w -r com.eido.select.test/androidx.test.runner.AndroidJUnitRunner`.
Visual execution additionally sets `-e releaseVisual true -e class com.eido.select.ReleaseRefinementTest`.
The test runner reports `OK (86 tests)` including 20 assumption skips; this record distinguishes actual passes.
Skips cover optional model/writer, hardware-specific integrations and opt-in visual/benchmark scenarios; no native quality claim is inferred.

The first full run had list-restoration and CameraX failures. They were fixed; isolated retests and the subsequent full suite passed. Earlier lint's rotation constant and unbaselined formatting/complexity findings were corrected rather than accepted into the debt baseline.

## Remote validation

[Pull request #3](https://github.com/EidoAut/eido-select/pull/3) exposes the exact head revision and its three required checks: build, instrumented API29 and instrumented API37. The Actions result for that head is authoritative; this static report does not predeclare a pending remote job successful. No release workflow was dispatched.

## Limits and retained evidence

See REPORT.md for each finding's remaining physical acceptance criteria. These results do not establish optical QR/OCR success, native-model latency/quality, exhaustive 10,000-image-contact memory bounds, TalkBack acceptance or legal/security certification. Current release privacy text is prepared in source; the historical 1.0.0 asset is not replaced.

The automated scanner screenshot captures initial binding; scanner-active-font150.png separately records the bound emulator camera and guide after scrolling. The camera scene is an emulator scene, not an optical contact-card test. PNGs contain only isolated synthetic fixtures. Text logs normalize line endings for repository readability. Artifact hashes are listed in evidence-manifest.json.

## CI follow-up: first-action initialization race

On head 9fba9693f6da1f0c2ce518e7ed51672c1b1d4890, API37 passed but API29 timed out in PhaseThreeUiTest.seed before demo mode became active. An operation issued before the first settings emission captured generation zero and could be silently discarded when initialization advanced the generation. The fix waits for the initial selected-store snapshot before capturing an early operation, while preserving captured-store ownership for later operations. A new immediate-save regression protects this boundary; the original API29 test is retained unchanged. Final CI results remain attached to the PR's current head.
