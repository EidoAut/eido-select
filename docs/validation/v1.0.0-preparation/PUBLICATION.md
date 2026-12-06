# Stable release publication evidence

Date: 2026-12-06. APK source revision: `6dafd202d21700b069bda75c5b8fbb2f16f5071a`.
Version 1.0.0, version code 19. The owner authorized main integration, release publication
and public repository visibility. No open-source license was selected.

- [Main validation run 47651600691](https://github.com/EidoAut/eido-select/actions/runs/47651600691):
  build, lint, source/contract checks, dependency audit and instrumentation on API 29/37 passed.
- [Distribution run 47653239078](https://github.com/EidoAut/eido-select/actions/runs/47653239078):
  exact-revision artifact provenance, alignment, owner-key signature, package identity,
  retained notices and absent bundled weights verified; signed installation/startup on the
  disposable API 37 emulator passed. Temporary signing material cleanup passed.
- Public certificate SHA-256:
  `5d24738d06651bedfe477bed82f1c450ddc6afe1da01c441755a1a2b9a4c1983`.
- Repository hygiene: 2,085 tracked paths and 2,900 historical blobs scanned, zero findings
  for the configured high-confidence secret/key/weight patterns. Text cap 16 MiB; this is
  not exhaustive credential or personal-data detection. No exact copies of the 16 local
  original standards documents were found among tracked files.
- Publication documents replace draft-era pending-signature statements. Attached document
  checksums are recalculated; the signed APK and source provenance remain unchanged.
- README presentation matches EidoTiaWorkbench, Aletheia and plcX structure while retaining
  EIDO Select's approved logo and proprietary notices. Relative links and banner XML checked.

No new physical-device AI, Gemini, camera optics, independent security or full accessibility
acceptance is claimed. See KNOWN_ISSUES.md for remaining limitations. The documentation-only
follow-up commit does not change the APK; release tag v1.0.0 identifies its validated source.

Published APK SHA-256: `287de55bb42ec125bb460904735cffafee445e924644534745b65a4d1dcca639`.

Release: https://github.com/EidoAut/eido-select/releases/tag/v1.0.0
