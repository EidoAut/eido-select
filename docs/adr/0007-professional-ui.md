# ADR 0007: Shared professional UI and scoped destination state

Status: accepted. Date: 2026-12-03.

## Context

The functional card directory needs a recognizable identity and professional discovery workflow without changing inference authority, persistence or privacy contracts.

## Decision

Use the existing original published EIDO raster logo unchanged in a reusable compact application header and the adaptive launcher/splash. No official vector or green logo is available; preserve the asset proportions and document replacement. Owner card artwork remains owner-controlled and exports are not forcibly branded.

Centralize the obsidian/surface/text/titanium/status palette in EidoTokens, retain Manrope and restrained green actions. Reuse EidoContactCard, ContactAvatar, ContactActions and EidoIntelligenceResult across overview, conventional and local-AI results. Evidence uses engine matches, unknowns and unmet criteria; numeric ranking scores are not presented as compatibility percentages. Distinguish generated explanation messages from engine fallback/data messages.

Professional profiles group existing facts into competencies, sectors, availability, relationship and private notes. There is no invented project history, mobility preference or new data model. Interaction registration opens a separate dialog. Missing information is explicitly limited to facts not recorded, never a claim of inability. Sharing retains the existing selected-field projection.

SaveableStateHolder scopes search, filters and list position to each destination so opening a dossier does not discard discovery context. The editor requires explicit discard for dirty drafts, including system Back. Drafts remain in memory; process-death persistence is not claimed. Existing private app lock continues to gate secondary dialogs.

## Consequences

No Room schema/migration, runtime/model, domain ranking, assistant API or consent changes are needed. Images retain existing private bounded storage and backup/deletion behavior. UI test fixtures are isolated to instrumentation, never shipped as working inference. Native model quality limitations from phase II remain unchanged and require separate evidence.
