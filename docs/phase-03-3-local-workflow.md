# Phase 03.3 — Local document → Library → foreground playback

Approved 2026-12-08. Builds on unmerged PR #3; do not merge it automatically. This implements the next native workflow described by YPT-020/feasibility (SAF import and Media3 playback), not a replacement application or a complete player phase. All 58 requirements/provider boundaries/ten-screen design remain unchanged; missing original logo/PDF still blocks exact visual acceptance.

## Acceptance and implementation
- Home links to Library. Library's Import audio or video opens the system single-document picker. Cancellation makes no changes. No broad storage/media permission request.
- Read actual track metadata off the UI thread; reject unreadable/non-media content. Persist a read grant before committing a record; refusal shows an error, no fabricated success. Original file stays in its original location.
- Saved record contains content URI/title/type/size/duration where available. Exact same URI re-import updates one record without resetting creation date. Provider aliases can still identify the same underlying file differently.
- Real Library item and counts update reactively and survive database reopen. Existing Room v1, preferences and collections are preserved; no schema reset or destructive fallback.
- Tap Play to decode local audio/video using Media3 1.8.0. Video surface plus ordered Previous/−10 s/Play-Pause/+10 s/Next; previous/next disabled until queue support. Timeline is enabled only when seekable. Missing/moved/revoked/unsupported files show retryable errors, not blank success or row deletion.
- Back closes player before tab Back. Tab selection closes player. Rotation/task restoration preserve selected record/position and restore paused; backgrounding pauses. Force-stop fresh Home remains the baseline. System codecs/OEM behavior need device checks.
- No YouTube/native conversion, extraction, network source, service, PiP, background audio, downloads, DRM/ad workarounds or fabricated production records.

## Files and state
Domain LocalMediaImport.kt has orchestration and platform contracts. AndroidDocumentAccess.kt handles content access/metadata. RoomLibraryRepository adds typed ID lookup. AppContainer injects importer; AppViewModel handles async state/paused restoration; YouPlayerTubeApp integrates picker/Library rows; LocalPlayer.kt owns lifecycle-aware Media3 and controls. Catalog adds only exoplayer/ui. App version code 4 > installed Phase 03.2 code 3, same package and existing key.

## Verification
See [actual test report](test-evidence/phase-03-3/report.md). JVM tests cover source typing, real preference persistence, import/grant/write failures/cancellation/re-import and player restoration. Android tests use synthetic WAV/MP4 assets only in the test APK. Real content metadata, Room reopen, audio decode/seek and Compose Library-to-player recreation are separate from real SAF picker grant persistence, which must be checked on the phone. Actions uses API 28/36/37.0, plus a controlled same-job-key Phase 03.2 → 03.3 update with metadata/preferences. This is separate from the delivered APK certificate gate.

## Samsung checklist — review APK only
1. Install the new APK **over** Phase 03.2. Do not uninstall or clear storage. It must offer an update; verify any existing sort choice remains.
2. Open Library → Import audio or video. Choose a small, owned MP3/WAV or MP4 from device storage. Expect its real filename, matching Music/Video count and Play action. Cancel the picker once; no extra row should appear.
3. Play audio: hear sound; pause/resume; seek bar and ±10 s work. Play a known H.264/AAC MP4: picture and sound both work. Prev/Next remain disabled.
4. Rotate while playing: same file and near-current position return paused. Tap Play; Back closes player and retains Library. Tab switching closes playback.
5. Press phone Home or switch apps: playback pauses. Headphone unplug/audio interruptions should pause safely. No background/PiP support is claimed yet.
6. Close/relaunch and later restart the phone. Imported rows and sort remain; reopening files works without choosing them again. Re-import the same file: one row/count remains.
7. Try a moved/deleted file or unsupported format: visible error, no crash or silent database reset. Import another valid file afterward. Large-font/landscape controls must remain reachable by scrolling.
8. Report which cases passed/failed, file formats, screenshots/error text. Do not send private media or credentials.

Next milestone: single-library queue, playback history/resume and collection actions; service/PiP/notifications require their own platform acceptance. A secure long-term signing backup/setup remains separate approved work.
