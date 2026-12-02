# Release guide

1. Run unit tests, instrumented tests, lint and debug/release builds. Review reports and limitations.
2. Verify version code/name, package ownership, dependencies and font licensing. Confirm all consent paths and no debug/demo auto-seeding.
3. Perform device accessibility, security, camera and upgrade testing. Review privacy wording and export handling.
4. Configure production signing externally through the owner's secure release process. No production keystore belongs in this repository. Release configuration enables R8 shrinking and default Android optimized rules.
5. Build `:app:bundleRelease` and `:app:assembleRelease`. Unsigned artifacts are preparation outputs, not Play-ready submissions.
6. Publish only after owner authorization and store/legal review. Follow GEMINI_INTEGRATION.md for the separate connected-app review.

The product must not advertise functional Gemini voice invocation until authorized end-to-end testing succeeds. Registry dispatch is validated on API 37; this does not establish support across all Android 16 devices or approval by Gemini. See TEST_RESULTS.md for the separate official testing-agent status.
