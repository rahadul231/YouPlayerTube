# Phase 03.15 — Favorites and Watch Later, v18

**IMPLEMENTED / TESTED in automation; Samsung v18 acceptance UNVERIFIED.** Branch `codex/local-collections`, [PR #22](https://github.com/rahadul231/YouPlayerTube/pull/22), unmerged. Verified application/test/workflow source: **fee0b1cc41b80efe3ff4a9671dba88d02100e2ed**. GitHub checks out temporary PR test-merge `c74f48c69e009a82398b74c791cb77fa082dccb5`, whose complete tree0b042e77b330cac24e9577c6eea9ab5aa2030d26 equals the branch source exactly; [Git data proof](ci98-focus/source-tree-equivalence.json). This does not merge the PR. The final documentation/evidence commit reuses that exact-input execution; it is not another test run. Playback history remains separate.

## Baseline and preservation

PR #19 was already merged at its unchanged approved head `58011d7446f386e108a184cead98a502a0ce4bd8`, with 202 documentation/evidence-only paths against `213991a`. Merge commit/main **4725cb6a77964a3021f0c8da6fc66f55d2267a63** has the expected parents and exact reviewed tree. It was not merged again. [Receipt](pr19-merge-receipt.json). [Main CI #91](https://github.com/rahadul231/YouPlayerTube/actions/runs/49993033394) passed 103 JVM tests and 81 Android tests on EACH API 28, 36 and 37, with 0 failures/errors/skips, five separate retained-data checkpoints and two real restart outcomes per platform, lint 0 errors/26 warnings and original artwork regeneration. [Raw baseline](main91/artifact-validation.json), [completed gates](main91/completed-gates.json), [restart outcomes](main91/restart-outcomes.json). Coding began after this gate passed.

Original 58 requirements plus eight maintainability requirements, artwork, package `com.youplayertube.app`, owner test signer, Room schema v1, DataStore keys, backup policy, SDK/dependency/toolchain pins and permissions are preserved. No destructive reset, original-file deletion, new signing key, owner uninstall/clear-data, branch deletion, PR merge or Play publication. [Protected source groups](preservation.json), [final source mapping](source-mapping-final.json).

## Implemented workflow

- Library actions add/remove imported local audio/video to either collection, showing real membership labels/counts. Duplicate additions retain the first membership date. Playing Watch Later never removes membership automatically.
- Each collection supports cancellable title/filename search, name/date/type sorting, honest loading/empty/error/retry states and complete 50-row paging. No first-100 storage/browsing cap. Counts/pages are transactional and membership reads are bounded to the visible Library page.
- Play one item or an explicitly ordered selection through the existing application player/service/queue, including Previous/Next and natural completion. The existing 100-item active selection cap is explicit. Metadata edits do not change a playing queue.
- Membership removal affects only its association, preserving Library/original file/grant, playlists, the other collection and current playback. Explicit Library removal cascades memberships. Missing/lost-access files remain visible with Locate/relink feedback and existing failure skipping. Stale selections are revalidated before queue launch.
- Durable memberships survive disk reopen, update and real process restart. Dialog kind/query/page/selection is task-restorable. Restoring an active queue after process termination is separate.
- Legacy external references stay stored/visible with unavailable native actions explained/disabled. New additions require known imported local media. No YouTube streams, sync, downloads or playback bypass.
- Item/action/selection labels, contrast palette and 48dp controls reflow at 200% fonts in portrait/landscape. Search explicitly focuses a stable non-editor heading. A process-local request revision prevents equal/conflated collection windows from leaving Loading without a new read.

`domain/SavedCollections.kt` supplies typed models/contracts. `LibraryDao` and `RoomLibraryRepository` implement existing-table reads and association writes. `SavedCollectionViewModel` owns bounded reactive state, pending writes, observer recovery and stale selection validation. `SavedCollectionScreens`, Library and manual DI integration use the existing queue entry point. No second player/service, schema change or SQL migration. Native player/platform/import/recovery/preferences implementations remain unchanged. [Architecture](../../architecture.md), [migration guide](../../database-migrations.md), [scope/acceptance plan](../../phase-03-15-favorites-watch-later-plan.md).

## Final executed results

[CI #98](https://github.com/rahadul231/YouPlayerTube/actions/runs/50077080625), attempt 1, exact source above, **SUCCESS**. All seven applicable jobs pass: three focused platforms, build and three full platforms. Optional standalone PiP/playlist-focus jobs and diagnostic-only branch steps were skipped by workflow conditions, not counted as passes. Full suites still include existing playlist/playback/PiP cases.

| Check | Actual result |
|---|---|
| JVM suite | **114 executed, 114 passed**, 0 failures/errors/skips, including 11 collection cases |
| Focused real SQLite/UI | **11 executed, 11 passed on EACH API 28/36/37**, seven SQLite and four actual UI cases, 0 failures/errors/skips |
| Full Android 9 / API 28 | **92 executed, 92 passed**, 0 failures/errors/skips |
| Full Android 16 / API 36 | **92 executed, 92 passed**, 0 failures/errors/skips |
| Full Android 17 / API 37 | **92 executed, 92 passed**, 0 failures/errors/skips |
| Retention, each platform | Five separate one-test checkpoints passed: v17 baseline prepare, v18 verify, current prepare, package replacement verify and post-real-restart verify |
| Real restart, each platform | Saved task after actual background process termination and fresh Home launch after force-stop both passed; not merely Activity recreation |
| CI build / lint / artwork | App and matching Android-test APK assembled; lint **0 errors/26 warnings**; deterministic original artwork regeneration passed |
| Cloud build | Source09a9465 executed **114 JVM tests**, 0 failures/errors/skips; app/test assembly and lint **0 errors/19 warnings** passed. Later native-test-only fee0b1c leaves app/JVM inputs identical. Guarded final assembly succeeds with 37 UP-TO-DATE tasks; no new test execution is claimed from those tasks |
| Owner update APK | Existing-key guarded build, same public certificate as delivered v17, unchanged package and code18 > 17. All **392 application payload entries** match tested CI98, excluding only signing envelopes |

[CI archive digests, raw XML and inventories](ci98/artifact-validation.json), [tracked raw Android XML copies](tracked-native-junit.json), [focused cases/traces](ci98-focus/provenance.json), [completed steps and real restart outcomes](ci98/completed-gates.json), [retention/focus checks](ci98/retention-and-focus.json), [Cloud raw results](cloud-request-fixed/provenance.json), [final assembly](final-owner-assemble.txt), [APK certificate/payload receipt](ci98-owner-delivery.json). Cloud has no KVM: runtime Android tests execute in Actions. CI uses a different isolated signer; its APK is not the owner's update file.

SQLite checks include original byte hashes/grants, duplicate/first-added date, cross-collection independence, FK cascade, sorting/literal search through 205 records, relink/reactive updates, on-disk v1 reopen and corrupt-database byte preservation/provider boundaries. UI cases browse 125 entries, find/play item120, preserve ordered cross-page selection and exercise actual Next/Previous/natural advance, shared player identity/fullscreen/recreation/position, missing/relink failure/skip/cascade, labels/48dp targets and 200% layouts. Existing full suites cover import, recovery, playlists, queues, fullscreen, background and PiP. Synthetic fixtures run only on isolated emulators, not the owner's phone.

## Failures, diagnosis and corrections

Earlier results stay preserved; later successes do not relabel failures or unrun gates.

| Checkpoint | Original result / correction |
|---|---|
| Initial Cloud | Assembly/111 JVM tests/lint0/19 passed. Later 112 JVM tests executed before new Android-test compilation failed on chaining a Unit-returning action. Calls split; compilation passed, with no compile-as-runtime claim. [Inputs](cloud-initial/provenance.json), [failure](cloud-feature-compile-failure/result.json), [compile](android-test-compile.txt) |
| CI92, `88718fe` | 11 native cases, 8 passed/3 failed: Text selectors for icon-only Next/Close. Corrected to actual accessibility descriptions with visible/enabled assertions. Downstream gates skipped/unrun. [Failure](ci92-failed-focus/provenance.json) |
| CI93, `ebc5e28` | Focus11/11, JVM112, API28 92 plus retention/restarts passed. API36/37 each92:91passed/1 focus-false failure after second large-font/recreated dialog; later modern replacement/restart unrun. Capturing the dialog's own focus manager was insufficient. [Diagnosis](ci93/diagnosis.json), [steps](ci93/completed-gates.json) |
| CI94, `0c432ff` | Diagnostic-reader compile failure, zero native execution/broad gates unrun. Corrected typed public semantics property access. [Failure](ci94-compile-failure.json), [compile](focus-sync-compile.txt) |
| CI95, `1678751` | Focus11/JVM112/API28 92 plus retention/restart passed. Modern APIs again92:91passed/1 focus failure each; later modern gates unrun. Native readiness plus existing25s observation showed persistent editor focus, not a brief immediate assertion race. Application correction focuses the existing non-editor heading. [Diagnosis](ci95/modern-focus-diagnosis.json), [raw evidence](ci95/artifact-validation.json), [all retained counts](ci95/all-retained-counts.json) |
| CI96, `99e78f1` | Original focus-false assertions pass in modern logs. Focus11/JVM112/API28 92 plus retention/restart passed. Modern APIs each92:91passed/1 different filter assertion failure; later modern gates unrun. APK withheld. [Diagnosis](ci96/diagnosis.json), [raw counts](ci96/native-artifact-validation.json) |
| CI97, `0e3075b` | Focus11 on each28/36/37, JVM112 and full28/37 92 plus retention/restarts passed. API36 ran92:91passed/1 filter failure; later36 gates unrun. Crucial trace: model **Ready**, search empty and native EditableText/InputText empty, despite expected `Collection UI`. Not a database Loading stall. Supported test correction taps the editor, observes Compose and Android editable input focus before SetText, then asserts text/model query/ready/focus state. A passing37 execution alone was not a fix. [Observed state/limits](ci97/diagnosis.json), [raw counts](ci97/native-artifact-validation.json), [outcomes](ci97/completed-gates.json) |
| Independent ViewModel defect | A deterministic JVM test fails when reopening a ready equal window: UI sets Loading but StateFlow suppresses its equal request. Process-local monotonic request identity fixes reopening and conflated close/reopen/search round trips. Before:1executed/1failed. After:11collection JVM passes; full suite114passes. This real application defect is **separate** from CI97's Ready/empty-input failure. [Before/after raw evidence](window-request-reproduction/diagnosis.json) |
| CI98, `fee0b1c` | Both supported corrections verified with original meaningful assertions/time budgets, plus actual text/native-editor checks, followed by all full/update/restart gates. No sleeps, retry typing, model-search bypass, assertion suppression, decoder/storage workaround or blind unchanged-command retry. |

The persistent modern focus defect is observable application dialog focus behavior; its exact internal OS/Compose refocus mechanism remains untraced. The distinct CI97 filter failure is text-entry/editor-handoff test synchronization, with the exact internal IME clearing mechanism likewise untraced. The deterministic request-conflation defect has direct JVM failure/correction evidence. Do not combine these into an unsupported single cause or claim an emulator/network root cause. [Historical resume checkpoints](report-resume-checkpoints.md) retain intermediate RUNNING/PENDING statements as historical evidence. All earlier APK candidates were withheld, not delivered.

## Owner update and remaining checks

**Filename:** `YouPlayerTube-0.0.19-phase03.15-v18-fee0b1cc.apk`

**Source:** `fee0b1cc41b80efe3ff4a9671dba88d02100e2ed`

**Version:** code 18 / name `0.0.19-phase03.15`

**SHA-256:** `704f1aae3290fddc97aa7ce25d221b01e5382bef96b830a6cc9e366fb87254fa`

**Public certificate SHA-256:** `1d752f8188831d8c46717f6ea0af00e4018d00b5ea7521f14cca31e59fb357c2`.

The delivery response links the owner-signed file. No keystore/password/private credential is committed or uploaded. Choose **Update**; do not uninstall or clear storage. If Android refuses the update, stop and report the exact message. Prior encrypted key-backup/restoration is owner-reported, not a Library/media backup or production signing.

Samsung v18 update/retention, spoken TalkBack order and OEM behavior remain **UNVERIFIED** until reported. [Short phone checklist](samsung-checklist.md). [Owner v17 acceptance](../phase-03-14-playlists/samsung-v17-acceptance.md) stays separate. Incoming calls/headphone disconnection, switch access, wider devices/codecs, SDK26/27 runtime, full Unicode case folding, unbounded-library latency and exact historical intermittent codec causation are not newly verified. The100-item active queue cap remains explicit; memberships have no such cap. Playback history, active-queue restoration and remaining approved/publication work are not claimed complete.

Main remains4725cb6; PR22 is an unmerged review candidate. No Play publication. Production signing/App Signing, privacy/Data safety/licences/current official-policy and Console gates remain separate.

Raw Android XML archives use an `app/build/` path excluded by the repository build-output ignore rule. All18 native XML files retained for main91/CI93/95/96/97/98 are also copied byte-for-byte to their artifact evidence roots; [path/SHA-256/count mapping](tracked-native-junit.json). This preserves failed cases and original archive paths without weakening the ignore rule or claiming another execution.
