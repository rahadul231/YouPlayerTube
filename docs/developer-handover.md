# Developer handover

Updated 2026-12-12 (Asia/Dhaka). This guide describes the current review tree, not just the older `main`. Follow [progress](progress.md) for evidence and [requirements status](release-readiness-matrix.md) for incomplete scope. Do not infer feature completeness from an interface, table or a successful compilation.

Latest CI-review branch: `codex/api28-dependency-resolution`/[PR16](https://github.com/rahadul231/YouPlayerTube/pull/16), based on this handover branch, retains resolver diagnostics and verifies the previously blocked Android9 gate. [Evidence and historical-cause limits](test-evidence/api28-dependency-resolution/report.md). Application/toolchain/signing/data inputs are unchanged; no merge is performed.

## Get the right source

```sh
git clone https://github.com/rahadul231/YouPlayerTube.git
cd YouPlayerTube
git fetch origin
git switch --track origin/codex/api28-dependency-resolution
git status --short --branch
git rev-parse HEAD
```

`main` at inspection is `37999dbc9e388d3a98166bd1ab3a78d2eb93516f`. PRs #3–#14 are cumulative, unmerged implementation history; this branch includes their code and adds documentation/comments. Review [PR #14](https://github.com/rahadul231/YouPlayerTube/pull/14) and the subsequent handover PR before choosing a ref. Do not reset saved work, merge the stack or replace the repository. After approved integration, update these clone instructions to the integrated ref and its evidence; do not leave a deleted review branch as the handover entry point. For a reproducible build record the full checked-out SHA, dirty status and command. Develop each approved change in a separate branch and PR targeting `main`; disclose its dependency on unmerged work.

## Prerequisites and pins

Use Git, JDK **17**, Android command-line tools/SDK, and Python 3 for evidence scripts. Bash and `adb` are needed for isolated device tests; a Linux KVM-capable runner is needed for the supplied emulator launcher. No Android Studio is required in Cloud/CI. A capable developer workstation can use Android Studio; Windows native build steps are not independently verified here. The owner uses Cloud/CI instead of the 4 GB laptop.

| Component | Checked-in value / authority |
|---|---|
| Gradle | 9.6.0, `gradle/wrapper/gradle-wrapper.properties`; use wrapper, not system Gradle |
| Android Gradle Plugin | 9.5.0, version catalog |
| Kotlin / Compose compiler plugin | 2.4.10; root buildscript and catalog must stay aligned |
| Compose BOM | 2026.09.00 |
| Room / KSP | 2.8.5 / 2.3.13 |
| DataStore / coroutines | 1.3.0 / 1.10.2 |
| Media3 | 1.8.0; API37 adapter uses unstable APIs, review before upgrading |
| SDK | compile/target 37 (target provisional), min 26; platform package `platforms;android-37.0`, build tools 36.0.0 |

[Version evidence/history](versions.md), `gradle/libs.versions.toml`, root/app Gradle files and the workflow are the source of truth. AGP 9 uses built-in Kotlin: do not add the Android Kotlin plugin blindly. Dependencies resolve from Google/Maven Central/Gradle Plugin Portal; no extra repository or YouTube API secret is needed for the implemented local workflow. The wrapper validates its distribution URL but currently has no `distributionSha256Sum` pin; successful execution is not a claim of that checksum control.

Install JDK17 and Android command-line tools from their official distributions. Accept applicable SDK licences interactively; do not commit licences/configuration from a private account. Set `JAVA_HOME` to JDK17, put its `bin` on PATH and set `ANDROID_HOME` to your SDK directory. Add command-line tools and platform-tools to PATH, then:

```sh
sdkmanager --licenses
sdkmanager "platforms;android-37.0" "build-tools;36.0.0" "platform-tools"
java -version
sh ./gradlew --version
```

Alternatively an ignored `local.properties` containing your own `sdk.dir` locates the SDK. Never commit machine paths. In the existing configured Codex Cloud environment only, `source /workspace/setup/android-env.sh` selects the installed toolchain; that absolute script is **not** a clone prerequisite. A missing SDK/network/JDK error is an environment failure, not a passing build. Check the workflow's SDK diagnostic output before changing version pins. Review compatibility and perform a small build gate before any dependency upgrade.

## Build without an owner's signing key

The default Gradle configuration uses Android's debug signing for `assembleDebug`. On a new developer machine that can create a separate development key. It does not recover or replace the owner's key and its APK is not an owner-compatible update. Do not run a debug build in the owner's signing environment if its existing key is absent; stop and follow [signing](signing.md).

A clone can compile and test without private signing material using the **unsigned** release variant:

```sh
sh ./gradlew --no-daemon :app:assembleRelease :app:testDebugUnitTest :app:lintDebug
```

Output: `app/build/outputs/apk/release/app-release-unsigned.apk`. It is a compilation artifact, **not installable or a production release**. No release signing or minification is configured. JVM results: `app/build/test-results/testDebugUnitTest/TEST-*.xml`; readable report: `app/build/reports/tests/testDebugUnitTest/index.html`; lint: `app/build/reports/lint-results-debug.html` and XML. Inspect executed counts/failures/skips, not only Gradle success.

For isolated developer/emulator builds (use your own development signing environment):

```sh
sh ./gradlew --no-daemon :app:assembleDebug :app:assembleDebugAndroidTest :app:testDebugUnitTest :app:lintDebug
```

Outputs: `app/build/outputs/apk/debug/app-debug.apk` and `app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk`. Do not install these onto the owner's phone without the exact certificate/package/version checks in [release procedures](release-and-update.md). Neither command changes the application ID. Reports/APKs remain ignored build outputs; preserve selected sanitized evidence deliberately, not the whole build cache.

A resource-constrained Cloud build may add `-Dorg.gradle.jvmargs='-Xmx4096m -Dfile.encoding=UTF-8' -Pkotlin.compiler.execution.strategy=in-process` on a suitably sized instance. Those flags tune the build process, not app behaviour. Do not run Cloud-sized heaps on the owner's laptop.

## Continue development

Read [architecture](architecture.md), [database/migrations](database-migrations.md), [testing/support](testing-and-support.md), [provider boundaries](provider-boundaries.md), [signing](signing.md) and [release/update](release-and-update.md) before touching their areas. The original ten-screen design and first58 requirements remain approved constraints; illustrative reference claims do not authorize restricted YouTube functionality. The actual approved launcher source is preserved under `artwork/launcher`; regeneration uses `java -Djava.awt.headless=true scripts/GenerateLauncherIcons.java` with JDK17; it must leave checked-in resources unchanged for the same source. No substitute logo or dependency upgrade is needed for this handover.

For each change:

1. Inspect branch/status, repository instructions and latest relevant CI/evidence; preserve work and valid results.
2. State the behaviour and affected boundaries. Keep UI, domain contracts, persistence and platform code separate; use existing injection instead of unnecessary modules/frameworks.
3. Explain **why** in comments only where a reader cannot infer a safety rule, race or platform workaround. Include the affected platform/version and revalidation/removal condition for workarounds. Do not narrate assignments or leave comments contradicting behaviour.
4. Run affected JVM checks and compile the affected Android code. Execute actual Android/database/window checks when relevant; keep failed, skipped and unrun results visible. A compiled test APK is not execution. See [test selection](testing-and-support.md).
5. Update requirement statuses, progress, limits and relevant handover pages with source SHA/commands/evidence. Recheck schema, source eligibility, backup policy, signer and data-preserving update path when affected.
6. Push the branch, open/update an unmerged PR with dependencies, files, tests and limitations. Never merge, publish to Play, rotate keys or uninstall/clear owner data as a routine step.

Current priorities are in the [release plan](release-readiness-plan.md): preserve verified local playback, finish device recovery/accessibility/interruption checks, then separately approve remaining functional milestones and production release gates. Session queue persistence, collection workflows, search/pagination, sleep/repeat/shuffle, most settings, authorized downloads and YouTube integration are not silently supplied by this documentation. About-screen milestone copy can lag APK metadata; verify identity from package metadata, not that string.

[Handover verification](test-evidence/developer-handover/report.md) records what was actually tried. A successful provisioned Linux clone check does not prove an unprovisioned OS setup, Windows build or independent developer walkthrough.
