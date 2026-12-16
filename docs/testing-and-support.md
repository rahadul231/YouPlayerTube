# Testing, evidence and supported scope

Read [setup/build](developer-handover.md) first. The owner device is never a fixture target. Use an isolated emulator/test device with synthetic media; the restoration, replacement and instrumented suites mutate their test Library/preferences and process lifecycle.

## Verification layers

| Check | Command / entry point | What it establishes |
|---|---|---|
| JVM | `sh ./gradlew --no-daemon :app:testDebugUnitTest` | Domain, state/queue/import/recovery rules; inspect XML executed counts, errors, failures, skips |
| Lint | `sh ./gradlew --no-daemon :app:lintDebug` | Static issues; zero errors does not mean zero warnings or full accessibility |
| Android compile | `sh ./gradlew --no-daemon :app:assembleDebug :app:assembleDebugAndroidTest` | App/test APK compilation only; no database/UI execution |
| Android runtime | Install the matching app debug APK on an isolated target, then `bash scripts/run-device-tests.sh` | Real SQLite/provider/player/UI cases; script installs the matching test APK and writes `device-tests.txt` plus XML |
| Upgrade/replacement | `.github/workflows/android.yml` explicit baseline prepare -> install -r -> verify sequence | Retention across the named old/new builds with one controlled CI key; not proof of the owner's signer, future SQL migration or arbitrary downgrade |
| Process/task restoration | `python scripts/restoration-test.py` after matching test APKs are installed | Same-task process kill/restart and fresh force-stop launch separately; not just rotation |
| Native launcher | `LauncherIconAndroidTest` + deterministic generator in workflow | Resources/masks/native renders; not Samsung launcher appearance acceptance |
| Physical device | Owner checklist and observations | Actual Samsung behaviour for the exact reported actions, separate from automated results |

Before runtime tests: `adb devices` must identify the isolated target; install `app/build/outputs/apk/debug/app-debug.apk` with the same key as any prepared test baseline. Use the assembled app/test pair without a rebuild between installation and execution. The upgrade workflow has its own specific sequencing; do not substitute a production/owner installation. `scripts/start-ci-emulator.sh` provisions CI API28/36/37.0 targets and requires KVM/SDK images/network; it is not a universal local emulator setup script.

For one affected Android class, on an isolated prepared emulator:

```sh
adb shell am instrument -r -w -e class com.youplayertube.app.PlaybackWindowLifecycleTest com.youplayertube.app.test/androidx.test.runner.AndroidJUnitRunner > affected-tests.txt
python scripts/instrumentation-report.py affected-tests.txt affected-tests.xml
```

Choose the actual relevant class; examine raw output plus failures/errors/skips/runner completion. Do not swallow failures or change assertions to make a run green. Never count NO-SOURCE, compile success, skipped or aborted tests as passes. Cached UP-TO-DATE results can be reused only with their source/provenance stated; they are not newly executed tests.

## GitHub Actions and retaining evidence

`Android debug build` runs on PRs/main and manual dispatch. Dispatch input `api`: `all`, `28`, `36`, `37.0`, `modern` (36/37), `28-and-36`, `build-only`, `pip-focused`, or `playlist-focused`. For example, after pushing your approved development branch:

```sh
gh workflow run android.yml --ref YOUR_DEVELOPMENT_BRANCH -f api=build-only
gh run list --workflow android.yml --branch YOUR_DEVELOPMENT_BRANCH --limit 5
```

`build-only` runs assembly/test-APK/lint/JVM and **does not execute Android tests**. Use the affected API or full matrix for lifecycle, rendering, DB or permission changes. A same-key isolated CI upgrade is different from an owner-key delivery. Artifacts include app-debug.apk, verification-reports and per-API runtime reports. Check each job and raw result, not only the presence of an artifact. Reports may contain synthetic test filenames/logs; do not test private owner media in public CI.

Keep source SHA/dirty status, exact command, toolchain, target/device/decoder, timestamps, actual executed/failure/error/skip counts, artifact hash and disposition in `docs/test-evidence/<milestone>/report.md`. Retain relevant failed evidence, reason for rerun and unrun dependent steps. Reuse valid unchanged-code results with an explicit mapping. Do not commit huge caches or private logs. A stored-evidence validator checks evidence consistency, not live app behaviour.

Current integrated-main baseline: [CI79 postmerge report](test-evidence/pr16-main-merge/report.md), exact4818aef:88JVM and64Android cases each on28/36/37,0failures/errors/skips,4separate replacement checkpoints+2restart outcomes each; lint0errors/26warnings. These are new main executions. Earlier failures/risks and unreported Samsung checks remain separately documented.

Earlier launcher functional baseline: [launcher final report](test-evidence/phase-03-11-launcher/report.md), CI75 at `9b31488b00020fa77a52c9886bfb58a217de0c08`: **88 JVM**, **64 Android tests each on API28 and API36**, plus separately sequenced retention/restart outcomes; API37's64 and retention/restart outcomes reused from successful CI74 API37 job at unchanged production source `047e2b90d544b60e359c816e94e8332438f026f0`. CI74 overall failed: API28 icon assertion issue was corrected in tests; API36 intermittently failed a PiP/background window case with Goldfish codec errors. CI75 fullAPI36 and three further current-version repeats passed with meaningful assertions retained. Its precise root cause is not established; retain/recheck that limitation on future Media3/window changes. API37 emulator uses software decode after host hardware decoder disable; do not call this hardware-codec breadth testing.

Latest Cloud lint baseline: 0 errors,19 warnings; handover Actions76 has0errors,26warnings, with seven additional dependency/tool-version advisories (pins unchanged). Both include deliberate opaque legacy icon backgrounds and platform-specific mono/resource notices; warnings remain recorded, not suppressed. [Handover checks](test-evidence/developer-handover/report.md) are separate docs/comment-build verification, not a new functional/emulator sign-off.

## Device and format support

Declared minSdk26 (Android8) through current provisional target37. Executed emulator coverage is API28,36,37; API26/27 and the wider OEM/device range remain unverified. User-reported device is Samsung Galaxy J4+ SM-J415F, Android9/API28. Owner has confirmed local sound/transport/reopening, four tabs, fullscreen hide/show and displayed portrait/landscape orientation, background audio/notification, generic PiP, duplicate import and multiple selection/import across delivered milestones. Those observations are not all codec combinations or acceptance of every later build. Removal/relink, spoken TalkBack, incoming calls and headphone disconnect remain unverified by the owner. Owner confirmed the launcher icon and retained Library/preferences on2026-12-13; [exact physical scope](test-evidence/phase-03-11-launcher/samsung-confirmation.md). This is not every playback/accessibility check or Android13+ theming.

Representative synthetic formats exercised by `PlaybackFormatMatrixTest` on API28/36/37:

| Container | Video codec | Audio codec | Verified scope |
|---|---|---|---|
| MP4 | H.264 High | AAC-LC | Emulator fixture playback |
| MKV | H.264 High | AAC-LC | Emulator fixture playback |
| WebM | VP9 | Opus | Emulator fixture playback |
| MP3 | — | MPEG Layer III | Emulator fixture playback |
| M4A/MP4 | — | AAC-LC | Emulator fixture playback |
| WAV | — | PCM signed16 LE | Emulator fixture playback |
| Ogg | — | Vorbis | Emulator fixture playback |
| FLAC | — | FLAC | Emulator fixture playback |
| ASF/WMV | WMV2 | WMA2 | Rejection tested; no ASF support |
| Damaged MP4 | No valid tracks | — | Rejection tested |

Actual inspection/extraction is not a guarantee of device decoding. Other codecs in those containers, MOV, AVI, MPEG-TS/PS, ADTS AAC, AMR, HEVC, AV1, DTS/AC3 are untested here. Report decoder failures without deleting entries. ASF needs an extractor plus relevant WMV/WMA decoders; an FFmpeg audio extension alone is insufficient. Any substantial native decoder dependency needs a separate ABI/licence/performance/maintenance proposal. See [format milestone](phase-03-5-overlay-formats.md).

## Accessibility and regression review

Existing automated recovery/accessibility/window tests cover semantics/actions, touch-target/layout bounds and font scaling with synthetic content. They do not establish spoken TalkBack order, every translated label or all OEM rendering. For UI changes check contrast, meaningful labels, focus order, 48dp targets and 200% font in portrait/landscape/fullscreen; record automation and manual checks separately. Do not rely on colour alone for status. Keep video FIT aspect ratio and overlays independent of video size.

Short owner checklist for relevant future updates: install a signer/version-verified update without uninstall/clear-data; check existing imports/sort/background setting, duplicate/multiple import, queue transport, rotation/fullscreen, Home/lock notification and PiP return. Add the affected recovery/accessibility/interruption check one at a time. No phone action is required for this documentation-only change.


## YPT-019 search and complete Library browsing

New tests: `LibraryBrowseViewModelTest` (debounce/cancellation, page bounds/clamping, saved state, failure/retry and cross-page selection), `LibraryBrowseDatabaseTest` (real Room/SQLite with 1,005 rows and stable ties in all sorts, literal searches, relink invalidation and real disk reopen), and `LibraryBrowseUiTest` (125 seeded records backed by a real test WAV; play item112 through the shared player/queue, 200% font small landscape, saved-task recreation and non-destructive removal). Run all existing regressions for this change; targeted commands help investigate an affected failure:

```sh
sh ./gradlew --no-daemon :app:testDebugUnitTest --tests com.youplayertube.app.LibraryBrowseViewModelTest
adb shell am instrument -r -w -e class com.youplayertube.app.LibraryBrowseDatabaseTest,com.youplayertube.app.LibraryBrowseUiTest com.youplayertube.app.test/androidx.test.runner.AndroidJUnitRunner > browse-tests.txt
python scripts/instrumentation-report.py browse-tests.txt browse-tests.xml
```

Use an isolated emulator only; these fixtures mutate their own test Library/preferences and viewport settings. Reassemble the matching app/test APK pair after source changes. The milestone workflow tests v14→v15 with one controlled runner signer, existing permissions/data, same-package replacement and true process-death restoration. [Current result/limitations ledger](test-evidence/phase-03-12-library-search/report.md) distinguishes pending checks from passes. Search uses literal SQLite substring matching with ASCII case-insensitivity; no full Unicode folding or measured unbounded-size latency claim. Owner TalkBack speech/order, actual Samsung large-library responsiveness and new-version update retention require separate phone results.

## Saved-playlist verification

Phase03.14 adds7 real SQLite and3 UI/native queue/accessibility cases; expected complete suite81 cases, with10-case API28 playlist focus before full regressions on its review branch. JVM suite103 includes9 new rule/ViewModel cases. These are expected counts until the [actual report](test-evidence/phase-03-14-playlists/report.md) verifies XML; no compilation-only or failed/unrun gate counts as a pass. Existing general playback/PiP/background/import/search/launcher checks stay enabled.

Upgrade baseline is delivered v16/dec055c6. A v1 playlist is seeded before replacement using old-compatible DAO APIs, then checked with Library/grants/preferences at normal replacement gates and after real process restart (five separate retained-data checkpoint cases, two navigation restart outcomes). Schema1 is unchanged: no SQL migration is run or claimed. Full-suite aggregate budget600s accommodates10added cases; per-case90s assertions/timeouts stay. Use isolated emulators only; never run fixture/reset commands on the owner's phone. No private keys or real owner Library names/URIs belong in artifacts.
