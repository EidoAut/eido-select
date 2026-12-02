# ADR 0004: Optional native local intelligence

Accepted for development; production quality gate requires measured evaluation.

Use LiteRT-LM 0.20.0 behind a pure Kotlin provider contract, with Kotlin 2.4.21 required by runtime metadata. One executor owns generative native objects. Keep models outside APK: pinned catalog, private streamed installation, explicit consent and exact matching import. Prefer one runtime and its separate embedding engine.

Local and external assistants share read-only tools but have independent consent. Keep mandatory evidence filtering deterministic and publish domain-built cards. Use bounded structured context rather than unbounded history. Add Room schema 3 for versioned vectors. Do not select NPU from marketing hardware properties or declare quality from parameter count.

Costs: larger runtime APK and model downloads; explicit model load; constrained extraction can still fail semantically. Corpus and physical-device evaluation remain release gates. No weights or signing keys enter Git.
