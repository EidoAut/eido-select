# EIDO Select — comprehensive engineering and product audit

Date: 2026-12-08. Reviewed source: `48e345e46a76045b6453abcb1f9acbabf2f854cc`.
Release: 1.0.0, code 19; APK source `6dafd202d21700b069bda75c5b8fbb2f16f5071a`.
The intervening commits change licensing/presentation documentation, not executable behavior.
Standards reference: `42be6f8fcef9eb77df7e3df012d7934520dd5470` (2.1.0 Draft).
This report contains project findings, not private standard texts or a certification claim.

## Decision

Continue controlled feedback with trusted users, but address the five P1 issues below before
widening distribution. The application has real working functionality and useful privacy
boundaries; current test success does not establish production maturity. No confirmed P0
credential disclosure or remote-code-execution defect was found in the reviewed scope;
this is not proof of their absence and is not an independent penetration test.

**18 findings: 5 P1, 11 P2, 2 P3.** P1 means a core task, user draft or recommendation can
fail materially; P2 is a reliability, control or acceptance gap; P3 is maintenance/usability.
Four defects were reproduced with focused executable probes. Other findings distinguish
confirmed code/configuration from scenarios still needing device reproduction.

No production code, APK, user phone, connection, release or GitHub setting was changed.
Temporary test probes were removed from normal source sets and retained as audit evidence.
The two pre-existing license-manifest working-tree differences were not modified.

## Findings register

| ID | Priority | Finding | Evidence status |
| --- | --- | --- | --- |
| F01 | P1 | QR camera and guide too small | Code, history and fresh screenshots |
| F02 | P1 | Unsaved editor draft lost on state restoration | Reproduced on emulator |
| F03 | P1 | Editor closes before persistence succeeds | Confirmed asynchronous control flow |
| F04 | P1 | AI prose validator accepts facts attributed to the wrong person | Reproduced JVM probe |
| F05 | P1 | Ten-minute task deadline defeats slow model downloads | Confirmed timeout/deletion paths; throttled transfer not run |
| F06 | P2 | Model compatibility admission occurs after downloading weights | Confirmed ordering |
| F07 | P2 | “Add only new” creates duplicate contacts | Reproduced with in-memory Room |
| F08 | P2 | Ambiguous duplicate aborts the whole batch despite “skipped” copy | Reproduced with in-memory Room |
| F09 | P2 | QR guide and detection region do not agree | Confirmed full-frame decoder |
| F10 | P2 | Invalid QR receives success feedback and requires manual retry | Confirmed code path; live optics not run |
| F11 | P2 | Camera failure/permission recovery states are incomplete | Confirmed state model; OEM cases pending |
| F12 | P2 | Network operations materialize full records and images | Structural scaling risk; desktop engine measured separately |
| F13 | P2 | Recreation during backup document selection can silently abandon export | Confirmed callback/state path; picker recreation pending |
| F14 | P2 | Main has no enforced branch protection or rulesets | Live GitHub settings |
| F15 | P2 | Acceptance suite misses critical primary-task and failure paths | Test inventory and new probes |
| F16 | P3 | Release automation and direct-download URL are fixed to v1.0.0 | Workflow/script/README inspection |
| F17 | P2 | Published privacy/support documentation remains provisional | Published distribution documents |
| F18 | P3 | First-use AI prerequisites are difficult to discover | UI/code review; user study needed |

### F01 — QR capture area regressed

`ScannerScreen.kt:245-272`, `DesignSystem.kt:75-77`, `ScannerViewfinder.kt:70-87`.
Commit `03b2c2a` replaced remaining-space sizing with `max(120 dp, height * 0.3)`.
The guide subtracts 28 dp on each side. The fresh 320 dp captures show a roughly 120 dp
preview with a 64 dp guide even while ordinary-size text leaves unused space below.
At 150% font scale, gallery/import actions require scrolling. Making buttons accessible
was necessary, but reducing the camera globally was not an adequate solution.

Correction: width-aware portrait camera area, guide overlaid inside it, compact reachable
controls, and a separate short-height/large-font fallback. Acceptance: measured bounds and
real scanning at 320/360/393 dp, portrait/landscape, 100/150/200% font size, granted/denied
permission. Do not solve this by enlarging the border inside the same short preview.

Evidence: [normal text](visual/light-320-font100/scanner.png),
[large text](visual/dark-320-font150/scanner.png), [original focused audit](../REPORT.md).

### F02 — Contact/card drafts do not survive recreation

`ProfileEditor.kt:64-109` holds draft, facts and date in `remember`; `EidoApp.kt:96-97`
also holds the editing record in non-saveable state. `ImageCropDialog` similarly retains
gesture state only in composition. Back-button confirmation does not protect recreation.

Probe: edit “Audit original” to “Audit edited”, emulate saved-instance-state restoration,
and observe “Audit original” again. No save or discard was requested. This is a Compose
restoration reproduction, not a physical rotation demonstration; Android recreation also
recreates these non-saveable owners.

Correction: retain a bounded draft and editor identity in a ViewModel/SavedStateHandle or
an explicitly owned draft store; avoid putting large image blobs in a Bundle. Acceptance:
rotation, locale change, background process recreation, image picker return and explicit
discard all preserve or discard exactly the intended draft.

### F03 — Failed save loses access to the edited draft

`EidoApp.kt:525-529` calls `vm.save(...)` and immediately sets `editing=null`.
`NetworkViewModel.work` launches persistence asynchronously. A storage/capacity error
therefore appears after the form has already closed; the caller retains no edited draft.
`CardPhotoScreen.kt` similarly invokes save and discards the OCR draft immediately.

Correction: await an operation-specific success result before closing; show progress and
prevent repeat submits while keeping the draft on error. Acceptance: injected disk-full,
database failure and contact-capacity failures leave edits intact and allow retry/cancel.
This finding is control-flow confirmed; no physical disk was filled to reproduce it.

### F04 — Token grounding does not preserve person/fact relationships

`ResponseValidator.groundedAnswer` builds one vocabulary set across all returned contacts.
It checks words and allowed IDs, not which person owns each fact. The probe supplies Lucia
with Spanish and Daniel with German, references Lucia, and submits “Lucia habla German”.
The validator accepts that false statement. No model or real contact is used in the probe.

This affects optional generated explanations, not deterministic eligibility/ranking. It
does not prove that the local model generated this sentence in normal use; it proves the
claimed validation barrier cannot reject it if generated.

Correction: have the model select validated per-person fact references and render prose
from those references, or use deterministic explanations. Do not rely on a global word
allow-list as factual verification. Acceptance: cross-person attributes, reversed roles,
negation, invented relationships and misleading references must be rejected or replaced by
an explicitly factual fallback. Preserve independent consent and read-only search.

### F05 — Slow model installation repeatedly loses progress

`IntelligenceViewModel.activate` uses `work(background=true)` and `executeWork` applies
`withTimeout(600000)` to the entire download plus initialization. `ModelStore.download`
deletes the partial file on `CancellationException`, including timeout cancellation.
The model is 613,722,264 bytes: even ignoring verification/initialization, transfer needs
more than 1,022,870 bytes/s (about 8.18 Mbit/s) to fit ten minutes from zero.

Correction: separate download lifecycle/deadline from inference; retain resumable partial
data on timeout/process interruption, distinguish explicit discard, and verify before use.
Acceptance: throttled download exceeding ten minutes, interruption/resume, corrupt partial,
server range refusal, cancellation and remove. No model download was made for this audit.

### F06 — Resource checks occur after the expensive download

`IntelligenceAvailability` enables installation based on consent/busy state.
`activate` downloads before `LiteRtIntelligenceProvider.initialize` calls
`DeviceCapabilityDetector.requireCapacity`. Admission requires a supported 64-bit ABI,
3 GiB recommended memory plus 1 GiB reserve **available**, and acceptable thermal status.
A device can spend roughly 614 MB of data only to be rejected afterward.

Correction: preflight stable compatibility and available resources before offering the
download, disclose prerequisites and recheck volatile resources before initialization.
Do not lower memory requirements without measurements. Acceptance: unsupported ABI,
insufficient available RAM, thermal pressure, storage shortage and recovery.

### F07/F08 — Duplicate-import behavior contradicts the choices

`LocalRepository.importContacts:176-195`, `ImportPreviewDialog:42-78`, localized
`import_new`/`import_help`. With `merge=false`, `!merge || matches.isEmpty()` always creates
a new identity. A matching email produces two records in the probe, although the action
says “Add only new”. With `merge=true`, multiple matches throw inside the transaction;
a new unrelated record in the same batch is also rolled back. The help instead says
ambiguous matches are skipped. Rollback itself works correctly and prevents partial writes.

Correction: define add-new/merge/ambiguous policy explicitly and implement the preview and
commit from the same classification. Display imported/updated/skipped counts. Acceptance:
unique matches, ambiguous matches, duplicates within a file, case/phone normalization,
capacity limits and concurrent edits. Never silently choose a duplicate to overwrite.

### F09/F10/F11 — QR guidance, success and readiness need separate states

F09: ZXing receives offset 0,0 and full analysis dimensions; the visible guide does not
restrict detection. A two-code optical test remains necessary. Map guide/preview/sensor
coordinates correctly before restricting detection, including rotation and crop.

F10: `ScannerScreen` sets consumed/success and vibrates before `NetworkViewModel.preview`
validates the card. Invalid input leaves `imported=null`, so `previewOpen` does not change
and its reset effect does not restart scanning. “Scan again” exists, but success feedback
is misleading. Validate first and provide a clear unsupported-card recovery state.

F11: viewfinder readiness uses permission rather than successful camera binding. Bind
failures report only a generic error; permission is not explicitly refreshed after an
external settings round trip. Add permission/loading/ready/error/retry states. Validate
missing/busy camera, denial, settings return, background/foreground and app lock.

### F12 — Full-record materialization limits practical scale

`LocalRepository.contacts()` reconstructs all contacts and facts, including embedded
Base64 images. `observeContacts()` reloads that snapshot on invalidation. Manual search
also loads all contacts after FTS; assistant tools load snapshots repeatedly for consent
revalidation. The network list filters/sorts in Compose `remember`, on the UI thread.
The 10,000-contact cap does not itself bound memory to a mobile-safe amount; legal records
with three sizeable images can collectively contain gigabytes of encoded data.

Correction: lightweight paginated summaries, separate media storage/loading, indexed
candidate retrieval and worker-owned filtering; preserve consent checks. Acceptance:
representative image-rich networks on physical low/mid-range devices, heap/jank/startup
measurements, and indexed-result parity. Desktop no-image timings below are not evidence
that Room, UI or mobile memory meet their targets. OOM was not induced in this audit.

### F13 — Export can disappear during picker recreation

`BackupWorkflow.kt:46-63` retains the pending password in `remember`, clears it on disposal,
and silently skips export if a document result arrives without it. Clearing secrets is
appropriate; the missing recovery UX can leave a newly created empty document with no
success/error feedback after recreation during the picker.

Correction: retain non-secret pending-operation identity, ask for the password again when
necessary, and report/recover abandoned documents. Do not save passwords in a Bundle.
Acceptance: rotate/recreate while document picker is open, cancel, revoke URI access and
provider write failure. This scenario is code-path evidence, not a completed picker test.

### F14 — CI exists, but integration gates are not enforced by repository settings

Live GitHub inspection: `main.protected=false`, no repository rulesets. The signing
environment has a branch policy, but no required-reviewer rule in the returned configuration.
Exact-revision successful-run validation in the signing workflow is a useful safeguard;
it is not equivalent to protecting main or reviewing changes to that workflow itself.

Correction: enforce required checks and a deliberate review/owner-exception policy on main;
review environment protections now that the repository is public. Do not introduce redundant
builds: use the existing validation results. No settings were changed during this audit.

### F15 — Acceptance evidence is narrower than the product promise

Existing scanner tests protect action targets rather than scanning geometry. Editor
restoration, failed-save retention, duplicate import policies and relational grounding were
not protected by existing passing tests. Release smoke verifies installation/resumed activity
and observed Java crash absence, not the complete release-build feature set. Physical QR,
OCR optics, model speed/thermal behavior, TalkBack and process-kill cases remain open.

Correction: promote the reproduced failures into desired-behavior regressions when fixed;
add a small signed-release critical-flow suite and a defined hardware/assistive test matrix.
Keep opt-in prerequisites and skips explicit. Never equate lint/build or a test count with
coverage, usability or independent security approval.

### F16 — Publication procedure is tied to one release

Workflow release tag/concurrency, package version/code/docs directory and README download
path are manually fixed to 1.0.0. This is correct for today's artifact but prone to stale
links or tag collision at the next release. Artifact retention is 14 days; a later signing
attempt may need a fresh validated artifact for the exact revision.

Correction: centralize release metadata and check tag/version/code/download-link agreement;
keep immutable historical assets and exact-source provenance. Test next-version preparation
without publishing or overwriting the existing release.

### F17 — Public privacy/support materials still describe unfinished preparation

The attached v1.0.0 PRIVACY.md calls itself a draft and still asks the owner to complete
review before public distribution. SECURITY.md offers an existing private channel if
private reporting is unavailable but names no public support/security contact. This is
an operational/documentation gap, not a legal noncompliance determination.

Correction: owner-approved public privacy/support contact, reviewed current privacy text,
supported-version policy and reporting instructions. MIT code licensing and existing
third-party notices remain distinct from that review.

### F18 — First-use AI eligibility needs clearer guidance

Local consent, installed model, loaded model and per-contact assistant visibility/shared
fields are separate requirements. Defaults protect privacy, but contact-level permission
is inside the editor's Shared fields disclosure. A network can appear populated in normal
search and empty for AI without a guided explanation of which contacts/fields are eligible.
The long assistant introduction at 320 dp/150% also pushes setup content below the fold.

Correction: an explicit readiness/eligible-contact summary and contextual empty-result
guidance, preserving opt-in policy. Validate with new users rather than enabling sharing
automatically. This is a usability hypothesis supported by layout/control inspection,
not a completed user study.

## Cross-system coverage

| Area | Reviewed boundaries and controls | Result / remaining limits |
| --- | --- | --- |
| Architecture | Android-independent domain; Room/Hilt adapters; coroutine dispatch and native owner | Useful separation; large UI/state owners and 191 raw static findings remain |
| Contacts and persistence | CRUD, FTS, imports, IDs, transactions, explicit 1→2→3→4 migrations | No destructive fallback found; F02/F03/F07/F08/F12 |
| Card and channels | Shared projection, PNG/vCard/QR, restricted FileProvider cache, link schemes | Shared-field enforcement retained; no automatic sending; draft/save gaps |
| QR and OCR | Preview/decoder lifecycle, bounded image reads, optional pinned OCR, review before save | F01/F09–F11; OCR recognition/optics not newly exercised |
| Conventional search | Required evidence, synonyms, filters, ranking and comparison | Fresh domain tests pass; desktop benchmark only; scaling concerns F12 |
| Local AI | Pinned weights, voluntary download, CPU admission, planner validation, writer, cancellation | F04–F06; no new model quality/latency claim |
| External assistant | Read-only registry, independent consent, projection/rechecks, protected service | No new Gemini end-to-end execution; platform prerequisite remains |
| Privacy | No contact backend; generic notifications; local/demo separation; opt-in history | Code boundaries retained; F17/F18 and documented OS threat limits |
| Backup/recovery | AES-GCM framing, bounded lengths/KDF, staging, explicit confirmation, transaction rollback | Tests pass; F13; independent protocol review and hostile providers pending |
| UX/accessibility | Fresh light/dark 320 dp walkthroughs, 100/150% fonts, labels, errors and drafts | F01/F02/F03/F11/F18; TalkBack, 200%, landscape and real-user study pending |
| Supply chain | Pinned dependency declarations/actions, OSV refresh, notices, history hygiene | No returned Maven advisories; native-component coverage and legal review are separate |
| Distribution/operations | APK signature/hash/identity, release metadata, branch/environment settings, workflow gates | Signed artifact verifies; F14–F17 |

Security controls inspected include content-URI-only incoming intents, no automatic import
save, disabled Android backup/extraction rules, restricted non-exported FileProvider,
read-only assistant methods, independent consent with revocation checks, bounded model/image
input, hash-before-native-load, parameterized Room queries, CSV formula-prefix escaping and
sanitized notification/log metadata. These controls are not claims of complete attack coverage.
UI biometric locking is not independent database encryption. Native cancellation still waits
for callback completion and cannot guarantee recovery from a hung native runtime.

## Executed validation

| Check | Result | Evidence |
| --- | --- | --- |
| Debug/release builds and lint | Passed earlier in the same audit session; unchanged production source | [build](../build.txt) |
| Kotlin baseline gates | ktlint/Detekt passed; raw review has 191 issues, baseline unchanged | [raw findings](../detekt-raw.txt) |
| Source/contracts/Python | 185 files/0 violations; 154 Kotlin + 24 Python/0 missing; 18 Python tests passed | Initial audit command results in [focused report](../REPORT.md) |
| Fresh domain suite incl. optional benchmark | 94 passed, 0 failed, 0 skipped | [counts](evidence/domain-counts.json), [execution](evidence/domain-benchmark.txt) |
| Existing Android suite, API37 | 59 passed, 20 prerequisite skips, 0 failed | [direct runner](../direct-instrumentation.txt) |
| New Room/editor probes | 3 observed defects reproduced, 0 probe errors | [probe output](evidence/behavior-probes.txt) |
| New grounding probe | False person/language association accepted | [JUnit](probes/grounding-result.xml) |
| Visual walkthroughs | 3 tests each, light 100% and dark 150%, 320×640/160 dpi | [light](evidence/visual-light.txt), [dark](evidence/visual-dark.txt) |
| OSV Maven query | 146 inventory rows; no returned vulnerable coordinates | [dependency evidence](evidence/dependency-audit.json) |
| Repository hygiene | 2,088 tracked paths/2,928 historical blobs; 0 configured-pattern findings | [hygiene](evidence/hygiene.json) |
| Published APK | Signature verified; code19/min29/target36; hash matches GitHub asset | [signature](evidence/apk-signature.txt), [GitHub](evidence/github-settings.json) |

APK SHA-256: `287de55bb42ec125bb460904735cffafee445e924644534745b65a4d1dcca639`.
Certificate SHA-256: `5d24738d06651bedfe477bed82f1c450ddc6afe1da01c441755a1a2b9a4c1983`.
The existing local signed file was reverified; no 95 MB re-download was needed. GitHub API
confirms the published asset digest. No APK was rebuilt for publication or re-signed.

The Android Gradle host runner was blocked by a missing offline UTP dependency; direct
AndroidJUnitRunner executed the tests on emulator-5556 instead. See the [original blocker](../gradle-instrumentation-blocker.txt).
No physical S110 tests, model/OCR downloads, API29 rerun or network-setting changes occurred.
The audit-created emulator was stopped afterward.

The four new probes assert the observed faulty behavior to establish a reproducible finding;
their green result means **defect reproduced**, not desired behavior passed. Sources are
archived as `.kt.txt` in [probes](probes/README.md), outside normal test discovery. They
must be inverted into correct-behavior assertions when implementing fixes.

### Desktop engine measurements

JDK21.0.8, Windows11, synthetic text-only records, one 50-record warmup and three measured
runs per size. Median / observed range: 50 contacts 3.59 ms (3.54–4.60); 100 contacts
7.73 ms (7.63–14.24); 1,000 contacts 135.37 ms (116.11–203.91); 10,000 contacts
726.99 ms (706.11–843.76). The out-of-product-cap 50,000 case was 2,471.31 ms
(906.05–3,723.72). [Raw measurements](evidence/scalability.json).

This excludes Room, images, UI, local-model inference and phone hardware. Three samples
are insufficient for p95/steady-state claims; post-run used heap is not peak memory.
The benchmark verifies mandatory-result criteria and illustrates scaling, not launch readiness.

## Correction sequence and acceptance gates

1. **Protect work and truth:** F02/F03 draft and save lifecycle; F04 structured per-contact
   explanations. Add desired-behavior regressions before changing production behavior.
2. **Restore primary capture:** F01/F09–F11; preserve touch targets while expanding the
   actual camera. Verify optical QR capture with two cards and invalid-to-valid recovery.
3. **Make first use reliable:** F05/F06 downloads/admission, F07/F08 import policy,
   F13 backup picker recovery and F18 eligible-contact guidance.
4. **Prepare wider distribution:** F14 protected integration, F15 signed critical flows,
   F17 approved support/privacy text, F16 reusable version metadata.
5. **Measure realistic scale:** F12 paginated/media-rich networks on representative phones,
   cold/warm AI latency and memory/thermal behavior with existing verified weights.

No blanket compliance approval, coverage percentage or independent cryptographic/legal
review is inferred. Physical QR/OCR, native hangs, real-user usability, assistive technology,
OEM background behavior and external-assistant execution remain explicit acceptance work.
