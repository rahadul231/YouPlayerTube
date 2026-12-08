# Phase 03.3 verification — 2026-12-08 (Asia/Dhaka)

## Codex Cloud — TESTED
Existing Gradle 9.6.0 wrapper/JDK 17/SDK 37, existing Cloud debug key only; no key generation/signing configuration change. Command: `sh ./gradlew --no-daemon -Pkotlin.compiler.execution.strategy=in-process -I <outside-repo-existing-key-guard> :app:assembleDebug :app:testDebugUnitTest :app:lintDebug :app:assembleDebugAndroidTest`.

Initial build: SUCCESSFUL in 3m 33s; 85 tasks executed. 45 JVM tests executed: 0 failures/errors/skips. Final build after UI test/fixture additions: SUCCESSFUL in 1m 10s; 17 executed/68 up-to-date; the unit task was UP-TO-DATE (not another 45 executions). Raw XML and both build logs are retained alongside this report. New suites: 12 LocalMediaImportTest cases and 3 player/cancellation AppViewModel cases; original 30 tests preserved.

Lint: 0 errors, 9 warnings (newer dependency recommendations, unchanged backup recommendation/missing original icon, three optional Uri KTX suggestions, two existing catalog suggestions). Test Compose API deprecation warnings do not establish failure. No test fixtures/provider are packaged into the production APK.

Owner APK gate passed: `python scripts/verify-owner-apk.py app/build/outputs/apk/debug/app-debug.apk`. Public certificate exactly equals the installed Phase 03.2 Cloud APK (`1d752f8188831d8c46717f6ea0af00e4018d00b5ea7521f14cca31e59fb357c2`); package `com.youplayertube.app`, code 4 > 3, name `0.0.5-phase03.3`. Final-layout APK file SHA-256: `6f580a1cc2eaa7f7c270d27d9d8b420a1565bae6644a7a047db2acf75b8412fb`. Final layout rebuild: SUCCESSFUL in 1m 19s; 19 executed/66 up-to-date; unit task reused its passing result. Phone acceptance remains unverified even though certificate/package/version checks pass.

## Android tests — IMPLEMENTED, execution pending
New tests: three LocalMediaWorkflowTest cases (real content metadata and Room reopen/duplicate, inaccessible-content rejection, actual Media3 audio playback/seek), one LocalPlaybackUiTest case (real row → player → recreation paused → Back). Existing ten Room tests and one navigation test retained. All instrumentation compiled. Fixtures are synthetic WAV/MP4; provider lives ONLY in the test APK. Fixture access deliberately does not pretend to be a real persisted SAF grant. Actual system picker, grant survival, codec/render behavior and Samsung lifecycle checks remain manual unless explicitly exercised by further evidence.

Actions matrix API 28/36/37.0 runs the whole suite and separate Phase 03.2 baseline prepare → install-r Phase 03.3 → verify (Room/preference/private-marker) plus same-version package replacement and external process restoration. Controlled per-job signing is separate from the owner APK signature. CI result will be updated after actual execution; no passing runtime result is claimed here yet.

## Manual device evidence
Owner confirmed Phase 03.2 fresh installation/four tabs on Samsung Android 9, with screenshots on 2026-12-08. No Phase 03.3 physical-device testing has occurred. Use ../../phase-03-3-local-workflow.md checklist. No uninstall/data clear/backup-policy change was performed.

Initial Actions run 48114066068 built successfully; its Android runtime suite remained running longer than expected. Superseded before a complete runtime result, so no passing Android result is claimed for it. Progress polling was moved from a Compose coroutine delay loop to a lifecycle-disposed real-time Handler (external player time must not drive the Compose test clock), and instrumentation now has a 90-second per-test / 480-second shell execution bound so stalled tests produce failure evidence rather than running to the job limit. Final-source execution is recorded below when available.
