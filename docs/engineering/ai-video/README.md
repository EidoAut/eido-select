# Real local-AI search recording

## Recording and result

Recorded on the owner's S110 / Android 13 using the existing app 0.9.1 and
Qwen3 0.6B INT8, CPU, LiteRT-LM 0.20.0. No weights or editing tools were downloaded.
Recording test revision: `76688284d1c5d82369aa9d7215ac6ece9006015d`.
Editing/review revision: `02093089e97f56677badabec9072a7953804051e`.
Production code is unchanged from the 0.9.1 delivery.

The test checks existing local consent and demo mode before submitting anything.
It requires exactly Lucía Romero and Daniel Weber, never seeds or deletes contacts,
and checks that both records remain unchanged. Stored conversation history is
temporarily disabled without reading or clearing it, then its setting is restored.
The app's original locale is restored by the recorder. No phone network, USB,
tethering or screen-timeout settings were changed. A test-only window flag keeps
the screen awake while the recording Activity is visible.

Actual query: “Necesito alguien que programe PLC y hable español”.
The model selected `findBestContact`, with Spanish as a required language and PLC
programming as a preferred skill. The deterministic engine returned Lucía Romero
from the two demo contacts. The full pipeline took **68,229 ms** in the final take.
This is one measured query, not a latency benchmark or a throughput claim.

The generated explanation was not accepted: the captured response text is empty
and the app shows its standard localized result message. Therefore this video
demonstrates real model interpretation and engine retrieval, not a successfully
validated free-form generated explanation. No replacement answer was injected.
The result card has initials because photo sharing with the assistant is not
enabled in the demo contact's shared fields; the underlying profile retains its
portrait. Existing phone demo data was initially seeded in English, so professional
titles remain English while the application and query are Spanish.

## Video artifacts

- Original recording (retained locally outside Git): 99.046 seconds,
  720 × 1600, no audio. Includes the real wait, progress stages, completion
  notification and final result. Its initial home screen briefly included the
  owner's own card, so that original is excluded from delivery and Git. The
  published edit starts at source second 14, on the synthetic query.
  Actual MP4 frames were decoded and inspected,
  including the final contact card at 95.046 seconds.
- [Shortened edition](../../demos/EIDO-Select-IA-resumen-es.mp4): **30.993 seconds**,
  720 × 1664, no audio. It uses the same recorded frames, preserves the query and
  result at normal speed and accelerates source seconds 18–78 by 10×. A visible
  “Espera abreviada ×10” label identifies the accelerated segment; the footer also
  identifies the video as edited. See `edit.json` and `edited-video.json` for the
  encoded artifact and actual duration. It does not represent faster inference.

Editing uses locally installed Edge codecs through the bundled Playwright runtime
and a canvas MediaRecorder. Android MediaExtractor/MediaMuxer normalizes the
fragmented MP4 container without changing encoded samples, so standard players
report its duration correctly. There are no external services or tool downloads.
`scripts/shorten_ai_video.cjs` reads a local source (optionally `EIDO_SOURCE_VIDEO`)
and produces a separate file. `VideoRemuxTest` performs container normalization.

## Evidence and limits

The physical real-model UI test passes, as do the native MP4 decoding checks.
`inference.json` retains the synthetic query, plan, result and elapsed time;
`video-interactions.txt`, `video-decode.txt` and `video-final-decode.txt` retain
actual test output. No owner's real contacts were queried.

Domain/debug/release/AAB/lint gates passed in 32 seconds, mostly reusing unchanged
production outputs. Domain: 81 passes, one opt-in benchmark skip. Lint has no
errors and 36 existing warnings. Ktlint and baseline-adjusted Detekt pass; raw
Detekt retains 274 tracked findings with no baseline regeneration. Test APK
compilation and Python script syntax checks pass. No production APK update was
needed for these recording-only changes.

The first attempt was interrupted by screen locking before submission. A second
attempt found the correct contact in 73.099 seconds but failed an overly broad
recording assertion that demanded nonempty generated prose. The final assertion
checks the requested real search and matching contact, without inventing a summary.
Both intermediate outcomes are retained as `attempt-*` evidence.
