# Search latency — 0.9.2

## Revisions and scope

Implementation: `d558082be1c493995e5343966bcdd830d99143ef`.
Baseline production behavior: 0.9.1 (`9a74f44`, unchanged by later recording-only
commits). The baseline test used the installed 0.9.1 APK, SHA-256
`af853fb42d5390829492c55a734b280eecf83a6068bb03b906d57e60c54dfb79`.

See [ADR 0019](../../adr/0019-search-first-optional-explanation.md). The app now
returns engine results without automatically running the writer. An explicit
localized action can request an explanation without repeating interpretation.
Known literal skill/service words and neutral request phrasing use a conservative
deterministic path. Unknown clauses, ambiguous fields, negation and disjunction
remain interpreter work. Existing conversation context is still interpreted;
the fast-path measurements below start a new conversation.

The model/runtime/backend are unchanged: Qwen3 0.6B INT8, pinned SHA-256 in each
report, LiteRT-LM 0.20.0, CPU on S110 / Android 13. No model or tool downloads,
remote inference, network/tethering changes, production signing or data reset.

## Physical measurements

Each final row is one fresh-process query against an in-memory Room repository
containing only the two bundled fictional profiles. Model loading/integrity
verification and fixture setup happen before the query timer. These are sample
measurements, not percentiles, cold-app startup measurements or a large benchmark.
The video query informed optimization and is explicitly a tuning example.

| Query / case | Query time | Native generations | Expected result |
| --- | ---: | ---: | --- |
| Baseline: “Necesito alguien que programe PLC y hable español” | 86,425 ms | 2 | Lucía Romero |
| Same query, final | 112 ms | 0 | Lucía Romero |
| English equivalent | 112 ms | 0 | Lucía Romero |
| Fanuc programmer speaking German | 112 ms | 0 | Daniel Weber |
| “Recomiéndame una persona para programar PLC que hable español” | 23,597 ms | 1 | Lucía Romero |
| Nuclear reactor designer | 23,424 ms | 1 | No match |
| Modernize an old industrial machine | 28,453 ms | 1 | Lucía Romero |

All six final query result checks pass. The literal programming clause remains
mandatory in the interpreted PLC query; the explicit speech clause independently
retains Spanish. `*-test.txt` contains actual Android test output; each final JSON
contains source revision, APK hash, extracted plan, result names and measured
native stage counters. No unmeasured token throughput is asserted.

Baseline breakdown: planner **38,265 ms**, retrieval **83 ms**, writer **45,165 ms**.
The writer's prose failed grounding validation and was discarded. This explains
why reducing the number of contacts alone did not remove the wait. The faster
literal queries bypass inference; this is not a claim that the neural model itself
became hundreds of times faster. Model-required questions still take roughly
23–29 seconds on this hardware. Optional explanations can remain slow or fail
validation; they are never substituted with fabricated generated prose.

## Verification

JDK 21.0.8 / Gradle 9.3.1, offline, one worker. Domain tests, debug/test APKs,
unsigned release APK/AAB and lint pass in **3m 36s**. Domain: **87 passes, one
opt-in benchmark skip**, zero failures. Android UI/regression selection: **14
passes**, 31.998 seconds, on isolated API 37 emulator storage. It includes
navigation, presentation, background notification lifecycle, demo migration and
cross-mode storage/sharing protections. Compilation alone does not establish
physical-model or accessibility validation.

New domain checks cover multilingual literal queries, retained language criteria,
unknown qualifiers and disjunction, ambiguous field vocabulary, optional writing
without another planner call, revoked consent and data changes during generation.
The physical latency test never opens the owner's databases or changes consent.
The optional explanation button was not manually exercised on the owner's screen;
its writer path and permission boundaries are covered by domain tests.

Ktlint and baseline-adjusted Detekt pass. Reviewed raw Detekt: **273 findings**;
the existing debt baseline is unchanged. Pinned dependencies and model files are
unchanged. An initial profiling test had a non-void JUnit signature and did not
execute; it was corrected before the retained baseline run. Intermediate static
findings were fixed without adding baseline debt.

The physical compatibility acceptance test also passes all five retrieval cases
(three matches, ordinal exclusion/comparison, missing mandatory language, no
nuclear expertise and inferred modernization), with zero contact mutations. This
legacy test intentionally retains automatic writing to exercise that API path;
its generated explanations were rejected and its 70–75 second two-pass cases are
not measurements of the new production search-first mode. See `acceptance.json`
and `acceptance-test.txt`.

Version **0.9.2 (13)** is installed on the phone and its base APK hash matches
the final debug artifact. The installed version/hash and final build/lint evidence are recorded alongside
this report. Existing independent production release gates remain in
[Phase VI](../phase6/RELEASE_READINESS.md); no certification or remote CI success
is claimed.
