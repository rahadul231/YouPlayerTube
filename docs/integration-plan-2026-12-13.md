# Integration review and next functional milestone

Date: 2026-12-13 (Asia/Dhaka). **OWNER APPROVED AND MERGED PR16 at4818aefeb049b38924abb76d9e69276048d6cee8; main CI79 SUCCESS (88JVM;64Android cases perAPI28/36/37 plus retention/restoration).** [Postmerge record](test-evidence/pr16-main-merge/report.md). The plan and earlier blocked/pending findings below are historical scope/evidence, not permission to merge any new PR. Audited main: `37999dbc9e388d3a98166bd1ab3a78d2eb93516f`; cumulative candidate PR15: `85327ac003195e23ff2cfc444f8da14b8452eda1` before this documentation addendum. Updates in this review change documentation/evidence only, not the app, test logic, workflow, version14, package, signing, database or preferences. [Authoritative progress](progress.md), [requirements/status](release-readiness-matrix.md), [audit evidence](test-evidence/integration-review-2026-12-13/report.md).

## Samsung result now recorded

Owner replied “Everything was perfect 100%” to the explicit question about the launcher icon and retained Library/preferences after the launcher update. [Physical confirmation](test-evidence/phase-03-11-launcher/samsung-confirmation.md) records that narrow scope and exact words separately from automated results. No independent phone hash/version readout was supplied. Calls, headphones, removal/relink and spoken TalkBack stay unverified. Themed-icon checks require a newer device; the original symbol's appearance acceptance is not public trademark/Play clearance.

## Outstanding PRs and what later branches contain

All13 PRs below are open, target main and were non-draft/mergeable at the initial snapshot. There are no submitted reviews, review threads or issue comments on them, and no non-PR issues in the queried repository inventory. “Mergeable/CLEAN” is GitHub's merge calculation, not proof of testing or owner approval. Latest-head checks differ from earlier valid milestone evidence.

| PR | Incremental purpose | Initial head | CI at that head / relevant later evidence |
|---|---|---|---|
| [3](https://github.com/rahadul231/YouPlayerTube/pull/3) | Room1, typed repositories and persistent preferences | de3e1eed2b8a | Run24 passed |
| [4](https://github.com/rahadul231/YouPlayerTube/pull/4) | Local import/Library/native playback | 03d088bc4797 | Run28 passed |
| [5](https://github.com/rahadul231/YouPlayerTube/pull/5) | Fitted fullscreen and landscape controls | 7b1165410d41 | Run32 passed |
| [6](https://github.com/rahadul231/YouPlayerTube/pull/6) | Hidden/tappable overlays, inspected media formats | d8250fa3c465 | Run35 failed API37 baseline Compose-plugin resolution before Android execution |
| [7](https://github.com/rahadul231/YouPlayerTube/pull/7) | Opt-in background audio/session notification | 28857d004c17 | Run39 failed API28 baseline Compose-plugin resolution before Android execution |
| [8](https://github.com/rahadul231/YouPlayerTube/pull/8) | Native local-video PiP | 6faad65b4958 | Run43 passed |
| [9](https://github.com/rahadul231/YouPlayerTube/pull/9) | Release-readiness/Recents audit and verification | 28dd2879e094 | Run48 failed API37 baseline Compose-plugin resolution before Android execution |
| [10](https://github.com/rahadul231/YouPlayerTube/pull/10) | Safe metadata removal/relink and accessibility | 6802357daef1 | Run53 passed |
| [11](https://github.com/rahadul231/YouPlayerTube/pull/11) | Ordered session queues, native transport and lifecycle fixes | 823851b62399 | No run attached to final docs head; source/platform mapping in Phase03.9 report, later full regression evidence |
| [12](https://github.com/rahadul231/YouPlayerTube/pull/12) | Multiple import and modern PiP window/decoder correction | 07ac776b3a10 | No run attached to final docs head; full run69 passed at30f4b9c; later regression evidence |
| [13](https://github.com/rahadul231/YouPlayerTube/pull/13) | Displayed-video fullscreen orientation/restoration | 4f0b9ca6c768 | No run attached to final docs head; full run73 passed at567fcb0; later regression evidence |
| [14](https://github.com/rahadul231/YouPlayerTube/pull/14) | Approved original-source launcher resources/code14 | 49394119de4a | No run attached to final docs head; run75 passed28/36, valid API37 job reused from overall-failed74; Samsung launcher result now confirmed |
| [15](https://github.com/rahadul231/YouPlayerTube/pull/15) | Maintainability requirements/current handover/rationale comments | 85327ac00319 | No run at initial head snapshot; run76 build-only passed at696fc4f; full run77 at exact85327ac: build/88JVM and64cases each on36/37 passed; API28 failed baseline plugin resolution twice, runtime unrun; merge gate blocked |

Git ancestry verifies **3 → 4 → 5 → 6 → 7 → 8 → 9 → 10 → 11 → 12 → 13 → 14 → 15**: every head is an ancestor of the next. All PR3–14 heads are ancestors of PR15, with **zero commits unique to an older PR outside PR15**. Thus PR14 includes3–13, and PR15 includes14 plus all its prerequisites. They are cumulative PRs, not independent patches. Earlier behaviour can be intentionally superseded by later fixes; ancestry means history is preserved, not that obsolete code should be restored.

A read-only `git merge-tree --write-tree` simulation of main plus PR15 is conflict-free and produces the exact PR15 tree. No working branch was merged, reset or rebased. [Graph and simulated tree](test-evidence/integration-review-2026-12-13/merge-simulation.json) and [ancestry receipts](test-evidence/integration-review-2026-12-13/ancestry.json) make this reproducible. Recheck remote tips if any branch changes. Repository settings currently allow merge commits, disable automatic branch deletion and enforce no main status checks; these manual gates are therefore essential.

## Follow-up: latest candidate and verified affected gate

[PR16](https://github.com/rahadul231/YouPlayerTube/pull/16), based on PR15/e20116a, adds CI-only resolver diagnostics and evidence. [CI78 follow-up](test-evidence/api28-dependency-resolution/report.md) passes build/88JVM,64API28 cases,4upgrade/replacement checkpoints and2restart outcomes; API36/37 valid CI77 results are reused for identical protected inputs. No app, dependency pin, repository, schema, signing or data change. Old77 remains failed; its exact historical HTTP/service cause was not captured and remains unconfirmed. Empty-cache78 successfully fetches the existing pinned marker/implementation; do not claim logging permanently repaired an external incident. All older heads3–15 are included in16.

The initial13-PR inventory and blocked77 findings above/below are historical inspection evidence. The current proposed top merge target is **PR16**, not15; the history-preserving method, whole-stack review and owner-approval boundaries are unchanged.

## Approved integration procedure — now executed for PR16

**Prefer one cumulative, history-preserving merge of PR16 into main**, after the gates below and explicit owner approval. This includes **all work in PR3–15** plus verified CI diagnostics, not just the handover or icon. Review each original PR's incremental scope before approving that whole stack. It avoids publishing intermediate old revisions merely to satisfy numerical order.

1. Freeze the candidate source at the inspected PR16 tree; permit only the present documentation/evidence addendum before review. Recheck main/head tips and the protected package/schema/preferences/signing/backup/toolchain boundaries. If any executable/test/workflow/resource changes appear, stop and reassess affected checks.
2. Complete the candidate's full build/JVM/lint/API28/36/37 verification and inspect actual test/upgrade/restart reports. Current evidence and failure handling are in the [integration verification report](test-evidence/integration-review-2026-12-13/report.md). A build/runner failure is not a test pass. Reuse valid unchanged-job results, rerunning only a failed affected job when justified. **Do not merge while a required gate is unresolved.**
3. Obtain the owner's explicit approval for this whole cumulative integration and any documented residual risk, with the exact final head/report available. This document itself does not supply approval. No auto-merge is enabled.
4. Use GitHub **Create a merge commit** on PR16 (or the equivalent reviewed merge preserving both parents). Do not squash, rebase-and-merge or cherry-pick the stack: preserving original head ancestry retains traceability and allows GitHub to recognize incorporated PRs. If repository policy forbids merge commits, stop and propose a reviewed alternative rather than changing repository policy.
5. After that approved merge, verify main contains every inspected PR3–16 head and has the expected application tree. Check GitHub's state for3–15: it may automatically mark contained PRs merged; verify individually. If any remain open, report containment and request/confirm any necessary closure separately; do not merge them again or mislabel manual closure as a merge. Do not delete branches/history until review and artifact retention needs are satisfied.
6. Inspect the resulting main push workflow. Reuse premerge proof only with an exact tree mapping; inspect GitHub's resulting merge-source build and require affected runtime checks before another functional release. A failed postmerge gate blocks a new release and calls for a reviewed forward fix, not data reset, history rewriting or secret changes. Update README/handover clone instructions to main once integration is verified, then develop the next approved milestone from main.

The logical dependency order is now3→…→15→16. If the owner explicitly prefers individual PR merges, use that order with merge commits and re-evaluate the evolving candidate at each step. That creates extra intermediate revisions/runs and stale-head blockers; it is not the recommended default. Merging only14 would include3–13 but leave15's handover/comments absent. Merging15 includes14 automatically; merging16 includes15 plus its prerequisite stack. Do not independently apply duplicated feature patches.

Merging Git commits does not install an APK or touch phone data. Keep the owner test certificate, package and code14 for this docs/integration audit. Do not deliver Actions' differently signed test APK as a phone update. A future functional update must have a higher code and the same existing test certificate, with Library/preferences/grant retention verified. No production key, backup policy or app-ID transition is part of this plan.

## Defects, limitations and acceptance gaps

| Type | Finding / disposition |
|---|---|
| Historical CI77 build gate; current78 recovery verified | Baseline Compose2.4.10 resolution failed in old runs35/39/48 and newly on77/API28 in both attempts before emulator execution. Exact repository/cache/network cause is not established. No app test failed there; tests/upgrade/restarts are UNRUN. One affected retry also failed then. CI78 now passes from an empty cache with existing repositories/pins and retained resolver proof. Exact historical transport cause remains unconfirmed; keep failures visible and do not claim a permanent network fix |
| Unresolved intermittent runtime risk | CI74/API36 post-PiP-close background/reopen hit Goldfish decoder CodecException0xe. Later full/repeated checks passed, but precise app/test/emulator cause remains unestablished. Preserve meaningful assertions and rerun affected window checks on future lifecycle/Media3 changes; no new production fix claimed |
| Fixed historical defect, distinct from unresolved risk | PR12 corrected modern PiP window/decoder ownership and a separate font/scroll test defect; later current API36/37 suites pass. Do not confuse it with the later intermittent Goldfish event |
| Verified UI identity defect | About still says Phase03.10 multiple-file import while APK metadata is code14/Phase03.11. Use actual package metadata for artifact identity; schedule a small fix separately, without confusing it with an old delivered APK |
| Verified functional limitation | Library exposes only first100 records and no search/pagination UI, despite existing query foundations; imports beyond that view can be inaccessible in-app |
| Unfinished approved features | Home YouTube/search/embed, Downloads/quality/progress, complete collections/history, repeat/shuffle/sleep/compact player and most settings remain planned/partial per original matrix |
| Physical gaps | Calls/headphone disconnect, removal/relink, spoken TalkBack and wider OEM/codec/large-font behaviour remain unverified. Launcher result does not close them |
| Release-only or overlapping gates | Production identity/secure backups/data migration, privacy/Data safety/licences, current official-policy and Console-specific testing gates remain unverified or blocked; see below |

There are no review-thread/issue-tracker defects to resolve in the queried inventory; that is not evidence of a bug-free app. No new application code is authorized by this audit. Distinguish fixed historical failures from current unverified risk and from genuinely absent features.

## Next unfinished functional milestone: Library search and complete browsing

Recommend the remaining R1 Library work, narrowly scoped to **YPT-019 search/pagination** with YPT-018/020/047/041 regression coverage. Multi-import now makes the first100 limit a practical usability problem. This fits the saved R1-before-R2 plan, needs no Play account/provider credential and builds on existing Room metadata instead of another placeholder screen. Do not start implementation until approved.

Proposed implementation after integration:

- `ui/LibraryScreen.kt`: accessible search/clear, real filtered empty/error/loading states, bounded loading of further results; preserve current sort and selection/queue affordances. No demo items or fake counts.
- `ui/AppViewModel.kt`: saved query and browsing state, cancellation of stale searches, stable IDs/selection across page/sort changes, bounded visible-row availability probes. Preserve DataStore sort; restoring a query must not autoplay or create a second player.
- `domain/LibraryModels.kt` / repository contract: explicit page/query state and stable continuation rules; existing default100/MAX500 query is not a complete all-library solution. Keep queue's100-item bound a separate rule.
- `data/local/LibraryDao.kt` / `data/RoomLibraryRepository.kt`: bounded queries ordered by selected sort plus stable ID tie-breaker, filtered counts and reliable next-page/refresh semantics. Do not load the entire Library into RAM or invent an FTS/schema migration without a measured need. Review performance and schema compatibility before adding an index/migration or dependency; no new library is assumed necessary.

Acceptance: every imported record is reachable beyond100; literal title search (including punctuation), clear and name/date/type sorting work; equal titles do not duplicate/skip rows across pages; new imports/removals/relinks refresh results safely; selection/playing queue survives browsing and filters without deleting metadata; rotation/task restoration retain supported UI state, and app restart/update retain all Library data and sort. Keep errors explicit and preserve original files. Fix the stale About label using actual version metadata in a separately identified small change if approved.

Tests: JVM cancellation/query/selection/page boundaries; real Room100+ records with duplicate titles and each sort, literal search, refresh and error paths; instrumented paging/search/200% portrait/landscape/TalkBack semantics plus existing queue/fullscreen/background/PiP/update-retention regression checks. Test empty,1,100,101 and multiple pages, not merely a mirrored implementation helper. Samsung checklist should verify search and a file beyond the previous first100 view; actual spoken accessibility stays manual. Use Cloud/Actions and a same-key higher-version update; do not uninstall/clear data.

After this: finish R2 saved playlists/favorites/watch-later/history/clear, repeat/shuffle, sleep timer/compact player and settings in reviewed functional slices; then approved authorized-download and YouTube provider workflows. The full roadmap remains intact, not silently reduced to a local-only app.

## Intended app features versus Google Play publication gates

| Intended app requirements | Publication preparation / approval gates |
|---|---|
| Searchable/browsable Library, real collections/history, complete native playback conveniences and settings | Production signing/Play App Signing/upload-key roles, secure private backup/recovery, reviewed transition from installed test certificate with data/grant preservation |
| Rights-gated authorized downloads with actual options/progress/retry/cancel and eligible quality controls | Signed release AAB, accepted current target/device/ABI requirements, pre-launch/internal testing and Console-specific production-access/closed testing when required |
| Authorized YouTube Data API search/trending, provider embed/fallback/error states; never extracted streams/ad bypass/forced background | Privacy policy/Data safety/foreground-service and permission declarations, dependency/licence notices, accurate listing/support/contact/audience declarations and provider disclosures |
| Original design, truthful app states, accessible controls, no fabricated counts or unfinished-feature claims | Public name/icon association/rights review, genuine feature claims, current official Play/YouTube policy review and account setup under owner control |

Some quality work overlaps: crashes, audio interruptions, accessibility, secure data handling and permission correctness matter to the intended app and release quality. Secure update identity, backup/recovery and dependency licence obligations also matter outside Google Play; licence obligations apply to redistribution generally. The store adds its own bundle, declarations, review and account-testing gates. Google Play does not inherently require every item in our58-feature roadmap; those are the owner's approved scope. A narrower first public version needs an explicit scope/listing decision and must not silently remove requirements or advertise missing features. Conversely, completing every feature would not satisfy signing, privacy or store approval by itself.

Current official numeric rules/deadlines/tester quotas and the owner's Console requirements are not verified; do not invent them or treat emulator counts as opted-in Play testing. Follow the official-source checklist in the [release plan](release-readiness-plan.md) when access/account setup is available. No policy-access blocker prevents approved account-independent development. No key generation/rotation, purchase, account change, tester message, store upload or publication is performed here.
