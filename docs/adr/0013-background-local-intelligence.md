# ADR 0013: User-visible background local intelligence

Status: implemented. Validation and remaining acceptance boundaries are recorded in [Phase V validation](../design/phase5/VALIDATION.md).

## Request

The owner requested a status bar, continued work while using other screens or apps, a completion notification, and automatic loading of the installed AI by default.

## Decision

Retain the intelligence ViewModel in a process-owned ViewModelStore rather than the Activity store. The existing Hilt factory constructs it once; no Activity context enters its dependencies. Activity recreation and navigation therefore do not cancel the user's operation. The non-exported foreground service observes a separate metadata-only task monitor. It does not own another inference runtime or duplicate search logic.

Use a `specialUse` foreground service for user-visible local language-model inference. Its manifest subtype describes the actual use case. Start from the visible app, never boot or a remote trigger. The service is `START_NOT_STICKY`; process death does not fabricate completion or silently restart a task. A bounded partial wake lock and ten-minute operation timeout prevent indefinite background ownership. Cancellation continues to respect native-runtime completion before release.

The persistent notification contains only generic task phase, cancel and open actions. Completion opens Intelligence through the existing app lock. It never includes query text, contact names, search counts or generated content. Android 13+ notification permission is requested once; denial leaves in-app progress available. A denied permission cannot be described as a delivered alert.

Automatic loading defaults on, has a settings toggle, requires existing local-AI consent and an installed verified model, and cannot download weights or regrant revoked consent. No network, tethering or USB settings change.

## Platform references

- [Foreground service types](https://developer.android.com/develop/background-work/services/fgs/service-types)
- [Starting a foreground service](https://developer.android.com/develop/background-work/services/fgs/launch)
- [Notification permission](https://developer.android.com/develop/ui/views/notifications/notification-permission)

Store review of the declared foreground-service type remains a distribution prerequisite, not a claim of approval. Android/OEM process termination can interrupt work; the design guarantees no false completion, not immunity to process death.
