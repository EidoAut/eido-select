# Phase VII closure review

Owner: EIDO AUTOMATION S.L. Review date: 2026-12-05.
Standards: 42be6f8fcef9eb77df7e3df012d7934520dd5470.
Source closure starts at c3878d7079c9dcd7273ad33efc48c50d38e0ca9f; subsequent evidence identifies exact revisions.

## Technical disposition

* VII-03/04/12: dependency-direction repairs, owned headers and the physical source gate remain implemented.
* VII-05: named production/test Kotlin types and functions now have parser-attached KDoc;
  Python types/functions have AST-visible docstrings. Private/nested helpers are included.
  Enum values are documented by their enum contract, anonymous object expressions by their
  owning fixture; their named functions are still checked. This is documented scope, not
  an exemption for undocumented private functions. Corrected two comments formerly attached
  to injected properties. A new offline CI gate includes five parser regressions, including CRLF.
* VII-06/07: the long intelligence turn was split into quick retrieval, bounded planning,
  execution/writing and retained-history operations. The caller-held mutex, cancellation,
  consent checks and post-generation projection comparison are preserved. No new baseline
  entries or blanket suppressions were introduced. Domain regression tests protect behavior.
* VII-02: complete AAR-supplied notices were collected with exact artifact hashes, plus
  pinned OCR subcomponent texts and the javax.inject source-header gap. APK assets now
  retain these texts; packaging rejects missing/altered notices. Owner licensing remains separate.
* VII-09: CI now covers API 29 and 37.0. Additional large-font/dark rendering evidence is
  recorded when executed below. Real-camera optics, OEM killing and human TalkBack acceptance
  are external device/manual gates; no emulator result substitutes for those observations.
* VII-11: the manual distribution workflow stays unpublished. Feature validation runs on
  pull requests, main validation on push, avoiding duplicate feature push/PR emulator jobs.

## Raw analyzer review

191 raw findings remain after closure (269 before Phase VII). They are reviewed debt;
none is automatically a confirmed functional defect or an owner-approved release waiver.
LongMethod/complexity triggers were reviewed against cohesive UI rendering, exhaustive
field mapping, test Arrange/Act/Assert scenarios and bounded codecs. The orchestration
responsibility split addresses the principal mixed execution method rather than dividing
functions at arbitrary line counts. MagicNumber debt includes established UI geometry,
protocol/fixture values and ranking policy; shared limits were retained. Empty test-double
methods own no native resources, while production cancellation remains awaited.
SwallowedException/TooGenericExceptionCaught findings were reviewed at cleanup, capability,
image decoding and operation boundaries: failures either map to explicit failure/absence,
propagate cancellation or sanitize logs. Existing raw findings remain visible and the
baseline is byte-identical; these review notes are not a claim of zero debt.

## Semantic grouping review

Reviewed authorization -> retrieval -> callback publication -> fresh authorization ->
retained conversation phases in IntelligenceOrchestrator; size validation -> encryption/
authentication -> stream effects in BackupFrames; snapshot/staging/transaction ownership
in RoomBackupStore and StreamingBackup; capture -> IO -> version-checked state delivery in
NetworkViewModel; import validation and media sanitization; native cancellation and cleanup;
and representative UI/test/script setup/action/assertion blocks. Added separators at distinct
critical phases without splitting closely related declarations or control-flow chains.
Presence/format gates do not certify every future semantic contract; changes remain reviewable.

## Security review and external approvals

No model/runtime/database-schema change, destructive migration, writable assistant tool,
remote inference or additional app network endpoint was introduced. Existing tests cover
wrong passwords, tampering, truncation, frame reordering, oversized lengths, manifest/order
mismatch, cancellation and atomic restore rollback. This is an implementation review,
**not the independent cryptographic assessment** required before a public-release decision.
Authorized signing, public project license/branding rights and independent security/legal
acceptance cannot be supplied by an automated coding agent and are not marked passed.
No merge, tag publication, public release or repository-visibility change is authorized.

## First GitHub failure

Run 47522534894: build succeeded; instrumentation never started because the hosted emulator
could not allocate userdata (7,361.81 MB available, 7,372.80 MB required). Fixed runner
capacity by removing unused hosted-runner .NET/NDK toolchains and reducing the disposable
AVD data partition from 6G to 4G. This cleanup executes only on GitHub's isolated Linux
runner; no desktop or phone data was removed. Original failure is retained, not relabeled
as a passed test. Subsequent runs must demonstrate the correction.


## Compatibility prerequisites and accessibility corrections

Run 47524553290 exposed an AppFunctions test on API 29, where the platform service does
not exist. The service integration test now declares its existing API 36 prerequisite;
ordinary search, consent, repository and UI tests remain enabled on API 29. Native OCR
recognition now requires the explicit `ocr=true` instrumentation argument, matching the
opt-in real-model tests. Once opted in, missing or corrupt pinned weights still fail.
CI does not download weights and does not claim OCR/model inference validation.

The initial `dark-large` captures passed eight tests but visual review found compressed
scanner actions and a wrapped navigation label. The scanner now scrolls within the
viewport with a bounded preview, and navigation labels use a single line. The scanner
regression asserts the shared minimum touch target after scrolling each import action.
The original captures remain evidence of the defect, not final visual acceptance.

## Final CI synchronization correction

Run 47526665397 passed the build/quality job and API37 instrumentation. API29 failed
only `PhaseThreeUiTest.searchScrollAndFiltersSurviveProfileAndRecreation` at the immediate
post-recreation display assertion. `AppLock` initially waits for asynchronous DataStore
preferences before composing the app, which is outside Compose idling synchronization.
The regression now waits (bounded at 10 seconds) for the network route to be displayed,
then retains the original contact-position and filter assertions. It does not scroll to
recover a missing position, retry the test, relax an assertion or alter production code.
Subsequent GitHub checks must validate this test-only correction on both API levels.

## Navigation transition follow-up (2026-12-06)

The API29 retry in run 47528515479 reached tests but failed the same visible-contact
assertion immediately after returning from the profile, before recreation (line 102).
This refines the earlier synchronization hypothesis: waiting only for the recreated
route did not cover both navigation transitions. The test now waits for the original
visible-contact condition after each transition, bounded at 10 seconds, then keeps the
same assertions for contact visibility, query and active filters. No scrolling is added
to repair state and no production behavior is changed. A genuine lost position will
still fail the bounded wait. CI must demonstrate whether this closes the failure.

Test APK compilation, baseline-aware Kotlin analysis and documentation checks passed
with this adjustment. On resumption the local emulator was no longer running, so no
new local instrumentation pass is claimed; prior results remain tied to their revisions.
