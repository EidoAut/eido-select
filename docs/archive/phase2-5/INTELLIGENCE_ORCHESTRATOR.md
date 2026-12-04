> Historical snapshot before Phase VI. Not current product or release evidence.

# Intelligence orchestrator

States: IDLE, INITIALIZING, INTERPRETING, EXECUTING_TOOL, GENERATING, COMPLETED, CANCELLED, ERROR. Runtime initialization belongs to the Android owner; the domain orchestrator handles interpretation through completion.

Each turn checks local consent, provides the previous structured plan and ordered candidate IDs, collects a bounded plan, validates and executes one tool, builds a compact projection of at most five contacts, requests an explanation, validates references and rechecks authorized results before publication. Contact cards are exclusively domain results.

Twelve messages remain in memory. New conversation clears messages and structured state. History is not persisted by default. An explicit setting enables bounded private JSON history. Revoking local consent, changing contacts, disabling history or starting a new conversation deletes saved history. Native conversations close after each stage. Cancel sends native cancellation and waits for completion before releasing the conversation.

The interpreter proposes a structured request; the search engine alone admits and orders contacts. The writer receives result data and UI output language, not the original user question, and has no retrieval capability. Both generative stages currently share the installed model. See ADR 0005.
