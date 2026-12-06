# Contributing to EIDO Select

EIDO Select is public and its first-party code and documentation are licensed under MIT; see LICENSE. Contributions must be compatible with that license. Dependencies, model weights and fonts retain their own terms. The code license does not grant trademark rights or relicense EIDO branding.

Use a focused branch and English commits. Explain the problem, resulting behavior, compatibility impact, actual tests and remaining limitations. Preserve user data and real/demo separation. Never commit model weights, keys, local configuration or real professional records. Use synthetic fixtures exclusively.

Keep domain logic independent of Android; use explicit Kotlin imports and immutable state. Changes at consent, native lifecycle, migration, import or backup boundaries require regression evidence. Read `AGENTS.md` and the current architecture/ADRs. Internal EIDO standard originals remain access-controlled; request maintainer clarification when interpretation is needed, and do not redistribute their contents or claim certification.

Run the documented JDK 21 build, domain/instrumented tests, lint, formatting/static analysis and repository hygiene checks. Review raw debt; do not regenerate its baseline to hide findings. Record exact revisions and environment prerequisites. Physical inference is opt-in and uses existing verified weights; never alter a phone's connectivity as part of testing.

No PR automatically authorizes a main merge, repository visibility change, production signing or release. Report security issues through the process in `SECURITY.md`.
