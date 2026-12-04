# Privacy design — 0.8.0

Contact processing, local inference and storage remain on device. There is no account, analytics, advertising, telemetry, remote inference or application backend. The only application network path is an explicit user-requested model download. Engineering CI advisory queries transmit public dependency coordinates, not application data.

Real and demo databases are separate. Shared fields and per-contact assistant visibility constrain read-only assistant results. Private notes, interaction summaries and media do not enter assistant projections. Local inference consent and external AppFunctions consent are independent and revocable; each tool rechecks permission before returning results. External assistants may process authorized returned fields under their own policies.

Installed intelligence loads automatically only after local consent. Optional chat history is bounded and opt-in. Notifications contain generic phase/completion information, not prompts or professional records. Opening a notification passes through the app lock.

Android app-private storage and device file encryption protect data at rest within the device threat model. The optional biometric/device-credential gate protects UI access; it does not provide an independently encrypted Room database. A rooted/compromised OS or an already authorized external recipient is outside that protection.

Full backups include private records and images and use password-authenticated encryption. Legacy plain backups remain importable; deliberate shared-card/CSV exports are not full encrypted backups. Restoring requires confirmation and revokes assistant access. Temporary staging is deleted after use or on a later backup operation after process death; deletion is not forensic erasure. User-selected exported files remain under the user's/provider's control.

This describes technical behavior, not a legal compliance certification. Organizational deployment and a public privacy policy require appropriate qualified review.
