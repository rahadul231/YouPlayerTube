# Phase03.9 — ordered imported-media playback queues

Approved 2026-12-10 (Asia/Dhaka), implementing the queue portion of R2 in the saved release-readiness plan. Builds on PR10 without merging it or earlier prerequisites. Four tabs, all58 definitions, original ten-screen intent, package, Roomv1, preferences, backup policy and owner test signer remain. Version10/name0.0.11-phase03.9; no new dependency/permission.

## IMPLEMENTED

Select imported audio/video in Library in tap order, then Play selected queue. Sorting the Library is independent of selection order. At most100 unique Library IDs are accepted; records are looked up again before replacing a queue. A failed database read leaves the previous queue intact. Provider/remote references cannot become native local queue sources.

The application-scoped PlaybackEngine owns one ExoPlayer with its real Media3 playlist. Previous/Next and natural completion follow that playlist. Engine transitions update UI/task metadata without opening or seeking a second player. Fullscreen/rotation/recreation, background playback and PiP retain the queue and player. Offscreen video decoding is disabled when no Activity/PiP is visible; permitted audio continues and returning restores video without replacing the session or resetting its position/play intent. With background disabled, leaving pauses; tab browsing pauses and retains the queue for Return to player. A new queue load that finishes after leaving is prepared paused until the user returns to Play.

View playback queue opens a scrollable, accessible queue editor. Play any entry, move it up/down, or remove it. Noncurrent edits retain current item/position/play intent. Removing the current item selects its successor, or predecessor if last, preserving playing/paused intent. Removing the final item or Clear queue and stop ends the session/notification. Queue changes never delete Library metadata/files or release their persisted grants. Existing explicit Stop/Close/normal-player Back ends the session and clears its queue. Android Back first exits fullscreen; Back in the queue dialog closes that dialog.

Missing, unreadable and parser/decoder-failed sources remain in the queue with an explanation and remain in Library. Failure advances in the transport direction to a nonfailed candidate, with bounded attempts; if none remain, playback pauses with Retry/edit guidance. Explicit Play/Retry can retry an entry. Actual PlayerErrors drive skips; unselected-video capability inference is an advisory warning that keeps audio controls usable and cannot permanently fail an entry during surface restoration. Actual source errors are handled; cached/open media may remain readable after provider changes. Library removal/relink invalidates old queued references: changing the current Library entry stops the active queue, matching earlier safety behavior; an upcoming entry is removed from the queue. No destructive database recovery or original-file deletion.

The existing Android MediaSession publishes the same ordered queue, stable session item IDs, active entry and available Previous/Next actions. Expanded notification has Play/Pause, available Previous/Next and explicit Stop; compact action capacity/OEM appearance remains Android-controlled. Queue metadata includes titles/IDs, not private document URI values. Lock-screen filename visibility retains the existing policy and needs later privacy review.

PiP entry remains local-video-only. A mixed queue can continue through an audio successor within an already open native PiP window, showing an honest Audio state and current transport controls; it does not offer audio-only PiP entry. A following video reuses the same player/surface path and updates native aspect parameters. Closing PiP still follows the background setting. An API37-only renderer adapter uses Media3's existing placeholder surface instead of its failing detached-surface path, keeping the same native window/player and inherited security checks. Android26–36 renderer configuration is unchanged.

## PLANNED / limitations

This is a session queue, not a saved playlist. Stop, app process termination, force-stop or an APK update can end/clear the session queue; Library records, grants and preferences persist. Saved playlists/queue persistence, repeat/shuffle, sleep timer, collections/history/export and other R2/release features remain separate work. No process-death autoplay promise, YouTube queue/native streams, downloads or production signing change. Native PiP remains the platform window; the API37 codec-surface compatibility adapter does not create a replacement window/task.

## TESTING

TESTED: final Cloud/Actions builds pass73 JVM tests with0 failures/errors/skips; lint0 errors/11 warnings. Android28/36 retain their50-case passing runs,4 upgrade/replacement checkpoints and both restoration checks; the affected API37 rerun also passes50/all checkpoints/restoration. Sources and exact run links are distinguished in [the verification report](test-evidence/phase-03-9/report.md). JVM cases check selection order, immutable edits, edges/caps, source/type boundaries and saved UI selection/launch acknowledgements. Android tests use real decoders, native playlist transitions, actual Library/fixture bytes, missing/damaged sources, revoked URI access, OS MediaSession/notification actions, screen lock, fullscreen/recreation/PiP expansion and200% small-landscape queue controls. Delayed-lookup policy uses a gated repository port with real Room lookup/ExoPlayer to verify no background start. Compiling instrumentation is not counted as execution. Earlier suites remain regression checks.

## Samsung evidence and checklist

Owner confirms only Phase03.8 duplicate import: Already in Library and one entry. Removal/relinking, TalkBack, calls and headphone-disconnection remain UNVERIFIED. No new queue phone results yet.

1. Update to version10 without uninstalling/clearing data. Confirm existing imports, sort and background preference.
2. Select three files in a deliberate order, including audio and video. Play the selection; check Previous/Next, paused navigation and natural completion into the next item.
3. View the queue; move an upcoming item, remove an upcoming/current item, then return. Confirm order/position/play state, Library entries and original files. Stop should remove the notification and end/clear the queue.
4. Rotate and use fullscreen; enter video PiP, let/skip through an audio/video successor, then expand. Check same item/position and one audio stream.
5. With background enabled, press Home and lock the screen; use notification/lock-screen Play/Pause/Previous/Next/Stop. With it disabled, Home should pause.
6. Use a test file made unavailable/moved or with lost access: queue should explain/skip it without deleting its Library entry. Locate/relink remains a separate unverified phone check; original files must stay untouched.
7. Try the largest font/TalkBack or Voice Assistant in portrait/landscape, including queue labels and48dp controls. Calls/headphone disconnection remain unverified until separately reported.
