# Networking intelligence engine

`NetworkingIntelligenceEngine` is pure Kotlin and deterministic. It normalizes Unicode accents, case and punctuation, expands a small extensible English/Spanish/German synonym dictionary and compares recorded facts. Room FTS4 supplies literal candidates; the complete local set remains eligible for synonym recall.

Mandatory skills/languages/certifications/tags are evaluated independently. A verified-only certification requires a recorded VERIFIED fact. Missing mandatory evidence excludes the candidate; this means insufficient evidence, not proof of inability. Unknown optional evidence is returned separately from known unmet preferences.

Default weights: skill 30, service 20, industry 15, country/city/market 10, interest 10, language 5 and availability 5. Other fact fields use 5. Constructor-injected weights allow query policy changes. Matching field weights are divided by applicable field weights and multiplied by normalized query token coverage. Scores are bounded 0–100; text-only identity matches score 10. Name then UUID breaks ties. Scores are relevance measures, not success probabilities.

Relationship strength is recorded for users but deliberately excluded from assistant ranking to avoid leaking private relationship metadata. Unlike the suggested illustrative weights, geography can include more than one field. These are engineering defaults, not empirically calibrated accuracy guarantees.

Search results carry the original recorded value and DECLARED/VERIFIED status. Imports are always downgraded to DECLARED. VERIFIED means a locally recorded provenance assertion, not a certification verified by EIDO or an external authority. The current editor does not promote facts to VERIFIED; trusted backups and test fixtures can contain such provenance.

The parser is lexical, not a generative language model or universal natural-language parser. Use explicit mandatory controls for strict requirements. Negation and complex multilingual intent are not understood automatically. No sensitive personal attributes are modeled as scoring features. An unmatched query yields no results. Empty queries with no supported filters also yield no results.

Current comparison ranks selected eligible contacts; it does not display an exhaustive matrix of excluded candidates. Future work should add explicit excluded-candidate explanations without exposing withheld data.
