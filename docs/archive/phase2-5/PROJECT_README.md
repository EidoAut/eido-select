> Historical pre-Phase-VI README.

<p align="center"><img src="docs/assets/eido-project-banner.svg" alt="EIDO Select — EIDO Automation" width="100%"></p>

# EIDO Select

**Personal Professional Intelligence System** · *Your network. Your leverage.*

**Maintained by [EIDO Automation](https://github.com/EidoAut).**

Native Android, local-first professional networking. Kotlin, Jetpack Compose, Room/SQLite, Hilt, Flow and DataStore. No account, advertising, telemetry, mandatory subscription or remote database. INTERNET is used only for voluntary model downloads; inference and contact processing stay local.

## Phase V — Professional intelligence / 0.7.0

Work is isolated on `feature/phase-five-professional-intelligence`, based on the reviewed 0.6.0 engineering revision. The repository remains private; this branch is not merged into `main` and is not a production release.

- Editable interpreted search criteria executed by the authorized deterministic engine.
- Professional competency matrix with verified, self-reported, unknown and unsupported evidence.
- Side-by-side comparison of two to five selected contacts, with shared rows and criterion coverage counts.
- Local network distributions and missing-data counts, excluding archived contacts.
- Preserved personal card customization, sharing controls, image gestures and Android interoperability.
- Automatic loading of installed AI after local consent, global task progress, background work and private completion notifications.
- Owner-supplied emerald EIDO Select icon and app header.

[Design proposals and visual gallery](../../design/phase5/README.md) · [Architecture decision](../../adr/0012-professional-evidence-surfaces.md)

![Selected Phase V design proposal — synthetic, not an app screenshot](../../design/phase5/proposals/signature-command.png)

## Run

Open this directory in Android Studio with JDK 21. Install Android SDK Platform 37.0 and Build Tools 36.0.0. Set `sdk.dir` in an untracked `local.properties`, or set `ANDROID_HOME`.

```powershell
$env:JAVA_HOME = 'C:\path\to\jdk-21'
./gradlew.bat :domain:test :app:assembleDebug :app:lintDebug
adb -s emulator-5554 install -r app/build/outputs/apk/debug/app-debug.apk
```

```sh
export JAVA_HOME=/path/to/jdk-21
chmod +x gradlew
./gradlew :domain:test :app:assembleDebug :app:lintDebug
```

Android 10 (API 29) is the minimum. Target SDK is 36; compile SDK 37 is required by current AppFunctions. The debug APK is signed with the standard development key. No production key is generated. See [Build guide](../../BUILD_GUIDE.md).

## Product

- Optional EIDO Intelligence: LiteRT-LM 0.20.0, local chat, validated read-only tools, bounded conversational state and model manager. See [local intelligence](../../LOCAL_INTELLIGENCE.md), [model management](../../MODEL_MANAGEMENT.md), [compatibility](../../MODEL_COMPATIBILITY.md), [evaluation](../../MODEL_EVALUATION.md) and [benchmarks](../../INTELLIGENCE_BENCHMARKS.md). No model weights are bundled. Conventional search remains available without a model.

- Five destinations: Overview, Network, Scan, Intelligence, My Card.
- Professional profile and contacts with professional facts, tags, field sharing, private notes, interactions, archive and follow-up dates.
- Local QR scanner, vCard/MECARD/EIDO JSON preview, duplicate detection and confirmed merge.
- Three customizable card templates, optional photo/logo/background, QR, native sharing, enriched JSON, vCard and shared PNG renderer.
- Local deterministic recommendations, mandatory filters and evidence status.
- Room persistence and FTS index; password-encrypted backup and legacy JSON restore and shared-field CSV export through Storage Access Framework.
- Optional 50-profile demonstration in a **different database**. Disable it in Settings to return to real data.
- Seven read-only AppFunctions; consent and per-contact field projection precede assistant ranking.
- Official per-app English/Spanish/system language selector, optional biometric/device-credential lock; Manrope bundled under the SIL OFL.

## Honest release status

This is a development MVP, not a production-certified release. See [test evidence](../../TEST_RESULTS.md), [known limitations](../../LIMITATIONS.md) and [roadmap](../../ROADMAP.md). All seven functions were invoked through the Android API 37 registry; Google's official Testing Agent also discovered EIDO and retrieved its professional card. Native Gemini invocation is **not validated** and depends on Google's program and a compatible environment.

## Structure

`domain/` is a pure JVM module: models, repository contract, ranking, formats, privacy, duplicates and fixtures. `app/` contains Android adapters in `data/`, `integrations/` and Compose MVVM screens in `ui/`. Two Gradle modules avoid unnecessary build fragmentation. See [architecture](../../ARCHITECTURE.md) and [engineering rules](AGENTS.md).

Documentation index: [database](../../DATABASE.md), [design](../../DESIGN_SYSTEM.md), [security](../../SECURITY.md), [privacy](../../PRIVACY.md), [AppFunctions](../../APPFUNCTIONS.md), [Gemini](../../GEMINI_INTEGRATION.md), [engine](../../NETWORKING_ENGINE.md), [format](../../CARD_FORMAT.md), [tests](../../TESTING.md), [release](../../RELEASE_GUIDE.md).

## Product refinement 0.4.0

Work is isolated on `feature/product-refinement`; no release or main merge. See [refinement report](../../validation/refinement/REPORT.md), [performance](../../validation/refinement/PERFORMANCE.md), [visual comparison](../../screenshots/refinement/COMPARISON.md) and [brand provenance](../../BRAND_ASSETS.md).


## Phase III UI delivery

The professional UI refinement is on `feature/phase-three-ui`, based on `feature/product-refinement`; neither branch is automatically merged to main. See [validation](../../validation/phase3/REPORT.md), [screenshots](../../screenshots/phase3/COMPARISON.md), [design system](../../DESIGN_SYSTEM.md) and [brand replacement instructions](../../BRAND_ASSETS.md). The domain, Room schema and inference models are unchanged. Existing experimental AI limitations remain documented in the phase II report.
