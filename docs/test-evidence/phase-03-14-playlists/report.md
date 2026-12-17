# Phase03.14 — saved local playlists: final verification

[PR21](https://github.com/rahadul231/YouPlayerTube/pull/21) remains unmerged. App/test/workflow source **55b28408643f79a1aeea3ea01c0cdf20bdf145af**, based on PR20 **dec055c6af0b8191e0ff9a0e32c536932467ae3f**. It contains the verified PiP fix, not documentation-only PR19. Main stays9ff8406; PR19 stays85ccd766/open. No merge, branch deletion, signing change, data reset, GitHub release or Google Play publication.

## Implemented and preserved

Library now provides saved playlist create/rename/delete, single-file and ordered-selection additions, duplicate-safe membership, move up/down and remove. Names1–200 characters are trimmed; rename retains ID/creation time. Empty/loading/error states are real. Source contracts/models, repository transactions, PlaylistViewModel and scrollable UI dialogs are separate; no added dependency. About reads actual APK version metadata.

Existing Roomv1 playlist tables/indices/FKs are reused. No entity/schema/version change, no SQL migration needed or claimed executed. Both destructive recovery prohibitions and allowBackup=false remain. Library sort/background preferences, package/minSdk26/toolchain/provider boundaries, original artwork and all 66 requirement definitions (including original 58) are unchanged. [Protected source receipt](preservation.json), [schema/migration guide](../../database-migrations.md), [architecture](../../architecture.md).

Remove/delete touches only playlist metadata, never Library rows/files or the active queue. Explicit Library removal follows existing FK cascade, explained by confirmations/editor; surviving order remains. New membership edits atomically rebuild positions; old append uses max(position)+1 so cascade gaps cannot collide. Failed/stale/provider/over-capacity additions leave stored members intact. Error states do not masquerade as empty data or delete a failed database. Missing files remain referenced with access/Locate guidance. Existing Library relink results now appear inside the playlist dialog; failed recovery retains its original source, with Play/Locate disabled during recovery.

Play playlist passes saved ordered Library IDs through existing startLibraryQueue: one application player/service/notification/Previous/Next/natural advance. Queue is an independent snapshot; editing/deleting a definition does not edit the playing queue, and editing that queue does not overwrite the saved definition. Fullscreen, recreation, PiP and background policy retain their existing ownership. Existing native engine/controllers/LocalPlayer resource fix are byte-identical to PR20.

**Limits:** new definitions support 100 imported items, matching current native queue; oversized additions fail without truncation. Larger/externally referenced legacy definitions remain stored/visible with explicit local-playback restrictions. Definitions persist across restarts/updates; automatically restoring a stopped/dead process's active queue/position remains a separate milestone. Favorites/watch-later/history/repeat/shuffle/sleep/YouTube/Downloads and most Settings remain unfinished. No provider streams or bypass added.

## Actual automated results

| Stage | Actual outcome |
|---|---|
| Cloud initial gates | App/test compilation and real JVM execution;103 final JVM cases (9new),0 failures/errors/skips. Earlier102-case snapshot retained separately; not counted as103 or as new execution |
| Initial new-test compile | FAILED on missing Flow import/Dp bounds in instrumentation test; corrected before native execution. [Retained excerpt](initial-compile-failure.txt); compilation alone is never runtime evidence |
| [CI86](https://github.com/rahadul231/YouPlayerTube/actions/runs/49863173340),9334e692 |10 API28 cases:8 pass,2 UI-test lazy-row discovery failures,0 errors/skips. Broader gates UNRUN. [Failed XML/transcript](ci86-focus/) |
| [CI87](https://github.com/rahadul231/YouPlayerTube/actions/runs/49864291028),7df1ba7 / app9334e692 |SUCCESS:10 focus,103 JVM,81 Android cases on EACH API28/36/37,0 failures/errors/skips; lint0 errors/26 warnings; five retained-data checkpoints and two actual restart outcomes per platform |
| **[CI88](https://github.com/rahadul231/YouPlayerTube/actions/runs/49867710752), final55b28408** |**SUCCESS:10 focus,103 JVM,81 Android cases on EACH API28/36/37,0 failures/errors/skips. Lint0 errors/25 warnings. Five retained-data checkpoints +two actual restart outcomes per platform. Artwork regeneration passes.** |

CI86 failures were missing already-composed nodes: catalog row below the200% viewport and Library action after scrolling. The corrected test uses performScrollToNode on the foremost lazy list and synchronizes loading before asserting display/click/size. No app workaround, assertion removal, longer sleeps or retry-until-green. CI87 proves that correction and initial workflow. Later review identified missing relink feedback inside the modal; final55b28408 adds visible existing Library feedback and a stronger real failed-relink assertion. Old87 success does not establish that new behavior; CI88 executes it. All earlier failed/unrun results remain preserved and separate.

Raw final evidence: [focus10](ci88-focus/), [JVM/lint](ci88-build/), [API28](ci88-api28/), [API36](ci88-api36/), [API37](ci88-api37.0/), [restart log lines](ci88-restart-results.json), [job/step gate mapping](completed-job-gates.json). Initial87 sources/cases/hashes are retained alongside them. Counts are per run/platform; repeated cases are not summed as unique tests. The separate branch-specific pip-focused diagnostic is skipped by design; all normal PiP assertions remain in each81-case suite. No required current gate is failed/unrun. Final evidence-only commit uses [skip ci] and reuses these exact executable/test/config inputs, not a fresh execution at its later SHA.

## Coverage and upgrade evidence

Seven real Android SQLite cases verify rename identity, membership/deduplication/order, metadata-only deletion with retained bytes/Library, v1 cascade gaps/legacy append, atomic stale/source/capacity rejection, reactive media/membership updates, on-disk reopen and corrupt-file preservation. Three UI/native cases exercise actual CRUD/additions, shared ExoPlayer Previous/Next/natural completion, paused position/fullscreen/recreation/native PiP expansion, independent queue edits/deleted definitions, real missing-file skip with retained references, actual failed relink feedback/original source preservation,200% portrait/landscape labels and48dp targets/confirmations. Generated real MP4/WAV fixtures live only in the test APK, not production records. No new decoder/container support is claimed; existing format cases remain regressions.

The upgrade job builds the delivered v16 production source dec055c6 with baseline-compatible test additions. It seeds a real schema1 named playlist (including deliberate position gaps), Library/media bytes/grants and sort/background preference BEFORE install-r replacement with v17. Baseline verify, same-version replacement and post-restart verify assert name/identity/membership/order, original files/read grants and preferences. Five separately executed checkpoint cases and two process-death/force-stop navigation outcomes per platform are retained; no uninstall/clear-data. This proves named isolated same-signer emulator upgrades, not every owner device or a non-existent SQL migration. Owner signing is verified separately below. Cloud has no KVM; native executions are Actions, not compile claims. [Source/checkout mapping](source-mapping.json).

## Signed review APK

**YouPlayerTube-0.0.18-phase03.14-v17-55b28408.apk**. Package`com.youplayertube.app`, code17>owner16, name`0.0.18-phase03.14`, source55b28408 above. SHA256 **a838d12aa12a36623c17e58399013a44059b61db41c3266331fc056f884c1466**.

Existing owner signer SHA256 **1d752f8188831d8c46717f6ea0af00e4018d00b5ea7521f14cca31e59fb357c2** verified with apksigner/package/code guard; no private key/password uploaded. A changed-source Cloud build actually executes compilation/assembly, then assemble at committed55b28408 validates37 UP-TO-DATE tasks under the pre-existing-key guard; cached tasks are not claimed as a new compile/test run. All 392 uncompressed APK entries, including 301 DEX/manifest/resource entries, exactly equal the tested CI88 APK. Signing/envelope/file hashes differ as expected; the CI signer is not delivered as an owner update. [Identity/build receipt](owner-apk.json), [payload comparison](ci-owner-apk-comparison.json).

Delivery is the exact signed file/checksum through Codex chat, without a GitHub release or Play publication. Install as **Update**, never uninstall/clear data; stop if Android reports a signature conflict. Existing key, package, schema, preferences and grants are preserved. No change to the owner-reported encrypted key backup/restore; signing backup is not an app-data backup.

## Physical checks and review

Owner-confirmed v16 results are [separately recorded](samsung-v16-acceptance.md) and also appended to PR20's description without changing its head. All **v17 Samsung playlist/regression checks remain UNVERIFIED** until reported. Automated semantics/200% layout checks do not establish real TalkBack spoken output, calls or headphone disconnection. Earlier unreported recovery/interruption checks remain unverified.

[Short Samsung checklist and scope](../../phase-03-14-saved-playlists.md): update/retained Library/preferences; create/rename/add duplicates/reorder/remove; restart saved order; Play Previous/Next/completion/fullscreen/rotation/PiP/background; delete while keeping Library/files/current queue; disposable missing/relink and large-font/TalkBack checks. PR21 is ready for owner review and remains unmerged/cumulative on PR20; PR19 stays independent. No further feature is started.


## Later Samsung v17 acceptance — 2026-12-17

The owner now reports all listed playlist, persistence, playback, file-preservation, large-font and TalkBack checks passed on Samsung. [Exact owner-reported scope and limits](samsung-v17-acceptance.md). This supersedes the pending v17 checklist statements above; automated CI88 counts/source/signing receipts are unchanged. It does not establish calls/headphones, switch access, app-wide accessibility certification, every codec/device or future feature acceptance. The documentation-only sign-off and [PR19–21 integration proposal](../../pr19-pr21-merge-plan.md) reuse valid unchanged-code results; no merge, new APK or runtime execution is implied.
