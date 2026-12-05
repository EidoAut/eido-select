# ADR 0022 — Auditable beta preparation

Date: 2026-12-05. Status: implemented engineering changes; distribution approval pending.

## Context

Phase VII uses standards commit `42be6f8fcef9eb77df7e3df012d7934520dd5470`.
The baseline audit was committed before application changes. No license grant or
production signing credential has been authorized. Existing private development
version 0.12.0 has versionCode 17.

## Decisions

* Start the public candidate series at versionName 0.1.0-beta.1, versionCode 18.
  Keep Room schema 4, storage names, model catalog and exchange formats unchanged.
* Put ViewModel ownership in presentation, image primitives in media, repository
  selection in data, dispatcher contracts in execution and native cleanup in intelligence.
  Composition modules now wire these owners; no new business-rule abstraction is added.
* Extract navigation, search inputs, contact summary, result rendering and import/phone
  dialogs from oversized UI files without moving their saved-state ownership.
* Preserve corporate ownership without an unapproved SPDX license. Preserve third-party notices.
* Enforce physical source lines separately from ktlint. Four exact prompt/schema lines
  retain byte-hashed exceptions in config/source-exceptions.json. This is a declared
  deviation from the requested absolute 120-character limit, pending owner acceptance.
* Keep the existing Detekt baseline byte-for-byte. Scoped suppressions document cohesive
  Compose controls, exhaustive label mapping, migration fixtures, terminal cleanup and
  explicit protocol delimiters; raw counts must be interpreted with these suppressions.
* Build unsigned release output locally. Distribution requires an externally authorized
  certificate; the packaging tool rejects debug certificates, wrong identities and weights.
  Existing debug signing may be used solely to exercise optimized release code on a
  disposable emulator, never to produce the distributable beta artifact.
* The manual workflow creates only a draft pre-release after quality and signed-APK
  startup checks. Protected-environment approval must be configured by the owner;
  its presence in YAML is not proof that GitHub protection has been configured.

## Consequences and rollback

The owner retains control of signing, licensing, repository visibility and publication.
The feature branch is reviewed without automatic merging. No device databases are migrated
or cleared by this work. Code rollback does not require a schema rollback. Installing a
lower Android versionCode or a different signer is a separate owner-managed operation;
never uninstall a user's app to work around that restriction.

Documentation and broad legacy complexity are still reviewed debt, not certification.
See docs/validation for executed evidence and remaining gates.
