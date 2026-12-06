> Current beta: [v0.1.0-beta.1 signing and distribution](release/v0.1.0-beta.1/SIGNING.md). No authorized distribution key is configured; the guide below is historical.

# Release guide

1. Run unit tests, instrumented tests, lint and debug/release builds. Review reports and limitations.
2. Verify version code/name, package ownership, dependencies and font licensing. Confirm all consent paths and no debug/demo auto-seeding.
3. Perform device accessibility, security, camera and upgrade testing. Review privacy wording and export handling.
4. Configure production signing externally through the owner's secure release process. No production keystore belongs in this repository. Release configuration enables R8 shrinking and default Android optimized rules.
5. Build `:app:bundleRelease` and `:app:assembleRelease`. Unsigned artifacts are preparation outputs, not Play-ready submissions.
6. Publish only after owner authorization and store/legal review. Follow GEMINI_INTEGRATION.md for the separate connected-app review.

The product must not advertise functional Gemini voice invocation until authorized end-to-end testing succeeds. Registry dispatch is validated on API 37; this does not establish support across all Android 16 devices or approval by Gemini. See TEST_RESULTS.md for the separate official testing-agent status.

## Phase VI release gate

Use branch `refactor/phase-six-engineering-hardening`, version 0.8.0 (10), Room schema 4 and the fixed Qwen manifest. Verify the debug APK separately from unsigned R8 release APK/AAB. Record SHA-256, code revision and signing state for each artifact. Never distribute debug signing as production signing.

Run the current hygiene, advisory/license inventory and static checks; preserve raw Detekt findings without regenerating the debt baseline. Execute domain tests, supported historical migrations, restore/cancellation/consent regressions, current emulator UI tests and available physical Qwen tests. Record every failure/skip and the environmental/device/model prerequisites.

Before public release, the owner must select the project license and approve branding distribution, complete third-party/native notice review, arrange production signing custody, obtain independent backup/security review and formally resolve/accept the outstanding compliance/accessibility/hardware debt. Passing CI alone cannot approve these decisions. No auto-merge, visibility change, release upload or signing credential creation is part of this phase.
