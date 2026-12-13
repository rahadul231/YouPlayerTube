# Phase 03.3 verification — 2026-12-08 (Asia/Dhaka)

## Codex Cloud — TESTED
Existing Gradle 9.6.0 wrapper/JDK 17/SDK 37, existing Cloud debug key only; no key generation/signing configuration change. Command: `sh ./gradlew --no-daemon -Pkotlin.compiler.execution.strategy=in-process -I <outside-repo-existing-key-guard> :app:assembleDebug :app:testDebugUnitTest :app:lintDebug :app:assembleDebugAndroidTest`.

Initial build: SUCCESSFUL in 3m 33s; 85 tasks executed. 45 JVM tests executed: 0 failures/errors/skips. Final build after UI test/fixture additions: SUCCESSFUL in 1m 10s; 17 executed/68 up-to-date; the unit task was UP-TO-DATE (not another 45 executions). Raw XML and both build logs are retained alongside this report. New suites: 12 LocalMediaImportTest cases and 3 player/cancellation AppViewModel cases; original 30 tests preserved.

Lint: 0 errors, 9 warnings (newer dependency recommendations, unchanged backup recommendation/missing original icon, three optional Uri KTX suggestions, two existing catalog suggestions). Test Compose API deprecation warnings do not establish failure. No test fixtures/provider are packaged into the production APK.

Owner APK gate passed: `python scripts/verify-owner-apk.py app/build/outputs/apk/debug/app-debug.apk`. Public certificate exactly equals the installed Phase 03.2 Cloud APK (`1d752f8188831d8c46717f6ea0af00e4018d00b5ea7521f14cca31e59fb357c2`); package `com.youplayertube.app`, code 4 > 3, name `0.0.5-phase03.3`. Owner review APK SHA-256: `2d8f34080da88b2ab1f47d6c47f80ac66ce574760480963f9f2dbcf214658a35`. Final layout rebuild: SUCCESSFUL in 1m 19s; 19 executed/66 up-to-date; unit task reused its passing result. Phone acceptance remains unverified even though certificate/package/version checks pass.

## Android tests — TESTED in final run (earlier failures retained below)
New tests: three LocalMediaWorkflowTest cases (real content metadata and Room reopen/duplicate, inaccessible-content rejection, actual Media3 audio playback/seek), one LocalPlaybackUiTest case (real row → player → recreation paused → Back). Existing ten Room tests and one navigation test retained. All instrumentation compiled. Fixtures are synthetic WAV/MP4; provider lives ONLY in the test APK. Fixture access deliberately does not pretend to be a real persisted SAF grant. Actual system picker, grant survival, codec/render behavior and Samsung lifecycle checks remain manual unless explicitly exercised by further evidence.

Actions matrix API 28/36/37.0 runs the whole suite and separate Phase 03.2 baseline prepare → install-r Phase 03.3 → verify (Room/preference/private-marker) plus same-version package replacement and external process restoration. Controlled per-job signing is separate from the owner APK signature. Final execution is recorded below; compilation and earlier failed attempts are not counted as passes.

## Manual device evidence
Owner confirmed Phase 03.2 fresh installation/four tabs on Samsung Android 9, with screenshots on 2026-12-08. No Phase 03.3 physical-device testing has occurred. Use ../../phase-03-3-local-workflow.md checklist. No uninstall/data clear/backup-policy change was performed.

Initial Actions run 48114066068 built successfully; its Android runtime suite remained running longer than expected. Superseded before a complete runtime result, so no passing Android result is claimed for it. Progress polling was moved from a Compose coroutine delay loop to a lifecycle-disposed real-time Handler (external player time must not drive the Compose test clock), and instrumentation now has a 90-second per-test / 480-second shell execution bound so stalled tests produce failure evidence rather than running to the job limit. Final-source execution is recorded below when available.

Second Actions run 48116134598 (30ff265): build-debug passed. API 37 failed before tests resolving existing Kotlin Compose plugin 2.4.10 (other jobs resolved it). API 28 executed ten existing Room tests successfully, then timed out in new real-content import and crashed before completing the suite; this is a FAILED runtime suite, not a passing test result. The test-APK provider referenced target-supplied Kotlin classes absent from its separate process (verified via apkanalyzer); changed it to pure Android/Java. Added import checkpoints and bounded repository observation, plus filtered logcat in CI job logs. No production provider/sample media was added.

## Final GitHub Actions — TESTED, all four jobs passed

Run: https://github.com/rahadul231/YouPlayerTube/actions/runs/48117846737
Verified source commit: `c28a3be3fa2c0ad15f55abdb2c2dd1029aac1f6d`. PR #4 remains unmerged and includes the unmerged PR #3 prerequisite. Subsequent evidence-only commits do not change the app/test/workflow source validated here.

| Environment | Actually executed main suite | Baseline Phase 03.2 → 03.3 | Current APK replacement | External restoration |
|---|---:|---:|---:|---|
| JVM CI build job | 45 passed, 0 failures/errors/skips | — | — | — |
| API 28 / Android 9 | 15 passed, 0 failures/skips | prepare 1 + verify 1 passed | prepare 1 + verify 1 passed | Real process killed → Library restored; force-stop → Home |
| API 36 | 15 passed, 0 failures/skips | prepare 1 + verify 1 passed | prepare 1 + verify 1 passed | Same checks passed |
| API 37.0 | 15 passed, 0 failures/skips | prepare 1 + verify 1 passed | prepare 1 + verify 1 passed | Same checks passed |

The same fifteen designs repeat across three emulators, not 45 unique Android scenarios. Each suite contains ten pre-existing Room tests, one existing tab/navigation test, three new content/import/player tests, and one new Library-to-player UI test. Four separately sequenced single-test invocations per API surround baseline/current package replacements; external process checks are script assertions, not JUnit tests. See raw android-api*.txt, converted TEST-android-api*.xml and run-proof.json for actual statuses/job IDs. Full device logcat/emulator/upgrade evidence is retained in CI artifacts.

Real fixture metadata extraction identifies WAV as audio and H.264/AAC MP4 as video, stores both in Room, re-imports without duplicates and reads them after reopen. Media3 actually opens/plays local audio, pauses and seeks. Compose taps the real Library row, reaches Pause, recreates the activity, restores paused and closes via Back. The pure-Java test provider fixes the separate-process Kotlin packaging defect: final metadata checkpoints complete immediately. The earlier polling concern was not established as the import stall cause; Handler polling remains an appropriate external-clock implementation. No unsupported app changes were used to make tests pass.

Final Cloud fixture build: SUCCESSFUL in 55s; 9 executed/77 up-to-date, app/unit tasks reused previously verified outputs. Owner APK signature/package/code gate passes with unchanged existing key; API matrix same-job-key upgrades are separate evidence from that certificate gate. Lint remains 0 errors/9 warnings. Database schema, manifest backup policy, package and all requirement/provider/design documents remain unchanged.

## Remaining phone acceptance and limitations

Phase 03.3 has NOT been physically verified on Samsung. Install the owner Cloud APK over Phase 03.2 (code 4 > 3); never substitute a differently signed Actions artifact. Real system-picker persisted-grant survival after relaunch/reboot, Samsung audio/video codecs and actual video rendering, headphone/audio-focus behavior, large fonts/landscape and performance need the documented phone checklist. Automated fixture access deliberately bypasses persisted-grant acquisition and does not claim those cases. No background/PiP, queue, history UI, YouTube or download execution is delivered. Secure key backup/CI provisioning and original visual assets remain outstanding.
