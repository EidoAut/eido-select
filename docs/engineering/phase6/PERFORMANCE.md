# Phase VI performance measurements

Date: 2026-12-04. All contact data and prompts are synthetic. No new weights were downloaded. Timings are observations, not SLAs. Application implementation is `cd260d52649a5f7b140887873962cd994b009a74`; later fixture/CI/docs commits do not change production code. Intermediate corpus evidence is explicitly distinguished below.

## Physical native lifecycle

S110, Android 13 / API 33, CPU backend, LiteRT-LM 0.20.0, installed Qwen3 0.6B INT8 (613,722,264 bytes), SHA-256 `c5f39b4191926786c3e6668b62af4d6eb15248dfc7a5348252a9b406f33f2108`. Test opens no contact database. First process load includes a verified model hash; warm reload follows release in the same process, not a reboot-cold cache state.

| Observation | Measured result |
| --- | --- |
| First load including integrity check / native load | 2,576 / 1,389 ms |
| Warm reload including integrity check / native load | 2,373 / 1,374 ms |
| First text, five short generations | 6,118–6,384 ms |
| Total short generation | 8,417–9,432 ms |
| Native reported decode rate | 2.13–2.17 tokens/s |
| Sampled peak process PSS / RSS | 1,878,612 / 2,044,696 KiB |
| Process PSS after release | 157,523 KiB |
| Cancel and await completion after first text | 541 ms |
| Concurrent second request | Rejected; subsequent generation succeeds |

Memory is sampled every 250 ms and may miss shorter peaks. Decode rate comes from runtime metrics, not invented from text length. Hash verification contributes to wall time. These measurements do not prove thermal endurance, full-background service behavior with inference, all OEMs or a hard cancellation deadline. Raw evidence: `final-native-lifecycle.json`, `final-native.txt`.

## Desktop pure deterministic engine

Windows 11, JDK 21.0.8+9-LTS. Three measured runs per size; excludes Room, Compose and inference. Heap is used heap after a run, not peak or retained memory. Production capacity remains 10,000 contacts; 50,000 is an isolated engine experiment.

| Contacts | Median ms | Min ms | Max ms | Used heap after run, bytes |
| --- | ---: | ---: | ---: | ---: |
| 50 | 26.62 | 23.41 | 65.54 | 11699088 |
| 100 | 37.30 | 18.78 | 50.91 | 15868936 |
| 1000 | 187.31 | 133.38 | 212.39 | 24017976 |
| 10000 | 622.38 | 594.02 | 1559.33 | 214352336 |
| 50000 | 2986.26 | 2870.39 | 3366.72 | 198592400 |

## Disk-backed emulator storage

Disposable API 37 x86_64 emulator, synthetic 4,000-character notes, three private fixture databases per size. Each database is deleted in `finally`. One observation per size, no statistical stability claim. FTS returns at most 1,000 candidate IDs; materialize-and-rank evaluates the complete fixture. Staging includes authenticated decode into a single private transaction; target restore uses a separate atomic transaction. This benchmark measures the storage/codec path, not hostile document-provider latency or media-heavy maximum capacity.

| Contacts | Import ms | FTS ms | Materialize + rank ms | Export ms | Archive bytes | Authenticate + stage ms | Atomic restore ms | PSS after run KiB |
| --- | ---: | ---: | ---: | ---: | ---: | ---: | ---: | ---: |
| 50 | 715 | 7 | 193 | 1382 | 233463 | 1661 | 414 | 121259 |
| 100 | 497 | 1 | 106 | 1608 | 466814 | 2069 | 706 | 122433 |
| 1000 | 3783 | 4 | 680 | 2875 | 4668015 | 6714 | 6248 | 130256 |
| 10000 | 39247 | 6 | 8304 | 15199 | 46689016 | 54304 | 58575 | 85533 |

The earlier staging measurement performed one transaction per record: 1,000 contacts took 10,988 ms. The revised single private staging transaction measured 6,714 ms in this run. This is a useful directional observation, not a controlled statistical speedup claim. The 10k archive exceeds the old 2 MiB limit without materializing the whole encrypted archive in memory. Long operation times and complete UI contact materialization remain debt.

The first benchmark startup failed with BIND APPLICATION ANR while R8 competed for host resources. A subsequent fixture incorrectly expected 10k FTS IDs despite the existing 1k cap; the assertion was corrected without changing search semantics. The completed storage run passed its benchmark but a separate model-install test failed because emulator free storage was below the model-plus-reserve prerequisite. That test now has an explicit prerequisite and isolated directory; it passed separately on the physical phone. These failures remain in evidence.

## Interpreter quality

An intermediate Phase VI APK based on `b79e5d6` plus uncommitted lifecycle/refactor work completed the 54-query synthetic CPU corpus: **53/54 quality cases passed**. It is not labelled as the final source revision. Current code retains that planner/prompt behavior; final lifecycle validation is separate. Case q07 classifies Android as SERVICE instead of SKILL in an Android/Kotlin query, producing a conservative false negative. Mandatory evidence was not relaxed. JUnit completion is not a quality pass for all cases. Historical writer acceptance is not reclassified as current writer validation; broader writer quality remains a release limitation.

Raw data and exact scopes are in `evidence/`. No emulator result is presented as phone search latency, and no maximum supported capacity is inferred from the 50k pure-engine experiment.
