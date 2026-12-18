# Approved requirements versus current release scope — updated 2026-12-13

**2026-12-18 scope amendment:** [requirements section 7](requirements.md#7-multi-provider-browser-amendment--owner-requested-2026-12-18) preserves the original rows but supersedes selected old target decisions. YPT-067–YPT-084 have the approved limited Phase03.17 pilot status below; broader provider/publication requirements remain PLANNED/BLOCKED. [Provider audit](browser-provider-feasibility.md) separates policy evidence from runtime results.

All 58 original requirement IDs/definitions remain in requirements.md unchanged. TESTED below is limited to named existing local-media checks; it does not mean every acceptance detail or Google Play approval. FOUNDATIONS means contracts/storage exist but no complete user workflow. No release-scope reduction is approved by this audit.

| ID | Current state | Evidence / remaining work |
|---|---|---|
| YPT-001 | PLANNED | Custom SplashScreen workflow remains planned; original-source launcher icon added in Phase03.11 does not establish custom splash acceptance |
| YPT-002 | TESTED | Fresh Home launch; existing process/fresh-launch tests |
| YPT-003 | SUPERSEDED TARGET / PLANNED | New multi-provider Home target is YPT-068; Data API search/trending/embed remain separate unfinished features |
| YPT-004 | AMENDED / IMPLEMENTED PILOT | Owner explicitly approved HTTPS browser URL entry/navigation in Phase03.17; old no-address-bar definition is historical. Search engine/API search remains separate. |
| YPT-005 | PARTIAL EXTERNAL ROUTE | YouTube shortcut/known-provider pages offer confirmed external/unfiltered opening. Actual provider sign-in/return and embed fallback breadth remain unverified. |
| YPT-006 | PLANNED | No embed/provider error workflow |
| YPT-007 | TESTED | Four tabs, saved selection/recreation/process tests |
| YPT-008 | TESTED CURRENT ROUTES | Tab/player/fullscreen Back covered; Phase03.10.2 adds displayed-axis fullscreen and exact prior orientation-policy restoration on API28/36/37 with auto-rotate off/on (Samsung portrait/landscape owner-confirmed separately); future subroutes need tests |
| YPT-009 | PARTIAL | Real local player; authorized remote/details workflow incomplete |
| YPT-010 | PARTIAL | Ordered local queue implements Previous/Next and native completion; broader remote/details scope remains incomplete |
| YPT-011 | IMPLEMENTED / PARTIAL EVIDENCE | Real ±10-second Media3 actions tested; full cumulative/clamp unit acceptance needs explicit evidence |
| YPT-012 | DEFERRED | Optional double-tap seeking not implemented |
| YPT-013 | FOUNDATIONS | Download eligibility unit-tested; no working download UI/provider |
| YPT-014 | PLANNED | No real format/quality download options |
| YPT-015 | PLANNED | Downloads is a planned-state card, no queue/progress |
| YPT-016 | PLANNED | No server-supported download pause/resume |
| YPT-017 | PLANNED | No download retry/cancel/partial-file handling |
| YPT-018 | PARTIAL | Local video/music and saved-playlist editor/counts implemented; Phase03.15 Favorites/Watch Later passed CI98 and owner Samsung18 acceptance. Phase03.16 history UI/actual native recording passes CI100; Samsung19 unverified. [Playlist scope](phase-03-14-saved-playlists.md) |
| YPT-019 | IMPLEMENTED / AUTOMATED TESTS / SCOPED SAMSUNG PASS | Phase03.12 adds filename/title search, bounded50-row paging over all rows, stable name/date/type sorts, saved-task query/page and cross-window selection. CI80:94JVM and69Android cases per28/36/37, including1005-row Room and125-row real-playback/UI checks. Owner reports Samsung v15 search, browsing, playback, queue selection, retained data and restart PASS; no independent installed APK/cert receipt. TalkBack/200%font, recovery and arbitrary-size performance remain unverified. [Phone scope](test-evidence/phase-03-12-library-search/samsung-acceptance.md). [Evidence/limits](test-evidence/phase-03-12-library-search/report.md) |
| YPT-020 | TESTED AUTOMATED SCOPE / PARTIAL DEVICE | SAF single/multiple import, per-file grants, duplicates/partial failures and Room persistence tested; Samsung selection/import/reopening/duplicate confirmed separately. Phase03.10.1 report records the PiP correction; later exact-build phone regressions remain unverified beyond individually reported checks |
| YPT-021 | PARTIAL | PiP and background controls exist separately; More menu/other actions absent |
| YPT-022 | IMPLEMENTED / TESTED AUTOMATION | Phase03.15 adds local Favorite actions, durable memberships and complete paged/searchable collection playback via existing queue. CI98 passes114JVM,11focused and92fullAndroid perAPI28/36/37 plus retention/restart; Samsung v18 unverified. [Actual status](test-evidence/phase-03-15-collections/report.md) |
| YPT-023 | PLANNED | Repeat not exposed |
| YPT-024 | PLANNED | Shuffle remains unimplemented; ordered session queues do not establish shuffle support |
| YPT-025 | PLANNED | No service-owned sleep timer |
| YPT-026 | PARTIAL | Phase03.14 adds imported local Library items to saved playlists with duplicate-safe ordered membership. Local Watch Later is implemented in Phase03.15 with CI98 native/retention verification passed and Samsung v18 unverified; [actual report](test-evidence/phase-03-15-collections/report.md). Provider integration remains unfinished. YouTube metadata never becomes a native stream |
| YPT-027 | PLANNED | No in-app compact/miniplayer; PiP is distinct |
| YPT-028 | TESTED LOCAL SCOPE / BOUNDED LIFECYCLE CORRECTION | Native PiP implemented with earlier scoped Samsung confirmation. Phase03.13 fixes confirmed composition/view ownership during PiP/fullscreen; CI83 failing baseline and CI84 passing focused/full suites preserve the evidence. CI85 strengthens paused-PiP visual synchronization and passes focused9/9 plus71 Android cases/update/restoration perAPI28/36/37. Exact historical AVC failure remains intermittent; no universal platform fix is claimed. Owner now reports scoped v16 PiP/fullscreen/rotation/queue/data checks passed; [exact scope](test-evidence/phase-03-14-playlists/samsung-v16-acceptance.md). The listed v17 playback/checklist regressions are now [owner-reported passed](test-evidence/phase-03-14-playlists/samsung-v17-acceptance.md); this is separate from automated tests. [Diagnosis/tests/limits](test-evidence/api37-pip-surface/report.md) |
| YPT-029 | TESTED LOCAL SCOPE / ARCHITECTURE DIFFERENCE | Background local audio works; actual implementation uses framework Service+MediaSession, not Media3 MediaSessionService; document/review this distinction |
| YPT-030 | PARTIAL | Notification/session play/pause/seek/Stop/title and available Previous/Next use the same native queue; artwork absent; OEM appearance varies |
| YPT-031 | PARTIAL | Sort/background preferences persist; seven section cards are mostly placeholders |
| YPT-032 | TESTED SAVED LOCAL PLAYLISTS / SESSION RESTORATION PLANNED | Saved local playlist create/rename/delete, ordered membership/reorder/remove, durable v1 definitions and Play through canonical queue. Explicit100-item cap; definitions/playing queue independent. CI88 passes10focus,103JVM and81Android cases/update/restart perAPI28/36/37. The owner reports the listed v17 playlist, persistence, playback and file-preservation checks passed; [exact acceptance](test-evidence/phase-03-14-playlists/samsung-v17-acceptance.md). Active session/position restoration after process death remains separate. [Exact evidence](test-evidence/phase-03-14-playlists/report.md) |
| YPT-033 | IMPLEMENTED / TESTED AUTOMATION | Local actual-play history, one latest entry per item, replay/remove/confirmed clear, durable recording switch; [actual tests and limits](test-evidence/phase-03-16-history/report.md). CI100 native/upgrade/restart gates pass; Samsung19 unverified; no provider history/sync |
| YPT-034 | PARTIAL | File-access checks/Locate recovery and honest playback errors implemented in Phase03.8; Phase03.9 adds bounded failed-source queue skips and per-entry guidance |
| YPT-035 | PARTIAL / NEW NETWORK INVENTORY | Historical90-artifact/no-Internet inventory is superseded for browser20. No ad/tracking SDK added; WebKit/Browser added and websites contact servers/third parties. Final release inventory/Data safety review still required. |
| YPT-036 | IMPLEMENTED / AUDIT ONGOING | Browser20 adds normal Internet permission. Existing SAF/media-service/wake-lock permissions and denied browser camera/mic/location remain; no broad storage/overlay/VPN permission added. |
| YPT-037 | IMPLEMENTED PERSONAL TEST ICON / PUBLIC REVIEW BLOCKED | Owner supplied/selected original symbol; exact-source adaptive/legacy/themed resources added/tested in Phase03.11 onAPI28/36/37; Samsung normal icon and retained Library/preferences owner-confirmed on2026-12-13; other unreported checks unverified. Generated alternatives unused. Public naming/logo association and policy/rights review remain unresolved |
| YPT-038 | TESTED PALETTE / PARTIAL RELEASE | Phase03.8 explicitly fixes button/action text colors; JVM contrast assertions pass. Original launcher source is now supplied; overall ten-screen release visual QA remains incomplete |
| YPT-039 | NO ACCOUNT FEATURE CURRENTLY | No custom login or provider login; future accounts require provider route |
| YPT-040 | PARTIAL | Confirmed metadata-only Library removal and file relink implemented in Phase03.8; storage/cache/export management remains planned |
| YPT-041 | TESTED AUTOMATED SCOPE / PARTIAL | Phase03.8 contrast,48dp targets/labels, native-keyboard order/seek and200% portrait/landscape tests pass on API28/36/37. The listed v17 playlist large-font/TalkBack checks are now owner-reported passed; [scope](test-evidence/phase-03-14-playlists/samsung-v17-acceptance.md). This does not establish app-wide spoken-output/focus certification or switch access; other unreported scope remains unverified. See Phase03.8 report |
| YPT-042 | BLOCKED | Delivered APK is debug-signed; unsigned release AAB preflight is not a production signed APK/device acceptance |
| YPT-043 | PRESERVED PROHIBITION | No YouTube extraction/download/ad removal/forced background/DRM bypass |
| YPT-044 | SUPERSEDED / LIMITED SHORTCUTS IMPLEMENTED | Facebook/Instagram/TikTok/YouTube presets are external, unfiltered, honestly labeled. Manual websites pilot is implemented; Twitter/X excluded from presets, AI/iOS deferred. |
| YPT-045 | DEFERRED / PROVIDER-RESTRICTED | No fabricated YouTube social actions; no implemented public-share workflow |
| YPT-046 | PARTIAL | Current copy does not promise YouTube downloads; splash/production branding claims need approval |
| YPT-047 | TESTED LOCAL SCOPE | Room counts and true empty states; no fabricated media/download records |
| YPT-048 | PLANNED | Downloads filters/search absent |
| YPT-049 | PLANNED / SAFE OMISSION | Bell omitted; real Home search absent |
| YPT-050 | PARTIAL | History recording and clear/privacy controls implemented and automatically tested in Phase03.16; Samsung19 unverified. Other settings/privacy-policy links remain incomplete |
| YPT-051 | PLANNED | No working native quality setting; no override of YouTube quality |
| YPT-052 | TESTED CONDITIONAL | Native PiP ±10s/pause actions when OS action capacity permits; no guaranteed OEM layout |
| YPT-053 | PLANNED | Data API search results not implemented |
| YPT-054 | PLANNED | Trending shelf not implemented |
| YPT-055 | PLANNED | No real query/category chips |
| YPT-056 | PLANNED | No API-key consumption/provider disclosures/settings links; no production certificate restrictions configured |
| YPT-057 | PLANNED | No IFrame/WebView embed workflow |
| YPT-058 | ACCOUNT SCOPE AMENDED / UNIMPLEMENTED | Supported provider-route sign-in now planned under YPT-070/071; social writes remain deferred and need separate authorization |


## Additional maintainability/handover requirements

The original58 rows above retain functional scope. Eight new owner-requested requirements bring the total to66. “Documented” is not a production-release or independent developer sign-off. [Verification](test-evidence/developer-handover/report.md) records actual clone/build checks and limits.

| ID | Current state | Evidence / remaining work |
|---|---|---|
| YPT-059 | IMPLEMENTED / DOCUMENTED | Existing package boundaries/manual DI preserved; current ownership documented in architecture.md; future changes must maintain them |
| YPT-060 | IMPLEMENTED / REVIEWED | Rationale comments added for shared grants, identity transactions, orientation, queue callbacks, preference defaults and API37 workaround; no executable token changes |
| YPT-061 | IMPLEMENTED / TESTED LIMITED ENVIRONMENT | Handover includes portable setup and unsigned clone-build route; fresh remote clone unsigned release,88JVM and lint verified on provisioned Cloud; Actions76 build-only passed; report preserves raw evidence; clean OS/Windows/independent developer walkthrough unverified |
| YPT-062 | IMPLEMENTED / DOCUMENTED | Current architecture, state lifetimes, source boundaries, migration/data invariants documented from inspected code |
| YPT-063 | IMPLEMENTED / DOCUMENTED | Testing/support guide lists commands, runtime-vs-compile distinctions and actual device/container/codec evidence; broader device coverage remains unverified |
| YPT-064 | IMPLEMENTED PROCEDURE / FUTURE MIGRATION PLANNED | Schema1 and non-destructive protocol documented; no schema change/migration2 implemented or claimed tested |
| YPT-065 | DOCUMENTED / BACKUP RESTORE OWNER-CONFIRMED / PRODUCTION PLANNED | Owner reports encrypted backup and verified restoration of existing test key; not independently audited, secrets/copy count/locations not supplied. Existing key untouched; production signer/Play configuration still separate and unapproved. [Record](test-evidence/phase-03-12-library-search/samsung-acceptance.md) |
| YPT-066 | IMPLEMENTED / ONGOING | README, progress and statuses reconciled; continued accuracy remains a gate for future milestones |


## Multi-provider browser requirements — 2026-12-18

Google Play is the release priority; ad filtering is the highest feature priority. Official documentation does not establish universal provider support. [Actual evidence](test-evidence/browser-provider-audit/README.md): historical audit had four Cloud reachability checks BLOCKED before origin and35provider capability casesUNRUN. The approved pilot now has executed focused Android tests with retained failures; [current results](test-evidence/phase-03-17-browser/report.md) distinguish them from unrun broad gates. No provider sign-in/ad-removal success is inferred.

| ID | Current state | Evidence / remaining work |
|---|---|---|
| YPT-067 | PARTIAL / PUBLICATION BLOCKED | Current official terms/Play sources reviewed; no provider-specific modifications enabled. Production signing/privacy/branding/account/testing/owner permission gates remain. |
| YPT-068 | IMPLEMENTED / VERIFICATION IN PROGRESS | Home Browser entry and four external/unfiltered provider presets; no Twitter. No claim of account/download/background/PiP integration. |
| YPT-069 | IMPLEMENTED / VERIFICATION IN PROGRESS | Bounded persistent normalized HTTPS shortcut add/edit/remove/deduplication. Actual DataStore tests pass in failed focused runs; broad upgrade/restart gates pending. |
| YPT-070 | PARTIAL EXTERNAL ROUTE / SIGN-IN UNVERIFIED | Known provider/account URLs confirm external browser/app. No account success, cookie transfer or universal sign-in promise. |
| YPT-071 | PLANNED / NOT IMPLEMENTED | No API OAuth client, registered callback, SDK token/backend account integration. External website session stays external; Back/Close return is explained. |
| YPT-072 | IMPLEMENTED SCOPED CONTROL / VERIFICATION IN PROGRESS | Confirmed app WebView cookies/cache/WebStorage clearing, explicit other-engine-data limitation; separate Library and external-browser sessions. Complete profile/server-account deletion not claimed. |
| YPT-073 | IMPLEMENTED PILOT / RUNTIME FAILURES UNDER INVESTIGATION | Small original request-host rules, default-on exact-host exceptions, counter; synthetic controlled pages. No external-app/browser filtering, provider-modification or all-ad claim. |
| YPT-074 | PARTIAL / VERIFICATION IN PROGRESS | Visible limits and per-site exception/Open externally recovery. Preserve failed filter-off/image cases; no first-party/worker/blob/redirect or live-provider coverage guarantee. |
| YPT-075 | DOCUMENTED / PROVIDER RUNTIME UNVERIFIED | Per-provider matrix preserves restricted/unsupported/unverified states. Native codec/local tests and shortcut dialogs are not provider capability evidence. |
| YPT-076 | PLANNED / PROVIDER-RESTRICTED | No website/provider download pipeline; service-supported external authorized downloads are separate from local import. |
| YPT-077 | OUTSIDE PILOT / PROVIDER-RESTRICTED | Existing native local background retained. No website hidden-WebView/forced-unpause service. |
| YPT-078 | OUTSIDE PILOT / PROVIDER-RESTRICTED | Existing native local video PiP retained; no website stream handoff or website PiP promise. |
| YPT-079 | STATIC PRESERVATION VERIFIED / RUNTIME PENDING | Native player/MainActivity/Roomv1/wrapper/artwork and84requirement rows unchanged; same-key/version guard passes. Full regression/actual update/restart pending; Samsung20 unverified. |
| YPT-080 | IMPLEMENTED / LIMITED EVIDENCE | HTTPS/origin/scheme/provider gates, no native bridge/file/content access, deny permissions, cancel SSL errors, renderer cleanup. Not all redirect/worker/iframe requests are exposed; broader adversarial review unverified. |
| YPT-081 | IMPLEMENTED / VERIFICATION IN PROGRESS | Labeled48dp browser controls and independently scrolling chrome;200%font cases execute. Spoken TalkBack and actual external return/Samsung checks remain unverified. |
| YPT-082 | RESEARCH AND FAILED RUNTIME EVIDENCE RECORDED | Official source/acquisition dates and actual failed/passed/unrun results retained. Controlled image/article/video and modern public HTTPS are separate from provider tests. No secrets/accounts in fixtures. |
| YPT-083 | DRAFT UPDATED / RELEASE BLOCKED | Privacy draft/networking/storage notes updated; Data safety/ads/reviewer access and final SDK/rights review unfinished. No published policy, production signer/AAB submission or Play clearance. |
| YPT-084 | LEGACY GATE IMPLEMENTED / VERIFICATION IN PROGRESS | API28 controlled pages; remote custom pages external because current Google WebView updates ended. Actual engine package/version recorded; modern SDK alone is not security support proof. Samsung20 unverified. |
