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
