# YouPlayerTube — release-readiness audit and Google Play plan

## Current browser-scope review — 2026-12-18

Publication remains the release priority, not a publication authorization. The new [provider/browser audit](browser-provider-feasibility.md) now cites accessible official research for YouTube, Meta, TikTok, Android and Play. Its source access supersedes older blanket “official policy unavailable” observations below; direct Android/provider testing is still blocked/unrun. Acquisition dates and uncertainty are retained. [Evidence](test-evidence/browser-provider-audit/README.md).

Main remains `4725cb6a77964a3021f0c8da6fc66f55d2267a63`; operational review baseline is v19/PR #23 containing PR #22. The existing test signer and app data are untouched; production signer/Play App Signing/AAB migration remain separate approvals. The owner has reported encrypted test-key backup/restoration and scoped local acceptance; these do not establish secure account browsing or Play readiness.

New blockers: generic filtering cannot be promised in Custom Tabs; embedded provider website login is separate from OAuth; YouTube filtering/forced media conflict with provider rules; website-owner WebView permission/branding/rights need resolution; Android 9 lacks current Google Chrome/WebView updates. Keep Android 9 local playback and review browser engine support separately. Current API/FGS/conditional testing requirements are documented in the audit, with owner Console/account still uninspected. No purchase, merge, signing change, upload or submission.

Audit date: **2026-12-10, Asia/Dhaka**. Verdict: **NOT READY for public production release**. This is a release plan, not permission to merge, change keys, buy/register an account, upload to a Play track or publish. Application source, installed data, package, version8, backup policy and existing debug signing setup are unchanged by this audit. Only documentation and Android verification tests change in PR #9.

## 1. Verified baseline and boundaries

- main is `37999dbc9e388d3a98166bd1ab3a78d2eb93516f` (Phase03.1 plus planning PR#2). Main does not yet contain persistence/import/playback work.
- Operational code is the stacked Phase03.7 branch: prior tested head8af7bac, then Samsung confirmation6faad65. Existing Actions48351447339 passed at8af7bac; prior complete source run48348822771 passed53 JVM and34 Android tests per API28/36/37 plus upgrade/restoration. Neither proves Play approval or complete58-requirement acceptance.
- Current owner APK is code8/name0.0.9-phase03.7, packagecom.youplayertube.app, signer SHA256 `1d752f8188831d8c46717f6ea0af00e4018d00b5ea7521f14cca31e59fb357c2`. This is a debug/test identity, **not a production signing choice**. Owner-held secure backup is not established. No owner keystore/password values were displayed or copied; no production key was generated/configured and no owner signing key was replaced or uploaded. Isolated Actions builds may create default test keys, which are never owner-update or production artifacts. GitHub secret inventory was not verified; absence of signing-secret consumption is not proof that all secret storage is empty.
- Owner reports Samsung PiP works and reports its Recents card disappears during PiP and reappears after close. Background playback/notification were separately confirmed. Calls, actual headphone disconnection, exact Samsung native expand position/state and other unreported checks remain UNVERIFIED.
- All58 requirements and written original ten-screen decisions remain unchanged. Original visual PDF/logo masters are not in the checkout; written inspection is not a substitute for release asset ownership/pixel review. [Requirement matrix](release-readiness-matrix.md) distinguishes operational features, partial implementation and foundations.

## 2. PiP and Recent Apps investigation

**The reported Recents behavior matches normal Android behavior; no duplicate-task workaround is justified.** Android9 AOSP RecentTasks.isVisibleRecentTask explicitly returns false for WINDOWING_MODE_PINNED. The current AOSP mirror does the same. The task remains managed by Android; absence of a Recents card is not evidence it was destroyed. Samsung's exact proprietary firmware was not inspected, so the conclusion is consistency with reference behavior rather than a claim about its private implementation.

Sources actually retrieved: [Android9 AOSP mirror, lines1120–1150](https://github.com/aosp-mirror/platform_frameworks_base/blob/android-9.0.0_r61/services/core/java/com/android/server/am/RecentTasks.java#L1120), [current AOSP mirror](https://github.com/aosp-mirror/platform_frameworks_base/blob/master/services/core/java/com/android/server/wm/RecentTasks.java). Retrieval hashes/URLs retained in test-evidence/release-readiness/aosp-source-references.json. Both are Android source references, not Google Play policy evidence.

Actual manifest/code:
- One launcher MainActivity, singleTop, default task affinity; supportsPictureInPicture/resizeableActivity with required size/orientation config changes.
- No excludeFromRecents, noHistory, documentLaunchMode, taskAffinity override, finishAndRemoveTask, NEW_DOCUMENT or MULTIPLE_TASK workaround.
- PiP calls enterPictureInPictureMode on that existing Activity. No new Activity/player/media item is created.
- Notification opens MainActivity using CLEAR_TOP|SINGLE_TOP, not a new document task. Prior test-only return helper used the standard launcher Intent/REORDER_TO_FRONT; that was not production code.
- Audit changes tests to click the real SystemUI expand_button, asserting same task, exactly one app task, same player and retained position/play intent. No second task is created to manufacture a Recents card. UiAutomation/accessibility inspection exists only in the instrumentation test APK; no AccessibilityService or user accessibility permission is added to the shipping app.

**Verified by fresh automated execution:** [Actions48393564894](https://github.com/rahadul231/YouPlayerTube/actions/runs/48393564894), source `38154c1f3301da772b298cf6f97c78a285da7ef6`, passed all four jobs:53 debug JVM tests and34 Android tests on EACH of API28,36,37, plus four sequenced upgrade/replacement tests and real process-death/fresh-launch checks per API. Actual SystemUI expand controls returned the same Activity/task/player, with exactly one app task. Paused position remained8000ms on all three; playing video progressed from5000ms and retained play intent. Original tests still assert item/player identity and prior fullscreen state. No launcher-intent fallback or extra task is used.

The tests use modern SystemUI's supported click action and a physical tap on Android9's non-clickable ImageView/parent-touch menu. Earlier attempts exposed test-menu animation/accessibility synchronization differences, not a demonstrated playback/data defect: Android9 ACTION_CLICK was rejected, one Android37 portrait menu was not found, and an Android36 portrait coordinate tap missed. Failed transcripts are retained; they are not counted as passing. Earlier Kotlin-plugin-resolution failures occurred before compilation/emulator tests and were not test passes. NativeX/close gestures and exact Samsung expand position/state still require explicit phone confirmation; generic “PiP works” is not expanded into those unreported claims.

Raw runner transcripts, converted JUnit XML and structured task/position evidence: [native results](test-evidence/release-readiness/native-expand-results.json), [evidence index](test-evidence/release-readiness/report.md).

Recommendation: retain task configuration. Treat only a measured failure to return to the same item/position/player as a defect. Do not add a dummy Activity, duplicate task, persistent Recents notification card or overlay permission. One Samsung follow-up, when needed: expand the PiP window with Android's expand button and confirm filename/position and audio continuity; do not uninstall or clear data to test it.

## 3. Functional completion, defects and accessibility

Working core: SAF file selection/actual media validation, Room-backed local references/counts, sort preference, real local audio/video play/pause/seek, fitted fullscreen/tap overlay, optional background media notification/Stop, and native local-video PiP. Collections have data/repository foundations; that does not make their UI workflows implemented.

| Priority | Verified finding / uncertainty | Release action |
|---|---|---|
| P0 | No production signing configuration/migration/export path; current APK uses debug certificate | Approve signing/data-migration plan before creating keys or replacing app |
| P0 | Current Play policy/target/API/account requirements not live-verified; target37 explicitly provisional | Recheck official sources and later Console before upload, no guessed deadline/minimum |
| P0 | Privacy policy URL/in-app link/Data safety forms absent | Complete data-flow assessment and approved policy/declarations |
| P0 | YouPlayerTube name and described YouTube-like logo risk confusing association; actual launcher icon absent | Owner/trademark/branding review, distinct owned release assets; do not rename automatically |
| P1 | Home YouTube search/trending/embed, Downloads and most Settings remain planned cards | No store claims/screenshots for them; finish approved workflows or explicitly approve a narrower first-release scope |
| P1 | Previous/Next disabled; no queue/repeat/shuffle/sleep timer/compact player, complete collections/history/resume UI | Implement real workflows and tests; do not ship fake controls/content |
| P1 | Library search/pagination/removal/relink UI absent; display capped at100; missing/moved file only gets generic retry | Search/pagination plus remove-reference/reselect recovery without deleting original media |
| P1 | Filled primary buttons use#EF202B and inherit Material3 onPrimary#381E72 | Computed contrast3.0758:1 fails usual4.5:1 small-text target. Resolve palette explicitly with visual approval. White on current red is only4.2756:1; merely switching to white is insufficient. Examples for review: black/current red4.9116:1, white/#DC18235.0023:1 |
| P1 | 48dp/labels and130% small-landscape tests exist; 200% font, TalkBack, switch/keyboard traversal not established | Test portrait/landscape/tablets at1×–2×; avoid clipped single-line fixed-height primary/error controls; verify contrast/focus semantics |
| P1 | ensureService silently pauses on startup exception; preference read failure fails closed but can leave confusing displayed state | Actionable service/preference errors and retry; never reset stored bytes |
| P1 | Lock-screen notification visibility PUBLIC exposes filenames; no app privacy setting | Review default/title-privacy controls and disclose behavior; do not silently change existing policy |
| P1 | Real calls, headphone unplug/Bluetooth, Samsung battery restrictions and long playback not verified | Physical test matrix before public release; simulated focus test is not a real call |
| P1 | Repeated CI failures resolving the existing Kotlin Compose plugin before compilation; no release-unit task registered and generic task listing has Compose Preview configuration failure | Diagnose reproducibility/test configuration before production; do not treat task failure as tests passed or blindly upgrade pins |
| P2 | Root project LICENSE absent; no app-owned complete open-source notices screen/inventory workflow | Owner chooses own-code license; retain bundled license/NOTICE obligations for all90 runtime artifacts |
| P2 | README/architecture snapshots describe earlier phases; original graphic masters absent | Synchronize current user/developer docs and final assets before store screenshots |
| P2 | Cold-start/tab-switch/memory/battery metrics and16KB runtime tests not established | Measure on low-RAM Samsung and representative modern/16KB devices |

No app-source fixes were made under this audit. WMV/ASF remains unsupported; no large decoder dependency was added. Supported fixture/container claims remain limited to exact combinations in Phase03.5/03.7 reports, not every codec in each container.

## 4. Outstanding PRs and safe integration

Git ancestry was checked: each listed head is an ancestor of the next. All remain open and target main.

| Order | PR/head | Purpose |
|---|---|---|
| 1 | [#3](https://github.com/rahadul231/YouPlayerTube/pull/3) de3e1eed | Room/DataStore persistence |
| 2 | [#4](https://github.com/rahadul231/YouPlayerTube/pull/4)03d088bc | SAF import/local playback |
| 3 | [#5](https://github.com/rahadul231/YouPlayerTube/pull/5)7b116541 | Fullscreen/landscape retention |
| 4 | [#6](https://github.com/rahadul231/YouPlayerTube/pull/6)d8250fa | Tap overlay/container validation |
| 5 | [#7](https://github.com/rahadul231/YouPlayerTube/pull/7)28857d0 | Background playback/media controls |
| 6 | [#8](https://github.com/rahadul231/YouPlayerTube/pull/8)6faad65 | PiP plus Samsung confirmation |
| 7 | [#9](https://github.com/rahadul231/YouPlayerTube/pull/9) | Audit documentation/native SystemUI expand tests |

After owner approval, prefer normal merge commits in that order to preserve stacked ancestry/review evidence. Refresh each PR against actual main, inspect its remaining diff/conflicts and require current CI before merging. A failed dependency-resolution job is neither a source-test failure nor a passing check; rerun/diagnose it. Earlier green source evidence does not automatically satisfy a changed head's merge check. Do not silently merge latest#9 as a shortcut around unapproved#3–8. If squash is required, deliberately restack later branches onto actual main and review/retest; do not blindly merge old cumulative diffs. No merges/rebases/force-pushes performed by the audit.

## 5. Production signing and preserving the installed test app

Use **two distinct roles**: Google Play App Signing app key signs APKs delivered to users; a dedicated upload key authenticates our signed AAB uploads. Resetting an upload key does not change the app signing certificate or fix an installed debug-app mismatch. Recommend Play App Signing with Google-generated app signing key, plus an owner-controlled dedicated upload key. Current debug key stays available only for this test installation's updates; it must not become production signing simply for convenience.

No keys are generated/configured now. Future gate before action: explain exact package/certificate/account operation and obtain owner approval. For a Google-generated app key, Google holds the private app-signing key; keep public certificate fingerprints, ownership/recovery records and protected account recovery, not a fictitious downloadable private-key backup. Keep upload keystore in encrypted owner-controlled storage with at least two independent encrypted backups; keep alias/password/recovery instructions in a password manager, verify a restore on an isolated machine. Maintain a separate secure backup plan for the existing test key until migration is accepted. Cloud retention is not backup.

Future CI design: reviewed release branch/tag, protected GitHub Environment/owner approval, encrypted secret/vault bindings, minimum permissions, no signing secrets in fork PR or pull_request_target untrusted code. Base64 is encoding, not encryption. Materialize upload keystore only in restricted RUNNER_TEMP, never log passwords/contents, remove temporary CI copy after build, upload only AAB/reports/public certificate metadata. Release signing must fail closed when secrets missing; no debug-key fallback. AAB is signed by upload key; verify Play-distributed APKs against the Play app-signing certificate, not the upload certificate.

**Installed-app transition:** a new production certificate normally cannot update the same-package debug installation. Play App Signing does not bypass Android's signature check. With allowBackup=false and no export UI, do not promise automatic preservation. Never uninstall to discover the loss.

Recommended same-package migration plan (not executed):
1. Keep current app/key intact. Build a same-key higher-code test update adding explicit export/import/relink support, only after approval.
2. Export validated versioned app metadata/collections/preferences/current data to a user-chosen location. Original media is not included by default. Validate/round-trip and verify readable backup before any removal.
3. SAF URI strings alone do not preserve Android grants across uninstall/new identity. Production import must ask the user to reselect/relink documents and remap records safely; never assume an old grant still works. No secret-bearing provider locators in export.
4. Explain that replacing the old same-package app requires an approved uninstall/fresh production install if certificates differ, then restore/relink and verify before discarding backups. This is a future owner decision, not today's instruction.

Alternative: an explicitly approved different production application ID permits side-by-side installations and leaves the test data intact, but does not automatically transfer it and changes the approved package/public identity. Do not do it silently. A published Play app cannot change its package as an update; a different ID means a different app/listing. Do not rely on speculative signing lineage/debug-to-Play rotation as a universal Android9 migration solution. All such paths need actual certificate/install tests and current official guidance first.

## 6. Release AAB preflight and build pipeline

Cloud preflight with JDK17/wrapper9.6.0: `:app:bundleRelease :app:lintRelease :app:dependencies --configuration releaseRuntimeClasspath` completed successfully in3m5s. Lint0 errors/10 warnings. AAB code8/name0.0.9-phase03.7 is11,295,986 bytes; jarsigner and archive entries prove it is UNSIGNED (no signing manifest/cert entries). Merged release has no debuggable attribute (Android default false) and excludes the debug-only Compose test Activity. Minification remains off; do not confuse this with Play acceptance.

Eight native libraries (graphics.path and datastore_shared_counter across arm64/armeabi-v7a/x86/x86_64) have all ELF LOAD segment alignments0x4000. Existing owner debug APK also passed zipalign's16KB check. Release Play-generated split-APK packaging and runtime on an actual16KB-page environment remain unverified.

Attempted `:app:testReleaseUnitTest` failed task selection: task unavailable, **zero release-unit tests executed**. Non-realizing task-name inspection confirms only debug unit-test task is registered. Generic `tasks --all` also fails generating Compose Preview runfiles because Android resources are excluded from unit tests; this is a tooling configuration issue, not an observed app runtime crash. Debug JVM tests are separately counted from CI; release task availability/preview configuration must be addressed in the approved release pipeline without pretending bundle compilation ran tests. Raw evidence retained.

Production gate: reviewed integrated commit, distinct approved release/upload signing, higher controlled version code, debuggable=false/test-only components absent, bundle validation, final dependency/license/SBOM metadata, expected signing fingerprints, checksums/source commit, native64-bit and16KB checks, Play-generated split APK installation, upgrade/migration tests and real-device quality checks. Archive reproducible evidence. Do not upload this unsigned preflight bundle or market it as production-ready. Keep builds in Cloud/Actions; no Android Studio workload on the4GB Windows laptop.

## 7. Permissions, background playback and privacy

Merged release manifest verified: FOREGROUND_SERVICE, FOREGROUND_SERVICE_MEDIA_PLAYBACK, WAKE_LOCK, ACCESS_NETWORK_STATE (Media3 manifests), plus AndroidX signature-scoped dynamic-receiver permission. No INTERNET, broad storage, POST_NOTIFICATIONS, camera/mic/location/contacts, advertising ID or SYSTEM_ALERT_WINDOW request. PiP receiver/media service private; launcher exported normally; ProfileInstaller's exported receiver requires DUMP. Do not mistake transitive network-state permission for Internet access or an ad SDK.

SAF per-document grants are retained; files remain at the provider. Current app cannot directly network without INTERNET, but a chosen cloud document provider can independently fetch media. Do not guarantee cloud references always work offline. Media metadata can be personal even when it stays local.

The foreground service is user-initiated mediaPlayback with native MediaSession/MediaStyle, explicit Stop and no boot/process-death autoplay. Android13 media-session notifications have an exemption; do not add notification permission as a guessed Samsung fix. Future downloads/general notifications require separate permission/denial handling. No YouTube background/PiP/download/DRM workaround. Play foreground-service type/declaration/video evidence needs current official/Console validation, not merely a manifest flag.

Data safety candidate for the current local-only build: no app off-device collection/sharing identified, no ad/tracking SDK identified in runtime inventory. This is **not a submitted or final “no data collected” declaration**. Audit all final SDKs/provider flows and form definitions, then match declarations to actual shipped behavior. Future YouTube/WebView/remote/analytics changes require fresh review. Privacy policy/in-app link are absent; [draft](privacy-policy-draft.md) is not publishable until owner/contact/URL/audience/deletion controls and current rules are completed. Room is not encrypted by this implementation; do not claim it is. Preserve current backup policy until a separate justified review of Android12+/OEM transfer rules.

## 8. Dependencies and licensing

90 resolved release runtime artifacts inventoried with coordinates, package type and SHA256. POM licensing, including inherited Guava parent POMs, declares89 Apache2.0-family entries and1 BSD-3-Clause (DataStore's external protobuf). No ad/tracking SDK was identified. Future YouTube embeds can still show provider ads and require a fresh contains-ads/listing/privacy declaration review even without an ad SDK. Actual bundled license metadata exists for some components, but completeness/NOTICE/source obligations and a user-accessible aggregate are not established. Own repository LICENSE is absent. Proprietary distribution is an option; this audit does not select an open-source license for the owner, and public GitHub hosting alone is not a license grant. Inventory is not a vulnerability scan or complete legal clearance. Do not add a WMV/FFmpeg native stack without a separate decoder/license/size/security review. [Inventory](test-evidence/release-readiness/release-dependency-inventory.json), [ELF checks](test-evidence/release-readiness/native-page-alignment.json).

## 9. Branding and accurate listing

Current name/logo description closely evokes YouTube, and no actual launcher icon is configured. The non-affiliation text alone does not clear branding or misleading-claims risk. Owner must approve any distinct public name/icon; this audit does not change the approved private visual design/name/application ID. Recover original ten-screen/owned graphic masters, review rights, then create correct Android/store assets. Exact current size/text limits require official/Console verification.

Market only the features actually released. Current build is a local-file player; no YouTube search/embed/downloader, no ad removal, no universal codec guarantee, no complete playlists/history/queue yet. Future provider integration must use authorized API/embedding, preserve ads/controls/provider restrictions and never convert YouTube references to native streams. Native local-media PiP does not justify YouTube PiP claims. [Listing draft](play-listing-draft.md) is preparation only, not uploaded/published.

## 10. Current official rules: sources and live-verification blocker

The Cloud proxy denied developer.android.com. A least-privilege request for official Android/Play/YouTube/AOSP documentation hosts returned **“confirmation did not complete; no settings changed.”** This was not an automatic approval-review rejection; no reason for approval rejection was supplied. No bypass attempted. AOSP source via the permitted official GitHub mirror was retrieved; current Play help pages were not. Therefore this audit does not assert a current numeric target-API minimum/deadline, tester quota/duration, registration fee, jurisdiction rollout or account-specific requirement as verified on2026-12-10.

Official reference checklist (links supplied for review; live content NOT verified in this audit):

| Gate | Official source to verify before upload |
|---|---|
| Target API / accepted target37 stability | https://support.google.com/googleplay/android-developer/answer/11926878 |
| New personal-account testing / production access | https://support.google.com/googleplay/android-developer/answer/14151465 |
| App signing / upload versus app key | https://developer.android.com/studio/publish/app-signing and https://support.google.com/googleplay/android-developer/answer/9842756 |
| Android App Bundle | https://developer.android.com/guide/app-bundle |
|16KB memory pages | https://developer.android.com/guide/practices/page-sizes |
| Foreground media service | https://developer.android.com/develop/background-work/services/fgs/service-types and https://support.google.com/googleplay/android-developer/answer/13392821 |
| Media notification exemption | https://developer.android.com/develop/ui/views/notifications/notification-permission#exemptions |
| User data/privacy | https://support.google.com/googleplay/android-developer/answer/10144311 |
| Data safety | https://support.google.com/googleplay/android-developer/answer/10787469 |
| Minimum functionality/quality | https://support.google.com/googleplay/android-developer/answer/9898783 |
| Impersonation / accurate metadata | https://support.google.com/googleplay/android-developer/answer/9888374 and https://support.google.com/googleplay/android-developer/answer/9898842 |
| YouTube branding / API policies | https://developers.google.com/youtube/terms/branding-guidelines and https://developers.google.com/youtube/terms/developer-policies |

Two documentation-access confirmations did not complete; neither changed settings or supplies approval. Toolchain compilation does not establish current Play policy acceptance. Target37 remains provisional even though current builds/emulator tests work. Do not silently lower/raise target or upgrade dependencies under this audit. Current account/developer verification, audience, content rating, advertising declaration, reviewer app access, support contacts, privacy/Data safety and any FGS/testing declarations must be checked when Console is available.

## 11. Account-independent implementation sequence and acceptance gates

| Stage | Work / acceptance before advancing |
|---|---|
| R0 — review/integration | Owner reviews scope/PRs; preserve stack ancestry and test exact integrated source. Decide full approved scope versus explicitly narrower first-store scope; keep58 requirements as roadmap, no silent deletions or tab removal |
| R1 — next practical milestone | Local library management/recovery: search/pagination, remove reference/relink missing file, persistent history/resume; explicit background-service/preference errors; approved accessible color pair and200% layouts. End-to-end tests must preserve file bytes/imports/preferences and existing fullscreen/BG/PiP state |
| R2 — finish native workflows | Real queue/Previous/Next, playlists/favorites/watch-later/history-clear, repeat/shuffle, sleep timer and compact player/working Settings; real counts/empty/error states; same-engine service/notification tests |
| R3 — authorized remote/downloads | Identify permitted providers/rights; real options/progress/retry/cancel, pause only where supported; no fabricated quality/file sizes or YouTube extraction. Fresh permission/privacy assessment |
| R4 — approved YouTube scope | Current policy/branding/API-key quota/certificate review, authorized search/trending/embed/fallback/error states; provider-only ads/controls/background rules. No native YouTube streams/DRM bypass; update privacy/Data safety before release |
| R5 — release quality/identity | Complete owned branding/assets, truthful listing, privacy/contact/deletion/notice controls, open-source notices and updated architecture/user docs; TalkBack/200%/low-RAM/battery/calls/headphone/codec/16KB testing |
| R6 — signing/data migration | Owner approves exact key/package/migration operations; implement/verify export/relink first, secure upload-key backups and protected CI; validate final signed AAB/Play-generated certificate and controlled version |
| R7 — Play internal testing | Only after explicit upload approval: configure account/app, forms and internal track, upload signed AAB, use opted-in tester link; verify install/certificate, functional regressions, pre-launch report, migration and crashes/ANRs |
| R8 — conditional closed testing / production | If Console requires it, recruit eligible testers, satisfy actual opt-in/duration/feedback requirements and apply for production access. Internal testing is not automatic production access. Cloud/CI emulator test counts do not substitute for opted-in Play testers or any required closed-test window. Owner reviews final listing/declarations/rollout and explicitly approves submission/publication |

Provider restrictions must use the actual Play app-signing certificate, not a debug/upload certificate, when the authorized API setup is eventually approved.

No new application feature is started by this plan. R1 is the recommended next development proposal, independent of a Play account. Keep four tabs and provider boundaries; public release must not advertise unfinished workflows. If owner chooses a smaller first version, approve the exact visible scope/claims before altering it.

## 12. Who performs which steps

Codex can audit/fix approved code in separate branches, build/test in Cloud/Actions, prepare policy/listing/notice drafts, validate bundle/manifests/certificates and configure secret-name references in a proposed protected release workflow. It cannot infer Console account state, certify a trademark, complete unreported phone checks or promise policy approval. No secret values belong in chat/Git/artifacts.

The owner must approve public name/package/audience/contact information, legal/policy text and release scope; control developer-account verification/payment and recovery; approve key generation/Play App Signing/upload and migration actions; enter secrets only in secure settings and verify private backups; perform phone checks and final upload/submission/rollout approval. Actual tester invitations/messages require explicit authorization. No purchase/account/signing/upload/publication occurs in this audit.

## 13. Play Console manual steps — when actually needed

Owner says Console is not checked/configured. No account-type, creation-date, closed-test quota or production access can be inferred. This does not block R0–R5 account-independent work. Do not pay, create keys, accept a production identity choice or publish just to inspect requirements.

When R6/R7 account setup is necessary, guide one step at a time. First read-only step: open https://play.google.com/console using the intended Google account and report whether it shows a welcome/registration page or an existing developer dashboard. Only then explain account-type/identity/fee action before asking for it. Do not request passwords/secrets in chat. Further account-specific testing requirements must come from that Console and current official help, not a guessed generic rule.

## 14. What is verified versus still blocked

Verified: actual source/manifest/launch flags, AOSP pinned-task filtering, open PR ancestry, current operational/unfinished UI, unsigned AAB/lint preflight, release runtime/license inventory, ELF segment alignment and computed theme contrast. Automated native expand results are recorded above with exact source/run. Owner-reported Samsung scope remains distinct.

Blocked/unverified before production: current official Play deadlines/numeric policies, exact Console/account testing/access, production signing/backups/data migration, branded icon/original assets/public rights review, final privacy/Data safety/FGS declarations, complete feature/notice UI, native split-APK/16KB runtime/Play pre-launch checks, Samsung exact expand/calls/headphone/200%/TalkBack/performance checks. These are release gates, not a reason to stop approved account-independent development.

## Phase 03.8 implementation addendum — 2026-12-10

Owner approved the library management/recovery and accessibility portion of the next milestone. [PR#10](https://github.com/rahadul231/YouPlayerTube/pull/10) adds metadata-only removal, read-access state/retry, explicit transactional SAF relink, duplicate-source reconciliation, contrast fixes and labeled/scalable player/Library controls. [Milestone behavior and Samsung checklist](phase-03-8-library-recovery.md); [actual verification report](test-evidence/phase-03-8/report.md). The original audit findings above are a dated snapshot; the requirements matrix now records these changes without declaring the rest of R1 complete. Search/pagination, playback history/resume and other unfinished release scope remain PLANNED.

PR#10 is stacked on#9; append it after#9 to the documented safe integration order. No PR is merged, squashed or rebased by this work. Existing owner test key remains for higher-code test updates only, with no production-signing/account/purchase/Play change. Policy-access/Console questions do not block this independent milestone. Actual TalkBack speech and Samsung200% checks remain distinct from automated semantics/keyboard/layout assertions.

## Phase03.9 approved R2 queue subset — 2026-12-10

Owner confirmed duplicate import on Samsung (Already in Library, one entry); removal/relinking, TalkBack, calls and headphone disconnection remain unverified. The next authorized work implements Library selection and ordered local-media session queues, Previous/Next/completion advance, queue-only edits, shared player state across fullscreen/rotation/background/PiP and consistent Android media controls. [Queue scope/checklist](phase-03-9-playback-queue.md). Saved playlists/queue persistence, repeat/shuffle, sleep timer and the rest of R2 remain planned; no claim that R2 or all58 requirements are complete. New unmerged queue PR follows PR10 and its existing prerequisite stack. No production key, package, backup-policy, Play or merge action.

## Subsequent launcher-source implementation — 2026-12-12

The owner supplied both original visual images and a downloadable logo ZIP, choosing the original symbol unchanged and rejecting the generated alternative. The source-artwork access blocker is resolved for implementation: original JPEG and lossless symbol crop are preserved with hashes. Phase03.11 adds original-source adaptive/legacy and version-scoped monochrome launcher assets, keeping package/signing/storage/playback intact. Current verification is recorded in docs/test-evidence/phase-03-11-launcher/report.md; completion is limited to its actual named checks, not a blanket release-readiness claim.

The old audit's missing-launcher/source observations are historical, superseded by these supplied assets. Custom branded splash, public name/association/rights review, current official Play/YouTube policy access, production signing/backups and Console gates remain separate. User choice of the original is not a claim of trademark clearance, Google approval or permission to implement restricted YouTube features. No key rotation, rename, purchase, merge or Play submission.


## Historical post-merge native PiP risk — CI82

Approved PR17/18 integration leaves main at9ff8406 and code15. CI81 passed before the second merge; CI82's actual outcomes and single affected-job repeat are in the [main verification report](test-evidence/pr17-pr18-main-merge/report.md). Preserve the original failed API37 attempt:69tests,1PiP failure,0errors/skips, subsequent replacement/restart gates unrun. A SurfaceView buffer queue is abandoned during PiP entry, before the test requests close, leading to a real software AVC codec failure and retained player error. This is not a dependency-resolution issue or proof that the imported fixture is unreadable. No permanent fix or exclusive emulator cause is established.

Keep this as an open modern-Android playback/release-quality risk even if the controlled repeat passes. Broader repeated/physical PiP transitions and a reviewed surface-lifecycle diagnosis are required before claiming this path robust for publication. Do not hide the failure, disable assertions or reset Library data. No application change, new feature, production-key operation or Play action is started by this evidence update.


### Later PiP evidence — scope update

Phase03.13 subsequently reproduced an application view/surface ownership flaw in baseline83 and corrected its composition lifetime. CI84/85 passed focused ownership/close-reopen and full regressions; v16 and v17 have scoped owner-reported Samsung acceptance. [Causal evidence/limits](test-evidence/api37-pip-surface/report.md), [v17 acceptance](test-evidence/phase-03-14-playlists/samsung-v17-acceptance.md). This supersedes the historical request to begin that investigation, without erasing CI82's original failure/unrun checks or claiming a universal native-codec fix. Current main integration verification is recorded separately; official-policy, production signing, public branding/privacy/licences and Play Console gates remain independent. No Play publication or key change is authorized.
