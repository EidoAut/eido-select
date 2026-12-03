# Phase III UI/UX and brand validation — 2026-12-03

Development version **0.4.0 (4)**, branch `feature/phase-three-ui`, based on `feature/product-refinement`. Source implementation commit: `c70ec85`. No merge to main or release publication. The UI is implemented in the existing application; there are no new production dependencies, model downloads, database changes or migrations.

## Implemented

- Original published EIDO logo in reusable main/secondary header, compact editor header, adaptive launcher and splash; proportions/colors preserved. The available asset is raster, not an invented vector. Owner card exports retain their owner's identity.
- Refined centralized palette, Manrope hierarchy, subtle outlined professional cards, initials/photo avatars, wrapping skills and contextual communication actions.
- Clearable contact search, active filter/reset controls, scrollable full-height filter sheet and scoped restoration of query, sort, filter and list position after opening a profile or recreating the activity.
- Professional dossier with identity, description, competencies, sectors, availability, recorded evidence, relationship/history and explicitly private notes. Empty optional sections stay hidden. No fabricated experience/projects or new data fields.
- Separate editor with validation and explicit dirty-draft discard confirmation. Interaction registration is a separate dialog. Phone, email, web and LinkedIn actions appear only when supported by data; sharing retains selected-field projection.
- Shared result cards across overview, conventional discovery and local AI. User, generated explanation and engine/fallback messages are distinguished. Expandable evidence exposes matches, missing information and unsupported criteria. Internal ranking scores are no longer displayed as compatibility percentages. An unmet recorded criterion does not prove a person lacks an unrecorded skill.

## Executed validation

- **61 JVM tests** (35 domain, 15 intelligence, 11 refinement), zero failures. Domain code unchanged; Gradle reused passing test outputs when up-to-date.
- **26 instrumented/Compose tests** on disposable API 37 emulator, including real Room/storage/interoperability suites, navigation, app lock, new state-restoration/discard checks and both opt-in visual fixtures. No production phone data was used by these suites.
- EN/ES screenshots for 11 workflows at normal scale and again at **150%** font scale, on a **320 dp** wide emulator. Long names/company, missing photo/incomplete identity, partial/unmet evidence and a **40-skill** scrollable section were exercised. All captures contain synthetic records. [Comparison](../../screenshots/phase3/COMPARISON.md).
- Storage-independent synthetic presentation test passed on physical S110 Android 13 after the user unlocked the screen. The first attempt failed because the phone was asleep/keyguard-locked, not because of a proven rendering defect. It was retried after explicit user unlock. No private records or consent were changed; test APK removed afterward.
- Debug APK, release APK and unsigned AAB built offline from cached dependencies. Debug signing and absence of bundled weights/production signatures are checked in delivery evidence. No production signing key generated.
- Opaque text/status token contrast on the three surfaces: minimum **4.87:1**. See `contrast.json`; this is not a whole-screen accessibility audit.

The visual review corrected UTF-8 encoding of new accents/separators, made filters scrollable/full-height, shortened the search label for large fonts and removed overly strong fallback wording. Lint's initial direct-StateFlow-in-composition error was corrected with a remembered distinct Flow collected with lifecycle awareness. No lint baseline suppresses it.

## Scope and remaining limitations

The 54-query native corpus was **not rerun in this UI-only phase**. Existing phase II quality (52/54 latest observations, zero accepted generated explanations and slow complex CPU inference) remains unchanged; see [native evidence](../refinement/REPORT.md). Conversation fixtures prove presentation, not AI inference, factual entailment or successful model initialization/cancellation. The model-loading/cancel UI preserves existing callbacks; native runtime limitations remain.

No new Room migration is needed. Existing Room migration/persistence tests passed; the physical update used install-replace without uninstall/clear, but private records were not inspected to make a data-integrity claim. Photos/logos retain existing bounded local storage, backup and deletion behavior.

Unsaved editor drafts still do not survive process death or configuration recreation; this phase protects explicit cancel/back navigation. TalkBack, broad tablet/landscape coverage, Android 10 runtime and exhaustive launcher-mask/vendor splash testing remain unverified. The adaptive icon lacks an approved monochrome artwork variant. The original logo is blue; the green action accent remains explicitly provisional. Optional export branding is not added automatically. External agenda/QR interoperability and hardware biometrics retain earlier validation limits.

There is no controlled new before/after native conversation capture. The report links a historical conversation screenshot separately; new conversation/recommendation fixtures are labeled as synthetic presentation evidence. Source/component map: [design system](../../DESIGN_SYSTEM.md). Asset replacement: [brand provenance](../../BRAND_ASSETS.md). Installation: [instructions](../../INSTALLATION.md).

## Delivery evidence

The final APK was installed again on the phone after the last resource-only wording corrections, without clearing data. The physical presentation captures precede those wording corrections; final words are verified on the emulator. No second unlock was requested solely to repeat an unchanged physical layout test. See `phone-install.txt` and `physical-ui.txt`.

Final build: successful; Android Lint: **0 errors, 24 warnings** (dependency/tooling suggestions, existing storage/API advice and monochrome icon support among them). No warning is represented as a clean accessibility or security audit. An initial large-font presentation test tried to target an offscreen lazy-list node; the test was corrected to scroll to the evidence before opening it and to assert that expanded evidence is visible.

Final test harness revision: `c841ded` (test-only scrolling correction). Final normal-scale instrumentation and large-font logs are `android-tests.txt` and `large-font.txt`. Install verification confirmed versionName 0.4.0, versionCode 4, minSdk 29 and targetSdk 36. APK/AAB checksums and signing checks are recorded alongside this report; binaries stay in the local ignored deliverables directory rather than being committed to Git.
