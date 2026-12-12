# Integration verification — 2026-12-13 (Asia/Dhaka)

**AUDIT COMPLETE; MERGE BLOCKED pending the API28 CI gate and explicit owner approval. No merge performed.** [Plan for approval](../../integration-plan-2026-12-13.md), [Samsung launcher report](../phase-03-11-launcher/samsung-confirmation.md).

Candidate tested: PR15 at **85327ac003195e23ff2cfc444f8da14b8452eda1**; main **37999dbc9e388d3a98166bd1ab3a78d2eb93516f**. This review's subsequent changes are documentation/evidence only; no app, test logic, workflow, resources, signing, version14, schema or preferences change. Freeze/recheck the final head and map these unchanged executable inputs before any later approved merge.

## Branches, reviews and simulated integration

All13 open PRs3–15 target main, and every inspected head is an ancestor of the next. PR15 contains every3–14 head with **zero older commits omitted**. PR14 contains3–13. [Initial PR snapshot](open-prs-initial.json), [ancestry](ancestry.json), [exact-head workflow inventory](exact-head-runs-initial.json). These are cumulative histories; later fixes supersede earlier implementations without discarding their commits.

Read-only `git merge-tree --write-tree origin/main origin/codex/developer-handover` was conflict-free and produced exactly the candidate tree `be08295e57f76ba7071206e7c2f478709cd680ee`. No real branch merge/rebase/reset was performed. [Simulation receipt](merge-simulation.json).

[Repository settings](repo-merge-settings.json) permit merge commits and have automatic branch deletion off. [Main settings](main-settings.json) show no enforced required checks. The proposed manual gates and owner approval still apply; CLEAN/MERGEABLE alone is not acceptance. PR15 autoMergeRequest was null. There are no submitted reviews, review threads/comments or non-PR issues in the queried inventory; [review counts](review-inventory.json). This is not an independent peer review or a bug-free claim.

## Current CI — actual execution and failure boundaries

[Actions77](https://github.com/rahadul231/YouPlayerTube/actions/runs/49010718421) ran the full matrix at85327ac. **Attempt1 overall FAILED.** Only the failed API28 job was requested for retry with `gh run rerun 49010718421 --failed`; **attempt2 overall remains FAILED**. Valid build/API36/API37 outcomes are reused; do not count the retained results as additional executions. [Attempt1 metadata](ci77-attempt1-run.json), [attempt2 metadata](ci77-attempt2-run.json).

| Gate | Actual result / evidence |
|---|---|
| Build, app/test APK compilation, artwork regeneration | PASS, original build job150749009502; [parsed build result](ci77-build-results.json) |
| JVM | **88 executed, 0 failures/errors/skips**, 12 raw XML suites under ci77-jvm; not inferred from task success |
| Lint | **0 errors / 26 warnings**, [raw XML](ci77-lint-results-debug.xml); no warnings suppressed or pins upgraded |
| API36 | **64 executed, 0 failures/errors/skips**, four separate upgrade/replacement checkpoints and two real restart outcomes; [suite/transcripts](ci77-api36/TEST-device.xml), [parsed result](ci77-api36-results.json), [actual restart lines](ci77-api36-restart-proof.json) |
| API37 | **64 executed, 0 failures/errors/skips**, four separate upgrade/replacement checkpoints and two real restart outcomes; [suite/transcripts](ci77-api37.0/TEST-device.xml), [parsed result](ci77-api37.0-results.json), [actual restart lines](ci77-api37.0-restart-proof.json) |
| API28 attempt1 | **BUILD FAILED before emulator/test execution**, original job150749009783; baseline Compose-plugin resolution; [raw log](ci77-attempt1-api28-pretest-failure.txt) |
| API28 attempt2 | **BUILD FAILED before emulator/test execution**, retry job150753686803; same baseline Compose-plugin resolution; [raw log](ci77-attempt2-api28-pretest-failure.txt) |
| API28 runtime/upgrade/restart | **UNRUN in both attempts**, not64failed tests, not64passing tests. Earlier CI75/API28 passing evidence remains historical unchanged-production evidence, not completion of this new premerge gate |
| Owner update signing | No owner APK built/delivered. [CI signing result](ci77-signing-result.txt) differs from owner; isolated CI artifacts must not be installed as compatible owner updates |

Each Android suite includes existing import/duplicates/recovery/Room/accessibility, queue, fullscreen/orientation, background and PiP checks plus the three launcher cases. API37 retains the documented emulator software-decoder configuration; these results do not establish every hardware codec/OEM. Upgrade checkpoints are synthetic same-key emulator data, not inspection of the owner's phone or a new SQL migration.

Raw XML was parsed for nonzero executed counts, zero failure/error/skip and exact64cases. Four separate `am instrument -w` upgrade transcripts per successful platform name UpgradePersistenceTest and finish `OK (1 test)`; both actual restart PASS lines were retrieved from completed job logs. Initial collection incorrectly required a raw `INSTRUMENTATION_CODE` marker in those nonraw upgrade outputs and rejected them. Inspection confirmed that marker is not emitted by this invocation; collection was corrected to require the actual named suite/single-test success and reject failure/abort markers. App/test assertions were unchanged. Raw `-r`64case transcripts still require runner completion/OK64 and XML evidence. No app failure was turned into a pass by this collector correction.

Downloaded build/platform ZIP SHA256 values match GitHub's artifact manifest; selected raw XML/transcripts, artifact IDs/digests and original executing job IDs are preserved in the parsed results. The latest retry metadata can retain completed outcomes; execution is mapped to the original artifacts/attempt1 jobs rather than double-counted. No signed download tokens/private keys/user media are saved. Raw external logs/transcripts retain emitted trailing whitespace and blank end lines; authored documentation/source whitespace checks exclude those raw .txt evidence files.

## Failure diagnosis and blockers

Both current API28 jobs fail while building the **v13 upgrade baseline**, before starting an emulator: `org.jetbrains.kotlin.plugin.compose`2.4.10 cannot be resolved in the configured plugin repositories. Baseline and candidate root buildscript, settings/repositories, version catalog and wrapper configuration are byte-identical; [comparison](baseline-build-config-comparison.json). Current build/API36/API37 use the same pins and passed. This establishes a dependency-resolution/build-pipeline failure, not a proven application regression or unsupported Kotlin combination. The precise repository/cache/network cause is **not established** by the retained error output.

PR6/run35 API37, PR7/run39 API28 and PR9/run48 API37 failed the same baseline dependency-resolution stage. [Historical excerpts and job IDs](historical-red-head-diagnosis.json). Their Android cases were unrun, not failed runtime checks; later passing functional evidence does not relabel those red runs green.

**Before merging:** investigate baseline plugin resolution with targeted resolver/repository/cache diagnostics; repair only the evidenced cause and rerun the affected API28 gate. Do not keep blind retries, change pins indiscriminately, skip baseline retention, weaken tests or count old results as this gate. A workflow/toolchain/source fix needs a reviewed diff and affected verification; unchanged API36/API37/build evidence can be reused with provenance. Current overall CI remains red, so this audit does not certify merge readiness.

Separate unresolved risk: CI74/API36's old post-PiP-close/background/reopen failure had Goldfish CodecException0xe; precise app/test/emulator cause remains unestablished. Later repeated tests and this new API36 full suite pass the meaningful original case. No production fix or universal non-recurrence is claimed. The earlier **PR12** modern PiP window/decoder ownership defect and separate large-font scrolling test defect have documented corrections; they are distinct from this intermittent risk and are included in the cumulative tested source.

Known app limitations still include first100-only Library browsing/no search, stale About milestone copy, incomplete collections/history/conveniences and placeholder Home/Downloads/settings workflows. [Requirement matrix](../../release-readiness-matrix.md) and [next milestone proposal](../../integration-plan-2026-12-13.md) retain intended scope separately from Play publication gates. No new application implementation was started.

## Physical evidence and preserved boundaries

Owner's exact Samsung reply “Everything was perfect 100%” confirms the asked normal launcher appearance and retained Library/preferences after the delivered launcher update. [Physical scope](../phase-03-11-launcher/samsung-confirmation.md). No new installed-version/hash/log was supplied; not independently checksum-linked. Calls, headphones, removal/relink, spoken TalkBack, all individual post-update playback regressions and newer-device theming stay unverified. No extra phone action required for the merge audit.

Original58 requirement definitions plus eight maintainability requirements remain unchanged. Packagecom.youplayertube.app, version14, minSdk26, Room1, DataStore keys, allowBackup=false, existing owner test key and completed playback/Library features are untouched. No private key operation, app-data extraction, uninstall, clear-data, production signing, purchase, Play upload or publication. No PR is merged, closed or branch deleted. Secure owner-held backups/production signing/current official policies/Console requirements remain separate unresolved release gates.
