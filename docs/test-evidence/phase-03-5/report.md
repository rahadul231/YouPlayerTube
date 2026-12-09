# Phase 03.5 executed verification

Source658c659; passing Actions https://github.com/rahadul231/YouPlayerTube/actions/runs/48267643964 . All four jobs passed. Later evidence-only commits do not change application/test/workflow source. Cloud build/app/test APK/lint succeeded (lint0 errors/9 warnings). No new dependencies, schema, package, backup or key changes.

48 JVM tests passed. EACH of API28/36/37 executed23 Android tests with0 failures/errors/skips. Four separate single-test invocations per API verified baseline-to-current and current package replacement with metadata/preferences/private marker retention. Real process-kill task restoration and force-stop fresh Home checks passed. API37 retains documented software-AVC emulator setup from Phase03.4; these are emulator results, not physical-device codec guarantees.

The23 designs repeat on three runtimes, not69 unique test designs. New cases verify full video-only fullscreen default; tap overlay toggle; unchanged video bounds while toggling; pause and timeline interaction without toggling; Back exit; actual extractor/decode format matrix; damaged/ASF rejection; actual playback error while the existing Room record remains. Existing rotation/playing/paused/fullscreen/small-landscape/Background-pause/Room cases remain and passed. Raw Android transcripts, strict JUnit XML, fixture-codecs.json and JVM XML are retained here. Compilation is distinguished from execution.

## Exact representative combinations decoded on ALL three runtimes

| Container | Video | Audio |
|---|---|---|
| MP4 | H264 High | AAC-LC |
| MKV | H264 High | AAC-LC |
| WebM | VP9 | Opus |
| MP3 | — | MPEG LayerIII |
| M4A (MP4 audio) | — | AAC-LC |
| WAV | — | PCM signed16 LE |
| Ogg | — | Vorbis |
| FLAC | — | FLAC |

Each combination appears as VERIFIED FORMAT in the actual runtime logs after real parser/player checks. Video cases require decoded video size, audio/video codec MIME matches and isPlaying. Fixture streams are independently recorded using ffprobe. All fixtures/provider are test-only and absent from the production APK. ASF containing WMV2/WMA2 and a text payload disguised as MP4 were actually rejected by extractors; existing records were retained through an actual unsupported playback error. Not all profiles/bitrates/codecs inside these containers are verified. WMV/ASF needs additional extractor AND decoder work; Media3 FFmpeg audio alone is insufficient for WMV video. No substantial native dependency was added. Other formats/profiles, including MOV/AVI/TS/HEVC/AV1/AC3/ALAC/Ogg-Opus, remain untested here.

## Owner APK and physical acceptance

0.0.7-phase03.5/code6 > installed5. Owner Cloud APK SHA256 e7ffa23e29348d5e82e7dfc6605abcf4e2dd75b64ee91079994b619675e4d5e3; same public signer as prior owner APK. Package com.youplayertube.app and Roomv1/URI grant/preferences/allowBackup=false remain unchanged. No destructive resets or key generation/rotation/upload. Use this owner APK rather than arbitrarily signed CI artifacts.

Samsung code6 overlay/format/update acceptance is NOT performed. The supplied code5 images are visual input only, not instructions or code6 acceptance. Prior user-reported Samsung sound/pause/seek/reopen/background pause remains separate manual evidence. Follow ../../phase-03-5-overlay-formats.md for phone steps, including existing imports/sort retention, both orientations/playing+paused transitions, controls/drag seeking not toggling overlay, and supported/unsupported file handling. Background playback remains separate.

## Subsequent Samsung confirmation
Owner confirms fullscreen controls hide/show on Samsung (2026-12-09). This manual result is separate from automated format coverage; other code6 phone format/interaction checks remain unverified.
