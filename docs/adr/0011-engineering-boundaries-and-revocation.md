# ADR 0011: Explicit operation ownership and revocable read boundaries

Status: proposed for review in the engineering refactor PR. Date: 2026-12-03.
Owner: EIDO Select maintainers. Reference: pinned standards in STANDARDS_ADOPTION.md.

## Context

The two-module architecture is appropriate for the app's size. Moving to many
Gradle modules or introducing generic use-case wrappers would add coordination
without fixing the observed races. However, deferred editor work selected its
repository when executed; native embeddings could resume on different IO threads;
tool completion only checked global consent after potentially lengthy retrieval.

## Decision

Keep the modules and schema. Split domain inference contracts, tools, prompts,
validation, orchestration, conversation management and vectors into cohesive files.
Introduce ManagedContactRepository and ContactStores for editing and mode selection;
retain ContactRepository for domain consumers. Expose a narrow EmbeddingStore
instead of the Room DAO. Inject runtime/store/history dependencies through Hilt.

An editing operation captures its repository and observation generation at submission.
The operation mutex encloses busy/error lifetime; stale queued work is discarded and
completed old-mode work cannot publish into the new mode. A started save may finish
in its originally selected database. Mode observation uses structured collectLatest.

Tools re-read authorized projections before returning results and reject changed
evidence rather than constructing a recommendation from mixed snapshots. Consent
is checked after suspended reads. External functions also capture the current mode.
No assistant mutation operation is added. There remains no transactional lock across
human consent edits and delivery to an external process; checks occur immediately
before return and cannot retract data already delivered with authorization.

Each native embedding engine has one dedicated owner dispatcher from initialization
through close. Hash verification precedes load. Generation callbacks use bounded
nonblocking delivery and character limits; overflow fails the consumer and follows
cancel, native-completion await, close. A process-owned cleanup scope survives the
ViewModel's cancellation. Never close a still-running native engine just to satisfy
a timeout. A defective native callback can therefore delay cleanup; this is tracked.

## Alternatives and consequences

Keeping pool-based embedding ownership violates the native lifecycle contract.
Serializing every app operation behind one global lock would block unrelated UI and
cannot make external assistant delivery atomic. The selected narrow seams support
isolated race regression tests without replacing working Room or inference adapters.
Fresh permission checks and SHA-256 verification add read/CPU cost; correctness
takes priority. No schema, card format, scoring rule or mandatory evidence changes.

## Validation and rollback

Regression tests cover suspended revocation, per-field changes, generation bounds,
mode-switch publication, pending-intent replacement and unique exports. Existing
migration/QR/engine/Android and opt-in physical model tests remain required. See the
refactor report for executed results, not promises. Rollback reverts application
commits; schema version 3 and existing data remain compatible. Do not merge before
review; no additional production approval is implied.
