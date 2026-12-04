# Single-model stage

The fixed Qwen3 0.6B INT8 manifest preserves revision, size and SHA-256 from the 0.7.0 baseline. Embedding runtime, vector arithmetic/cache adapter and semantic ranking inputs are removed. UI no longer lists engines, tiers or backend choices. Local consent is required before download/activation; revocation releases the engine after native completion. CPU remains the normal backend.

Schema 4 drops only the generated embedding table. Migration fixtures from schemas 1, 2 and 3 preserve full contact/profile payloads, notes, image bytes, custom colors, sharing selections, facts, IDs, interactions and FTS. Version 1 is reconstructed from exported version 2 minus the email index, matching the original migration. Cleanup is restricted to fixed obsolete generated artifact names in private app directories, does not follow directory symlinks, preserves Qwen and unrelated files, and is idempotent.

## Observed validation

- Domain suite after removing vector-only cases: 72 tests, no failures.
- Debug/test APK stage build: passed in 2m50s.
- Three migration cases, cleanup isolation and model-integrity case: 5 passed in 4.574s on API 37 emulator.
- The first compilation failed on a heterogeneous test SQL argument array; explicit `Array<Any>` corrected the fixture typing. It did not affect production storage.
- A startup review found that the initial no-consent observer could cancel cleanup when cleanup reused the inference operation job. Cleanup now runs through the separate IO refresh path and reports failures. This final observer adjustment will be included in the next full build/UI regression gate.

No model was downloaded. No user database or physical-device model was used in these emulator tests. Production readiness remains unasserted.
