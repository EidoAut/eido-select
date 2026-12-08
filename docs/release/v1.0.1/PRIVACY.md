# EIDO Select privacy information

EIDO AUTOMATION S.L. maintains EIDO Select. Updated 8 December 2026.

Contacts, notes, images, search and local AI processing stay on your device. EIDO Select has no account, advertising, analytics, crash-upload service, remote inference or contact backend. Its own network requests are optional downloads of fixed conversational/OCR weights. Download hosts receive ordinary connection information; photos, prompts and contact records are not sent with these downloads.

Camera, selected address-book access, biometric/device-credential locking and notifications serve the corresponding user-selected features. Conventional search works without models. You can remove optional models and interrupted downloads in AI settings.

Real and synthetic sample databases are separate. Local AI and external-assistant permissions are independent and revocable. Only explicitly shared fields from eligible contacts are available to assistants; private notes, interaction summaries and media are excluded. External assistants and apps that receive deliberately shared information operate under their own policies; EIDO cannot revoke their copies.

Optional chat history is bounded and opt-in. Notifications contain generic task state, not prompts or contact details. OCR captures are temporary and require review before saving. Editor recovery checkpoints are stored privately outside Android backup and removed after successful save or explicit discard. Interrupted model transfers remain private until resumed or removed.

Android sandboxing and device encryption protect app-private data. The optional app lock does not independently encrypt the contact database. Full backups are encrypted with your password. Shared cards and CSV exports are unencrypted. Restoring requires confirmation and revokes assistant access. Exported files remain under your control; uninstalling the app does not delete copies you shared or exported. Deletion is not a forensic-erasure guarantee.

For support or privacy questions, [contact the maintainer through GitHub](https://github.com/EidoAut/eido-select/issues/new). Do not include personal contact data, passwords or databases in a public issue. For sensitive technical reports, use [private vulnerability reporting](https://github.com/EidoAut/eido-select/security/advisories/new), which is enabled for this repository. No response-time commitment is promised. This describes product behavior and is not a legal compliance certification.
