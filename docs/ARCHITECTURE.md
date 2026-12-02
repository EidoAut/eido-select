# Architecture

The app is a private relational intelligence tool, not a social network. The domain depends only on JVM standard libraries, Kotlin serialization and Flow. Android, Room, Compose, Hilt and AppFunctions do not enter domain code.

`NetworkViewModel` owns observable UI state. Compose screens dispatch user actions; repositories perform transactional storage. `LocalRepository` implements `ContactRepository`. Hilt supplies the provider of two independent repositories and DataStore settings. Both UI and AppFunctions call the same engine and codecs. AppFunctions project authorized fields before searching, preventing hidden evidence from affecting returned scores.

Two physical database files separate real and synthetic data. Mode changes cancel the prior observation and reset search/profile state. No demo data is inserted during normal startup. Import preview never writes. Merge and restore require explicit UI confirmation. Restore revokes assistant consent and contact opt-ins.

The UI uses a single activity and state-based navigation with system Back handling. Five top-level destinations preserve a small MVP. Detail, settings and editor are subordinate screens. Domain algorithms are independently tested. IO work is dispatched away from the UI thread; Room suspending operations use its executor. Camera analysis has a dedicated executor.

There is no networking module because the MVP makes no network requests. There is no embedded LLM. A future semantic provider should implement a separate interface while keeping deterministic evidence and authorization enforced at the application boundary.

See ADRs for the deliberate two-module and hybrid relational schema decisions. Photo/logo storage, reminders delivered by the OS, optional biometrics and richer company/opportunity management remain release backlog items, not simulated features.
