# Third-party notices retained for EIDO Select

These texts belong to their respective upstream authors; no license here grants rights
to EIDO-owned source or branding. They are bundled unchanged as APK assets.

* dependencies/manifest.json records 95 notice entries from 80 resolved Maven artifacts,
  each checked against the exact artifact SHA-256 from the dependency inventory.
  The complete LiteRT-LM 0.20.0 LICENSE and THIRD_PARTY_NOTICE.txt are included.
* native-ocr/manifest.json records the exact source URLs and text digests for the OCR
  wrapper and bundled Tesseract, Leptonica, libjpeg and libpng notices at wrapper tag
  4.9.0, commit 15c534717b1cb58261b58d4e4c1200c7f81f668c.
* javax-inject-1-COPYRIGHT.txt preserves the copyright/license header from the exact
  Maven sources artifact whose digest is recorded in native-ocr/manifest.json.
* Manrope-OFL.txt retains the font notice already present in the project.

Other resolved artifacts expose their upstream license terms through the POM inventory
in docs/release/v0.1.0-beta.1/THIRD_PARTY_NOTICES.md. No missing metadata is treated as
permission. Technical collection is distinct from owner legal approval. Runtime and
optional-model revisions have not changed. Downloaded model files remain outside Git/APK.

Upstream files deliberately retain their original whitespace/line endings. The package
validator compares every notice asset with the source bytes and rejects omissions or
alterations. Generated manifest files retain source provenance, not private credentials.
