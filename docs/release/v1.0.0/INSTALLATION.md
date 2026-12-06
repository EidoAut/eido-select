# Installing the release

Requires Android 10 (API 29) or later. The UI/search/card features work without AI weights. Optional Qwen download is about 614 MB; OCR data are about 6.4 MB. Local inference needs sufficient available RAM and storage and may be slow on modest devices.

There is currently no approved signed release APK to download. Do not install an unsigned artifact or treat the development APK as the public release.

Once an approved release is published:

1. Download EIDO-Select-v1.0.0.apk and SHA256SUMS.txt from the owner-approved release.
2. Compare the SHA-256 using Get-FileHash on Windows or sha256sum on Linux. Verify publisher/certificate information against the release record.
3. On Android, allow installation from the browser/file manager only when prompted for this installation, open the APK and follow Android's prompts.
4. Open EIDO Select. Grant camera/contact/notification permissions only for the features you choose. AI and OCR downloads are voluntary and removable.

## Existing private development installs

A release signed with a different certificate cannot update the debug installation in place. Never uninstall the old app merely to bypass this error: uninstalling deletes app-private data. First create an encrypted backup, retain its password securely and verify restoration using a separate test environment. The owner must explicitly approve the migration. Same-certificate updates with a higher version code preserve normal app data; this is not a substitute for backups.

## Model and storage controls

Use Intelligence settings to install/remove the local conversational model, and Scan > Business card for the optional OCR reader. Model files are not included in exported contact cards. Advanced filtering and conventional search remain usable without a model.
