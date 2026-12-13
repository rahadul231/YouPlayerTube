# Phase 03.7 — imported local video Picture-in-Picture

Approved by owner on 2026-12-09; separate branch codex/local-video-pip builds on unmerged PR #7. Native Android PiP only for LocalUri VIDEO records. YouTube, audio-only PiP, queues and remote playback remain separate. No dependency/toolchain/schema/backup/signing/package change; code8/name0.0.9-phase03.7 updates owner code7.

## Architecture and behavior
MainActivity's LocalVideoPipController adapts the OS window and RemoteAction parameters; it creates no player. Existing application-scoped PlaybackEngine, video surface and optional foreground media service keep the same ExoPlayer/item/position/play intent. A labeled PiP button appears for local video only. PiP hides application controls/navigation and fits the video to the window. Native system play/pause actions (and ±10-second seek when the device allows three actions, YPT-052) address a private receiver with immutable explicit PendingIntents, gated on the active local-video PiP session. No URI/content is accepted from intents.

Native aspect parameters apply pixel aspect and Android's supported ratio bounds; extreme shapes are letterboxed by the unchanged FIT player, not stretched/cropped. Manifest opts into resizable PiP and handles required size/orientation configuration changes. Normal rotation still updates Compose layout. Returning restores prior normal/fullscreen UI and does not reopen or seek the player. No automatic Home-to-PiP behavior: Home retains the background-setting policy unless the owner explicitly entered PiP.

A visible PiP Activity is paused/STARTED, so playback continues even when the background setting is off. Once hidden/dismissed (Activity STOP), off pauses and retains current item/position; on leaves the existing foreground media service playing with its notification. Explicit Stop remains authoritative and removes media/notification; stopping while PiP is active closes the empty PiP Activity. Closing PiP is not a force-stop and does not remove imports/preferences. No autoplay after process death/reboot is added.

Device FEATURE_PICTURE_IN_PICTURE and Android AppOps setting are checked on explicit entry. Unsupported/disabled/not-ready/OS-rejected entry shows a reason and keeps the item/player. No system restriction bypass or automatic settings changes. Audio-only files have no video PiP button. Existing fullscreen/background controls remain separate.

## Automated evidence
Actual execution/results: [report](test-evidence/phase-03-7/report.md). New domain tests cover provider/audio exclusion and pixel/aspect bounds. Android tests exercise actual OS PiP entry/return, same-player state, native RemoteAction intents passed to Android, paused portrait video, disabled AppOps rejection, audio exclusion and Activity close policy for background off/on. System menu appearance/physical PiP X/expand gestures remain Samsung acceptance checks even when action-intent/lifecycle tests pass.

## Samsung review checklist (unverified until owner reports)
1. Install the code8 update over code7; never uninstall/clear storage. Confirm existing imports, sort and background preference remain.
2. Play a local video and tap PiP (from fullscreen, tap video to show controls first). Video/audio should continue in one floating window without a restart or duplicate sound. No app tabs/header/timeline should remain inside it.
3. Use native PiP play/pause and expand back. Check filename/position and playing/paused state; repeat starting paused, with portrait/wide videos and after rotation. Check that original fullscreen mode is restored.
4. Background setting OFF: enter PiP, then use the system X/dismiss control. Audio should pause and no playback notification appear. Reopen app: same item/position, still paused.
5. Background setting ON: enter PiP and close it. Audio should continue with the existing media notification. Return: one player at current position. Notification Stop must end audio/remove notification. Also test Stop while PiP remains open.
6. Disable PiP for YouPlayerTube in normal Android special-access settings; try the PiP button. Expect a useful disabled message, ongoing original video, and no crash. Restore permission manually for further testing. Unsupported devices should explain unavailability; audio files must not offer video PiP.
7. Regression: fullscreen overlay hide/show, Back, seek, rotation, Home/lock behavior with background on/off. Calls and headphone unplug remain UNVERIFIED from Phase03.6 unless explicitly tested/reported; this PiP milestone does not claim them passed.
