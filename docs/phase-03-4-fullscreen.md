# Phase 03.4 — bounded player and fullscreen

Approved 2026-12-09 (Asia/Dhaka). Builds on Phase 03.3 / PR #4, without merging it or PR #3. Source implementation is limited to player layout/state transitions. Background playback remains separate.

## Owner Samsung evidence — user-reported, separate from automation
On Samsung SM-J415F Android 9, owner confirms Phase 03.3 sound, pause/resume, seeking, ±10 seconds and reopening imported files work. Playback pauses on leaving the app as intended. Supplied landscape screenshots demonstrate a real layout defect: the scrolling Library page leaves the video and essential controls partly offscreen. No claim of fullscreen acceptance or new APK physical testing follows from these results.

## Changes and acceptance
- Player is a dedicated bounded screen, outside the tab scroll view; no player scrolling. In landscape, tab chrome/headings yield space to video and essential controls. Closing the player restores the normal four-tab page. Portrait normal mode retains the tab bar.
- Enter/Exit fullscreen is explicit and does not force orientation. Fullscreen hides system bars with transient swipe access; exit/close restores them. Safe drawing insets protect controls around bars/cutouts.
- PlayerView FIT/letterboxing respects actual video/pixel aspect ratio, including portrait video; no assumed 16:9 container or crop/stretch.
- A 48dp header, flexible video area, 48dp timeline and 48dp ordered controls fit the available viewport without scrolling. Long titles ellipsize; all actions have accessible controls. Previous/Next remain disabled without a queue.
- LocalPlaybackViewModel owns the single foreground ExoPlayer with application Context. Rotation recreates only the Activity/surface; fullscreen changes only layout/insets. Decoder, position and playing/paused intent remain the same. No Activity/window/view is retained in the session.
- MainActivity pauses on actual background ON_STOP, excluding configuration recreation. Player close clears the session; finishing Activity releases it. Process/task restoration remains a separate, paused restoration (not background playback or an auto-resume promise).
- Back order: fullscreen → normal player → Library → Home → system Back. Close player exits directly; normal navigation and system bars return.

## Data and signing
Same package, Room v1, import URI references, persistent grants, collections/preferences and allowBackup=false. No data reset, migration, file deletion or key change. Version 0.0.6-phase03.4 / code 5 > installed code 4. Owner deliverable must pass scripts/verify-owner-apk.py using the existing Cloud identity. Default Actions keys are test-only unless equality is verified. No private key/password upload or generation.

## Tests and remaining acceptance
Actual outcomes: test-evidence/phase-03-4/report.md. Unit tests cover fullscreen state/Back ordering and separate paused saved-task restore. Android tests must assert playing and paused rotation, position/player identity retention, fullscreen toggle/Back, normal navigation, background pause, real video FIT, and full containment of controls/video on small landscape screens (including large font). No scroll action may be used to make controls visible. Existing import/Room/upgrade/restoration tests remain.

Samsung review checklist:
1. Install code 5 over code 4. Do not uninstall/clear data. Imported files and sort must remain.
2. Play your portrait MP4; rotate landscape. Video must be fully visible with letterboxing and controls reachable without scrolling. Repeat with a wide video.
3. While playing, rotate both ways and toggle Enter/Exit fullscreen: position continues without restarting or unexpectedly pausing. Pause; repeat transitions: it stays paused at the same position.
4. Fullscreen Back exits fullscreen and keeps the same player/state; next Back closes to Library; normal tabs and Back then work. Check system bars return. Fullscreen also has an explicit Exit button.
5. Repeat in landscape with larger system font, and with gesture/three-button navigation if available. Swipe system bars in fullscreen; controls must remain safe.
6. Phone Home/switch apps still pauses. Return stays paused. No service/PiP/background-play feature is added.
Report pass/fail/file formats/screenshots only; no private files or credentials needed.
