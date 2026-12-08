# Audit remediation — review branch

Date: 2026-12-08. Branch: `codex/audit-remediation`.
Baseline: `48e345e46a76045b6453abcb1f9acbabf2f854cc`.
Standards: `42be6f8fcef9eb77df7e3df012d7934520dd5470` (2.1.0 Draft, project adoption; no certification claim).
Implementation revision and final executions are recorded in VALIDATION.md after the implementation commit.

## Changes and acceptance boundaries

| Finding | Implemented correction | Remaining acceptance |
| --- | --- | --- |
| F01, F09 | Width-driven square camera with common preview/analysis viewport and centered guide fraction; geometry regression | Optical cards, landscape and OEM cameras |
| F02 | ViewModel and bounded private atomic checkpoints; raw input, editor identity and crop state restoration | OS kill immediately before an asynchronous checkpoint can lose the latest edit; hostile picker/provider testing |
| F03 | Close only after confirmed persistence; failure leaves the editor and retry available | Physical disk exhaustion is simulated through failing storage, not induced |
| F04 | Per-person validated fact indexes and application-rendered literals; no arbitrary model prose accepted as evidence | Native planner/writer quality with installed weights |
| F05, F06 | Compatibility/storage admission before network; no inference deadline on transfer; preserve verified resumable prefix; explicit removal | Slow network transfer and hardware capability matrix |
| F07, F08 | Shared preview/transaction planner; skip existing/ambiguous identities, merge unique identities and report committed counts | Large heterogeneous external files |
| F10, F11 | Validate QR before success feedback; continue on unsupported QR; visible binding errors/retry and permission refresh | Physical invalid-to-valid QR recovery and settings/OEM behavior |
| F12 | Non-destructive schema 5 summaries omit media; search/filter off main; load media only for visible rows/details | All text summaries remain exhaustive to preserve search parity; image-rich low/mid-range heap/jank measurements remain open |
| F13 | Choose destination before asking password; restore non-secret operation state; explicit abandoned-document cleanup | System-picker process death and provider failure matrix |
| F14 | Protected main, existing required checks, admin enforcement, blocked force push/deletion, signing reviewer, private security reports | Single owner can approve signing; this is not independent review |
| F15 | Promoted defect regressions; added failed-save, migration, partial-file and scanner-size coverage; actual-APK navigation smoke | Signed release smoke runs on future authorized distribution; physical QR/OCR, native IA and TalkBack are not claimed |
| F16 | Central prepared version/code and separately published download version, metadata gate and parameterized packaging | Preparing 1.0.1/code20 does not publish it; published 1.0.0 link stays intact |
| F17 | Current privacy text, supported-version policy and working private advisory/public support routes | Existing immutable v1.0.0 attachment is not replaced; owner/legal review remains separate |
| F18 | Show model setup before introduction and exact eligible/total network counts with sharing guidance | First-user usability study |

Additional regression: CameraX 1.5.1 crashed on the API37 emulator with dynamic-range profile 8192. Pinned 1.5.2 fixes the upstream defect; the previously failing test now passes. Updated exact AAR hashes and bundled notices. Old notice files remain as historical attribution, not active dependency declarations.

## Evidence interpretation

Code corrections are implemented for the complete findings register; not every physical acceptance criterion is closed. No phone/user storage or tethering was touched. No model or OCR weights were downloaded. Build dependencies were resolved for the CameraX patch only. No signing key, main merge, repository visibility change or release publication was performed.

The initial full Android run exposed two failures: restored list position and CameraX binding. Both were fixed and the two isolated retests passed. Failed initial logs are retained locally and summarized here, rather than omitted from the outcome.

Raw Detekt review reports 186 findings (previous audit 191). The existing baseline file is unchanged. Current findings concern tracked long/complex functions, numeric constants, string form and existing exception patterns; zero unbaselined findings pass the gate. This is not a claim of zero technical debt. The moved existing EidoApp navigation owner has an explicit local size/complexity rationale in ADR 0018.

The dependency notice manifest already had line-ending-only local differences before this work. Its CameraX entries now have intentional version/hash updates; the separate native OCR manifest was left unstaged and untouched.
