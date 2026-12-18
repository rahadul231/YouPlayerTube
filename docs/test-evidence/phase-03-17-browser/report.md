# Phase03.17 browser pilot — verification in progress

Version20/name0.0.21-phase03.17; baseline PR24/0ef6705 includes unmerged PR22/23. No merge/publication is authorized. Owner Samsung20 checks are UNVERIFIED.

- Dependency-only guarded Cloud assembly **passed**,10m12s, WebKit1.18.0/Browser1.10.0. No tests executed in that gate.
- First feature compile **FAILED**: unresolved AtomicReference import plus cascading type errors; JVM/native/lint UNRUN.
- Second feature compile **FAILED**: WebView.apply receiver's top:Int shadows the page-origin AtomicReference; JVM/native/lint UNRUN. Rename preserves policy/behavior. Original logs retained.
- Corrected app/JVM/test-APK/lint build is running. Compilation is not native runtime execution.
- Cloud has no KVM; focused Android/real WebView checks, actual signed v19→20/replacement/restart retention and all native regressions must execute in Actions.
- Controlled pages are synthetic tests, not live-provider ad removal. Actual fixture MP4:H.264/AAC,256×144,30s, SHA256301b53ba419dcefe088ff4179229145ed773d41bfaabf670be7b0684c88be7ce.
- Android9 remote URLs are external-gated because current Google WebView updates ended for that OS; controlled content remains available. Modern public HTTPS example.com is a separate required smoke case. No provider login/account or modified-feed support is asserted.

[Scope/data/restoration/security limitations](../../phase-03-17-browser-pilot.md). Existing media Roomv1/schema/app_preferences/backup/package/key are retained. Browser state has its own DataStore; no SQL migration/destructive recovery. No new code is approved for provider-specific extraction/ad/player modifications, web background/fullscreen/PiP or production signing.
