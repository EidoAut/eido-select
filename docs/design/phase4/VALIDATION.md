# Phase IV validation record

## Environment and scope

Windows local build; JDK 21.0.8; Gradle 9.3.1; Android API 37 disposable emulator. Production version 0.5.0 (code 5). No dependency, model catalog, ranking, consent, Room schema or sharing-projection changes. Physical-phone USB tethering and networking were not altered.

## Visual review log

1. Reviewed all 75 Phase III screenshots in five audit sheets and ran the existing app on the emulator.
2. Captured and reviewed 100 baseline screenshots at 320, 360, 393 and 412 dp. Repeated outlined result surfaces, provenance-heavy competencies and disconnected evidence were the principal visual issues.
3. Produced and reviewed Obsidian, Titanium and EIDO Signature studies before production implementation. Selected Signature for brand recognition and portrait-led density.
4. First actual implementation capture: the network shows three complete ordinary profiles plus the beginning of a fourth at 320 × 800, compared with two complete baseline profiles. Found stale keyboard focus on profile entry and captures during window animations. See `iteration-1/`.
5. Second iteration: route changes and query submission dismiss the keyboard; captures wait for platform animation completion. Confirmed the editor is opaque, long names and roles wrap, private notes remain in Activity, and generated/engine messages have distinct presentation. Replaced the remaining outlined query form with the shared multiline composer. See `iteration-2/`.
6. Regression review: grouped active-filter text/reset into one row to avoid multiple sibling roots inside one lazy item. Updated navigation tests to address destination semantics rather than a dashboard statistic with the same label. The final complete Android run passed 27 tests.
7. Four-width review identified a broken Spanish tab word at 320 dp. Removed default tab text padding, retained 48 dp targets and used the concise label “Áreas” after the 150% review also exposed wrapping in “Aptitudes”. Added the native keyboard Search action and exercised it before result captures. Reset the stress fixture to Overview for equivalent English/Spanish dossier views. Rebuilt and repeated all 27 Android tests successfully after these changes.

## Automated evidence

Final source revision: `51f143ddff7309b4f00e825cc7d427e3fb924bc8`. The final build completed successfully in 8m 33s. All 175 final screenshots were visually reviewed after the last Spanish tab-label correction, using the individual captures and consolidated review sheets.

| Viewport | Font scale | Visual tests | Reviewed captures |
|---|---|---|---|
| 320 × 800 dp | 100% | 3 passed | 35 |
| 360 × 800 dp | 100% | 3 passed | 35 |
| 393 × 800 dp | 100% | 3 passed | 35 |
| 412 × 800 dp | 100% | 3 passed | 35 |
| 320 × 800 dp | 150% | 3 passed | 35 |

The final review confirmed the Spanish profile tabs fit at 150%, the editor is opaque, and search results no longer retain a stale keyboard. The compound-name wrapping limitation below remains documented.

- Domain: 61 tests (35 domain, 15 intelligence, 11 product refinement), zero failures. Domain inputs were unchanged; Gradle reused the passing task output.
- Android: final complete emulator run includes the opt-in synthetic visual/dossier case; 27 tests, zero failures, zero ignored. Native model/corpus suites are excluded from this UI-only regression run.
- Earlier visual and regression runs identified selector/layout issues; those failed runs are not represented as final passing evidence.
- Debug APK/test APK and lint build: successful. Lint: zero errors, 24 non-blocking warnings (existing dependency/SDK suggestions, platform attributes, launcher monochrome variant, disk-space and KTX suggestions). No dependencies were downloaded or upgraded.
- Unsigned release AAB build: successful. ZIP inspection found no JAR signing entries. The production APK excludes the synthetic test portrait.
- Physical S110 installation: `adb install -r` succeeded; package manager reports version 0.5.0/code 5. No physical-device visual or native-model validation is claimed by this installation check. No networking commands or model downloads were performed.

Raw evidence is in [evidence/](evidence/), including test output, lint XML, build logs, domain test XML and artifact sizes/SHA-256 hashes. Local deliverables are `deliverables/EIDO-Select-0.5.0-debug.apk` and `deliverables/EIDO-Select-0.5.0-release-unsigned.aab`.

## Interpretation limits

Synthetic generated prose is supplied only by the isolated instrumentation presentation test; it does not demonstrate a new successful native-model explanation. This phase does not rerun or improve the Phase II model-quality corpus, validate Gemini integration, or claim new inference accuracy. Existing model limitations continue to apply.

The realistic portrait is fictional and test-only. Baseline comparisons retain the original silhouette fixture. Camera captures show the emulator's permission/empty state, not a new physical-camera interoperability certification. User-owned exported card designs retain their own colors and fixed image composition; the application frame and actions adopt the new system.

At 150% font scale, very long compound surnames can wrap within the compound in narrow recommendation rows; they are not ellipsized or hidden. The profile keeps the full name available. Manual TalkBack, landscape/tablet and physical-device visual certification are not part of this matrix.
