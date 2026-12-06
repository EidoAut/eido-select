# Phase VII refactoring plan

This plan is recorded with the completed baseline audit before application source edits. Preserve contacts, IDs, schema 4, interchange formats, settings, consent, EIDO artwork, Android 29+ compatibility and the sole conversational model. No new dependencies or weight downloads.

1. Record standards adoption and source policy. Add accurate ownership/purpose/responsibility headers to first-party code; do not relicense third-party/generated wrapper files. Add a tested source inventory/gate for physical line lengths and headers. Record literal exceptions narrowly.
2. Separate presentation lifecycle from native adapters and reusable local media from feature integrations. Extract cohesive navigation, profile import/phone dialogs and diagnostics components; avoid generic interfaces without a real boundary. Keep serialized names and Hilt ownership stable.
3. Review KDoc, private helper contracts, one-statement layout and semantic spacing. Remove proven unused imports/resources. Preserve cohesive Compose functions where splitting would obscure behavior, but report remaining complexity debt without expanding its baseline.
4. Configure versionName 0.1.0-beta.1 with versionCode 18 (strictly above installed 17 despite the public semantic-name reset). Prepare unsigned R8 artifact and fail-closed external signing/package workflow. No production key generation, debug-key substitution, main merge or final publication.
5. Run domain, instrumentation, migration/backup/consent/native-lifecycle regression, builds, lint, raw analysis and visual matrix. Compare exact revisions and metrics. Validate a signed release only when an authorized key exists; otherwise document this blocker and provide the complete owner procedure.
6. Prepare release notes, installation, known issues, privacy and third-party notices, checksum generation and draft pre-release workflow. Push only the requested feature branch for review. Keep public release blocked on signing, licensing and release evidence.

## Acceptance and regression mapping

| Risk | Existing checks / planned verification |
| --- | --- |
| Data/format change | Domain codec tests, ContactInteropTest, StorageIntegrationTest, PhaseSixMigrationTest, StreamingRestoreTest, BackupCompatibilityTest |
| Consent/privacy regression | AssistantIntegrationTest, EngineeringRegressionTest, AppLockTest, domain intelligence/grounding tests |
| Native lifetime regression | NativeLifecycleTest with cached weights and isolated data when available; provider source review |
| Navigation/UI drift | NavigationTest, PresentationTest, ReleaseRefinementTest, PhaseFourVisualTest; actual EN/ES/light/dark/large-text captures |
| False release success | Negative packaging/signing configuration tests; artifact certificate/version/hash verification |
| Source conventions silently waived | Explicit line/header report, raw Detekt, callable and logical-group review; final unresolved control list |

Rollback is a source revert before publication; schema and data remain unchanged. A future signed beta cannot overwrite an existing debug installation with a different certificate: use encrypted backup/export and explicit owner-directed migration; never uninstall the user's app automatically.
