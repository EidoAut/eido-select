# Phase VII technical debt register

Owner: EIDO AUTOMATION S.L. Review date: 2026-12-05. Baseline findings; final disposition belongs in docs/validation. Severity expresses release/maintenance risk, not an assertion of exploitation.

| ID | Severity | Finding and impact | Planned disposition |
| --- | --- | --- | --- |
| VII-01 | High | No authorized distribution signing configuration or release-install evidence | Fail-closed signing pipeline and owner custody procedure; signed-release gate remains blocked until supplied |
| VII-02 | High | Public license and brand distribution rights not approved; native/transitive notices incomplete | Preserve proprietary status and third-party notices; prepare notice inventory, require owner legal decision |
| VII-03 | Medium | Session depends on presentation from runtime package; media helpers create coarse package cycles | Relocate lifecycle holder and local media boundaries, verify imports |
| VII-04 | Medium | 163 source files lack required ownership/purpose headers | Add accurate per-file metadata without an MIT grant; preserve third-party wrapper notices |
| VII-05 | Medium | Incomplete callable documentation and semantic grouping | Review contracts, private helpers and logical phases; record remaining gaps explicitly |
| VII-06 | Medium | 112 lines over 120, 269 raw Detekt findings | Wrap maintained code, review indivisible literals and cohesive Compose functions; retain original baseline |
| VII-07 | Medium | Navigation/component/ViewModel files mix responsibilities | Extract dialog, navigation and diagnostics responsibilities with characterization tests |
| VII-08 | Medium | Native shutdown relies on callback completion; no hard process resource limit | Preserve safe await-before-close; document hardware/runtime limitation and regression tests |
| VII-09 | Medium | Accessibility, minimum API, low-storage, process-kill and camera optics matrix incomplete | Execute available visual/regression checks; retain explicit unverified device cases |
| VII-10 | High | Authenticated backup protocol has not received independent security review | Preserve bounded authenticated framing and rollback tests; independent review remains release decision |
| VII-11 | Low | Stale release instructions and no draft-release packaging workflow | Update versioning, installation, privacy, known issues and release workflow |
| VII-12 | Medium | Current mandatory checks do not enforce corporate headers or explicit physical line lengths | Add tested source-convention and packaging gates, with visible narrow exceptions |

No destructive migration or replacement framework is justified. Metrics do not justify splitting cohesive logic arbitrarily. Remaining debt is not automatically an approved exception.
