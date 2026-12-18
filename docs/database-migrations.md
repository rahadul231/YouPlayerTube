# Database, preferences and data-preserving migrations

Current schema is Room **v1**, exported in `app/schemas/com.youplayertube.app.data.local.YouPlayerTubeDatabase/1.json`. Database name is `youplayertube.db`. There is no invented v0 migration and no v2 migration yet. APK versionCode changes are independent of schema versions. [Replacement tests](testing-and-support.md) exercise update retention with schema v1; they do not establish a future schema migration.

## Stored data and invariants

| Table | Purpose / invariants |
|---|---|
| `media_items` | Stable primary ID, unique sourceKey, typed exclusive LOCAL/REMOTE/YOUTUBE payload, metadata/timestamps; mapper rejects invalid identity/payload |
| `playlists` | Playlist identity/name/creation metadata |
| `playlist_entries` | Composite playlist/media identity and unique position within playlist; FK cascades; reorder requires complete existing membership in a transaction |
| `favorites`, `watch_later` | Media FK and added timestamp; metadata only |
| `history_entries` | Event identity/media FK/time/optional position; no native position on YouTube reference |

Native session queues are not playlist tables and are not durable. Saved local-media playlist create/rename/delete/membership/order editing is implemented in Phase03.14 using these existing v1 tables. No schema migration is needed. Favorites/Watch Later workflows are implemented on the unmerged Phase03.15 branch; see the current feature report for verification. Playback history is implemented on the unmerged Phase03.16 branch; active queue persistence remains separate. See [playlist scope](phase-03-14-saved-playlists.md).

`RoomLibraryRepository.save` checks ID/source ownership in a transaction before Upsert. Relink is an explicit compare-old-source update preserving the ID and creation time. Removing metadata cascades relevant metadata references, never deletes a media document. Local URI permissions and content remain outside the database. Preserve source keys, rights provenance and collection FKs through future changes; do not turn YouTube metadata into stream records.

`PreservingOpenHelperFactory` overrides corruption handling to throw instead of letting framework recovery delete the file, and disables data-loss recovery. There is no destructive fallback. Repository errors surface failed UI states; they must not appear as a successful empty Library. Do not fix corruption, an incompatible schema or a missing migration by deleting files, clear-data, uninstall or downgrade.

Preferences use one application-scoped DataStore: `files/datastore/app_preferences.preferences_pb`. Current keys: `library_sort` (enum name; absent/unknown -> DATE) and `background_playback` (absent -> false). Those are value defaults, not exception recovery. IO/corruption errors propagate; no reset handler overwrites a failed store. Renaming keys/enum values or changing defaults requires a documented compatibility/migration decision and tests.

## Required procedure for the next schema version

1. Preserve the checked-in v1 JSON and a populated v1 fixture covering all source classes and collections. Identify every invariant and required new default/backfill. Do not edit old schemas to hide drift.
2. Add the new entities/DAO changes and version increment, export the new schema through KSP, and review its JSON diff. Design explicit SQL `Migration(1, 2)` (or justified Room auto-migration with its spec), registering it on the real database builder. No migration is implemented merely by this document.
3. Use Android Room `MigrationTestHelper` with exported schemas to create/populate the old database, run the registered path and validate the new schema plus actual IDs, source payloads, counts, sort/order, FK relations and rights metadata. Include failure/rollback and corrupt/incompatible-schema preservation cases. Add JVM domain checks where meaningful; JVM mocks do not replace Android SQLite migration execution.
4. Exercise a signed old-to-new APK replacement on an isolated emulator without uninstall, with actual old data and DataStore preferences/grants. Reopen and restart; verify original media files remain. Same-code install-replacement tests alone do not test SQL migration. Capture executed counts/raw results and source/fixture versions.
5. Retain supported upgrade paths from shipped schemas; never use destructive downgrade as rollback. Ship a forward fix with a higher APK versionCode when necessary. A missing migration blocks delivery rather than authorizing erasure.

Run the affected Android tests as described in [testing](testing-and-support.md). If infrastructure is unavailable, mark migration execution UNRUN/BLOCKED and withhold a claim of verified migration. Review large-table performance/transactions on representative hardware before shipping a substantial backfill.

## Backup and recovery boundaries

Manifest `allowBackup=false` remains unchanged. There is no built-in app-data export/restore UI. Do not promise Google backup, universal `adb backup` or OEM device-transfer restoration; Android/OEM behaviour needs separate verification. [Signing-key backup](signing.md) protects update identity, not Library contents.

A copied database holds references, not the media bytes or portable SAF grants. Uninstall/reinstall or transfer to another device can lose URI permissions and require explicit relinking even if metadata is restored. Keep user-owned media backed up separately through a method the owner chooses. A missing file should stay visible as unavailable with Locate/relink, not be silently removed.

Any developer extraction of private app data needs explicit owner authorization and private encrypted storage. For an authorized SQLite backup, quiesce all writers and use a consistent snapshot/checkpoint or preserve the database plus WAL/SHM together; copying only a live database can omit committed data. Test restoration on a disposable copy with compatible schema and assess grants separately. Never put real Library databases, filenames, URIs or media into public issues, Git, CI artifacts or chat. No export, reset, migration or backup-policy change is performed by this handover.


## Phase03.15 membership workflow — schema1 retained

No SQL migration or schema change. Favorites/Watch Later use existing primary-key mediaId/addedAt tables and Library foreign-key cascade. Duplicate new UI additions use insert-ignore to preserve first-added time; removal deletes only association metadata, not Library/file/grant data. Legacy write APIs remain compatible with real v17 upgrade fixtures. New queries read bounded pages and membership flags transactionally; missing files remain references and explicit Library removal cascades memberships. No destructive fallback or export/backup-policy change. Actual disk/upgrade/restart execution status is in the [feature report](test-evidence/phase-03-15-collections/report.md); compilation is not migration validation.


## Phase03.16 — latest history without a SQL migration

Roomversion1/schema/indices stay byte-identical. Reads group legacy event rows by Library ID and pick newest timestamp/ID; merely opening the database never rewrites them. An actual local play transaction reuses the latest history identity, upserts its latest time/position and removes only redundant events for that media ID. Legacy provider rows are preserved; no native YouTube positions or streams are added. Individual removal deletes that media ID's history; Clear deletes history_entries only. Library FK deletion remains an explicit separate cascade.

Upgrade fixtures seed duplicate legacy events through APIs available in actualv18, verify raw identities/times/positions persist after v19, then test v19 same-version replacement and post-real-restart retention with history recording disabled. A missing v18 preference key becomes the documented ON value without resetting old preferences; explicit v19 OFF must persist. Compilation is not execution; [actual gates](test-evidence/phase-03-16-history/report.md). No migration count is invented.


Phase 03.16 final status: CI #100 at `346ec7b` passes 122 JVM tests, 12 focused history tests and 104 full Android tests on each API 28/36/37, plus upgrade/restart gates; lint has 0 errors and 26 warnings. Samsung v19 is unverified. PRs #22 and #23 remain unmerged. [Exact-source and signed-update evidence](test-evidence/phase-03-16-history/report.md).


## Phase03.17 — separate website preferences, no Room migration

The native Roomv1/schema and app_preferences file/keys are unchanged. Browser metadata uses its own application-scoped Preferences DataStore, files/datastore/browser_preferences.preferences_pb: shortcuts_v1 is a bounded version1 binary/Base64 list of ID/title/normalized HTTPS URL; filter_disabled_hosts is an exact-host set. Unknown versions, malformed values, duplicate identities/URLs and read/write failures surface errors rather than clearing/recreating the file. Never rename this store/key or invent a default recovery for corrupt bytes. Future codec changes need a compatible explicit reader/migration and reopen/upgrade tests; this is not SQL schema2.

No user website forms/passwords/tokens or website navigation history are put in Room. Explicitly saved shortcut URLs can contain queries; users must not save credentials/authorization/reset links. Restored browser route strips query/fragment. WebView cookie/cache clearing is separate from browser metadata and native Library data; other engine-managed profile data may remain. The actual v19→20/replacement/restart tests and their pass/fail/unrun state are recorded in the [browser report](test-evidence/phase-03-17-browser/report.md).
