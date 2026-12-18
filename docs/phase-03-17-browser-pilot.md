# Phase 03.17 — limited browser/filter pilot

Owner approval: 2026-12-18, after review of PR #24. This approval is for implementation of a limited pilot, not universal provider support, merging any PR, changing signing or publication.

Baseline: `0ef670529346ef3f4caa861807f2e10601d15ceb` (documentation PR #24), containing all unmerged PRs #22/#23. Package and original launcher are unchanged. Version code 20 / `0.0.21-phase03.17` is above delivered v19. [Current verification](test-evidence/phase-03-17-browser/report.md).

## Implemented scope, awaiting verification

- Home keeps all four native tabs and adds Browser & websites plus Facebook/Instagram/YouTube/TikTok shortcuts labeled **external, unfiltered**. No Twitter preset. URL entry is now explicitly approved, superseding the earlier no-address-bar decision and PR24's narrower shortcut-editor-only exception.
- Separate BrowserActivity hosts an Activity-owned WebView, a visible HTTPS URL/origin, Back/Forward/reload/stop/close, persistent website add/edit/remove and duplicate handling.
- Original small host/request rules target a few known ad domains. Filtering defaults on; each exact site host can be disabled as a saved exception, reloading that page. Blocked requests are counted; this is not a measurement that every visible ad disappeared. No cosmetic feed scripts, external blocklist engine, remote executable updates, TLS interception, VPN/root or AccessibilityService.
- Controlled in-APK HTTPS-origin pages demonstrate a synthetic sponsor image versus ordinary content, article navigation and a generated ordinary MP4 video. They are labeled tests, never invented Library media or real-provider evidence. The MP4 is copied byte-for-byte from the project's generated clip-wide fixture: SHA256 `301b53ba419dcefe088ff4179229145ed773d41bfaabf670be7b0684c88be7ce`; H.264/AAC, 256×144,30s.
- Provider/account domains and known OAuth paths are external-only; embedded provider subrequests are excluded/blocked from the pilot, not modified into an ad-free service. External routes show a confirmation and explain that our filter cannot control them. This milestone implements external website access, not an OAuth client, account sync, browser-cookie transfer or a fake signed-in account.
- Website downloads, new website background audio, website fullscreen and website PiP are not enabled. Web media is paused on leaving. Existing local playback/PiP/fullscreen/background/queues remain separate. Browser entry pauses active native playback, preserving its player/item/position/queue; return requires an explicit native resume, avoiding duplicate audio.

## Data and dependency choices

Room schema stays **v1**. Instead of PR24's suggested optional Room v2 shortcut table, use an independent `browser_preferences` DataStore: a versioned bounded binary/Base64 shortcut list and an exact-host filter-exception set. The list preserves ID/title/URL/order, rejects duplicates/unsafe values and has an explicit256-shortcut limit rather than silent truncation. Existing `app_preferences`, Room/URI grants and backup `allowBackup=false` are untouched. Unknown/corrupt browser settings surface errors and block unsafe overwrite, without resetting them or media data. This avoids an unnecessary native media database migration; no SQL migration is claimed.

Add only stable AndroidX WebKit1.18.0 and Browser1.10.0. Compatibility gate built successfully before adding feature sources with existing JDK17/Gradle9.6.0/AGP9.5.0/Kotlin2.4.10/minSdk26. Internet is a new normal permission for browsing; no additional storage/device access permission is added. Third-party site requests/cookies are now possible and privacy disclosures must reflect the actual browser, even though no ad/tracking SDK is added.

Browser route/identity restore is bounded: live orientation changes keep the existing WebView; explicit recreation/process restoration uses the last route with query/fragment removed. Form contents, passwords, website video position and full browser history are not promised across process death. Native media restoration tiers are unchanged. Shortcut URLs are explicitly user-saved metadata; do not save password/reset/authorization links.

Website cookies/cache clearing is confirmed and requests deletion through the app WebView cookie/cache/WebStorage APIs. Other engine-managed data may remain; it is not a complete browser-profile or server-account deletion. It does not clear external-browser sessions, local Library, playlists, collections, playback history or preferences. Browser errors never request a global app-data reset.

## Engine and authentication boundaries

Android9 and older remain supported for local media and controlled browser pages. Because current Google WebView updates no longer support these OS versions, remote custom pages are directed externally, with a visible explanation. This is a security support boundary, not proof another external browser is up to date. No engine replacement or global setting change. Modern WebView/browser versions must be recorded in evidence; no guarantee merely from SDK level.

Supported website sign-in remains in an external browser/provider app. Its Back/Close returns to Browser/YouPlayerTube; login stays in that browser. A future API account feature needs its registered SDK/redirect/client/backend and separate approval. Do not collect credentials/cookies, spoof UA/origin or treat a token as a website session.

Current terms/Play findings remain in [the provider audit](browser-provider-feasibility.md) and its official-source register. The pilot does not enable provider-specific modifications. Google Play compatibility, website-owner wrapper permission, public branding, accurate privacy/Data safety/ads declarations, stable production release signing/AAB and account-specific testing remain gates. No Play approval or submission is claimed.

## Verification and review delivery

Required automated checks: URL/security/provider/filter boundaries and codec preservation rules on JVM; actual DataStore reopen/corruption/duplicates; real Android WebView request/image/nav/video/toggle/large-font/external-route checks; modern public HTTPS smoke and Android9 external gate; native player/queue retention; existing regressions and actual v19→v20/replacement/restart persistence. Compile-only and failed/unrun results remain separate. Isolated test targets may change their own test settings; never run the suite against the owner's installation.

Deliver only after applicable verification: unmerged implementation PR, existing-key code20 APK, exact source/filename/hash/certificate comparison, complete raw reports and a short Samsung checklist. The current test key is not a production signing decision. Do not merge PR22/23/24/implementation, change keys, uninstall/reset, purchase or publish.
