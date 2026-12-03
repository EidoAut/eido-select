# Measured performance and reliability

Physical S110, Android 13/API 33, installed Qwen3 0.6B INT8 and EmbeddingGemma2 text 270M, CPU. Synthetic in-memory storage only; no downloads and no connection changes. These are individual runs, not controlled thermal benchmarks or production throughput guarantees.

| Measurement | Baseline | Refined |
| --- | ---: | ---: |
| Retrieval/tool cases passed | 52/54 | 53/54 |
| Model load (ms) | 1381 | 1309 |
| Synthetic index (ms) | 16580 | 16142 |
| Median first results (ms) | 64.0 | 68.0 |
| Median end-to-end (ms) | 105.0 | 110.0 |
| Complete JUnit run (s) | 1735.566 | 1223.086 |
| Accepted explanations / nonempty writer attempts | 0/11 | 1/11 |

Thirty-eight cases in each run used quick deterministic paths. Aggregate medians therefore must not be presented as native-generation speed. The one-contact writer diagnostic took 43.352 seconds and passed grounding; the integrated corpus remains the more representative writing assessment. No unmeasured token throughput, peak RAM, energy, startup or frame percentile is claimed.

The full refined corpus used APK SHA-256 `5fde788644c934aa6ffe43da4fce09b12a9be752f11b6e250250dbd3e5464870`. Later changes carry the actual search request with recommendations, centralize the unchanged 200-character requirement limit, and refine UI/lifecycle tests and navigation constants. Final APK hashes are recorded separately. The complete native corpus was not repeated for those changes.
