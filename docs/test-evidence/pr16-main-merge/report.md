# Approved PR16 merge and main verification — 2026-12-13 (Asia/Dhaka)

**MERGED under explicit owner approval; main CI79 SUCCESS and verification complete.** This documentation follow-up is separate from the approved merge, contains no application changes and must not be merged without its own review/approval.

Owner approved Create a merge commit for PR16, preserving PR3–15 history, provided head8714f93 and reported checks still applied. Preflight verified full head8714f930ab0713d2bbedd8c1498f958865f85496, unchanged main37999dbc9e388d3a98166bd1ab3a78d2eb93516f, clean worktree, unchanged older heads, mergeable/non-draft PR, live passing CI78, identical tested app/workflow/helper inputs and valid live original CI77 API36/37 results. Stored raw XML/digests verified. No new unreviewed change was added to PR16.

GitHub merge API used methodmerge with expected full head SHA (race guard), producing **4818aefeb049b38924abb76d9e69276048d6cee8**. [PR16](https://github.com/rahadul231/YouPlayerTube/pull/16), [merge commit](https://github.com/rahadul231/YouPlayerTube/commit/4818aefeb049b38924abb76d9e69276048d6cee8).

Verified parents, in order:
- old main37999dbc9e388d3a98166bd1ab3a78d2eb93516f;
- approved head8714f930ab0713d2bbedd8c1498f958865f85496.

Main tree010d847b8d5df0540b978992ca08a0d8a47d80bf equals the approved head's tree. All PR3–15 heads are ancestors of main. GitHub automatically reports **PR3–16 MERGED**; none was manually closed or independently reapplied. All premerge development branches still exist. No squash, rebase, branch deletion, key/app-data operation or Google Play action. [Structure receipt](structure-check.json), [merge object](merge-commit.json), [PR states](pr-statuses.json), [preflight](premerge-check.json).

## Actual postmerge CI79 results

Automatic push [Actions79](https://github.com/rahadul231/YouPlayerTube/actions/runs/49064237351) completed **SUCCESS at exact main4818aef**, with all four jobs passing. These are new main executions, not premerge77/78 results relabelled as main checks. [Run metadata](ci79-run.json), [build result](ci79-build-results.json), [Android result mapping](ci79-android-results.json).

| Gate | Actual result |
|---|---|
| Build/artwork generation/app and test APK compilation | PASS; job150922712475 |
| JVM | **88 executed**,0failures/errors/skips;12raw XML suites under ci79-jvm |
| Lint | **0errors / 26warnings**; [raw report](ci79-lint-results-debug.xml); warnings retained |
| API28 | **64 executed**,0failures/errors/skips; [raw XML](ci79-api28/TEST-device.xml), job150922712705 |
| API36 | **64 executed**,0failures/errors/skips; [raw XML](ci79-api36/TEST-device.xml), job150922712690 |
| API37 | **64 executed**,0failures/errors/skips; [raw XML](ci79-api37.0/TEST-device.xml), job150922712680 |
| Each API's signed upgrade/replacement | **4 separate single-test checkpoints** passed: v13prepare→v14verify and currentprepare→replacement→verify; raw transcripts beside each suite |
| Each API's process/task restoration | **2 actual outcomes** passed; timestamped PASS excerpts in ci79-api*-restart-proof.json |

Downloaded build/platform ZIP SHA256 values match the GitHub artifact manifest. Raw runner completion/OK64 and XML counts were checked, rather than inferred from compilation. Formatted single-test transcripts name UpgradePersistenceTest and endOK1 without failure/abort; raw suite transcripts additionally retain runner completion. The retained two actual restart PASS lines come from each completed job's logs, not shell-code echo. Counts/checkpoints/outcomes remain separate; no zero-test, skipped or unrun step is claimed passed.

No job retry was needed for79. Original failed/unrun77 and other historical attempts remain preserved as failures/unrun in their original reports; successful79 does not rewrite them. The current baseline builds succeeded on all three platforms without any dependency-pin/repository change. The exact past network/service cause and old intermittent Goldfish cause remain unconfirmed; a passing current suite is not a permanent-root-cause-fix claim.

## Remaining failures, warnings and gaps

**No failed job or test in main CI79.** Lint has26warnings, not errors. Known historical risks/unverified physical checks remain distinct: exact old Compose transport cause, intermittent Goldfish-window risk, actual Samsung calls/headphone disconnection/removal/relink/spokenTalkBack and wider codec/OEM/performance/Play-policy gates. No new phone test was conducted. Earlier Samsung launcher/Library/preference confirmation is retained in its reported scope; unfinished app features remain in the requirements matrix. No claim of full66-requirement acceptance or production readiness.

This separate documentation-only follow-up updates progress and main clone instructions and preserves the postmerge receipts. Its application/workflow/test/signing inputs equal main4818aef; main stays at4818aef until another owner-approved merge. No new runtime test is needed for these documentation edits; authored relative links/source scope and evidence hashes are checked separately.

App version14, packagecom.youplayertube.app, minSdk26, Room1, preferences, allowBackup=false, owner test signer and completed features unchanged. CI debug artifacts are isolated test-signing builds, not owner-compatible phone updates. No new phone installation or Samsung acceptance is claimed. Current exact historical Compose transport cause and older intermittent Goldfish risk remain bounded by their existing reports; no production signing/policy/Play acceptance is implied.
