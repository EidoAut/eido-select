# Known release limitations and release gates

- Authorized distribution key/certificate and signed-release installation evidence are pending. The prepared unsigned release artifact is not installable/distributable as a signed release.
- Public project license and branding distribution approval remain owner decisions; proprietary source status is preserved.
- Independent security review of the backup protocol and human accessibility/OEM-camera acceptance remain open. Pinned upstream notice collection is complete in the documented artifact scope and bundled in APK assets; owner legal approval remains separate.
- AppFunctions registration is implemented; actual Gemini invocation is not validated. Android/API availability varies.
- Qwen interpretation/explanation can be slow or fail validation. Conventional filters and grounded engine results remain available. Historical measured interpreted queries took roughly 23–29 seconds on S110; no universal speed promise.
- Cooperative native cancellation waits for completion; a stuck native callback cannot be forcibly terminated safely in-process.
- OCR requires review: handwriting, lighting, skew and complex layouts can produce incorrect or missing fields. Physical camera optics are not established by synthetic recognition tests.
- Biometric locking protects the UI, not an independently encrypted database. Rooted/compromised OS protection and forensic erasure are not promised.
- OEM process killing, low storage, minimum-API devices and full TalkBack/reduced-motion coverage require broader validation.
- Source-convention and complexity findings that remain in docs/validation must be resolved or explicitly accepted before claiming full EIDO conformance. A passing baseline-aware linter is not full conformance.
