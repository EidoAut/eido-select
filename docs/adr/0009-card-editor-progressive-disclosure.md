# ADR 0009: Make card essentials and photo controls discoverable

Status: accepted.

The owner-card editor exposed too many fields and hid photo selection inside appearance controls. Photo sharing required a second, distant permission toggle. Profile evidence repeated a provenance suffix on every value.

Show name, role, company, email and phone as the basic owner-card fields. Keep description, website and LinkedIn in an optional section; preserve all stored values and the existing advanced fields. Contact editing retains its existing fields.

Place Add/Change/Remove photo directly below the card preview. Show a private thumbnail and an explicit photo-sharing toggle alongside it. Selecting an image does not silently authorize sharing. Existing photo picker, bounded image sanitization and crop paths remain in use.

Group profile provenance by verified/self-reported information, with one localized heading per group. Do not remove provenance or change deterministic evidence rules. This change introduces no data migration or inference changes.
