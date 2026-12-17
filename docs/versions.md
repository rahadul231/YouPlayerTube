# YouPlayerTube — Versions and verified build evidence

## Phase03.16 review — versionCode19, verified automation

Phase 03.16 playback history is IMPLEMENTED / TESTED in automation on unmerged PR23, based on all of unmerged PR22/c2062cd. CI100 attempt1 at **346ec7beb046caf70042583d5408e455d2b1066a** passes **122 JVM tests;12 focused Android cases EACH API28/36/37;104 full Android cases EACH API28/36/37**, with 0 failures/errors/skips. Five separate v18→v19/replacement/post-real-restart retention checkpoints and two actual restart outcomes pass per platform. Lint:0errors/26warnings; artwork check passes. Owner-signed code19/name0.0.20-phase03.16 matches actual delivered v18 certificate and all392 CI application payloads. [Exact filename/source/checksum, raw evidence and retained failures](test-evidence/phase-03-16-history/report.md). Default recording ON when the new key is absent; OFF retains prior history and skips future actual starts/resumes. Roomv1, old preferences, package/key/backup, Library/playlists/collections/files/grants and existing playback are preserved. Samsung v18 is owner-accepted; **v19 remains physically UNVERIFIED**. No merge, branch deletion, signing rotation or Play publication.

## Phase03.15 review — code18, automated verification passed

Later owner update: the listed Samsung v18 Favorites/Watch Later checks passed as owner-reported results. The UNVERIFIED statement in the original delivery checkpoint below describes the earlier delivery, not the current owner acceptance. [Acceptance record](test-evidence/phase-03-15-collections/samsung-v18-acceptance.md).

Phase03.15 Favorites/Watch Later is IMPLEMENTED / TESTED in automation on unmerged PR22. Exact app/test/workflow source **fee0b1cc41b80efe3ff4a9671dba88d02100e2ed** passes CI98 attempt1: **114JVM;11focused Android cases EACH API28/36/37;92full Android cases EACH API28/36/37**,0failures/errors/skips. Five separate retained-data checkpoints and two actual restart outcomes pass perplatform; CI lint0errors/26warnings and artwork regeneration pass. Cloud114JVM/build/lint0errors19warnings also pass; guarded final assembly reuses unchanged tasks, not a new test execution. Existing-key owner **v18 /0.0.19-phase03.15** APK matches delivered17certificate and all392tested CI98payloads. Exact filename/source/checksum and retained92–97failures/unrun gates are in the [final report](test-evidence/phase-03-15-collections/report.md). App dialog focus and request-conflation defects are corrected; distinct native editor text-entry synchronization is corrected with original assertions/budgets preserved. No schema/permission/dependency/backup/platform/player change; all66requirements/artwork preserved. **Samsung v18 is UNVERIFIED**; prior owner17acceptance and encrypted-key backup/restoration remain separate. History remains separate; no PR merge, branch deletion or Play publication.

## Historical PR20/21 main integration — 2026-12-17

Current main **213991af4160142a41e4be160638e11a73ffda01**, code17/name0.0.18-phase03.14. Original reviewed headsdec055c6 and184efc9 were unchanged. First merge05cc91f passed CI89 (94JVM/71Android perAPI28/36/37 plus4retention checkpoints+2restart outcomes each,0failures/errors/skips, lint0errors/25warnings) before21 merged. CI90 at213991a passes103JVM/81Android cases EACH onAPI28/36/37,0failures/errors/skips,5retention checkpoints+2actual restart outcomes each, lint0errors/26warnings and artwork regeneration. Both89/90 pass attempt1; original candidate evidence remains separate. [Actual receipts/results](test-evidence/pr20-pr21-main-merge/report.md). All history/branches preserved; package/key/schema/preferences/backup unchanged. No new APK/phone install/key operation or Play publication. PR19 remains open for separate revised-head approval.

## Phase03.14 — saved local playlists, 2026-12-16

VersionCode **17**, versionName **0.0.18-phase03.14**, source55b28408643f79a1aeea3ea01c0cdf20bdf145af, higher than owner-accepted16. Existing package/signer, Roomschema1, preference keys, backup policy, permissions, dependencies, SDK and toolchain pins remain unchanged; no SQL migration. Owner APK SHA256a838d12aa12a36623c17e58399013a44059b61db41c3266331fc056f884c1466; all392uncompressed payloads match tested CI88. No release/Play publication.

CI88 passes103JVM, focused10,81Android cases perAPI28/36/37;0failures/errors/skips, lint0errors/25warnings. Each platform passes5retention checkpoints (v16→v17/replacement/post-restart) and2actual navigation-restart outcomes. Earlier failed86 and initial successful87 evidence/source mappings remain separate. [Complete report/limits/phone checks](test-evidence/phase-03-14-playlists/report.md). Samsung v16 and the listed v17 checks now have scoped [owner-reported acceptance](test-evidence/phase-03-14-playlists/samsung-v17-acceptance.md); this is separate from automated tests. Final report-only head reuses exact-input results without claiming another execution.

## Phase03.13 — PiP surface-lifetime correction, 2026-12-16

Version code **16**, version name **0.0.17-phase03.13**, higher than owner-accepted v15. Application build source **9b3823261649d5f97516f75fbf323321cb309536**. Test-only9e77cbc strengthens paused-PiP screenshot synchronization without changing production bytes. No SDK, toolchain, dependency, manifest/package, permission, Roomv1/schema, preference-key, backup-policy, signing configuration or artwork change.

Owner APK assembled in Cloud with existing-key fail-closed guard and verified owner certificate/package/code; SHA256 `6680d050fdf94cd894ad14c2f8377b90649bedab35b5e4723fe44ade6462ce7b`. CI84 passes94JVM,71Android cases perAPI28/36/37, focused8/8 and update/restoration gates; lint0errors/26warnings. Strengthened CI85 passes focused9/9,94 JVM and71 Android cases perAPI28/36/37 plus all update/restoration gates;0 failures/errors/skips, lint0 errors/26 warnings. The final evidence-only commit reuses these exact-input results without a new execution. Exact source mapping, before/after failures, raw cases, screenshot evidence, update receipt and remaining codec/phone uncertainty: [investigation report](test-evidence/api37-pip-surface/report.md). No new production signer or Play release.

## Historical approved PR17/18 integration — CI81/82 checkpoint

Final main `9ff8406b9eee696147659e6232e92a05aed45285` incorporates reviewed17/936e604 and18/6e838e6 through two ordered merge commits. Main CI81 at40ad3ab passed88JVM/64Android per28/36/37 and all update/restart gates before18 merged. CI82 at9ff8406 passed94JVM and69Android per28/36 but attempt1 failed1of69API37 cases with an abandoned-surface/AVC error; follow-up37gates were unrun. One unchanged-source37 rerun passes69cases/all update-restart gates; latest82SUCCESS reuses the passing build/28/36 executions. Original failure and root-cause risk stayopen in the [actual results](test-evidence/pr17-pr18-main-merge/report.md). No result is inferred from the presence of an APK.

Code15/name0.0.16-phase03.12, package, owner signing expectation, toolchain/dependency pins, Roomv1/schema, DataStore and backup policy remain as reviewed. No new owner APK, key operation or phone install is performed. Current follow-up changes documentation only and stays unmerged. Samsung acceptance and encrypted test-key backup/restore remain scoped owner reports; production signing and Play publication are separate and unauthorized.

## Approved main integration — 2026-12-13

PR16 merged at4818aefeb049b38924abb76d9e69276048d6cee8 with parents37999db and approved8714f93; tree identical to the approved head. Application code14/name0.0.15-phase03.11, toolchain/dependency pins, schema, backup and signer setup unchanged. Automatic main CI79 SUCCESS:88JVM,64Android tests perAPI28/36/37 with0failures/errors/skips;4separate replacement checkpoints+2restart outcomes each; lint0errors/26warnings. Raw evidence verified. [Postmerge evidence](test-evidence/pr16-main-merge/report.md). No new owner APK, key operation, branch deletion or Play publication.

## API28 resolver verification — 2026-12-13

No version/dependency/repository change: current code14/name0.0.15-phase03.11 and verified JDK17/Gradle9.6.0/Kotlin2.4.10/SDK37 remain. CI78 empty-cache baseline resolves the exact published Compose marker and implementation, builds both APK pairs and passes88JVM/64API28 cases plus retention/restoration. API36/37 reuse identical-input77 evidence. Exact old77 HTTP/service cause remains unconfirmed; no speculative upgrade or permanent-network-fix claim. [Full report](test-evidence/api28-dependency-resolution/report.md). No new owner APK/signing action.

## Phase03.12 — YPT-019, 2026-12-13

VersionCode **15**, versionName **0.0.16-phase03.12**, higher than delivered14. Existing package, owner signer requirement, Roomv1 identity, preferences/backup, SDK and pinned toolchain/dependencies remain unchanged. Search/pagination changes queries and UI state, not stored records. CI pins integrated main4818 as production v14 baseline for upgrade tests and checks exported schema/resources for drift. CI80 at3c360333 passes assembly/lint,94JVM and69Android cases per28/36/37, with4upgrade/replacement+2restart outcomes each. At the original CI80 checkpoint owner-APK verification was blocked by Cloud access. The owner now reports successful Samsung v15 acceptance and encrypted key-backup/restore completion; no installed APK/certificate receipt is independently supplied. Commands work again. Complete evidence/limits are in the [milestone report](test-evidence/phase-03-12-library-search/report.md); an isolated CI signer is never an owner-compatible delivery. No key generation/rotation or production signing change.

Current review downloads/hashes/parses the existing CI80 XML:94JVM and69Android cases per28/36/37,0failures/errors/skips, lint0errors/26warnings. No tests/builds rerun, new APK/version bump, key operation or production signing change. [Acceptance](test-evidence/phase-03-12-library-search/samsung-acceptance.md), [integration plan](pr17-pr18-merge-plan.md).

## Integration review — 2026-12-13

Application code14/name0.0.15-phase03.11, SDK/toolchain/dependencies/schema unchanged. Full Actions77 at85327ac passes build/88JVM and64Android cases each on36/37, but both API28 attempts fail baseline Compose2.4.10 resolution before emulator/runtime; overallFAILED, API28 checksUNRUN. No compatibility downgrade, dependency upgrade, signing change or new APK. [Exact results and blocker](test-evidence/integration-review-2026-12-13/report.md), [merge plan for approval](integration-plan-2026-12-13.md).

## Developer handover verification — 2026-12-12

No dependency, SDK, schema or application-version change: code14/name0.0.15-phase03.11 retained. Fresh remote clone at696fc4f compiled unsigned release with JDK17/Gradle9.6.0/SDK37 and existing pinned AGP9.5.0/Kotlin2.4.10/Room2.8.5/KSP2.3.13/DataStore1.3.0;88JVM executed, lint0errors/19warnings. Actions76 build-only passed debug/test-APK compilation,88JVM and lint0errors/26warnings (seven additional available-version advisories). These establish compatibility of the pinned build here, not that every pin is the newest available version. No automatic upgrade. [Portable setup](developer-handover.md), [raw evidence/limits](test-evidence/developer-handover/report.md). Android runtime checks reused only for unchanged executable source; no new phone or production-signing result.

## Phase03.11 — original launcher artwork, 2026-12-12

Code14/name0.0.15-phase03.11 upgrades delivered13 with the same existing owner test certificate. Only manifest icon/roundIcon references, launcher resource files and version change in production; application Kotlin, dependencies, SDK/toolchain, schema/preferences/backup/package/signing configuration remain unchanged. Owner source image preserved and deterministic JDK resource generation adds no runtime dependency. Verified Cloud build/lint0errors19warnings; CI75 passes88JVM and64Android cases on28/36, with valid64API37 job reused fromCI74 for unchanged production source. Each platform has4upgrade/replacement+2restart outcomes; extra36current3repeats and baseline3controls pass. Earlier failures retained separately; isolated36decoder event root cause unestablished. API33+ themed representation is version-scoped; actual Android9 normal-colour fallback verified. Owner certificate matches13; APK SHA256b368b4d415a624f599c011bc99a0ffdcae749eab78a0f94a1710d4bef1ce04a9. [Results and phone limits](test-evidence/phase-03-11-launcher/report.md).

## Phase 03.10.2 — explicit fullscreen orientation, 2026-12-11

Version code13/name `0.0.14-phase03.10.2`, higher than delivered12. Existing owner test certificate is required by the Cloud build guard and APK verifier. No toolchain/dependency, package, Roomv1/schema, preference key, backup policy, permission or signing configuration change. Window orientation uses existing platform APIs and Media3 output-size events. Verified Cloud assembly/88 JVM/lint0errors12warnings; Actions73 passes88 JVM and61 Android cases plus4upgrade/replacement+2restart outcomes on each API28/36/37. Actual owner v12/v13 certificates match. APK SHA256 e7b24a5b1e8b2807dc5ddaf78cde1c1f2a2ec06c58a52bb0a2d9adb44f100300. Samsung acceptance remains unverified. [Results and retained failures](test-evidence/phase-03-10-2-orientation/report.md).

## Phase 03.10.1 — PR12 lifecycle verification

Version code12/name `0.0.13-phase03.10.1` upgrades delivered owner code11 with the same existing test certificate. No toolchain/dependency, Roomv1/schema, preference-key, permission, backup policy, package or signing configuration changes. Existing Media3 stop/prepare and surface-detach APIs coordinate the finishing/invisible window while retaining the application player/queue/position; background audio remains service-owned. Retired window callbacks cannot reconfigure PiP. No new codec selection/factory override. CI69 passes81 JVM/build/lint and56 Android cases+upgrade/restart checks per API28/36/37. App sourcec0def2f; test-only synchronization revision30f4b9c leaves that app unchanged. [Verification and limitations](test-evidence/phase-03-10-pip-verification/report.md). Production signing/Play readiness remain separate.

## Phase 03.10 — approved 2026-12-10

Version code 11/name `0.0.12-phase03.10`, same existing owner test signer/package/minSdk26/compileSdk37/targetSdk37 provisional. OpenMultipleDocuments comes from the existing AndroidX Activity dependency; no dependency/toolchain/schema/permission/backup/signing configuration changes. Player/Media3 behavior is unchanged; two ineffective modern-decoder trials were excluded. The existing modern PiP close/reopen check remains a documented blocker. Exact tested sources and final results: [batch import report](test-evidence/phase-03-10/report.md).

## Phase 03.9 — 2026-12-10

Version 10/name0.0.11-phase03.9 upgrades owner version9 with the same test certificate. Existing Media3 native playlist APIs provide the application-scoped queue; Android MediaSession/MediaStyle supplies matching transport/queue metadata. No dependency, toolchain, permission, schema, backup-policy or signing-configuration change. Queue persistence/saved playlists remain separate from this session workflow. Media3 remains1.8.0; a guarded API 37 renderer adapter uses its existing placeholder-surface API. Final source7492f2d passes73 JVM/build/lint checks; device results reuse unchanged API 28/36 and focus API 37 as documented. Actual results: [queue verification report](test-evidence/phase-03-9/report.md).

## Phase 03.7 — 2026-12-09

No dependency/toolchain pin changes. Native Android PictureInPictureParams/RemoteAction use the existing shared Media3 1.8.0 player. Version code8/name0.0.9-phase03.7 updates owner code7; same public signing certificate, Room v1, package/minSdk26 and backup policy. [Actual execution and owner APK evidence](test-evidence/phase-03-7/report.md).

## Phase 03.6 — 2026-12-09

No dependency or toolchain pin changes. Existing Media3 1.8.0 supplies the single player; Android framework MediaSession/MediaStyle supplies system transport controls. Version code 7/name 0.0.8-phase03.6 updates owner code 6 with the same verified certificate. New foreground media-playback/wake-lock permissions support opt-in local playback only. Room v1, backup policy, package and minSdk 26 remain. Actual executed results and limitations: [Phase 03.6 report](test-evidence/phase-03-6/report.md).

## Phase 03.4 — 2026-12-09

No new dependency/toolchain pin. Existing Media3 1.8.0, Compose, Room/KSP/DataStore and Gradle/AGP/Kotlin/JDK/SDK configuration preserved. Version code 5/name 0.0.6-phase03.4 updates code 4. Same signing identity, Room schema and backup policy. Runtime results recorded in test-evidence/phase-03-4/report.md.

## Phase 03.3 — 2026-12-08

Media3 exoplayer/ui 1.8.0 pinned together (stable non-preview artifact verified in Google Maven). Selected a conservative stable release for foreground local playback; not a claim that it is the newest release. Added only needed player modules. Existing Room/KSP/DataStore, Gradle/AGP/Kotlin/JDK/SDK pins unchanged. APK version 0.0.5-phase03.3, code 4; package/minSdk/backup policy unchanged. Build and actual test outcomes are recorded in test-evidence/phase-03-3/report.md.

## Phase 03.2 verified compatibility gate — 2026-11-13

Selected stable Android-only Room 2.8.5 (androidx.room), KSP 2.3.13, Preferences DataStore 1.3.0, coroutines-test 1.10.2. Existing JDK 17, wrapper 9.6.0, AGP 9.5.0, Kotlin/Compose 2.4.10, lifecycle/Compose pins and SDK values retained. Official Maven metadata and release pages confirmed stable artifacts. Room 3's new namespace/API line would require more structural change; this application needs no KMP module, so the supported 2.8 stable Android line was chosen and integration-tested rather than assuming the new major is necessary.

Gate used a minimal Room entity/DAO/database with KSP generation and :app:assembleDebug/:app:testDebugUnitTest. BUILD SUCCESSFUL in 2m 10s, 17 original JVM tests executed. Full schema was implemented only after that result. Final run #22 passed 30 JVM tests and real Android database/UI/upgrade/restoration checks on API 28, 36 and 37.0. Probe removed. See test-evidence/phase-03-2/compatibility-gate.txt and final report for later results. Android-only test runner 1.7.0 and Espresso 3.7.0 were subsequently selected from stable official Maven metadata after API 37 exposed an old Espresso InputManager.getInstance failure. App/runtime toolchain pins are unchanged. No signing/backup policy or minSdk change.

Sources: https://developer.android.com/jetpack/androidx/releases/room ; https://github.com/google/ksp/releases ; https://developer.android.com/jetpack/androidx/releases/datastore ; official Maven version metadata. All dependency additions compile with the existing toolchain; device behaviour is a separate test scope.

## Phase 03.1 integration verification
Cloud wrapper build on 2026-11-12 succeeded using JDK 17.0.12. Added lifecycle-viewmodel-compose/runtime-compose 2.11.0, JUnit 4.13.2, Compose UI test artifacts aligned to existing BOM, Android test runner 1.6.2. App and instrumentation APKs compile; 17 JVM tests pass. Device execution remains unverified. Existing toolchain pins retained. See test-evidence/phase-03-1/README.md for scope and warnings.

# Verified toolchain evidence — 2026-11-12

Actions [build #6](https://github.com/rahadul231/YouPlayerTube/actions/runs/42660941551), commit b689cd0ef3643150fd63aae6b5679d29591b44a7, successfully assembled the existing configuration: AGP 9.5.0, Kotlin/Compose compiler 2.4.10, Compose BOM 2026.09.00, activity-compose 1.13.0, JDK 17, Gradle 9.6.0, compileSdk 37, minSdk 26, targetSdk 37 provisional. Wrapper files exist and wrapper execution/build succeeded. Existing Actions tags resolved successfully. Unit tests were NO-SOURCE, not passing tests.

Cloud has JDK 17 at /workspace/toolchains/jdk17 and SDK platform android-37.0/build-tools 36.0.0. Source /workspace/setup/android-env.sh before builds; default system Java is 21. Dependency additions are verified only by subsequent builds/tests, recorded in progress.md.

## Historical version-selection notes
The original notes below predate build #6; their UNTESTED/missing-wrapper statements are superseded above. Pinned values remain in the version catalog and build files.

# YouPlayerTube — Selected Versions (Phase 02)

Updated: 2026-11-07. Source of truth for pinned values: `gradle/libs.versions.toml` (+ the KGP line in `build.gradle.kts`).
"Verified" means read from an official page on 2026-11-07. **Nothing here is proven to build together until the first GitHub Actions run succeeds (UNTESTED).**

| Item | Value | Evidence | Status |
|---|---|---|---|
| Build host | GitHub Actions `ubuntu-24.04` | GitHub changelog 2026-09-17: `ubuntu-latest` migrates to 26.04 between Oct 19 and Nov 19, 2026 | Verified; pinned |
| JDK | Temurin 17 | AGP 9.5.0 notes: minimum and default 17 | Verified |
| AGP | 9.5.0 | AGP 9.5.0 release notes (October 2026, last updated 2026-10-28). 9.5.1 not found in any source; 9.6 is preview | Verified as released |
| Gradle | 9.6.0 | AGP 9.5.0 notes: minimum and default 9.6.0 | Verified. First build uses `setup-gradle` with this version; wrapper added after first success |
| SDK Build Tools | 36.0.0 | AGP 9.5.0 default | Verified |
| compileSdk | 37 | AGP 9.5 max API 37; Compose 1.12+ requires compileSdk 37 and AGP 9 | Verified |
| targetSdk | 37 | Playbook | **Provisional / UNVERIFIED** |
| minSdk | 26 | Design decision (Galaxy J4+ is API 28) | Decision |
| Kotlin plugin strategy | AGP built-in Kotlin; no `org.jetbrains.kotlin.android` | AGP "Migrate to built-in Kotlin" | Verified |
| Kotlin (KGP on buildscript classpath) | 2.4.10 | Compose compiler setup page. AGP 9.5's bundled KGP version not stated in the sources found | Documented; **compatibility with AGP 9.5 proven only by a build** |
| Compose compiler plugin | `org.jetbrains.kotlin.plugin.compose` 2.4.10 | Same page (must equal Kotlin version) | Documented |
| Compose BOM | 2026.09.00 | Compose setup page | Verified as documented |
| activity-compose | 1.13.0 | Compose setup page | Verified as documented |
| GitHub Actions | checkout@v7, setup-java@v6, setup-gradle@v6, upload-artifact@v7 | Secondary sources (release mirrors, dependabot PRs) | **UNVERIFIED until the run resolves them** |
| Android SDK on runner | platform 37, build-tools 36.0.0 | Not checked | UNVERIFIED; workflow prints SDK state and tries `sdkmanager` (best effort) |

## If the first run fails (likely suspects, in order)
1. An action tag does not exist (error: "Unable to resolve action"): change the tag (e.g. `setup-java@v5`).
2. Android SDK platform 37 / licenses missing on the runner.
3. Kotlin 2.4.10 vs AGP 9.5 built-in Kotlin conflict: remove the `buildscript` KGP block in `build.gradle.kts` and retest, or align `kotlin` in the catalog to what AGP bundles.
4. `android.useAndroidX` / DSL deprecation errors from AGP 9.5.

Wrapper files (`gradlew`, `gradlew.bat`, `gradle/wrapper/*`) are not included yet: they cannot be generated without Gradle. Added after the first successful run.

## Phase 03.8 — 2026-12-10

Version code 9 / name 0.0.10-phase03.8 upgrades owner code 8 with the existing test certificate. No dependency/toolchain, Room schema v1, package, minSdk, targetSdk, backup-policy or signing configuration changes. Explicit theme colors correct inherited button text contrast. Results and remaining physical accessibility checks are recorded in the Phase 03.8 verification report before delivery.
