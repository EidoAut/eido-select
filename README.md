<p align="center"><img src="app/src/main/res/drawable-nodpi/eido_select_logo.png" alt="EIDO Select" width="112"></p>

# EIDO Select

**Personal Professional Intelligence System** · *Your network. Your leverage.*

Maintained by **EIDO Automation**. Native Android, local-first networking using Kotlin, Compose, Room and Hilt. No account, advertising, telemetry, mandatory subscription, remote inference or contact backend.

## v1.0.0 � Stable release preparation

The owner has authorized integration into `main` and a signed **draft** release. Version code 19
supersedes the Phase VII beta candidate (code 18). Signing and installation of the owner-signed
artifact remain pending until credentials are configured. The repository stays private;
public publication is not authorized by draft preparation.

**Download:** no published v1.0.0 APK is available yet. See the [release page](https://github.com/EidoAut/eido-select/releases),
[installation](docs/release/v1.0.0/INSTALLATION.md), [known limitations](docs/release/v1.0.0/KNOWN_ISSUES.md)
and [signing procedure](docs/release/v1.0.0/SIGNING.md).

**License:** all rights reserved; no public source license has been approved.
Third-party terms are retained in [notices](docs/release/v1.0.0/THIRD_PARTY_NOTICES.md).

- One integrated local model: Qwen3 0.6B INT8 through pinned LiteRT-LM, CPU inference. No model selection, tiers or separate embeddings.
- AI interprets queries and optionally writes grounded explanations. The deterministic engine owns eligibility, mandatory evidence, ranking and comparison.
- Conventional search works without AI. Installation is voluntary; automatic loading applies only to installed weights after local consent.
- Schema 4 retires the vector table while preserving contacts, profile, media, notes, interactions, follow-ups and sharing preferences.
- Larger authenticated streaming backups, staged validation, explicit restore confirmation, real progress and cancellation.
- Visible contact-channel and note icons, structured contact details and justified biographies.
- Persistent AI / advanced-filter choices, downloadable/removable local intelligence and quiet automatic warmup. Query notifications carry the approved logo.
- Centered QR framing, external vCard/MECARD support and four editable card-design presets with matching preview/export backgrounds.
- Approved EIDO artwork, circular launch background, competency/comparison tables and English/Spanish resources.

### Presentation refinement (0.12.0)

Consistent navigation, spacing, headings and icon-led settings; clearer contact cards, guided empty searches and a quieter assistant landing screen. Card styles sit beside an expandable preview, form rows have accessible touch targets and appropriate keyboards, and scanner permission controls remain reachable with large text. English/Spanish, light/dark and narrow-screen evidence is recorded in the release report. The approved EIDO logo and the two curated demo contacts are preserved.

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

Weights remain outside APK/Git. Model download is the application's only network use. The optional biometric/credential UI lock is not independent database encryption. Full backups contain private data and require a password. User-selected exports remain under the user's control.

## Architecture

`domain` contains Android-independent search, consent, interchange and orchestration rules. `app` adapts Room persistence, media/OCR, Android integrations and one local native inference engine. Compose presentation owns navigation and ViewModels; Hilt wires dependencies. No server owns the contact database.

## Real application screenshots

Captured after refactoring on the disposable emulator; synthetic records only. This is debug visual evidence, distinct from the optimized-release smoke test.

<img src="docs/validation/evidence/screenshots/release-en-profile.png" width="230" alt="Contact profile"> <img src="docs/validation/evidence/screenshots/release-en-skills.png" width="230" alt="Skills and professional details">

## Engineering evidence and readiness

Closure follow-up: [technical dispositions and CI correction](docs/validation/closure/REVIEW.md).

Phase VII: [audit](docs/audit/ENGINEERING_AUDIT.md), [refactoring report](docs/validation/REFACTORING_REPORT.md), [test results](docs/validation/TEST_RESULTS.md), [metrics](docs/validation/METRICS_COMPARISON.md) and [remaining compliance gaps](docs/validation/EIDO_COMPLIANCE_FINAL.md).

Start with [0.12.0 release presentation validation](docs/engineering/release-refinement/README.md), [0.11.0 business-card recognition](docs/engineering/card-ocr/README.md), [0.10.0 product and UI validation](docs/engineering/product-polish/README.md), [0.9.2 search latency](docs/engineering/latency/README.md), then the broader [Phase VI assessment](docs/engineering/phase6/ASSESSMENT.md), [backup validation](docs/engineering/phase6/STREAMING_BACKUP.md), [current test evidence](docs/TEST_RESULTS.md), [security review](docs/SECURITY.md) and [limitations](docs/LIMITATIONS.md). Historical reports/screenshots are preserved under their original revisions and in [archived documentation](docs/archive/phase2-5/README.md).

Public/production readiness requires owner licensing/branding/signing decisions, independent security/protocol review, current successful release gates and closure or formal acceptance of remaining engineering/hardware/accessibility debt. Compilation is not device or Gemini validation; test counts are not coverage percentages.

Documentation: [architecture](docs/ARCHITECTURE.md) · [database](docs/DATABASE.md) · [local intelligence](docs/LOCAL_INTELLIGENCE.md) · [privacy](docs/PRIVACY.md) · [testing](docs/TESTING.md) · [release guide](docs/RELEASE_GUIDE.md) · [brand provenance](docs/BRAND_ASSETS.md) · [engineering rules](AGENTS.md).

### Photograph a business card (0.11.0)

Open Scan, choose Business card, and install the optional 6.4 MB offline English/Spanish reader once. Photograph a card or choose an image from the gallery. EIDO extracts a draft locally; review and correct the fields, then explicitly Save. Cancel creates no contact. Recognized text can be expanded during review. No photo is uploaded or attached to the contact, and no assistant/sharing access is granted automatically. The reader data can be removed from the same screen. Photograph flat cards in good light; handwriting and complex layouts can produce errors.
