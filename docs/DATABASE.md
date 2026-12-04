# Database — schema 4

Room 2.8.5 owns separate `eido.db` and `eido-demo.db` files. Contacts use UUIDs, bounded JSON scalar payloads and separate multivalued facts. `contact_search` is FTS4. Profile is a singleton row; interactions have UUIDs and a contact foreign key. Contact updates, facts and FTS changes share transactions. Fact/interaction foreign keys cascade on contact deletion.

Migration 1→2 adds the email index. Historical 2→3 adds the now-retired embedding table so every supported upgrade path remains reproducible. Migration 3→4 drops only `contact_embeddings`; no profile, contact, media, note, interaction, follow-up, sharing preference or consent setting is rewritten. Schemas are exported in `app/schemas`. Instrumented fixtures cover starts at versions 1, 2 and 3.

FTS input is normalized, quoted and parameterized. Mandatory criteria and provenance are checked in the domain engine. Production storage remains limited to 10,000 contacts. Backup iteration uses keyset pages of 128 identifiers and one decoded contact at a time; ordinary UI observation still materializes full records.

EIDOSEC2 restoration authenticates and validates in a separate private database before confirmation. Target clear/insert is a single transaction that rolls back on cancellation or failure. Restore revokes assistant access. Temporary staging survives neither explicit discard nor successful cleanup; stale staging is removed on a subsequent backup operation after process death. It is not a secure-erasure guarantee.

Do not use destructive migration fallback. A downgrade cannot undo schema 4 safely; recovery requires a compatible application and an authenticated backup. See [backup evidence](engineering/phase6/STREAMING_BACKUP.md).
