# Phase II validation report

Date: 2026-12-02. Version: 0.2.0. Status: experimental implementation; expanded model quality acceptance remains open.

## Implemented

Real LiteRT-LM 0.20.0 generation (CPU/GPU), independent local consent, seven shared read-only tools, bounded conversational context, grounded result cards, model download/import with pinned size/SHA-256, optional local history, EmbeddingGemma-backed incremental Room vectors and hybrid retrieval, diagnostics and synthetic evaluation fixtures. Existing structured search and AppFunctions remain. Models are outside the APK. Restoring or clearing the network revokes both assistant consents.

Latest guards anchor retrieval to the original objective, resolve explicit ordinal comparison follow-ups, demote inferred skills to preferences and exclude free descriptions from local evidence. These are tested domain safeguards, not proof that generated prose is always factual.

## Final source verification

- 48 JVM tests passed (35 existing domain tests, 13 intelligence tests), zero failures/errors.
- 12 Android instrumentation tests passed on API 37 emulator: AppFunctions integration, storage/migrations, model import rejection and navigation. These do not validate native LLM quality.
- Debug APK, release unsigned APK and release unsigned AAB built successfully; lint: zero errors, 25 warnings. See final-build.txt and final-android-tests.txt.
- Final debug APK installed and exercised on emulator. Chat/model screenshots refreshed and inspected.
- Distribution artifacts: deliverables/EIDO-Select-0.2.0-* and SHA256SUMS.txt. No production signing keys created; no model weights packaged.

## Physical inference evidence (earlier revision)

S110/M22P, Android 13 API 33, MediaTek MT6789V/CD, arm64, approximately 12 GB RAM. Qwen3 0.6B INT8 executed on CPU and GPU. EmbeddingGemma 2 Text 270M executed on CPU. No Gemma 4 or other generative model was executed.

Two real-model tests passed using a verification APK without Android INTERNET permission; phone networking was left enabled. This establishes local inference without application network access and does not rely on disabling tethering. GPU sample: cold load 35.439 s, first text 4.575 s, short generation 7.328 s, native decode 3.97 tokens/s. Complete retrieval turns took 42.383 s and 45.186 s. These are individual samples, not statistical performance claims. Embedding example similarity: retrofit 0.716 versus recruiter 0.539; incremental reuse passed. See the JSON metrics and physical-no-internet-permission.txt.

The initial expanded professional evaluation passed 2/5 cases and failed 3/5: ordinal comparison, unsupported nuclear capability and retrofit retrieval. It exposed an unsupported generated assertion despite valid reference IDs. Evidence is retained in professional-evaluation-initial.json. No claim is made that the full 54-query corpus passed.

## Remaining blockers and limits

The latest safeguards have NOT been rerun with the physical model: ADB became offline, then unauthorized, then the phone was absent from the device list. The user sees no USB authorization dialog. Do not change USB mode, disconnect the cable or alter phone network settings while it supplies PC Internet. The latest normal APK could not be installed on the phone; its last installed build was the earlier offline verification variant. Install the delivered debug APK as an update once authorization is restored; do not uninstall or clear app data.

The user declined additional model downloads over mobile data. Gemma 4 is catalog-only and no additional weights were downloaded after that refusal. Expanded native quality evaluation, full corpus evaluation, download interruption/resume testing, wider hardware coverage and Gemini integration remain unvalidated. GPU fallback is implemented, but not every device/failure path is physically tested. This phase is not declared production-ready or fully accepted.

## Subsequent physical validation on 2026-12-02

USB authorization was restored. The normal 0.2.0 debug APK was installed using adb install -r, preserving app data and existing models. No phone network/USB configuration was changed and no model was downloaded (downloadModel=false). This run did not disable app networking and is not an additional offline-proof run.

All three opt-in physical tests executed: realModelSmoke and realSemanticModel passed; professionalAcceptance failed. Expanded retrieval/tool acceptance improved from 2/5 to 4/5: Siemens search, ordinal exclusion/comparison, mandatory German constraint and retrofit retrieval passed. The nuclear query still selected Synthetic Fanuc and generated an unsupported capability claim. Reference validation marked that response valid: it must not be interpreted as factual verification. The local assistant remains experimental and the quality gate is NOT passed.

GPU load: 4.503 s; short-prompt first text: 4.529 s; native decode: 4.76 tokens/s. Basic complete turns: 40.577 and 49.823 s. Expanded cases: 21.279-55.387 s. Semantic retrofit similarity: 0.722 versus recruiter 0.538; incremental reuse passed. Fixtures were in-memory and isolated; zero synthetic contact mutations were observed. Evidence: updated-device-tests.txt, professional-evaluation-updated.json, updated-gpu-metrics.json and updated-semantic-metrics.json. This supersedes the earlier USB/install blocker, but does not close model quality acceptance or the full 54-case evaluation.

## Engine authority revision: physical validation

Implemented ADR 0005 and installed the updated normal debug APK with adb install -r. The interpreter emits a request; domain search owns eligibility and ranking; the writer receives only ordered result data and output language. Semantic similarity alone no longer admits local-assistant candidates without lexical evidence for the original objective.

Verification: 48 JVM tests passed, including the unrelated-criteria regression with an artificial similarity of 1.0; lint completed with 0 errors and 25 warnings; debug/test APKs and unsigned release APK/AAB built. Three real-model Android tests passed on the S110 (323.584 s): professionalAcceptance, realModelSmoke (including cancellation) and realSemanticModel. No model downloads or network/USB changes. Existing contacts and models were preserved.

The five-case professional retrieval/tool acceptance now passes 5/5. The nuclear query returns zero contacts and skips writing. Siemens returns three contacts; excluding the first compares the other two; the mandatory German query returns none; retrofit retrieves the appropriate synthetic contact. One nonempty case rejected the generated explanation and used the application's verified-results fallback. Thus 5/5 is a retrieval/tool result, not a claim that every generated explanation passed. Free-form prose, broad intent extraction and the full 54-case corpus remain unvalidated; keep the experimental label. Strict lexical admission may lose paraphrase matches.

Evidence: engine-authority-professional-evaluation.json, engine-authority-device-tests.txt, engine-authority-gpu-metrics.json, engine-authority-semantic-metrics.json and engine-authority-build.txt. This supersedes the earlier failing five-case gate for these specific fixtures, not the broader quality limitations.
