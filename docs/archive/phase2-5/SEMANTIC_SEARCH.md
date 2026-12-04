> Historical snapshot before Phase VI. Not current product or release evidence.

# Semantic search

SemanticIndex uses the independent LiteRT-LM EmbeddingEngine with EmbeddingGemma 2 Text 270M, CPU, normalized 256-dimensional float vectors. Profile text contains authorized role, company and structured facts. Free descriptions and private notes are excluded: the initial adversarial evaluation demonstrated that descriptions could contaminate retrieval.

The index is optional. Changes to shared professional projections invalidate vectors; deletion cascades in Room. Source hashes are checked at retrieval, so stale data cannot contribute. Only missing/changed projections are embedded during synchronization. Manual rebuild is cancellable and reports progress. Inference/storage runs off the main thread.

Ranking combines deterministic evidence with cosine similarity at an initial 0.65 threshold and 25% semantic weight. These are engineering defaults, not calibrated quality claims. Mandatory requirements execute first and cannot be replaced by semantic similarity. Unknown mandatory evidence excludes the contact. Conventional full-text search remains independent of model installation.

For local assistant queries, semantic similarity alone cannot admit a candidate without lexical evidence for the original objective; it only contributes to ranking eligible contacts. This stricter policy reduces paraphrase recall and is not a universal guarantee of factuality. See ADR 0005.
