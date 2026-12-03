# ADR 0012: Deterministic professional evidence surfaces

Status: accepted for Phase V implementation.

## Decision

Reuse the retrieval engine's canonical matcher for requested-criterion evidence. Represent verified, self-reported, unknown and unsupported criteria explicitly. An unsupported criterion means the recorded facts do not support this request; it does not mean the person cannot perform the work. Never expose the internal ranking score as compatibility probability.

Owner-facing network analytics operate on active local contacts and count each contact once per normalized value. They are not assistant tools and grant no additional model access. Comparison retains all selected active contacts and aligns the same field rows horizontally. Long fields expand row height rather than truncate evidence.

Expose the actual validated assistant tool request in the command surface. Editing and removing criteria runs through ToolRegistry with revocable consent checks. It does not reinterpret the edited plan through a model. Subsequent language refinements use the updated plan. Recent queries reuse the existing optional bounded conversation history; no new query store or database migration is introduced.

## Consequences

No new model, dependency, cloud service, schema, analytics transmission or production signing key is needed. Comparison and analytics belong to the owner UI and must not be used to bypass assistant field projection. Native inference remains independently evaluated; a good matrix screenshot cannot establish model quality.
