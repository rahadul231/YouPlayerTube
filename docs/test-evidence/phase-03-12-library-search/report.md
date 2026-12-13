# Phase03.12 / YPT-019 — Library search and browsing

Date:2026-12-13 (Asia/Dhaka). Status: IMPLEMENTED, verification pending. No test pass or owner APK delivery is claimed in this initial checkpoint.

## Source and scope

Feature branch `codex/ypt019-library-search` starts at main `4818aefeb049b38924abb76d9e69276048d6cee8`. Documentation-only PR17 remains separate. Version15/name0.0.16-phase03.12; packagecom.youplayertube.app, minSdk26 and existing toolchain/dependencies/Roomv1/backup/source boundaries retained. No player, key, launcher or migration change. Atomic bounded page/count/summary queries and SavedStateHandle state sit behind existing domain/repository contracts; persistent Library metadata/preferences are untouched.

## Verification ledger

| Check | Actual result at this checkpoint |
|---|---|
| GitHub main/branch/source inspection | Verified baseline4818; no AGENTS.md in complete recursive tree |
| New JVM suite | UNRUN — six added cases; CI pending |
| New real Room suite | UNRUN —1005rows/all3sorts, literal search, unchanged-count relink,151-row disk reopen |
| New UI suite | UNRUN —125 synthetic metadata rows backed by a real test WAV, real ExoPlayer queue playback of item112,200%font/small landscape/recreation/removal |
| Existing regressions / Android28,36,37 | UNRUN for new code; previous main evidence is not counted as new-feature verification |
| v14→v15 upgrade/replacement and process restart | UNRUN; workflow pins delivered production baseline4818; independent runner signer only |
| Schema/icon regeneration | UNRUN; CI checks generated schema/resources have no diff |
| Owner-signature verification / final APK | BLOCKED: existing Cloud command executor unavailable; no replacement key generated or CI APK represented as owner-compatible |
| Samsung new-feature checks | UNVERIFIED; no owner result yet |

## Design and limits

50-row pages have no total-entry ceiling. Search covers stored filename/title metadata (literal percent/underscore; ASCII case-insensitive); it does not inspect media bytes or implement Unicode case/accent folding. Queries run through Room's executor;250ms debounce/latest-query cancellation prevents typing from synchronously loading the full Library. Large scans and high offsets still cost SQL work; no hard latency claim without measurements.50-row mapping/visible access checks remain bounded. New query/page survives supported saved-task recreation, not a fresh force-stop promise; Library/sort persist as before.

Queue selection retains insertion order and hidden selections across search/page/sort; explicit removal drops the removed ID. Selection remains capped by existing100-item session-queue policy. Search never narrows or replaces the active playback queue. Library removal/relink actions and playback source checks stay in their existing contracts; no original file deletion or unauthorized provider conversion.

New test fixtures seed metadata only in isolated instrumented app databases; aliases reference one real WAV to verify rendering/playback without copying125files. This is not a claim to import125real documents in that UI test. Existing actual SAF import/grant/recovery regressions remain required. Empty/literal/rapid-query tests retain meaningful assertions; failed or unrun jobs must remain labelled accordingly.

## Samsung checklist after a verified owner-signed update is delivered

1. Install as an update without uninstalling; confirm existing Library/sort/background preference remain.
2. With more than100imports, use Next page past item100, play a later item, return and use Previous page.
3. Search a filename (also a partial/mixed-case name), try a missing name, then Clear search. Check name/date/type sorting and real counts.
4. Select items on different pages and in filtered results; Play selected queue, then Previous/Next. Confirm selection order and all entries stay in Library.
5. Rotate/leave-return while browsing; check fullscreen, background audio and PiP still use the same player. Reopen the app and verify Library/sort remain.
6. At200%font and with TalkBack, find/search/clear/page/queue controls and a later item in portrait/landscape. Report clipped or unreachable controls and spoken labels.
7. Optional isolated copy: remove a later-page entry and relink a moved file; confirm the original file and unrelated entries survive. Existing calls/headphone/spoken-TalkBack/unreported recovery observations remain unverified until reported.

## Delivery blocker

The retained environment contains the existing owner test signer. Its provider status reports running/connected but execution tools still reject it as unavailable after a startup failure. No secrets or key contents were requested or printed. GitHub CI artifacts are isolated test builds, not in-place owner updates. Recover access to the same environment before running the existing fail-closed key guard, comparing certificates/version/checksum and publishing the clearly named owner APK. Never uninstall or clear data to work around this blocker.
