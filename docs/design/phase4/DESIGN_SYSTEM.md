# EIDO Signature component system

## Semantic palette

| Role | Value | Use |
|---|---|---|
| Obsidian | `#0B0D10` | Reading canvas |
| Carbon | `#121519` | Results with evidence, navigation |
| Graphite | `#191D23` | Search/composer, quiet metadata chips |
| Border | `#252B33` | Separators, not repeated card outlines |
| Platinum | `#F4F6F8` | Names and primary information |
| Silver | `#A0A8B3` | Roles, context, supporting labels |
| EIDO blue | `#60C0E0` | Interactive/selected states |
| Accent surface | `#142A35` | Tonal actions |
| Positive | `#83B59A` | Availability |
| Warning / error | `#C4A46C` / `#C87575` | Unknown / unsupported evidence |

All tokens live in `ui/DesignSystem.kt`. Owner-authored digital card colors remain independent. Original EIDO raster is not tinted.

## Typography and geometry

Manrope regular/semibold. Screen title 28/36 sp, profile title 28/36 sp, section title 20/28 sp, professional name 16/22 sp, body 15/24 sp, compact role 13/20 sp, context 12/18 sp, navigation 10/14 sp. Font scaling is not capped. Content wraps rather than truncating names or professional titles.

Spacing scale: 4, 8, 12, 16, 20, 24, 32 dp. Main header 56 dp plus status inset; navigation minimum 64 dp plus system inset, expandable for scaled labels. Actions retain 48 dp targets. Original logo height 36 dp with width derived from 284:358 aspect ratio. List portraits 36 dp, dossier portraits 64 dp. Corners: 8–12 dp on ordinary controls; no pills around every result.

## Reusable Compose library

| Component | Responsibility |
|---|---|
| `EidoBrand` / `EidoTopAppBar` | Original brand grouping, contextual back/settings |
| `EidoNavigation` | Five destinations, native selectable semantics, compact localized labels and active rule |
| `EidoSearchBar` | Bounded literal query, integrated clear and filters |
| `EidoContactCard` | Compact identity row, selected context, separator |
| `ContactAvatar` | Off-main-thread image decoding, initials fallback |
| `ContactActions` | Available, validated channels with accessible icon actions |
| `EidoComposer` | Multiline bounded input, integrated send/cancel, keyboard dismissal |
| `EidoMessage` | User/assistant rhythm, truthful engine fallback |
| `EidoIntelligenceResult` / `EidoEvidence` | One result/evidence container, progressive disclosure of actual engine evidence |
| `ProfileFactSection` | Competency grouping, separate per-fact provenance disclosure |
| `Disclosure` | Reversible expansion with restrained size animation |

Material interaction/accessibility primitives remain underneath the custom composition. Built-in press feedback remains. Disclosure animation uses the shared 180 ms duration and Compose's system motion-duration scale; no continuous decorative effects are added. Existing card-face transitions remain.

## Interaction architecture

Network comparison controls stay hidden until explicitly enabled in the filter sheet. Search, sort, filter and scroll state survive opening a profile and recreation. Opening a destination clears stale input focus and dismisses the keyboard. Dossier tabs are Overview, Expertise and Activity. Edit/archive/delete are contextual operations; delete still requires confirmation. All recorded facts remain available and provenance is explicit in the expanded source view. Private notes remain under Activity with the privacy explanation.

The engine remains the authority for retrieval/ranking. Generated prose is not converted into facts by the UI. Native setup, installation, backends, benchmarking and indexing stay in advanced settings. UI fixtures are test-only, synthetic and explicitly separated from native-inference evidence.
