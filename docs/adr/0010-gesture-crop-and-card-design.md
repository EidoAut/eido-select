# ADR 0010: Gesture cropping, visual card controls and tabular contact facts

Status: accepted.

Replace the single diagonal crop slider with independent two-dimensional positioning and bounded pinch zoom. Pure Kotlin `ImageCrop` computes the pixel window used by both the Compose canvas and image sanitization; pan and zoom never reveal space outside the source. Portraits use a square window, backgrounds use the card aspect ratio, and transparent logos keep their original aspect ratio. Maximum zoom is 5×. Precision sliders and reset remain available as alternatives to gestures.

The canvas uses [Compose detectTransformGestures](https://developer.android.com/reference/kotlin/androidx/compose/foundation/gestures/package-summary). Decode once for preview, draw the crop directly during interaction, and encode only on confirmation off the main thread. Existing input, pixel and encoded-size limits and EXIF stripping remain in force.

Expose named card-design controls, selectable accent/background palettes, custom hexadecimal colors, the existing three templates, background images and logos. Each image keeps an adjacent explicit sharing toggle; selecting a file does not grant sharing consent. No remote service or new dependency is required.

Contact characteristics use a two-column surface grouped by field, with wrapping text and separators instead of repeated chips. Labels receive 42% of the available content width; at font scale 1.3 or above, labels stack above values to avoid splitting Spanish words on narrow screens. Provenance remains in its existing expandable section. No data migration, sharing projection or search/inference behavior changes.
