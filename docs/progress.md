# YouPlayerTube — Development State

Updated: 2026-12-18 (UTC). This file is the authoritative progress record.

## Phase 03.17 — approved limited browser implementation

**IMPLEMENTED / VERIFICATION IN PROGRESS.** Owner approval covers URL entry/navigation, persistent custom website shortcuts, a prioritized own-WebView filtering pilot with per-site exceptions and honest external provider shortcuts. It does not authorize universal provider support, merges, production signing or Play publication. [Implemented scope/data decisions](phase-03-17-browser-pilot.md), [actual verification](test-evidence/phase-03-17-browser/report.md).

Baseline is PR24/0ef6705, containing unmerged PR22 and23. New implementation branch is `codex/browser-foundation`, code20/name0.0.21-phase03.17. Dependency-only compatibility assembly passed. Two feature compiles failed (import ambiguity, then WebView receiver shadowing); both logs remain, with no unit/native pass claimed. Cloud131JVM/assembly/lint0errors21warnings passed and10new native cases compiled. CI101 cancelled; CI102 focused checks FAILED (28:6/10pass;36/37:5/10pass), with broad regression/retention gates SKIPPED/UNRUN. CI103 remains failed (28:8/10pass;36/37:7/10pass;old-source37control1/4pass), with broad gates unrun. Screenshots/viewport metadata reveal a detached0×0WebView under stale Compose home UI; polling did not advance the Compose clock. CI104 proves Compose synchronization resolves video/filter checks on28/old+current37:28all10pass,37current9/10pass with script-link history failure. API36aborted after3passes when emulator disappeared; remaining7cases not completed, broad gates unrun. Real trusted link gestures preserve native history assertions and current Chromium protections. CI105current28/37each10/10pass; same37old-source control5has only the pending-native-intent failure (4pass), proving the separate Browser handoff guard while old navigation/video/filter/font pass with corrected tests. API36again loses the emulator at video startup after3completed passes, remaining7notcompleted; no OOM/fatal cause established. CI-only Android software decoding configuration for36 is being verified with original assertions; broad gates remain unrun. Failed evidence is retained; no owner APK is delivered. Samsung20 checks remain UNVERIFIED. Roomv1, app_preferences, package, original icon, test key and native player/service/fullscreen/PiP code are preserved. No uninstall/clear app data, key generation/rotation/upload or Play action.

The owner now explicitly approves browser URL entry, beyond the earlier narrow manual-editor exception. Website settings use a separate versioned DataStore instead of an unnecessary Room migration. Android9 custom remote pages use an external-browser security fallback; controlled pages/filter tests remain in-app. Website background/PiP/downloads remain outside this milestone. Existing local-media behavior is separate.

## Historical provider/browser requirements audit — superseded by approved Phase03.17 scope

**DOCUMENTED / RESEARCHED, application implementation PLANNED.** The owner adds Facebook, Instagram, YouTube, TikTok and manual website shortcuts, excludes Twitter/X, prioritizes Google Play publication and own-browser ad filtering. YPT-067–YPT-084 make 84 IDs; all 66 historical rows are retained verbatim, with explicit supersession of changed Home/URL/account/scope decisions. [Findings and conflicts](browser-provider-feasibility.md), [proposed browser/filter pilot](browser-milestone-plan.md), [source/test evidence](test-evidence/browser-provider-audit/README.md).

Current official research is available through the connected research service, with acquisition caveats. **BLOCKED:** four direct Cloud provider probes were denied by the network proxy before origin. **UNRUN:** all 35 provider/manual-site capability test cases; no in-app browser integration exists. No new Android feature or regression execution is claimed. CI #100 remains valid for the unchanged local-media source, separately from website tests. Source inspection and documentation/preservation checks are the only newly completed repository checks.

Recommended first milestone: persistent HTTPS shortcuts, secure origin-visible browsing and a controlled/permitted own-WebView filter pilot, with truthful unfiltered official-browser fallbacks. Provider-specific login/filter/media, secure legacy-engine support, website-owner permission/terms, privacy/branding and production signing remain gates. No application/test/workflow/schema/permission/artwork/version/signing/data changes or merges; this documentation branch builds on PR #23 without merging PR #22 or #23. Review the plan before browser implementation.

Current integration: PR #19 at the approved `58011d7` is merged, producing main **4725cb6a77964a3021f0c8da6fc66f55d2267a63**, version code 17. Main CI #91 passed on attempt 1: 103 JVM tests and 81 Android tests per API 28/36/37, with zero failures, errors or skips; five separate retention checkpoints and two actual restart outcomes per platform; lint 0 errors / 26 warnings. [Retained main evidence](test-evidence/phase-03-15-collections/report.md).

Current review: **PR #23, `codex/playback-history`, version code 19 / `0.0.20-phase03.16`**, contains all of unmerged PR #22 at `c2062cd`. CI #100 passes 122 JVM tests, 12 focused history cases and 104 full Android cases on each API 28/36/37, plus upgrade/replacement/restart gates. [Final report, exact source and owner APK identity](test-evidence/phase-03-16-history/report.md). PRs #22 and #23 remain unmerged. Main has not changed during this milestone.

Owner reports: Samsung v18 Favorites/Watch Later acceptance and the previously confirmed encrypted signing-key backup/restoration are recorded separately from automation. **Samsung v19 is unverified.** Calls, headphone disconnection and unreported physical checks remain unverified.

Current handover: [developer guide](developer-handover.md). All original 58 requirements and eight maintainability definitions are unchanged. Package, existing signing key, Room v1 schema, prior preferences, backup policy, Library/playlists/collections and original files are preserved. No branch deletion, key rotation, phone-data operation or Play publication. Earlier entries below are historical checkpoints; later final reports supersede their pending states without erasing failures.

## Historical approved PR17/18 integration — completed verification

MERGED exactly as approved: PR17/936e604→40ad3ab; only after new main CI81 passed, PR18/6e838e6→9ff8406. Parents and final tree match the reviewed simulation. Main is `9ff8406b9eee696147659e6232e92a05aed45285`; both original heads and earlier history remain ancestors. All19pre-existing branches are retained with unchanged development heads. [Receipts and actual results](test-evidence/pr17-pr18-main-merge/report.md).

TESTED: CI81 executed88JVM and64Android cases per28/36/37,0failures/errors/skips, four update/replacement checkpoints and two real restart outcomes perAPI. CI82 build executes94JVM;28/36 execute69cases each and pass all update/restart gates. Initial37executes69with1actualPiP/surface-decoder failure; later replacement/restart thereUNRUN. One affected37job rerun at unchangedmain9ff passes69with0failures/errors/skips and all four checkpoints/two process outcomes; latest overall82SUCCESS. Reports/ZIP hashes/XML checked and retained; build/28/36 reused explicitly, no double-counting. Lint0errors/26warnings retained. This is not a permanent-fix claim: abandoned-surface/AVC root cause remains open for release-quality investigation.

DOCUMENTED only in this follow-up: current main/clone/version/progress pointers, raw result/evidence mappings, original failure diagnosis and open risk. No app/test/workflow/dependency, original66requirement definitions, signing/data/backup/launcher changes. New relative-link/hash/source comparisons are documentation verification, not additional app tests. Scoped Samsung v15 and encrypted test-key backup/restore confirmations remain owner reports; other physical checks stayunverified. No new feature, owner APK, key access/rotation, phone-data operation or Play publication. This documentation PR remains unmerged without approval.

The PR17/18 section above is the historical CI81/82 checkpoint, not current main status. Phase03.13 subsequently demonstrated and corrected app view/surface ownership; exact intermittent native-codec causation remains bounded. Its original failed/unrun evidence remains unchanged. [Later diagnosis](test-evidence/api37-pip-surface/report.md).

## Status definitions
- PLANNED: approved scope without completed code.
- IMPLEMENTED: code exists, validation incomplete.
- TESTED: named checks executed with evidence; scope and environment recorded.
- BLOCKED: prerequisite missing; reason and next action recorded.

## Phase03.12 — YPT-019 Library search and complete browsing, 2026-12-13

BASELINE: current main `4818aefeb049b38924abb76d9e69276048d6cee8`, the approved history-preserving PR16 merge; CI79 verification is already recorded in the separate documentation-only PR17. This feature branch starts at main and does not incorporate PR17. No merge is authorized.

IMPLEMENTED / NOT YET VERIFIED: filename/title search, Clear search and bounded50-row Previous/Next pages with real match counts and deterministic name/date/type sorting. Queries cover every stored row, including beyond500; stale searches cancel and typing is debounced. Saved task query/page and selection remain separate from the process-owned playback queue. Selections persist across pages/search/sort and explicit removal drops only that ID. Invalidated final pages fall back to a valid page; errors retain metadata and surface Retry. No full-library materialization on the UI thread, fabricated production media, schema/dependency/signing/package/backup changes or destructive recovery. Version15/name0.0.16-phase03.12. All original58 plus8maintainability definitions and provider boundaries remain intact.

PLANNED AUTOMATED: six new JVM state/cancellation/restoration cases, three real Android Room cases (1005rows/all sorts/literal search/relink invalidation/disk reopen), two UI cases (125rows/find and actually play beyond100/cross-page queue/removal/200%font landscape/recreation), existing regression, v14→v15 upgrade/replacement and process restoration gates. Compiling tests is not executing them. [Current results, limitations and phone checklist](test-evidence/phase-03-12-library-search/report.md).

BLOCKED DELIVERY: selected Cloud executor failed to start; its status later reports connected but command execution remains unavailable. The existing owner key is in that environment and has not been replaced, uploaded or read. GitHub CI uses its separate isolated signer and must not be delivered as an owner-compatible update. Owner-signed APK verification/delivery is pending access to the existing key. Samsung search/paging/new-version retention, spoken TalkBack and responsiveness are UNVERIFIED; older narrower phone confirmations remain historical.

### Phase03.12 verification — CI80 complete / owner APK blocked

TESTED AUTOMATED: [Actions80](https://github.com/rahadul231/YouPlayerTube/actions/runs/49146309928), exact app/test source `3c3603331b38f7a9e956b002b3cca3e114907b99`, passes all4jobs:94executed JVM tests/0failures/errors;69Android tests on EACH API28/36/37 with0failures/errors/skips (including all3newreal-Room+2newUI cases); each platform passes4v14→v15/replacement checkpoints and2real restart outcomes. Tests actually browse1005rows in all3sorts, find/play item112 through the real player, preserve cross-page/search/sort selection, cancel obsolete searches, restore query/page, reopen populated storage and check200%font/small landscape/removal. Lint task and deterministic artwork/schema-diff gates pass; warning count was not independently extracted. Raw status transcripts, per-case outcomes and artifact digests/source mapping retained in the [report](test-evidence/phase-03-12-library-search/report.md). No failed/unrun check counted as passing; diagnostic-only repeat/probe branches were not requested.

IMPLEMENTED/TESTED review code is pushed in [PR18](https://github.com/rahadul231/YouPlayerTube/pull/18), remainsdraft/unmerged because owner-compatible APK delivery is unfinished. Main remains4818; PR17 remainsopen/separate. Final reports-only commit reuses CI80 for unchanged app/test/workflow inputs, not a new execution. No existing evidence or local saved files were overwritten. Original66requirement definitions, manifest/package, dependency catalog/wrapper, Roomv1 schema/database builder and preference storage have identical Git blobs to main.

BLOCKED: Cloud command execution still unavailable; prior verified owner key has not been accessed, generated, rotated or uploaded. CI artifact `app-debug.apk` is code15 but its signer differs; it is NOT a phone-update deliverable. Its checksum is recorded only for CI provenance. Owner-APK filename/hash/download link and same-certificate verification remain UNRUN, pending reconnection of the existing environment. No uninstall/clear-data/key replacement workaround. PHYSICAL: no Samsung result for this feature/version yet; paging/search/retention/responsiveness/spokenTalkBack checklist and prior unreported phone checks remainUNVERIFIED. Feature implementation is complete but milestone delivery is not.

### Phase03.12 Samsung acceptance and integration review

PHYSICAL / USER-REPORTED PASS: owner confirms v15 Library search, browsing, playback, queue selection, retained data and restart checks. OWNER-REPORTED COMPLETE: encrypted backup and verified restoration of the existing signing key. [Exact scope and limits](test-evidence/phase-03-12-library-search/samsung-acceptance.md). No passwords, key contents or private backup details are requested or recorded. These confirmations do not verify unreported TalkBack/200%font/removal/relink/call/headphone checks or independently identify the installed APK/certificate. No phone data or signing configuration is changed.

TESTED REVIEW: live main remains4818aef; PR17 at936e604 and PR18 at0f714ea before this documentation update independently branch from main. CI79 passes integrated main; CI80 passes unchanged PR18 application/test/workflow inputs. Downloaded CI80 artifact ZIP hashes and XML confirm94JVM and69Android cases per28/36/37,0failures/errors/skips; lint0errors/26warnings. Four update/replacement checkpoints and two process outcomes perAPI remain separately recorded. New checks in this review validate stored evidence/trees/links; no app tests or builds were rerun for documentation. [Raw validation](test-evidence/pr17-pr18-review/ci80-artifact-validation.json).

PREPARED FOR APPROVAL: [PR17→PR18 merge plan](pr17-pr18-merge-plan.md). Initial simulation found only progress/version documentation conflicts; PR18 sections are relocated to preserve both histories and allow a clean combined tree. PR17's evidence stays separate. Final simulation/input comparison is recorded before marking PR18 ready. Main remains unchanged; no merge/rebase/branch deletion or new collections code. Cloud commands now work, so the earlier executor-access blocker is historical. Current phone acceptance is recorded as owner evidence, not invented APK delivery metadata. Unresolved codec/device risks and unreported phone checks remain open. After both approved merge commits and verified main CI, propose R2 saved local-media playlists; its implementation requires separate approval.

## Baseline reconciliation
Phase 01: APPROVED and COMPLETE on 2026-11-07. All 58 requirements YPT-001–YPT-058 and the original ten-screen design remain unchanged.
Phase 02: TESTED cloud build foundation. GitHub main baseline b689cd0ef3643150fd63aae6b5679d29591b44a7.
- Actions [build #6](https://github.com/rahadul231/YouPlayerTube/actions/runs/42660941551): successful debug assembly, APK upload and Gradle 9.6.0 wrapper execution/assembly.
- APK SHA-256: a77cb9c15d2e5875a711a559dc1b1c0d09973bdc5e718490c87eaa5b4a3d06fd.
- User confirmed installation and launch on Samsung Galaxy J4+ SM-J415F, Android 9/API 28. This is user-reported device evidence, not a Codex device test.
- Unit-test task reported NO-SOURCE: zero tests executed; no passing test suite was established.
- Release signing, release APK and modern-device behaviour remain PLANNED.

## Phase 03.1 — COMPLETE / user sign-off received
APPROVED for implementation 2026-11-12; completion signed off by user 2026-11-13. IMPLEMENTED and TESTED within the scope below.

- [PR #1](https://github.com/rahadul231/YouPlayerTube/pull/1) merged into main. Verified merge commit: `65dd9a3f54dcd1d751703c51af046bea10d33825` (65dd9a3).
- Implemented: MVVM foundation, Home/Downloads/Library/Settings, Back rules, selected-tab saved state, per-tab scroll state, genuine empty screens and typed media-source/eligibility contracts.

### Automated evidence — independently inspected
- Codex Cloud: JDK 17, Gradle wrapper 9.6.0; debug APK and instrumentation APK assembled; 17 JVM tests, 0 failures/errors/skips; lint 0 errors, 6 warnings. [Raw Cloud evidence](test-evidence/phase-03-1/README.md).
- [Actions build #9](https://github.com/rahadul231/YouPlayerTube/actions/runs/43302349235) on main at the merge commit: job successful; assembly/test-APK/lint step successful; logs explicitly show `Executed 17 unit tests`. APK and verification-reports artifacts uploaded. Verified 2026-11-13.
- JVM tests verify navigation decisions, ViewModel saved-state transitions and media-source/download rules. Instrumentation test compiled; device execution is NOT established by this workflow.

### Physical-device evidence — user-reported, accepted
User sign-off received 2026-11-13: updated APK installed and tested successfully on Samsung Galaxy J4+ SM-J415F, Android 9/API 28. Confirmed: Home, Downloads, Library, Settings, Back navigation, scrolling and rotation.
These are manual device checks by the user, not Codex-run instrumentation. The message supplies no APK hash or device logs; artifact identity is not independently linked by checksum.
Real process-death restoration, force-stop persistence, TalkBack/font-scale/performance and modern-device behaviour were not included in this confirmation and remain unverified. Phase 03.1 is complete without expanding the sign-off to those checks.

## Phase 03.2 — IMPLEMENTED / review PR open
Implementation approved 2026-11-13; PR #2 planning documentation is merged at `37999dbc9e388d3a98166bd1ab3a78d2eb93516f`. Branch: codex/phase-03-2-persistence. No implementation PR merge is authorized.

TESTED compatibility gate before schema expansion: Room 2.8.5, KSP 2.3.13, DataStore 1.3.0, existing Kotlin 2.4.10/AGP 9.5.0/Gradle wrapper 9.6.0/JDK 17. KSP-generated probe database, debug APK and existing 17 JVM tests succeeded (2m 10s). Probe removed before full schema work. [Gate log](test-evidence/phase-03-2/compatibility-gate.txt).

IMPLEMENTED / ready for review in [PR #3](https://github.com/rahadul231/YouPlayerTube/pull/3): Room database v1 (exported six-table schema), validated media/collection models and repository contracts, application-scoped injection, real reactive Library summaries/metadata, persistent default sort, and explicit loading/error/retry states. Full media import/playback/downloads and collection editor screens remain PLANNED. All 58 requirement definitions and original ten-screen/provider documents remain unchanged.

TESTED: [Actions #22](https://github.com/rahadul231/YouPlayerTube/actions/runs/43320059842) passed all four jobs for source commit `48383842c9d701ce89371af10c99409636ac7a60`. 30 JVM tests passed; 11 Android Room/UI tests plus 2 separately sequenced upgrade tests passed on EACH of API 28, 36 and 37.0. Actual process termination/task restoration and force-stop/fresh Home checks passed on all three. Same-key rebuilt Phase 03.1 -> 03.2 install retained data without uninstall. Real Room corruption/incompatible-schema tests preserve stored data; history/metadata deletion tests preserve media bytes. Lint: 0 errors / 6 warnings; app and test APKs generated. [Complete report and raw evidence](test-evidence/phase-03-2/report.md).

At the 2026-11-13 review, TESTED scope was automated Cloud/emulator verification and Samsung checks were blocked by the original build #9 signing mismatch. On 2026-12-08 the owner reported a fresh Cloud Phase 03.2 installation and four-tab checks; see current milestone for the new signing target. Full persistence/device acceptance remains unverified. Overall owner acceptance/sign-off remains pending; do not call the physical upgrade compatible. [Device checklist](phase-03-2-device-checklist.md) starts with this signing gate. API 37 foundation tests pass, but targetSdk 37 remains provisional for later platform/media-service features.

Signing clarification received from owner during implementation: no known reusable signing key. [Signing evidence, secure configuration proposal and safe migration options](signing.md) documented before resuming further storage work. Existing signing and allowBackup=false policy remain unchanged. BLOCKED: guaranteed in-place upgrade of the owner's build #9 APK until signing identity/key continuity is established. No uninstall, package change or signing-key replacement is authorized/performed. Development/emulator tests continue independently; the proposed new reusable key setup needs owner approval.

## Phase 03.3 — local import and foreground playback (delivered milestone)

APPROVED by user 2026-12-08: continue existing code with a real local audio/video import → Library → play workflow. [Review PR #4](https://github.com/rahadul231/YouPlayerTube/pull/4), branch `codex/phase-03-3-local-playback`, is based on PR #3 head `de3e1eed`; PR #3 is not merged or modified by this work. No unrelated placeholder screens added. Full scope, limitations and acceptance checklist: [Phase 03.3 workflow](phase-03-3-local-workflow.md).

IMPLEMENTED: single-document SAF picker with persisted read access; actual track inspection and metadata validation; deterministic local IDs and re-import without duplicate rows; real Library play actions; Media3 local audio/video, play/pause, timeline and ±10-second seeking; focus/headphone handling; foreground lifecycle pause/release; paused saved-task player restoration; Back closes player first. Database v1/schema and backup policy unchanged. No external file deletion/copying, fake records or network playback.

TESTED (initial Cloud run): 45 JVM tests executed, 0 failures/errors/skips; debug app/test APK build and lint completed. Final source `c28a3be` passed all four jobs in [Actions run 48117846737](https://github.com/rahadul231/YouPlayerTube/actions/runs/48117846737): 45 JVM tests and 15 Android tests on EACH of API 28/36/37.0, plus four sequenced upgrade/replacement tests and real process/force-stop restoration per API. New content/import, actual Media3 audio/seek and Library/player recreation tests executed successfully. Earlier canceled/failed attempts are retained in the report; they are not passing evidence. Real SAF UI/grant survival and Samsung codecs remain manual checks. New Android instrumentation covers real content metadata, Room reopen/re-import and Media3 audio/seek plus Library/player UI recreation, and final execution evidence is now linked above; compilation alone was not treated as a pass.

User-reported physical evidence, 2026-12-08: Phase 03.2 Cloud APK freshly installed on Samsung; all four tabs open (screenshots supplied). Most features correctly showed planned. User says they independently uninstalled the older installation; stop asking its version. This supersedes the old build #9 phone signing blocker for this new installation; no Codex uninstall or data clear occurred. This is not a Phase 03.2 persistence/codec sign-off.

Owner upgrade target: existing Cloud certificate `1d752f8188831d8c46717f6ea0af00e4018d00b5ea7521f14cca31e59fb357c2`; versionCode 4 (previous installed 3). Existing key reused, no generation/rotation. `scripts/verify-owner-apk.py` verifies the public APK signature, package and increasing code. Actions ephemeral debug keys remain test-only and may differ. Durable private-key backup/secure CI key provisioning remain PLANNED, never silently substituted.

PLANNED next: library queue and playback history/resume, then approved PiP/background/audio service milestones with platform review. Authorized remote providers, YouTube search/embed, downloads, collections and full Settings remain PLANNED. No additional milestone is claimed complete.

## Phase 03.4 — fullscreen and small-landscape player (delivered milestone)

APPROVED 2026-12-09: fix the real scrolling-player defect, add fullscreen enter/exit, preserve playback position and playing/paused state through rotation and fullscreen transitions, and give fullscreen Back precedence. Branch `codex/player-fullscreen` builds on PR #4 head `03d088b`; existing implementation PRs are not merged.

User-reported Samsung evidence for Phase 03.3 (not automated tests): sound, pause/resume, seeking, ±10 seconds, reopening imports and intended pause on leaving the app work. Landscape screenshots show video/controls clipped below the scrolling tab content. These confirm the local workflow but do not establish new fullscreen acceptance.

IMPLEMENTED: dedicated non-scrolling bounded player; actual FIT/letterboxed video; fullscreen/system-bar controls; retained foreground LocalPlaybackViewModel decoder, position and intent across configuration changes; actual background ON_STOP still pauses; Back exits fullscreen before player/tab navigation. Same Room v1, package, import grants, preferences, backup policy, provider boundaries and key. Code 5 > installed 4; name 0.0.6-phase03.4. No service/PiP/background milestone added.

TESTED: [Actions run 48138366009](https://github.com/rahadul231/YouPlayerTube/actions/runs/48138366009), source 502a799, passed all four jobs: 48 JVM tests and 19 Android tests on EACH of API 28/36/37.0, plus four sequenced upgrade/replacement tests and real process/force-stop restoration per API. Strict 480x240dp / 130% font portrait/wide FIT and full unclipped control containment, same-player position/playing/paused rotation/fullscreen/Back and actual background pause passed. API 37 uses its actual AOSP software AVC decoder after a documented goldfish host-decoder failure; no production codec change or skipped video test. Earlier slider bounds failures and codec failures remain in the [complete report](test-evidence/phase-03-4/report.md). Owner APK code 5 SHA256 92bbe5a1… passes same-signature/package/version gates. [Architecture and Samsung acceptance checklist](phase-03-4-fullscreen.md). New physical-device fullscreen/rotation/layout acceptance remains PLANNED. All 58 requirements and original ten-screen decisions are preserved.

## Phase 03.5 — overlay and media containers

APPROVED 2026-12-09. Branch codex/overlay-media-formats builds on Phase03.4 without merging prior PRs. IMPLEMENTED fullscreen hidden-by-default tap overlay with stable full-size video, broadened document picker and actual Media3 extractor validation. Version code6/name0.0.7-phase03.5, unchanged package/key/Room schema/preferences/backup policy. No substantial decoder dependency added. WMV/ASF requires a separate extractor/codec proposal. TESTED: Actions48267643964 source658c659 passed48 JVM tests and23 Android tests on EACH of API 28/36/37, plus upgrade/replacement and process-restoration checks. All eight specified container/codec combinations decoded on all three emulators; ASF/WMV and damaged payload rejected and error retains Room entry. Samsung fullscreen hide/show is confirmed below; remaining physical-device acceptance remains PLANNED; see [scope and Samsung steps](phase-03-5-overlay-formats.md) and [actual report](test-evidence/phase-03-5/report.md). User's new screenshots show the existing code5 controls consuming video area; they are not code6 acceptance. Existing 58 requirements/provider boundaries remain.

## Samsung overlay confirmation — user-reported 2026-12-09

Owner confirms Phase03.5 fullscreen controls can be hidden and shown. This is physical Samsung evidence for that interaction only; it does not turn emulator format results into physical-device codec verification. Phase03.5 code/evidence remain saved/pushed in PR#6, unmerged.

## Phase03.6 — local background playback

APPROVED 2026-12-09. IMPLEMENTED on codex/local-background-playback, building on unmerged PR#6. Default-off persistent setting, application-scoped shared engine, Android media-session foreground service, notification/lock-screen controls and explicit Stop. No queues/PiP/YouTube background work. Room/import grants/sort/backup policy/key/package preserved, code7 > code6. TESTED: Actions48302184164 sourceeccb119 passed all jobs after retrying one dependency-resolution failure:48 JVM tests;28 Android tests on EACH of API 28/36/37, plus four separately sequenced upgrade/replacement tests and actual process-restoration checks per API. Existing format/overlay/layout/rotation/database tests passed. Same-key code7 Cloud APK and checksum verified; see [actual report](test-evidence/phase-03-6/report.md). [Architecture and Samsung checklist](phase-03-6-background.md). Physical Samsung confirmation received 2026-12-09: owner reports background playback now works and media notification appears. This supersedes the earlier failure report for those two observations only. Incoming calls, headphone disconnection, other interruption scenarios and unreported checks remain UNVERIFIED; no additional phone checks inferred.

## Phase 03.7 — imported local video PiP

APPROVED 2026-12-09. IMPLEMENTED on codex/local-video-pip, based on unmerged PR#7/28857d0. Native PiP button/video-only UI, same shared player/position/play intent, fitted aspect, native play/pause actions, disabled/unsupported explanations and background-setting close policy. Code8 > owner code7, same package/key/Room v1/imports/preferences/backup policy. TESTED: Actions48348822771 sourceac8bfc0 passed53 JVM tests,34 Android tests on EACH of API 28/36/37, four sequenced upgrade/replacement tests and actual process-restoration checks per API. Real native PiP window/action/FIT/playing-paused/return/close-policy cases passed after correcting test-clock synchronization; failed attempts retained. Verified Cloud owner APK code8 SHA256293ec671… matches existing signer. See [actual report](test-evidence/phase-03-7/report.md), [architecture and Samsung checklist](phase-03-7-pip.md). Owner reports PiP works on Samsung on2026-12-10; physical confirmation is limited to that statement. Recents card disappears while PiP is active and returns after closing; task/expand audit follows. Exact Samsung expand position/state, calls and headphone disconnection remain UNVERIFIED unless separately reported. YouTube, queues and other milestones remain separate.

## Release-readiness audit — 2026-12-10

REQUESTED by owner; technical audit/plan prepared in [PR#9](https://github.com/rahadul231/YouPlayerTube/pull/9), branch codex/release-readiness-audit. Production application source/version8/signing/package/Room/imports/preferences/backup policy unchanged. Only tests/docs change. Samsung reports PiP works and Recents card hides during PiP, returns afterward. AOSP Android 9/current pinned-task filtering and actual manifest/flags support normal system behavior; no duplicate task fix.

TESTED: Actions48393564894 source38154c1 passed53 debug JVM tests,34 Android tests on EACH API 28/36/37 plus sequenced upgrades/process restoration. Native SystemUI expand returns same Activity/task/player, one app task, paused8000ms or continuing playback. Cloud unsigned release AAB/lint preflight passed;8 native binaries have16KB-aligned LOAD segments;90 runtime artifacts/license metadata inventoried. Release-unit task unavailable:0 release-unit tests executed. Theme filled-button contrast3.08:1 is a verified accessibility defect;200%/TalkBack and physical calls/headphones remain UNVERIFIED.

BLOCKED public production: incomplete approved workflows/placeholder UI, production signing/data-export migration/backup setup, privacy/branding/license notice gates, provisional target37/current Play policy verification and exact Console requirements. Official documentation-host confirmations did not complete; no network settings changed, no current deadline/tester quota invented. Owner has not configured/checked Console; this does not block account-independent app work. No purchase/key generation/rotation/merge/Play upload/publication. [Detailed plan](release-readiness-plan.md), [all58 requirement status matrix](release-readiness-matrix.md), [evidence](test-evidence/release-readiness/report.md). Next proposed local-library/recovery/accessibility milestone is PLANNED, not implemented by this audit.

## Phase 03.8 — IMPLEMENTED / TESTED automation; Samsung review pending (2026-12-10)

[PR #10](https://github.com/rahadul231/YouPlayerTube/pull/10), open/unmerged and stacked on PRs#3–9. IMPLEMENTED: confirmed metadata-only removal, access detection/retry, transactional SAF relink retaining identity/associations, duplicate-source reconciliation, explicit AA palette and labeled48dp player/Library controls. Original media is never deleted; database failures never recreate/reset data. Room v1, preferences, provider boundaries, all58 definitions, original ten-screen intent and owner test signing setup preserved. Version9/name0.0.10-phase03.8.

TESTED: [Actions48428394341](https://github.com/rahadul231/YouPlayerTube/actions/runs/48428394341), source91a9b1d, all four jobs successful after retrying only API 28's pre-compilation dependency failure.64 JVM tests;42 real Android tests plus4 sequenced v8→v9/replacement checkpoints on EACH of API 28,36,37.0. Actual process-death/task and force-stop/fresh-launch checks passed on each. Cloud APK/test-APK build and lint0 errors/11 warnings. Actual grant revocation/relink, original bytes, Room associations/reopen, preferences/URI grants through update, background-session removal,48dp targets, real seek/focus actions and200% portrait/landscape/player checks executed. [Complete results/raw evidence](test-evidence/phase-03-8/report.md). Compilation alone is not counted as tests. Earlier failed attempts remain labeled separately.

Owner update: `YouPlayerTube-0.0.10-phase03.8-v9-da5ebba8.apk`, application sourcefd1fffd (unchanged through final tested91a9b1d), SHA256 `da5ebba8f6700386aae6b543c9fe1af08e6901637ebf2e8604033e2855005fb8`; same public certificate as owner code8 independently verified. No key rotation, original-file deletion, owner uninstall/data clear, production signing, purchase, merge or Play submission.

UNVERIFIED: new Samsung03.8 update/retention, TalkBack/Voice Assistant speech/order, largest font/display zoom and provider-specific behavior. Prior Samsung confirmations remain prior-milestone evidence. Incoming calls/headphone/Bluetooth disconnection and unreported checks remain unverified. See [short Samsung checklist](phase-03-8-library-recovery.md). PLANNED: remaining approved release features, search/pagination, collections/history/export UI. BLOCKED/unknown: official-policy access, original artwork and Play Console gates from the saved release plan; these did not block independent implementation. No next milestone begun and no merge authorized.

## Samsung duplicate-import confirmation — 2026-12-10

Owner reports importing the same file displays Already in Library and retains one entry. This is user-reported Samsung evidence, separate from automated tests. Removal, relinking, TalkBack, calls and headphone-disconnection checks remain UNVERIFIED; no broader Phase03.8 sign-off is inferred.

## Phase 03.9 — playback queues — IMPLEMENTED and TESTED / ready for review

APPROVED 2026-12-10: the R2 ordered local queue workflow. [PR #11](https://github.com/rahadul231/YouPlayerTube/pull/11), branch codex/local-playback-queue, builds on unmerged PR10/prerequisites3–9. No merge authorized. Final application source `7492f2d9ed37ca7e514786db61cc2c39161595c2`, code10/name0.0.11-phase03.9, existing owner test signer.

IMPLEMENTED: Library selection in tap order, one native Media3 playlist, Previous/Next/completion advance, view/Play/reorder/remove queue entries, bounded source-failure skips and matching MediaSession/notification controls. Queue edits preserve Library rows/files/grants. Failed lookup retains the old queue; a late load after Home prepares paused. Notification writes are coalesced. Fullscreen, rotation, background and PiP retain the shared player/queue/position/intent. Offscreen video decoding releases while allowed audio continues; advisory track-capability snapshots cannot permanently fail a readable item. API 37 uses Media3's existing placeholder-surface path to avoid the observed detached-surface/released-codec failure. Android26–36 retains its original renderer configuration. No new dependencies/permissions, schema/backup-policy/signing changes or YouTube workarounds.

TESTED: final guarded Cloud build succeeded in1m53s;73 JVM tests executed,0 failures/errors/skips; lint0 errors/11 warnings; app/test APKs assembled. API 28 and36 each passed50 Android tests,4 v9→v10/replacement checkpoints and both actual process/fresh-launch restoration checks at sourcef060971 in [run48504879087](https://github.com/rahadul231/YouPlayerTube/actions/runs/48504879087). Those valid results are retained: the subsequent platform change is guarded to API 37+. API 37 at that older source executed50 cases with1 paused-PiP-reopen failure; later replacement/restoration checks were unrun. The focused API 37 run48575287275/source dc6caf5 passed50 tests, all 4 checkpoints and both restoration checks after the surface fix. Final source7492f2d only scopes the same builder into an opt-in helper and enables build-only verification; final Actions run48577986782 passed build/lint and73 executed JVM tests. The device job is intentionally not rerun in build-only mode. No test assertions weakened; valid unchanged-platform results were reused. [Complete results, failures and raw evidence](test-evidence/phase-03-9/report.md).

Delivered owner review APK: `YouPlayerTube-0.0.11-phase03.9-v10-75e77949.apk`, SHA256 `75e77949039198ec6ae935e78ab03f2526a57bcfe1dd4dfed571c4c49ed0f605`; same certificate as delivered code9. Install as update without uninstalling/clearing data. Private keys/passwords are never part of reports or delivery. New Samsung queue/update acceptance remains UNVERIFIED. Owner's duplicate-import confirmation is recorded above; removal/relinking, TalkBack, calls and headphone checks remain unverified.

All 58 requirement definitions, original ten-screen intent, four tabs, package, Room v1 and persistent preferences remain. Existing generated evidence and uncommitted work were snapshotted before final verification; old failed/unrun results are not replaced with passes. Launcher branding is left for a later milestone.

PLANNED: saved playlists/process-death queue reconstruction, repeat/shuffle, timer/history and remaining approved release scope. Stop/process loss/update can clear this session queue; Library/grants/preferences remain separately persistent. [Behavior and Samsung checklist](phase-03-9-playback-queue.md). No next milestone begun.

## Phase 03.10 initial v11 delivery — historical modern PiP blocked gate (superseded below)

APPROVED2026-12-10; delivery/report2026-12-11(Asia/Dhaka). Branch codex/multiple-file-import / PR12 remains unmerged, based on PR11. IMPLEMENTED OpenMultipleDocuments selection/one confirmation, separate single-document relink, independent durable grants/commits, duplicates, progress and named per-file results. Successful imports survive another file's failure; single/cancel works. Code11 > delivered 10, same test certificate/package/Room v1/backup/dependencies/provider boundaries and all58 definitions. Delivered application source 17671e0; original player/queue/service/PiP code is unchanged. Ineffective decoder trials were excluded, with evidence preserved.

TESTED: Cloud/Actions build and81 JVM tests(0 failures/errors/skips), lint0errors/12warnings. All 4 new batch Android tests pass on each API 28/36/37, using controlled external picker results with actual app callbacks, grants, media metadata, Room and UI. Android 9 passes all 54 cases plus4 upgrade/replacement checkpoints and2 restart outcomes. Modern suites each execute54 with1 paused-PiP-close/reopen failure in the latest shipping-source executed result; baseline upgrade checks passed, later replacement/restoration were UNRUN. Overall modern CI is FAILED, not passing. [Full report/source/checksum/failure history](test-evidence/phase-03-10/report.md).

BLOCKED: complete modern-player regression acceptance/merge readiness pending PiP close/reopen diagnosis. New Samsung batch/update checks, removal/relink, spoken TalkBack, calls and headphones remain UNVERIFIED; earlier Samsung duplicate-import confirmation stays separate. PLANNED: original release backlog and pending-batch resume/saved playlists as previously scoped. [Milestone/limits/phone checklist](phase-03-10-multiple-import.md). No merge, branding/key change, next feature or Play submission.

## PR12 follow-up — VERIFIED automated gates / Samsung import confirmed

PHYSICAL DEVICE: owner confirms multiple-file selection and import work correctly on Samsung SM-J415F / Android9 with delivered code11. This is separate from automation and supersedes the earlier batch-selection UNVERIFIED note only for that reported workflow. [Exact observation](test-evidence/phase-03-10-pip-verification/samsung-confirmation.md). New code12 regression checks, removal/relinking, spoken TalkBack, calls and headphone disconnection remain UNVERIFIED on the phone.

IMPLEMENTED/TESTED: release invisible paused decoder preparation without clearing the same player/playlist/index/position; prepare that player on return. Retire the PiP window callback owner and serialize video detachment before finishing, ignoring late callbacks/parameter writes. Background-enabled audio/queue/notification remain; rapid PiP closure is covered. No new decoder/renderer workaround, task duplication, schema, preference-key, dependency, permission, backup-policy, signing or package change. Code12/name0.0.13-phase03.10.1, same existing test certificate. All58 definitions/original written visual/provider boundaries remain.

VERIFIED: [CI69](https://github.com/rahadul231/YouPlayerTube/actions/runs/48660855477) / test source30f4b9c, app sourcec0def2f:81 JVM tests(0 failures/errors/skips), lint0errors/12warnings,56 actual Android tests on EACH API28/36/37(0 failures/errors/skips), four v11→v12/replacement checkpoints and two process/fresh-launch outcomes per API. Original PiP assertions remain and position assertions are stronger; two actual window/queue lifecycle cases are added. The final results visibility test waits for real200% landscape measurement and scrolls the actual heading, retaining visibility/48dp assertions and adding Close-visible/bounds proof. No test disabled or failed/unrun check counted passing.

DIAGNOSIS: app window/decoder-lifecycle integration defect exposed by modern teardown timing, not established emulator-only or a false PiP assertion. Same-emulator delivered-v11 control passesAPI28/failsAPI36/37; all current PiP/window cases pass with unchanged codec selection. Separate import-results failure was test scrolling/synchronization, corrected without production UI changes. Baseline failures and earlier failed/unrun trials remain recorded. [Final report/source/checksum](test-evidence/phase-03-10-pip-verification/report.md).

REVIEW: all required current gates pass; PR12 was marked READY FOR REVIEW after CI69 and remains unmerged. Owner review APK uses code12 >11 and the same certificate, preserving Library/grants/preferences. Session queues retain their existing Stop/process/update lifetime. No Play submission or key change.

NEXT: launcher branding proposal using the original project PDF, followed by owner approval BEFORE implementation. The named original `YouPlayerTube_Visual_References_for_Claude.pdf` has not been found in accessible repository/workspace/project search. Reference location requested; no artwork invented and no launcher resources changed. Branding awaits that source file.

## Preserved scope
Home, Downloads, Library, Settings; authorized YouTube search/embed/fallback; native local/authorized playback, PiP/background audio, authorized downloads/real qualities, library, playlists, favorites, history, timer and settings remain PLANNED unless explicitly evidenced in the current milestone above.
No YouTube extraction/downloads, ad interference, forced background play or DRM bypass. Account features, MP3 conversion and other platforms remain deferred.

## BLOCKED / pending evidence
- Original visual PDF, logo masters and playbook are absent from repository. Obtain originals before pixel/branding acceptance; written visual decisions remain baseline.
- Phase 03.1 manual Samsung navigation/scroll/rotation acceptance is complete. Additional physical-device restoration/accessibility checks remain PLANNED. Automated API 28/36/37.0 execution is available in Actions; named results above distinguish it from phone acceptance.
- YouTube credentials, identity/Media Integrity and quota checks await the approved online spike.
- targetSdk 37 is provisional; platform behaviour review is still required.

## Historical Phase 01/02 record (superseded status statements)
The following original record is retained as history. Statements about an empty repository, missing wrapper, unrun builds and unknown phone model are superseded by the reconciliation above.

# YouPlayerTube — Development State
Updated UTC: 2026-11-07 13:20 (local 2026-11-07 19:20 Asia/Dhaka)

## Current phase
Phase 01 — Requirements and feasibility (documentation only): **APPROVED and COMPLETE (2026-11-07)**.
Phase 02 — Windows environment and first build: **IN PROGRESS. Milestone 2a DONE (audit, workflow choice, documentation-level toolchain check). Milestone 2b PREPARED, UNTESTED: minimal project + workflow files written, not yet uploaded or run. Next: user uploads files to the repo, runs the workflow, pastes the result.**

## Approved decisions (2026-11-07)
| ID | Decision |
|---|---|
| Q1 | YouTube-focused Home, no address bar or chooser; Data API search + IFrame embed + Open-in-YouTube fallback (feasibility.md section 3, APPROVED) |
| Q3 | Personal sideload on Samsung; Google Play not required; GitHub source sharing possible |
| Q4 | Samsung phone + Windows PC; specs supplied (see Phase 02 log) |
| Q7 | Supplied logo is the branding reference; transparent/vector version prepared in Prompt 05 |
| Q8 | Wording separates native features from YouTube restrictions; name stays YouPlayerTube |
| Q9 | Keep Privacy & Security row in Settings |
| Q10 | Package `com.youplayertube.app`; Hilt only if justified and compatible with verified versions (Prompt 03) |
| Q13 (new) | **Primary build workflow: GitHub Actions cloud build, sideload APK to Galaxy J4+.** No Android Studio, no emulator, no local Gradle on the 4 GB laptop (user preference, 2026-11-07) |
Target: Android only, Kotlin, original ten-screen mockup, supplied orbital-play logo. Devices: Galaxy J4+ (API 28) plus newer Samsung/Xiaomi/Redmi/Realme/Vivo/Oppo/OnePlus/Pixel.

## Repository / commit status
Repository https://github.com/rahadul231/YouPlayerTube: **VERIFIED 2026-11-07 ~19:05 local by page fetch: public, empty ("This repository is empty"), no workflow file.** (Earlier statement that Actions preparation had started is not supported by the repo: it is empty.) Nothing committed. Commit hash: none. Default branch name unknown until first commit (workflow assumes `main`).

## Actual files created/modified
Phase 01: docs/requirements.md (YPT-001–058), docs/feasibility.md, docs/visual-qa.md, docs/provider-boundaries.md, docs/progress.md.
Phase 02 (prepared, UNTESTED, delivered as zip, not yet in any repo): settings.gradle.kts, build.gradle.kts, app/build.gradle.kts, gradle/libs.versions.toml, gradle.properties, app/src/main/AndroidManifest.xml, app/src/main/res/values/strings.xml, app/src/main/res/values/themes.xml, app/src/main/java/com/youplayertube/app/MainActivity.kt, .gitignore, .github/workflows/android.yml, docs/versions.md, docs/progress.md.
Not created yet: gradlew, gradlew.bat, gradle/wrapper/* (need Gradle to generate; planned after first successful run), launcher icon (Prompt 05), unit tests (Prompt 03). `:app:testDebugUnitTest` will report no test sources.
Static checks run in the Claude sandbox only: YAML parse, TOML parse, XML well-formedness (results in the Phase 02 log). No Gradle build was possible there.

## Completed tests / verification evidence
- Phase 01: mockup PDF viewed; official YouTube pages fetched 2026-11-07.
- Phase 02: laptop PowerShell audit (2 runs) and phone Storage/Memory screenshots inspected. Documentation-level toolchain verification below.
- Gradle builds, GitHub Actions runs, APK installs, app tests: **none run. UNTESTED.**

## Phase 02 log (2026-11-07)

### Laptop audit — VERIFIED from user's screenshots
| Item | Result |
|---|---|
| OS / CPU | Windows 10 Pro 64-bit build 19045; Intel Core i3-7130U (user-reported, not re-measured) |
| RAM | Total 4,011 MB, available 594 MB at test time (systeminfo) |
| Disks | HP SSD S700 120 GB (112 GB, SSD); TOSHIBA MQ01ABD100 (932 GB, HDD) |
| Free space | C: 45 GB, D: 91 GB, E: 387.4 GB, F: 117.5 GB |
| java / git / adb on PATH | Not found (Get-Command errors for all three) |
| JAVA_HOME / ANDROID_HOME | Empty |
| Android Studio | `C:\Program Files\Android\Android Studio` exists with bin, jbr, lib, license, modules, plugins, build.txt, product-info.json, uninstall.exe. Version not read. Earlier claim "no installer entry, may be leftover" is superseded: uninstall.exe present suggests a normal install; registry search likely missed it (per-user entry or different key). Not used for this project |
| Bundled JBR | `openjdk 25.0.4 2026-07-21` runs. Not used: build JDK is 17 in CI |
| Android SDK | `%LOCALAPPDATA%\Android\Sdk`, 4.16 GB: .temp, build-tools, emulator, licenses, platform-tools, platforms, sources, system-images, .knownPackages. Versions inside not listed. Not used for CI; platform-tools may provide adb.exe (UNVERIFIED) |
| Below Android Studio official minimum (8 GB RAM; U-series CPU discouraged) | Yes, so Android Studio is not recommended |

### Phone — user screenshots
Galaxy J4+ (model number NOT yet provided), Android 9 / API 28 (user-reported). Storage 32 GB total, 13.2 GB available. RAM 2 GB total, 745 MB available.

### Toolchain compatibility (documentation level; official pages fetched 2026-11-07)
| Item | Chosen | Evidence | Status |
|---|---|---|---|
| AGP | 9.5.0 | developer.android.com AGP 9.5.0 notes, titled October 2026, rc01/rc02 then 9.5.0 entry, last updated 2026-10-28. AGP 9.6 is a preview page | 9.5.0 documented as released. **9.5.1 UNVERIFIED** (playbook claim; no source found) |
| Gradle | 9.6.0 | AGP 9.5.0 notes: minimum and default 9.6.0. 9.6.1 exists (secondary sources) | Verified minimum; 9.6.1 not chosen |
| JDK in CI | Temurin 17 | AGP 9.5.0 notes: JDK minimum and default 17. Gradle runs on JVM 17–25 (Gradle compatibility page snippet) | Verified |
| SDK Build Tools | 36.0.0 (AGP default) | AGP 9.5.0 notes | Verified |
| compileSdk | 37 | AGP 9.5 max API 37; Compose 1.12.0+ requires compileSdk 37 and AGP 9 | Verified |
| targetSdk | 37 provisional | Playbook only; Android 17 behaviour changes not reviewed | UNVERIFIED; revisit before Prompt 08/09 |
| minSdk | 26 | Design decision; covers J4+ (API 28) | Decision |
| Kotlin plugin strategy | AGP built-in Kotlin; do NOT apply org.jetbrains.kotlin.android | AGP "Migrate to built-in Kotlin" page | Verified |
| Kotlin | 2.4.10 | Compose compiler setup page (last updated 2026-10-28) | Documented. AGP 9.5's own bundled KGP version not found; AGP 9.0 bundled 2.2.10. To use 2.4.10 add KGP to the top-level buildscript classpath (AGP guidance). Compatibility proven only by a real build |
| Compose compiler plugin | `org.jetbrains.kotlin.plugin.compose` 2.4.10 (same as Kotlin) | Same page | Verified as documented |
| Compose BOM | 2026.09.00 | Same page ("latest") | Verified |
| activity-compose / lifecycle-viewmodel-compose | 1.13.0 / 2.11.0 | Same page | Verified as documented |
| GitHub runner | `ubuntu-24.04` (pinned) | GitHub changelog 2026-09-17: ubuntu-latest migrating 24.04 to 26.04 gradually Oct 19–Nov 19, 2026. Runner default Java differs on 26.04 (secondary source) | Verified (changelog snippet). Do NOT use ubuntu-latest |
| Actions | checkout@v7, setup-java@v6, setup-gradle@v6, upload-artifact@v7 | Secondary sources only (repo mirrors, dependabot PRs, release listings). upload-artifact v7 supports uploading a single file unzipped (`archive: false`) per release notes | UNVERIFIED until the first run resolves them |
| Android SDK on runner (platform 37, licenses) | Unknown | Not checked | UNVERIFIED; workflow will print SDK state and install platform via sdkmanager if needed |
Playbook values superseded: Android Studio "Rabbit 2" (irrelevant), AGP 9.5.1 (unverified), Gradle wrapper (replaced by setup-gradle for first build).

### Workflow decision
GitHub Actions (Option A) is primary. "Working" status requires: successful run, downloaded APK, installed and launched on the J4+. Hand-written Gradle config replaces an Android Studio template (playbook warns this is riskier); mitigated by pinning only documented versions and treating the first run as the test.

### Milestone 2b — prepared 2026-11-07 (UNTESTED)
- Prompt 02 text received from user; identical to the playbook's Part G Prompt 02. Adapted: no Android Studio/emulator/gradlew.bat for the first build; Gradle 9.6.0 via setup-gradle; wrapper deferred; Git baseline deferred (web upload).
- Workflow `.github/workflows/android.yml`: runner ubuntu-24.04, JDK 17, Gradle 9.6.0, `:app:assembleDebug`, `:app:testDebugUnitTest`, APK inspection (aapt2 badging), unzipped APK artifact, build-reports on failure. Diagnostic SDK printout and best-effort sdkmanager step included.
- The app shows Android version, API level and manufacturer/model, so the first launch also reveals the exact J4+ model number.
- Success criteria: green run + downloaded APK + installs and launches on the J4+. None met yet.

### Open items
- User: upload files to the repo, run workflow (Actions tab), paste run result (green or the first error).
- Samsung exact model number (the app will display it after install).
- Gradle wrapper (gradlew, gradle-wrapper.jar) cannot be generated without Gradle; generate in Actions after first success.
- Verify action tags (checkout@v7, setup-java@v6, setup-gradle@v6, upload-artifact@v7) by the run itself.
- API quota/Media Integrity/PiP open questions Q5, Q6, Q11 remain for Prompts 06 and 08.

## Known provider restrictions
No YouTube download/caching, audio separation, ad interference, player modification, background play; see provider-boundaries.md.

## Currently working (tested)
Nothing.

## Next milestone
Phase 02 milestone 2c: first Actions run result (green or first error), then APK download, install and launch on the J4+. Prompt 03 is NOT started. Secrets/credentials shared? NO

## Phase 03.10.2 — fullscreen displayed-video orientation / review ready

IMPLEMENTED / AUTOMATED TESTED (2026-12-11): explicit fullscreen selects landscape/portrait from Media3's rotation-adjusted output and pixel aspect ratio; square retains the current orientation. Exact prior Activity policy restores on exit button, Back, Close, PiP and teardown/recreation. Mixed fullscreen queue changes re-evaluate output geometry. No application writes to global auto-rotate. FIT rendering, hidden controls, canonical player/queue/service, schema/preferences/backup, package, dependencies, signing setup, all58 requirements and written ten-screen/provider decisions are preserved. Version code13/name0.0.14-phase03.10.2 upgrades delivered12 with the same owner test certificate.

VERIFIED: [CI73](https://github.com/rahadul231/YouPlayerTube/actions/runs/48812628795), application sourcea9da95d / final test source567fcb0, all four jobs pass.88 JVM tests, lint0errors/12warnings,61 actual Android cases on EACH API28/36/37 (0failures/errors/skips), four v12→v13/replacement checkpoints and two real restart outcomes perAPI. Five new methods each run auto-rotate OFF and ON with wide/portrait/square, real90°/270° metadata, exact-policy exit/recreation, native PiP/denied-entry and mixed queue assertions. [Full results, history, artifact identity and phone checklist](test-evidence/phase-03-10-2-orientation/report.md).

EARLIER FAILED/UNRUN: CI71 plugin resolution failed before JVM execution; Android61 cases each had4 fixture-setup failures on28/36 and5 on37 (additional PiP surface-detach timeout). Later replacement/restart checks were unrun there. Fixture setup was corrected to attach actual UI surfaces and isolate sessions; assertions retained, application unchanged. The isolated normal-PiP timeout did not recur in final full execution; its exact root cause remains unestablished. Failed transcripts/counts remain distinct. CI70/72 cancelled/superseded, not passes.

PHYSICAL DEVICE: owner now confirms fullscreen orientation works correctly for portrait and landscape videos on Samsung SM-J415F / Android9 (2026-12-11). This is user-reported evidence, separate from automation; installed version/hash was not independently supplied. Square videos, explicit OFF/ON coverage, metadata clips and all restore/queue/PiP transitions remain unverified on the phone. [Exact confirmation and limits](test-evidence/phase-03-10-2-orientation/samsung-confirmation.md). Prior confirmations remain separate; calls/headphones, removal/relink and spoken TalkBack remain unverified. Owner authorizes moving to launcher-branding proposal, with approval BEFORE assets are implemented. Original PDF is still unavailable; no approved replacement is assumed. PR13 stays unmerged, stacked on PR12; no key rotation, purchase or Play submission.

## Launcher branding — reference review and proposal stage (2026-12-11)

Owner authorizes proceeding after Samsung portrait/landscape fullscreen confirmation, but explicitly requires icon approval BEFORE implementation. IMPLEMENTED: documentation-only [branding plan](branding/launcher-plan.md). BLOCKED: original YouPlayerTube_Visual_References_for_Claude.pdf/logo master is absent from accessible project files/history and connected Pages search; saved written logo notes are not a substitute for the artwork. Request the original PDF or complete high-resolution second/logo page; SVG/transparent PNG master is optional if available.

PROPOSED, NOT APPROVED: charcoal background, white angular Y monogram and open red orbit; no actual graphic created or attributed to the unseen PDF. Review the source, prepare a concrete masked/monochrome visual preview and obtain owner approval first. All58 requirements, including supplied-logo restriction YPT037, remain unchanged pending an explicit branding decision. PLANNED after approval: adaptive/legacy/themed resources, higher version normally14, same-key in-place APK, render/lint/build/emulator checks and Samsung launcher acceptance. Application/resources/manifest/signing/storage/playback remain unchanged; no new APK or application-test run is justified at this documentation stage. No PR merge or Play submission.

## Launcher icon previews — original images received (2026-12-11)

REFERENCE REVIEW COMPLETE for proposal scope: owner supplied the ten-screen composite and original logo image in conversation; the image inputs supersede the missing-reference blocker for this work. The original PDF/vector master remains absent locally but is not required again for this proposal. First composite is design reference only; its feature claims/counts do not authorize provider-boundary or implementation-status changes.

PROPOSED / UNAPPROVED: [saved comparison board](branding/previews/launcher-options-v1.png) shows A(original symbol without wordmark) and B(white angular Y/open red orbit), each under illustrative circle/squircle/rounded-square/themed treatments and small-size views. These are generated visual concepts, not implemented Android masks/resources or measured48px/32px outputs. Recommend B for greater distinction from YouTube's red rounded-rectangle/white-triangle symbol. No trademark/Play approval is claimed; current official-policy retrieval remains BLOCKED by outbound CONNECT403, with attempts recorded.

BLOCKED: owner must approve a concrete preview or request changes before icon implementation. [Plan, provenance, limitations and verification](branding/launcher-plan.md). Package, existing test signer, version13, Library/preferences, backup and playback remain unchanged. No launcher assets under app/, no APK/build/test rerun, no merge or Play submission. All58 requirements and current feature/provider boundaries preserved. Draft PR14 remains unmerged.

## Launcher branding — original symbol selected (2026-12-12, Asia/Dhaka)

OWNER DECISION: retain the supplied original symbol unchanged and without its wordmark; optionB rejected. OptionA was an approximate presentation of that symbol, not a mandatory redesign or an approved replacement source. [Exact decision, scope and next step](branding/launcher-plan.md). The alternative was a recommendation; no verified policy requirement currently establishes that this project must adopt it. Do not request the same A/B choice again.

APPROVED: original-symbol launcher implementation under the prior authorized milestone, preserving original geometry/colours/proportions; adaptive padding/masks and density sizes do not authorize a redraw. BLOCKED: original image is visible in conversation but its exact source bytes are not accessible locally or through a supplied downloadable file ID. Only the generated comparison PNG is materialized; it must not substitute for original artwork. Request one downloadable ZIP containing the original logo image (or an existing symbol master), preserve/hash that source, then proceed with deterministic assets and verification. No private-key or application-code upload is requested.

No application/resource/manifest/version, signing, package, Room/preference, backup or playback changes. Existing evidence is preserved; no new tests/builds were run for this documentation-only decision record. PR14 remains draft/unmerged pending exact artwork; higher-version same-key APK and real launcher checks remain planned. Other58 requirements/provider boundaries and original unfinished-feature statuses remain unchanged.

## Phase03.11 — original-symbol launcher assets (2026-12-12)

SOURCE BLOCKER RESOLVED: owner uploaded the original ZIP; one1600×900JPEG verified/preserved with sourceSHA256a03efffb273246aa1a4e02e5f9a989257067e9262a85a79505bfe746a94a8477. Original-symbol decision applies; optionB and generated approximation remain unused. IMPLEMENTED / verification pending: lossless symbol crop without wordmark, uniform Android density sizing, white original backdrop, v26 adaptive/round icons, legacy5density normal/round PNGs, v33 original-derived monochrome representation for optional system tint, manifest resource wiring. Version14/name0.0.15-phase03.11; existing owner signer, package, Room/preferences/backup and playback code unchanged. All58 requirement definitions/provider boundaries remain intact.

PLANNED checks: Cloud wrapper build/88JVM/lint/testAPKcompile, actual Android64cases(61existing+3launcher) perAPI28/36/37, v13→v14/non-destructive replacement and restart checks, native platform mask/actual densityPNG decode/alternate Canvas masks/themed33+ and old-Android fallback. Compilation is not execution. One initial nullable-Drawable test compile failure is retained; corrected before device execution. Samsung launcher recognition and all new icon-specific phone checks remain UNVERIFIED. No merge/key rotation/Play submission. [Source/pipeline/limits](branding/launcher-plan.md).

### Phase03.11 verification checkpoint — CI74

CI74 build passes88JVM and deterministic resource-generation checks. API37 executes64cases(0failures/errors/skips), all new launcher checks,4upgrade/replacement+2restart outcomes; these valid unchanged-application results are retained. API28 executes64with3launcher-test failures because PackageManager legitimately selects roundIcon while the test required the primaryID. Fix the test to accept either declared resource; keep all native drawing/cutout/density/mask assertions. API36 executes64with1existing window-lifecycle failure: c2.goldfish.h264.decoder reportsCodecException0xe and video is skipped; this is not just a500ms position sampling delay. All three native launcher cases pass on36. Later replacement/restart gates on28/36 are UNRUN after suite failure. Failed transcripts/XML and causal logcat are retained.

Test-only correction and additional window diagnostics compile; production application/launcher resource bytes are unchanged. Rerun only affected28/36 platforms, reusing37. Add three diagnosticv13 same-emulator controls and three requiredv14 repetitions of the original unweakened window-lifecycle case on36 to investigate the decoder event. No production workaround or assertion relaxation is inferred. PR14 stays draft until required checks complete; no APK delivery/merge yet.

### Phase03.11 — automated verification complete / owner review delivery

VERIFIED2026-12-12: original-source launcher assets preserve the405000decodedRGB source-region pixels, use uniform density sizing, and keep the original red/white symbol without the wordmark. No generated approximation used. Code14/name0.0.15-phase03.11, owner certificate matches delivered13; APK SHA256b368b4d415a624f599c011bc99a0ffdcae749eab78a0f94a1710d4bef1ce04a9. App source047e2b9; test-only correction9b31488 leaves production APK/resources identical.

AUTOMATED: [CI75](https://github.com/rahadul231/YouPlayerTube/actions/runs/48851314691) passes88JVM/build/regeneration and64Android cases on28/36; valid64caseAPI37 passing job from [CI74](https://github.com/rahadul231/YouPlayerTube/actions/runs/48848024073) is reused. Each platform has4v13→v14/replacement checkpoints+2restart outcomes. Three additional36 v14 window repetitions and three separatev13controls all pass. Native launcher/density/mask/themed36/37 and actual28normal-fallback assertions pass; native PNGs downloaded/inspected. Lint0errors/19warnings, all retained. [Full source/result mapping, earlier failures, artifact and phone checklist](test-evidence/phase-03-11-launcher/report.md).

HISTORY: CI74overallFAILED with28round-icon test expectation(3/64) and36c2.goldfish decoder event(1/64); later gates thereUNRUN. Round selection expectation corrected without weakening image tests. Original window assertions/sleep retained, more diagnostics added. Decoder event not reproduced in targeted full suite or repeated current/baseline cases; precise cause remains unestablished, no production playback fix claimed. No failed/unrun check counted passing.

PHYSICAL: version14 icon/launcher-cache recognition and post-update smoke checks remainUNVERIFIED on Samsung. Prior portrait/landscape fullscreen and other narrower Samsung confirmations remain separate; calls/headphones/removal/relink/spokenTalkBack stillunverified. PLANNED: owner in-place install/checklist/review. PR14 ready for review after final evidence push, remainsunmerged/stacked. No Kotlin/player/storage/preference/backup/package/signing/dependency change, no Play submission or production-key decision. All58 definitions/provider boundaries preserved; public brand/policy/rights review remains separate despite personal test icon completion.

## Developer maintainability and handover — 2026-12-12

Owner requested maintainability requirements, useful rationale comments and a clone-to-development handover. IMPLEMENTED: YPT-059–YPT-066 appended (66 total, original58 requirement rows and original ten-screen/provider scope unchanged). README now identifies current code14 and the unmerged review stack instead of an obsolete code12/missing-logo baseline. Current architecture replaces contradictory historical player-ownership instructions. Added setup/build, testing/device/format scope, schema/preferences migration and release/update guides; signing now leads with the current test identity and private-backup procedure. Historical evidence remains intact.

IMPLEMENTED: comments explain shared import/recovery grant ownership, transactional source identity/reordering, preference error propagation, stale playback callbacks, stable notification queue IDs, fullscreen orientation restoration and API37 workaround revalidation. Executable Kotlin tokens, Gradle/manifests/resources/schema/preferences/backup/signing/package/version remain unchanged. [Handover guide](developer-handover.md), [verification report](test-evidence/developer-handover/report.md).

TESTED: original58 requirement rows byte-for-byte identical; eight unique new IDs; all checked relative handover links resolve; eight changed Kotlin files have identical executable token streams versus `4939411`; protected build/manifest/catalog/wrapper/schema files unchanged. Fresh remote clone at `696fc4fd3f7f43f7daa55ae18f15c6c691e13cb4` built unsigned release on provisioned Cloud JDK17/SDK37 with83tasks executed,88JVM executed/0failures/errors/skips, lint0errors/19warnings. [Actions76](https://github.com/rahadul231/YouPlayerTube/actions/runs/48876645552) build-only passed debug/test-APK compilation,88JVM/0failures/errors/skips, lint0errors/26warnings (seven extra version advisories), artwork regeneration; CI signer differs, test-only artifact not delivered. [Raw evidence/report](test-evidence/developer-handover/report.md). Android runtime intentionally UNRUN this docs/comment revision; no new physical result. Previous unchanged functional evidence is reused explicitly, not relabelled as a new run. PR15 ready for review, remains unmerged/stacked on PR14. BLOCKED/UNVERIFIED: owner-held encrypted key backup/restore, production signing/policy/Play setup, clean OS/Windows/independent developer walkthrough and outstanding phone checks. No new APK/version bump for docs/comments; PR remains unmerged.


## Samsung launcher result and integration review — 2026-12-13

PHYSICAL / USER-REPORTED: in response to the specific launcher-icon/retained-Library/preferences question, owner replied “Everything was perfect 100%”. [Exact record](test-evidence/phase-03-11-launcher/samsung-confirmation.md). Mark these asked checks confirmed; no independent phone hash/version/log was supplied. Do not extend this to calls/headphone disconnection, removal/relink, spoken TalkBack, every playback regression or Android13+ theming. Previous12December launcher-pending statements are historical and superseded only within that stated scope. Public branding/production acceptance remains separate.

TESTED INSPECTION: all13 open PRs3–15 reviewed for metadata, ancestry, runs and review threads. Each head is an ancestor of the next; PR15 contains every3–14 head with zero older unique commits omitted. Main remains37999db. Read-only merge-tree simulation of main+85327ac equals the exact candidate tree, no conflict/actual merge. Repository permits merge commits and does not auto-delete branches; main has no enforced checks, so the proposed manual gates still apply. No submitted reviews/threads/comments or non-PR issues in the queried inventory; not a bug-free claim. [Plan](integration-plan-2026-12-13.md), [evidence](test-evidence/integration-review-2026-12-13/report.md).

TESTED / CURRENT MERGE GATE BLOCKED: [Actions77](https://github.com/rahadul231/YouPlayerTube/actions/runs/49010718421) at exact85327ac passed build,88JVM/0failures/errors/skips, lint0errors/26warnings and64Android cases each onAPI36/37 with0failures/errors/skips,4separate upgrade/replacement checkpoints+2restart outcomes each. Only failed API28 was requested for retry; baseline Compose2.4.10 resolution failed again before emulator/test execution. Both overall attempts remainFAILED; API28 runtime/retention/restart UNRUN, not failed/passed test cases. Raw XML/logs/digests/job/attempt mapping retained in the [report](test-evidence/integration-review-2026-12-13/report.md). Successful jobs reused, not double-counted. Old red PR6/7/9 logs show the same pre-test dependency-resolution failure; precise repository/cache/network cause remains unknown. Stop blind retries; diagnose/verify a reviewed CI repair before merging. Known API36 intermittent Goldfish codec risk remains unestablished in cause despite new full-suite pass, not silently declared fixed.

PLANNED FOR APPROVAL: one cumulative history-preserving merge of PR15 (includes3–14) after valid gates and explicit owner approval; no squash/rebase/cherry-pick or automatic merge/branch deletion. Verify incorporated PR states and resulting main workflow after any approved merge. Next recommended but NOT IMPLEMENTED milestone: remaining R1 Library search/complete browsing (YPT019), removing first100-only UI limitation with bounded paging and stable selection/sort. Later native collections/conveniences, authorized downloads and provider-safe YouTube scope remain intended app requirements. Production signing/backups/privacy/licences/current official rules/Console testing are separate release gates. Existing package/code14/key/Room1/preferences/backup/media remain untouched; no APK or Play action.


## API28 dependency-resolution follow-up — 2026-12-13

TESTED: [CI78](https://github.com/rahadul231/YouPlayerTube/actions/runs/49027560488) at2b798d7e03d30fa2414288b0f72641b18f65e620 passes build/88JVM with0failures/errors/skips, lint0errors/26warnings and64Android9/API28 cases with0failures/errors/skips,4separate upgrade/replacement checkpoints and2real restart outcomes. Baseline/current APKs built; all required checks retained. API36/37's valid CI77 results are reused for identical app/test/config inputs, not relabelled as new executions. [Complete source/evidence/limitations](test-evidence/api28-dependency-resolution/report.md).

DIAGNOSIS LIMIT: empty-cache CI trace downloads the exact2.4.10 marker/implementation from existing Maven Central and resolves it. No missing repository/version or Android9 incompatibility was found. Old77 aggregate errors lacked HTTP/transport details, so exact historical service/network/cache cause remainsunconfirmed; recovery is verified, not a proven permanent external-cause fix. Added baseline --info/--stacktrace retention and failure-only public POM probes, with pipefail preserving nonzero failure; no blind retry, pin/repository/security downgrade or test weakening. CI78 failure-probe step SKIPPED on success, Cloud positive probe tested separately.

IMPLEMENTED CI-only: PR16, codex/api28-dependency-resolution, based on PR15/e20116a. App/package/code14/Room1/preferences/backup/source artwork/signing/runtime/test assertions unchanged; original58 plus8maintainability definitions intact. No owner APK, key/private-data operation or Play action. Older CI77 blocked-gate statements are historical, superseded by the passing78 affected gate only.

PLANNED FOR OWNER APPROVAL: one merge commit of cumulative PR16 (includes3–15) after final source/report review; no automatic merge. It replaces PR15 as the top integration candidate. No merge/close/branch deletion performed. Original unresolved Goldfish risk and unreported Samsung calls/headphone/removal/relink/spokenTalkBack checks remain unverified; no new functional milestone started.


## Owner-approved cumulative merge — 2026-12-13

APPROVED and MERGED: owner explicitly approved PR16 via Create a merge commit after confirming head8714f93, applicability of reported checks and no unreviewed changes. Preflight confirmed these plus old main37999db, unchanged older heads, clean workspace, live CI78 success, source-equivalent CI77 modern results and protected-input/evidence integrity. GitHub merge call guarded the full expected head and used methodmerge. Result4818aefeb049b38924abb76d9e69276048d6cee8 has parents37999db and8714f93, tree identical to the approved head. PR3–16 automatically markedMERGED; all premerge branches remain. [Receipts and main CI79](test-evidence/pr16-main-merge/report.md).

TESTED on integrated main: [CI79](https://github.com/rahadul231/YouPlayerTube/actions/runs/49064237351) push at4818aef SUCCESS, all four jobs.88JVM and64Android cases EACH on28/36/37,0failures/errors/skips;4separate signed upgrade/replacement checkpoints and2real process/task outcomes perAPI. Lint0errors/26warnings retained. Raw XML/transcripts/artifact digests/source/job mappings verified in the [postmerge report](test-evidence/pr16-main-merge/report.md). These are actual new main executions, not reused77/78 results. No retries/new app or workflow changes for79. No current main CI failure; historical dependency/window causes and unreported physical checks remain unconfirmed, not silently closed. This progress/clone-instruction follow-up is documentation-only on a separate branch and will remain unmerged without approval. App/package/version14/Room/preferences/backup/signing/features and all66requirement definitions preserved. No private key, owner app-data, uninstall/clear, branch deletion or Play action.


## Android17 PiP surface/resource investigation — authorized

BASELINE: currentmain9ff8406/code15. PR19/85ccd766 stays separate and unmerged. RetainedCI82 logs show abandoned SurfaceView queue/AVC failure during PiP entry before finish, not a mere test timeout; passing retry alone is not a fix. IMPLEMENTED diagnostic-only: two real view/surface ownership tests and an isolated manual focused Actions route; fixed8case schedule preserves all failures and existing assertions. PLANNED: baseline reproduction, causal app/test/emulator classification, necessary lifecycle correction, focused then full regressions, and same-key higher-version owner APK if app changes. No production-code or requirement-definition change at this checkpoint. [Live investigation report](test-evidence/api37-pip-surface/report.md). No merge/data/key/Play action.


### PiP baseline and proposed application correction

TESTED BASELINE: Actions83 at e9d51279 (production byte-identical to main9ff8406) executes8 focused cases/repetitions:2new ownership failures,6original close/reopen executions PASS;0errors/skips. Actual PiP and fullscreen paths replace the live PlayerView/SurfaceView, and video is measured0height during PiP resize. Native CI82 codec error was NOT reproduced by these6old-case repetitions; do not conflate ownership reproduction with an always-reproducible codec failure.

IMPLEMENTED / NOT YET TESTED: one fixed video composition location and compact-window overlays prevent app-driven view disposal/zero-height measurement across live modes. Actual window close still disposes normally; engine/queue/position/audio policy unchanged. Version16/name0.0.17-phase03.13, unchanged owner certificate expectation/package/schema/preferences/backup/dependencies. Focused PR gate must pass before all existing required build/platform/update/restart jobs execute. PR19 remains separate. Cloud went offline after baseline; GitHub edits/Actions continue, owner-key APK build awaits same environment access. No key replacement, merge, data reset or Play action. [Evidence/uncertainty](test-evidence/api37-pip-surface/report.md).

### Android17 PiP investigation — focused verification checkpoint

TESTED: unchanged-production baseline CI83 at e9d51279 executes8cases:2new view/surface ownership failures,6original close/reopen passes,0errors/skips. Actual PlayerView replacement and zero-height/destroyed surface are recorded inside one Activity. The exact native AVC failure from82 does not repeat here; that distinction remains explicit. Original failed82 logs/outcomes and unrun gates are preserved.

IMPLEMENTED: LocalPlayer single video call site and short-window overlay prevent live composition branch disposal; code16/name0.0.17-phase03.13, existing owner signer/package/storage/schema/preferences/backup/provider boundaries retained. TESTED: CI84 focused8/8,0failures/errors/skips; same attached PlayerView/SurfaceView across PiP/native expansion/fullscreen and original background-off/on close/reopen repetitions. Build94JVM, lint0errors/26warnings pass. Cloud owner APK assembled and certificate/package/code verified; delivery pending complete platform regressions. API28/36/37 full/update/restart gates still RUNNING, not counted passing. [Diagnosis/source mapping/evidence](test-evidence/api37-pip-surface/report.md). Docs-only PR19 remains separate; PR20 draft/unmerged. New Samsung results UNVERIFIED; no Play/key/data/branch operation.

### Android17 PiP investigation — complete first regressions / stronger capture check

TESTED: CI84 at9b382326 completes SUCCESS: focused8/8,94 JVM,71 Android cases each onAPI28/36/37,0 failures/errors/skips, lint0 errors/26 warnings, artwork regeneration,4 separate v15→v16/replacement checkpoints and2 actual restart outcomes per platform. All original failure/baseline/current XML and source/artifact receipts remain preserved. This is not a passing retry of unchanged failed checks.

TESTED focused: screenshot review found paused-portrait test capture preceded Compose chrome recomposition; OS mode and fitted native-frame assertions alone did not verify hidden app UI. Test-only9e77cbc adds no-Close/no-Home assertions before capture and a ninth focused execution; no existing assertion or wait is removed/weakened/increased. CI85 focused9/9 passes; native paused capture now shows only blue portrait video with production bytes identical to84. This confirms a test-capture synchronization gap distinct from the app composition/surface flaw. Broad85 tests of the stronger assertion are RUNNING. Owner APK/source/key/code remain unchanged. [Full evidence](test-evidence/api37-pip-surface/report.md). New Samsung v16 checks remain UNVERIFIED; no PR merge or Play publication.

### Phase03.13 — investigation complete / review update prepared

IMPLEMENTED: scoped LocalPlayer stable video composition and short-window overlay; app source9b382326, code16/name0.0.17-phase03.13. TESTED: [CI85](https://github.com/rahadul231/YouPlayerTube/actions/runs/49803811086) at test-only9e77cbc completes SUCCESS after focused9/9,94 JVM,71 Android cases on EACH API28/36/37,0 failures/errors/skips, lint0 errors/26 warnings, deterministic artwork regeneration,4 separate v15→v16/replacement checkpoints+2 actual restart outcomes per platform. CI84 full successes and original82/83 failures remain preserved, not relabelled or double-counted as unique cases. Strengthened paused capture shows video without app chrome; before/after screenshots and all required case XML/transcripts/source/artifact/step receipts are saved. Existing close/reopen assertions are unchanged. [Full diagnosis/results/remaining uncertainty](test-evidence/api37-pip-surface/report.md).

TESTED OWNER UPDATE: Cloud wrapper assembly with pre-existing-key guard; actual certificate matches retained owner APK and expected identity, package unchanged, version16>15. All392 uncompressed APK payload entries match tested CI84 (including301 DEX/manifest/resources); owner signing differs correctly from CI's isolated key. APK SHA2566680d050fdf94cd894ad14c2f8377b90649bedab35b5e4723fe44ade6462ce7b. [Exact filename/test download/phone checklist](test-evidence/api37-pip-surface/report.md). No key/private credentials uploaded. Roomv1/schema, prefs, backup, permissions, dependencies, original artwork/66requirements and provider boundaries unchanged.

PHYSICAL v16: UNVERIFIED until owner reports. Earlier Samsung acceptance and encrypted key backup/restore confirmation remain separate; unreported calls/headphones/recovery/spoken TalkBack remain unverified. The exact historical native AVC fault did not repeat in baseline close/reopen repetitions; platform/Media3 contribution remains uncertain despite a deterministically demonstrated/corrected app ownership flaw and a separately proven capture synchronization gap. No universal codec fix claimed.

REVIEW: PR20 ready/unmerged after required checks. Final docs/evidence-only commit reuses CI85 for identical executable/test/config inputs; no redundant execution claimed. PR19 remains separate/unmodified at85ccd766, main remains9ff8406b. Existing caches/work/branches and signing setup are preserved. No merge, unrelated feature or Google Play publication.

### Phase03.13 delivery network correction — authoritative final delivery status

APK/code/required tests remain VERIFIED; no application change or rerun is needed. GitHub release upload is BLOCKED: actual Envoy CONNECT403 at uploads.github.com, an absent host in the enforced restricted Cloud policy. The Cloud change request is rejected: “The published configuration does not allow this network access.” Failed release creation left no release/tag/assets. Earlier proposed GitHub download references do not establish an available release. The exact verified owner-signed version16 APK and checksum are provided through the Codex chat file link instead; all source/reports are pushed in PR20. [Network evidence and one owner action](test-evidence/api37-pip-surface/delivery-network-status.json). If GitHub asset hosting is required, owner/source editor must first permit that one upload host, then its observed state/actual upload must be checked; no policy bypass, key sharing or wrong-signer APK substitute. PR20 ready for code review/unmerged; PR19 separate; main unchanged. No tests failed because of this delivery restriction, and no Samsung v16 acceptance is inferred.

## Samsung v16 acceptance / saved-playlist milestone started

PHYSICAL / OWNER-REPORTED: v16 playing/paused PiP, expansion, retained position, PiP closing with background off/on, fullscreen, rotation, queues, Library and preferences all passed. [Exact scope](test-evidence/phase-03-14-playlists/samsung-v16-acceptance.md). This supersedes only the pending v16 checks above; it does not establish calls/headphones/spoken TalkBack/recovery or future v17 playlist acceptance. Earlier encrypted signing-key backup/restore remains separately user-reported; no secrets included.

BASELINE: new branch codex/saved-playlists starts at PR20 head dec055c6 (contains verified9b382326 app and9e77cbc tests). Main9ff8406 and documentation-only PR19/85ccd766 are not merged or modified. IMPLEMENTED, verification pending: Roomv1-backed playlist create/rename/delete, per-file/selected local additions, deduplication, transactional ordering/removal, reactive editor and same-engine queue launch; explicit100-item cap matching existing queue, without silent truncation. Removing a Library row follows existing FK cascade; missing files remain referenced with access/Locate guidance. Playlist edits never mutate the playing queue or media files. Schema/keys/backup/dependencies/package/signer unchanged; version17/name0.0.18-phase03.14. Tests being added/compiled are not yet claimed executed. [Scope/acceptance plan](phase-03-14-saved-playlists.md).

## Phase03.14 — saved playlists completed for review

IMPLEMENTED: Roomv1-backed local saved-playlist create/rename/delete, per-file/ordered-selection additions/deduplication, move/remove, persistent names/membership/order, reactive missing/access/error feedback, actual version metadata in About and explicit Play through the canonical queue. Metadata edits preserve Library/original files/current queue; Library removals use existing explained FK cascade.100-item limit matches existing queue, with atomic rejection and no silent truncation. Active queue process-death restoration remains PLANNED separately; other R2/YouTube/Downloads/settings scope is not silently completed. All66 requirement definitions/original58, original artwork/provider boundaries/package/signing/schema/preferences/backup/dependencies remain.

TESTED: CI88 at55b28408643f79a1aeea3ea01c0cdf20bdf145af completes SUCCESS: focused10/10,103JVM and81real Android cases on EACH API28/36/37,0failures/errors/skips; lint0errors/25warnings; deterministic artwork regeneration;5separate v16→v17/replacement/post-restart retained-data checkpoints+2actual restart-navigation outcomes per platform. No SQL migration needed/executed (v1 unchanged). Existing playback/import/search/queues/fullscreen/PiP/background tests remain enabled. CI86's2UI-test failures and unrun broad gates are preserved; corrected discovery, initial87complete successes and final88relink-message assertion/results are separately mapped, not relabelled/double-counted. [Full actual report/raw evidence/source mapping](test-evidence/phase-03-14-playlists/report.md).

TESTED OWNER APK: code17/name0.0.18-phase03.14, source55b28408, same owner certificate/public certificate SHA-256 1d752f81…; package unchanged. Exact filename YouPlayerTube-0.0.18-phase03.14-v17-55b28408.apk; SHA256a838d12aa12a36623c17e58399013a44059b61db41c3266331fc056f884c1466. All392uncompressed payload entries match tested CI88; CI's separate debug signature is not substituted. No key/credential upload. Review APK/checksum delivered in chat; no GitHub release or Play publication, consistent with owner's instruction.

PHYSICAL: owner v16 acceptance of the explicitly listed PiP/position/background-close/fullscreen/rotation/queue/Library/preferences checks is recorded separately. New v17 playlists/device checks, real TalkBack speech and other unreported calls/headphones/recovery remain UNVERIFIED. Earlier encrypted signing backup/restore confirmation remains user-reported, no secrets included.

REVIEW: PR21 based on unmerged PR20/dec055c6, with its verified resource fix. Main9ff8406 and docs-only PR19/85ccd766 remain unchanged. Final report-only commits reuse byte-identical executable/test/config inputs from passing88; no new run claimed. No merge, branch deletion, data reset, signing change or publication. [Scope/phone checklist](phase-03-14-saved-playlists.md).


## Samsung v17 acceptance and PR19–21 integration review — 2026-12-17

PHYSICAL / OWNER-REPORTED: owner reports all listed v17 playlist, persistence, playback, file-preservation, large-font and TalkBack checks passed. [Exact scope/limits](test-evidence/phase-03-14-playlists/samsung-v17-acceptance.md). This supersedes only the prior pending v17 checklist statements; CI88 results remain automated and separate. No independent phone hash/log was supplied. Incoming calls/headphone disconnection, switch access and other unreported checks remain unverified. The earlier encrypted signing-key backup and verified restoration remain separately owner-reported, without secrets.

TESTED INSPECTION: current main9ff8406; PR19/85ccd766, PR20/dec055c6 and PR21/71c318a were open/non-draft. All five20 commits are ancestors of21; fixed player/platform/PiP tests are unchanged. CI85 passes94JVM/9focused/71Android perAPI28/36/37; CI88 passes103JVM/10focused/81Android perAPI, with0failures/errors/skips and separate retention/restart gates. Recomputed XML/source applicability and fresh job metadata are [retained](test-evidence/pr19-pr21-review/report.md). No new runtime execution is claimed for documentation-only acceptance. Latest mainCI82 attempt2 is successful; its original API37 failure/unrun gates and causal limits remain preserved.

PLANNED / AWAITING OWNER APPROVAL: [merge proposal](pr19-pr21-merge-plan.md): Create a merge commit for20, verify that exact main push, then21 at its final docs-sign-off head, verify main again. Independent19 must be reconciled and its changed head reviewed/approved afterward: virtual merge detects four documentation conflicts with21. No PR/main branch is merged or deleted by this review. Current runtime/test/build/signing/package/schema/preferences/backup/artwork and all66 requirement definitions remain unchanged. No new APK/key/data operation or Play publication. Favorites (YPT022) and Watch Later (YPT026) planning follows approved integration and verified main; playback history (YPT033) remains a separate milestone and no next feature starts now.


## Approved PR20/21 integration completed / PR19 reconciled — 2026-12-17

MERGED exactly as approved: unchanged20/dec055c6→05cc91f; only after main CI89 passed and unchanged21/184efc9 was rechecked,21→213991af4160142a41e4be160638e11a73ffda01. Both merge commits preserve their reviewed heads/parents/trees; final tree exactly equals approved21. All22 original branches retained. [Actual receipts/raw reports](test-evidence/pr20-pr21-main-merge/report.md). Main89/90 both PASS on attempt1, with94/103JVM respectively and71/81Android cases perAPI28/36/37,0failures/errors/skips,4/5separate retention checkpoints and2real restart outcomes perplatform. These are new main executions; optional branch-only focus jobs skipped, never counted. Historical82/83/86 failures/unrun checks remain preserved.

IMPLEMENTED DOCUMENTATION ONLY: PR19 refresh retains its original85ccd766 and integrated main ancestry; resolves four documentation conflicts, reviews the cleanly combined canonical files and retains all113 original evidence files byte-identically. App/tests/workflow/build/schema/requirements/signing/artwork match main; this final docs-only commit does not run new app tests or require another APK. PR19 remains OPEN and cannot merge without separate approval of its revised head. Current owner v17 acceptance and earlier encrypted key backup/restore remain physical/owner-reported, separate from automated counts; other unreported checks stayunverified. No private-key/phone-data operation, branch deletion or Play publication.

PLANNED AFTER VERIFIED MAIN: [Phase03.15 Favorites and Watch Later proposal](phase-03-15-favorites-watch-later-plan.md), based on YPT018/021/022/026 and existing Roomv1 membership tables. First complete Favorite→browse/play→restart→remove workflow, then Watch Later; complete paging/search, metadata-only edits, existing player/queue and recovery/accessibility/update tests. No application implementation has begun or been authorized by this documentation. Playback history (YPT033) remains separate. Publication/account/policy/production-signing requirements remain independent.


## PR19 approved merge / Phase03.15 authorization — 2026-12-17

MERGED: owner-approved documentation19 at unchanged58011d7446f386e108a184cead98a502a0ce4bd8, all202paths documentation only vs main213991a. Create a merge commit produces4725cb6a77964a3021f0c8da6fc66f55d2267a63 with expected parents/tree; auto branch deletion disabled. [Receipt](test-evidence/phase-03-15-collections/pr19-merge-receipt.json). MainCI91 build/103JVM pass; full Android/runtime/update/restart checks RUNNING, not claimed passed.

AUTHORIZED / PLANNED: Phase03.15 local Favorites/Watch Later follows the saved plan; new codex/local-collections worktree starts at4725cb6. No feature application code changed at this checkpoint. Reuse existing Roomv1 membership tables, maintain native provider boundaries/queue/player, explicit metadata-only removal and accessible bounded browsing. Playback history remains separate; package/signing/schema/backup/data preserved. Future code18 owner update requires actual tested inputs and existing-certificate verification. No new signing key, owner uninstall/clear or Play publication.


## Phase03.15 — implementation / initial verification

BASELINE VERIFIED: approved PR19→4725cb6, mainCI91 completes103JVM/81Android perAPI28/36/37, all applicable upgrade/restart/build/lint/artwork gates pass on attempt1; application implementation starts afterward. [Actual report/raw evidence](test-evidence/phase-03-15-collections/report.md).

IMPLEMENTED: local Favorites/Watch Later membership actions, reactive50-row complete collection browsing/search/sort, ordered bounded selection and Play through existing native queue; missing/access guidance/relink feedback, stale/member removal handling and metadata-only deletion preserving files/Library/other collection/playing queue. Playing Watch Later does not remove it. Roomv1 tables reused, no schema/dependency/permission/signing/package/backup change; code18/name0.0.19-phase03.15. Shared player/service/notification/fullscreen/PiP/history/import/recovery/preference implementations unchanged. Original66 definitions/provider boundaries/artwork preserved.

TESTED SCOPE: initial Cloud assembly+111JVM/0failures/errors/skips and lint0errors/19warnings; source hashes retained. Later read-recovery fix and ninth test execute112JVM/0failures/errors/skips. That build overall FAILED on one new Android-test text/IME receiver-chaining compile error; log preserved and test source corrected, no assertion removal. New Android SQLite/UI/full regression/update checks are still UNRUN pending successful compilation/CI, not claimed passing. No new Samsung v18 verification or owner APK delivery yet; existing signing key only checked for availability and guarded build use, never uploaded/replaced. Playback history stays separate; no PR merge or Play publication.


Phase03.15 compile checkpoint: corrected Android-test receiver call compiles successfully;112JVM execution is retained/reused for identical app/unit inputs. New7SQLite+4UI cases compile but remain runtime UNRUN; full new-feature platform/upgrade/restart checks alsoUNRUN pending Actions. Original compile failure/log remains preserved. Draft PR will gate on focused Android9 execution before broad existing regressions; no tests/assertions/time limits disabled or current failing result labelled passed.


Phase03.15 focused CI92 at88718fe FAILED:11executed,8pass/3fail,0errors/skips. All7SQLite and200%font UI passed;3UI tests used Text selectors for existing icon-only Next/Close controls. Full build/Android regressions were SKIPPED/UNRUN by the required focus gate. Raw failure XML/transcript/artifact digest retained. Corrected to actual accessibility-label selectors with visible/enabled UI assertions; native playback/position/queue checks unchanged. Additional reviewed UI correction captures the Dialog's own focus manager; stronger Search-action focus-cleared assertion added. No assertion/time-limit removal, blind retry, key/data operation or intermediate APK delivery. Revised runtime checks pending.


Phase03.15 CI93 completion: focused11/11,112JVM and92API28 cases plus5retention/2restart outcomes PASS. API36/37 each complete92with1failure(91pass,0errors/skips): immediate Search-focus-false assertion in second large-font/landscape Watch Later dialog; later replacement/restart thereUNRUN. All other old/new playback/storage cases pass. Raw failed/positive artifacts retained. Shared UI test helper now waits for the actual native dialog window and observable focus-false state using existing25s budget, retaining the assertion and adding initial/settled timing traces. No production change; synchronization diagnosis remains provisional until traced modern execution. Existing valid results preserved, not relabelled.


CI94 FAILED before native execution due to a missing semantics extension in the diagnostic reader. Replaced with typed public property indexing; local Android-test compilation SUCCESS. Zero94native tests executed; broad gates UNRUN. Same original focus-false assertion,25s state budget, native-window readiness and focus timing probes retained. No application change; final revalidation pending.


CI95 completes with focus11/11,112JVM and92API28+retention/restart PASS; API36/37 each92executed/91pass/1failure,0errors/skips, later replacement/restart UNRUN. Trace confirms native Watch Later dialog is focused but its editor remains focused for full25s after Search in second200%landscape dialog; synchronization alone did not resolve it. Treat this as observable application focus behavior, not a passing-retry fix. Scope correction: transfer Search focus to existing non-editor heading, keeping stable dialog focus. Assertion/budget/readiness probes unchanged. No storage/player/key change; prior candidate withheld and revised owner APK pending. [Evidence](test-evidence/phase-03-15-collections/ci95/modern-focus-diagnosis.json).


Phase03.15 CI96/97 retained failures: original modern editor-focus-false defect corrected, but filter assertion exposes distinct text-entry handoff. CI97:11focus perAPI28/36/37 and112JVM pass; full28/37 each92plusretention/restartpass,36each92with1failure and later36gatesUNRUN. Actual36modelReady/search-empty and nativeemptyfield establish failed input application rather than DBLoading. Test now waits actual native editor focus before text replacement, keeping all query/text/focus assertions andbudgets. Separate deterministic equal/conflated-window Loading bug reproduced inJVM, fixed via request revision; Cloud114JVM,build,andlint0errors19warningspass. Revised native checks pending; all owner APK candidates stillwithheld, no key/data operation or merge.


## Phase03.15 — final verified v18 review delivery

Phase03.15 Favorites/Watch Later is IMPLEMENTED / TESTED in automation on unmerged PR22. Exact app/test/workflow source **fee0b1cc41b80efe3ff4a9671dba88d02100e2ed** passes CI98 attempt1: **114JVM;11focused Android cases EACH API28/36/37;92full Android cases EACH API28/36/37**,0failures/errors/skips. Five separate retained-data checkpoints and two actual restart outcomes pass perplatform; CI lint0errors/26warnings and artwork regeneration pass. Cloud114JVM/build/lint0errors19warnings also pass; guarded final assembly reuses unchanged tasks, not a new test execution. Existing-key owner **v18 /0.0.19-phase03.15** APK matches delivered17certificate and all392tested CI98payloads. Exact filename/source/checksum and retained92–97failures/unrun gates are in the [final report](test-evidence/phase-03-15-collections/report.md). App dialog focus and request-conflation defects are corrected; distinct native editor text-entry synchronization is corrected with original assertions/budgets preserved. No schema/permission/dependency/backup/platform/player change; all66requirements/artwork preserved. **Samsung v18 is UNVERIFIED**; prior owner17acceptance and encrypted-key backup/restoration remain separate. History remains separate; no PR merge, branch deletion or Play publication.


## Phase03.15 Samsung v18 acceptance / Phase03.16 authorization

PHYSICAL OWNER-REPORTED: all listed Favorites/Watch Later checks passed on Samsung SM-J415F Android9; [scope/limits](test-evidence/phase-03-15-collections/samsung-v18-acceptance.md). No independent phone logs/hash supplied; unlisted/unreported checks remain unverified. This supersedes only prior pending-v18 acceptance statements, not historical automation/failure records.

AUTHORIZED / PLANNED: [local playback history](phase-03-16-playback-history.md), branchcodex/playback-history fromPR22/c2062cd containing verifiedfee0b1c. PR22 remains unmerged; main4725cb6 unchanged. Record actual native playback through the shared engine; durable latest-per-item history, safe remove/clear and an opt-out setting. Version19 intended, existing key/schema/backup/data preserved. New tests not yet executed. No merge or Play publication.


Phase03.16 implementation checkpoint: shared-engine actual-play recording, latest-per-item Roomv1 history, bounded newest-first/search browsing, replay/remove/confirmed clear and persistent default-on opt-out are IMPLEMENTED. InitialCloud build executed122JVM with121pass/1retry-state failure; raw evidence preserved and lint incomplete. ExplicitRetry is corrected to issue an immediate non-debounced request; affected8JVM nowpass,build/app+testAPKassembly andlint0errors19warningspass. New12Android cases compile but remain runtimeUNRUN pending Actions. Large-font typing/relink-grant test corrections are being compiled. No APK delivery, PR22merge or Play publication.


Phase03.16 nativeCI99 FAILED at6cf3356:12executed/7SQLite-preferencespass/5UI-nativefail perAPI28/36/37,0errors/skips. Full122JVM/104Android-perplatform/update/restart jobsSKIPPED/UNRUN. Supported test corrections address optional native editor label ownership, actual icon/list selectors and notification-based return after real Home/lock; original data/playback/query/focus/assertions andbudgets retained. Appcode unchanged. Raw failure evidence preserved. FinalsourceCloudassembly/lint0errors19warningspass; corrected focused runtime pending.


## Phase03.16 — final v19 review delivery

Phase 03.16 playback history is IMPLEMENTED / TESTED in automation on unmerged PR23, based on all of unmerged PR22/c2062cd. CI100 attempt1 at **346ec7beb046caf70042583d5408e455d2b1066a** passes **122 JVM tests;12 focused Android cases EACH API28/36/37;104 full Android cases EACH API28/36/37**, with 0 failures/errors/skips. Five separate v18→v19/replacement/post-real-restart retention checkpoints and two actual restart outcomes pass per platform. Lint:0errors/26warnings; artwork check passes. Owner-signed code19/name0.0.20-phase03.16 matches actual delivered v18 certificate and all392 CI application payloads. [Exact filename/source/checksum, raw evidence and retained failures](test-evidence/phase-03-16-history/report.md). Default recording ON when the new key is absent; OFF retains prior history and skips future actual starts/resumes. Roomv1, old preferences, package/key/backup, Library/playlists/collections/files/grants and existing playback are preserved. Samsung v18 is owner-accepted; **v19 remains physically UNVERIFIED**. No merge, branch deletion, signing rotation or Play publication.
