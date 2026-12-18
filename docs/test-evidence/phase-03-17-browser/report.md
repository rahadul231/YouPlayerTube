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
