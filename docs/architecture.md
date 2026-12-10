# YouPlayerTube architecture — Phase 03.2

Status: IMPLEMENTED; executed verification and blockers are recorded in progress.md and test-evidence/phase-03-2/report.md.

## Application and state

The existing :app module/package and manual injection remain. YouPlayerTubeApplication owns one lazy AppContainer using application Context. Its Room database and Preferences DataStore are shared for the process. MainActivity creates the saved-state-aware AppViewModel; Compose observes lifecycle-aware StateFlow.

Domain models contain no Android/Room annotations. data/local contains six Room v1 entities, DAOs, schema and source mapping. RoomLibraryRepository implements reactive library reads and suspend metadata/collection writes. DataStorePreferencesRepository stores the genuine default Library sort preference. UI distinguishes Loading, Ready and Failed; errors never become fake zero counts or a fallback empty database. Explicit Retry restarts observation.

Fresh launch opens Home. Existing-task restoration uses SavedStateHandle for tab selection and Compose SaveableStateHolder for per-tab scroll. Persistent sort comes from DataStore, never determines which tab opens. Database contents/preferences survive normal process/relaunch/package replacement when Android retains app data. Saved task restoration, recreation and force-stop are separately tested; none promises survival of clear-data/uninstall.

## Database v1

media_items stores source-tagged metadata and a unique source identity. playlists and ordered playlist_entries use FKs and transactions; favorites/watch_later have unique media keys; history_entries holds app-local events. Indices support lookups, sort and relationships. @Upsert preserves relationships; the repository transaction checks both ID and source ownership so secondary unique-key conflicts are not incorrectly reported as saves; replacing source identity on an existing media ID is rejected. Reorder validates complete membership before atomic replacement. History clear/removing metadata never deletes media bytes. This Phase03.2 snapshot predates local import/playback; later milestone sections supersede that historical limitation. Download execution remains planned.

Native offline video/music counts include local records only; remote/YouTube links are not counted as downloaded files. Query results are bounded (100 UI default, maximum 500), literal substring filtering and deterministic ID tie-breakers. Metadata files/sizes are not a disk-usage measurement. Collections have repository/data foundations, not full editor screens.

YouTubeReference stores only its validated video ID and app-local title/link: no cached provider media metadata, stream URI or bytes. LocalUri requires a content URI with authority/path. Remote persistence requires an explicit durable-locator confirmation and rights provenance; query/fragment URLs are rejected to avoid storing signed URLs/query credentials. This is not a universal secret detector: authorized adapters must never mark token-bearing paths durable. Future native network operations must revalidate rights, redirects and destinations.

Source uniqueness uses the exact validated locator plus source discriminator. Opaque content URIs, case-sensitive YouTube IDs and remote paths are not rewritten or stripped; semantically equivalent URL spellings are not automatically merged. Future import adapters must resolve duplicate aliases deliberately.

Write and read mapping reject inconsistent source payloads. NativePlayback accepts NativeSource; AuthorizedDownloader accepts AuthorizedRemote; no YouTube-to-native conversion exists. A media ID cannot be reassigned to a different source identity.

## Data safety and backup

Database v1 is the first database; no fictional v0 migration. app/schemas exports schema v1 for future migration tests. No destructive-migration fallback. PreservingOpenHelperFactory overrides the framework's default corruption-deletion callback and disables data-loss recovery. Unexpected schema/corruption errors surface without deleting stored data. DataStore has no replacement corruption handler: corrupt bytes/errors remain visible and preserved. Invalid sort enum values use a typed default; I/O/corruption does not silently reset the file.

Manifest allowBackup=false is unchanged. No broad storage permissions, service, analytics or ad SDK added. Signing configuration is unchanged; installed APK compatibility is a separate gate documented in signing.md.

## Dependencies and validation

Gate selected Room 2.8.5 Android-only stable line, KSP 2.3.13, Preferences DataStore 1.3.0 and coroutine testing 1.10.2 with the existing JDK 17/Gradle 9.6.0/AGP 9.5.0/Kotlin 2.4.10 toolchain. A temporary KSP-generated database compiled and all 17 original JVM tests passed before expansion. The probe is removed from the final app.

JVM tests exercise domain mapping, navigation, ViewModel failures/preferences and real on-disk DataStore reopen/corruption. Actions adds API 28, API 36 and API 37.0 emulator tests for real Room, UI, controlled same-key upgrades and process termination/restoration. A same-key rebuilt Phase 03.1 baseline is distinct from the owner's installed build #9 signer. Additional targetSdk feature review, OEM behaviour, exact branding/assets and owner-device acceptance remain separate checks. See the report for actual execution, rather than treating test compilation as passing.

## Phase 03.3 local workflow

LocalMediaImporter is a domain use case over LocalDocumentAccess and LibraryRepository. AndroidDocumentAccess runs actual track/metadata inspection on IO and manages read-only persisted SAF grants. No broad storage permission is needed. Initial IDs use SHA-256 content-URI seeds; Phase03.8 deduplicates by the unique source key so an ID retained by relinking remains stable. If the old source is imported again while its seed ID is retained elsewhere, it receives a new opaque ID. Existing creation timestamps are preserved. A failed new write releases only its newly acquired grant; pre-existing access and records remain. Different provider URI aliases are not universally deduplicated.

Library observes Room as before; save/re-import flows update real rows/counts. A repository find-by-ID supports importer updates and saved-player restoration without a schema change. AppViewModel owns import progress/result and selected player ID/position in SavedStateHandle. Player restoration is paused and requires an existing local record. Late position callbacks are checked against selected ID so disposed players cannot overwrite another selection.

LocalPlayer owns a Media3 ExoPlayer for the selected LocalUri only; remote and YouTube sources cannot enter this milestone's player. PlayerView renders video, Compose supplies ordered accessible controls. Audio focus/noisy events are handled by Media3; ON_STOP pauses; disposal releases codecs/surfaces. Rotation/task restoration remembers position but resumes only by explicit user action. No foreground service, background playback, PiP, download or Internet permission is introduced. Current queue is a single file: previous/next are disabled.

## Phase 03.4 — retained foreground player and bounded presentation

LocalPlaybackViewModel is activity-scoped and stores no Activity/window/surface. It owns ExoPlayer and a real-time progress handler until the Activity ViewModelStore is cleared. AppViewModel retains navigation/fullscreen/selected-ID/last-position saved state. LocalPlayer renders the same session in normal and fullscreen layouts; PlayerView detach only releases its surface attachment, never the session. MainActivity ON_STOP pauses when not changing configurations; an actual background transition never auto-resumes. Decoder ownership therefore follows foreground Activity scope and is not a background service. A fresh process/task restores a new paused session; configuration recreation retains actual play intent and decoder.

The player branch is outside the normal tab scroll hierarchy. Landscape omits tab chrome while a player is open; Close returns the four-tab page. Fullscreen suppresses bars with transient swipe access and safe drawing padding; fullscreen exit/close restores bars. Window operations are Activity UI effects and are not retained by the ViewModel. Back priority is fullscreen → player → tab. Video PlayerView uses FIT on its available weighted area; the control bands are bounded 48dp each. No hardcoded 16:9 crop, schema change, broad storage access or remote source entry is added.

## Phase 03.8 recovery and accessibility

LocalLibraryManager owns metadata-only remove/relink and dynamic availability. AndroidDocumentAccess performs read-only bounded probes on IO and distinguishes provider-not-found, SecurityException/lost access and unavailable provider. Import/remove/relink share an application mutex; explicit Room relink is a guarded UPDATE in a transaction, retaining ID/createdAt/FK associations and rejecting stale sources or another source owner. Ordinary save retains its immutable-source guard. No schema change or destructive fallback. Commit/playback invalidation completes even if the screen is disposed; affected application-scoped sessions close before unused grants are released. Failures release only newly acquired unused grants.

AppViewModel retains pending picker target in SavedStateHandle, busy/result state and source-bound transient availability. Lifecycle resume refreshes probes; stale epochs/sources cannot overwrite a relink result. Room and DataStore remain authoritative for metadata and preferences. Library uses a keyed lazy list, confirmation and explicitly labeled recovery actions. AccessiblePalette specifies normal-text AA pairs; player icon controls retain full semantic labels/48dp targets, grouped traversal and video bounds independent of overlays. Actual TalkBack speech is a physical check, separate from keyboard/semantics/layout automation. See the Phase03.8 report and milestone for execution evidence and remaining limits.

## Phase 03.9 — application-scoped ordered local queue

This section supersedes the single-file and Activity-owned player descriptions above. AppContainer owns one PlaybackEngine/ExoPlayer for the process; LocalPlaybackViewModel and the existing foreground Service/Android MediaSession delegate to that same engine. LocalPlaybackQueue is an immutable, bounded domain selection of distinct local audio/video records. PlaybackQueueState exposes ordered entries, active stable ID, load state and per-entry failures independently of frequent position updates. UI selection order is saved separately from Library sort. Loading resolves selected IDs through LibraryRepository before replacing the current session; lookup failure retains the old queue. A lookup completing after the app leaves prepares paused, never starts a new background session.

Media3 owns the actual native playlist, completion and current item. UI SavedStateHandle metadata follows engine transitions instead of reopening a single-item player. Moves/removals use native playlist operations; noncurrent edits preserve position and intent. QueueDialog edits only session membership, never Room rows, original files or grants. Existing Library remove/relink invalidates affected queued references before grant release. Missing/unreadable sources are recorded and skipped in the transport direction with bounded attempts; exhausted queues pause with recovery guidance. Explicit Stop/Close clears the queue and its notification.

The framework MediaSession and notification expose current metadata, stable queue IDs and available Previous/Next against this same playlist. Fullscreen/rotation/activity recreation attach to the same player. Native PiP entry remains video-only; an already open PiP may follow a mixed queue through an audio successor, retaining its last video aspect until the next video. No duplicate Activity/task/session/decoder is introduced. Background preference, audio focus and noisy handling retain their existing policy. Video track decoding is disabled when neither Activity nor PiP is visible, before its surface disappears; permitted audio, playlist and position remain in the same player. Returning re-enables video without changing play intent. Unsupported-video detection uses actual type capability, avoiding false failures during intentional track disable/restore.

This is a process/session queue: Stop, process termination or package replacement can clear it. Persistent Library/associations/preferences remain Room v1/DataStore responsibilities; saved playlists and queue reconstruction are PLANNED separately. No database migration, dependency, permission, backup or signing change. Phase03.9 report distinguishes executed tests from Samsung/OEM checks.

### API37 surface compatibility

A platform guard selects Api37RenderersFactory only on API37+. It retains Media3 1.8's normal codec adapter/selector, audio/text/image renderers and security checks, overriding the protected detached-surface capability hook so video uses the existing placeholder-surface path. Android26–36 uses the original ExoPlayer builder/factory. The protected builder overload has a local UnstableApi opt-in in a helper; no dependency upgrade or global lint suppression. Recheck this small adapter when upgrading Media3.

Actions supports manual all/single-API/build-only verification. Default PR/main runs retain the full matrix. Scoped reruns and reuse of unchanged-platform results must be identified by source/run in the report.
