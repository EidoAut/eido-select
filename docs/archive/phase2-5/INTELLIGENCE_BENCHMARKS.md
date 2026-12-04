> Historical snapshot before Phase VI. Not current product or release evidence.

# Intelligence benchmarks

No numerical performance claim follows from compilation. Diagnostics run a fixed synthetic translation prompt and export JSON: model/backend, load time, first-text latency, generation time, sampled process PSS and hardware admission information. Token throughput uses native BenchmarkInfo counters when available and is null otherwise. Sampled PSS is distinct from the process-lifetime VmHWM peak RSS. Last successful tool and end-to-end turn durations are recorded separately.

Opt-in LocalIntelligenceTest runs a real model against an in-memory synthetic contact database and writes local evidence. It does not read or alter real contacts, demo contacts or persisted consent. Downloads require instrumentation argument downloadModel=true. Distinguish online acquisition from offline inference. See validation/phase2 for actual runs.
