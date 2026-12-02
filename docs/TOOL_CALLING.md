# Tool calling

ToolRegistry is shared by the seven AppFunctions and the local assistant. A request names one allowed tool and typed arguments. Unknown JSON fields, tools, oversized requests, invalid limits, malformed IDs and unknown/unauthorized IDs fail closed. Maximum one tool request per user turn. Comparison accepts two to five distinct IDs.

Consent is checked before access and after retrieval. Projection occurs before ranking. Local consent and external AppFunctions consent are independent DataStore keys; per-contact visibility and selected shared fields are reused. The response stage receives no executable tool capability. Free descriptions are excluded from local ranking and response context. All operations are read-only.

The planner uses constrained JSON output supported by LiteRT-LM 0.20.0 plus application schema checks. A valid JSON object is not proof of correct intent extraction; quality tests must measure required-filter retention and tool selection.
