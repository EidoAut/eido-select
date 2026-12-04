# Current limitations

- Development version 0.8.0 is not a certified or approved production release. The repository remains private and main is not merged.
- Production storage supports 10,000 contacts. The desktop 50,000-record engine benchmark does not raise that limit. UI observation still loads complete contact records; measured scaling and memory costs are release considerations.
- Qwen is optional, requires compatible hardware and approximately 614 MB of weights plus runtime/cache memory. CPU is the only supported backend. No alternative/cloud model is configured.
- Native cancellation waits for completion. A runtime that never reports completion can leave work stopping indefinitely; coroutine timeouts cannot guarantee native termination.
- Generated explanations are often rejected by grounding validation. Deterministic results remain available. The model is not a source of professional truth.
- EIDOSEC2 supports bounded large archives, but temporary disk capacity and document-provider behavior constrain exports/restores. Its framing protocol still needs independent security review before a production claim.
- Biometric locking is a UI gate, not separate database encryption. Deletion does not promise forensic erasure.
- Gemini invocation is not validated; AppFunctions availability depends on platform/provider support. Local intelligence is independent of it.
- Source complexity/KDoc debt, third-party native license coverage, release signing/owner license decisions and hardware/accessibility matrix coverage are tracked in the Phase VI readiness report. Passing a build does not resolve them.
