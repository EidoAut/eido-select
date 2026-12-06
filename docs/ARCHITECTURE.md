> Phase VII ownership update: retained intelligence sessions live in `ui`, bounded image primitives in `media`, repository selection in `data`, dispatchers in `execution`, and native cleanup in `intelligence`. See [ADR 0022](adr/0022-auditable-beta-preparation.md) and [measured package graph](validation/evidence/package-dependencies.json).

# Architecture — 0.8.0

The two-module boundary remains unchanged. `domain` contains immutable contracts, validation, deterministic evidence/ranking, formats, privacy projection and authenticated backup framing. It has no Android dependency. `app` owns Compose state, Room, platform integrations, model storage and native inference.

## Intelligence

Natural-language input → pinned local Qwen3 interpretation → validated structured criteria → editable criteria → read-only authorized tools → deterministic evidence/ranking → grounded presentation. Optional generated explanations are accepted only after grounding validation. Missing mandatory evidence excludes eligibility; model prose is never evidence. Conventional search works without a model.

`IntegratedModel` is the fixed product manifest, not a catalog. There are no embeddings, vector tables, semantic score contributions, model tiers or model-selection UI. `LiteRtIntelligenceProvider` owns one native dispatcher. It rejects concurrent admission and stops admission during release. Native cancellation awaits completion before conversation/engine close. A coroutine deadline is not a native termination guarantee.

## Storage and UI

Room schema 4 has explicit upgrade paths from schemas 1–3. Real/demo stores remain separate. Repository updates are transactional. Compose screens render state and send events; `BackupViewModel` owns archive operation state while `BackupService` owns URI streams and staging databases. `RoomBackupStore` handles consistent snapshots and atomic replacement. No new Gradle module was introduced.

`EidoApp` delegates backup dialogs/launchers/status to the backup workflow. Shared evidence matrices, comparison rows, design tokens and card rendering remain authoritative reusable components. The current contact UI still observes complete contact lists; the measured scaling limits are documented rather than hidden behind a claim of full pagination.

See [database](DATABASE.md), [intelligence](LOCAL_INTELLIGENCE.md), [backup decision](adr/0015-streaming-authenticated-backups.md), [Phase VI evidence](engineering/phase6/ASSESSMENT.md).

## Data and authority diagram

```mermaid
flowchart TD
  U[User query] --> UI[Compose and ViewModel]
  UI --> O[Intelligence orchestrator]
  O --> Q[Verified Qwen3 INT8 / CPU]
  Q --> P[Validated structured plan]
  P --> E[Editable criteria]
  E --> T[Read-only tools]
  T --> C[Current consent and field projection]
  C --> R[Room repository]
  R --> D[Deterministic evidence and ranking]
  D --> V[Verified result presentation]
  V --> W[Optional grounded writer]
  UI --> M[Conventional search]
  M --> F[Bounded FTS literal candidates]
  F --> D
  M --> R
```

FTS candidates help conventional search ordering; synonym matching and mandatory evidence are still evaluated by the deterministic engine. The assistant path ranks current authorized projections. No vector or external AI service is present.

## Backup ownership diagram

```mermaid
sequenceDiagram
  participant UI as User / BackupViewModel
  participant S as BackupService
  participant Temp as Private staging Room
  participant Target as Selected real/demo Room
  UI->>S: Select archive and provide transient password
  S->>Temp: Authenticate and validate bounded records in one transaction
  Temp-->>S: Valid counts, references and media
  S-->>UI: Prepared manifest
  UI->>UI: Explicit replacement confirmation
  UI->>UI: Revoke assistant consent
  UI->>S: Commit prepared restore
  S->>Target: Atomic clear and insert
  Target-->>S: Commit or rollback on failure/cancellation
  S-->>UI: Completion / sanitized failure
  UI->>Temp: Close and remove staging
```
