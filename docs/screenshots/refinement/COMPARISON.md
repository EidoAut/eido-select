# Visual comparison: 0.2.0 to 0.3.0

Real API 37 emulator captures, not design mockups. Baseline images show the previous empty demonstration state; new images use a synthetic owner and six synthetic contacts. This is a layout comparison, not a controlled identical-content comparison. The synthetic portrait is a test silhouette. No real contact information is included.

| Screen | Before | After (Spanish) |
| --- | --- | --- |
| Overview / Inicio | ![Before Overview](before/overview.png) | ![After Inicio](after/es-overview.png) |
| Network / Red | ![Before Network](before/network.png) | ![After Red](after/es-network.png) |
| Scan / Escanear | ![Before Scan](before/scan.png) | ![After Escanear](after/es-scan.png) |
| Intelligence | ![Before Intelligence](before/intelligence.png) | ![After Intelligence](after/es-intelligence.png) |
| My Card / Mi tarjeta | ![Before card](before/my-card.png) | ![After card](after/es-card.png) |

Settings now uses expandable categories:

![Spanish settings](after/es-settings.png)

## English captures

| Overview | Network | Scan |
| --- | --- | --- |
| ![Overview](after/en-overview.png) | ![Network](after/en-network.png) | ![Scan](after/en-scan.png) |

| Intelligence | My Card | Settings |
| --- | --- | --- |
| ![Intelligence](after/en-intelligence.png) | ![My Card](after/en-card.png) | ![Settings](after/en-settings.png) |

The five destinations retain order and Scan is central. Short Search/Buscar navigation copy avoids wrapping the longer Intelligence label on a small display. Conventional search is shown because the emulator has no model installed. Camera permission is deliberately not auto-granted in the capture; the visible permission state is not a camera-acquisition test.

## Large text

The `large-font/` directory contains the same twelve real captures at Android font scale 1.5. Navigation uses the QR abbreviation at this scale to avoid splitting the Spanish Scan label mid-word. Screen content remains scrollable. Fixed card artwork does not change its export typography with system font scale. This is a visual/navigation check, not a TalkBack audit.
