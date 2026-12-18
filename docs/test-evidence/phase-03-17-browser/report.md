# Phase03.17 browser pilot — verification in progress

Version20/name0.0.21-phase03.17; baseline PR24/0ef6705 includes unmerged PR22/23. No merge/publication is authorized. Owner Samsung20 checks are UNVERIFIED.

- Dependency-only guarded Cloud assembly **passed**,10m12s, WebKit1.18.0/Browser1.10.0. No tests executed in that gate.
- First feature compile **FAILED**: unresolved AtomicReference import plus cascading type errors; JVM/native/lint UNRUN.
- Second feature compile **FAILED**: WebView.apply receiver's top:Int shadows the page-origin AtomicReference; JVM/native/lint UNRUN. Rename preserves policy/behavior. Original logs retained.
- Corrected preliminary Cloud build passed131 JVM tests and assembly/lint; hardened9844d8d build passed131JVM, lint0errors21warnings and compiled10new native cases. Raw reports are retained in cloud-first-success/cloud-hardened-success. Compilation is not native runtime execution.
- CI101 was cancelled/superseded, not a completed native pass. CI102 at5ae5804 FAILED: API28 executed10 with6pass/4fail; API36/37 each10 with5pass/5fail,0errors/skips. Full build/JVM/regressions/upgrade/restart were SKIPPED/UNRUN. [Raw failed evidence](ci102-failed/artifacts.json).
- Failures: all platforms WebView viewport not measured, synthetic sponsor not restored after exception, and two invalid dialog-footer scroll actions; modern platforms additionally caught disabled navigation before history readiness. The actual old/new diagnostic comparison and corrections are pending. Owner assembly succeeded but that APK is WITHHELD, not a verified delivery.
- Current correction uses actual inset-adjusted constraints and explicit WebView layout params, cache invalidation when applying a saved exception, and visited-history state updates. Test footer actions now require displayed/enabled; navigation waits actual history readiness and preserves enabled assertions. Synthetic filtering now requires an actual intercepted-request count, not just an image error. Native diagnostic screenshots/viewport metadata and same-emulator old-source controls are added; no required assertion/time budget is disabled.
- Cloud has no KVM; focused Android/real WebView checks, actual signed v19→20/replacement/restart retention and all native regressions must execute in Actions.
- Controlled pages are synthetic tests, not live-provider ad removal. Actual fixture MP4:H.264/AAC,256×144,30s, SHA256301b53ba419dcefe088ff4179229145ed773d41bfaabf670be7b0684c88be7ce.
- Android9 remote URLs are external-gated because current Google WebView updates ended for that OS; controlled content remains available. Modern public HTTPS example.com is a separate required smoke case. No provider login/account or modified-feed support is asserted.

[Scope/data/restoration/security limitations](../../phase-03-17-browser-pilot.md). Existing media Roomv1/schema/app_preferences/backup/package/key are retained. Browser state has its own DataStore; no SQL migration/destructive recovery. No new code is approved for provider-specific extraction/ad/player modifications, web background/fullscreen/PiP or production signing.


## CI103 failed diagnostic checkpoint — not a delivery

Source16798fb: corrected Cloud assembly/test-compile/lint PASS (6m23s,0errors20warnings), with unchanged JVM inputs reusing131 prior passes. API28 focused10executed/8pass/2fail; API36/37 each10/7pass/3fail,0errors/skips. Broad build/JVM/full regression/upgrade/restart remain SKIPPED/UNRUN. Same-emulator API37 CI102 application with corrected footer/navigation assertions executed4/1pass/3fail; these diagnostic failures are not current gates. [Raw results/screenshots](ci103-failed/artifacts.json).

The screenshot and dimensions prove the video failure observed a WebView with0×0size, attached=false/shown=false and DOM/video metadata ready, while Compose still showed Browser home. Filter-off evidence shows saved preference disabled=true but prior interception count/image result still present. The sleep-only real-time polling helper did not drive Compose's test clock/LaunchedEffect; this explains why native Compose actions later attached the same WebView. Earlier layout/cache/history hardening alone did not fix the cases and is not established as their cause.

Test correction: use the existing Compose waitUntil pattern at the original25s budget; explicitly await an idle, shown/attached page before DOM actions. Preserve positive request-counter, restored-image/ordinary-content, displayed/enabled navigation, measured viewport, real gesture/video progression and pause-on-Home assertions. Compile passes (1m11s); runtime confirmation against the old/current applications is PENDING. No blind retry, timeout extension, disabled test or APK delivery.


## CI104 — synchronization evidence and distinct remaining issues

Source09611a6: API28 **10/10PASS**. API37 old/current now pass video/filter/large-font; old control4/3pass/1navigationfail, current10/9pass/1navigationfail,0errors/skips. This before/after on unchanged old production supports the Compose-clock diagnosis. Navigation used synthetic script anchor.click without user activation; Chromium officially applies its history manipulation intervention to WebView Back/Forward. Correct tests to use a real tap, keeping Back/Forward/AndroidBack assertions and adding actual typed-URL/Open-button and Home→Browser coverage. Do not bypass the intervention with scripted history.go or change security settings. [Official reference](chromium-history-research.json), [raw104](ci104-checkpoint/artifacts.json).

API36 **ABORTED / NOT PASS**:3repository cases completed/pass; video case started without a final result,6later cases unrun. adb exited255; subsequent collection said no devices/emulators, logcat empty. No final completion/XML or emulator fatal tail. Exact host/emulator/transport cause remains unknown, not relabeled a test assertion or claimed fixed by retry. New continuous logs/host-memory/kernel/process evidence will survive another loss; decoder flags and required assertions remain unchanged. Broad regression/upgrade/restart gates are SKIPPED/UNRUN.

Separate inspected application correction: Browser must pause native playWhenReady intent even when isPlaying=false during idle/preparation. The new regression enables local background, retains the same queue/item/position, verifies the actual Home Browser entry and a deterministic pending-play intent. API37 old-source control is extended to5cases to establish this narrow guard's cause. App/test assembly and lint pass0errors20warnings (5m17); stronger gesture test compilation passes1m25. Runtime is PENDING; no owner APK is delivered. Original package/data/key and all native engine code remain intact.


## CI105 — causal controls pass; API36 emulator path remains blocked

Sourcea3812d9: current focused **10/10PASS on28 and37**,0failures/errors/skips. On the same37emulator, unchanged5ae5804 application with the same corrected tests executes5:4pass and only1failure, “Browser must pause pending native play intent with background enabled.” Real trusted navigation, video, filtering and200%font pass against that old source. This supports distinct test-clock/trusted-gesture corrections, and deterministically demonstrates the separate native play-intent handoff app defect corrected in current source. No meaningful assertion was disabled. [Raw evidence](ci105-checkpoint/artifacts.json).

API36 again loses the whole emulator at WebView video startup:3repository passes,1started/aborted video case,6later cases unrun. adb255, missing host emulator process/device, no final completion; partial3case XML is not a passing run. Continuous logs survive; memory10GB available before/14.5GB after and no kernel OOM/segfault event do not establish a specific crash cause. Host Goldfish hardware decode is present; exact fault attribution remains uncertain. Broad regression/update/restart jobs remain SKIPPED/UNRUN.

Next verification changes **only CI emulator36** to the already supported -feature -HardwareDecoder configuration used on37. Android software decoding remains real; app/phone decoders and all playback/image/history/native assertions remain unchanged. Verify the actual host-codec property and runtime results. This is an emulator workaround experiment, not proof that the failed hardware-emulator path is fixed or that physical36decoders passed. Owner APK remains WITHHELD pending required results; guarded assembly succeeded42s with unchanged tasks, not a new test execution.
