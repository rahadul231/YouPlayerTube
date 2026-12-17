# Phase 03.16 — local playback history

AUTHORIZED / PLANNED from PR22 head `c2062cdece2844c350e0ff9ad0d7cce7f3956b54`, containing CI98-tested application `fee0b1c`. PR22 stays unmerged; main remains4725cb6. New branch `codex/playback-history`. Requirements YPT-018/033/050; all original58 and8maintainability definitions preserved. [Samsung v18 acceptance](test-evidence/phase-03-15-collections/samsung-v18-acceptance.md) is owner-reported and separate from automated tests.

## Contract and behavior

- Observe the application-scoped Media3 player, not Activity opening or UI clicks. Record known imported local audio/video only when native `isPlaying` is true with a selected audio/video track. Item transitions and pause/resume create recording edges; steady progress, surface changes and UI recreation do not continuously write.
- Show one latest entry per Library ID, newest first, with title search and bounded50-row pages. Preserve legacy event rows, group duplicates for reads, and consolidate only the played item's history metadata on an actual subsequent play. No history schema/migration change is expected.
- Replay through the existing canonical queue from the start. Individual removal and confirmed Clear history change history metadata only, preserving Library, original bytes/grants, playlists, Favorites, Watch Later and active playback. Queue recording and edits are serialized so already queued writes cannot recreate cleared entries; a subsequent actual play/resume can record again.
- Add a persistent history-recording switch, default ON for this explicitly requested local feature. OFF keeps existing history and skips future recording. Enabling applies on the next actual play/resume; it does not backfill items merely opened. Preference/storage errors surface without silently resetting data or interrupting playback.
- Missing/access-lost entries keep Locate/relink guidance; explicit Library deletion cascades its history association. Legacy external references remain stored with native replay unavailable; no YouTube stream/cache/provider history or network activity.
- Accessible labels/48dp targets, 200% font portrait/landscape layouts and normal Back/Close dialogs. Playback progress restoration after process death, repeat/shuffle/timers and other features stay separate.

## Verification gates

JVM checks for actual-play gating, duplicate/transition semantics, disabled/error settings, serialized edits, paging/search/restoration and read errors. Real Android Room tests for legacy consolidation, newest ordering, >100 entries, file/grant/other-table preservation, relink/cascade, disk reopen and non-destructive corruption. Native/UI tests must verify real Library/playlist/collection/queue starts, natural advance, background/notification and PiP using the same player. Compile is not execution. Preserve raw failed/passed/unrun evidence.

Use current wrapper/toolchain in Cloud and Actions, focus on new native tests before fullAPI28/36/37 regressions. Upgrade fixture uses old-v18 DAO APIs for baseline seeding; verify existing history/Library/playlists/collections/preferences/grants before and after signed replacement and actual restart. No fake SQL migration claim. VersionCode19/name0.0.20-phase03.16 and existing owner key; compare owner APK certificate and CI application payload. Samsung v19 remains unverified until owner reports. No merge or Play publication.
