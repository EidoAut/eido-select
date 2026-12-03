# Product refinement validation â€” 2026-12-03

Development version 0.3.0 (3), branch `feature/product-refinement`. This is a reviewable development delivery, not complete production acceptance. No release or merge to main was authorized or performed.

## Executed evidence

- 61 JVM tests: 35 domain, 15 intelligence, 11 refinement; zero failures. See `jvm/`.
- 22 instrumented tests passed on disposable API 37 emulator. Real Room/DataStore/ContactsProvider/image codecs/QR and Compose were used. Tests cover atomic import rollback, old payload compatibility, encrypted backup, contact selection and number lookup, EXIF orientation/GPS stripping, shared card rendering, consent and modal app lock with deferred import. See `android-tests.txt`.
- All six main/settings screens captured in English and Spanish, plus 150% font scale. See [visual comparison](../../screenshots/refinement/COMPARISON.md). These are actual emulator captures, not design mockups. Before images use empty demo data; after images use isolated synthetic fixtures.
- Native device-credential enable, background/reopen lock, unlock and disable verified on emulator; temporary PIN removed afterward. Physical fingerprint/face hardware and TalkBack were not tested. See `device-credential-manual.txt`.
- Debug APK, unsigned release APK/AAB and lint built offline from cached dependencies. Final build succeeded in 3m21s; lint has zero errors and 22 warnings. See `build.txt`, `lint.xml`, signatures and `artifacts.json`. Models are not bundled. No production signing keys created.

## Physical local intelligence

S110 Android 13/API 33, existing Qwen3 0.6B INT8 and EmbeddingGemma2 Text 270M, CPU. All test records are synthetic in an isolated in-memory repository. Phone user contacts and consent were not used or changed. No additional model weights downloaded; USB tethering and device connectivity were left unchanged.

The full corpus was attempted, then affected cases were rerun. Latest observations cover all 54 unique queries: **52 pass the existing quality oracle, 2 fail**. `corpus-latest-combined.json` identifies the source run for every case. This aggregate combines successive revisions; it is not a single 54-case final-build run. The first run's six missing-language harness errors were corrected and all six actually executed afterward. Final targeted runs used an APK without INTERNET permission, proving native inference does not require network access without disabling the phone connection.

- q07: interpreter requires Kotlin and Android; the fixture records Kotlin but no Android service, so strict search returns no candidates. Cross-language interpretation/fixture coverage remains unresolved; evidence requirements were not weakened to force a pass.
- q30: German is correctly required, but the interpreter also requires Germany and prefers industrial components/retrofit. The expected German-speaking retrofit profile in Portugal is excluded. Language compliance passes; skill coverage fails. Speaking a language must not imply a country.
- q53/q54: exact follow-up/own-card commands now dispatch read-only deterministic functions without inference, including after prior conversation.
- **Zero generated explanations were accepted in the latest combined observations.** The grounding guard withholds unvalidated drafts and uses factual result cards/fallback text. This is safe degradation, not evidence that natural-language explanation quality is solved. Empty results also produce no accepted explanation; this is not an acceptance-rate denominator for writer attempts.

## Outstanding acceptance

The two interpretation failures, long complex-query latency and lack of accepted generated prose remain product limitations. A GPU attempt stalled; CPU is the ordinary activation default. See [performance](PERFORMANCE.md).

No iOS device, external QR reader/vendor contact-app validation, Android 10 runtime, physical biometric hardware, TalkBack, large-contact stress profile or full manual Photo Picker journey was available/executed. Internal codec/provider tests do not establish those external workflows. Gemini/AppFunctions agent validation remains separate and unproven on the connected phone. The official green brand specification was unavailable; the provisional palette is documented.

vCard channel labels and structured name components are not fully round-tripped; import preview now explicitly warns about this. Photo-heavy backups may hit the explicit 2 MiB limit. Unsaved drafts do not survive process death. Full limitations: [LIMITATIONS](../../LIMITATIONS.md).

## Delivery verification

Production source revision: `527033c`. The final normal debug APK was installed with `adb install -r` and launched on the physical phone; package version 0.3.0/code 3 confirmed. No uninstall or storage clear was performed. See `phone-install.txt`. This confirms update installation, not an inspection of private user records. Final emulator suite: 22 passes in 28.775 seconds. The final change after native corpus testing only adds the vCard import warning; inference code is unchanged.
