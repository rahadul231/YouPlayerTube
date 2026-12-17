# Phase 03.16 — playback history, v19

**IMPLEMENTED / TESTED in automation; Samsung v19 UNVERIFIED.** [PR #23](https://github.com/rahadul231/YouPlayerTube/pull/23) remains unmerged and includes all of unmerged PR #22/c2062cd. Main remains `4725cb6`. [Owner-reported v18 acceptance](../phase-03-15-collections/samsung-v18-acceptance.md) is separate from automation and new v19 checks.

Verified branch/test source **346ec7beb046caf70042583d5408e455d2b1066a**. Application implementation is `6cf3356`; later `346ec7b` corrects tests/docs only. Actions checks out temporary PR test merge `554710261d6464ff3610127a882c8aee29973f94`, whose entire tree `dc5882aa72a093cd7fa8523e4ca5852de34d30cd` equals the branch source. [Git-data proof](ci100-focus/source-tree-equivalence.json). This does not merge either PR. Final report commits change documentation/evidence only and reuse exact-input results, not another execution.

## Implemented behavior

- Library → History shows one latest entry per Library item, newest first, with filename/title search and complete 50-row paging. No first 100-only browsing limit. Replay resolves the current reference and starts the existing queue from the beginning.
- One app-scoped recorder observes Media3 actual `isPlaying` with a selected audio/video track and native item-transition identity. Paused opening, UI binding, surface updates and steady progress do not create history. Actual starts/resumes and item transitions update latest metadata without unnecessary duplicates.
- Library, saved playlists, Favorites, Watch Later, direct/automatic queue transitions, background audio/notification controls and PiP use this same engine/recorder. No second player or Activity-owned recorder.
- History-only removal and confirmed Clear preserve Library, playlists, both collections, original bytes/grants and current queue/playback. A FIFO orders edits after earlier recording writes, preventing late resurrection from those pending operations. A later actual play/resume can record again.
- Settings and History expose **Record playback history**. Default ON when the new key is absent; OFF keeps existing history and skips future records. Enabling applies to the next play/resume and does not backfill mere opens. Preference read failures fail closed; storage errors surface without stopping playback or resetting data.
- History survives disk reopen, signed replacement and actual restart. Missing/lost-access items keep Locate/relink guidance; explicit Library deletion cascades history. Legacy external references stay stored with native replay disabled. No YouTube history/sync/streams.
- Accessible labels, contrast-safe controls, 48dp targets and 200% font portrait/landscape layouts. Search retains its mounted editor while typing; explicit Retry bypasses typing debounce. Spoken TalkBack/OEM checks remain phone verification.

## Architecture and data preservation

`domain/PlaybackHistory.kt` defines typed queries/pages/repository and the serialized application recorder. `LibraryDao`/`RoomLibraryRepository` use the existing v1 event table: reads group legacy duplicates; actual playback reuses the newest identity and consolidates only that media ID's redundant history metadata transactionally. Older delayed events cannot move the item's latest time backward. No on-open rewrite, SQL migration, destructive reset, source reclassification or original-file mutation.

PlaybackEngine adds only a passive recording hook. MainActivity/manual DI adds PlaybackHistoryViewModel and its dialog; the canonical queue/service/fullscreen/PiP/import/recovery implementations remain. App-private DataStore adds only `history_recording`; old keys/backup policy are preserved. Package `com.youplayertube.app`, 58 original requirements and eight maintainability definitions, artwork, schema 1, dependencies/toolchain/SDK pins and permissions remain unchanged. [Architecture](../../architecture.md), [migration guide](../../database-migrations.md), [handover](../../developer-handover.md), [scope](../../phase-03-16-playback-history.md).

## Actual final verification

[CI #100](https://github.com/rahadul231/YouPlayerTube/actions/runs/50138818636), attempt 1, **SUCCESS** on the verified source. All seven applicable jobs pass. Standalone older PiP/playlist/collection focus jobs and optional diagnostic-only steps were skipped by workflow conditions, not counted as passes; the full suites still include those existing features.

| Gate | Executed result |
|---|---|
| JVM | **122 passed**,0 failures/errors/skips, including8 new history cases |
| New focused Android | **12 passed on EACH API 28/36/37**,0 failures/errors/skips:7 real SQLite/preferences, 4 UI and 1 background/PiP native case |
| Full Android 9 / API 28 | **104 passed**,0 failures/errors/skips |
| Full Android 16 / API 36 | **104 passed**,0 failures/errors/skips |
| Full Android 17 / API 37 | **104 passed**,0 failures/errors/skips |
| Retention, each platform | Five separate one-test checkpoints passed: actual v18 prepare, v19 verify, current prepare, package replacement verify and post-real-restart verify |
| Real restart, each platform | Saved Library task after actual background process termination and fresh Home launch after force-stop both passed |
| CI build/lint/artwork | APK pair generated; lint0 errors / 26 warnings; deterministic original artwork check passed |
| Owner APK | Existing-key guarded Cloud build; actual delivered v18 certificate matches; code 19 > 18 and package unchanged; all 392 application payload entries match CI #100, excluding only signing envelopes |

[Raw full XML/digests/inventories](ci100/artifact-validation.json), [focused raw cases](ci100-focus/provenance.json), [completed steps and real restart outputs](ci100/completed-gates.json), [tracked Android XML mapping](tracked-native-junit.json), [owner identity/payload receipt](owner-apk.json). Cloud has no KVM: native tests execute in Actions. CI's separately signed APK must not substitute for the owner-compatible update.

Tests cover actual-play edges versus paused opening/steady progress, duplicate/latest ordering and legacy consolidation, disabled/error preferences, queued writes versus clear/remove, every playback entry path, real notification return to the same Activity/task/player, native PiP pause/resume, clear while playing without stopping the queue,205 SQL / 125 UI entries and actual replay beyond the first 100, original byte hashes/grants/other-table preservation, relink/cascade, schema 1 disk reopen, corruption preservation and 200% layouts. Upgrade fixtures seed legacy duplicate events using APIs available in actual v18, preserve raw identities/times/positions after upgrade, verify missing-key defaults without resetting old preferences and explicit OFF after current-version replacement/restart. No invented SQL-migration count.

## Retained failures and supported corrections

- [Initial Cloud run](cloud-initial-failure/result.json):122 executed,121 passed / 1 failed,0 errors/skips. Retry inherited typing debounce, so the immediate error-state assertion still saw Loading. Overall build FAILED; lint incomplete. Explicit Retry now makes a fresh non-debounced read, keeping the assertion. [Affected8-case rerun](cloud-corrected-focus/result.json) passes; [layout build](cloud-layout/result.json) and [final app build](cloud-final-source/result.json) pass assembly/lint0 errors / 19 warnings. Compilation was never counted as native execution.
- [CI #99](ci99-failed-focus/diagnosis.json): EACH platform executes 12,7 SQLite/preferences pass and 5 UI/native cases fail,0 errors/skips. Full build/JVM/full regression/retention follow-ups were SKIPPED/UNRUN, not passes. Raw failure XML/transcripts/digests remain in [archive validation](ci99-failed-focus/artifact-validation.json).
- The native editor test wrongly required a label on the exact focused virtual child; successful traces show `editable=true`, `focused=true`, `description=null`. It now associates that focused/editable child with the correctly focused history window and its label ancestor, retaining actual text/query/focus assertions and existing 25s budget. No sleep or repeated typing.
- Play is an icon accessibility action, not a visible text label. Playlist modal uses `saved-playlist-list`, not the Library behind it, with real loading readiness. Correct selectors retain displayed/enabled and real queue assertions.
- After actual Home/lock, ActivityScenario cannot foreground the task merely by requesting RESUMED. The corrected test activates the existing notification contentIntent and asserts the same Activity, task and player before actual PiP. CI #99 had already reached background recording/notification pause/resume/Next assertions, but PiP was unrun; that failed test was not relabelled passed.
- CI #100 executes the corrected tests and then full required regressions without application changes from `6cf3356`. No assertion disabling, timeout inflation, unchanged-command retry or emulator/decoder workaround. Exact native label topology is shown in retained diagnostic traces.

[Historical checkpoints](report-checkpoints.md) preserve earlier RUNNING/PENDING statements as historical records. All earlier evidence is retained; final results do not erase failures.

## Owner update and remaining checks

Filename: **YouPlayerTube-0.0.20-phase03.16-v19-346ec7be.apk**

Source: **346ec7beb046caf70042583d5408e455d2b1066a**; versionCode 19 / versionName `0.0.20-phase03.16`.

SHA-256: `1c84fff488ad97413e788f559149c5828ea204a604a2b0f11ce7d6f5b4710c05`.

Public certificate SHA-256: `1d752f8188831d8c46717f6ea0af00e4018d00b5ea7521f14cca31e59fb357c2`.

Owner-signed download is linked in the delivery chat. No private key/password is committed, exposed or uploaded. Choose Update; do not uninstall or clear storage. The earlier encrypted signing-key backup/restore is an owner report, not a Library/media backup or production signing.

[Samsung v19 checklist](samsung-checklist.md) remains UNVERIFIED until owner reports. Prior v18 acceptance is separate. Calls/headphone disconnection, app-wide spoken accessibility, wider OEM/codecs, SDK 26/27 runtime, full Unicode folding and unbounded-library performance are not newly verified. Timestamps use the device clock. Active queue restoration after process termination, repeat/shuffle/timers and remaining features/publication gates stay separate. History does not add codecs or extend provider permissions. No PR merge, branch deletion, key rotation, purchase or Play publication.
