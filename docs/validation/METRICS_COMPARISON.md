# Phase VII metrics comparison

Baseline: `08654e567134700d30002bd482aa47476115ba1b`.
Validated source candidate: `c58979ec276ca6ed813b37e27f095a6f5e326ce5`.

| Measure | Before | After |
| --- | ---: | ---: |
| First-party code files | 163 | 180 |
| Physical lines | 18795 | 22776 |
| Nonblank lines | 17894 | 21238 |
| Lines longer than 120 | 112 | 0 |
| Files missing ownership header | 163 | 0 |
| Wildcard imports | 0 | 0 |
| Lexical KDoc blocks | 229 | 546 |
| Raw Detekt findings | 269 | 193 |
| Raw maximum-line findings | 60 | 0 |
| Raw complexity findings | 29 | 27 |
| Raw long-method findings | 41 | 36 |

Scope is tracked first-party Kotlin/Gradle/Python/PowerShell/CJS source, excluding
third-party Gradle wrapper material. Added headers, spacing, contracts and split
files increase physical lines; that increase is not a regression metric by itself.
KDoc blocks are a lexical count, **not documentation coverage or reviewed contracts**.
The Detekt baseline is unchanged. Raw counts still honor source-level suppressions:
cohesive UI functions, exhaustive label mapping, migration fixtures, terminal cleanup
and exact protocol delimiters are documented exceptions. Therefore the reduction
of 76 findings must not be presented as 76 independently eliminated defects.

The explicit-import package scan now finds zero cycles. Its limitations are recorded
in evidence/package-dependencies.json; it does not prove absence of reflection or
implicit runtime coupling. The two audit-identified reverse dependencies were removed.
No test count is used as a coverage percentage; no new model throughput is claimed.
