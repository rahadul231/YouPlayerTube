# Phase 03.4 actual test report

2026-12-09 Asia/Dhaka. Scope: bounded landscape/fullscreen and retained foreground player. Background playback is not implemented.

## User-reported Samsung tests (Phase 03.3, Android 9)
Sound, pause/resume, seeking, ±10 seconds, reopening imported files and intended background pause work. Landscape screenshots show the existing scroll/layout defect. New Phase 03.4 tests on the phone are not yet performed. These reports are separate from automated evidence.

## Cloud and CI
Initial Cloud compile/build/lint/app+instrumentation APK succeeded before final test edits; 45 prior JVM tests passed. Final Cloud build succeeded in 1m 20s (22 executed/64 up-to-date); 48 JVM tests actually executed, 0 failures/errors/skips. Lint 0 errors/9 warnings, app and instrumentation APKs generated. A preceding run failed compiling the new test bounds helper (DpRect width/height assumption); corrected to edge-span comparisons. Its failed compile is retained, not called passed. Android runtime execution is still pending; compilation is not execution. Three new JVM fullscreen/Back/restoration tests and four new Android tests are added; previous tests remain, with configuration recreation now preserving playing/paused intent. Actual final counts/results will be recorded after execution.

## Data and signing gates
Version 0.0.6-phase03.4 / code 5 > owner installed 4. Same package/key; owner APK must pass verify-owner-apk.py before delivery. Room v1/backup policy/requirements/provider boundaries unchanged. No data deletion, key generation or private credential upload.

## Remaining checks
Real Samsung code-5 update/data retention, portrait/wide visual behavior, orientation/fullscreen/system-bar/Back and codec/audio-focus behavior need owner checks in ../../phase-03-4-fullscreen.md. Small-emulator testing is not physical Samsung acceptance. Process restore remains paused and is distinct from configuration rotation retaining state. Background service, PiP and queue remain later work.

First Actions run 48133418511 (5987da7): build and 48 JVM tests passed. API 36 executed 19 Android tests; 17 passed and the two strict small-landscape tests failed because Material3 Slider's expanded interactive bounds reached x=482dp outside the 480dp player. Rotation, same player/state/position, fullscreen/Back and background pause tests passed in that failed suite, but the suite as a whole is not a pass. Slider now has explicit 16dp horizontal internal padding so its expanded hit area remains within the timeline slot. Test containment assertions remain strict; final-source execution required.

First-run API 28 also executed 19 tests with only the same two slider bounds failures; API 37 executed 19 with four video-test setup timeouts (waiting for real isPlaying and video size). No skipped runtime or passing overall matrix is claimed. Added explicit actual playback/error/suppression diagnostics and expanded decoder/audio-focus log collection; no playback assertions are relaxed.

Second run 48135640707 (f4e799c): build/48 JVM tests passed. API 28 and 36 each passed all 19 Android tests, four sequenced upgrade/replacement tests, actual process restoration and force-stop Home. API 37 executed 19: 15 passed/4 new video tests failed with real ERROR_CODE_DECODING_FAILED in c2.goldfish.h264.decoder (format_supported=YES, Activity RESUMED/focused/attached, suppressionReason=0). It is not treated as a pass or skipped.

The API 37 CI emulator now disables ONLY its host HardwareDecoder feature (`-feature -HardwareDecoder`) so the same app/fixtures/assertions can use Android's actual software AVC decoder. No production codec selection, source, playback permission, DRM/provider boundary or dependency changed. No SELinux policy change. Decoder identity is emitted by test analytics for evidence. Source mapping: https://github.com/mirror/qemu-android/blob/e111ba9b1d03f295d5a208242cf9698cfaa29c4e/android/android-emu/android/userspace-boot-properties.cpp#L447 ; guest codec registration: https://github.com/GrapheneOS/device_generic_goldfish/blob/4d721a1c3d176f977c7ce894f9189ff289b5ecf2/codecs/c2/GoldfishComponentStore.cpp#L28 . Independent Android17 CI documents the same host-decoder problem and flag: https://github.com/CommunityToolkit/Maui/blob/fcf298d0641b385e60d6650a4a96ce8f8b2b4df9/eng/devices/LOCAL.md#android-the-emulators-hardware-video-decoder . Final-source execution remains required.
