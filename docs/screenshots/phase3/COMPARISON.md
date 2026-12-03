# Phase III visual comparison

Actual app captures on a disposable Android API 37 emulator, 320 x 640 pixels at 160 dpi (320 dp width). Only synthetic owner/contacts are used. `before` is 0.3.0; `after` is 0.4.0 with the same six-contact/owner fixture. Ordering timestamps are recreated, so these are visual workflow comparisons, not pixel-golden tests. English and Spanish are both captured.

| Workflow | Before | After |
| --- | --- | --- |
| Overview / branded header | [Before](before/en-overview.png) | [After](after/en-overview.png) |
| Network | [Before](before/en-network.png) | [After](after/en-network.png) |
| Contact search results | [Before](before/en-search-results.png) | [After](after/en-search-results.png) |
| Filters | [Before](before/en-filters.png) | [After](after/en-filters.png) |
| Professional profile | [Before](before/en-profile.png) | [After](after/en-profile.png) |
| Editing | [Before](before/en-editor.png) | [After](after/en-editor.png) |
| Intelligence without a model | [Before](before/en-intelligence.png) | [After](after/en-intelligence.png) |
| Engine recommendations | [Before](before/en-recommendations.png) | [After](after/en-recommendations.png) |
| My Card | [Before](before/en-card.png) | [After](after/en-card.png) |
| Scan | [Before](before/en-scan.png) | [After](after/en-scan.png) |
| Settings | [Before](before/en-settings.png) | [After](after/en-settings.png) |

Equivalent `es-` files show Spanish. `large-font/` repeats these workflows at 150% font scale on the same small screen. The header uses the original published raster at its original proportions. Exported owner artwork is unchanged by app branding.

## Conversation and stress presentation

[Conversation](after/conversation.png), [expanded evidence](after/evidence.png) and [extensive skills](after/extensive-skills.png) mount the actual production Compose components with explicit synthetic test fixtures. They cover a long name/company, initials without a photo, missing/contradictory criteria and a scrollable 40-skill section. They are **presentation tests, not model inference or new AI accuracy evidence**. The conversation uses the factual fallback because that is an actual supported output state.

No matched new before-conversation fixture was captured: 0.3.0 emulator had no activated native model. The [historical conversation capture](../intelligence-chat.png) is available for context but is not a controlled before/after comparison. Engine recommendation screenshots do not claim that a model ran. Physical presentation captures, when recorded in `physical/`, use the storage-independent synthetic component test, not the user's contacts.

Review includes actual captures, font scaling, wrapping, original-logo visibility and separation of user/engine messages. Token contrast evidence is in `../../validation/phase3/contrast.json`. TalkBack and broad tablet/landscape coverage remain unverified.

Physical captures passed on the phone before the final unsupported-criteria/fallback wording and search-label resource corrections. They are preserved unchanged as evidence of that physical layout run. Final wording is checked in the final emulator captures; the final APK was subsequently installed on the phone, whose screen had locked again.
