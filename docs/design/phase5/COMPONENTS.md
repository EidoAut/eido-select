# Component inventory

| Component | Responsibility | Authority |
| --- | --- | --- |
| IntelligenceCriteria | Display/edit/remove the actual interpreted request, then confirm execution | ToolRegistry validates and rechecks consent |
| MatchCoverage | Requested-criterion support count and recorded supporting facts | NetworkingIntelligenceEngine matcher |
| CompetencyMatrix | Stored professional categories, provenance and explicit gaps | Contact facts; no inferred proficiency |
| ComparisonMatrix | Same category rows across 2–5 selected active contacts | Actual stored data and shared criteria |
| NetworkInsightsPanel | Active-network distributions, missing fields, companies and follow-ups | Pure domain analysis, computed off the UI thread |
| InteractionTimeline | Dated recorded interactions, newest first | Stored interaction timestamps; no invented relationship start |
| IntelligenceTaskBar | Global phase, real progress, navigation and cancellation | Current operation state |
| IntelligenceTaskService | Continued execution priority and generic completion notification | Metadata-only monitor; not another model owner |

Existing compact discovery cards, safe communication actions, tabbed dossier, customizable card preview, image crop gestures and native import/export remain in use. The command surface reuses bounded optional conversation history; it introduces no separate unconsented query store.

The graph is a [standalone synthetic study](graph-prototype.html), not an application screen. Its accessible list communicates the same recorded attributes with fewer mobile interaction costs.
