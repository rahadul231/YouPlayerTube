# YouPlayerTube — Requirements

**Current scope amendment (2026-12-18):** the owner requests Facebook, Instagram, YouTube, TikTok and manual website shortcuts; Twitter/X is excluded. Google Play publication is the release priority; ad filtering inside the app's browser is the highest feature priority. Read [section 7](#7-multi-provider-browser-amendment--owner-requested-2026-12-18) for explicit precedence over historical decisions below. There are now **84 requirement IDs**, including the original 58 and eight handover requirements. PLANNED does not mean permitted, implemented or tested on every provider.

Original baseline: **APPROVED** by the user on 2026-11-07 (Phase 01 final; YPT-001–YPT-058 definitions/IDs unchanged). These are acceptance requirements, not implementation claims. The S/C/P/D classes describe feasibility/provider scope, not delivery or test status. Current implementation and evidence are in [progress](progress.md) and the [status matrix](release-readiness-matrix.md). On 2026-12-12 the owner requested maintainability and developer handover; YPT-059–YPT-066 below add eight requirements without replacing the original58 or ten-screen design.
Historical Phase01 visual input: the ten-screen mockup and orbital-play logo were supplied as `YouPlayerTube_Visual_References_for_Claude.pdf` and inspected then; findings are in `visual-qa.md`. The PDF itself is not in the current checkout. The owner later supplied the images and exact original logo JPEG; source/approval details are in [launcher provenance](../artwork/launcher/source-provenance.json). The first image is a visual reference, not authorization to bypass provider boundaries or claim unfinished features.

## 1. Source eligibility classes

| Class | Meaning | Native Media3 playback | Native download | Native PiP / background audio | Offline library |
|---|---|---|---|---|---|
| `YouTubeReference` | A YouTube video/playlist ID or URL. Metadata only, never a stream. | No | **No** | No (provider-controlled) | Reference only (app-local favorite/watch-later entry, no media) |
| `LocalUri` | User-imported file via SAF / content URI (owned or licensed) | Yes | N/A (already local) | Yes | Yes |
| `AuthorizedRemote` | Direct URL / manifest the user is entitled to fetch (own server, licensed, public-domain, CC) | Yes | Yes, if rights gate passes | Yes | Yes |

Rule: a `YouTubeReference` can never be converted into `LocalUri` or `AuthorizedRemote`.

## 2. User stories

Legend: S = Supported, C = Conditional, P = Provider-restricted, D = Deferred. Screen = mockup screen number (1–10).

| ID | Story | Screen | Class | Acceptance criteria |
|---|---|---|---|---|
| YPT-001 | As a user I see a branded splash on launch | 1 | S | Supplied logo on black, red loading accent; uses Android SplashScreen API; no added delay beyond real init |
| YPT-002 | Launch goes straight to Home | 1,2 | S | No chooser page; Home is start destination |
| YPT-003 | Home shows a YouTube experience | 2 | C | Per `feasibility.md` section 3: app-owned search + trending shelf from the Data API, playback in the IFrame embed, Open-in-YouTube fallback; never claims parity with the YouTube app |
| YPT-004 | No custom URL/address bar | 2 | S | No user-editable URL field anywhere in app chrome |
| YPT-005 | Official YouTube app/browser fallback | 2,3 | S | Visible "Open in YouTube" action validated against `youtube.com` / `youtu.be` hosts via Intent/Custom Tab |
| YPT-006 | Embed failure states are honest | 2,3 | S | Distinct UI for offline, embed not allowed, video not found, referer/identity error, with Retry and Open-in-YouTube |
| YPT-007 | Four app-owned tabs | 2,5,6,10 | S | Home, Downloads, Library, Settings; selected tab survives rotation and process death |
| YPT-008 | Predictable back behavior | all | S | Back pops within tab stack; exits only from Home root |
| YPT-009 | Video page for native media | 3 | S | Title, details, progress, controls shown for `LocalUri`/`AuthorizedRemote` |
| YPT-010 | Player controls in mandatory order | 3 | S | `Previous \| −10 s \| Play/Pause \| +10 s \| Next` (left to right) in native player only |
| YPT-011 | ±10 s seek, cumulative | 3 | S | Two +10 taps = +20 s from start position; clamped to [0, duration]; unit-tested |
| YPT-012 | Optional double-tap seek (20 s) | 3 | D | Only if it does not conflict with system PiP gestures; decide in Prompt 13 |
| YPT-013 | Download affordance gated by eligibility | 3 | C | Shown enabled only when `DownloadEligibility = Allowed`; on `YouTubeReference` it is omitted or disabled with explanation |
| YPT-014 | Download format sheet lists real options only | 4 | C | Options derived from actual source metadata (MIME, bitrate, resolution, size); no invented 144p–1080p or MP3 |
| YPT-015 | Download Manager queue and progress | 5 | C | Real byte progress; states Queued/Connecting/Running/Completed/Failed/Canceled |
| YPT-016 | Pause/resume only where source supports it | 5 | C | Control hidden/disabled unless HTTP Range or Media3 download supports it |
| YPT-017 | Retry and cancel downloads | 5 | C | Retry after failure; cancel deletes partial file |
| YPT-018 | Offline Library with categories | 6 | S | Videos, Music, Playlists, Favorites, Watch Later, History; empty states instead of demo counts |
| YPT-019 | Library sort and search | 6 | S | Sort by name/date/type; text search over indexed metadata |
| YPT-020 | Import local media | 6 | S | SAF picker; persisted URI grant; no broad storage permission |
| YPT-021 | More menu | 7 | S | Favorite, Repeat, Shuffle, Sleep Timer, Add to Playlist/Watch Later, PiP, Minimize; unsupported items disabled with reason |
| YPT-022 | Favorites (app-local) | 7 | S | Persisted in Room; labelled app-local, no YouTube sync claim |
| YPT-023 | Repeat (off/one/all) | 7 | S | Bound to Media3 repeat mode |
| YPT-024 | Shuffle | 7 | S | Bound to Media3 shuffle mode |
| YPT-025 | Sleep Timer | 7 | S | 15/30/60 min presets; service-owned; actually stops playback; survives rotation |
| YPT-026 | Add to Playlist / Watch Later | 7 | S | Room-backed; YouTube references labelled as external links |
| YPT-027 | Minimize / Lite player | 7 | S | In-app compact player; no overlay permission |
| YPT-028 | Native Android PiP | 8 | S (native media) / P (YouTube) | System PiP only; playback continues; position preserved; feature-detected |
| YPT-029 | Screen-off audio | 9 | S (native media) / P (YouTube) | Audio continues with screen locked via MediaSessionService |
| YPT-030 | Media notification and lock-screen controls | 9 | S (native media) | Title, artwork, play/pause/prev/next; appearance is OEM-controlled |
| YPT-031 | Settings with seven sections | 10 | S | Playback, Downloads, Appearance, Data & Storage, Notifications, Privacy & Security, About; persisted in DataStore |
| YPT-032 | Playlists | 6 | S | Create/rename/delete/reorder; persisted queue |
| YPT-033 | History with clear option | 6,10 | S | Clearing history never deletes media files |
| YPT-034 | Disabled-action copy | all | S | Concise honest text, see section 4 |
| YPT-035 | Zero ad SDKs in app | all | S | Dependency audit shows no ad/tracking SDKs. This does not mean YouTube ads are removed |
| YPT-036 | Minimal permissions | all | S | No `MANAGE_EXTERNAL_STORAGE`; notification permission requested only on first need |
| YPT-037 | Branding uses supplied logo only | 1 | C | Logo supplied (raster on white). Transparent/vector version prepared in Prompt 05 preserving the appearance (your decision Q7); trademark check before any public release; non-affiliation notice in README |
| YPT-038 | Dark theme default | all | S | Tokens in `visual-qa.md` section 3 (approximate); final values confirmed in Prompt 04 |
| YPT-039 | Account sign-in only via provider route | 2 | C | No custom Google login form; no credential or cookie handling by the app |
| YPT-040 | Storage management | 10 | S | Usage computed from actual files; clear cache vs delete media are separate confirmed actions |
| YPT-041 | Accessibility baseline | all | S | TalkBack labels, 48dp targets, font scaling to 200% without clipping |
| YPT-042 | Sideloadable signed release APK | — | S | Verified on a physical Samsung device |
| YPT-043 | YouTube download / audio extraction / ad removal / forced background play | — | **P (not built)** | Must not exist in any build |
| YPT-044 | Facebook/Instagram/X, AI Pro, iOS | — | D (out of scope) | Not built in v1 |
| YPT-045 | Subscribe, like/dislike, Share, Comments row on video page | 3 | P / D | Not shown for `YouTubeReference` (no permitted surface in the embed; account actions need approved OAuth API work). Share may open the system share sheet with the public YouTube URL (C) |
| YPT-046 | Honest splash/tagline/key-feature copy | 1 | S | Approved in principle (Q8): no wording implying YouTube downloads/background play; final strings drafted in Prompts 05/06 for your review; app name stays YouPlayerTube |
| YPT-047 | Real counts and empty states in Library/Downloads | 5,6 | S | Counts computed from Room/files; zero state shown when empty; no demo numbers |
| YPT-048 | Downloads screen filters and search | 5 | C | All / Video / Music chips and search over eligible downloads only |
| YPT-049 | Home header bell and search | 2 | C | Bell omitted (no YouTube notification data). Search icon opens the app-owned Data API search |
| YPT-050 | Settings sections: mockup's six plus Privacy & Security | 10 | S | **Approved (Q9).** Includes history clear and provider/privacy disclosure |
| YPT-051 | Quality setting limited to native sources | 10 | S | "Quality" under Playback applies only to eligible native media; copy says YouTube quality is chosen by YouTube |
| YPT-052 | PiP overlay actions | 8 | C | ⟲10 / pause / ⟳10 as PiP RemoteActions if the device's maximum action count permits; verified in Prompt 08 |
| YPT-053 | Search results list | 2 | C | Query → `search.list` results (thumbnail, title, channel, duration, views, age) in app UI; handles empty, error, quota-reached |
| YPT-054 | Trending shelf | 2 | C | `videos.list chart=mostPopular` by region; labelled "Trending", never "Recommended for you" |
| YPT-055 | Category chips | 2 | C | Only chips that map to real queries/categories; no "AI"/"Mixes" |
| YPT-056 | API key and disclosures | all | C | Key not in Git; restricted by package + signing cert; ToS link, privacy statement and API-use disclosure shown in Settings > About |
| YPT-057 | Embed playback for selected result | 3 | C | IFrame embed in WebView, no overlay on player, ≥200×200 px, Open-in-YouTube on error or disabled embedding |
| YPT-058 | Subscribe / like / comments / Google sign-in | 2,3 | D | Not in v1; shown as "Open in YouTube" only |

## 3. Measurable launch and navigation criteria (to verify on device)

| Metric | Target | Measured how |
|---|---|---|
| Cold start to first Home frame | ≤ 2.0 s on the Samsung test device (provisional) | `adb shell am start -W` TotalTime, 5 runs, median |
| Tab switch | ≤ 300 ms to first frame | Compose benchmark or manual screen recording |
| Back-stack correctness | 100% of defined routes pass | Compose navigation tests |
| Touch targets | ≥ 48dp | Accessibility Scanner |
| Font scale | 1.0×–2.0× without clipped primary actions | Manual |

Targets are provisional until baseline numbers exist.

## 4. Disabled-action copy (draft)

| Situation | Copy |
|---|---|
| Download on a YouTube video | "Downloads aren't available for YouTube videos in this app. You can use YouTube's own offline options if you have access." |
| PiP on a YouTube embed | "Picture-in-picture for YouTube videos is controlled by YouTube." |
| Background play on a YouTube embed | "YouTube playback stops when you leave the screen." |
| Pause/resume unsupported by server | "This server doesn't support resuming. Retry will restart the download." |
| Format sheet with one option | "Only one format is available for this file." |
| PiP unsupported / disabled | "Picture-in-picture isn't available on this device or is turned off in system settings." |
| Embed not allowed | "The owner doesn't allow this video to play here. Open it in YouTube instead." |

## 5. Contract mapping (future code)

| Area | Contract |
|---|---|
| Home / Online | `YouTubeGateway` returns `YouTubeReference` or `OpenExternal`; never a stream URL |
| Player | Consumes `MediaItem` whose `source` is `LocalUri` or `AuthorizedRemote` only |
| Downloads | `DownloadEligibility` evaluated before the format sheet opens |
| Library | Room stores metadata and URIs; `YouTubeReference` rows carry no media URI |

## 6. Maintainability and developer handover — owner-requested 2026-12-12

These eight additional non-functional requirements make the total **66**. Original YPT-001–YPT-058 remain intact. Documented procedures are not claims that every supported device, future migration or production release has been verified.

| ID | Requirement | Acceptance criteria |
|---|---|---|
| YPT-059 | Maintain clear architecture boundaries | UI/state, domain/source eligibility, repository/storage and Android platform responsibilities remain separate; document ownership/lifetimes and dependency rationale; do not introduce a framework or rewrite without need |
| YPT-060 | Explain non-obvious logic | Comments explain safety invariants, concurrency or platform behaviour where necessary, including affected versions and revalidation conditions for workarounds; avoid code narration and remove stale explanations when behaviour changes |
| YPT-061 | Provide reproducible setup/build handover | A developer can clone the correct source ref, provision the documented pinned JDK/SDK/wrapper, compile without owner credentials and locate outputs; distinguish unsigned compilation, isolated debug builds and owner-compatible updates; record the actually verified environment |
| YPT-062 | Maintain current architecture/state documentation | Document entry points, injection, single-player ownership, navigation/restoration tiers, source/provider boundaries, data models and error paths, with accurate references to code and historical plans |
| YPT-063 | Maintain testing and support documentation | Give commands/report locations and test-selection guidance; record executed counts/failures/skips, supported device/container/codec evidence and limitations; distinguish compilation, emulator checks and physical-device observations |
| YPT-064 | Preserve data through documented migrations | Document current schema/preferences, migration registration and populated-old-schema Android test procedure; future schema changes must preserve identities/relations and test failures safely; never silently reset, delete or destructively recreate failed data |
| YPT-065 | Document secure signing, backup and updates | Describe owner/CI/production signing boundaries, private encrypted key backups, certificate/version/checksum verification, data-backup limitations and release/rollback procedure; never include private keys/passwords or treat a debug key as production identity |
| YPT-066 | Keep handover and limitations accurate | Update progress, requirement statuses and relevant guides with each affected milestone; mark PLANNED, IMPLEMENTED, TESTED and BLOCKED truthfully, link source/evidence and preserve unresolved work; another developer can identify what to continue and which approvals remain |

## Browser pilot implementation authorization — 2026-12-18

The owner approves the limited first browser milestone with **URL entry and navigation**, custom website shortcuts, own-WebView ad filtering and per-site exceptions. This explicitly extends the earlier YPT-004 amendment to allow a browser URL field, not only a shortcut editor. Keep restricted provider functionality out; provider shortcuts are external/unfiltered and do not imply login/download/background/PiP integration. All 84 historical/new rows remain recorded below; [approved implementation scope](phase-03-17-browser-pilot.md) governs this pilot. No merge, key change, destructive data operation or Play publication is authorized.

## 7. Multi-provider browser amendment — owner-requested 2026-12-18

This records a changed product target, not approval to replace the existing application, bypass a provider restriction, publish, change signing or start major browser implementation. The attached revised mockup is a visual reference. Its Twitter card, universal download/quality claims and implied provider background/PiP support do not override the owner's text or verified restrictions. The original approved launcher artwork is unchanged.

### Precedence and conflicts

| Historical requirement | Current amendment / preserved boundary |
|---|---|
| YPT-003, YPT-049, YPT-053–YPT-055: YouTube-only Home/Data API feed/search | Home is now planned as a multi-provider hub. YouTube Data API search/trending is no longer a prerequisite for the first browser milestone. Those API features remain separately planned, not implemented or substituted by scraped feeds. |
| YPT-004: no editable URLs anywhere | Narrow exception: the manual website-shortcut editor must accept a URL. The browser must show the real origin. A general address bar/search engine is not automatically required by the picture; its scope is a later UI decision. |
| YPT-039, YPT-058: provider sign-in deferred/no credential or cookie handling | Supported sign-in is now required conditionally per provider. Browser-engine-managed cookies may persist; no app credential form, cookie export/import, password capture or session spoofing. Official API tokens may be processed only in an approved provider integration with least privilege and secure storage; tokens do not create a website session. |
| YPT-044: Facebook/Instagram/X outside v1 | Facebook and Instagram are now in scope; TikTok and manual shortcuts are added. Twitter/X has no preset, login integration or provider-specific support. AI Pro and iOS stay deferred. This does not add a general content-censorship rule for links encountered while browsing. |
| YPT-035: no app advertising/tracking SDK | Preserved. This is distinct from filtering third-party website ads; it never promised removal of every site's ads. |
| YPT-043: prohibited YouTube extraction/ad removal/forced background | Preserved. Highest-priority browser filtering conflicts with universal YouTube filtering; the conflict is explicit and unresolved if universal filtering is mandatory. Changing from an API embed to a website wrapper is not presumed to remove provider/Play obligations. |
| YPT-028–YPT-030: imported-media PiP/background/notification | Preserve completed local behavior. Web/provider capability is evaluated separately; native local support is not evidence of website support. |
| YPT-037/YPT-046: original supplied branding | Keep the approved test artwork/name now. Public trademark, association and accurate-claims review remains a release gate, not silently waived by the new reference. |

### Additional requirements

| ID | Requirement | Acceptance criteria / current scope |
|---|---|---|
| YPT-067 | Publication-compatible product decisions | Google Play is the release priority. Provider terms, Play policy, privacy, rights, branding, current platform support and account-specific gates must be reviewed before release; no guaranteed approval claim. Conflicting feature requests require an explicit decision, not hidden workarounds. |
| YPT-068 | Four-provider Home hub | Planned Home shortcuts for Facebook, Instagram, YouTube and TikTok plus manual websites; Twitter/X excluded from supported-provider integration. Preserve Home/Downloads/Library/Settings and native routes. |
| YPT-069 | Persistent manual shortcuts | Add/edit/remove a title and validated HTTPS URL, show its actual origin, prevent duplicate normalized shortcuts sensibly, survive restart/update. Removing a shortcut must not delete media or clear website sessions. Reject unsafe schemes and embedded credentials; do not infer download rights from a shortcut. |
| YPT-070 | Provider-supported sign-in | Investigate each service separately. Use the official app, system browser/Custom Tab or an explicitly supported provider flow. Explain whether it signs into a website or authorizes this app's API access, and explain return/cancel behavior. No fake logged-in state or generic all-provider promise. |
| YPT-071 | Secure authorization return | Register the correct clients/redirects, use provider SDK/PKCE/state or its documented equivalent, verify callback origin/request correlation and one-time handling; cancellation/error/restart must not fake success or create duplicate tasks. No client secret in APK/Git/chat; backend only where required. |
| YPT-072 | Separate website sessions and privacy controls | Explain WebView versus external-browser sessions; no token-to-cookie conversion. Website-data clearing is explicit, accurately scoped and separate from Library/preferences/history clearing. Do not log credentials, cookies, OAuth codes or sensitive URL queries. |
| YPT-073 | Highest feature priority: in-app website ad filtering | Evaluate and, after approval, implement filtering only within app-owned browsing where permitted. A user-visible switch and site exceptions must work. Custom Tabs/official apps are not controlled by this filter. No VPN, root, TLS interception, AccessibilityService or another app's ad blocking. YouTube restrictions remain. |
| YPT-074 | Honest filtering limits and recovery | Test false positives, redirects, first-party ads, service workers and media/network edge cases; no “blocks all ads” claim. Authentication/security/consent flows must not be bypassed. Offer a clear exception/Open in browser recovery path. Document rule provenance, licensing, bounds and updates. |
| YPT-075 | Provider-specific capabilities | Browsing, website sign-in, API authorization, filtering, downloads, background audio and PiP have separate evidence/status for each provider. A wrapper, generic codec or successful HTTP response is not proof. Preserve visible reasons for unavailable controls. |
| YPT-076 | Authorized downloads only | Implement only service-provided downloads or authorized direct files with provider and rights permission. No hidden endpoints, stream/DRM extraction, cookie forwarding, watermark removal or turning a provider page into AuthorizedRemote. Reuse native import only for legitimately obtained files. |
| YPT-077 | Conditional website background audio | Preserve local setting/service. Add website background only after provider permission and actual lifecycle/audio-focus/lock/Stop tests; no hidden WebView, desktop-UA trick or forced unpausing. Unsupported services remain explicit. |
| YPT-078 | Conditional website video PiP | Preserve native local PiP. Web PiP requires supported engine/provider playback, retained state/aspect ratio, controls, close/return/audio ownership and runtime checks. Audio-only pages must not get a video PiP promise. No provider stream handoff to Media3. |
| YPT-079 | Preserve the existing app and data | Package, approved launcher, existing test key, local Library/grants, queues, playlists, collections, history, preferences, fullscreen/background/PiP remain. Browser storage/model changes require upgrade/retention tests, reviewed migrations and a higher-version same-key test APK when application code changes. |
| YPT-080 | Browser security baseline | HTTPS-only initial scope, real-origin visibility, strict external-intent/navigation validation, no native bridge on arbitrary websites, no SSL-error bypass or unsafe file access. Keep Safe Browsing protections; deny camera/mic/location by default until a reviewed user-facing need. Handle renderer death without resetting native data. |
| YPT-081 | Browser accessibility/navigation | TalkBack names, 48dp controls, 200% font, keyboard/focus/error access, visible origin and Back/close behavior across tabs. Test small portrait/landscape screens and return from provider apps/browser without losing native playback state. |
| YPT-082 | Representative evidence | Retain official URLs with retrieval/acquisition dates and uncertainty, separate technical tests from policy interpretation, and record passed/failed/blocked/unrun checks. Use controlled fixtures and isolated Android tests, then provider/OEM checks without putting credentials into evidence. |
| YPT-083 | Browser release/privacy preparation | Update privacy/Data safety/ads/reviewer-access declarations from actual behavior, permissions and SDK inventory. Review wrapper permission policy and open-web exceptions carefully; changing browser technology does not guarantee publication. Production signing/AAB/account setup require separate approval. |
| YPT-084 | Legacy-device security support | Preserve Android 9 local-media compatibility. Detect/report actual browser/WebView package/version and support status; API compatibility alone is not safe account browsing. Recommend supported-browser/external fallback or restrict unsupported secure-account browsing; final gating UX needs approval and actual-device evidence. Do not replace the phone's engine or change global settings. |

Historical audit status: all additional functionality was PLANNED and provider runtime verification BLOCKED/UNRUN. The later approval in the Phase03.17 amendment above authorizes the limited pilot; its implemented/passed/failed/unrun status is maintained in [progress](progress.md) and the [status matrix](release-readiness-matrix.md). The original first milestone proposal does not authorize broader provider changes. The preserved 66 historical definitions are retained verbatim; the table above makes the new effective scope explicit.
