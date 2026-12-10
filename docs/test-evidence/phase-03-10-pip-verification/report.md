# PR12 — PiP lifecycle correction and final verification

**VERIFIED: all required current-version checks pass in CI69. PR12 is READY FOR REVIEW and remains unmerged; pr-ready.json records the transition after passing checks.** Samsung multiple import is physically confirmed separately in [samsung-confirmation.md](samsung-confirmation.md).

Application source: `c0def2f569d895aa906ea1e38de293e75b56936b`. Final test revision: `30f4b9c42dcb4b2f669584a2594f36028b6f68e2`; production files are byte-identical to c0def2f. Review version code 12/name `0.0.13-phase03.10.1`, package `com.youplayertube.app`, same owner test certificate. [CI69](https://github.com/rahadul231/YouPlayerTube/actions/runs/48660855477).

## Diagnosis

**The PiP failure is an application window/decoder-lifecycle integration defect exposed by modern Android teardown timing.** It is not evidence of an unreadable file, a reason to weaken the PiP assertions, or an established emulator-only defect. The old app retained paused preparation while its last window was disappearing and allowed the old PiP controller to continue handling player/window events during closure. Native codec operations then targeted a released/detached window resource, and normal error handling incorrectly presented the otherwise readable item as unavailable.

Controlled evidence uses the actual delivered v11 production source 18d9229 and the same focused original PiP test/fixture on each emulator, then upgrades that installation to12. Only diagnostics/fixtures change in the baseline. The v11 case passes on API 28 and reproduces the real error on API 36/37. API 36 trace reports ENODEV(-19), recoverable=false/transient=false after the window stops. Current code passes all original PiP cases and the stronger lifecycle/queue stress cases on each API in run68, with the same native codec selection and no assertion relaxation. API 36 uses goldfish decoding and API 37 uses its pre-existing AOSP software-decoder configuration. No new codec/emulator override was introduced to obtain a pass. Physical modern-device reproduction remains unverified; the precise framework-internal resource-reclamation mechanism is not claimed proven.

The first lifecycle fix b768eaa corrected the original paused case but the new rapid-close background-queue case caught another real released-codec error. c0def2f retires the closing window before app-requested finish starts destruction, synchronizes surface detachment and ignores late callbacks/parameter writes from that controller. The immediate-close test still has no entry-animation delay. This is a production lifecycle correction, not a modified success criterion.

A **separate test scrolling/synchronization defect** remained in run68's API 37 import-results check at 200% landscape: it waited only for process fontScale and scrolled a lazy item containing an error paragraph taller than the viewport, then asserted its heading visible. Test-only revision 30f4b9c waits for actual orientation/font configuration and measured landscape viewport, then scrolls the actual heading into view. Both original heading-display assertions and 48dp Close check remain; Close-visible and heading-bounds evidence are added. No production import UI/data code changed. Final CI69 passes that correction on all three APIs, with the actual heading bounds and fontScale2.0 recorded. This confirms a test scrolling/synchronization defect; production import UI was unchanged.

## Implemented behavior

- With background disabled, pause and stop preparation when invisible, retaining the same player, playlist/index and position. Prepare the same paused player on return. This is resource suspension, not the user Stop action; it does not clear the queue or Library.
- A finishing window retires its PiP callback owner and detaches video before destruction. Background-enabled audio remains in the same engine/service while offscreen video is disabled.
- Late events cannot re-enable/update a retired window. Normal rotation/recreation does not retire the shared playback session.
- A delayed Library lookup with background disabled does not prepare an invisible decoder graph.
- Explicit Stop still clears the session queue and removes notification; original files/Library entries remain.

Pinned Media3 stop/detach contract source URLs, retrieval hashes and excerpts are in media3-contracts.json. No dependency/toolchain, codec selection, manifest/permission, backup policy, Room schema, preference-key, app ID, provider-boundary or signing configuration change. All 58 requirement definitions/original written visual decisions remain.

## Gates and execution scope

| Gate | Actual evidence/status |
|---|---|
| Cloud application build | cloud-window-final-build.txt: successful 1m 39s; owner app/test APKs assembled |
| Cloud JVM | jvm-window-final/:81 executed results,0 failures/errors/skips |
| Cloud lint | lint-window-final.xml:0 errors/12 warnings |
| Test-only synchronization build | cloud-import-sync-build.txt: successful 57s; Android tests compile; unchanged app/JVM outputs reused |
| Run 68 current API 28 |56/56 passed,4 upgrade/replacement checkpoints and2 restart outcomes |
| Run 68 current API 36 |56/56 passed,4 checkpoints and2 restart outcomes |
| Run 68 current API 37 |55/56 passed; all PiP/window cases passed, import-results visibility case failed; later replacement/restarts unrun |
| Run 69 build/JVM/lint | job149561058395: passed 81 JVM, build/lint; ci69-build.txt |
| Run 69 current API 28 | job149561059053:56 passed,0 failures/errors/skips;4 checkpoints and2 restart outcomes passed |
| Run 69 current API 36 | job149561058909:56 passed,0 failures/errors/skips;4 checkpoints and2 restart outcomes passed |
| Run 69 current API 37.0 | job149561058918:56 passed,0 failures/errors/skips;4 checkpoints and2 restart outcomes passed |
| Run 69 v11 control | One complete diagnostic/API:API 28 passes1;API 36/37 each fail1. These remain baseline failures, not current-version passes |

All original PiP READY/error-free/video-dimension/player/item/playing-intent assertions remain. Close/reopen position checks are stronger. New actual-Android tests cover two Home/return cycles at paused7000ms with the same three-item native queue, and immediate PiP finish with continuing background audio/queue/notification, actual video return and explicit Stop. Existing delayed-lookup checks additionally require no prepared hidden decoder. Full56 cases retain import, grant/Room, recovery, accessibility/layout, formats, fullscreen, background, queue and native SystemUI expand checks. Direct Activity.finish() exercises valid app-driven closure; exact Samsung native X/swipe gestures remain a phone check.

The native document-picker result is controlled in import tests while actual app callbacks, Android grants, metadata, Room and UI run. Real Samsung file-selection gestures/import are separately owner-confirmed. Numeric accessibility assertions are not spoken TalkBack certification.

## Preserved failed/unrun history

Run 67/source b768eaa:81 JVM/build/lint pass. API 28 passes56+4 checkpoints+2 restart outcomes; API 36 passes55/56, failing the new rapid-close background queue test despite the original PiP cases passing. API 37 fails Compose2.4.10 resolution before compilation(0 Android execution). Baseline v11 diagnostic passes28/fails36. Later API 36 replacement/restarts were unrun. candidate1/baseline-diagnostic files preserve these outcomes.

Run 68/source c0def2f:81 JVM/build/lint pass; API 28/36 pass56+4+2; API 37 fails1/56 in results visibility, with all PiP/window tests passing. Baseline v11 passes28/fails36/37. API 37 later replacement/restarts were unrun. candidate2/baseline2 files preserve these outcomes. Earlier phase03.10 failures/rejected decoder trials remain unchanged in the adjacent historical evidence directory.

**Baseline diagnostic failures remain failed and are not added to current-version passes.** A complete diagnostic collection step is not a passing baseline test. JUnit totals, four upgrade/replacement invocations and two restart outcomes are reported separately. Compilation, skips, aborts and unrun checks are never passes. Final baseline/control results must remain distinct from the current56-case gates.

## Owner review update

`YouPlayerTube-0.0.13-phase03.10.1-v12-12ac7080.apk`, code 12 > delivered 11. Application source c0def2f; final tests 30f4b9c. SHA256:

`12ac7080660cdcc3924ec766f9be104e9b81168a4235b670858bf69ad2b40983`

Public certificate SHA256:

`1d752f8188831d8c46717f6ea0af00e4018d00b5ea7521f14cca31e59fb357c2`

Certificate/package/version verification passes, including direct comparison to the previous owner v11 APK. The existing-key guard prevents accidental key generation. No private key/password is displayed/copied/uploaded; no key rotation. Isolated Actions APKs use another signer and are not owner updates. The app/library schema/grants/preferences/backup policy are unchanged. Install the final review APK over the existing app; do not uninstall or clear storage. Session queues retain their existing Stop/process/update lifetime, separately from persistent Library/preferences.

## Samsung observation and next scope

Owner-confirmed multiple-file selection/import on SM-J415F/Android9 is physical evidence, not an automated test count. New v12 close/reopen/rapid-close regression remains manual until the owner reports it. Removal/relinking, spoken TalkBack, incoming calls and headphone/Bluetooth disconnection remain unverified. A short checklist accompanies delivery.

All required current-version checks are complete and passing. No tests were disabled; original failure/unrun records and baseline failures remain distinct. Final execution totals are machine-readable in final-execution-summary.json, with raw api*-final.txt, strict XML, and api*-final-checkpoints-traces.txt. Screenshot pixels/TalkBack speech are not independently verified by these numeric assertions. No merge or Play submission. Launcher branding follows verification, using the original project PDF and an owner-approved icon proposal before implementation. `YouPlayerTube_Visual_References_for_Claude.pdf` is named in saved visual QA but was not found in accessible workspace/repository/project search; reference location requested, no artwork invented or implemented.
