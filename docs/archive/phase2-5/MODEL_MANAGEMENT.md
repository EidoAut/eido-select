> Historical snapshot before Phase VI. Not current product or release evidence.

# Model management

Open Settings > Advanced for model management. Download a listed model voluntarily, or import the exact corresponding `.litertlm` file using Android's file picker. An import must match the catalog length and SHA-256. Unknown binaries are rejected. Files are streamed to a private temporary path, size bounded, hashed, fsynced and atomically renamed. Cancellation and integrity failures remove incomplete files. Transient network errors retain a private partial file for HTTP Range resumption; responses must match the pinned total length and full SHA-256. A server ignoring Range causes a clean restart. No partial file is loadable.

Select CPU or GPU to load a generation model. GPU initialization failure permits CPU fallback only after a new capacity check. Deleting the active model releases its engine first. The semantic model has an explicit index rebuild action. Contact writes invalidate vectors; retrieval fills missing/changed entries, never recomputing unchanged vectors on every search.

The versioned ModelCatalog pins Hugging Face revisions and LFS SHA-256. Adding a model requires verifying license, artifact format, backend support, size and digest, then real-device evaluation. Advanced is a hardware tier, not a subscription. No Standard model is labeled validated without measurements.

Install with `scripts/install-device.ps1 -Build`, or download an APK onto the phone and allow installation from that source. Ordinary ADB installation uses `install -r` and preserves user data. Release bundles remain unsigned and need the owner's production signing process. Model weights are not in Git.

In 0.3.0, ordinary activation is in Settings > Local intelligence. Full catalog/backend/benchmark/import/delete/index controls are in Settings > Advanced. The UI displays download size before an explicit download action. No model weights are bundled or fetched automatically during app startup.

Simple activation uses CPU after a GPU corpus stall on the connected S110. GPU remains selectable in Advanced; initialization fallback does not guarantee recovery from a later native inference stall.
