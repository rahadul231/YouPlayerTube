# Phase03.6 — imported local media background playback

Owner approval 2026-12-09. Separate branch/PR builds on completed Phase03.5. Prior PRs remain unmerged. YouTube, remote sources, PiP and queues stay separate.

## Architecture and data
PlaybackEngine in AppContainer owns one application-context ExoPlayer. Activity ViewModel is a facade; the Activity, video surface, foreground service and native Android media session all control that same player. Rotation/background/re-entry never creates a second decoder/audio stream. MainActivity restores the active engine record/position on start or notification navigation. Explicit Stop clears media, pauses/stops codecs, releases wake lock through Media3, removes progress callbacks and stops the foreground service; app-local library rows and preferences are not removed.

DataStore adds only background_playback boolean, default false, preserving sort and all existing bytes/schema. Disabling the setting removes notification/service and pauses if already outside the app; foreground playback may continue until leaving. Preferences read/write errors never silently enable background playback. Roomv1/import URI grant code/backup policy/package/signing key unchanged. Code7 updates installed6.

LocalMediaService uses Android's framework MediaSession and MediaStyle notification, not a second player. FGS mediaPlayback permission/type and WAKE_LOCK are declared. Media3 WAKE_MODE_LOCAL holds CPU only while playing; audio focus and becoming-noisy handling stay with its standard AudioFocusManager/receiver. Media notification play/pause/Stop, seek, lock-screen transport and session metadata map to shared player commands. Private service is not exported and accepts no URI inputs; sessions can only control a previously user-opened LocalUri. No media/streams are extracted from YouTube. A MediaStyle active-session notification is exempt from Android13 POST_NOTIFICATIONS; device/channel/OEM settings can still affect presentation. No permission or system restriction bypass.

Service starts only from foreground user playback/enable action, immediately enters foreground, and is START_NOT_STICKY. No autoplay after process death/reboot/force-stop. OS/user service termination remains authoritative. Screen-off playback is not a promise of survival of Samsung battery restrictions or Android force-stop. OS security on a secure lock screen remains controlled by Android.

## Acceptance and tests
Default disabled: Home/screen-off pauses as before, no playback notification. Enabled: local audio and video audio continue after Home/lock; media transport works; returning selects current record/position without duplicate audio. Native Stop and app Stop remove the notification and current session. Transient audio-focus interruption suppresses audio then returns per Android focus policy; unplug pauses. Real phone calls/car Bluetooth/OEM battery behavior require Samsung checks even when simulated tests pass. Actual test outcomes: test-evidence/phase-03-6/report.md.

Samsung steps:
1. Update code7 over code6 without uninstall/clear-data. Check existing files and sort.
2. Settings → Background playback: verify default off. Play audio; Home/lock should pause.
3. Enable it; play an existing audio file. Home and lock the phone: audio must continue. Repeat with video audio.
4. Use notification and lock-screen play/pause. Tap notification: same filename/position returns and only one audio stream plays. Rotate/re-enter fullscreen; no restart/duplicate audio.
5. During playback try a real incoming call/another audio app. Check sensible pause/duck/resume and no audio over call. Unplug headphones: pause, no automatic speaker playback.
6. Use notification Stop and app Stop: audio ends and notification disappears. Reopening app must not silently resume stopped playback.
7. Toggle off, including while a current item exists: next Home/lock pauses; no background notification remains. Relaunch to verify setting persists independently of sort.
8. Report actual phone results separately; do not disable security or uninstall to diagnose. Notification channel/battery restrictions may need normal Samsung settings review; do not bypass them.
