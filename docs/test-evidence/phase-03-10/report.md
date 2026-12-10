# Phase 03.10 — multiple-file import verification

Owner approval: 2026-12-10 (Asia/Dhaka). Report completed 2026-12-11 (Asia/Dhaka). [PR #12](https://github.com/rahadul231/YouPlayerTube/pull/12), branch `codex/multiple-file-import`, remains unmerged and depends on unmerged PR #11 and its prerequisites. **Import acceptance is tested; full modern-Android player regression acceptance is BLOCKED. Do not describe the overall CI runs as passing.**

Delivered application source: `17671e0f08ec7e0f9a43cf3755e2e398dfa0ca07`. Later commits preserve trial evidence, remove ineffective decoder changes and finalize reports. The final app/test tree is byte-identical to 17671e; original player/service/queue/PiP code is byte-identical to the Phase 03.9 base 823851b. Existing generated Phase 03.9 evidence remains unchanged. No completed import work was restarted.

## IMPLEMENTED

Library Import uses Android OpenMultipleDocuments/ACTION_OPEN_DOCUMENT with ALLOW_MULTIPLE: select one or several documents and confirm once. Locate/relink keeps its separate OpenDocument launcher. Broad MIME selection is validated through actual readable media tracks; extensions are not trusted. No media records are fabricated and no original files are copied/deleted.

LocalMediaImporter.importMany sequences independent existing import mutations. Each valid document retains its own persistent read grant and commits its own Room write. An existing source refreshes one entry, preserving ID/creation time; repeated identical selections are processed once. A failed document/write does not discard earlier successes or existing rows/grants. Only newly acquired unused access is rolled back on failure. Exact URI identity is the duplicate boundary; aliases are not universally content-deduplicated.

AppViewModel owns busy state, progress, summary and per-document results. The scrollable results dialog identifies imported/existing/failed files, provides explanations, headings and a 48dp Close target. Failed name lookup uses a selection ordinal rather than private URI text. Single-file messages/cancel still work. Import does not modify the queue, player fields, selection, sort or background preference.

Changed production files: domain/LocalMediaImport.kt; platform/AndroidDocumentAccess.kt; ui/AppViewModel.kt, YouPlayerTubeApp.kt, LibraryScreen.kt; new ui/ImportResultsDialog.kt; app/build.gradle.kts(code 11/name0.0.12-phase03.10). Tests add MultipleImportTest and MultipleImportAndroidTest; test-only recovery providers/upgrade fixtures support actual mixed media/grants. verify-owner-apk.py checks the original public certificate/package/code 11. Workflow upgrade baseline is actual version 10/source 823851b. No dependency, toolchain, Room v1 schema, permission, backup policy, app ID or signing configuration change.

## Actual shipping-source results

| Check | Evidence/source/job | Result |
|---|---|---|
| Guarded Cloud build |17671e; cloud-build.txt | App/test APKs assembled; BUILD SUCCESSFUL 1m 13s |
| Cloud JVM | jvm/ |81 executed;0 failures/errors/skips |
| Cloud lint | lint.xml |0 errors;12 warnings |
| Actions build/JVM/lint | [run 48606035743](https://github.com/rahadul231/YouPlayerTube/actions/runs/48606035743), attempt2/job 149374676498 | Passed 81 JVM, build/lint; whole run FAILED in other jobs |
| Android 9/API 28 full suite | Same run, attempt2/job 149374675603; android-api28-final.txt/xml |54 passed;0 failed/errors/skips |
| Android 9 upgrade/replacement | api28-upgrade-restoration.txt |4 checkpoints passed: v10 prepare, v11 upgrade verify, replacement prepare/verify |
| Android 9 restart checks | Same file |2 passed: Library restored after actual background process termination; force-stop/fresh launch starts Home |
| Android/API 36 full suite | Same run, attempt2/job 149374676413; android-api36-attempt2-failed.txt/xml |54 executed:53 passed,1 failed paused PiP close/reopen |
| Android/API 37.0 full suite | Same run, attempt1/job 149365100240; android-api37-attempt1-failed.txt/xml |54 executed:53 passed,1 failed paused PiP close/reopen |
| New multiple-import Android tests |4 cases within each of those suites | All 4 passed on each API 28/36/37; not extra cases added to54 |
| Modern upgrade/restart coverage | API 36 attempt2/API 37 attempt1 | Baseline prepare/upgrade verify passed; later replacement prepare/verify and both restart checks were UNRUN after failed suites |

Eight new unit cases cover three-file outcomes/progress, partial failure, duplicates/creation time, failed-write grant cleanup, failed-existing refresh, cancellation after a committed success, unchanged ViewModel player/selection/preferences and busy/cancel behavior. JVM ports are fakes and are distinct from Android execution.

Four new Android cases exercise the real app launcher/ClipData callback with a controlled external Activity result: three files(WAV/PCM, MP4/AVC+AAC, FLAC), actual Android persistent read grants/metadata, Room reopen/activity recreation, mixed existing/damaged/good named results at 200% landscape with 48dp Close, one Data URI/reimport/cancel, and an actual paused native queue retaining the same player/item/order/position/selection/preferences. **External picker selection gestures are substituted, not automated Samsung/DocumentsUI interaction.**

The 54-case suite retains existing DB/provider/source/recovery, palette/targets/focus/font/layout, format, background, fullscreen, PiP and queue regressions. Existing representative format checks run MP4/MKV(AVC/AAC), WebM(VP9/Opus), MP3(MPEG audio), M4A(AAC), WAV(PCM), Ogg(Vorbis), FLAC; damaged MP4 and WMV/ASF are expected extractor rejections. This is not universal codec/profile or Samsung hardware certification. No extractor/decoder dependency was added.

Upgrade checks use actual version 10 production source 823851b; only test fixtures/providers/manifest are refreshed. Version 10 imports three real documents with its original importer, then adb install-r verifies records/names/read grants/original readability, marker, sort and background setting. CI uses a consistent temporary key per job, separate from the owner signer. No emulator script accesses the owner's phone/data. JUnit totals, four checkpoint invocations and two restart outcomes are separate, not summed into one test count.

## FAILED / BLOCKED / rejected trials

The existing player's PiP close/reopen check reproducibly fails on modern emulators with native released-codec/decoder errors. New import tests pass, and the player implementation is unchanged in the delivered build. The exact device/framework cause is unresolved; it is not established as an emulator-only defect. Full modern-player acceptance and merge readiness remain blocked by this check. Samsung's earlier general PiP confirmation does not establish new close/reopen regression acceptance.

Run 48606035743 attempt1: buildjob 149365099524 and API 28job 149365100331 failed resolving existing Compose2.4.10 before compilation/tests(0 tests). API 36job 149365100141 ran 54/2 failures(PiP close policies); API 37job 149365100240 ran 54/1 failure. Both passed baseline preparation/upgrade verification; later replacement/restart checks were skipped. Attempt2 build/API 28 passed as above; API 36 ran 54/1 failure; API 37job 149374676760 again failed plugin resolution before compilation/tests. Toolchain pins were not changed.

Two out-of-scope decoder trials were investigated and excluded from delivery. [Run 48609531485](https://github.com/rahadul231/YouPlayerTube/actions/runs/48609531485)/source f1a2e76 tried synchronous codec scheduling: build/81 JVM/lint passed; API 36job 149377752573 ran 54/1 failure, API 37job 149377752715 ran 54/2 failures. [Run 48612410190](https://github.com/rahadul231/YouPlayerTube/actions/runs/48612410190)/source 0659263 tried Media3 video-codec recreation on surface changes: build/81 JVM/lint passed; API 36job 149388046005 and API 37job 149388046520 each ran 54/1 failure. All four new import tests passed throughout. Baseline prepare/upgrade verify passed; later replacement/restart steps were unrun after suite failures. Their raw/XML/causal errors and build evidence remain under *sync*/*surface* filenames. Neither trial is a verified fix or part of the delivered app.

After restoring the original player, app/test files match17671e exactly and player code matches823851b. Valid shipping-source results and its original Cloud APK are reused; no redundant rebuild/retest is claimed. Trial results and repeated tests are not summed into shipping counts. Compilation-only and skipped checks are never called passing execution.

## Owner update APK

`YouPlayerTube-0.0.12-phase03.10-v11-d69b0f47.apk` — package `com.youplayertube.app`, versionCode11 > previous delivered 10, name `0.0.12-phase03.10`. Application source 17671e. SHA256:

`d69b0f47115aa51af9973b26a39c3a6891115d1103ee34f731f0bad2312ac19c`

Public signer SHA256:

`1d752f8188831d8c46717f6ea0af00e4018d00b5ea7521f14cca31e59fb357c2`

Existing-key guard and APK certificate/package/version verification passed; the public certificate matches the previous owner v10 APK. APK DEX contains OpenMultipleDocuments, View import results, Select one or more and Phase03.10 UI; the actual launcher/Library flow executes in the instrumented tests. No private key/password is copied, displayed or uploaded. This remains TEST signing, not production signing. Actions APKs have another signer and must not replace this owner update. Unsuccessful trial APKs are outside the delivery folder. Install as an update; do not uninstall or clear storage.

## UNVERIFIED / retained limits

Samsung's actual multiple-selection/confirmation UI, new APK upgrade/data retention and batch results remain manual checks. Prior Samsung Already in Library/one-entry confirmation is separate evidence. Removal/relinking, TalkBack spoken order, calls and headphone disconnection remain unverified. Numeric UI/focus/target assertions do not establish spoken TalkBack output or independent screenshot pixel review.

The Activity ViewModel job/results survive supported configuration recreation. Task finish/process loss can interrupt remaining selections; completed rows/grants stay committed. No automatic pending-batch resume/import service is claimed. The existing first100 Library display cap and session-queue Stop/process/update lifetime remain unchanged; saved playlists are separate. Library records/preferences remain persistent. Provider grant limits or unsupported selection UI can cause per-file failures.

All 58 requirement definitions, original written visual/provider boundaries, four tabs, Room v1 and allowBackup=false are unchanged. Original artwork remains absent; branding, production signing, Play policy and unfinished release scope remain separate. No merge, purchase, key rotation or Play submission. See the milestone/INSTALL-AND-CHECK.md for Samsung steps. Modern PiP failure must be resolved/accepted explicitly before treating the complete release gate as passing.
