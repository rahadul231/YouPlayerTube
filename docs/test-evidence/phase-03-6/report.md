# Phase 03.6 — local background playback verification

Source: `eccb1199971a60edafea3db0d8403b199268a860`; PR #7, unmerged. Builds on unmerged Phase 03.5 and earlier implementation PRs. Owner Samsung confirmation that fullscreen overlay controls hide/show is recorded separately in Phase 03.5 progress/report, commit d8250fa.

## Implemented
Default-off persistent Background playback switch; one application-scoped ExoPlayer shared by UI and a private mediaPlayback foreground service; native Android MediaSession/MediaStyle notification and lock-screen play/pause/seek/Stop; Home/screen-off local audio/video audio; current-item/position return without a second player; explicit Stop removes notification/service and current media. Media3 handles audio focus and becoming-noisy events. Off pauses on leaving. Ended media can restart using notification Play. No YouTube, remote providers, PiP or queue changes.

Room v1/import grants/library/sort/backup policy/package unchanged. Only a default-false DataStore boolean is added. No destructive migration, data-clear or uninstall. Service does not auto-restart after process loss/force-stop; a force-stop/user termination remains authoritative. Actual Samsung battery restrictions and secure lock-screen presentation require phone checks.

## Cloud automated evidence
JDK17, wrapper9.6.0, existing dependency/toolchain pins. assembleDebug, assembleDebugAndroidTest, testDebugUnitTest and lintDebug completed successfully. 48 JVM tests executed, zero failures/errors/skips; raw XML retained. Existing real DataStore reopen test also verifies background default false, enabled value persists and existing sort survives. Lint: 0 errors, 9 warnings (version updates, existing backup/icon/KTX/catalog guidance). No dependency added. Early callback compile failure and NotificationPermission lint failure were corrected; failed attempts retained and not counted as passing tests. The narrow notification exemption is documented for active MediaStyle media sessions on Android13+.

## Android runtime evidence
[Actions48302184164](https://github.com/rahadul231/YouPlayerTube/actions/runs/48302184164) passed all four jobs for source `eccb1199971a60edafea3db0d8403b199268a860`. 28 Android tests passed with zero failures/errors/skips on EACH of API28,36,37.0. Four additional, separately sequenced upgrade/replacement tests passed per API (rebuilt Phase03.3 code4 → code7 plus code7 replacement), retaining Room data and preferences without uninstall. Real background process termination restored saved Library; force-stop/fresh launch returned Home, on all three. Actual owner code6 → code7 physical upgrade remains pending Samsung verification.

API28 passing job148297318650 and API37 passing job148297318765 were inspected from attempt1; API36 retry job148302597299 passed on attempt2. First attempt API36 failed resolving the existing Compose2.4.10 plugin before compilation/emulator/test execution. Failed resolution excerpt is retained; retry did not change source or dependency pins. Earlier run48301485052 was canceled after a source follow-up and had the same build-job resolution failure; it is not passing evidence. API37 retains the documented isolated emulator host-decoder workaround from Phase03.4 and uses the actual AOSP software AVC decoder.

Raw actual runner transcripts, converted JUnit XML, upgrade/restoration transcripts, Cloud JVM XML/build/lint evidence and public signature comparison are retained alongside this report. Compiled tests are not counted without runner completion. Native background tests cover default-off pause, Home/video audio, screen sleep, media-session play/pause, transient focus suppression/return, notification Stop/removal, same-player/current-item return, ended-file restart, and Settings persistence/recreation. Existing actual import/error, database, overlay, small landscape/rotation/fullscreen and representative format suites passed again.

Actual system-protected headphone-disconnection broadcasts are not fabricated by app/test code. Real unplug, incoming phone calls, Bluetooth, audible Samsung output and OEM lock-screen/battery behavior remain physical checks. Instrumentation checks actual Android player/session state and progress, not human listening.

## Media formats
Phase 03.5 Actions48267643964 decoded these representative fixtures on API28/36/37 (not a promise for every codec/profile/device): MP4/H.264 High/AAC-LC; MKV/H.264 High/AAC-LC; WebM/VP9/Opus; MP3/MP3 audio; M4A/AAC-LC; WAV/PCM16LE; Ogg/Vorbis; FLAC/FLAC. ASF/WMV2/WMA2 and damaged MP4 were rejected with retained library entries. WMV/ASF support was not added: extra extractor and WMV/WMA decoders would need a separate dependency review. Samsung confirmation covers overlay hide/show and earlier local playback controls, not this entire format matrix. See Phase03.5 raw fixture metadata/decoder evidence.

## Owner update artifact
`YouPlayerTube-0.0.8-phase03.6-v7-0c402f84.apk`; versionCode7/name0.0.8-phase03.6; packagecom.youplayertube.app. SHA256 `0c402f843e172c9e0d5a110cdc5f6025a741cb0e3924b1961b4f16908e17046c`. Public certificate SHA256 `1d752f8188831d8c46717f6ea0af00e4018d00b5ea7521f14cca31e59fb357c2` verified directly against delivered Phase03.5 code6 APK. Built in Cloud from the tested source commit above using the existing key. Same package/signer and code7>6 permit an in-place update; phone data retention must still be checked on Samsung. No application source changed in the final evidence/documentation commit.

Use the verified Cloud APK, not the differently signed ephemeral Actions app-debug.apk. Private key/passwords are not part of this report, repository or delivery archive. APK signature verification reads only public certificate metadata. Samsung code7 acceptance remains PLANNED; see ../../phase-03-6-background.md for phone steps.

## Samsung owner confirmation — 2026-12-09

Owner confirms background playback now works and the media notification appears on Samsung Galaxy J4+ SM-J415F, Android9. User-reported physical evidence, separate from emulator/automated results; no independent APK hash or device logs supplied. This resolves the earlier reported failure for these observations, without establishing its cause. Incoming calls, headphone disconnection and other unreported physical checks remain UNVERIFIED. PiP is not included in this confirmation.
