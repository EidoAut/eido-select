# Card editing refinement — 0.5.1

User feedback: repeated provenance suffixes were visually noisy, the owner-card form had too many visible fields, and photo selection was hard to discover.

- Profile evidence now groups values under localized verified/self-reported headings.
- Owner-card essentials are name, role, company, email and phone. Description, website and LinkedIn move to an optional section; existing stored values remain intact.
- Add/Change/Remove photo is visible below the preview. An explicit adjacent toggle controls inclusion in the shared card. A private thumbnail remains visible even when sharing is disabled.

The existing picker, image sanitization and crop flow remain unchanged. No data migration, model or networking change.

## Validation

Offline domain test task reused the passing 61-test output. Debug APK, instrumentation APK and lint build succeeded in 2 minutes. Lint: 0 errors, 24 existing warnings. The emulator regression run passed 28 tests in 75.285 seconds, including a new check that collapsed optional values survive saving. Native model suites were excluded.

Reviewed actual 360 dp captures below. The photo-picker interaction was not exercised end-to-end with a physical photo in this run. Physical S110 installation succeeded with `adb install -r`, preserving app data and USB tethering.

![Compact owner editor](compact-card-editor.png)

![Spanish provenance disclosure](es-provenance.png)

![English provenance disclosure](en-provenance.png)
