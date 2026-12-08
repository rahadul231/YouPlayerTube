# YouPlayerTube

Existing Android app, package `com.youplayertube.app`. Phase 03.3 adds a functional local workflow: Library → Import audio or video → Android document picker → Library entry → Play. SAF read grants and Room metadata persist; files are referenced in place, never copied or deleted. Media3 plays local audio/video with play/pause, seek and ±10 s. Playback pauses in the background; previous/next queue controls are disabled. Four tabs and saved Library sorting remain. YouTube, downloads, background playback, PiP and collection editors remain planned.

Home is planned to search YouTube and play videos in YouTube's own embedded player. Downloads, native PiP and background play are for owned or authorized native media only. No extraction, ad blocking or DRM bypass. This independent application is not affiliated with YouTube or Google.

## Cloud development
Use JDK 17, Android SDK 37/build-tools 36.0.0 and the checked-in Gradle 9.6.0 wrapper. In the configured Codex Cloud environment:

```sh
source /workspace/setup/android-env.sh
./gradlew --no-daemon :app:assembleDebug :app:assembleDebugAndroidTest :app:testDebugUnitTest :app:lintDebug
```

Read [signing and upgrade safety](docs/signing.md) before installing: default debug signing does not guarantee compatibility with previously installed Actions APKs. No uninstall or key change is authorized.

No Android Studio or Gradle build is required on the user's 4 GB Windows laptop. GitHub Actions runs wrapper builds/unit tests/lint and API 28/36/37.0 emulator database/UI/upgrade/restoration jobs, rejects zero-executed-test results and retains reports. Check each job result; compilation is not test execution. Download `app-debug.apk` from a successful PR Actions run. Debug signing is for review; a stable release signing key remains planned.

Instrumented tests below are for isolated test emulators with the matching app APK already installed. Do not run fixture/upgrade scripts against the owner's phone:

```sh
bash scripts/run-device-tests.sh
```

See [progress](docs/progress.md), [architecture](docs/architecture.md), [all 58 approved requirements](docs/requirements.md), [provider boundaries](docs/provider-boundaries.md), [visual QA](docs/visual-qa.md), and [Phase 03.2 Samsung test checklist](docs/phase-03-2-device-checklist.md). Original visual PDF/logo assets are missing; no substitute branding has been invented.

## Phase 03.3 owner update

Package unchanged; versionCode 4 upgrades Phase 03.2 code 3. Owner confirmed installing the Cloud Phase 03.2 APK on Samsung Android 9 on 2026-12-08, after independently uninstalling the older build. The signing target is now that Cloud certificate, not historical Actions #9. Build with the existing Cloud key, then run `python scripts/verify-owner-apk.py app/build/outputs/apk/debug/app-debug.apk`. Never regenerate a missing key or deliver a random CI-signed artifact as an owner update. No signing secrets/private keys are committed. [Workflow, tests and Samsung checklist](docs/phase-03-3-local-workflow.md).

## Phase 03.4 fullscreen review

Foreground local player now has Enter/Exit fullscreen, a non-scrolling landscape layout and retained playback through rotation. Backgrounding still pauses. Version code 5 updates code 4 with the existing Cloud signing identity; CI keys may differ. [Scope, state rules and Samsung checks](docs/phase-03-4-fullscreen.md). Actual results: [test report](docs/test-evidence/phase-03-4/report.md). No PR is automatically merged.
