# YouPlayerTube

Existing Android app, package `com.youplayertube.app`. Current operational scope: SAF single/multiple local audio/video import, Room Library with safe entry removal/file recovery, persistent sort/background setting, real Media3 playback/seek, fitted fullscreen/tap overlay, optional background media controls, native video PiP and ordered local-media session queues. YouTube search/embed, authorized downloads, saved playlists/collections and most Settings remain incomplete. No Play release is submitted.

Phase03.10 development/review build: versionCode11/name0.0.12-phase03.10 (previous delivered owner code10). See [multiple-file import](docs/phase-03-10-multiple-import.md) and its [verification report/known modern PiP blocker](docs/test-evidence/phase-03-10/report.md). See [ordered queue milestone](docs/phase-03-9-playback-queue.md) and [queue verification report](docs/test-evidence/phase-03-9/report.md). See [recovery/accessibility milestone](docs/phase-03-8-library-recovery.md) and [execution report](docs/test-evidence/phase-03-8/report.md). Use the verified same-certificate Cloud owner APK and `scripts/verify-owner-apk.py`; arbitrary Actions debug APKs can use different signing keys and are test-only. Do not uninstall or clear data to work around a mismatch.

[Release-readiness audit and plan](docs/release-readiness-plan.md), [all58 requirement status mapping](docs/release-readiness-matrix.md), [authoritative progress](docs/progress.md). The app is not yet production-ready; production signing/migration, branding/privacy and functional/accessibility gates remain. No merge, key change, purchase, Console upload or publication is authorized by these documents.

Home is planned to search YouTube and play videos in YouTube's own embedded player. Downloads, native PiP and background play are for owned or authorized native media only. No extraction, ad blocking or DRM bypass. This independent application is not affiliated with YouTube or Google.

## Cloud development
Use JDK 17, Android SDK 37/build-tools 36.0.0 and the checked-in Gradle 9.6.0 wrapper. In the configured Codex Cloud environment:

```sh
source /workspace/setup/android-env.sh
./gradlew --no-daemon :app:assembleDebug :app:assembleDebugAndroidTest :app:testDebugUnitTest :app:lintDebug
```

Read [signing and upgrade safety](docs/signing.md) before installing: default debug signing does not guarantee compatibility with previously installed Actions APKs. No uninstall or key change is authorized.

No Android Studio or Gradle build is required on the user's 4 GB Windows laptop. GitHub Actions runs wrapper builds/unit tests/lint and API 28/36/37.0 emulator database/UI/upgrade/restoration jobs, rejects zero-executed-test results and retains reports. Check each job result; compilation is not test execution. Actions APK artifacts are isolated test builds and must not be assumed compatible with the owner installation. Debug signing is for review only; production App Signing/upload-key setup remains planned.

Instrumented tests below are for isolated test emulators with the matching app APK already installed. Do not run fixture/upgrade scripts against the owner's phone:

```sh
bash scripts/run-device-tests.sh
```

See [progress](docs/progress.md), [architecture](docs/architecture.md), [all 58 approved requirements](docs/requirements.md), [provider boundaries](docs/provider-boundaries.md), [visual QA](docs/visual-qa.md), and [Phase 03.2 Samsung test checklist](docs/phase-03-2-device-checklist.md). Original visual PDF/logo assets are missing; no substitute branding has been invented.

## Historical Phase 03.3 owner update

Package unchanged; versionCode 4 upgrades Phase 03.2 code 3. Owner confirmed installing the Cloud Phase 03.2 APK on Samsung Android 9 on 2026-12-08, after independently uninstalling the older build. The signing target is now that Cloud certificate, not historical Actions #9. Build with the existing Cloud key, then run `python scripts/verify-owner-apk.py app/build/outputs/apk/debug/app-debug.apk`. Never regenerate a missing key or deliver a random CI-signed artifact as an owner update. No signing secrets/private keys are committed. [Workflow, tests and Samsung checklist](docs/phase-03-3-local-workflow.md).

## Historical Phase 03.4 fullscreen review

Foreground local player now has Enter/Exit fullscreen, a non-scrolling landscape layout and retained playback through rotation. Backgrounding still pauses. Version code 5 updates code 4 with the existing Cloud signing identity; CI keys may differ. [Scope, state rules and Samsung checks](docs/phase-03-4-fullscreen.md). Actual results: [test report](docs/test-evidence/phase-03-4/report.md). No PR is automatically merged.
