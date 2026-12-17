# Approved PR20/21 integration and main verification

Status: both approved merges executed in order. CI89 PASS; CI90 PASS, both attempt1. This documentation PR19 remains OPEN for separate revised-head approval. No Play publication or owner signing/data operation.

## Approved heads, guards and history

The owner expressly approved Create a merge commit for20 at `dec055c6af0b8191e0ff9a0e32c536932467ae3f`, then21 at `184efc994acfc4603f687987c7dee75af1bf94dc`, requiring successful main verification after each. [Preflight](preflight.json), [source/tree/branch inspection](source-preflight.json). Both heads were unchanged, repository merge commits were enabled, automatic branch deletion was disabled, and candidate executable inputs still matched reviewed CI85/88. PR21 contains all five20 commits, with its fixed video-view/platform/PiP test paths unchanged.

| Stage | Exact main commit | Parents / tree |
|---|---|---|
| Before integration | `9ff8406b9eee696147659e6232e92a05aed45285` | Previous approved17/18 integration |
| [PR20 merge](pr20-merge-receipt.json) | `05cc91faf3872858a7c3a4ce954594d81a1a97a0` | Parents9ff8406 +dec055c6; tree4ce0d46d equals approved20. [Commit receipt](pr20-main-commit.json) |
| [PR21 merge](pr21-merge-receipt.json) | **`213991af4160142a41e4be160638e11a73ffda01`** | Parents05cc91f +184efc9; tree7a7bbeaa equals approved21. [Commit receipt](pr21-main-commit.json) |

Each merge call used method`merge` and the full expected head SHA. Before21 merged, main was rechecked at05cc91f, head21 was rechecked unchanged, and completed CI89 jobs/raw XML/retention/restart results were verified. [Second-merge gate](pr21-premerge-gate.json). There was no squash/rebase/cherry-pick/force push. [Postmerge PR states](postmerge-pr-states.json), [branch/history retention](postmerge-branches.json). All22 pre-existing branches remained;20 and21 are reported merged,19 open.

## Actual new main executions

| Run / exact source | JVM | Android perAPI28/36/37 | Separate retention and restart outcomes |
|---|---|---|---|
| [CI89](https://github.com/rahadul231/YouPlayerTube/actions/runs/49986287587),05cc91f |94 executed,0failures/errors/skips |71 EACH,0failures/errors/skips | Four signed v15→v16/replacement checkpoints +two actual restart-navigation outcomes PER API; PASS |
| [CI90](https://github.com/rahadul231/YouPlayerTube/actions/runs/49987807227),213991a |103 executed,0failures/errors/skips |81 EACH,0failures/errors/skips | Five v16→v17/replacement/post-restart retained-data checkpoints +two actual restart-navigation outcomes PER API; PASS |

CI89 completes SUCCESS on attempt1, all four applicable jobs pass. Build/test-APK compilation, lint0errors/25warnings and deterministic artwork regeneration pass. Optional dedicated PiP diagnostic is skipped by main-push conditions; full71-case suites execute PiP assertions. [Raw hashed archive/XML/checkpoint receipts](ci89/artifact-validation.json), [completed jobs, steps and restart outputs](ci89/completed-gates.json).

CI90 completes SUCCESS on attempt1; all four applicable jobs pass. Build/test-APK compilation, lint0errors/26warnings and deterministic artwork regeneration pass. The optional dedicated `pip-focused` and `playlist-focused` jobs are skipped by main-push conditions, not counted as executions; full81-case suites retain the PiP/playlist assertions. [Raw hashed reports/checkpoints](ci90/artifact-validation.json), [completed job/step/restart outcomes](ci90/completed-gates.json). No required current gate failed or remains unrun.

These are new postmerge main executions, distinct from candidate CI85/88. Full-suite counts exclude separately sequenced prepare/verify/post-restart cases and navigation outcomes; never combine them into invented unique test totals. No failed-job rerun has been requested. Final docs-only19 verification reuses identical runtime/test/build inputs, rather than claiming another app test run. Historical CI82/83/86 failures, unrun gates and causal limits remain retained in their original reports;113 original19 evidence files are byte-identical. [Preservation](historical-preservation.json), [conflict-resolution review](reconciliation.md).

## Data, signing and remaining scope

Final main is the already owner-accepted v17/code17 app, package`com.youplayertube.app`, versionName`0.0.18-phase03.14`. No new APK, version increment, signing-key generation/rotation/transfer or phone install is needed for these merges/documentation. Roomv1/schema, preference keys, backup policy, permissions, dependency pins and original artwork remain. Test CI signatures are separate from the owner update signer and are not offered as phone updates. No owner device is a fixture target; isolated emulator upgrades do not prove every owner device/codec/migration.

[Samsung v17 acceptance](../phase-03-14-playlists/samsung-v17-acceptance.md) and the earlier encrypted key-backup/restoration confirmation remain owner-reported, separate from automated counts. Calls/headphone disconnection, switch access, app-wide accessibility and exact intermittent historical native-codec causation remain unverified/bounded. Saved playlists retain the explicit100-item limit; active queue/position restoration after process death and unfinished provider/download/settings/collections work remain separate. No publication, production signing decision or owner-data deletion.

PR19 refresh preserves85ccd766 and actual integrated history, resolves only documentation conflicts, and must remain unmerged until its revised head is explicitly approved. After successful main verification, the [Favorites/Watch Later proposal](../../phase-03-15-favorites-watch-later-plan.md) is PLANNED only; playback history remains separate. No new collections implementation is authorized by a documentation merge.
