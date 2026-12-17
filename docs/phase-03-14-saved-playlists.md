# Phase03.14 — saved local-media playlists

Approved owner workflow: YPT-018/026/032 playlist subset of R2. Original58 plus8maintainability definitions, original visual intent and provider boundaries remain. Based on unmerged PR20/dec055c6, independent of documentation-only PR19; no merges/publication authorized. Owner v16 acceptance is separately recorded.

## Architecture and data safety

Reuse existing v1 playlists/playlist_entries tables, indices and FK semantics; no entity/schema/migration version change. SavedPlaylistRepository exposes reactive catalog/detail and explicit edits, implemented by existing Room repository. PlaylistViewModel owns saved selected identity/pending additions, write gating and honest loading/error states. Separate scrollable dialogs remain inside Library's four-tab shell. Database work stays on Room executors. Names are trimmed1–200characters, IDs/creation time stay stable on rename, duplicate member additions are idempotent in selection order. New UI definitions support100 imported items, matching existing native queue; oversized additions fail atomically, never truncate. Existing larger/provider-reference definitions remain stored/visible with honest native-playback restrictions.

Library cascades can leave position gaps in v1. Old append now uses max(position)+1; new membership edits rebuild positions inside a transaction after validating membership/source/capacity. Deletion/removal touches only playlist metadata. Existing Library removal cascades associations, with explanation in both removal confirmation and playlist editor; no tombstone/schema redesign or deletion of original media. Missing/unreadable files stay listed with existing access checks and Locate/relink. Failed writes/DB errors are shown, never successful empty states or destructive recovery.

Play playlist resolves the saved order through existing startLibraryQueue. Canonical application player/service/notification/Previous/Next/auto-advance remain unchanged. Queue is an independent snapshot: editing/deleting a saved definition leaves the current queue intact; playing again loads the new saved order. Definitions survive process/app updates; active queue/position persistence across process termination remains a separate milestone, no auto-start promise. Fullscreen/PiP surface fix is preserved byte-for-byte. No native YouTube streams or download change.

## Acceptance and verification

Real Android cases cover SQLite order/rename identity/duplicates/cascade gaps/atomic invalid edits/source boundary/corruption preservation/disk reopen; UI CRUD/selection, same-player queue and completion, missing-file skip with retained membership, native recreation,200% portrait/landscape48dp labelled controls and confirmations. These semantics/layout checks do not establish real Samsung TalkBack speech. Upgrade test seeds an actual schema1 playlist using APIs available in delivered v16 BEFORE signed replacement, then verifies name/order/identity/Library/grants/preferences after v17. No SQL migration is required; do not count replacement as executing a non-existent migration.

First build/compile/JVM gates in Cloud, then new SQLite/UI focus on real API28, then complete unchanged playback/import/search/fullscreen/PiP/background/queue regressions on API28/36/37, JVM/lint, v16→v17/replacement and process restart. New code/task-specific assertions stay enabled. Preserve failed/unrun checks. Aggregate device-suite budget grows480→600s for10 extra cases; individual90s limits/assertions are unchanged. No KVM in this Cloud instance; native execution is Actions. Actual counts/commands/source/artifact hashes go in the final report; PLANNED is not TESTED.

## Review delivery and Samsung checklist

Use existing owner key with fail-closed verifier, version17>16, package unchanged. Deliver review APK in chat without publishing a GitHub release or Play upload. Existing CI artifacts use a separate debug signer and are not owner-compatible updates.

1. Update in place; confirm existing Library, sort/background preferences and v16 PiP behaviour. Never uninstall/clear data.
2. Library → Saved playlists: create and rename a playlist. Add several files using Add to playlist or ordered selection → Add selected to playlist. Add a duplicate; it must stay once.
3. Move/remove members, restart and verify name/membership/order. Removed members must remain in Library and on disk. Delete a test playlist; its media/current queue must stay.
4. Play a two/three-item playlist: Previous/Next/natural completion, fullscreen/rotation/PiP, background and notification controls. Edits to the saved definition must not change an already playing snapshot; Play again loads the edited order.
5. With a disposable file made unavailable, verify missing/access guidance and Locate, retained definition and bounded queue skip. Removing its Library entry should also remove that membership with no deletion of the original file. Try large fonts/TalkBack; report these checks explicitly.

The owner now reports all listed v17 playlist, persistence, playback, file-preservation, large-font and TalkBack checks passed. [Exact owner-reported record and limits](test-evidence/phase-03-14-playlists/samsung-v17-acceptance.md); CI88 automated results remain separate. No key change, backup-policy change, merge or publication.
