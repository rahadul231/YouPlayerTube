# Current application architecture

Current review architecture: Phase03.17 / version20 on codex/browser-foundation, containing unmerged PR22/23/24. Main remains4725cb6. [Actual status/evidence](test-evidence/phase-03-16-history/report.md); earlier sections retain their historical milestones.

## Modules and boundaries

One Android `:app` module uses Kotlin, Compose, MVVM, coroutines/Flow, Room and Preferences DataStore. `YouPlayerTubeApplication` owns `AppContainer`, which wires interfaces manually. No Hilt/Koin is installed. Separate packages provide boundaries without speculative module splitting.

| Location under `app/src/main/java/com/youplayertube/app` | Responsibility |
|---|---|
| `ui/` and `MainActivity.kt` | Compose screens/navigation, UI state and Android window lifecycle; ViewModels call contracts, not SQL |
| `domain/` | Typed media/source eligibility, repositories, import/recovery use cases and ordered queue rules |
| `data/` and `data/local/` | Room entities/DAO/mappers/repository and Preferences DataStore implementation |
| `platform/` | SAF access/inspection and `playback/` engine, service/session, PiP/orientation adapters |
| `AppContainer.kt` | Application-scoped database, repositories, shared mutation lock and one playback engine |

`YouTubeReference` holds metadata IDs only, never a stream. `LocalUri` is a validated content URI. `AuthorizedRemote` requires explicit rights/provenance and durable locator rules. Source identity cannot be reclassified through an ordinary save. YouTube references cannot become native-player/download input. Currently only local import/native playback is a user workflow; remote and YouTube contracts do not imply implemented providers. See [provider boundaries](provider-boundaries.md).

## State ownership and lifetime

| State | Owner / lifetime | Restoration guarantee and limit |
|---|---|---|
| Library and collection metadata | Room `youplayertube.db`, application | Durable across compatible updates/restarts; original files stay with document providers |
| Sort/background preference | One application Preferences DataStore | Durable; read/write failures surface rather than reset |
| Selection, Library query/page, player ID/position/fullscreen, pending relink | `AppViewModel` SavedStateHandle / saved task | Same-task restoration where Android supplies saved state; fresh force-stop launches Home; restored playback does not auto-start |
| Tab scroll and overlay visibility | Compose saved state | Retained through supported recreation; no promise after arbitrary task removal |
| Native player and ordered queue | Process-owned `PlaybackEngine` | One player across Activity/service/fullscreen/PiP; queue is a **session**, not persisted to Room; Stop/process loss can clear it |
| Window orientation, immersive bars and PiP | Activity adapters | Save/restore previous orientation policy; never own a second player or global rotation setting |

`LocalPlaybackViewModel` is a facade over the shared engine, not its owner. Never create ExoPlayer per screen or service. A new Activity attaches to the same engine. Repository lookup is asynchronous; stale load tokens prevent an earlier selection overwriting a newer one. Saved UI state is not a second durable queue. Process restoration, force-stop and in-process rotation are different tests.

## Local import and recovery

`OpenMultipleDocuments` accepts generic document MIME because MKV/WebM providers may report binary data. `AndroidDocumentAccess` inspects actual Media3 tracks on IO with a timeout; name/extension/MIME alone is not proof. Optional platform metadata supplies duration. The app stores metadata and content URIs, not copies of media bytes; a remote document provider may fetch its own content.

`LocalMediaImporter` processes a batch in order, deduplicates identical URIs and reports per-file success/failure without rolling back successes. Persisted read access is retained per source. Room uniqueness prevents repeated source ownership; duplicate detection is exact URI identity, not byte hashing or detection of different aliases to one file.

Importer and `LocalLibraryManager` share one mutation mutex: grant ownership and repository changes must not race across import/relink/remove. Rollback releases only a newly acquired grant proven unused. Removal deletes metadata, invalidates affected playback and may release unused access; it never deletes the original document. Relink checks old source/type and updates the same ID/creation identity atomically, rejecting another entry's source. Collection FKs remain attached. Completion/cleanup protects cancellation-sensitive committed changes. Availability probes are transient; a failed probe never silently deletes a record. Epoch guards reject stale UI probe results.

Room mappings validate stored source payloads before presentation. Errors produce explicit failed states rather than fabricated zero counts. Text search uses literal matching; sort has an ID tie-breaker. Library now requests50-row offset pages with a real matching count. Search is a literal filename/title substring; SQLite lower() provides ASCII case-insensitivity, not full Unicode case folding or accent normalization. All rows remain browsable; the per-query500 maximum is a page-size guard, not a Library ceiling. Room performs page/count/summary SQL in one transaction on its executor, invalidated by metadata/collection table changes even when counts stay the same. The ViewModel debounces typing250ms, cancels superseded queries, resets page on query/sort change, clamps a shrinking final page and saves query/page in SavedStateHandle. Queue selection uses stable IDs across windows and is not pruned to visible results. No FTS table/schema migration is introduced; substring scans/offset sort cost grows with database size and is not an unbounded-performance guarantee. See [schema/migrations](database-migrations.md).

## Playback, service and windows

`PlaybackEngine` owns one ExoPlayer/native playlist. Previous/Next, completion, seeking and reorder/removal all update that engine. Missing/unreadable items are marked and skipped in a bounded direction; generation/current-ID guards prevent delayed failures advancing a replacement queue. Library entries survive errors. Stop clears session playback and ends notification/service, not Library/preferences.

Audio focus and becoming-noisy handling are delegated to Media3 using media audio attributes. With background playback disabled, leaving both app and PiP pauses/stops prepared decoders while retaining the session; returning prepares the same player paused. Enabled background mode retains audio, with the hidden video track disabled. A delayed Library load after Home must not illegally start a foreground service; the app can return prepared/paused for explicit Play.

`LocalMediaService` is a **framework Service plus framework `android.media.session.MediaSession`**, not Media3 `MediaSessionService`. This is the documented difference from the initial YPT-029 stack wording. It exposes a media-style foreground notification, lock-screen transport and ordered session queue. Stable queue IDs are independent of positions. Notifications coalesce native event bursts. `START_NOT_STICKY` avoids surprise restart after process death. The manifest declares mediaPlayback foreground-service permissions/type and wake lock. Active media-session notification exemptions are narrow; do not assume future ordinary notifications or service-start paths share them. See [release audit](release-readiness-plan.md).

PiP is native Activity PiP for local video only, gated by platform feature/access/readiness. System actions use the same engine. Final PiP-close callbacks are retired before a finishing Activity can overwrite a replacement Activity's state; background preference controls remaining audio. The singleTop Activity uses no duplicate-task workaround. A missing Recent Apps card while native PiP is active was consistent with AOSP observations; Samsung task behaviour still needs its own precise checks.

Fullscreen hides app navigation, uses FIT/letterboxing and independent overlays, and never resizes/recreates the player when controls toggle. The normal/fullscreen/PiP layouts keep the AndroidView/PlayerView at one composition call site within its Activity window. Only chrome moves into overlays; a window shorter than192dp uses overlays before the PiP callback arrives, so header/footer cannot measure the live surface at0height. The view is released on actual window disposal, never cached globally. See [surface-lifetime investigation](test-evidence/api37-pip-surface/report.md) for before/after ownership evidence and remaining codec uncertainty. Explicit fullscreen derives axis from displayed Media3 `VideoSize` including pixel ratio; decoder-applied rotation must not be applied twice. Landscape/portrait request their sensor axis even with auto-rotate off; square locks the current orientation and unknown geometry waits. Queue changes reevaluate the axis. Exit/Back/Close/PiP/hidden Activity restore the captured prior policy. Android Back exits fullscreen first, then player, then tab/Home navigation.

API37+ uses `Api37RenderersFactory` to avoid the Media3 1.8 detached-surface path that reached a released codec during PiP close; older systems use default renderers. This uses an unstable API, adds no decoders and must be revisited on Media3/platform upgrades with paused/playing PiP close/reopen, background-window and queue tests. A later intermittent API36 Goldfish codec failure is recorded separately, not claimed fixed by this adapter.

## Change safely

Keep platform lifecycle work on its owning thread, use IO for document/database work, propagate coroutine cancellation and retain identity/epoch guards. Review source rules before accepting new inputs. Database exceptions must preserve files; no destructive fallback. Backup/signing are separate concerns from playback restoration. [Testing/support](testing-and-support.md), [migrations](database-migrations.md), [signing](signing.md) and [release/update](release-and-update.md) give the corresponding gates.

Historical design/evidence: [persistence](phase-03-2-plan.md), [local workflow](phase-03-3-local-workflow.md), [fullscreen](phase-03-4-fullscreen.md), [overlay/formats](phase-03-5-overlay-formats.md), [queues](phase-03-9-playback-queue.md). Where a historical plan differs, inspected current code and explicit status/evidence take precedence; do not silently mark the original requirement fulfilled.

## Saved playlists — Phase03.14

SavedPlaylistRepository and PlaylistViewModel add durable definitions over the unchanged Roomv1 tables. RoomLibraryRepository provides reactive catalog/detail reads and transactional local-member validation/deduplication/position rebuilding. Rename updates only the name, retaining ID/creation time. A Library FK cascade removes membership, never a file; the editor explains this and exposes existing access/Locate recovery. [Detailed scope and limits](phase-03-14-saved-playlists.md).

Playlist browser/target dialogs live under Library, with saved selected identity/pending additions and normal Back handling. Every edit is metadata-only and leaves the active engine/queue untouched. Explicit Play playlist passes its saved ordered IDs through existing startLibraryQueue, which re-resolves Library sources and owns all missing-file/transport/background/PiP logic.100-item capacity is explicit; no silent truncation or provider-stream conversion. Definitions persist; a stopped/dead process's active queue is not automatically restored. Package/backup/signing/data lifetimes are unchanged. About now reads actual APK version metadata to avoid stale hardcoded milestone identity.


## Phase03.15 — app-local collections

SavedCollectionRepository exposes bounded reactive reads, explicit local membership set/unset and bounded ordered member resolution. RoomLibraryRepository reuses v1 favorites/watch_later with insert-ignore for duplicate additions, per-page flag reads and transactional page/counts. External legacy metadata is kept; new additions require local known media. Removal deletes only the association. SavedCollectionViewModel owns task query/page/selection, safe pending writes, observer restart after read failure and stale-membership validation; collection selection is separate from Library selection and durable memberships. MainActivity/manual DI creates it alongside the existing models. SavedCollectionScreens dialogs route Play to the same LocalPlaybackViewModel/engine queue; no second player or collection-specific service. Queue launch closes the dialog only on actual accepted launch. Membership edits do not change an active queue, play intent or source bytes. History remains separate. Native/platform implementations, schema/preferences/backup/permissions/dependencies are unchanged. [Actual validation](test-evidence/phase-03-15-collections/report.md).


Collection Search focus: the Dialog keeps an explicit non-editor focus target on its existing heading. IME Search requests that target rather than clearing whole-window focus; modern large-font/recreated windows had persistently retained the editor even after native-window readiness and25s observation. This changes only collection UI focus, not the engine, queue, schema or stored media. The original focus-false assertion and diagnostic traces remain in Android tests. [Causal limits and evidence](test-evidence/phase-03-15-collections/ci95/modern-focus-diagnosis.json).


Collection request identity: each open/close/query/page request has a process-local monotonic revision. StateFlow otherwise conflates a return to the last delivered window while UI has already entered Loading, leaving no new repository read. The revision is not persisted and changes no media/membership schema. JVM cases cover idempotent reopen and standard-dispatcher conflated close/reopen/search round trips. Native CI96 causation remains separate until its observed-state diagnostics establish it.


CI97 diagnostic clarification: its filter failure was Ready data with empty field/query, distinct from the deterministic request-conflation Loading bug. Android tests now establish native editable input focus before SetText and retain actual text/model/focus assertions. CI98 verifies both corrections; the final report preserves each diagnosis and its causal limits.


## Phase03.16 — actual-play local history

PlaybackEngine calls one app-scoped PlaybackHistoryRecorder from Media3 onEvents with actual isPlaying plus selected audio/video tracks and a native item-transition token. No UI-open/progress heartbeat recording. A FIFO serializes records/metadata edits/preference writes; each record checks durable history_recording before storage, so failed reads do not enable recording by default. The recorder has no player control API and cannot stop playback on a history-storage error.

PlaybackHistoryRepository supplies bounded newest-first pages, stable current-item resolution and latest/clear/remove writes. RoomLibraryRepository groups existing v1 events for reads, reuses latest identity/consolidates that media ID only on actual playback, and preserves older timestamps against delayed events. No schema migration/destructive fallback. PlaybackHistoryViewModel owns saved open/query/page, immediate explicit Retry, pending/errors/confirmation; dialog Search has a non-editor focus target and keeps its editor mounted while typing. UI replay enters the same canonical queue. MainActivity/manual DI owns only UI models; app scope owns recorder/player across background/PiP/recreation. History data is durable; the active session queue remains separately ephemeral after process termination.


Phase 03.16 final status: CI #100 at `346ec7b` passes 122 JVM tests, 12 focused history tests and 104 full Android tests on each API 28/36/37, plus upgrade/restart gates; lint has 0 errors and 26 warnings. Samsung v19 is unverified. PRs #22 and #23 remain unmerged. [Exact-source and signed-update evidence](test-evidence/phase-03-16-history/report.md).


## Phase03.17 — bounded browser and filter pilot

BrowserUrl/BrowserPolicy/PilotRequestFilter are pure domain navigation/filter rules, not native media sources. AppContainer lazily wires a separate browser_preferences DataStore through BrowserRepository and BrowserViewModel. This avoids changing Roomv1/app_preferences or their migration/backup policy. Versioned bounded shortcut encoding rejects corrupt/unknown formats without overwriting them; exceptions persist by exact host. Shortcut count is explicitly limited to256, not silently truncated.

BrowserActivity owns one WebView for its window, retained during configured orientation changes and destroyed on actual Activity destruction/renderer loss. It pauses the existing native engine on entry without replacing the player/item/queue/position. Website media pauses on leaving; there is no website service, download pipeline or PiP owner. The WebView uses public HTTPS inputs, no native JavaScript bridge, no file/content access, no third-party cookies, denied device permissions and certificate-error cancellation. Only asset-host paths serve packaged controlled test resources.

Known provider/account pages are routed externally with confirmation. This is a limited host/path rule, not a universal authentication detector or OAuth client. Users should use Sign in / Open externally for other account flows; Back/Close returns without transferring website sessions. Filtering cannot affect that external browser. The request callback does not expose every redirect, worker, cache or blob resource; no universal provider isolation or complete advertisement removal is claimed. Android9 remote custom pages use the documented external security gate.

Actual inset-adjusted window constraints reserve a nonzero WebView viewport while browser chrome scrolls independently, including large fonts/landscape. Filter-exception changes apply on the WebView's request thread before cache invalidation/reload; cookies and native data are retained. Website route restoration removes query/fragment; form/password/full web history and web-video process-death restoration are not promised. [Scope/evidence](phase-03-17-browser-pilot.md).
