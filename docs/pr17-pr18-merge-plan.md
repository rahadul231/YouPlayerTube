# PR17 / PR18 integration plan — approved and executed

The owner subsequently approved both ordered merge commits. PR17 merged as40ad3ab; main CI81 passed before PR18 merged as9ff8406. [Execution receipts and final main verification](test-evidence/pr17-pr18-main-merge/report.md) supersede the pending-approval statements below. The original reviewed plan remains as history; its collections proposal is historical: saved local playlists were subsequently implemented and owner-accepted in Phase03.14/v17. [Later evidence](test-evidence/phase-03-14-playlists/report.md).

## Reviewed baseline and scope

Current main is `4818aefeb049b38924abb76d9e69276048d6cee8`, the approved cumulative PR16 merge preserving PRs3–15. Its latest main run [CI79](https://github.com/rahadul231/YouPlayerTube/actions/runs/49064237351) passed all four jobs:88 JVM,64 Android tests per API28/36/37, four separate update/replacement checkpoints and two restart outcomes per API. It has not yet incorporated either PR below.

| PR | Dependency and changes | Applicable verification |
|---|---|---|
| [17](https://github.com/rahadul231/YouPlayerTube/pull/17), `936e604fcfd56b4267ec1e29dbec15771e63aa04` | One documentation/evidence commit based on main4818;51 files. Updates clone/main/merge records and retains CI79 XML/transcripts. Contains no PR18 commit or feature code. | Identical executable/test/workflow inputs to main CI79; its skipped documentation commit is not a fresh app test run. |
| [18](https://github.com/rahadul231/YouPlayerTube/pull/18), original review head `0f714ea8047f67058bfac3755572138a5cdfe23f`, plus this documentation-only acceptance/review commit | Starts independently at main4818; adds YPT-019 title search,50-row complete paging, state/selection handling and tests; code15/name0.0.16-phase03.12. Does not contain PR17. Current review updates documentation only. | [CI80](https://github.com/rahadul231/YouPlayerTube/actions/runs/49146309928), app/test/workflow source `3c3603331b38f7a9e956b002b3cca3e114907b99`:94 JVM and69 Android tests per API28/36/37;0failures/errors/skips; four update/replacement checkpoints and two restart outcomes per API; lint0errors/26warnings. Source equality rechecked for later documentation commits. |

The heads diverge from the same main, rather than forming a cumulative stack like PRs3–16. Neither PR should be treated as replacing or implicitly merging the other. PR17's new evidence files remain in its own branch. No submitted reviews or inline review threads were returned for either PR at inspection. GitHub allows merge commits and automatic branch deletion is off. The repository ruleset list was empty; the integration cannot read legacy branch protection (HTTP403), so no claim of verified absence of enforced rules is made. All four existing workflow jobs remain manual readiness gates regardless of GitHub enforcement.

## Documentation conflict repair prepared in PR18

Initial simulation of exact heads936e604 and0f714ea found content conflicts only in `docs/progress.md` and `docs/versions.md`. Both independently appended/prepended milestone records at the same locations. No application/test/workflow conflict was found.

This review relocates PR18's Phase03.12 progress block before historical baseline records and its version block after the existing API28 section. It preserves both histories and allows PR17's post-merge records to remain at their original locations. It also adds the owner's scoped acceptance and backup report. This is an editorial change within PR18, not a merge of PR17. The final simulated tree, changed paths, input fingerprints, evidence counts and relative-link checks are saved in [review validation](test-evidence/pr17-pr18-review/validation.json).

## Proposed order after explicit approval

1. Recheck main and both complete PR head SHAs against this reviewed state. If code/test/workflow inputs or the merge plan change, explain the difference and reassess checks before proceeding. No force-push, squash or history rewrite.
2. Merge **PR17 first using Create a merge commit**. It corrects the integrated-main handover without introducing app changes. Verify the resulting main tree and its automatic push CI. Do not merge PR18 while a required main gate fails.
3. Recheck PR18 against that new main, repeat the merge simulation and prove its app/test/workflow inputs still equal CI80. The prepared documentation placement should combine cleanly. If an unexpected conflict or unreviewed executable change appears, stop, report it and resolve/reverify the affected scope; never choose an entire file side and lose either progress history.
4. Merge **PR18 using Create a merge commit**, retaining original commits. Verify main includes both PR heads, all intended documentation, code15, unchanged package/signing expectation/schema/preferences/backup/launcher and existing playback features. Do not delete branches.
5. Require the resulting main push CI to pass build/JVM, API28/36/37 runtime, upgrade/replacement and restoration checks. Record the resulting main commit and actual outcomes. Pre-merge success and user acceptance do not establish that this future run already passed. A new failure blocks the next functional milestone/release and needs diagnosis, not app-data deletion or key changes.

This plan requests approval for both ordered merge commits and their checks only. It does not authorize production signing, key changes, installation/uninstallation, data reset, branch deletion or Google Play publication. If approval covers only one PR, perform only that approved merge and report the remaining work.

## Phone and key evidence

[Owner report](test-evidence/phase-03-12-library-search/samsung-acceptance.md): Samsung v15 search, browsing, playback, queue selection, retained data and restart checks passed. Encrypted backup and restore of the existing signing key are owner-reported complete. These are distinct from automated tests and from independent artifact/certificate verification. Unreported TalkBack, recovery, call/headphone checks remain unverified. Commands now work in the retained Cloud environment; no private key or installed phone data is accessed or changed during this review.

## Next proposal, conditional on verified main

Recommend the next R2 slice: **saved local-media playlists**, building on working ordered session queues and existing Room playlist tables (YPT-018/026/032). This is PLANNED, not implementation approval. Favorites (YPT-022), Watch Later (YPT-026), history recording/clear/resume (YPT-033), repeat/shuffle, sleep timer and compact player remain separate unfinished work from the saved roadmap.

- Create/rename/delete named playlists; add Library selections in their chosen order; browse, reorder and remove memberships. Deleting a playlist or membership never removes Library entries, URI grants or original media. Preserve stable playlist/media IDs and creation times.
- Launch a saved playlist through the existing single player/queue and service/notification/PiP/fullscreen paths. Editing saved metadata must not unexpectedly replace an active queue or restart playback. Persist named playlist order across restarts/updates without automatic playback. The current100-item session-queue cap is a separate limit: keep every saved membership and explicitly design long-playlist playback instead of silently truncating storage or playback.
- Extend `domain/Repositories.kt` with reactive collection/membership reads and explicit edits; implement transactional reads/rename/removal/order changes in `RoomLibraryRepository`/`LibraryDao`; add a collection ViewModel and accessible Library routes. Existing tables should suffice; add no dependency or schema migration without evidence. Preserve search/paging when returning from a playlist.
- Tests: real Room create/rename/unique ordering/FK/reorder/remove/reopen/rollback; JVM cancellation and queue launch/error semantics; actual Android save-selection→restart→open-playlist→play/next; missing/lost-access membership handling; metadata-only deletion; same-player fullscreen/background/PiP and update-retention checks; TalkBack labels and200% font. Keep actual Samsung results separate.

Acceptance requires a complete save-and-reopen-and-play workflow with honest loading/empty/error states, durable ordered membership, graceful unavailable items and preserved existing media/preferences. It does not claim durable restoration of every in-flight queue state merely because playlist tables exist. History can follow once playback-event ownership and clear/delete/resume semantics are explicitly designed; Favorites is another smaller independent slice if the owner prefers it.

These are intended app features. Play App Signing/upload-key policy, a production AAB, privacy/Data safety, licenses/branding, official-policy checks and Console testing are separate publication gates. The reported encrypted test-key backup does not complete those gates. No Play account is needed to develop the local playlist workflow after approval.
