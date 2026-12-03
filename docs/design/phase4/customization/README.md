# Card customization and contact fact tables — 0.5.2

## Changes

- Drag and pinch to position and zoom portraits and background images. Saved images use the same crop geometry as the preview. Zoom is bounded at 5×; reset and separate horizontal/vertical sliders remain available.
- Three card templates, visual accent/background palettes, custom hexadecimal colors, background images, portraits and transparent logos. Image sharing requires explicit adjacent toggles. Existing shared-field choices remain intact.
- Contact characteristics use a two-column surface with separators. At larger font scales the label stacks above its values, keeping the complete information readable.

Version 0.5.2 was installed successfully on the S110 with `adb install -r`, preserving app data.

No additional model, dependency or service was downloaded. No database or inference change. The phone's networking and USB tethering were not changed.

## Evidence

The domain suite contains 64 passing tests, including crop geometry, bounds, pan, anchored zoom and invalid inputs. Android regression includes 32 tests, including injected two-finger pinch and drag, actual dialog confirmation, saved image-region checks, and palette changes preserving sharing consent. Native model suites are excluded from this UI task.

Two final-suite attempts were obstructed by an Android Settings Services crash dialog, which became the active accessibility window and failed the existing app-lock assertion. The focused window identified `com.google.android.settings.intelligence`; it was disabled only on the disposable emulator for the clean rerun. No lock assertion was removed or weakened.

Debug and instrumentation APK builds and lint passed. Lint reports 0 errors and 26 warnings: existing platform/dependency suggestions plus non-blocking KTX suggestions. The targeted dossier review also covers 320 dp at 100% and 150% font scale. Initial visual review exposed a split Spanish label; the final responsive layout addresses it.

The portrait is the existing isolated synthetic test fixture. These screenshots and gesture tests are emulator evidence, not a physical-device manual gesture certification. Editing uses existing templates; it is not an unrestricted drag-and-drop card-layout designer. Saved crops replace the selected image, so changing the crop later requires selecting the source again.

![Gesture crop dialog](customization-crop.png)

![Card palette controls](customization-palette.png)

![Contact fact table](320-1.0/phase4-es-provenance.png)

![Large-font contact facts](320-1.5/phase4-es-provenance.png)
