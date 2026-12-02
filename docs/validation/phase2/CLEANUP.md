# Unused code cleanup

Date: 2026-12-02.

Removed after reference inspection:

- Six unused localized string resources in both English and Spanish (followups, select_compare, assistant_unknown, get_started, onboarding, required_name).
- Unread draft-character state and its updates.
- Unused retrieval state, tool-count constant and unconsumed prompt-version constant.
- Duplicate unused semantic threshold/weight constants in the Android index; the domain engine remains the single source of ranking policy.
- Unused design tokens and six unused imports.
- Unused Compose preview/tooling and compatibility splash dependencies; unused BuildConfig generation.
- Android unit-test resource configuration with no app unit-test source set. JUnit is explicitly declared for the Android instrumentation tests that actually use it.

Retained active structured search, AppFunctions, model management, both installed models, the offline verification variant, SDK/toolchain caches and historical validation evidence. No phone data or networking was changed. Models, APKs and build caches remain excluded from Git.

Validation: 48 JVM tests and 12 Android instrumentation tests passed (API 37 emulator). Lint reports no unused resources, 0 errors and 18 warnings (previously 25). Debug APK/test APK and unsigned release APK/AAB compile successfully. See cleanup-build.txt and cleanup-android-tests.txt. The most recent physical AI evidence remains engine-authority-device-tests.txt (3 tests, five-case retrieval acceptance 5/5); that model evaluation was not repeated for removal of unused code.
