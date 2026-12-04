> Historical assessment, superseded by Phase VI. Relative references describe the original engineering folder; use Git history for that layout.

# Engineering compliance matrix

Initial audit recorded before application edits, 2026-12-03. Reference and baseline
revisions are in STANDARDS_ADOPTION.md. Severity describes risk or maintenance
impact, not an asserted exploit. Final disposition is recorded in REFACTOR_REPORT.md.

| ID | Standard | Severity | Affected files/boundary | Finding and proposed correction |
|---|---|---|---|---|
| E01 | 007,008 | High | domain/Intelligence.kt ToolRegistry; integrations/AppFunctions.kt | Final consent check does not re-read per-contact projection after suspended retrieval. Recheck returned projections and mode immediately before return; regress mid-query revocation. |
| E02 | 003,007 | High | intelligence/SemanticIndex.kt | IO pool permits native embedding calls to resume on different threads; failed initialization can leak engine; load checks size without hash. Use one owner dispatcher through close, verify model first, close even on initialization failure. |
| E03 | 007 | High | intelligence/LiteRtIntelligenceProvider.kt | Callback queue is unlimited; request token limit has no domain guard. Bound queue and accumulated characters; reject invalid generation requests. Preserve cancel/await/close ordering. |
| E04 | 003,007 | Medium | LiteRtIntelligenceProvider.kt | Capacity failure can leave INITIALIZING; failed native initialization loses handle; GPU fallback catches cancellation. Correct state/cleanup and propagate cancellation. |
| E05 | 003,008 | High | ui/NetworkViewModel.kt | Queued work resolves repository dynamically, can cross demo-mode change; busy flag outside mutex; observation cancellation not joined. Capture repository/mode, serialize lifecycle and reject stale publication. |
| E06 | 001,003 | Medium | EidoApplication.kt; ViewModels; LocalRepository.kt | Concrete repositories and embedding DAO leak upward; ViewModel constructs runtime dependencies. Add narrow storage/runtime seams and explicit DI without speculative frameworks. |
| E07 | 003,008 | Medium | integrations/IncomingFiles.kt; EidoApp.kt | Public mutable pending flow; unconditional clearing can erase a newer intent. Encapsulate state and atomically consume only the handled URI. |
| E08 | 003,008 | Medium | integrations/CardImages.kt | Export cache uses reused filename; IO ownership and retention unspecified. Use bounded private unique exports on IO with cache retention. |
| E09 | 003,008 | Medium | data/LocalRepository.kt | Observed rows and facts are not one transaction; manual saves lack directory capacity check; interaction update scans all contacts. Use consistent snapshot, capacity check and direct lookup. |
| E10 | 001,003 | Medium | Kotlin source/build files | Compressed semicolon statements, wildcard imports and oversized mixed-responsibility files impede review. Format mechanically, split cohesive domain/presentation units, gate future regressions. |
| E11 | 003 | Medium | ui/*ViewModel.kt | Boolean failures discard category; asynchronous cleanup has ad hoc scope; demo transition does not await AI cancellation. Add sanitized typed diagnostics and explicit cleanup ownership. |
| E12 | 006 | Medium | ui/DesignSystem.kt; ProfessionalComponents.kt; ProfileScreens.kt | Logo too dominant; radius/icon/elevation tokens incomplete. Add subtle framed mark, semantic tokens and consistent dossier/navigation/editor treatment. Keep user colors independent. |
| E13 | 001,003,009 | Medium | CI/build/AGENTS/docs | No formatter or Detekt gate; no pinned standards adoption or consolidated exceptions. Adapt templates, pin tool hashes, add automated validation and honest static baseline. Existing CI does exist. |
| E14 | 008 | Medium | docs/SECURITY.md, PRIVACY.md, model/dependency docs | Threat boundaries, retention, incident response and dependency risk review need consolidated operational ownership. Document limits; no legal or certification claims. |
| E15 | 009 | Medium | AppLockTest.kt / AppLock.kt | Fresh baseline active accessibility window assertion fails despite Compose lock node. Investigate actual active window before changing test or production behavior. |
| E16 | 009 | Medium | validation/docs | Coverage, TalkBack/device matrix and current external-agent validation are not established by build success. Record actual measured tests and clearly leave external validation open. |
| E17 | 003,006 | Low | ui/SettingsScreen.kt, ImageCropDialog.kt | Disclosure and crop slider semantics can better announce state/purpose. Improve without changing editing behavior. |

## Retained strengths

Domain has no Android dependency. Room uses explicit additive migrations, bounded
validated imports and transactions. Backup uses authenticated AES-GCM; production
signing keys are absent. Read-only tools restrict names/arguments; model catalog
pins hashes; inference has no cloud endpoint. Private notes/media are projected
out. Existing tests cover codecs, engine, migrations, QR, data isolation, UI and
native inference with explicit opt-in. Premium card rendering is shared by preview
and export. These are preserved, not replaced for architectural fashion.
