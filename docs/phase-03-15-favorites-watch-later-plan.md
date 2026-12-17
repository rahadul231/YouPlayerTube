# Phase03.15 proposal — app-local Favorites and Watch Later

**Owner approved implementation after PR19 integration verification. IMPLEMENTED / TESTED in automation on PR22; Samsung v18 unverified.** Prepared after owner-approved PR20/21 integration and successful main CI89/90. Baseline: `213991af4160142a41e4be160638e11a73ffda01`, code17. [Actual main verification](test-evidence/pr20-pr21-main-merge/report.md). Documentation merge approval does not authorize this feature's implementation.

## Requirements and first complete workflow

Implement YPT-022 (app-local Favorites), the remaining Watch Later subset of YPT-026, and corresponding Library categories/actions in YPT-018/021. Keep the existing Home, Downloads, Library and Settings tabs. Favorites and Watch Later open within Library, with clear app-local labels and honest empty/loading/error states. They do not synchronize with YouTube. Original58 plus8maintainability definitions remain unchanged.

First functional slice: mark an imported item as Favorite from Library, open Favorites, find and play it with the same player, restart the app, then remove the Favorite while retaining its Library entry and original file. Complete the equivalent Watch Later workflow next using the same membership architecture. Do not add placeholder collection screens or imply the rest of the More menu works.

Playback history (YPT-033), automatic history recording, repeat/shuffle/sleep timer, active playback restoration after process death, downloads and provider integration remain separate. **Playing a Watch Later item does not automatically remove it**; removal is explicit. Editing collection metadata must not restart or replace a playing queue.

## Inspected foundations and proposed changes

Room v1 already has `favorites` and `watch_later`: one row per media ID, `addedAt`, foreign keys to Library with CASCADE. `CollectionRepository`/`RoomLibraryRepository` currently expose write-only favorite/watchLater upserts; the app only displays counts. There are no complete membership reads, removal contracts or category UI. Existing upserts alone are not a finished workflow.

| Files / layer | Proposed work |
|---|---|
| `domain/Repositories.kt`, proposed `domain/SavedCollections.kt` | Typed Favorite/WatchLater kind, paged query/result and reactive membership contracts. Explicit idempotent set/unset, honest write errors and stable media identities. Keep existing playlist/history APIs compatible; no history writes. |
| `data/local/LibraryDao.kt`, `data/RoomLibraryRepository.kt` | Indexed Library joins/counts and bounded reads, membership insert/remove, deterministic sorting and transactional validation. Repeated add retains original membership date. Membership removal deletes only the association. Preserve unavailable sources; propagate database errors rather than returning a false empty/success state. |
| `data/local/Entities.kt`, database/schema | Reuse current tables unchanged if query evidence supports it. No new dependency or migration expected. If an index/schema change proves necessary, stop to justify a versioned migration and test v1 retention; never use destructive fallback or silently recreate a failed database. |
| proposed `ui/SavedCollectionViewModel.kt`, `ui/SavedCollectionScreens.kt` | Reactive loading/empty/data/error state, bounded cancellable queries, saved selected category/query/page, pending-write handling and accessible row actions. Reuse current palette, source access/relink handling and player/queue entry points. |
| `ui/LibraryScreen.kt`, `ui/AppViewModel.kt`, `ui/YouPlayerTubeApp.kt`, `AppContainer.kt` | Library category entry points, membership actions and existing-state/DI integration. Preserve Library query/page/sort/selection on return; no fifth bottom tab or second player. |
| JVM/Android tests, `UpgradePersistenceTest.kt`, workflow baseline | Add meaningful state/Room/UI/update coverage below; retain existing playback and recovery assertions. Seed baseline collections using APIs already available in actual v17, then verify after signed update and real restart. |
| Progress, architecture, database/testing/update guides and matrix | Record actual implementation, executed/unrun/failed checks, limits and phone observations. Requirements definitions and signing instructions remain unchanged. |

No substantial dependency, SDK/toolchain, package, permission, signing, backup or artwork change is planned. Android9/API28 remains a required runtime target alongside the existing modern matrix; minSdk26 is preserved, not newly claimed device-tested.

## Browsing, playback and recovery rules

- Browse every membership using the existing50-row paging approach; search title/filename with bound literal queries, preserving current Library NAME/DATE/TYPE semantics and stable media-ID tie-breaks. Do not materialize a whole large collection on the UI thread or reintroduce a first100-only browsing limit. Distinguish an empty collection from no search matches and failed storage access.
- Start one item or an explicitly selected ordered subset through the existing canonical local queue. Keep its100-item session cap explicit; do not silently truncate a larger collection or pretend all items were queued. Previous/Next, completion, notification, fullscreen/rotation, background and PiP remain owned by the existing player/service.
- Missing files/lost access remain visible with existing guidance and Locate/relink. Relinking the same Library ID retains both memberships. Explicit Library removal cascades memberships; explain that separately from removing only a Favorite/Watch Later association. No original-file deletion, grant revocation, Library deletion or playlist mutation from collection-only actions.
- Initial additions/playback use imported local media. Preserve any legacy provider-reference rows without extracting native streams; label external references and disable unsupported native actions with a reason. Collection counts must state their scope honestly. No YouTube downloads, background/PiP bypass, provider sync or fabricated records.
- Announce selected/unselected state and collection removal distinctly from Library removal. Label every control, retain48dp targets/focus order/contrast, and use scrollable/reflowed layouts at200% fonts in portrait/landscape. Existing fullscreen overlays must keep the video geometry/player identity unchanged.

## Implementation and acceptance gates

1. Confirm current main/head/toolchain and original tables. Define typed contracts and add JVM cases for idempotence, cancellation/stale queries, failure state, explicit Watch Later removal and queue-launch errors.
2. Implement reactive Room reads and membership changes. Execute real Android SQLite cases: add twice/once retained, remove association only, cross-collection independence, deterministic paging/search beyond100, relink identity, Library FK cascade, disk reopen, transaction failure and non-destructive database errors. Verify no schema diff unless a reviewed migration exists.
3. Deliver Favorites end-to-end, then Watch Later; add Android UI tests that actually open/play an item beyond the initial page, preserve Library selection/sort when returning, and verify existing queue identity/transitions. Do not use only mocked repository tests as persistence evidence.
4. Execute v17→new-version, same-version replacement and post-process-restart retention checks with synthetic collections, playlists, Library files/grants and preferences. Test failures/unrun follow-up gates remain explicit. Cloud without KVM compiles/builds; native runtime execution uses GitHub Actions, never the owner's phone as a fixture.
5. Run nonzero JVM, lint/artwork, full API28/36/37 regressions and affected accessibility checks. Inspect actual XML and screenshots; preserve spoken TalkBack as a separate owner check. No assertion disabling or blind retries.
6. Deliver a separately reviewed unmerged feature PR and owner-key APK only after required gates pass. Use the existing key with fail-closed certificate verification and a code higher than the then-installed build (at least18 if17 remains latest); compare tested payloads and record source/checksum. No new key, uninstall, clear-data or Play action.

Acceptance: both local collections support add/remove, honest counts and complete search/paged browsing; memberships survive restart/update; selected items really play through the existing queue; all original files/Library/preferences/playlists survive collection edits; unavailable records/recovery/errors remain visible; automated reports and separately reported Samsung checks meet their stated scope. These are intended app features. Production signing/App Signing, privacy/Data safety, branding/licences/official-policy access, AAB/release testing and Play Console gates remain independent publication work.

Suggested Samsung check after a future implementation: update in place; add the same item twice to both collections; browse/search and play; restart and verify memberships; remove from one collection and confirm the other/Library/file remain; try disposable missing/relink; verify queue/fullscreen/PiP/background and large-font/TalkBack controls. These are **future unrun checks**, not covered by current v17 acceptance.


## Owner implementation approval — 2026-12-17

Owner explicitly approved Favorites/Watch Later implementation after merging19 at58011d7. Unchanged head and202documentation-only paths verified; merge commit4725cb6a77964a3021f0c8da6fc66f55d2267a63 preserves213991a+58011d7 parents and exact candidate tree. Main CI91 is running; feature code is held until its required gates pass. New branch codex/local-collections starts at that actual main. Existing key/package/data preserved, history separate, no Play publication. [Progress](progress.md).


## Implementation checkpoint

MainCI91 has completed successfully before feature coding. The collection workflow is now IMPLEMENTED on codex/local-collections;112JVM tests have executed successfully and all11new Android SQLite/UI cases compile. Native focus, full regressions, upgrade/restart and owner-signature/payload delivery verification remain pending. See [actual report](test-evidence/phase-03-15-collections/report.md); these are not yet runtime/device passes. The original coding-approval and RUNNING statements above are historical checkpoints, superseded within this scope.


## Final verification

Phase03.15 Favorites/Watch Later is IMPLEMENTED / TESTED in automation on unmerged PR22. Exact app/test/workflow source **fee0b1cc41b80efe3ff4a9671dba88d02100e2ed** passes CI98 attempt1: **114JVM;11focused Android cases EACH API28/36/37;92full Android cases EACH API28/36/37**,0failures/errors/skips. Five separate retained-data checkpoints and two actual restart outcomes pass perplatform; CI lint0errors/26warnings and artwork regeneration pass. Cloud114JVM/build/lint0errors19warnings also pass; guarded final assembly reuses unchanged tasks, not a new test execution. Existing-key owner **v18 /0.0.19-phase03.15** APK matches delivered17certificate and all392tested CI98payloads. Exact filename/source/checksum and retained92–97failures/unrun gates are in the [final report](test-evidence/phase-03-15-collections/report.md). App dialog focus and request-conflation defects are corrected; distinct native editor text-entry synchronization is corrected with original assertions/budgets preserved. No schema/permission/dependency/backup/platform/player change; all66requirements/artwork preserved. **Samsung v18 is UNVERIFIED**; prior owner17acceptance and encrypted-key backup/restoration remain separate. History remains separate; no PR merge, branch deletion or Play publication.
