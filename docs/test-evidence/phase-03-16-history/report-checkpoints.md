# Historical playback-history checkpoints

Superseded by the final report; RUNNING/PENDING/UNRUN statements describe the checkpoint. Failed runs remain failed.

# Phase 03.16 — playback history verification in progress

IMPLEMENTED, not yet runtime verified or delivered. Branch `codex/playback-history`, [draft PR23](https://github.com/rahadul231/YouPlayerTube/pull/23), code19/name0.0.20-phase03.16. Baselinec2062cd contains all of unmerged PR22 and its verified CI98 appfee0b1c. PR22/main are not merged or changed. [Samsung v18 acceptance](../phase-03-15-collections/samsung-v18-acceptance.md) is owner-reported; v19 phone results remain unverified.

## Current implementation

The application-scoped shared engine observes native actual-playing state plus selected audio/video tracks. Opening paused media, inactive/unselected renderers and steady progress do not record. Item transitions and actual pause/resume use one shared recorder across all UI entry points, background service and PiP. No Activity-owned recorder or duplicate player.

A FIFO serializes actual-play recording with history edits and preference writes. It reads the durable flag before writing, fails closed on preference read errors, surfaces storage errors without interrupting playback, and prevents earlier pending writes recreating entries after Clear/remove. A subsequent actual play/resume may create history again. Default recording ON; OFF retains existing history, ON applies on the next actual play/resume, with no retroactive backfill on UI opening.

Room v1 is unchanged. New reads group legacy events into one latest row per Library ID; actual recording reuses its newest event identity and consolidates only that item's history metadata transactionally. Latest time never moves backward because of an older delayed event. History-only remove/confirmed clear preserves Library/files/grants/playlists/collections/current queue. Explicit Library removal cascades history. Legacy external references remain stored, with native replay disabled. No YouTube history/sync/streams.

History browsing has50-row pages, literal title/filename search and newest-first order. Replay resolves the current history/Library reference before starting the existing queue from the beginning. Missing/lost-access guidance and Locate use existing recovery, with stable Library identity. New saved task state and 200% font/48dp/label layouts follow existing UI patterns. No new dependencies/permissions/package/backup/key changes; DataStore adds only history_recording.

## Actual evidence so far

- Earlier first assembly/Android-test compilation succeeded; compilation is not native test execution.
- [Initial full Cloud run](cloud-initial-failure/result.json):122 JVM executed,121 passed/1 failed,0errors/skips. Explicit Retry reused the last search debounce, so the original immediate failure-state assertion observed Loading. Overall build FAILED; lint analysis incomplete, not passed. Raw XML/build and old ViewModel retained.
- [Affected correction](cloud-corrected-focus/result.json):8 history JVM tests executed/passed,0failures/errors/skips. Explicit Retry issues an immediate fresh non-debounced request, keeping assertions unchanged. APK pair assembled; lint0errors19warnings. The unchanged114 earlier tests retain their original passing evidence, not relabelled as re-executed here.
- [Layout/relink compilation](cloud-layout/result.json): APK pair and all12 new Android cases compile; lint0errors19warnings. Keep editor mounted during large-font typing; successful relink fixture now obtains a real persistable grant. Native runtime still UNRUN locally (Cloud has no KVM).
- Source6cf3356824f78b2144a4f88a60c174b595ad1c82 additionally uses contrast-safe confirmation text and selected-track actual-play gating; current Cloud/Actions verification is running. [CI99](https://github.com/rahadul231/YouPlayerTube/actions/runs/50136007648) must finish its focused12-case matrix before full104-case API28/36/37 regressions,122 JVM tests and update/restart gates. No pending/skipped result is called passed.

All existing evidence is preserved. No owner APK delivered until required runtime gates, exact package/version/certificate and tested-payload comparison pass. Same existing owner key only; no generation/rotation/upload/uninstall/clear-owner-data. No merge or Play publication. Full [scope and acceptance gates](../../phase-03-16-playback-history.md).


## First native gate — CI99 FAILED

EachAPI28/36/37 executes12cases:7real SQLite/preferences pass,5UI/native cases fail,0errors/skips. [Raw XML/digests](ci99-failed-focus/artifact-validation.json), [exact diagnosis and unrun gates](ci99-failed-focus/diagnosis.json). Correct native accessibility association must tolerate labels on a merged ancestor; actual field focus/text/query checks remain. Player Play is an accessible icon, not a visible text label; playlist helper must use saved-playlist-list and wait for actual catalog/detail loading. After real Home/lock the test must exercise notification return, not force ActivityScenario RESUMED. Background audio recording, notification pause/resume and background Next assertions were reached before that case failed; its PiP part was UNRUN. No application change is made for these supported test corrections; timeouts/assertions remain. Full build/JVM122 and104case/platform/update/restart gates were SKIPPED/UNRUN by focus failure.

[Final app-source Cloud build](cloud-final-source/result.json) passes assembly andlint0errors19warnings at6cf3356. Test-only corrections compile; a small native-editor diagnostic is added for the next run. No APK delivered and no merge.


## Corrected focus and build — CI100 checkpoint

Source346ec7beb046caf70042583d5408e455d2b1066a changes only Android tests/docs from app-source6cf3356. Focus12/12 perAPI28/36/37 PASS,0failures/errors/skips; all actual native recording paths including PiP/notification return, clear/current queue and200%fonts executed. [Raw reports/digests](ci100-focus/provenance.json), [equal PR/check-out trees](ci100-focus/source-tree-equivalence.json). Native trace confirms a focused editable node can have description=null, validating label association with the correct window instead.

Build executes122JVM/0failures/errors/skips, lint0errors26warnings, APK pair and artwork generation PASS. [Raw XML/inventories](ci100/artifact-validation.json). [Owner APK receipt](owner-apk.json) verifies same actual v18certificate, package, code19 and all392application payload entries equal to CI100. APK is WITHHELD while full104/platform and upgrade/restart gates run; Samsung19 unverified.
