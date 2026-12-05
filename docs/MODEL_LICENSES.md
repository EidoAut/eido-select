# Model and asset license inventory

Qwen3 0.6B: Apache-2.0. Upstream license: https://huggingface.co/Qwen/Qwen3-0.6B/blob/main/LICENSE . The exact converted artifact identity is pinned in `IntegratedModel`; weights are user-downloaded and never committed or bundled.

Manrope retains its bundled SIL Open Font License notice. Owner-supplied EIDO/EIDO Select branding is preserved under the owner's private-project authorization; no public trademark or logo relicensing permission is inferred.

Resolved Maven artifacts and cached POM license metadata are inventoried by `scripts/dependency_inventory.init.gradle` and `scripts/audit_dependencies.py`. Missing metadata is explicit. Dependency metadata is not a complete legal-compatibility audit, particularly for native components bundled inside LiteRT-LM.

No project-wide open-source license has been selected by the owner. Public distribution requires that decision, dependency/notice review and explicit branding rights. This phase does not create a license or change repository visibility.

## Optional business-card OCR

Tesseract4Android 4.9.0, standard build, Apache-2.0: https://github.com/adaptech-cz/Tesseract4Android/tree/4.9.0 . Upstream bundles Tesseract 5.5.1 and Leptonica 1.85.0 with native image libraries; their notices remain applicable. The runtime is pinned through a repository scoped to its exact Maven group.

English/Spanish tessdata_fast at 87416418657359cb625c412a48b6e1d6d41c29bd, Apache-2.0: https://github.com/tesseract-ocr/tessdata_fast/tree/87416418657359cb625c412a48b6e1d6d41c29bd . Language data are optional, private, removable, never committed or bundled. Exact sizes and SHA-256 are in OcrModels.kt. This adds no project-wide licensing decision.
