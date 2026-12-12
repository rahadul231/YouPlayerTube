# API28 dependency resolution — verification recovered, historical transport cause bounded

2026-12-13 (Asia/Dhaka). **Affected API28 gate PASSED; owner merge approval pending. Nothing merged.** [PR16](https://github.com/rahadul231/YouPlayerTube/pull/16), [CI78](https://github.com/rahadul231/YouPlayerTube/actions/runs/49027560488), source **2b798d7e03d30fa2414288b0f72641b18f65e620**. Later report/documentation commits do not change the tested workflow/helper or application/test/config inputs.

## Exact failure and classification

CI77 attempt1/API28 job150749009783 and attempt2/job150753686803 stopped at the **v13 upgrade-baseline root build.gradle.kts line17**, before emulator creation or Android test execution:

```text
Plugin [id: 'org.jetbrains.kotlin.plugin.compose', version: '2.4.10', apply: false] was not found in any of the following sources:
- Plugin Repositories (could not resolve plugin artifact 'org.jetbrains.kotlin.plugin.compose:org.jetbrains.kotlin.plugin.compose.gradle.plugin:2.4.10')
Searched in: Google, MavenRepo, Gradle Central Plugin Repository
```

Both attempts remain failed historical evidence in [the integration report](../integration-review-2026-12-13/report.md). The message is an aggregate plugin-resolution error; it does **not** record an HTTP status, TLS/DNS failure or specific dependency-service incident. A precise historical network/service cause cannot be recovered from that output. Do not invent an outage or claim a permanent network repair.

Verified distinctions:

| Hypothesis | Evidence and conclusion |
|---|---|
| Missing repository, wrong Compose pin or changed baseline settings | No such defect found. Baseline and candidate buildscript/settings/catalog/wrapper are identical. CI78 starts with an **empty Gradle cache**, downloads the exact2.4.10 marker POM from configured Maven Central, resolves the plugin, downloads its implementation POM/module/Gradle813 JAR, and builds both baseline/current APKs. No repository/version change was necessary |
| Android9 Compose/runtime incompatibility | Not shown by the failed jobs: they stopped before Android started. The new actual API28 suite passes64cases |
| Success requires a warm cached plugin | Not supported: CI78 explicitly reports no Gradle User Home cache and downloads the marker and implementation. Earlier successful API36 also had no cache; absence of cache alone is not the cause |
| Network/dependency-service delivery failure | Consistent with a transient resolution failure under otherwise working settings, but the exact old transport/service/cache mechanism is **unconfirmed**. No current Java transport-error signature appears in the new resolver trace. Do not label this a proven Maven Central/Plugin Portal outage |
| “Resource missing” in the successful trace | Normal repository probing includes absent Kotlin artifacts on Google Maven and a HEAD for a marker JAR. The marker is POM packaging, not a required JAR. These misses are followed by successful resolution and must not be mistaken for the earlier aggregate failure |
| Logging fixed a repository or network | No: logging does not change resolution semantics. **Recovery is verified; a permanent external-cause fix is not claimed.** The retained observability addresses the prior evidence gap if the delivery failure recurs |

[Selected actual CI resolver lines](ci78-resolver-proof.json) prove empty cache, the Maven Central download and successful marker/implementation resolution. [Baseline transcript excerpt](baseline-resolution-excerpt.txt) preserves relevant original resolver lines; unrelated transforms are omitted. The complete transcript is retained in the hash-verified original Actions artifact, with its digest recorded in [API28 results](ci78-api28-results.json). [Cloud public POM probes](cloud-public-metadata-probe.json) separately verify200/expected XML version for both configured marker endpoints and the implementation. Python urllib is a different client/environment; those probes alone were never treated as Java/CI readiness proof.

## Changes made, without masking the gate

Only `.github/workflows/android.yml`, a diagnostic helper and documentation/evidence change. The baseline invocation now retains `--info --stacktrace` output via tee, with explicit `set -euo pipefail`. A synthetic nonzero pipeline check confirms the original failure exit17 remains17 and subsequent commands do not run; [result](pipefail-check.json). This is an infrastructure check, not an extra Android/JVM test.

`scripts/diagnose-compose-resolution.py` (Python3.11+, available on Ubuntu24.04) probes the public pinned marker/implementation POMs **after an earlier build failure**. It prints only public status/coordinates/digests and allowlisted headers, not credentials, arbitrary environment or private files. Its result cannot override the failed Gradle step. In CI78 this failure-only step is **SKIPPED** because building succeeded, not counted as a passing CI probe; its actual Cloud positive execution is recorded separately. Future failures will retain the Gradle trace plus same-runner public endpoint observations, while distinguishing urllib from Java transport.

No blind retry of CI77 was made. CI78 was one targeted run with changed diagnostic commands, not repeated unchanged invocations. No dependency upgrade, extra repository, insecure TLS, alternate signing key, baseline skip, test exclusion, assertion change or continue-on-error on a required gate. If recurrence occurs, use the saved transport evidence to repair the demonstrated cause; do not loop retries or switch pins on speculation.

## Actual results

| Check | Executed result |
|---|---|
| CI78 workflow | **SUCCESS**, build and API28 jobs; [metadata](ci78-run.json) |
| App/test APK compilation and deterministic artwork regeneration | PASS |
| JVM | **88 executed**,0failures/errors/skips;12raw XML suites in ci78-jvm; [result](ci78-build-results.json) |
| Lint | **0errors / 26warnings**, [raw XML](ci78-lint-results-debug.xml); retained, not suppressed |
| Android9/API28 full suite | **64 executed**,0failures/errors/skips; [raw XML](ci78-api28/TEST-device.xml), [raw runner](ci78-api28/device-tests.txt) |
| v13→v14 upgrade plus current replacement | **4 separate single-test checkpoints** passed, prepare/verify transcripts under ci78-api28; no uninstall |
| Real process-death/task and force-stop/fresh-launch | **2 actual outcomes** passed, timestamped PASS lines in resolver-proof.json; not counted as JUnit cases |
| API36/API37 | **REUSED** CI77:64cases each,4checkpoints+2restart outcomes each; not rerun or counted as CI78 executions |
| Owner physical device | **UNRUN this CI task**; prior Samsung launcher/Library/preference confirmation remains separate |

The suite retains all import/duplicate/Room/recovery/accessibility, queue, format, fullscreen/rotation/orientation, background notification/Stop and native PiP checks; no required case was disabled. Synthetic upgrade rows, persisted grants/preferences and private marker bytes were retained. They are emulator fixtures, not direct phone-data inspection. Schema remains1, so replacement is not proof of an unimplemented future SQL migration.

[Preserved input object hashes](preserved-inputs.json) prove the entire app tree, Gradle configuration, emulator/test/restoration scripts, owner-APK verifier and requirements are unchanged from the successful CI77 API36/37 source85327ac. That establishes valid reuse rather than re-executing unaffected platforms. Original failed/unrun evidence remains intact. The older intermittent API36 Goldfish event remains unestablished in cause despite later passing runs; this task does not claim to fix it.

Downloaded artifact ZIP digests match GitHub's published manifest. Raw nonzero-suite XML, four formatted single-test transcripts and actual restart lines were checked independently of Gradle task success. Nonraw `am instrument -w` checkpoint output has suite/OK1 rather than a raw runner-code marker; raw64-case output has OK64 and runner completion. [Build](ci78-build-results.json) and [Android](ci78-api28-results.json) map source/run/job/artifact/hash. Raw transcripts retain their emitted end-line whitespace; authored source/docs checks exclude raw .txt evidence only.

## Merge proposal and unchanged owner setup

PR16 is based on PR15/e20116a and therefore includes all unmerged PR3–15 work plus these CI-only diagnostics/evidence. Proposed integration is **one history-preserving merge commit of PR16 into main**, only after the owner explicitly approves the whole cumulative scope and the final head/report. This supersedes the earlier PR15-as-top-candidate plan. Recheck tips/merge tree, verify main/older PR states and resulting main CI after any approved merge; no squash/rebase/cherry-pick, automatic merge or branch deletion. [Full integration plan](../../integration-plan-2026-12-13.md).

No application change/version bump or owner update APK is needed. Packagecom.youplayertube.app, code14, Room1, DataStore preferences, allowBackup=false, original artwork and completed playback features remain. Owner signing key/passwords were never read, copied, uploaded, generated or rotated; CI uses isolated test signing and its artifact is **not** an owner-compatible update. No uninstall, data reset, Play purchase/account/upload/publication. No outside action is needed to complete this verification; merge approval remains the next owner decision. Historical transport-cause uncertainty is disclosed rather than presented as a proven service fix.
