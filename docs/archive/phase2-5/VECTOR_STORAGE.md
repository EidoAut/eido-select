> Historical snapshot before Phase VI. Not current product or release evidence.

# Vector storage

Room schema 3 adds contact_embeddings, keyed by contactId and modelId, with modelVersion, dimensions, float BLOB, sourceHash and generatedAt. Migration 2 to 3 creates only the new table and preserves contacts, facts, profiles and interactions. Foreign-key cascade removes vectors with deleted contacts.

Vectors are 256 little-endian float32 values, validated for size and finite values. Kotlin cosine similarity avoids an external database. At 10,000 contacts the raw vectors occupy approximately 10 MB, excluding SQLite overhead. Queries load the selected model's rows. Real and demo databases remain separate. Existing migration 1 to 2 is retained.
