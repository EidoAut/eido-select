# Phase VI automated test report

Date: 2026-12-04. Baseline `4c545b37afeab296807a2568020e36d04e48d994`; production implementation `cd260d52649a5f7b140887873962cd994b009a74`; isolated model fixture `91eec67`. Exact binary hashes and build provenance: `evidence/artifacts.json`. Later CI/documentation commits do not change production code. Intermediate evidence is labelled explicitly.

## Environment and prerequisites

Windows 11; JDK 21.0.8; Gradle 9.3.1; compile SDK 37.0/build tools 36.0.0. Local builds used cached dependencies with `--offline`. Disposable API 37 x86_64 emulator; physical S110 Android 13/API 33 for opted-in synthetic native lifecycle and isolated model-integrity fixture only. Qwen3 0.6B INT8 was already installed and verified by pinned SHA-256; no model downloads. No tethering, USB settings or phone network changes. Emulator Settings Intelligence was temporarily disabled after its system crashes and is restored after testing.

## Executed checks

| Check | Result | Evidence |
| --- | --- | --- |
| Baseline domain | 74 passed | baseline JUnit/build logs |
| Baseline recovered emulator | 39 passed, 97.006 s | baseline Android log; original system failure retained |
| Current domain | 81 passed, 1 opt-in benchmark skipped, zero failures | seven `TEST-*.xml` files |
| JVM scalability opt-in | Passed separately, 50/100/1k/10k/50k, three runs each | `jvm-scalability.json` |
| Current debug/test/release APK/AAB build | Passed; final resource refresh 3m7s | `resource-final-build.txt` |
| Current lint | Zero errors, 36 warnings | `final-lint.xml`, `final-lint-build.txt` |
| ktlint / debt-adjusted Detekt | Passed; baseline unchanged | `final-static-analysis.txt` |
| Raw Detekt | 281 findings; expected nonzero raw gate | `final-detekt-raw.xml`, debt report |
| Emulator regression | 47 passed, 1 explicit storage-prerequisite skip, zero failures; 97.016 s | `final-regression.txt` |
| Storage benchmark | 50/100/1k/10k complete, archive up to 46,689,016 bytes | `final-storage-scalability.json` |
| Physical native lifecycle | 1 passed, 56.887 s | `final-native.txt`, `final-native-lifecycle.json` |
| Isolated physical model integrity | 1 passed, 0.042 s; three-byte input cannot replace synthetic existing file | `isolated-physical-model-storage.txt` |
| Intermediate physical interpreter corpus | 54 attempted, 53 quality passes; q07 failure retained | `intermediate-professional-corpus-refinement.json` |
| EN/ES visual matrix | 16 configurations × 2 tests; 144 synthetic PNGs | `visual/after`, `visual-matrix.txt` |
| Python gate regressions | 4 passed | `python-gates.txt` |
| Dependency audit | 145 external Maven coordinates, zero OSV advisory after Guava fix; one missing license metadata | `dependency-audit.json` |
| Repository/history hygiene | Final staged scan recorded separately; bounded patterns, not exhaustive | `hygiene.json` |
| Phone deployment | 0.8.0 (10), installed base APK matches artifact hash; test package removed | `phone-install.json` |
| Signing checks | Debug development certificate; release APK and AAB unsigned | `final-*-signature.txt` |

## Failure and recovery ledger

1. Baseline emulator Broken pipe/DeadObject system failure: retained; recovered 39-case run passed after restarting only the disposable emulator.
2. An intermediate 46-case regression had one obsolete display-name assertion (`Qwen3 0.6B · Lite`); the fixture now uses the fixed descriptor. No production behavior was changed to satisfy stale text.
3. Storage first-start BIND APPLICATION ANR coincided with heavy R8 host load. A subsequent benchmark assertion expected 10k FTS candidates, contrary to the established 1k cap; the assertion was corrected, not the search semantics.
4. Model-install fixture required more free space than the 2 GiB emulator had. The production guard correctly rejected it. The fixture now declares the prerequisite and uses a private temporary directory; it passed on the physical phone without touching installed weights.
5. A final aggregate startup again hit BIND APPLICATION ANR while release compilation competed for host resources. That failed startup is retained; the recovered run starts after compilation ends.
6. Remote CI run 47352194830 failed before build because setup-android requested the retired `tools` package. Explicit platform-tools fixes the setup.
7. Remote CI run 47352665625 reached static gates/build but emulator setup requested `android-37` instead of published `android-37.0`. The runner now uses the literal 37.0 image and corrects old avdmanager's android-0 metadata, with a 6 GiB disposable data partition.

8. Remote build run 47353242718 exposed a pre-existing locale-dependent phone-format fixture: the Spanish host accepted an unprefixed international number, while the CI region did not. The fixture now uses explicit +34, preserving the production rule that national inputs require a region. This is a test portability fix, not a relaxation of identity matching.

No failed run is relabelled as successful. A zero ADB process exit alone is not a JUnit pass; instrumentation status and assertions are inspected. Native corpus JUnit completion is not full quality acceptance.

## Scope limits

No Gemini integration validation, independent protocol audit, production signing, broad physical OEM/thermal/process-death campaign, exhaustive accessibility review or measured coverage percentage. The native test and background-service emulator test are separate; together they do not prove every physical background-inference scenario. JVM/desktop timing is not phone timing. Synthetic model tests never open real contact storage. File/provider cancellation remains cooperative when the underlying provider blocks.

## Final recovered regression and remote CI

Recovered local regression at `077e68662f1bc99ad7a10347fcd20c52eab52080`: JUnit reports OK (48 tests); instrumentation status distinguishes 47 passes and one assumption skip for emulator model-install storage. The skipped case passed separately on the phone with an isolated synthetic directory. Raw output and command duration (99.049 s) are retained. Emulator Settings Intelligence was re-enabled after capture/testing.

Remote CI outcome is recorded separately after completion; pending execution is not counted as passing.

Final resource-only cleanup `d1872e592990d91eaba8c0c8bbbe72215f457513` removes nine unused EN/ES strings, including retired model import/selection and semantic-index text. No displayed text or Kotlin production logic changes. Follow-up build/lint and targeted navigation evidence are recorded separately. Domain fixture portability correction: `7e4e66f54e7b6cabdd0855b307d35bbcfe6b0196`.

The full domain suite also passed with an explicit en-US JVM locale after the fixture correction (25 s; 81 passes, one benchmark opt-in skip). A targeted navigation rerun exposed a pre-existing assumption that My Card must be empty after visual tests; the navigation assertion now accepts the actual empty or populated card surface, without deleting fixture data or changing product behavior. Original failure is retained in `navigation-existing-profile-failed.txt`.

Targeted final navigation/backup-state regression at `d2a692cfc35be048d34bb6c58e08b5727a2422b9`: **4 passed, 17.928 s**, on the resource-cleaned APK with an existing synthetic profile. See `resource-navigation-final.txt`. The earlier 47-pass aggregate remains applicable to unchanged production Kotlin logic; the final change deletes only unused resources.
