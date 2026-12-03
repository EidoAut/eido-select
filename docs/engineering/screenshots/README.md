# Engineering before/after screenshots

Same API 37 emulator, synthetic fixtures, 360x800/font 1.0 and 320x800/font 1.5, density 160. 74 PNGs per side; clock/status-bar time varies. The initial system-ANR-obscured captures were rejected and regenerated. Fixtures are rendering evidence, not AI quality evidence.

| View | Before | After |
|---|---|---|
| Overview | ![](before/360/refinement-en-overview.png) | ![](after/360/refinement-en-overview.png) |
| Dossier | ![](before/360/phase4-es-dossier.png) | ![](after/360/phase4-es-dossier.png) |
| Editor | ![](before/360/refinement-es-editor.png) | ![](after/360/refinement-es-editor.png) |
| Large font | ![](before/320-font150/refinement-es-network.png) | ![](after/320-font150/refinement-es-network.png) |
| Card palette | ![](before/360/customization-palette.png) | ![](after/360/customization-palette.png) |
| Gesture crop | ![](before/360/customization-crop.png) | ![](after/360/customization-crop.png) |

Reproduce with `scripts/capture_engineering.py --adb PATH --stage before|after` on a disposable emulator with matching app/test APKs. Physical-device and comprehensive assistive-technology validation remain separate.
