> Historical snapshot before Phase VI. Not current product or release evidence.

# Privacy design and operational considerations

EIDO Select stores contacts on the user's device. Local use does not require an account or paid service. The app does not collect analytics or send contact records to a backend. The user controls export, sharing and deletion. Demo records are fictional and stored separately.

Sharing defaults to name, role and company. Email, phone, professional facts and other fields require explicit selection. Private notes and interaction summaries are never included in assistant responses or digital cards. Per-contact assistant opt-in is separate from global assistant consent. Revoking global consent blocks new responses even if Android function-discovery state has not yet updated.

External assistants can process returned information under their own policies, potentially outside the device. EIDO's local search does not imply Gemini operates offline or that its entire processing occurs on device. The Settings screen states this distinction.

Manual backup is a deliberate full-data export and may include private notes. Store it in a location appropriate for its sensitivity. Restore replaces the current mode's data after confirmation and revokes assistant access. Deletion removes application database records; SQLite storage reuse and copies previously shared elsewhere mean this is not a forensic secure-erasure guarantee.

For an organizational deployment, assess lawful basis, professional-contact transparency, data accuracy, retention, access/deletion processes, international transfers caused by chosen external assistants, and controller/processor roles. This technical document is not a legal opinion or a claim of GDPR compliance. Obtain qualified review before making compliance claims or publishing a formal policy.

Refinement 0.3.0: photos, logos and backgrounds have independent sharing keys and never enter assistant projections. Selected address-book/number lookup requests explicit permission without background sync. New full backups are password-encrypted; legacy JSON import and deliberately unencrypted shared-card exports remain. Optional biometric/credential lock is a UI gate, not separate database encryption. Local AI consent is distinct from external-assistant consent, and revocation clears vector data.

Phase V: installed local AI loads automatically by default only after local consent. This setting never downloads weights and can be disabled. User-started work can continue in a bounded foreground service while navigating away. Notifications carry only generic phase/completion text and open through the app lock; no contact data, queries or generated answers are included. Android notification permission and channel settings control delivery. Process termination can interrupt work without automatic restart.
