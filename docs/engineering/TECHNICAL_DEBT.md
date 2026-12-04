> Historical engineering assessment. Current Phase VI evidence is in [phase6](phase6/IMPLEMENTATION_REPORT.md); this document is not a current release claim.

# Remaining technical debt and exceptions

Status: explicit review backlog, not certification or blanket acceptance. Maintainer
review of this PR is required. No exception authorizes weakening privacy invariants.

| Priority / owner | Item | Disposition and next verification |
|---|---|---|
| High / AI maintainer | Small-model interpretation and writing quality | Existing evaluations are imperfect; conservative grounded fallback remains essential. Fresh device results are reported separately. Do not equate retrieval success with validated generated prose or expand mandatory evidence using similarity. |
| High / release owner | Independent security and dependency review | No current vulnerability-database clearance or complete transitive license audit. Perform these before production distribution; native inference binaries deserve particular attention. |
| Medium / Android maintainer | Detekt complexity/style backlog | The checked-in baseline records reviewed remaining findings, including legacy wildcard imports, numeric literals, long protocol strings, parsers and Compose functions. CI rejects new findings relative to it. Run `--raw` to expose all findings; zero baseline-adjusted findings is not a clean raw scan. Do not regenerate automatically. |
| Medium / Android maintainer | Light-mode analysis | Detekt 2.0.0-alpha.7 matches Kotlin 2.4.21 but uses standalone light analysis. Compiler type-dependent rules do not run. The tested JDK is 21; no claim that its Gradle plugin supports this build. Reassess a stable compatible CLI before upgrading. |
| Medium / UI maintainer | Remaining presentation coordination | EidoApp still coordinates document pickers, backup dialogs and navigation. ProfileEditor remains a substantial form. Destinations/dossiers were separated; a full state reducer should follow actual new workflow needs, with process-recreation tests. |
| Medium / UI maintainer | Editor drafts across process death | Existing unsaved card/editor drafts are not guaranteed across process death or configuration recreation. Avoid placing large inline image data in saved-instance Bundles. A bounded private draft store needs its own retention/privacy design. |
| Medium / accessibility owner | Assistive technology matrix | Labels, roles, touch dimensions, large-font screenshots and Compose checks are not a full TalkBack/switch-access or WCAG audit. Test real screen readers, keyboard focus, contrast with user-selected card colors and Android 10/current devices. |
| Medium / AI maintainer | Native callback failure and memory pressure | Native cancellation awaits completion before close. A broken runtime that never reports completion can delay cleanup; force-close would be unsafe. Expand low-memory, thermal, repeated cancellation and OEM/backend testing. |
| Medium / test owner | Measured critical-path coverage | Regression tests cover critical invariants, but no coverage percentage was measured. Do not claim the standard's critical-code coverage target is met. Add measured branch coverage and malicious-input fuzzing before a release claim. |
| Medium / integration owner | Gemini / external assistants | Direct methods and OS registry dispatch are separate from approved Gemini invocation. Physical Android 13 lacks AppFunctions. Production agent compatibility/approval remains an external prerequisite. |
| Medium / build owner | Android lint and deprecated APIs | Existing toolchain/SDK-update, KTX, storage-space and launcher suggestions remain visible. Review actual final warning counts in REFACTOR_REPORT.md. Preserve tested behavior while planning Compose state-based text and slider migration. |
| Low / build owner | Workflow action tags | Existing GitHub Actions use major-version tags. Pin reviewed action commit SHAs in a dedicated supply-chain update and establish an update process. |
| Low / maintainers | Formatting exceptions | ktlint allows Compose token PascalCase, legacy wildcard imports and long protocol strings. Detekt still reports wildcard/line-length debt. New boundary code should use explicit imports and readable statements. |
| Low / privacy owner | Share-cache retention | Cleanup runs on subsequent sharing or OS cache eviction, not on a background 24-hour timer. At most 20 generated files remain after each share. Previously copied external files cannot be recalled. |

Numerical findings and baseline-adjusted check results belong in REFACTOR_REPORT.md
with the exact source revision. Length/complexity triggers warrant review, not
splitting cohesive validation into opaque wrappers solely to lower a score.

Phase V delivery evidence and owner-authorized deferred checks are recorded in [Phase V validation](../design/phase5/VALIDATION.md). Native writing remains experimental (1/11 accepted nonempty writer attempts); deterministic search remains authoritative. Background work requires notification permission, respects revocable local consent, and cannot survive arbitrary process termination.
