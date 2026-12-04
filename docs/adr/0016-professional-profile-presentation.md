# ADR 0016: Professional profile presentation and plain-language assistant

Status: accepted by owner request, 2026-12-04. Supersedes the provenance-disclosure presentation in ADR 0012; evidence and consent rules remain unchanged.

## Context

The owner requested a professional-network profile appearance inspired by LinkedIn, simpler conversation actions, and removal of Declared/Verified and similar internal provenance labels from contact browsing. Repeating field titles, empty matrix rows and provenance sections made saved professional details harder to scan.

## Decision

Retain EIDO branding and existing profile identity hierarchy. Render professional categories as compact section cards with one heading, saved values and separators only between distinct field groups. Omit empty professional categories and show one plain empty state if no professional information exists. Remove repeated provenance disclosures and provenance suffixes from profile, comparison and match-detail presentation. Search still distinguishes a supported match, missing information and an unsupported requirement using plain localized text.

Use concise EN/ES assistant labels: New conversation / Nueva conversación, View matches / Ver coincidencias, and Your search / Lo que buscas. Conversation actions wrap for narrow screens and large fonts. All user-facing copy remains in Android resources.

## Consequences

This changes presentation only. Stored provenance, imported-data handling, verified-only requirements, deterministic ranking, assistant projection and revocable consent are unchanged. Displaying a matching value does not promote a declared fact to verified evidence. No contacts or history are migrated or erased by this update; the existing new-conversation action retains its established behavior.

No new image assets, models, remote AI service or network path are introduced. Screenshots use synthetic emulator fixtures; no real phone contact data is inspected.
