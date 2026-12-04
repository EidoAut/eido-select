> Historical snapshot before Phase VI. Not current product or release evidence.

# Model evaluation

The professional query corpus targets isolated DemoData or synthetic fixtures. A stored evaluation set is not a passed model evaluation. Report deterministic JVM tests, Android integration, generative quality and performance separately. Evaluate tools, mandatory constraints, candidate validity and factual explanations rather than exact prose.

Qwen3 is the initial lightweight candidate because a public, hash-verifiable CPU/GPU artifact exists. It is not the production default until real quality measurements justify that decision. Gemma 4 is an optional Advanced candidate, not an automatic download or presumed improvement. Gemma 3/FunctionGemma/Llama require separate access, artifact and intent-quality assessment.

Outstanding acceptance is recorded in validation reports. No runtime stub is used in production. Test doubles are confined to tests.

## Actual device results

Qwen3 0.6B INT8 ran on CPU and GPU; EmbeddingGemma 2 Text 270M ran on CPU. No other model was executed. Gemma 4 remains catalog-only: the user declined its 2.59 GB download over mobile data.

The initial expanded five-case synthetic professional evaluation passed two cases and failed three: ordinal comparison, unsupported nuclear capability and retrofit retrieval. See `validation/phase2/professional-evaluation-initial.json`. Reference validation alone accepted an unsupported claim, so it is not a factuality guarantee. New objective anchoring, ordinal handling, description exclusion and inferred-skill guards have JVM coverage but have NOT been rerun with the physical model because ADB authorization was lost. The 54-query corpus is not a completed evaluation. The UI explicitly labels local AI experimental.

The subsequent authorized physical rerun installed the latest normal APK and improved expanded acceptance to 4/5. The unsupported nuclear-capability case still failed; basic inference/conversation/cancellation and real semantic indexing passed. See validation/phase2/REPORT.md and professional-evaluation-updated.json. USB authorization is no longer the blocker; factual quality remains unresolved.

After ADR 0005, the physical five-case retrieval/tool gate passes 5/5 and all three real-model tests pass. One nonempty result used the verified-results fallback after explanation rejection. This closes the specific nuclear false-positive regression, not general factuality or the 54-query quality gate. See the engine-authority evidence in validation/phase2.
