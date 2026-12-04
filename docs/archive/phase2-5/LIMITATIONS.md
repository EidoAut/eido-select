> Historical snapshot before Phase VI. Not current product or release evidence.

# Limitations and acceptance status

0.4.0 is a development UI refinement on `feature/phase-three-ui`, not a production release. Phase III executed evidence is in validation/phase3/REPORT.md. Native AI measurements remain in validation/refinement/REPORT.md; they were not rerun or improved by the UI change.

- The official green brand guide was not available. The public EIDO logo is blue and preserved unchanged; #83B59A is clearly provisional.
- Physical local inference uses existing Qwen3 0.6B INT8 and EmbeddingGemma2 Text 270M weights. Latest corpus observations pass 52/54 quality cases, with zero accepted generated explanations; unvalidated prose falls back to verified cards. Complex interpretation is still model-dependent; synonym normalization is curated, not universal translation or arbitrary reasoning.
- A physical GPU corpus attempt stalled on a complex query after four completed cases; recovery required stopping the app process. Native cancellation is not a guaranteed wall-clock deadline. Simple activation uses CPU; GPU remains an explicit Advanced option.
- Full corpus execution and quality acceptance are separate measures. See the corpus JSON and performance report for actual failures/latencies; test process completion alone is not quality validation.
- Gemini integration remains unvalidated and optional. API 37 registry evidence from 0.1.0 does not imply the connected Android 13 phone supports system AppFunctions.
- No iOS device was available. External camera readers/vendor contact apps, Android 10 runtime, TalkBack, biometric/credential variants, landscape/tablets and large contact volumes require additional testing.
- Room is not additionally encrypted. Optional app lock protects UI, not a rooted device. Backups are password-encrypted but have a 2 MiB plaintext limit, which photo-heavy collections may exceed. This fails explicitly; no images are silently dropped. Lost passwords cannot be recovered.
- Images are bounded to 12 MiB input, 32 million pixels and 160,000 stored bytes per image. Photos use a square focus crop; there is no general rotation/freeform crop editor. Card art is a fixed export layout and does not track system font scaling.
- vCard support is bounded, not full vendor conformance. Unsupported encoded properties and repeated singular fields are rejected. Unknown plain properties are retained privately. Channel type/preference labels and structured name components are not fully round-tripped; import preview explicitly warns about this. CSV import is not implemented.
- One owner card is supported. Follow-up dates are available but there are no scheduled OS reminders. Companies/opportunities are not separate CRM entities.
- Unsaved editor drafts can be discarded after process death/configuration recreation. App lock keeps in-activity drafts and picker registrations under a full-screen modal gate. Navigation destination survives ordinary configuration recreation.
- No production signing key, Play submission, public release, security certification or merge to main was made.
