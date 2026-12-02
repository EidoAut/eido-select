# Device compatibility

Conventional features retain Android API 29 minimum. Local inference checks 64-bit ABI, current available memory, thermal status and installed model integrity. RAM reservations are conservative admission estimates, not measured peak guarantees. CPU is the initial explicit choice. GPU is offered as a trial; initialization fallback is reported. GPU generation failures surface as errors. NPU remains unavailable until a matching runtime/artifact/device is validated.

Connected phone: S110 / M22P, Android 13 API 33, MediaTek MT6789V/CD, arm64-v8a, approximately 12 GB physical RAM. It has no AppFunctions service, which does not block the local assistant. Measured evidence belongs in INTELLIGENCE_BENCHMARKS.md. Emulator results must be labeled separately.
