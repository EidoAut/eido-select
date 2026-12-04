# Phase VI technical debt assessment

Date: 2026-12-04. Application source: `cd260d52649a5f7b140887873962cd994b009a74`; subsequent fixture/CI commits do not change production behavior. This is a scoped engineering review, not certification.

## Measured source debt

Raw Detekt fell from **483 to 281 findings**. Baseline-adjusted analysis and ktlint pass. `config/detekt-baseline.xml` was not regenerated. Raw categories: MagicNumber 95; MaxLineLength 62; LongMethod 44; CyclomaticComplexMethod 29; StringShouldBeRawString 17; SwallowedException 9; TooManyFunctions 7; TooGenericExceptionCaught 5; EmptyFunctionBlock 4; ReturnCount 3; MatchingDeclarationName 2; ComplexCondition 2; MayBeConstant 2. See `evidence/final-detekt-raw.xml` for exact paths/lines. Raw failure remains visible; a passing debt-adjusted gate does not erase it.

Wildcard Kotlin imports were removed throughout application/domain source and tests. The fixed model catalog, generated-file deletion, availability UI, backup limits/progress and Room backup adapter now have shared owners. No new modules or generic orchestration framework were added.

## Reviewed boundaries and decisions

| Component | Review outcome | Remaining work |
| --- | --- | --- |
| LiteRtIntelligenceProvider | One native owner, fail-fast admission, release blocks new work before cancellation, awaits native completion and closes on owner | Broader OEM/thermal/low-memory testing; native cancellation has no hard-kill guarantee |
| ModelStore / OwnedModelArtifacts | Fixed descriptor, pinned hash/size, bounded stream, HTTPS redirects, generated-cache allowlist | End-to-end interrupted HTTP/redirect fault server coverage without downloading weights |
| BackupFrames / StreamingBackup | Bounded authenticated records, header/order/final-tag checks, strict decoding, cancellation | Independent cryptographic protocol review before production |
| BackupService | IO ownership, private stage, single staging transaction, image validation, legacy bounds | Hostile/blocking document provider and OS process-kill tests |
| BackupViewModel / BackupWorkflow | Transient password, explicit replacement confirmation, consent revoke, job/disposal ownership | Additional accessibility focus/dialog and background-process restoration checks |
| RoomBackupStore / migrations | Bounded pages, atomic replace, reference checks, preserve timestamps; drop only generated vector table | Long-device runs with images at the combined capacity limits |
| EidoApp / professional surfaces | Backup orchestration extracted; model selector/vector UI removed; approved mark retained | Large Compose functions and complete private/internal KDoc still require focused incremental work |
| Search / intelligence protocol | Deterministic mandatory evidence retained; model cannot create facts; criteria editable | Ordinary UI still materializes contacts; 10k ranking remains expensive; interpreter q07 false negative |

## Priority backlog

1. Production gate: independent backup protocol/security review, project/native/model/asset distribution rights, signing custody and human approval.
2. Reliability: TalkBack, large-font interaction, OEM background/notification behavior, process death, low storage and thermal pressure across supported devices.
3. Performance: paginated UI/repository presentation and a benchmarked ranking strategy at 10k; maintain mandatory evidence semantics. Do not silently advertise 50k persisted capacity.
4. Quality: improve interpreter field classification and grounded writer acceptance with an expanded multilingual adversarial corpus. Preserve deterministic fallback and editable criteria.
5. Maintainability: shrink large UI/protocol functions only along coherent ownership boundaries; replace remaining unexplained constants, document nontrivial legacy contracts and review every swallowed exception.
6. Assurance: measured coverage report/thresholds, native transitive inventory, broader credential scanning and historical privacy redaction before public visibility. Python helper typing/style remains partial; offline safety tests cover key gate behavior.

No numerical coverage percentage, universal device support, exhaustive security audit or full standard compliance is asserted.
