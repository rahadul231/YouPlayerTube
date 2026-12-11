# Phase 03.10.2 — fullscreen orientation verification

Date: 2026-12-11, Asia/Dhaka. **IMPLEMENTED / AUTOMATED CHECKS PASSED; Samsung confirms portrait/landscape orientation; other phone checks remain UNVERIFIED.** [PR #13](https://github.com/rahadul231/YouPlayerTube/pull/13) is stacked on unmerged PR #12; no merge or branding work is authorized by this report.

Application source: `a9da95df54ef7342d6d8977c4ae7eee23e79bcee`.
Final test source: `567fcb0e63150667659ce1e65b41b439e5f7c322` (test-only fixes; application sources are identical).
[Actions #73](https://github.com/rahadul231/YouPlayerTube/actions/runs/48812628795) completed successfully with all four jobs passing at the final test source. Later evidence/documentation commits do not change app or test code.

## Result and implementation

Explicit fullscreen selects the displayed video's axis, independent of the Android auto-rotate preference. Wide output requests SENSOR_LANDSCAPE; tall output requests SENSOR_PORTRAIT; square output uses LOCKED to retain the current physical orientation. Unknown dimensions wait for real output. Pixel aspect ratio is included, with a 0.1% square tolerance for ratio rounding.

Media3 1.8.0 VideoSize already accounts for decoder-applied rotation, including swapping width/height and inverting pixel ratio for 90°/270°. Applying Format.rotationDegrees again would choose the wrong axis. The pinned upstream renderer source excerpt and real MP4 display matrices are retained here.

FullscreenOrientationController owns only Activity.requestedOrientation. It saves the exact previous policy once and restores it on the fullscreen button, Back, Close player, PiP entry, hidden/finished windows and disposal. Saved activity state retains the prior policy across recreation. Failed PiP entry resumes the fullscreen policy; native expansion re-evaluates the current video. Queue output-size events re-evaluate the axis without replacing the player or queue.

Application code never writes global rotation settings. The isolated instrumentation helper alone changes and restores both emulator settings in finally. PlayerView FIT rendering, overlay behavior and playback ownership are unchanged. No data schema, preference key, backup, permission, package, dependency or signing configuration change. All 58 requirement definitions and original written ten-screen/provider boundaries are preserved (hash/diff evidence attached). Launcher branding remains deferred until owner verification.

## Actual executed results

| Environment / check | Actual result |
|---|---|
| Cloud wrapper build, debug APK, Android test APK | SUCCESS; JDK 17 / Gradle 9.6 / existing toolchain |
| Cloud JVM tests | 88 executed; 0 failures, errors or skips; individual XML retained |
| Cloud lint | 0 errors, 12 warnings; raw report retained |
| Actions #73 build / JVM / lint | SUCCESS; explicitly reports 88 executed unit tests |
| API 28, Android 9 | 61 Android cases; 0 failures, errors or skips |
| API 36 | 61 Android cases; 0 failures, errors or skips |
| API 37 | 61 Android cases; 0 failures, errors or skips |
| Upgrade / replacement, each API | 4 sequenced checkpoints: v12 prepare → v13 verify, then current prepare → package replace → verify; no uninstall |
| Restart, each API | 2 explicit outcomes: real background process termination restores Library; force-stop/fresh launch starts Home |

Five new Android methods each complete both auto-rotate OFF and ON: 10 completed mode loops per API. Strict collection checks raw runner status events, exactly 61 cases, the five new methods, all 10 loop completions, four upgrade checkpoints and both restart messages. No failed/unrun check is counted passing. Android-test compilation alone was never reported as execution. Cloud has no /dev/kvm; actual Android execution occurred in Actions.

Coverage includes wide/portrait/square fullscreen, rotation metadata, FIT frame aspect, hidden/shown overlays with unchanged frame dimensions, real seek controls, same player/item/position/play intent, exact prior-policy restoration via button/Back/Close/recreation/UNSPECIFIED, denied PiP entry and real SystemUI expansion into the same task/player. Mixed fullscreen queue transitions wide → portrait → square → rotated landscape retain paused intent and native order. Existing import/duplicates/grants, Room/recovery, background notification/Stop, audio focus/noisy-event, queue/completion, native PiP close/reopen and small-landscape 200% layout assertions remain executed. Numeric accessibility assertions are not spoken TalkBack certification.

## New representative orientation media actually exercised

All five fixtures are synthetic MP4, AVC/H.264 constrained-baseline video, AAC-LC mono 44.1 kHz audio. No additional decoder/extractor dependency was introduced. Raw ffprobe output and fixture hashes are retained.

| File | Encoded size / display matrix | Asserted displayed shape / aspect | Actual Android result |
|---|---|---|---|
| clip-wide.mp4 | 256×144 / no rotation | Landscape, 16:9 | Passed API 28/36/37, auto-rotate off/on |
| clip-portrait.mp4 | 144×256 / no rotation | Portrait, 9:16 | Passed API 28/36/37, off/on |
| orientation-square.mp4 | 128×128 / no rotation | Square, 1:1; retains current axis | Passed API 28/36/37, off/on; both entry axes |
| orientation-rot90.mp4 | 256×144 / +90° matrix | Portrait, 9:16 | Passed API 28/36/37, off/on |
| orientation-rot270.mp4 | 144×256 / −90° (270°) matrix | Landscape, 16:9 | Passed API 28/36/37, off/on |

FFmpeg display-matrix angle and Media3 normalized Format.rotationDegrees use opposite angle conventions in these fixtures (270° and 90°, respectively). Tests assert actual output aspect and requested axis, never a second metadata rotation. Other containers/codecs are unchanged; this milestone makes no new WMV/ASF or universal codec-support claim.

## Earlier failures and investigation

CI #70 was cancelled during compilation after test review changes. CI #72 was superseded/cancelled; neither is a passing gate. Their job snapshots are retained.

CI #71 build job failed resolving the unchanged Compose plugin 2.4.10 before compilation/tests: zero JVM tests ran there. Real suites executed 61 cases each: API 28/36 had 4 failures; API 37 had 5. Baseline two upgrade checkpoints passed per API; later package-replacement/restart checks were UNRUN after suite failure.

Four new-test failures came from fixture setup opening the engine without attaching the record to UI state, leaving no PlayerView/output surface for the asserted geometry. Tests now attach the fixture to the actual player UI and isolate sessions between rotation settings. Overlay tests also wait for the requested rotation before comparing frame bounds, and Close uses its actual accessibility label. Assertions were preserved; production source did not change for these corrections.

The additional API 37 failure was a codec surface-detach timeout during normal, non-fullscreen PiP entry before finish. It did not recur in the final full suite on unchanged application code. The exact cause of that isolated timeout is **not established** as application, emulator or test-resource contamination; the earlier failure remains in the recorded counts; the final passing run does not establish its root cause. Final native PiP close/reopen, rapid finish, background and orientation/PiP checks all passed without weakening assertions or changing codec selection. Exact Samsung native gestures remain manual checks.

## Owner-signed update and evidence

Filename: `YouPlayerTube-0.0.14-phase03.10.2-v13-e7b24a5b.apk`.
Package: com.youplayertube.app; code 13 > delivered 12; name 0.0.14-phase03.10.2; minSdk 26.
APK SHA-256: `e7b24a5b1e8b2807dc5ddaf78cde1c1f2a2ec06c58a52bb0a2d9adb44f100300`.
Public signer SHA-256: `1d752f8188831d8c46717f6ea0af00e4018d00b5ea7521f14cca31e59fb357c2`.

The actual delivered v12 and v13 APK certificates were compared and match. The APK was read back with apksigner/aapt and its DEX contains the new controller, classifier and saved-policy key. No private keystore/password was displayed, copied or uploaded. Actions uses isolated CI keys; its debug artifact is verification output, not the owner update. The Cloud-built owner APK is delivered separately. No production signing or Play-readiness claim.

## Samsung checks (UNVERIFIED for this update)

1. Install code13 in place using Update. Never uninstall or clear storage. Confirm existing imports, sort and background setting remain.
2. With auto-rotate OFF, explicitly enter fullscreen for wide, portrait and square videos. Wide must request landscape, portrait portrait, square keep the current axis. Black bars are normal FIT behavior. Repeat with auto-rotate ON.
3. Optionally import the supplied five synthetic clips together to check actual 90°/270° metadata. Toggle controls; seek/play/pause. Frame size must stay fixed and playback must not restart.
4. Exit through the fullscreen button, Back, Close player and PiP. Normal view resumes its previous orientation policy, which can follow physical orientation when auto-rotate is ON. Expand PiP: same item/position/state, one audio stream.
5. Test a mixed video queue, Previous/Next, background notification/Stop and reopening the app. Report any failed step and filename/version.

Owner screenshots show prior-build portrait fullscreen, landscape letterboxed in portrait, manual landscape fit and auto-rotate ON. They motivated this fix; they do not establish code13 acceptance. Earlier Samsung multiple-import, duplicate-import, transport, background-notification, generic PiP and overlay confirmations remain limited to their reported scope. Calls, real headphone disconnection, removal/relink and spoken TalkBack remain UNVERIFIED.

Limits: x86 emulator results do not replace Samsung/OEM/sensor testing. Some large-screen/multi-window system configurations can override app orientation requests; those are untested here. Branding and the original-PDF icon proposal remain deferred. No merge, signing rotation, purchase or Play submission.

## Subsequent Samsung confirmation — 2026-12-11

The owner now confirms fullscreen orientation works correctly for portrait and landscape videos. [Physical evidence and its limits](samsung-confirmation.md). This supersedes the pending label only for those two reported checks; no additional automated tests ran, and other unreported phone checks remain unverified. The previously delivered verification ZIP is a historical snapshot from before this confirmation. The owner now authorizes branding proposal, still requiring icon approval before implementation.
