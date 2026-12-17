# Historical implementation/resume checkpoints

Superseded by the final report. RUNNING/PENDING/UNRUN statements below describe their original checkpoint, not final verification. Failed runs remain failed.

# Phase03.15 — local Favorites and Watch Later

Status: IMPLEMENTED; verification in progress. Owner approved the saved plan after PR19 integration. New branch `codex/local-collections` starts at main `4725cb6a77964a3021f0c8da6fc66f55d2267a63`. No implementation PR merge or Play publication is authorized.

## Verified baseline integration

PR19's approved head58011d7446f386e108a184cead98a502a0ce4bd8 was unchanged, with202documentation/evidence-only paths relative to213991a. Create a merge commit produced4725cb6 with parents213991a+58011d7 and identical candidate tree7d566263. [Merge receipt](pr19-merge-receipt.json). No branches were deleted.

[Main CI91](https://github.com/rahadul231/YouPlayerTube/actions/runs/49993033394) at4725cb6 completes SUCCESS on attempt1:103JVM and81Android cases EACH onAPI28/36/37,0failures/errors/skips;5separate v16→v17/replacement/post-restart checkpoints and2actual restart outcomes perplatform. Lint0errors/26warnings and deterministic artwork regeneration pass. All four applicable jobs pass; optional branch-specific focus jobs skipped, not counted. [Hashed archives/raw XML/transcripts](main91/artifact-validation.json), [completed steps](main91/completed-gates.json), [restart outputs](main91/restart-outcomes.json). This is new postmerge verification, separate from CI90; no unchanged-code retry. Application coding began only after this gate completed.

## Implemented workflow and boundaries

Library now opens app-local Favorites and Watch Later, with add/remove actions showing actual membership. Collections use cancellable title/filename search,50-row pages across all memberships, existing name/date/type sorts and explicit ordered selection capped at the existing100-item playing queue. There is no100-item storage/browsing cap. A page/count/membership snapshot is read transactionally; per-Library-row membership reads are bounded to the visible page.

Play one item or a selected collection subset through the same application engine/service/queue. Missing/unreadable files remain referenced with existing Locate/relink feedback and bounded engine failure skipping. Removed Library/membership IDs are revalidated before queue launch; stale selections are pruned. Collection-only removal touches only the association, preserving Library/original files/current queue and the other collection. Watch Later is not automatically removed by playing. Legacy provider references remain stored/visible with unsupported native actions disabled; new additions require imported local known audio/video. No YouTube native streams, downloads, sync or background/PiP workarounds.

Reuse Roomv1 `favorites`/`watch_later`, primary keys and existing cascades. Duplicate additions retain the first addedAt; source/Library metadata are not rewritten. No schema/migration, dependency, SDK, permission, package, signing or backup-policy change. Version18/name0.0.19-phase03.15. MainActivity/manual DI adds one collection ViewModel; player/platform/import/recovery/preferences implementation stays unchanged. Dialog Back/Close returns to Library; query/page/selection state is task-restorable. Active queue/position persistence after process termination remains separate. Playback history is not recorded or implemented here.

## Actual checks so far

| Stage | Executed / compiled / unrun |
|---|---|
| [Initial Cloud build](cloud-initial/provenance.json) | Assembly/app and existing Android-test compilation,111JVM/0failures/errors/skips, lint0errors/19warnings. Includes8new collection JVM cases. Initial uncommitted inputs are hashed; not a final-source pass after later recovery fix/test additions. Native Android UNRUN. |
| [Next Cloud build](cloud-feature-compile-failure/result.json) | Overall FAILED at new Android test compilation: a Unit-returning text action was incorrectly chained to an IME action. App compiled. No native test executed. Failure log retained; correction splits those actions without weakening assertions. |
| [Final local JVM inputs](cloud-final-jvm/provenance.json) |112JVM executed,0failures/errors/skips, including9collection cases and a recovered-observer reopening check. Ran before the Android-test compile failure in that same build; not a global successful-build claim. Later correction changes Android tests only, so these unit inputs remain valid. |
| New SQLite/UI runtime | Android test compilation now SUCCESS after the receiver correction.7real Room cases +4UI cases remain runtime UNRUN pending GitHub Actions; no compile-as-pass claim. [Compile log](android-test-compile.txt). |
| Full feature regressions / upgrade / restart | UNRUN for new code pending focused gate and fullAPI28/36/37 workflow. Existing main91 results are not relabelled as new feature validation. |

Cloud has no KVM. Native runtime verification is in GitHub Actions. Workflow adds an Android9 collection focus gate, preserving all current suites/assertions/time limits before the full matrix. Baseline is actual v17/main4725cb6; test-only upgrade fixtures use APIs already present there to seed both memberships and first-added dates before replacement. Same-key isolated CI retention differs from owner update signing. No non-existent SQL migration will be counted.

## Delivery and physical checks

Owner APK is NOT YET VERIFIED/DELIVERED. Existing key availability is confirmed without reading/uploading credentials; fail-closed guard and public-certificate verifier remain required. Intended version18 is greater than owner-accepted17. Final delivery needs exact source, checksum, certificate and tested-payload comparison; CI's different debug signer must not be offered as an owner update. Do not uninstall/clear data.

New v18 Samsung checks remain UNVERIFIED. [Owner-reported v17 acceptance](../phase-03-14-playlists/samsung-v17-acceptance.md) and earlier encrypted signing-backup/restore stay separate from automated results. Spoken TalkBack, calls/headphone disconnection, switch access, wider OEM/codecs/SDK26/27 and exact intermittent historical native-codec causation remain outside any new pass claim. All original58 plus8maintainability definitions/artwork/provider boundaries remain preserved. No Play publication, production-key change or new history milestone.


## First native focus — CI92 FAILED, preserved

[CI92](https://github.com/rahadul231/YouPlayerTube/actions/runs/49997816660), source88718fea4a91eace7b025d2d220fca0338f4ba11:11executed,8passed/3failures,0errors/skips. All7SQLite and200%font UI pass;3UI cases query visible text for icon-only Next/Close player controls. Exact test frames and actual production contentDescription establish a selector defect, not failed persistence/native playback: those cases reached and asserted actual queued playback before failing to locate controls. [Raw evidence and correction rationale](ci92-failed-focus/provenance.json). Required full build/API28/36/37 jobs SKIPPED/UNRUN, not passes.

Selectors now use actual accessibility labels and assert visible/enabled before real clicks; all engine/queue/position/file assertions remain. Review additionally found a Dialog focus-owner capture outside its window: move it inside and assert Search clears actual field focus. Search helper scrolls to the field before editing at200% font. No wait/time-limit increase, native-codec workaround, assertion suppression or delivered intermediate APK. Revised source verification pending; the preliminary source887 owner artifact is withheld.


## Resume / modern focus investigation checkpoints

CI93's completed build executes112JVM/0failures/errors/skips, lint0errors/26warnings. Focus11/11 and fullAPI28's92cases/five retention checkpoints/two restart outcomes pass. API36/37 each run92with1failure(91pass,0errors/skips) in the immediate focus-false assertion for the second Watch Later dialog after large-font recreation; later replacement/restart gates thereUNRUN. [Raw mixed results and exact diagnosis](ci93/diagnosis.json), [completed step/outcome mapping](ci93/completed-gates.json). These original passes and failures remain unchanged, not relabelled.

CI94 fails compilation of the new diagnostic's missing semantics extension before any native test executes. Typed property indexing compiles locally, and the existing focus-false assertion/25s budget remain. [Compiler failure](ci94-compile-failure.json), [corrected compile](focus-sync-compile.txt). The revised test waits for Android's actual input-focused dialog before editing and observes actual field focus completion, logging initial/settled states instead of adding a sleep or weakening assertions. Synchronization diagnosis remains provisional until traced modern runs complete. Application inputs are byte-identical to EBC after these test/documentation-only changes.

CI95 at1678751704b16a84c33b78939c80cc769bfe38d6 passes focused11/11 onAPI28 and build112JVM/0failures/errors/skips, lint0errors/26warnings. [Focus XML and trace](ci95-focus/provenance.json), [current build reports](ci95/artifact-validation.json). Full three-platform runtime/upgrade/restart gates are still running at this checkpoint, not counted passed.

Existing owner v17 and prepared v18 actual APK certificates directly match. [Public-certificate continuity](owner-certificate-continuity.json). All392uncompressed application payload entries match current CI95, despite CI's different signature. [Payload receipt](ci95-owner-payload.json). These checks establish identity/source equivalence, not completed modern runtime verification. No intermediate candidate was delivered. [Short Samsung checklist](samsung-checklist.md) is future/unverified.


## CI95 diagnosis and scoped application correction

CI95 preserves112JVM,11focused and full92API28 plus retained-data/restart passes. API36/37 again complete92with91passes/1failure,0errors/skips; later replacement/restart thereUNRUN. Native window readiness was confirmed and the second large-font Watch Later field remained focused throughout the25s wait. This disproves a simple immediate-assertion-only explanation; exact internal OS/Compose re-focus mechanism is not traced. [Persistent-state evidence](ci95/modern-focus-diagnosis.json).

Source99e78f124f9eac87994c7ab15e7686f875456365 explicitly focuses the existing collection heading after IME Search, retaining a stable non-editor target within the dialog. No storage/player/permission/dependency change; original assertion/time limits and native-readiness traces retained. CI96 focused11/11 passes; full new-source runtime/update/restart checks remain pending. Old owner candidates were withheld; revised same-key code18 builds/verifies but is not delivered before those gates.


## CI96 completion — focus corrected, new filter-state failure

CI96 at99e78f1 passes112JVM,11focused API28,92API28 and all five retained-data/two restart checkpoints there. API36/37 each92executed/91pass/1failure,0errors/skips: collection filter not applied after25s, at different Watch Later opens. The original focus-false assertion passes in both modern traces. Later modern replacement/restart gates areUNRUN. [Raw counts/diagnosis](ci96/diagnosis.json), [artifact validation](ci96/native-artifact-validation.json). Existing-key code18candidate identity and392tested payloads match, but it remains withheld. New diagnostic preserves the filter assertion/time budget and records exact model/field state; new collections focus gate expands to28/36/37 before broad regressions. No new application change at this diagnostic checkpoint.


## Deterministic request-state reproduction

A targeted JVM test against99e78f1 executes1andFAILS: reopening the ready collection resets Loading without a read because an equal StateFlow window is suppressed. A process-local revision on every open/close/window change fixes request identity, including conflated close/reopen and query round trips. All11collection JVM cases execute andPASS after correction; raw before/after XML/builds preserved in [reproduction evidence](window-request-reproduction/diagnosis.json). No storage/playback/signing change. This proves a ViewModel defect independently; exact attribution of CI96 native filter failure awaits observed-state diagnostics. CI97 expands focused native checks across28/36/37 and remains on diagnostic-only source0e3075b while broad checks run.


## CI97 native diagnosis — separate input handoff and request identity

CI97 at0e3075b executes11focused cases perAPI28/36/37, allPASS;112JVM/build/lintpass. FullAPI28/37 each92pass plus5retention/2restart. API36 executes92with91pass/1fail,0errors/skips; later36replacement/restartUNRUN. Crucial trace: expected Collection UI, but Watch Later model isReady with unfiltered data and search empty; native InputText/EditableText empty andFocused=true. This is not the separately reproduced Loading stall. [Actual state and classification](ci97/diagnosis.json), [raw counts](ci97/native-artifact-validation.json), [steps/outcomes](ci97/completed-gates.json). A passing37run is not treated as a fix.

Test correction explicitly taps the editor, asserts Compose focus and waits for Android native editable input focus before SetText; actual field text, model query, ready data and final focus-false assertions remain. No sleeps, retries, model-search bypass or budget changes. Exact internal IME/Compose clearing mechanism remains untraced. Independent deterministic window-request application defect has a supported monotonic in-memory request revision and11collection JVM passes; Cloud full114JVM/build/lint0errors19warnings pass. Next-source focused/full verification and delivery remain pending.
