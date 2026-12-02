# ADR 0002: Hybrid relational storage and isolated demo

Accepted 2026-12-02. Normalize multivalued facts and interactions with foreign keys; keep scalar contact records in versioned serialized payloads with selected indexed columns. This reduces repetitive mapping in a small MVP. Full organization/skill taxonomies can be migrated later. Search text duplication is deliberate and transactionally maintained.

Use a physically separate demo database. A demo flag on individual rows could accidentally mix synthetic contacts into exports or assistant results; separate repository selection avoids that class of mistake.
