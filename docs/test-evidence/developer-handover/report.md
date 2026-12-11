# Developer handover verification — 2026-12-12 (Asia/Dhaka)

## Scope and source

Documentation and rationale comments only, incremental to PR14 at `49394119de4a7ad036874b5ed8421d640f9c707f`. Build-tested handover source: **`696fc4fd3f7f43f7daa55ae18f15c6c691e13cb4`**. Subsequent commits finalize documentation/evidence only; no executable changes require repeating these checks. [PR15](https://github.com/rahadul231/YouPlayerTube/pull/15) is stacked on the unmerged PR3–14 history, targeting main; no merge performed.

Original58 requirement table rows are identical to the baseline. Eight owner-requested maintainability/handover requirements YPT-059–YPT-066 bring the total to66. Eight Kotlin files add rationale comments with identical executable token streams (strings preserved during comparison). Build configuration, manifest/package, version14, resources, schema1, backup policy and signing configuration are unchanged. No private key copied, generated, inspected or changed. No owner-data operations or new update APK.

## Newly executed checks

| Check | Result / evidence |
|---|---|
| Fresh remote source clone | PASS: branch cloned from GitHub at696fc4f, initially clean with no local.properties, project .gradle/build directories or private signing files; [provenance](clone-provenance.json) |
| Unsigned release compilation | PASS: JDK17/SDK37 provisioned Codex Cloud, Gradle wrapper9.6.0, 83tasks executed in3m11s; [raw build](cloud-clone-build.txt), [results](clone-results.json) |
| Cloud JVM | PASS: **88 executed**, 0 failures/errors/skips, 12 XML suites in this directory; actual test task executed, not NO-SOURCE/UP-TO-DATE |
| Cloud debug lint | PASS with warnings: **0 errors, 19 warnings**; [raw XML](lint-results-debug.xml) |
| Unsigned output identity | PASS: actual packagecom.youplayertube.app/code14 from [badging](unsigned-release-badging.txt); signature verification appropriately rejects this **unsigned, non-installable compilation artifact**, not a phone update |
| Actions76 build-only | PASS at696fc4f: debug APK + Android-test APK compilation, lint, deterministic artwork regeneration/resource-diff check and **88 JVM executed, 0 failures/errors/skips**; [run](https://github.com/rahadul231/YouPlayerTube/actions/runs/48876645552), [run metadata](ci76-run.json), [raw job log](ci76-build-job.txt), [parsed results](ci76-results.json), per-suite XML under ci76-jvm |
| CI debug lint | PASS with warnings: **0 errors, 26 warnings**; [raw XML](ci76-lint-results-debug.xml). Seven additional notices versus Cloud are two AndroidGradlePluginVersion and five GradleDependency version advisories; pinned sources are unchanged. No warning suppression or dependency upgrade |
| CI signing separation | PASS as a test-build safeguard: [result](ci76-signing-result.txt) says its signer **differs from owner**. This CI APK is not delivered as an owner-compatible update |
| Requirements, comment-only/config equality and local links | PASS: [static record](source-and-links.json). Original58 rows unchanged; IDs059–066 unique; all checked relative links resolve. Token equality is source inspection, not an Android runtime test |

Cloud command, in a fresh clone after selecting the already installed toolchain:

```sh
sh ./gradlew --no-daemon -Dorg.gradle.jvmargs='-Xmx4096m -Dfile.encoding=UTF-8' -Pkotlin.compiler.execution.strategy=in-process :app:assembleRelease :app:testDebugUnitTest :app:lintDebug
```

Source remained clean after the clone build, including KSP schema export. Shared pre-existing dependency cache/JDK/SDK were used; no build outputs, local.properties or key were copied into the clone. This establishes the portable unsigned build route on a **provisioned Linux Cloud** machine, not complete setup on a blank OS. The unsigned output's hash is recorded only for compilation provenance; it must not be installed. Owner v14 APK and signer remain the earlier delivered artifacts.

Actions dispatch: `gh workflow run android.yml --ref codex/developer-handover -f api=build-only`. CLI log download hit an access denial; the connected GitHub job-log/artifact API retrieved the public evidence successfully. The verification artifact ZIP's digest matches its GitHub manifest; selected raw XML was preserved and parsed rather than inferring counts from task completion. No credentials/download tokens are included here.

## Reused and unrun checks

**UNRUN this revision:** all Android runtime/emulator tests (device job deliberately SKIPPED by build-only input), phone installation/physical acceptance, clean OS SDK provisioning, Windows build, independent-developer walkthrough, key backup/restore, production signing/Play submission and any future schema migration. Compiling Android tests is not executing them.

**REUSED functional evidence:** no executable app/test changes in this task; [Phase03.11 final report](../phase-03-11-launcher/report.md) retains CI75's64 Android checks each onAPI28/36 and CI74's successful API37 job plus separate retention/restart outcomes. Those are previous named runs, not new passes here. The earlier failed attempts and intermittent API36 Goldfish codec error remain documented; no claim of a new app fix or established root cause. Current source comparison supports reuse of the same application logic; a future runtime change must select and execute affected tests.

**PHYSICAL, previously user-reported:** Samsung portrait/landscape fullscreen orientation, multiple import/duplicates and other specifically reported playback/background/PiP checks remain separate from automation. Latest launcher acceptance, removal/relink, spoken TalkBack, incoming calls and headphone disconnect remain unverified. No phone action is needed for this documentation/comment update.

**BLOCKED / unfinished:** owner-held encrypted key backups/tested restore, approved production signing/migration and current official-policy/Console review; functional placeholders and incomplete collection/search/download/settings workflows remain listed in the [requirement matrix](../../release-readiness-matrix.md) and [handover](../../developer-handover.md). Documentation does not close those gates.

Evidence handling: decoded external job/Cloud logs retain their emitted trailing whitespace. An unrestricted Git whitespace check reports those raw log lines; the authored source/documentation whitespace check passes with only those two raw log files excluded. No application/test assertion or lint warning was disabled. `SHA256SUMS` covers the preserved report files; no private signing material is present.
