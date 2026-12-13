# Phase03.12 / YPT-019 — Library search and browsing

Date:2026-12-13 (Asia/Dhaka). Status: IMPLEMENTED / TESTED AUTOMATED SCOPE; owner-compatible APK delivery BLOCKED. No Samsung verification or owner APK delivery is claimed.

## Source and scope

Feature branch `codex/ypt019-library-search` starts at main `4818aefeb049b38924abb76d9e69276048d6cee8`. Documentation-only PR17 remains separate. Version15/name0.0.16-phase03.12; packagecom.youplayertube.app, minSdk26 and existing toolchain/dependencies/Roomv1/backup/source boundaries retained. No player, key, launcher or migration change. Atomic bounded page/count/summary queries and SavedStateHandle state sit behind existing domain/repository contracts; persistent Library metadata/preferences are untouched.

## Verification ledger

| Check | Actual result at this checkpoint |
|---|---|
| GitHub main/branch/source inspection | Verified baseline4818; no AGENTS.md in complete recursive tree |
| JVM | PASS:94executed (88existing+6new),0failures/errors; skipped total not separately printed, not counted as executed |
| New real Room suite | PASS:all3cases on EACH API28/36/37 —1005rows/all3sorts, literal search, unchanged-count relink,151-row disk reopen |
| New UI suite | PASS:both cases on EACH API28/36/37 —125 synthetic metadata rows backed by real test WAV; actual shared-player queue playback of item112;200%font/small landscape/recreation/removal |
| Full Android28/36/37 regressions | PASS:69cases PER platform,0failures/errors/skips, all69terminal status codes0 and successful runner completion; existing import/recovery/queue/background/fullscreen/PiP/launcher cases included |
| v14→v15 upgrade/replacement and process restart | PASS on EACH platform:4checkpoint tests (baseline prepare/verify and same-package prepare/verify) plus2real process outcomes; baseline4818 and controlled runner signer only |
| Lint/schema/icon regeneration | PASS:lint task, generated artwork/resource/schema no-diff gates; warning count not independently extracted |
| Owner-signature verification / final APK | BLOCKED: existing Cloud command executor unavailable; no replacement key generated or CI APK represented as owner-compatible |
| Samsung new-feature checks | UNVERIFIED; no owner result yet |

## Exact CI source and retained evidence

[Actions80](https://github.com/rahadul231/YouPlayerTube/actions/runs/49146309928), attempt1, pull_request, exact head `3c3603331b38f7a9e956b002b3cca3e114907b99`, completed SUCCESS with all4jobs. No failure/retry/assertion relaxation occurred for this implementation. Final documentation/evidence-only commit reuses these results for identical app/test/workflow inputs; it is not a fresh execution. PR18 staysdraft/unmerged pending owner-compatible APK delivery. PR17 is open at936e604 and separate; main remains4818. No tests executed in the unavailable Cloud computer.

- [Build transcript](ci80-build-job.txt): assembly/test-APK compile/lint,94executed JVM, generated schema/resources unchanged, package/code15, isolated-signer mismatch.
- Android [28](ci80-api28-tests.txt), [36](ci80-api36-tests.txt), [37](ci80-api37-tests.txt): baseline upgrade, all69terminal statuses,4checkpoint tests and2restart outcomes per platform. Timestamp/ANSI prefixes removed only; full causal/build/diagnostic logs remain linked in Actions artifacts.
- Complete per-case records: [28](ci80-api28-cases.json), [36](ci80-api36-cases.json), [37](ci80-api37-cases.json). All5newAndroid cases completed with status0 on every target.
- [Machine-readable provenance](ci80-evidence.json): exact job IDs/steps, API outcomes, protected Git blobs and artifact IDs/digests/expiration. Artifact ZIPs/XML/screenshots remain uploaded in Actions; they could not be materialized/extracted in this unavailable executor, so no independent XML or screenshot inspection is claimed. Android counts/statuses were independently read from completed job transcripts, and JVM count/error assertion from the completed workflow log. Lint warnings are retained in artifact reports; their count was not extracted here.

The CI-only artifact is `app-debug.apk`, versionCode15/name0.0.16-phase03.12, SHA256 `629c331d8fcc4f1496dea94ced1e80285e2713dd0d2b8f8094b7d575bf7dd66b`. It is **not** an owner update: workflow confirms a different signer. Do not uninstall or clear data to install it. The required owner public certificate remains `1d752f8188831d8c46717f6ea0af00e4018d00b5ea7521f14cca31e59fb357c2`; matching that certificate on an actual future APK is still unrun. No owner APK filename/checksum/download link exists for this milestone yet.

## Design and limits

50-row pages have no total-entry ceiling. Search covers stored filename/title metadata (literal percent/underscore; ASCII case-insensitive); it does not inspect media bytes or implement Unicode case/accent folding. Queries run through Room's executor;250ms debounce/latest-query cancellation prevents typing from synchronously loading the full Library. Large scans and high offsets still cost SQL work; no hard latency claim without measurements.50-row mapping/visible access checks remain bounded. New query/page survives supported saved-task recreation, not a fresh force-stop promise; Library/sort persist as before.

Queue selection retains insertion order and hidden selections across search/page/sort; explicit removal drops the removed ID. Selection remains capped by existing100-item session-queue policy. Search never narrows or replaces the active playback queue. Library removal/relink actions and playback source checks stay in their existing contracts; no original file deletion or unauthorized provider conversion.

New test fixtures seed metadata only in isolated instrumented app databases; aliases reference one real WAV to verify rendering/playback without copying125files. This is not a claim to import125real documents in that UI test. Existing actual SAF import/grant/recovery regressions remain required. Empty/literal/rapid-query tests retain meaningful assertions; failed or unrun jobs must remain labelled accordingly.

## Samsung checklist after a verified owner-signed update is delivered

1. Install as an update without uninstalling; confirm existing Library/sort/background preference remain.
2. With more than100imports, use Next page past item100, play a later item, return and use Previous page.
3. Search a filename (also a partial/mixed-case name), try a missing name, then Clear search. Check name/date/type sorting and real counts.
4. Select items on different pages and in filtered results; Play selected queue, then Previous/Next. Confirm selection order and all entries stay in Library.
5. Rotate/leave-return while browsing; check fullscreen, background audio and PiP still use the same player. Reopen the app and verify Library/sort remain.
6. At200%font and with TalkBack, find/search/clear/page/queue controls and a later item in portrait/landscape. Report clipped or unreachable controls and spoken labels.
7. Optional isolated copy: remove a later-page entry and relink a moved file; confirm the original file and unrelated entries survive. Existing calls/headphone/spoken-TalkBack/unreported recovery observations remain unverified until reported.

## Delivery blocker

The existing owner test signer was last verified in the retained environment; its current file availability cannot be checked while command execution is unavailable. Its provider status reports running/connected but execution tools still reject it as unavailable after a startup failure. No secrets or key contents were requested or printed. GitHub CI artifacts are isolated test builds, not in-place owner updates. Reconnect the same retained environment (do not replace/reset it) before running the existing fail-closed key guard, comparing certificates/version/checksum and publishing the clearly named owner APK. Never uninstall or clear data to work around this blocker.

## Files and handover

Production: `LibraryModels.kt` adds offset/page-size/matching count; `LibraryDao.kt` adds suspend bounded page/count/snapshot queries; `RoomLibraryRepository.kt` emits transactional/invalidation-driven windows; `AppViewModel.kt` owns cancellation, saved query/page, valid-page recovery and cross-window selection; `LibraryScreen.kt` adds labelled search/clear/page actions and real match states. Gradle changes version only; owner verifier changes expected version only. Workflow changes upgrade baseline/labels and includes schema drift in its existing regeneration gate. Three new test classes and affected architecture/testing/status/progress/version/report documentation accompany the change.

No database migration is required; exportedv1 schema/blob, builder/corruption policy, DataStore implementation, manifest, dependencies and wrapper are unchanged. No native playback/platform code is modified. All66 requirement definitions retain the same blob. The separate post-merge housekeeping in PR17 is deliberately not copied into this branch; old baseline paragraphs in older handover material are historical. To inspect/build this feature, clone the existing repository and check out `codex/ypt019-library-search`, recording HEAD and dirty status, then use [setup/build](../../developer-handover.md), [test commands](../../testing-and-support.md) and the [current architecture](../../architecture.md). A clean unsigned build on an independent Cloud executor is not claimed. Never create a replacement key in the owner's signing environment.

The next action for delivery is restoring access to the same Cloud environment, checking saved files first, checking only existing-key availability, using the existing fail-closed build guard, then running `scripts/verify-owner-apk.py` on the produced code15 APK. Compare actual certificate/package/version/checksum, label with the source commit, publish a test release only after those checks, and update this report/PR with the real filename and link. No new functional implementation, merge or Play submission is needed to finish that delivery.
