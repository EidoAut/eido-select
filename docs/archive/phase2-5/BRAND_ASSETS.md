> Historical snapshot before Phase VI. Not current product or release evidence.

# Brand asset provenance

Checked 2026-12-03. Published website: https://www.eidoautomation.com/ . Original logo: https://www.eidoautomation.com/assets/images/logo.png . Local asset: `app/src/main/res/drawable-nodpi/eido_logo.png`.

SHA-256: `560da966c486371c3df34da2581bb645394dd1d84108d93ed45d929a23432aca`.

The public asset is blue. The site's terminal-ui.css declares a blue primary accent (#60c0e0) and a bright success green (#37ff8b). This does not establish an official corporate green palette. No supplied/accessible official green brand guide or green logo was available.

Phase IV uses the website's verified blue #60C0E0 for interaction, with a restrained green #83B59A reserved for positive states. The original published blue logo is preserved in the header, About, adaptive launcher and splash; it is not recolored. Phase III replaced the earlier provisional geometric icon. User-owned card colors/logos remain independent. The live website CSS was verified again during the Phase IV audit; see `design/phase4/DIRECTION.md`.

The logo is included for this owner's private EIDO project; no third-party relicensing claim is made. Manrope retains its bundled SIL OFL notice.


## Phase III integration and replacement

The same original raster now appears in EidoTopAppBar across main and secondary destinations. `drawable/ic_eido.xml` is an adaptive icon using `drawable/eido_brand_foreground.xml` (centered 48 x 60 dp, within the safe area) and `values/brand.xml` background. Android 12+ splash references this icon. The artwork is not recolored or traced into a fictitious vector. The available original is 284 x 358 pixels; its portrait proportions are preserved.

To update: replace `drawable-nodpi/eido_logo.png` with the approved original, retain its aspect ratio in the header/foreground sizing, update provenance/hash here and inspect launcher masks, splash, header at large fonts and About. A supplied genuine vector can replace the resource under the same name after checking Android vector compatibility. Keep owner photo/logo/card colors independent; exported cards are not automatically stamped with EIDO branding. No remote image fetch occurs in the app.
