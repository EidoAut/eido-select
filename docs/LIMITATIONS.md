# Limitations and acceptance status

This delivery implements a usable local development MVP, including AppFunctions registry validation on API 37 and a manual invocation through Google's official Testing Agent. It does **not** satisfy every item in the full product brief, the full device matrix, or the additional Gemini milestone.

## External validation gates

- Android registry discovery and dispatch are validated on API 37 for all seven functions. The API 36 image does not index this modern service; device compatibility therefore depends on the system implementation, not just its major Android version. Official Testing Agent status is recorded in TEST_RESULTS.md.
- No authorized Gemini/Connected Apps preview access was supplied. Gemini invocation and public distribution approval remain unverified.
- The connected physical phone reported `unauthorized`; no installation or testing was performed on it.
- Android 10 runtime, real camera scanning, vendor-specific vCards, TalkBack, large text, tablet/landscape, low storage and realistic high-volume datasets need additional testing.

## Deliberately reduced product scope

- Profile photography and company logos are not implemented. The current card uses typography and an original geometric brand mark.
- Optional biometric lock and additional database/backup encryption are not implemented. Device app-private storage is used; exported full backups are plaintext.
- Follow-up dates and completion are supported; OS notifications or scheduled reminder delivery are not.
- Android system contact picker imports only the selected display name. Full phone/email/company extraction and CSV import need further work.
- The database is hybrid relational, not the complete proposed enterprise entity model. Company is a scalar attribute; opportunities are interaction kinds; facts share one normalized relation. See DATABASE.md.
- Search is lexical with a small synonym dictionary, not general semantic intent understanding. Complex negation and arbitrary geographic inference are unsupported. Relationship level is not used in scoring. UI exposes mandatory filters; richer weighted preferences are available through the typed engine/API, not a full preference editor.
- Comparison ranks eligible selected contacts; it does not yet explain each excluded candidate in a side-by-side matrix.
- VERIFIED provenance is preserved in trusted backups/test fixtures. Imports become DECLARED. There is no UI verification workflow or external certification verification.
- Card files support enriched JSON, but the QR generator emits universal vCard only. PNG uses a fixed layout and truncates long identity lines. Advanced photo-rich layouts and long-content pagination are outside this version.
- Normal card-import preview summarizes identity fields rather than displaying every extended fact. Unsupported encoded legacy vCard properties are rejected.
- UI strings are available in English and Spanish. Additional language resources are not translated yet; new locales can be added under `values-xx`.

## Release status

No production signing key, Play submission, privacy-policy publication, legal certification or Gemini approval was created. Lint warnings about newer dependencies, plural resources, API-scoped attributes and style suggestions remain documented; errors are fixed. The app should be reviewed as a pilot development build, not advertised as a finished commercial product.
