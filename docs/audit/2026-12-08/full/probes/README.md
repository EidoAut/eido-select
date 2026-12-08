# Audit-only reproduction probes

These sources assert observed defects, not desired behavior. They are kept outside normal
test discovery so a passing audit probe is never mistaken for a correctness regression.
All inputs are synthetic; Room fixtures are in-memory and closed in finally blocks.

- `AuditBehaviorProbe.kt.txt`: temporarily copied to
  `app/src/androidTest/java/com/eido/select/AuditBehaviorProbe.kt`, compiled with
  `:app:assembleDebugAndroidTest --offline --max-workers=1`, installed only on
  emulator-5556, and run using
  `adb -s emulator-5556 shell am instrument -w -r -e class com.eido.select.AuditBehaviorProbe com.eido.select.test/androidx.test.runner.AndroidJUnitRunner`.
  All three probes reproduced the listed duplicate-import and editor-restoration defects.
- `AuditGroundingProbe.kt.txt`: temporarily copied to
  `domain/src/test/kotlin/com/eido/select/domain/AuditGroundingProbe.kt` and run using
  `:domain:test --tests com.eido.select.domain.AuditGroundingProbe --offline --max-workers=1`.
  It demonstrates that a false person/language association passes the prose validator.

The temporary source files were removed after copying their exact contents here. Production
code was unchanged. For fixes, create permanent tests asserting desired behavior, with the
normal source conventions and documentation, rather than adding these defect-acceptance
probes unchanged to the regular suite.
