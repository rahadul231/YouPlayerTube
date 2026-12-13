# Phase 03.10 — multiple-file import

Approved on 2026-12-10 (Asia/Dhaka). Branch `codex/multiple-file-import` builds on unmerged PR #11. Version code 11/name `0.0.12-phase03.10`; same package, owner test certificate, Room v1, preferences, backup policy, permissions and dependencies. All 58 requirement definitions and original written visual/provider boundaries remain. Launcher branding is separate.

## IMPLEMENTED

Library Import uses Android OpenMultipleDocuments/ACTION_OPEN_DOCUMENT with ALLOW_MULTIPLE. Select one or several files and confirm once. MIME input remains broad; actual media tracks are inspected instead of trusting extensions. Locate/relink uses a separate single-document launcher so multiple selection cannot reassign a recovery target.

The existing LocalMediaImporter processes documents sequentially with independent commits and lasting read grants. A failed write releases only newly acquired unused access. Existing entries/grants and earlier successful imports survive another file's failure. Source identity deduplicates existing entries, including retained IDs after relinking; repeated identical URI selections are processed once. Different document aliases are not universally content-deduplicated. Original files and the playback queue are not modified by import.

AppViewModel owns progress and per-document outcomes. A busy callback cannot replace an active batch. A summary distinguishes new imports, Already in Library and failures; View import results shows filenames, statuses and explanations in a scrollable layout with headings and a 48dp close target. Failed name lookup uses a selection ordinal rather than private URI text. Single-file import and cancel still work. Sorting, background preference, queue selection and player fields are untouched by import.

The ViewModel job/results survive supported configuration recreation. Task finish/process loss can interrupt remaining files; completed entries/grants stay committed. There is no automatic pending-batch resume or import service. The existing first-100 Library display cap remains; all successful imports are stored/counted. Results are transient, not another database table. Existing session-queue lifetime on Stop/process loss/update remains unchanged; saved playlists are separate.

The full regression suite exposes an existing PiP close/reopen failure on modern Android emulators. Experimental decoder changes did not fix it and were removed; the delivered player/service/queue/PiP code remains byte-identical to Phase 03.9. The exact cause is unresolved. Full modern-player regression acceptance is BLOCKED; the import workflow itself passes the new tests. See the report for failed and unrun checks.

## TESTED / verification status

Cloud: 81 JVM tests executed, zero failures/errors/skips, app/test APKs assembled, lint zero errors/12 warnings. Eight new unit cases cover three files/progress, partial failure, duplicates/creation time, failed-write grant cleanup, failed existing refresh, cancellation, preserved player/selection/preferences and busy/cancel handling.

Four new Android cases exercise the real launcher/ClipData callback with a controlled external Activity result, real Android read/persistable grants, actual WAV/video/FLAC metadata, Room reopen, results recreation, mixed-file results at 200% landscape/48dp close, one-file/reimport/cancel and an existing paused native queue. They passed on APIs 28/36/37 in the collected runs. Native picker selection gestures/Samsung My Files are not automated. The full 54-case regression suite and final modern-Android correction status, exact sources, failures and unrun checks are authoritative in the [verification report](test-evidence/phase-03-10/report.md).

Upgrade verification uses actual version 10 production source `823851b`. Only test fixtures/providers/manifest change in the baseline. Version 10 imports three real documents using its original importer; version 11 checks rows/grants/readability, preferences and marker through install-r and same-version replacement. No owner phone/data is accessed by emulator tests.

## Samsung checklist — UNVERIFIED

1. Install code 11 over the current app; do not uninstall/clear storage. Confirm existing Library entries, sort and background setting.
2. Tap Import audio or video. Long-press/select one file in Android's picker, select two more audio/video files and confirm once. Provider UI can differ. Confirm three outcomes/entries and open View import results.
3. Reimport those sources: Already in Library should retain one entry per source. Select only one file once, then cancel a later picker; both should still work.
4. Include an expendable damaged/unsupported file with good files. Good imports must remain; the failed file needs a named/numbered explanation. Reopen the app and play successful imports.
5. Pause an existing queue, import another batch and return; check order/item/position. Recheck fullscreen, rotation, PiP close/expand/reopen and background/notification controls with one audio stream. Largest-font landscape results must scroll and close normally.

Earlier Samsung duplicate-import confirmation remains separate prior-milestone evidence. New batch/update acceptance, removal/relinking, TalkBack spoken order, calls and headphone disconnection remain UNVERIFIED until the owner reports them. No PR merge, key change, branding change or Play submission.

## PR12 verified follow-up

Owner confirms Samsung multiple-file selection/import works on delivered version11, separately from automated results. Version12 fixes the application window/decoder lifecycle: all required CI69 current gates pass(81 JVM,56 Android/API28/36/37 plus upgrade/restart checks). A separate results-test scroll/synchronization issue is corrected with stronger visible/target assertions and no import UI change. Earlier failed/unrun status above is historical; [final report](test-evidence/phase-03-10-pip-verification/report.md) is current. New version12 Samsung regression/TalkBack/calls/headphones/removal/relink remain unverified. No merge or branding implementation.
