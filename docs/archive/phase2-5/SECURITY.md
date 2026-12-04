> Historical snapshot before Phase VI. Not current product or release evidence.

# Security

INTERNET is used only for explicitly requested model downloads. There is no remote inference, analytics, contact upload or API key. Model files must match pinned size and SHA-256 before use. This refinement downloaded no model weights and did not change the tethered phone's network configuration.

Camera and READ_CONTACTS are requested on demand with context. The contact provider is read only after authorization, for a selected contact or an entered phone number; there is no bulk import or background synchronization. Gallery selection uses Android Photo Picker/fallback without broad image-library permission.

External files are bounded data, never instructions. JSON versions, UUIDs, counts, lengths, links and image sizes are validated. Media is decoded with pixel bounds, re-encoded to strip metadata and stored privately. Imported unknown vCard properties remain private unless explicitly selected for export. Remote photo URLs are not fetched. Links only open after a user action and use allowed web schemes. Batch import is transactional. Imports cannot grant assistant consent or verified provenance.

AppFunctions remain read-only and disabled by default, with platform binding permission, field projection and revocation rechecks. Local AI has separate global consent. Multimedia and raw vCard extensions never enter assistant projections. Clearing local consent removes stored vectors in both real and demo databases. Unvalidated writer drafts are withheld. Conservative writer validation is defense in depth, not a proof of natural-language entailment.

Room relies on Android app-private storage and device file-based encryption; it is not SQLCipher-encrypted. Optional app lock uses BiometricPrompt with biometric or device credential and FLAG_SECURE. It gates visible content and incoming imports after backgrounding, using a full-screen non-dismissible modal window above subordinate dialogs while preserving picker registrations and drafts. Import previews, crop dialogs and errors completing while locked wait for unlock; camera analysis is suspended. It is not protection against a compromised/rooted device or process memory inspection.

New manual backups use AES-256-GCM with authenticated format header, random 16-byte salt and 12-byte nonce, PBKDF2-HMAC-SHA256 (210,000 iterations), and a user password of 10–256 characters. Passwords are not persisted; temporary character arrays are wiped. Android text-input strings cannot be guaranteed to be erased from memory. Wrong passwords and modified ciphertext fail authentication. There is no password recovery. Legacy plaintext archives remain importable; card/CSV/vCard exports are intentionally unencrypted shared-field exports. Backups have a 2 MiB plaintext bound and fail explicitly above it.

Cloud/device-transfer backup is disabled. No production key is generated. Independent security review, malicious-input fuzzing, high-volume profiling and credential/biometric device-matrix testing remain required before commercial claims.
