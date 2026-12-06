# EIDO Select release — privacy behavior

EIDO AUTOMATION S.L. maintains EIDO Select. This technical description is a draft for owner review, not a legal compliance certification.

Contacts, notes, images, search and local AI processing stay on the device. There is no account, advertising, analytics, crash-upload service, remote inference or contact backend. The application's own network requests are voluntary downloads of fixed conversational/OCR weights. Download hosts receive ordinary connection information; photos, prompts and contact records are not sent with these downloads.

Android permissions support explicit camera scanning/photography, selected address-book import/phone lookup, optional biometric/device-credential UI locking and task notifications. Conventional search works without model installation. Optional models can be removed.

Real and synthetic demo databases are separate. Local AI consent and external AppFunctions consent are independent. Shared fields and per-contact visibility are checked before assistant results are returned; notes, interaction summaries and media are excluded. External assistants and apps that receive deliberately shared information operate under their own policies; EIDO cannot revoke their copies.

Optional conversation history is bounded and opt-in. Notifications contain generic task state, not prompts or contact details. OCR captures are temporary, processed locally and reviewed before explicit Save; the photo is not automatically attached to the contact. Failed or cancelled operations may need subsequent cache cleanup.

App-private storage relies on Android sandbox and device encryption. The optional biometric gate does not independently encrypt Room. Encrypted full backups include private records and images; protect the password. Shared cards/CSV are deliberate unencrypted exports. Restoring requires confirmation and revokes assistant access. Exported files and external backups remain under the user's control. Deletion is not a forensic-erasure guarantee.

Before public distribution the owner must complete the applicable privacy/legal review and publish an approved support/privacy contact. Do not submit real contact databases or passwords as routine bug-report attachments.
