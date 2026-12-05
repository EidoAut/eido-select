# Intermediate profile-channel checks — 0.9.3

These are preliminary checks from the first UI increment, superseded by the
0.10.0 product-polish validation. They are not final release acceptance.

Implementation revision: `ac282b960d6e2022450f79c96ad04e17360ddd56`. Version code: 14.

## Behavior

Contact dossiers show wrapping, 48 dp channel shortcuts below the identity.
LinkedIn, WhatsApp, Instagram and Facebook have bundled vector glyphs; GitHub
uses a code glyph, other websites a globe, with phone and email actions.
Only stored HTTP(S) links are shown. Service recognition checks complete hosts
or proper subdomains, not arbitrary substrings. WhatsApp can additionally be
opened from a phone validated by the existing libphonenumber normalizer with
region ZZ (no guessed country). This only opens a chat; it does not send anything
or establish whether that number has a WhatsApp account. Multiple phone/email
entries remain available in the contact menu. Biographies use full-width justified
text. Logo, contact data, consent and intelligence behavior are unchanged.

Icons are locally authored vectors. No new dependencies, models or network
configuration changes. UI resources are available in English and Spanish.

## Validation

Evidence is recorded alongside this file. Device/model inference is out of scope
for this presentation-only change; previous latency evidence is not a new run.
Physical installation uses replace-in-place, without resetting user data.

- JDK 21, offline Gradle: domain tests, debug/test APK, release APK/AAB and lint pass.
  A subsequent build recompiled the extracted debug helper and succeeded in
  1m29s. The first debug installation hash below predates that recompile; the
  final 0.9.3 APK was installed afterward. The emulator could not accept that
  reinstall because of insufficient storage. Final acceptance must use 0.10.0.
- Domain: 88 tests, 0 failures/errors, 1 opt-in benchmark skipped (cached task).
- Emulator API 37, 320x640, font scale 1.0: 15 regression tests pass. Explicit
  dossier capture test passes in English/Spanish. Additional dark channel test
  passes; dark/light screenshots inspected, emulator night mode restored to no.
- ktlint and baselined Detekt pass. Raw Detekt: 272 tracked findings; no new
  ProfileChannelIcons findings. Existing ContactActions/DetailScreen complexity
  remains tracked debt; baseline unchanged.
- Android lint: 0 errors, 38 warnings. New channel file has three advisory UseKtx
  suggestions for Uri.parse; these do not change URI behavior. Full report kept.
- Repeated emulator streamed reinstall failed after the successful regression
  installation; visual runs used those identical installed APKs. A Settings
  Services crash dialog obscured the first full-profile screenshots; dismissed
  it and repeated the passing capture test. Published captures are unobscured.
- Physical S110 / Android 13: replace-in-place installation succeeded; package
  manager confirms 0.9.3 (14). No external channel app was opened or message sent.
  WhatsApp account presence and third-party app behavior were not tested.
- No model inference was rerun for this UI-only change. No production signing,
  release publication, model download or phone network changes.
