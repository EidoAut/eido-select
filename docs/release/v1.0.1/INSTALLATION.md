# Installing the release

Requires Android 10 (API 29) or later. The UI/search/card features work without AI weights. Optional Qwen download is about 614 MB; OCR data are about 6.4 MB. Local inference needs sufficient available RAM and storage and may be slow on modest devices.

Use the signed APK from https://github.com/EidoAut/eido-select/releases/tag/v1.0.1. Do not install an unsigned build artifact.

Installation steps:

1. Download **EIDO-Select-v1.0.1.apk** from the release page on your phone.
2. Open the downloaded file. If Android asks, allow installation from that browser or file manager, then tap **Install**.
3. Open EIDO Select. Grant permissions only for features you choose. AI and OCR downloads are optional and removable.

For an existing official 1.0.0 installation, choose the normal update; do not uninstall it first. Back up important contacts before updating. Advanced users can verify the APK with SHA256SUMS.txt and the certificate/provenance files attached to the release.

## Existing private development installs

A release signed with a different certificate cannot update the debug installation in place. Never uninstall the old app merely to bypass this error: uninstalling deletes app-private data. First create an encrypted backup, retain its password securely and verify restoration using a separate test environment. Same-certificate updates with a higher version code preserve normal app data; this is not a substitute for backups.

## Model and storage controls

Use Intelligence settings to install/remove the local conversational model, and Scan > Business card for the optional OCR reader. Model files are not included in exported contact cards. Advanced filtering and conventional search remain usable without a model.
