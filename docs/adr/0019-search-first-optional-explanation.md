# ADR 0019: Search first, optional generated explanation

Date: 2026-12-05
Status: Accepted for 0.9.2

## Context

The owner requested genuinely faster natural-language contact searches after a
physical two-contact demonstration took 68 seconds. An isolated repeat measured
38.265 seconds of planning, 83 milliseconds of retrieval and 45.165 seconds of
writing; the explanation failed grounding validation. Counting fewer contacts
does not remove model prefill and token-generation costs.

## Decision

Production chat completes retrieval without automatically requesting prose.
An explicit “Explain results with AI” action invokes only the writer, never the
planner, against freshly authorized results. Consent, result identity and shared
projection are rechecked before and after generation. The original constructor
keeps automatic writing for existing callers and test coverage; production chat
opts into search-first behavior explicitly.

Extend the existing deterministic query path to literal recorded skill/service
words and neutral Spanish/English request scaffolding. Require every meaningful
word to be accounted for. Reject ambiguous field names, negation, disjunction and
unrecognized qualifications to the model path. This uses the engine's existing
recorded-word matching; no embeddings, invented evidence or new ranking logic.
Literal programming clauses retain mandatory programming criteria after model
extraction instead of being mistaken for inferred complementary skills.

The planner protocol keeps the existing validated ToolRequest but permits omitted
empty/default argument fields. Its shorter instructions retain read-only tools,
untrusted-data handling, mandatory criteria and follow-up constraints. The model,
hash, CPU backend and runtime version are unchanged.

## Consequences

Recognizable queries can return without inference. Other questions still incur a
model planning pass; this is not a claim that every natural-language question is
instant. Generated explanations remain optional and can still be slow or rejected.
The UI identifies direct results separately from validated AI prose.

Measurements exclude initial model loading, use isolated synthetic storage and
must report actual samples and failures. The video query informed this change,
so it is a tuning example, not an independent holdout. Regression evidence and
physical timings are retained in `docs/engineering/latency`.
