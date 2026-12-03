# Installation and update

Development artifact: `deliverables/EIDO-Select-0.3.0-debug.apk`. Install it as an update to the existing development build. Do not uninstall or clear storage to resolve a signature mismatch; export an encrypted backup first and investigate the signing identity.

With an already authorized USB device:

```powershell
./scripts/install-device.ps1 -Serial YOUR_DEVICE_SERIAL -Apk ./deliverables/EIDO-Select-0.3.0-debug.apk
```

The script uses `adb install -r`, then launches EIDO Select. It does not change USB modes, Wi-Fi, mobile data or tethering. Keep the existing cable and network configuration when the phone supplies the PC's Internet connection.

Alternatively transfer the APK locally to the phone and open it through Android's installer. Allow installation from that source only when Android requests it. The debug APK is a development build, not a Play production release. The unsigned AAB is a distribution preparation artifact and cannot be installed directly; production signing remains the owner's responsibility.

No model weights are inside the APK. Conventional cards, contacts, sharing and search work without any model. Existing model files survive an update. Settings > Local intelligence activates an installed model using CPU; Settings > Advanced retains backend/import/diagnostic controls. Downloads are optional and explicitly initiated; avoid them on a limited mobile-data connection.

Settings offers per-app system/English/Spanish language, optional biometric/device-credential lock, and encrypted full backups. Keep the backup password separately: there is no recovery. Card files and shared images are selected-field exports, not full backups. Existing JSON backups can still be restored after preview/confirmation; restore replaces the selected dataset and revokes assistant access.

Review validation/refinement/REPORT.md and LIMITATIONS.md before relying on experimental AI explanations or distributing the pilot.
