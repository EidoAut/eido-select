# Synthetic portrait

`app/src/androidTest/assets/synthetic-engineer.png` is an AI-generated fictional portrait, produced with the built-in imagegen tool on 2026-12-03. It is included only in the instrumentation APK, never in the production APK or owner database. The test imports it through the production image sanitization path to exercise realistic photo crops alongside initials-only profiles. No real contact information was supplied to the image generator.

Prompt:

> Create one square photorealistic professional headshot for a synthetic Android UI testing fixture: an entirely fictional female industrial automation engineer, age about 38, shoulder-length dark brown hair, natural unretouched face, relaxed competent expression, dark navy collared shirt, neutral soft gray studio background, soft natural daylight. Head and shoulders centered with generous space around hair so a circular avatar crop works. No text, no logos, no real person resemblance requested. This is a clearly documented synthetic test asset, not a real contact.

The existing baseline fixture uses a drawn silhouette; equivalent before/after screenshots retain that same fixture. Additional Phase IV stress captures use this portrait and are labeled separately from the baseline comparison.
