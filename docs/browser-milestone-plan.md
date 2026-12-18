# Proposed first browser milestone

**Later owner approval:** limited implementation is now authorized; URL entry is explicitly included. This document remains the proposal/audit checkpoint. [Actual Phase03.17 scope and results](phase-03-17-browser-pilot.md) supersede its pending-approval statements without claiming universal provider support.

**PLANNED — review before application changes.** This proposal follows the [provider audit](browser-provider-feasibility.md) and [requirements amendment](requirements.md#7-multi-provider-browser-amendment--owner-requested-2026-12-18). It is not authorization to publish, change the package/signing key, merge PRs, purchase accounts or use restricted provider features.

## Goal and visible result

Keep Home, Downloads, Library and Settings. Replace only Home's planned-only online card with the four named provider shortcuts plus a persistent **Add website** workflow. Twitter/X has no preset or integration. Preserve the existing local player and all Library/playlist/collection/history controls.

The first implementation should be a **browser foundation with a controlled ad-filter pilot**, not just more placeholder cards and not a universal social-media downloader. A user can add/edit/remove an HTTPS shortcut, open a real page, see its actual origin, navigate Back/Forward/reload/close, enable/disable the pilot filter on eligible sites and use a site exception when a page breaks. The app clearly says **Filtering is unavailable in the external browser** on a Custom Tab fallback. No “ad-free YouTube” or universal login/media promise.

Start provider destinations in the documented official-app/Custom Tab route. Test general browser rendering/filtering on owned or explicitly permitted content in an app-owned WebView. Enable any provider-specific embedded route only after its terms, wrapper permission, authentication, engine support and runtime gates pass. Since the provider sites are third-party, their availability inside the app's own filtered WebView remains a decision gate, not a promised first-delivery feature. This trade-off must be approved if provider filtering is non-negotiable.

## Architecture and proposed files

These names describe future responsibilities, not files claimed to exist today.

| Area / proposed path under the existing package | Responsibility |
|---|---|
| `domain/browser/BrowserShortcut.kt`, `BrowserCapability.kt` | Typed HTTPS navigation target, provider identity, capability decisions/reasons/evidence; never a `MediaSource` or implied authorization |
| `domain/browser/BrowserShortcutRepository.kt`, `BrowserPolicy.kt` | Shortcut CRUD/deduplication/observation and capability/source policy; no Android WebView in domain |
| `data/local/browser/BrowserShortcutEntity.kt`, `BrowserShortcutDao.kt`, repository implementation | Persistent title/URL/order metadata only. Prefer an additive Room v2 shortcut table with explicit v1→v2 migration and complete old-data tests; no schema change in this audit |
| Existing preferences repository | Separate filter-enabled/site-exception preferences and clearly scoped website-data controls; keep local background/history/sort keys intact |
| `ui/browser/BrowserHomeScreen.kt`, `BrowserViewModel.kt`, `BrowserScreen.kt` | Provider hub, manual editor, state/error/retry/origin/navigation/accessible actions; saved bounded route/navigation metadata, no tokens in SavedStateHandle |
| `platform/browser/SecureWebViewHost.kt`, `BrowserNavigator.kt` | Activity/window-owned WebView, validated scheme/host navigation, WebView engine/version diagnostics, SSL cancellation, renderer-failure handling; Custom Tab/official-app fallback |
| `platform/browser/RequestFilter.kt` | Bounded immutable rule snapshot off the UI thread, permitted-origin exceptions, provider/embed/auth exclusions; thread-safe counters without URL/body/credential logs |
| `platform/browser/WebsiteSessionController.kt` | Explicit browser-engine-managed session persistence/clearing. Cookie jar is not magically per WebView; if clear affects all app WebViews, label it **Clear all website data**. No cookie/token copy to/from external browsers |
| Existing AppContainer/Home navigation | Manual DI and route integration; preserve single native player/service and its view ownership. Keep website and local history separate; do not change native history behavior |
| `docs/` and isolated test fixtures | Current architecture/setup/security/privacy/format/release instructions and actual result receipts; no credential-bearing traces |

Do not instantiate an app-global WebView holding an Activity. Do not copy the existing Media3 player for each provider. MainActivity currently owns native fullscreen/PiP/foreground coordination; adding a new Activity or route must not falsely report that playback left the app or break that surface lifetime. Select the smallest route integration after inspecting those owners and test it first. Web/native audio ownership must be explicit before enabling website media: native background preference is not permission for a second concurrent website player. No provider stream interception or hidden WebView service.

## Dependencies and prerequisites

- Keep the verified Gradle/AGP/Kotlin/SDK stack and minSdk. No version bump is selected during this audit.
- Framework WebView plus feature-detected AndroidX WebKit, and AndroidX Browser for Custom Tabs where needed. Compare current stable versions against minSdk/toolchain before adoption; no unnecessary browser engine or social SDK bundle.
- No Meta/TikTok SDK, API key, backend or OAuth client is required for opening a public site in the official browser. Do not add account authorization solely to pretend website cookies transferred. Add registered SDK/account/API integrations only for an actual approved API feature.
- TikTok's documented token exchange needs a confidential backend; professional Instagram flows need their documented business/redirect/backend setup. These require future owner setup, not secrets in chat or the APK.
- Choose filtering rule format/library only after license, performance and update review. A small maintained declarative ruleset may be enough for the pilot. Do not assume an EasyList-like subscription and an arbitrary filter engine have the same license. No remotely downloaded executable filtering scripts.
- Any future `INTERNET` manifest permission and network policy are explicit reviewed changes. No VPN/root/AccessibilityService, broad storage, overlay or extra device permission for filtering. Safe Browsing must not be disabled to make a test pass.
- Cloud/Actions provider test access, an isolated device/emulator with known WebView version, owned HTTPS fixtures and a supported modern browser. Android 9 remains a local-media compatibility target; secure account browsing on an unsupported engine is a separate unresolved gate.

## Implementation order and stop gates

1. **Approve scope/conflicts:** accept unfiltered official-browser sign-in/handoff and YouTube exclusions; decide legacy-engine browsing support. Do not imply that first-milestone filtering works on every provider.
2. **Compatibility/security spike:** on an isolated development branch verify Browser/WebKit versions, build, real origin display, HTTPS errors, Back/close, safe external intents and current engine diagnostics. No changes to native data or signing. Failures must be diagnosed before expanding scope.
3. **Persistent shortcuts:** implement CRUD and duplicate handling with additive migration if Room is used. Test populated v1 migration and all Library/playlist/collection/history tables/URI grants/preferences; keep the old database on failures. Add no fabricated media entries.
4. **Actual browsing and navigation:** open owned/permitted HTTPS pages with accessibility, renderer loss, rotation/recreation and supported external login return. Do not persist page bodies, passwords, callback codes or sensitive query strings in debug evidence.
5. **Filter pilot, highest feature priority:** working toggle/site exception, deterministic allow/block behavior on controlled ads/content/login/media, bad-rule handling, worker/redirect/blob limitations. Inspect actual visible results, request counts and latency; log measured limits rather than promise all ads are gone.
6. **Provider gates separately:** perform the matrix below for Facebook, Instagram, YouTube and TikTok. Auth success, filtering success and policy compatibility are distinct. Keep official fallback if a gate is blocked, and never widen a capability from one provider to another.
7. **Regressions and review delivery:** run affected JVM/native checks first, then required local regressions on API 28/36/37 with supported engine details. Verify upgrade retention and actual return/task/player ownership. Deliver a higher-version APK signed with the existing test key, source/checksum/cert receipt and short Samsung checklist in an unmerged PR. No automatic merge/publication.

Website download/background/PiP implementation is a subsequent milestone after the browser/sign-in/filter gates. The first pilot must not attach arbitrary website audio to LocalMediaService. Preserve existing native capabilities throughout.

## Representative verification matrix

No cases in this table have executed in the app yet. Use a current supported modern engine plus Android 9 legacy compatibility measurements; record Android, browser/WebView package/version, provider, account type, region/entitlement and app source. Avoid asserting that one test account represents every provider's users.

| Check | Setup / meaningful assertion | Current status |
|---|---|---|
| Provider browsing, each of 4 | Public landing and public video, navigation/error/cancel/native-app link, truthful origin; no unsupported UA spoofing | **BLOCKED/UNRUN**; only pre-origin Cloud reachability denial was observed |
| Website login, each of 4 | Authorized test account performs real supported login/2FA/consent; sign-out, cancellation, challenge, rotation/restart; never store credentials in reports | **UNRUN**; no current browser integration/test account session |
| API authorization, each of 4 where needed | Correct account type, registered client and redirect; success/deny/state mismatch/replayed callback; same app task and native player after return. API token must not count as website login | **UNRUN**; client/domain/backend/provider approval prerequisites not configured |
| Filtering, each of 4 | Filter off/on/site exception, normal content/player/login still works, visible sponsored content measured, forbidden provider contexts excluded | **UNRUN**; YouTube filter is prohibited for the current API/embedded scope |
| Provider download, each of 4 | Only official eligible own/creator-authorized action; denied/private/copyright case remains denied; resulting legitimate file can be imported normally | **UNRUN**; no arbitrary download feature permitted |
| Background, each of 4 | First confirm permission/entitlement, then real Home/lock, audio focus, call/headphone, notification Stop and no duplicate audio; unsupported state honest | **UNRUN**, not inferred from local background success |
| PiP, each of 4 | First confirm provider/engine eligibility, then playing/paused enter/expand/close, aspect/state/position and background off/on; same owner/task | **UNRUN**, not inferred from local PiP success |
| Manual permitted HTTPS website | Browse/login/declared direct download/eligible media/filter tests on controlled content, rights and engine scope stated | **UNRUN**; website capability is site-specific |
| Filter edge fixtures | Allowed content versus blocked synthetic ads, same-host content+ads, redirects, worker/cache, blob/MSE, invalid list/large list and bounded work. Assert unsupported paths remain described, not falsely “blocked” | **PLANNED** |
| Navigation/security | Unsafe schemes/userinfo/intent injection/SSL error rejected; no native bridge/cookie capture, Safe Browsing retained; offline/renderer failure does not reset Library | **PLANNED** |
| Native regression/upgrade | Import/relink/remove/search, playlists/collections/history, queue selection/advance, fullscreen/rotation, background/PiP, preferences and retained grants after signed update | Existing CI #100 evidence retained; **new browser integration tests UNRUN** |
| Accessibility/OEM | TalkBack origin/actions/errors, 48dp, 200% portrait/landscape, Samsung launch/Back/external-return; supported engine checked separately | **UNRUN** for browser; existing scoped local owner reports stay separate |

## Acceptance and delivery gate

The first milestone is acceptable only when shortcuts genuinely persist/open, eligible filtering visibly works with documented limits and recovery, security/navigation/accessibility checks execute, and required local regressions/upgrade tests pass. Unsupported sign-in/provider media must use clear fallbacks and reasons. A filter that only increments a counter, a mock login, a 200 response, compiled tests or a screenshot of a public page is insufficient.

There must be no destructive migration, native data loss, key replacement, duplicate player/task or false cross-surface login claim. Maintain an explicit provider capability matrix and failed/blocked/unrun evidence. A docs-only change has no APK/version bump. Application implementation starts only after the owner reviews this proposal; the next APK would use a code above the actual installed test build and the existing test signer. Production signing and a Play upload remain separate approvals.
