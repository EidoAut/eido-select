> Historical snapshot before Phase VI. Not current product or release evidence.

# Local RAG

The planner distinguishes explicit requirements from inferred preferences. Domain tools retrieve and rank authorized data. The response prompt includes at most five contacts with bounded structured facts, excluding free descriptions, never the entire network. Unknown data is not filled by the model.

Reference IDs are validated against the returned set. Structured cards and relevance scores come from deterministic results and cannot be overwritten by prose. Free-form explanation accuracy still requires model evaluation: reference validation cannot prove every natural-language assertion. Relevance is not a probability of success.

Local ranking is anchored to the original user objective rather than a model-substituted query. Model-inferred skills absent from that objective become preferences. Explicit ordinal exclusion/comparison follow-ups are resolved from previous candidate IDs. Empty retrieval skips generation. These guards and the subsequent engine-authority policy have now been physically evaluated: see validation/phase2/REPORT.md.
