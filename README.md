<!-- EIDO repository presentation. Engineering evidence is retained below. -->
<p align="center"><img src="docs/assets/eido-project-banner.svg" alt="EIDO Select — EIDO Automation" width="100%"></p>

# EIDO Select

<p align="center">
  <a href="https://github.com/EidoAut/eido-select/releases/download/v1.0.0/EIDO-Select-v1.0.0.apk"><img src="https://img.shields.io/badge/Download_for_Android-APK_v1.0.0-00A884?style=for-the-badge&amp;logo=android&amp;logoColor=white" alt="Download for Android" height="48"></a>
</p>
<p align="center">Android 10+ · <a href="https://github.com/EidoAut/eido-select/releases/download/v1.0.0/EIDO-Select-v1.0.0.apk">Direct APK download</a><br>Open the downloaded file and tap <strong>Install</strong>.</p>

**Your network. Your leverage.**

<p align="justify">A native Android workspace for your professional network: organize contacts, exchange personal cards and find the right person with advanced filters or optional on-device AI.</p>

[![Android validation](https://github.com/EidoAut/eido-select/actions/workflows/android.yml/badge.svg)](https://github.com/EidoAut/eido-select/actions/workflows/android.yml)
[![Android 10+](https://img.shields.io/badge/Android-10%2B-5bbc85.svg)](docs/release/v1.0.0/INSTALLATION.md)
[![License: MIT](https://img.shields.io/badge/License-MIT-5bbc85.svg)](LICENSE)

**Maintained by [EIDO Automation](https://github.com/EidoAut).** Open-source software released under the [MIT license](LICENSE). Copyright (c) 2026 EIDO AUTOMATION S.L. Third-party components retain their [own terms](docs/release/v1.0.0/THIRD_PARTY_NOTICES.md).

## Download for Android

Download the signed APK and its checksums from [GitHub Releases](https://github.com/EidoAut/eido-select/releases/latest). Android 10 or later is required; no account or development tools are needed. Read the [installation guide](docs/release/v1.0.0/INSTALLATION.md), especially before replacing a development installation with a differently signed APK.

The app works without AI weights. Optional local AI and business-card OCR downloads can be installed and removed from the app. No contact backend, advertising, telemetry, mandatory subscription or remote inference is included.

## Version 1.0.1 — release preparation

The next maintenance release improves QR capture, protects unsaved edits and makes contact imports and local AI explanations more reliable. The download button above continues to install the published **1.0.0** until 1.0.1 is published.

- A larger QR camera view with an aligned scanning frame, clearer error recovery and Android 17 camera compatibility.
- Recoverable contact/card drafts and retryable saves without losing the form.
- Correct duplicate handling with import previews and completion counts.
- Lighter contact searches, preserved list position and reliable actions during startup.
- Per-contact evidence checks for AI explanations, clearer sharing eligibility and resumable model downloads.

See the [1.0.1 release notes](docs/release/v1.0.1/RELEASE_NOTES.md) and [validation record](docs/audit/2026-12-08/remediation/VALIDATION.md). Physical QR/OCR, device-specific AI performance and broader accessibility checks remain documented acceptance work.

## Project documentation

| Get started | Documentation |
| --- | --- |
| Install the app | [Installation and updates](docs/release/v1.0.0/INSTALLATION.md) |
| See what changed | [Published 1.0.0](docs/release/v1.0.0/RELEASE_NOTES.md) · [Prepared 1.0.1](docs/release/v1.0.1/RELEASE_NOTES.md) |
| Understand your data | [Privacy](docs/PRIVACY.md) |
| Explore local AI | [Local intelligence](docs/LOCAL_INTELLIGENCE.md) |
| Check practical limits | [Known limitations](docs/release/v1.0.0/KNOWN_ISSUES.md) |
| Review engineering evidence | [Audit corrections and validation](docs/audit/2026-12-08/remediation/VALIDATION.md) |

## What can you do with it?

| Feature | How it works |
| --- | --- |
| Manage your network | Professional profiles, contact channels, skills, private notes, interactions and follow-ups. |
| Find the right person | Conventional search and advanced filters; optional natural-language interpretation by local AI. The search engine owns eligibility, evidence and ranking. |
| Share your card | Editable designs, photos, backgrounds and QR exchange with explicitly selected fields. |
| Import contacts | EIDO cards, vCard/MECARD QR codes and business-card photos. OCR creates a draft for review before saving. |
| Keep control | Local storage, separate demo data, revocable assistant consent and password-protected backups. |

English and Spanish interfaces, light and dark themes, and the approved EIDO Select branding are included. Qwen3 0.6B INT8 through the pinned LiteRT-LM runtime is the sole supported conversational model; weights remain outside the APK and Git. Local inference speed depends on the device.

## Build and validate

Use JDK 21, Android SDK Platform 37.0 and Build Tools 36.0.0. Configure `ANDROID_HOME` or an untracked `local.properties`. No model weights are required to compile or run ordinary tests.

```sh
./gradlew :domain:test :app:assembleDebug :app:assembleDebugAndroidTest :app:assembleRelease :app:bundleRelease
./gradlew :app:lintDebug --max-workers=1
python scripts/check_kotlin.py
python scripts/check_documentation.py
python scripts/check_repository.py --history
```

On Windows use `gradlew.bat` and set `JAVA_HOME` to JDK 21. Use `--offline` after dependencies are provisioned. `check_kotlin.py --bootstrap` explicitly downloads pinned analysis tools, never models. Run instrumented tests only on a disposable emulator; physical inference tests are separately opt-in and synthetic. Minimum Android API 29; target API 36; compile API 37.

## Product and privacy

Overview, Network, Scan, Intelligence and My Card share the same local professional records. Optional demo mode uses a separate database. vCard/QR/EIDO import, explicit sharing fields, private notes, interaction history and follow-ups remain supported. Local intelligence and external AppFunctions have independent revocable consent. Gemini invocation is not validated and is not required for local Qwen.

Weights remain outside APK/Git. The app uses network access for voluntary AI model and OCR data downloads; recognition and inference run locally. The optional biometric/credential UI lock is not independent database encryption. Full backups contain private data and require a password. User-selected exports remain under the user's control.

## Architecture

`domain` contains Android-independent search, consent, interchange and orchestration rules. `app` adapts Room persistence, media/OCR, Android integrations and one local native inference engine. Compose presentation owns navigation and ViewModels; Hilt wires dependencies. No server owns the contact database.

## Real application screenshots

Dark-theme screenshots captured on a disposable emulator with the Spanish interface; synthetic demo records only. This is debug visual evidence, distinct from the optimized-release smoke test.

<img src="docs/engineering/release-refinement/dark-es/release-es-profile.png" width="230" alt="Contact profile"> <img src="docs/engineering/release-refinement/dark-es/release-es-skills.png" width="230" alt="Skills and professional details">

## Engineering evidence and readiness

Current maintenance work: [complete audit](docs/audit/2026-12-08/full/FULL_AUDIT.md), [corrections by finding](docs/audit/2026-12-08/remediation/REPORT.md) and [validation and remaining device checks](docs/audit/2026-12-08/remediation/VALIDATION.md). Build and instrumented API 29/37 checks passed before the corrections were merged. Earlier phase reports below are historical evidence.

Closure follow-up: [technical dispositions and CI correction](docs/validation/closure/REVIEW.md).

Phase VII: [audit](docs/audit/ENGINEERING_AUDIT.md), [refactoring report](docs/validation/REFACTORING_REPORT.md), [test results](docs/validation/TEST_RESULTS.md), [metrics](docs/validation/METRICS_COMPARISON.md) and [remaining compliance gaps](docs/validation/EIDO_COMPLIANCE_FINAL.md).

Start with [0.12.0 release presentation validation](docs/engineering/release-refinement/README.md), [0.11.0 business-card recognition](docs/engineering/card-ocr/README.md), [0.10.0 product and UI validation](docs/engineering/product-polish/README.md), [0.9.2 search latency](docs/engineering/latency/README.md), then the broader [Phase VI assessment](docs/engineering/phase6/ASSESSMENT.md), [backup validation](docs/engineering/phase6/STREAMING_BACKUP.md), [current test evidence](docs/TEST_RESULTS.md), [security review](docs/SECURITY.md) and [limitations](docs/LIMITATIONS.md). Historical reports/screenshots are preserved under their original revisions and in [archived documentation](docs/archive/phase2-5/README.md).

Version 1.0.0 is publicly available under MIT with an owner-signed APK; version 1.0.1 is being prepared using the same distribution signing process. Remaining readiness work includes independent security/protocol review and broader hardware/accessibility acceptance. Compilation is not device or Gemini validation; test counts are not coverage percentages.

Documentation: [architecture](docs/ARCHITECTURE.md) · [database](docs/DATABASE.md) · [local intelligence](docs/LOCAL_INTELLIGENCE.md) · [privacy](docs/PRIVACY.md) · [testing](docs/TESTING.md) · [release guide](docs/RELEASE_GUIDE.md) · [brand provenance](docs/BRAND_ASSETS.md) · [engineering rules](AGENTS.md).

### Photograph a business card (0.11.0)

Open Scan, choose Business card, and install the optional 6.4 MB offline English/Spanish reader once. Photograph a card or choose an image from the gallery. EIDO extracts a draft locally; review and correct the fields, then explicitly Save. Cancel creates no contact. Recognized text can be expanded during review. No photo is uploaded or attached to the contact, and no assistant/sharing access is granted automatically. The reader data can be removed from the same screen. Photograph flat cards in good light; handwriting and complex layouts can produce errors.
