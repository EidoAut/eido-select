# Local intelligence performance — 2026-12-03

Measured on physical S110 Android 13, existing pinned Qwen3 0.6B INT8 plus EmbeddingGemma2 Text 270M. Synthetic 50-contact repository; CPU unless noted. No tokens/second or memory claims are inferred from elapsed time.

## Latest observations

`corpus-latest-combined.json` merges latest observations from three runs/revisions (54 unique cases), not a single repeated benchmark of the final binary. Quality: 52/54; accepted generated explanations: 0. Timing includes failed quality cases.

| Path | Cases | First results median (range) | End-to-end median (range) |
| --- | ---: | --- | --- |
| No generative inference | 38 | 46.5 ms (39–145) | 69 ms (59–199) |
| Model interpretation | 16 | 39.677 s (29.708–63.000) | 118.675 s (32.418–155.516) |

Last four-case run: model initialization 1.289 s, indexing 50 profiles 15.770 s. These are one-run measurements, not distributions. First-results callbacks publish verified candidates before the writer finishes. Empty results can skip writing, so model-path end-to-end times are heterogeneous.

## Before/after scope

Early refinement baseline `corpus-before-writer-compaction.json`: q01 first/full 31.766/102.419 s; q02 32.729/111.483 s. These are two observed cases before the fast path, not a paired 54-query benchmark against release 0.2.0. They show the practical benefit for those simple queries only; do not infer a universal speedup.

Intermediate evidence preserves writer compaction, removal of needless embedding calls and normalization optimization separately. Reusing compiled normalization/synonym expressions and deduplicating authorized vocabulary removed seconds of regex work. Exact simple queries and own-card/follow-up commands now bypass both embedding and generative inference. Complex queries still incur tens of seconds before results and roughly two minutes overall on this phone.

A GPU attempt stopped making progress on q05 after four completed cases; the process was stopped, not recorded as successful. Native cancellation awaits a callback and is not a guaranteed wall-clock deadline. CPU is the default for simple activation; Advanced retains GPU. No additional model download was used to mask this limitation.

Offline verification removed only the test APK INTERNET permission; phone networking/tethering remained enabled. This establishes offline inference for tested queries, not airplane-mode testing or general GPU reliability. Large-network throughput, peak memory, battery and thermal behavior remain unmeasured.
