> Historical snapshot before Phase VI. Not current product or release evidence.

# Database

SQLite via Room 2.8.5; schema version 3. Schema snapshots are exported into `app/schemas`. UUID strings identify contacts and interactions.

| Table | Responsibility |
| --- | --- |
| contacts | Primary UUID, indexed name/email and serialized scalar contact record |
| facts | Normalized multivalued professional attributes, composite contact/field/value key, provenance |
| contact_search | FTS4 normalized public professional text, maintained transactionally |
| profile | Single local owner profile |
| contact_embeddings | Versioned local embedding payload and authorized-content hash |
| interactions | UUID, contact foreign key, kind, summary, timestamp |

Foreign keys cascade facts and interactions when a contact is deleted. Fact field/value and interaction contact ID are indexed. Contact upsert, facts replacement and FTS replacement occur in one transaction. Explicit deletion also removes the FTS row. Structured search never accepts arbitrary SQL. FTS operands are normalized into quoted tokens and bound as a parameter.

The scalar JSON record avoids dozens of low-value tables in this MVP; facts are removed from that payload to prevent duplication. Name/email are duplicated intentionally for indexed lookup. Company is currently a contact attribute, not a managed organization entity. Follow-up is a nullable date on the contact, not a task queue. Opportunities are interaction records, not a pipeline. This is a documented deviation from the proposed fully normalized enterprise schema.

Migration 1 → 2 adds the email index without deleting data. The instrumented migration test constructs the previous SQL layout, inserts a record and opens it through Room migration and schema validation. No destructive migration fallback is configured. Version 1 was an internal foundation schema, never distributed.

Backups use a transaction snapshot. Restore validates the entire archive and references before replacing data within a transaction. Foreign-key failures roll back. Restore disables per-contact assistant visibility. Real and demo databases are distinct files and never unioned.

For new columns/tables: increment version, write explicit Migration, export schema and add a real migration test. For scalar JSON changes: add backward-compatible defaults or an explicit payload migration; never silently repurpose fields.

Migration 2 → 3 adds the embedding table. Version 0.3.0 retains schema 3: media/style/channels are additive JSON payload fields with defaults. Instrumented tests load a pre-refinement payload and round-trip the rich profile. Image bytes remain private bounded base64 data, not gallery URIs. Batch import preflights all entries and commits all or none.
