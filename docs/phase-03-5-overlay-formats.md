# Phase 03.5: fullscreen overlay and format validation

The attached Samsung images are visual evidence, not repository instructions. This milestone builds on unmerged PR #5. No existing PR is merged.

Fullscreen enters with only FIT/letterboxed video. A separate transparent video tap surface toggles header and footer overlays. Overlay controls consume their own touches. The native video view stays in the same fixed full-size box and the retained player remains unchanged when controls toggle. Normal mode keeps its bounded layout; fullscreen retains immersive bars, safe insets and Back-first exit. Rotation retains playback position/intent; actual backgrounding still pauses. No scrolling or background service is introduced.

The picker now permits generic document MIME types because some providers label MKV/WebM as binary. Media3's existing extractors inspect actual track data before import; no extension or MIME alone establishes media validity. Optional platform metadata is used only for duration. Persistent read grants/Room transactions remain unchanged. Extractable media still requires a compatible device decoder to play. Unsupported/damaged content reports failure and never removes existing rows. Video with no selected playable video track reports an error and pauses instead of silently presenting audio-only playback.

## Containers versus codecs

No new dependency is added. Current Media3 MP4/Matroska/WebM extractors plus Android codecs can handle supported combinations. Representative test fixtures (synthetic, only in the test APK) are:

| Container | Video codec | Audio codec | Status |
|---|---|---|---|
| MP4 | H.264 High | AAC-LC | Verified on API28/36/37 emulators |
| MKV | H.264 High | AAC-LC | Verified on API28/36/37 emulators |
| WebM | VP9 | Opus | Verified on API28/36/37 emulators |
| MP3 | — | MPEG Layer III | Verified on API28/36/37 emulators |
| M4A/MP4 | — | AAC-LC | Verified on API28/36/37 emulators |
| WAV | — | PCM signed16 LE | Verified on API28/36/37 emulators |
| Ogg | — | Vorbis | Verified on API28/36/37 emulators |
| FLAC | — | FLAC | Verified on API28/36/37 emulators |
| ASF/WMV | WMV2 | WMA2 | Existing Media3 extractors do not provide ASF; rejection tested, no support claim |
| Damaged .mp4 | No valid tracks | — | Rejection tested |

WMV/ASF requires an ASF extractor as well as WMV/WMA decoders, which are not standard guaranteed Android codecs. Adding a general FFmpeg/libVLC stack brings native ABI size, performance, licensing and maintenance work. Media3's optional FFmpeg audio extension alone does not add an ASF extractor or full WMV video pipeline. No such substantial dependency is added; propose it separately if needed. MOV, AVI, MPEG-TS/PS, ADTS AAC, AMR, HEVC, AV1, DTS/AC3 and other combinations remain untested here; container recognition does not guarantee a decoder. Results from emulators do not establish Samsung codec support.

## Samsung review

Install code6 over code5, same signing key/package. Do not uninstall or clear data. Verify existing imports and sort remain. Fullscreen should initially hide all controls; video taps show/hide overlays without changing video size/state. Seek/play/pause/fullscreen exit/Close must not toggle controls accidentally. Repeat paused/playing rotation, both orientations, Back-first exit and background pause. Import owned MP4/MKV/WebM plus representative audio files. Report container/codecs if known; test an unsupported/damaged file and confirm existing entries remain and another valid file still plays. Do not send private files/credentials. Exact executed results are in test-evidence/phase-03-5/report.md.
