# Phase 03.9 — ordered local playback queue verification

Date: 2026-12-10 (Asia/Dhaka). [PR #11](https://github.com/rahadul231/YouPlayerTube/pull/11) remains unmerged, stacked on PR #10 and prerequisites #3–9. APK application source: `7492f2d9ed37ca7e514786db61cc2c39161595c2`. Android 9/API36 results are retained at `f060971`; subsequent renderer changes are guarded to API37+. API37 runtime verification is at `dc6caf5`; final `7492f2d` moves the same builder construction into a correctly opted-in helper and adds build-only CI selection, without changing renderer settings or assertions. Later delivery/report commits change documentation/evidence only.

## IMPLEMENTED and preserved

Library checkboxes select imported local audio/video in tap order, independently of Library sorting. Play selected queue resolves real persisted records before replacing the session. Selection is bounded to 100 distinct IDs and rejects YouTube/remote/unknown sources. One application-scoped ExoPlayer owns the actual Media3 playlist. Previous/Next, natural completion, queue-row Play and native moves/removals use that playlist. Noncurrent edits preserve position/intent; removing the current entry selects its successor, or predecessor if last. Stop/Close/final removal clears the session and removes its notification.

The queue editor shows order/current item/failures, with labeled 48dp Play/move/remove actions. Queue edits never remove Library rows, original bytes or Library-owned grants. Missing, revoked-access, damaged and actual decoder failures receive bounded skips and recovery guidance; exhausted queues pause. A failed database lookup retains the old queue. A lookup completing after Home prepares paused instead of starting a new background session.

UI, fullscreen, rotation/recreation, foreground service, lock-screen/notification and native PiP share the same engine. Native MediaSession queue IDs, titles and available Previous/Next follow current membership. Session state updates immediately; notification writes are coalesced so rapid playlist events do not drop the latest title/actions under Android's rate limit. Native PiP entry remains video-only; an existing window can follow a mixed queue through audio and back to video without a second player or duplicate audio.

Offscreen video track decoding is disabled before its Activity/PiP surface disappears. Permitted audio, queue, position and play intent remain in the same player; returning re-enables video. Background disabled still pauses on leaving. Video-capability inference is advisory, with an honest warning and usable audio controls; transient track snapshots cannot permanently mark a valid item failed. Actual PlayerErrors still drive bounded failure handling. This distinction fixed the paused PiP-close/reopen regression found during validation.

Package `com.youplayertube.app`, minSdk 26/Android 9 support, all 58 original definitions, four tabs and original ten-screen/provider decisions remain. Room v1, preferences, backup policy, permissions, dependencies, toolchain and existing test signer are unchanged. No destructive migration, original-file deletion, unauthorized provider playback/download, merge or Play submission.

## Executed verification and valid reuse

| Check | Source/run | Actual result |
|---|---|---|
| Final Cloud build/JVM/lint | `7492f2d` | App/test APKs assembled in 1m53s; 73 tests, 0 failures/errors/skips; lint 0 errors/11 warnings |
| Final Actions build/JVM/lint | [48577986782](https://github.com/rahadul231/YouPlayerTube/actions/runs/48577986782), `7492f2d` | Passed: 73 tests, 0 failures/errors/skips; app/test APKs and lint successful (job149263603705) |
| Android 9/API28 | [48504879087](https://github.com/rahadul231/YouPlayerTube/actions/runs/48504879087), `f060971`, executed job149008460704 | 50 tests, 0 failures/errors/skips; 4 upgrade/replacement checkpoints; both restoration checks passed |
| Android/API36 | Same run/source, executed job149008460717 | 50 tests, 0 failures/errors/skips; 4 checkpoints; both restoration checks passed |
| Android/API37.0 | [48575287275](https://github.com/rahadul231/YouPlayerTube/actions/runs/48575287275), `dc6caf5`, job149254026907 | 50 tests, 0 failures/errors/skips; 4 checkpoints; both restoration checks passed |

The API28/36 code path is unchanged by the guarded API37 factory, so successful checks were retained rather than rerun. API37 was rerun after its actual failure, with all original assertions. Its focused run's independent build job failed the property-level opt-in lint declaration; the device job nevertheless completed successfully. The final helper-level declaration passes Cloud lint; a separate build-only Actions run verifies that final source. The Android job is intentionally unrun/skipped in build-only mode, not counted as executed again. Overall run failures are not relabeled as whole-run successes.

Before the fix, API37 at f060971 executed 50 tests with 1 paused-PiP-reopen failure (49 passed). Baseline prepare/upgrade verify passed, but later same-version replacement and process/fresh-launch checks were unrun after the suite failed. The new API37 pass separately executes all four checkpoints and both restoration checks. Compilation is never counted as Android test execution.

Cloud used JDK17, the checked-in Gradle9.6 wrapper and existing-key guard with a 4GiB build-process heap override. No toolchain/dependency pin changed. Final raw output is cloud-final-build.txt, JVM XML is jvm-final/, lint is lint-final.xml, and signature is signature-final.txt. Previous logs/XML remain separate evidence. Original and failed reports must not be summed into the final test counts.

The 50-case Android suite includes eight new queue cases: actual Library selection/order, paused/playing transport and native completion/title; editing with retained position/Library rows/original SHA256; real lost grants; missing/damaged sources/bounded exhaustion; Android MediaSession/notification through rapid changes/Home/screen lock/Stop; fullscreen/rotation/recreation/native SystemUI PiP expansion through video/audio/video; actual480×240dp at200% font scale with48dp queue targets; and delayed lookup via a gated repository port with real Room/ExoPlayer. Existing import/recovery/DB/formats/background/PiP/accessibility regressions also execute.

Stronger background/PiP checks require advancing audio while video is disabled offscreen, actual selected video on return without resetting player/position, and READY/error-free video dimensions plus correct paused/playing intent after closing/reopening PiP. The passing API37 log contains no released-codec detachSurface error or Decoder failed entry. Numeric FIT/layout/focus assertions execute; screenshot pixels and TalkBack spoken output are not independently reviewed in Cloud.

Upgrades use actual version9 production source `6802357daef1a0e1919239ab6e80d112bd1767bb`; only test fixtures/manifest are refreshed. Real adb install-r v9→v10 and same-version replacement retain Library/preferences/grants without uninstall/data clear. Controlled CI keys differ from owner signing. Real background process termination restores Library; force-stop/fresh launch returns Home. These are separate outcomes, not additional unique JUnit cases or queue-persistence claims.

Representative format regressions execute MP4/MKV (AVC/AAC), WebM (VP9/Opus), MP3 (MPEG audio), M4A (AAC), WAV (PCM), Ogg (Vorbis), FLAC. WMV/ASF and damaged MP4 are expected extractor rejections. This is not universal container/profile or Samsung codec certification; no decoder dependency was added.

## Resume preservation and focused repair

The resumed checkout was codex/local-playback-queue at f060971 with PR11 open/draft. All57 modified/untracked files, including51 evidence files, were snapshotted before edits; the original22 mentioned by the owner were not discarded. A hash manifest records that snapshot. Existing valid/failed evidence is retained and newer Cloud results use separate final paths.

The API37 failure was Media3 1.8 calling MediaCodec.detachOutputSurface after codec release during paused PiP closure. Api37RenderersFactory overrides the existing protected detached-surface capability hook to use Media3's placeholder-surface path on API37+. Normal codec selection, audio renderers and security checks remain inherited. Android26–36 retains the original factory. This adapter must be reviewed when updating Media3; it adds no decoder library, DRM bypass, replacement PiP/task, dependency or permission. Launcher branding is untouched.

## Verified owner update APK

`YouPlayerTube-0.0.11-phase03.9-v10-75e77949.apk` — code 10/name `0.0.11-phase03.9`, upgrading previous owner code 9. SHA256:

`75e77949039198ec6ae935e78ab03f2526a57bcfe1dd4dfed571c4c49ed0f605`

Public signer SHA256:

`1d752f8188831d8c46717f6ea0af00e4018d00b5ea7521f14cca31e59fb357c2`

Direct certificate comparison with the delivered owner version 9 APK matches. The existing-key guard prevented accidental key creation; no key/password is in repository or delivery archive. Earlier undelivered candidates were retired to avoid ambiguous download links. This remains a TEST APK, not production signing. Disposable Actions APKs can use a different certificate and must not be substituted for the owner update. Install as an update, preserving the existing app/data; do not uninstall or clear storage.

## Samsung evidence and remaining limits

The owner confirmed Phase 03.8 duplicate import shows Already in Library and retains one entry. Removal, relinking, TalkBack/Voice Assistant, calls and headphone/Bluetooth disconnection remain UNVERIFIED. Earlier sound/seek/fullscreen/background/notification/PiP confirmations remain prior-milestone user evidence. New queue acceptance and v9→v10 retention on Samsung are phone checks, not claimed here.

This is a session queue: Stop, process loss, force-stop or package replacement can clear it. Library/grants/preferences remain separately persistent when Android retains data. Saved playlists/process-death queue reconstruction, repeat/shuffle, timer/history and remaining R2/release scope stay PLANNED. The first-100 Library display cap remains; search/pagination are not added. Original artwork and official-policy/Play Console gates remain BLOCKED/unknown, separate from independent development. No universal codec/OEM or prolonged battery-restricted playback guarantee is made.

[Behavior and short Samsung checklist](../../phase-03-9-playback-queue.md).

## Failed/interrupted attempts retained

- Run `48493903404`/source `07fc2b8`: API 28 executed 50 cases with one new PiP-entry fixture failure; API 36 executed 50 with that failure plus the legacy background-on PiP-close failure. API 37 failed plugin resolution before compilation (zero tests). Files use `attempt1`.
- Run `48496353591`/source `cc47b41` was canceled before device execution after strengthening rendered-frame readiness; it is not passing evidence. The disabled-PiP fixture now restores the actual prior AppOps mode instead of potentially leaving the wrong default/denied state.
- Run `48496531370`/source `ff329ed`: all three APIs executed 50 cases with one failure each. API 28 needed native expansion to reach RESUMED before Back. API 36 reported a renderer error on PiP close; API 37's notification title assertion failed. Production notification coalescing and proper CharSequence assertions address the latter; raw/XML use `attempt2`. Its build failed plugin resolution before tests.
- Run `48498603463`/source `246406d`: build/73 JVM, API 28/36 each 50 cases, upgrades and restoration passed; API 37 had a pre-compilation plugin failure. Stricter diagnostics exposed `c2.goldfish.h264.decoder`/releaseOutputBuffer errors even in a passing paused-close case. Files use `attempt3`; causal diagnostics are retained.
- Run `48500259210`/source `5789922`: API 28 passed; API 36 executed 50 cases with one stronger paused-reopen failure. Trying the real AOSP software decoder reproduced the surface error, so the emulator-only hypothesis was insufficient. API 37/build failed plugin resolution. Files use `attempt4`.
- Run `48502343024`/source `045134d`: build/73 JVM and API 28 passed. API 36 executed 50 with one paused-reopen failure; API 37 executed 50 with that failure and a wrong-thread read in failure diagnostics. Offscreen track lifecycle removed the renderer error, but transient capability inference still needed to be nonfatal. Files use `attempt5`. The failure-handler getter was subsequently fixed without weakening assertions.
- Run `48504318858`/source `e0189a1` was canceled for that diagnostic-only correction before final device evidence. It is not a complete pass.
- Current run's first API 37/build attempts failed resolving the existing Compose 2.4.10 plugin before compilation/tests; zero tests executed by those failed jobs. Isolated retry results are recorded above. No dependency pin was changed to hide a failure.
- One Cloud lint invocation was interrupted after sustained lack of output. Its incomplete log is preserved and not counted as passing. A fresh guarded 4GiB build completed as reported above.

- Resume: API37 f060971 failed50/1 with detachSurface on a released codec; failed raw/XML and unrun-check distinctions are retained. The focused dc6caf5 device job passed50, all checkpoints and restoration. Its independent lint job and the initial Cloud attempts failed the opt-in placement, not the playback assertions. Source7492f2d scopes that opt-in to a helper; Cloud73/lint0error verification is separate and build-only CI completes the final gate.
