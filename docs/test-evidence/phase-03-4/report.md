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
