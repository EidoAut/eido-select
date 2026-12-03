# Design system

Engineering refinement retains the corporate palette and independent card colors.
EidoBrandMark places the original 24 dp-high mark in a 36 dp frame with a 1 dp
graphite border. Shared tokens cover spacing, typography, radii, borders, motion and
touch targets. Dossier tables gain a subtle enclosing border; selected tabs gain a
line indicator. Disclosure controls announce expanded/collapsed state and crop
sliders expose localized labels. See the engineering screenshot comparison for
normal and 150% font-scale evidence; this is not a full accessibility certification.

## Current — Phase IV (0.5.0)

The current specification is [EIDO Signature](design/phase4/DESIGN_SYSTEM.md), with verified corporate blue, compact editorial result rows, custom destination chrome, a tabbed dossier and shared query composer. See the [design evolution and actual screenshots](design/phase4/README.md). The sections below preserve the earlier design decisions for historical comparison; their provisional green interaction palette is superseded.

## Historical baseline

The existing obsidian/carbon/titanium palette and bundled Manrope typography remain. `EidoTokens` centralizes spacing, shape, touch target and motion values. Material 3 color roles are explicitly mapped to the dark palette rather than default purple. A restrained **provisional** green #83B59A replaces the earlier silver accent. The original published EIDO logo is retained without recoloring; its public asset is blue. See BRAND_ASSETS.md for provenance and the unresolved official green guide.

The five destinations retain order and Scan remains central. The Intelligence destination uses the short navigation label Search/Buscar to fit small screens; its screen heading remains Intelligence/Inteligencia. Overview/Inicio emphasizes the owner's card. Network uses shared professional cards with identity, location, a bounded skills preview and availability; filters, sorting, archive and comparison live in a contextual sheet. Checkboxes appear only in selection mode. My Card prioritizes QR, Share and Edit, with exports in a menu. Settings groups ordinary preferences and moves model/backend diagnostics into Advanced.

Card identity is independent of app branding. Three templates (Minimal, Professional, Corporate), colors, optional portrait/logo/background and visible-field selection live in the owner editor with a live preview. One Canvas renderer drives preview and PNG. Text wraps and scales within fixed card regions rather than using substring truncation. Logos retain aspect ratio/transparency; photos have a square focus crop and backgrounds retain their source aspect. All media is re-encoded and bounded.

The UI is English/Spanish through Android resources, with an official per-app system/English/Spanish selector. Names, companies and technical facts remain user data. Card bitmap semantics expose the shared identity; contact actions have labels. Forms scroll and standard Material touch targets are retained. Card artwork itself has a fixed export layout rather than following Android font scaling; details remain available as normal text.

Real emulator screenshots and before/after comparison are in screenshots/refinement. A 150% font-scale pass also captures all destinations; Scan uses the short QR label at larger scales while retaining the five-tab structure. TalkBack, broad landscape/tablet coverage and physical accessibility review remain explicit validation gates, not inferred from compilation.


## Phase III (0.4.0)

Palette: background #0B0D10, primary surface #15181D, elevated surface #1C2026, border #2A3038, primary text #F1F3F5, secondary text #9CA3AF, titanium #829AB1, provisional green actions #83B59A, warning #C4A46C, error #C87575. Text uses Manrope and Material type hierarchy; sections expose heading semantics. Contact cards use 16 dp corners, subtle 1 dp borders and wrap names/roles instead of truncating them. Normal touch targets remain at least 48 dp. Fact chips are noninteractive and wrap.

Shared components in `ProfessionalComponents.kt`: EidoBrand/EidoTopAppBar, EidoSectionHeader, EidoSearchBar, EidoSkillChip, EidoEmptyState, EidoContactCard, EidoEvidence, EidoIntelligenceResult and EidoMessage. ContactActions owns all safe local dial/email/web launches for both compact menus and expanded profile actions; ContactAvatar owns image loading and initials. Original user media are loaded locally off the main thread. Profile sections use only stored fields.

Main navigation keeps all five destinations and Scan in the center. Saveable destination state retains search/filter/sort/scroll on return from profiles. Editing is a separate dialog with explicit save/cancel validation and discard confirmation. The profile read view is separate from editing; registering an interaction opens an explicit dialog.

Engine ranking scores are internal: show matching criteria, partial evidence, unknowns and unsupported criteria, never arbitrary compatibility percentages. Model-generated text and deterministic fallback messages have distinct labels. No new claim of factuality or model quality accompanies this presentation change.

The engine marks a requirement unmet when the field has records but none match. This does not prove a person lacks an unrecorded skill; UI wording says “criteria not supported”, not that the person is incapable.
