# EIDO Select — Phase IV

EIDO Signature: corporate blue, compact professional results, a dossier organized by purpose, and integrated conversations and evidence.

## Design evolution

- [0.5.2: gesture cropping, card design and contact fact tables](customization/README.md)
- [0.5.1: simpler card editing and visible photo controls](card-refinement/README.md)
- [Audit, three directions and selection rationale](DIRECTION.md)
- [Semantic tokens and reusable Compose library](DESIGN_SYSTEM.md)
- [Visual review and validation](VALIDATION.md)
- [Synthetic portrait provenance and prompt](SYNTHETIC_ASSETS.md)
- [Architecture decision](../../adr/0008-eido-signature-ui.md)
- [Complete screenshot gallery](GALLERY.md)

## Implemented application

The following board contains actual emulator screenshots, not the initial design proposals. Synthetic fixtures are isolated from real data.

![Implemented interface contact sheet](overview.png)

## Equivalent before / after

Same API 37 emulator, 160 dpi, 320 × 800 dp, default font size and six-contact synthetic baseline. Full matrices also cover 360, 393 and 412 dp, English and Spanish. The additional realistic-photo stress fixture is documented separately.

| Network before | Network after |
|---|---|
| ![Network before](before/320/refinement-en-network.png) | ![Network after](after/320/refinement-en-network.png) |

| Profile before | Profile after |
|---|---|
| ![Profile before](before/320/refinement-en-profile.png) | ![Profile after](after/320/refinement-en-profile.png) |

| Conversation before | Conversation after |
|---|---|
| ![Conversation before](before/320/phase3-conversation.png) | ![Conversation after](after/320/phase3-conversation.png) |

Baseline root-layer screenshots exclude system overlays. Final destination captures use the complete composed window and wait for platform animations, so the status bar is visible. Content fixtures, density, viewport and locale are equivalent; status-bar capture treatment is not pixel-identical. Baseline editor ghosting is a capture-timing artifact, not intentional transparency.

## Reproduction

Use the repository's existing offline Gradle setup to build the debug and instrumentation APKs. Install both on a disposable emulator. `capture_matrix.py --adb <adb-path>` runs the explicit visual fixtures at four widths and at 150% font scale, checks test success before collecting images, and restores emulator size/density/font scale. It refuses physical device serials. It does not configure networking or download models.

`render_proposals.py` renders the original static direction studies. `contact_sheets.py before`, `contact_sheets.py after` and `contact_sheets.py large-font` compose unmodified source captures into review sheets. Python rendering helpers require Pillow; they are documentation tools, not runtime dependencies.

Debug APK and unsigned release AAB are local delivery artifacts under `deliverables/`; they are not checked into Git. This private feature branch is intentionally separate from `main`.
