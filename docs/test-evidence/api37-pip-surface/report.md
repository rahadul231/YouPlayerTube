# Android17 PiP surface/resource investigation

Baseline: current main `9ff8406b9eee696147659e6232e92a05aed45285`, code15. Documentation-only PR19 at85ccd766 remains separate and unmerged; this branch starts at main, not PR19. Original66 requirements, package/signing/storage/provider boundaries remain unchanged.

## Verified starting evidence

CI82 attempt1 executes69API37 cases with1failure in `LocalVideoPipTest.closingPipWithBackgroundOffPausesAndReturnsSameItem`; later replacement/restart gates are unrun. An abandoned SurfaceView buffer queue triggers software AVC output error13/MediaCodec0x80000000 during PiP entry,817ms before the explicit finish request. The Released-state flush failure is secondary cleanup. The later one-leg successful retry is retained as non-reproduction, not a fix. [Prior complete evidence](https://github.com/rahadul231/YouPlayerTube/blob/85ccd766299180db2561ce9a88820a2cd9e9057d/docs/test-evidence/pr17-pr18-main-merge/report.md).

Code inspection finds `LocalPlayer` calls its video/AndroidView subtree from different normal versus fullscreen/PiP branches. That can dispose/recreate a PlayerView while retaining the same ExoPlayer, abandoning the old surface during a live mode change. This is a hypothesis to test causally, not yet a verified explanation of every native codec failure. Existing close/reopen assertions stay intact.

## Controlled focused experiment — PLANNED

Add two real Android view-ownership tests: same Activity/player/PlayerView/SurfaceView across PiP plus real SystemUI expansion, and normal/fullscreen changes with paused/playing position and intent checks. Log SurfaceHolder created/changed/destroyed callbacks and attached view IDs. Then run the two original background-off/on PiP close/reopen cases three times on one prepared isolated API37 emulator. This fixed schedule records all8case outcomes and exits failed if any group fails; it is not retry-until-green.

First run uses unchanged production main code15 plus test/workflow additions only. A resource-invariant failure is distinct from reproducing the exact native codec error; report both separately. Compile success alone is not executed-test evidence. If app ownership is confirmed faulty, repair the composition/surface lifetime, repeat focused checks, then run the full API28/36/37/JVM/lint/update/restoration regressions. Do not weaken error/frame/position/item/queue/background assertions.

Cloud command access and the previously existing owner signing file/guard are available; no key content/password is read or printed. Local Cloud has no KVM, so native execution uses Actions. A changed app will use a higher version with the same existing signer and fail-closed certificate verification before delivery. No data reset, key generation/rotation, PR merge, unrelated feature or Play publication.

Current status: new focused tests/workflow IMPLEMENTED. Cloud compileDebugAndroidTestKotlin succeeds (26tasks executed); this is compilation only. Baseline execution is pending. No test pass, root-cause fix or new APK delivery claimed at this checkpoint.


## Baseline result — Actions83

[Focused run83](https://github.com/rahadul231/YouPlayerTube/actions/runs/49798893748), exact diagnostic commit e9d51279cda12bdfc7b68069a03595b3db996a8d with unchanged main production files, completed FAILED as expected for a detected ownership defect. Eight executions/four unique cases: both new ownership checks fail, all six original background-off/on close/reopen executions pass,0errors/skips. PiP view identity changes17124038→236757216; fullscreen54147410→70123267. Actual callback trace includes old SurfaceView destruction and0x0 measurement. [Machine-readable cases](ci83-baseline-results.json), [trace](ci83-surface-trace.txt). The native AVC error itself did not repeat here. Compilation success earlier was not counted as execution.

## Application correction under verification

LocalPlayer now has one fixed root/Column/video call site for all modes, rather than creating a different AndroidView branch. Only chrome becomes an overlay. When the window is shorter than192dp (48header+96footer+48minimum video), overlays prevent normal chrome squeezing the video to0height before the PiP-mode callback reaches Compose. This scopes a PlayerView to its actual Activity window, not a globally cached View/context, and leaves normal disposal on close intact. No decoder factory, player retry/error assertions, audio service, queue logic or media data is changed. This corrects a deterministic app surface-lifetime flaw; whether every possible API37 native error shares that cause remains uncertain until controlled fixed runs and regressions.

Version16/name0.0.17-phase03.13 is prepared with existing owner verifier/certificate requirement. CI focused checks must finish first; the complete existing build/JVM/API28/36/37/upgrade/restart gates then run automatically on this investigation PR. Other main/PR workflows retain the normal complete checks. No assertions are disabled or failed checks relabelled. Fixed-code tests and review APK are still pending. Cloud provider is offline at this checkpoint, so source edits use the GitHub API while the original local work and signing key remain preserved; no key material is requested or substituted.
