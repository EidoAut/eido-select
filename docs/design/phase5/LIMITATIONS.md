# Phase V limitations and decisions

## AI evidence

The complete baseline CPU corpus on the physical S110 finished all 54 cases in 1,735.566 seconds. Retrieval/tool checks passed 52/54; accepted generated explanations were 0/11 attempts with nonempty results. A completed JUnit invocation does not make all quality cases pass. The full synthetic report is in `evidence/baseline-corpus-cpu.json`.

- q07 asks for Android with Kotlin. The planner makes Android a mandatory service, while the fixture records Kotlin without that Android service. Returning no contact is conservative; Kotlin alone must not be presented as proof of Android expertise. The corpus's skill-only oracle is too coarse to settle the whole request.
- q30 incorrectly adds Germany as a mandatory location when the user asks for German speech. A deterministic guard now prevents an unmentioned location from becoming mandatory; the refined physical CPU corpus confirms this case now passes.
- Generated prose remains experimental. Vocabulary validation is conservative and is not a general proof of semantic entailment. No validator is weakened to increase the acceptance count.

The refined run completed 54 cases in 1,223.086 seconds, with 53/54 retrieval/tool checks and 1/11 accepted writer attempts. The remaining q07 mismatch is retained, not relabelled as a pass. Deterministic results remain available when writing is rejected. One separate single-contact writer diagnostic passed; that isolated result does not establish general writing reliability.

## Interaction and lifecycle

Automatic model loading requires an installed model and existing local consent. It never downloads a model or reverses revocation. Completion notifications require Android permission and may also be disabled at channel/system level. Process death can interrupt native work; the service is not silently restarted and does not fabricate completion.

Editor drafts remain an existing process-death limitation. A full non-destructive image editor is deferred: retaining source images would require separate bounded private storage, cleanup rules and export projection. Existing sanitized bounded image storage, gesture crop, palette, templates, sharing and privacy are preserved.

## Optional graph

The isolated graph represents shared attributes, not relationships. It is not integrated: its mobile focus order, dense-edge layout and scaling costs have no demonstrated benefit over the accessible list and comparison. No performance claim is made for a production graph.

## Validation boundaries

The first 360 dp baseline visual run passed three fixture tests. At 320 dp/font 150%, two baseline fixtures timed out while waiting for demo preparation. That failed run is retained separately and its images are not accepted as fresh evidence. An emulator System UI failure dialog was also detected and dismissed before the accepted baseline run. Manual TalkBack, production distribution approval and native Gemini remain separate acceptance tasks.
