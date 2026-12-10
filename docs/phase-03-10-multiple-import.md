# Phase 03.10 — multiple-file import

Approved by the owner on2026-12-10 (Asia/Dhaka). Builds on the existing Phase03.9 branch/PR11 without merging it. Code11/name0.0.12-phase03.10, same package/test signer, Roomv1/preferences/backup policy/dependencies/permissions. All58 definitions and original ten-screen/provider boundaries remain. Launcher branding is separate.

## IMPLEMENTED

Library Import uses Android OpenMultipleDocuments/ACTION_OPEN_DOCUMENT with ALLOW_MULTIPLE. Select one or several files and confirm once. MIME input remains broad; actual tracks are inspected, rather than trusting extensions. Locate/relink uses a separate single-document launcher, so multiple selection cannot reassign a recovery target.

The existing LocalMediaImporter processes documents sequentially, one independent mutation/commit at a time. Each valid file obtains its own lasting read grant, and each failed write rolls back only newly acquired unused access. Existing entries/grants and earlier successes survive another file's failure. Source identity deduplicates existing entries, including IDs retained after relinking; repeated identical URI selections are processed once. Different document aliases/names are not universally content-deduplicated. Nothing copies/deletes original media or automatically edits/plays the queue.

AppViewModel owns progress and per-document outcomes. Busy callbacks cannot replace an active batch. A summary distinguishes new imports, Already in Library and failures; View import results shows each filename/status/reason with a scrollable accessible layout and48dp close target. A failed name lookup uses a selection ordinal without exposing opaque private URIs. Single-file/cancel behavior remains supported. DataStore preferences/queue selection/current playback are untouched by import.

Configuration recreation retains the activity ViewModel/results/job where Android supports it. Finishing the task/process loss can interrupt remaining files; completed entries/grants stay committed. No automatic pending-batch/process-death resume or import foreground service is claimed. The existing Library first100 display cap remains; all successful imports are stored and counted. Results are transient, not another database table.

## TESTED / pending execution

Cloud81 JVM tests executed with0 failures/errors/skips; app/test APK compilation and lint complete. Exact lint counts are recorded in the final report. Eight new JVM cases cover three files/progress, partial failure, duplicates/creation time, failed-write grant cleanup, failed existing refresh, cancellation, preserved player/selection/preferences and busy/cancel handling.

Four Android cases compile. They exercise the actual app picker launcher/ClipData callback with a controlled external Activity result, real Android read/persistable URI grants, real WAV/video/FLAC metadata, Room reopen, partial failure/results UI at200% landscape, single/cancel/reimport and an existing paused native queue. The external system picker's interaction is substituted; this is not a claim that native picker selection gestures or Samsung My Files UI were automated. Android execution is pending CI. The existing50-case queue/player/data/accessibility suite remains a regression gate.

Upgrade verification uses actual version10 production source823851b and read-only synthetic fixtures. Version10's test-only prepare imports three documents with its existing single importer, then version11 checks rows/grants/original readability, preferences and marker through install-r and same-version replacement. No owner phone/data is accessed by emulator tests.

## Samsung checklist — UNVERIFIED

1. Install code11 over the existing app; do not uninstall/clear storage. Confirm existing Library, sort and background setting.
2. Tap Import audio or video. In the Android picker, long-press/select one file, select two more audio/video files, then confirm once. Provider UI may differ. Confirm three results/entries; open View import results.
3. Reimport those files: Already in Library should retain one entry per source. Select just one file and then cancel a subsequent picker; both should remain supported.
4. Include an expendable unsupported/damaged file with good files. Good imports must remain; the failing file should have a named/numbered explanation. Reopen the app and play the successful imports.
5. Keep a queue paused/playing, import another batch, then return. Check order/position/state; also use fullscreen/PiP/background controls as before. Largest font/landscape results should scroll and close normally.

Prior Samsung duplicate-import confirmation remains prior-milestone evidence. New batch/update acceptance, Library removal/relinking, TalkBack, calls and headphone disconnection remain UNVERIFIED.
