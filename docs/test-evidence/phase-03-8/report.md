# Phase 03.8 — verification report

Date: 2026-12-10 (Asia/Dhaka). [PR #10](https://github.com/rahadul231/YouPlayerTube/pull/10) is open and unmerged, stacked on PR #9 and prerequisites #3–8. Application source: `fd1fffdea217eff29bf1f3ea71040b4b1c3e3ff1`. Final tested source: `91a9b1d22c7fd042adcbea73464d5bef6ecd8d2f`; differences after the application commit are tests/evidence only.

## Implemented and preserved

Confirmed Library removal deletes app metadata/collection associations only, never the original document. Read-only access checks distinguish readable, provider-not-found/missing, lost permission and unavailable provider. Locate file inspects actual media tracks and requires lasting SAF access before transactional relink. Relink retains ID, creation time and associations; stale/conflicting sources cannot overwrite another item. Same-URI imports refresh one row; reimport after relink finds the retained ID by source. Different documents sharing a filename remain separate. Failed/canceled changes retain entries and pre-existing access; successful changes stop affected playback before releasing unused grants.

Explicit black content on red buttons corrects inherited purple text. Enabled normal-text palette pairs meet the tested 4.5:1 target (black/#EF202B:4.9116:1); meaningful red icons meet3:1. Player/Library labels and48dp hit targets, a48dp adjustable seek surface, real keyboard navigation and200% layouts are covered below. Video aspect, normal/fullscreen playback state, background controls and native PiP are retained.

All58 original requirement definitions, four tabs and original ten-screen design intent remain. Package `com.youplayertube.app`, minSdk26, compile/target37 provisional, existing toolchain/dependencies, Room schema v1 and backup policy are unchanged. No original-file write/delete API, destructive migration/reset, signing rotation, merge or Play submission was introduced.

## Executed automated results

[Actions run48428394341](https://github.com/rahadul231/YouPlayerTube/actions/runs/48428394341), source91a9b1d. Modern jobs passed on attempt1; only the pre-compilation API28 dependency failure was retried.

| Environment | Actually executed | Result |
|---|---|---|
| Cloud JVM |64 tests |0 failures/errors/skips |
| Actions JVM/build |64 tests; app/test APKs and lint |Passed |
| Android9/API28 |42 tests +4 sequenced upgrade/replacement checkpoints |Passed;0 failures/errors/skips |
| Android/API36 |42 tests +4 sequenced upgrade/replacement checkpoints |Passed;0 failures/errors/skips |
| Android/API37.0 |42 tests +4 sequenced upgrade/replacement checkpoints |Passed;0 failures/errors/skips |

Cloud debug build and instrumentation compilation succeeded with existing-key guard, JDK17 and checked-in Gradle9.6 wrapper. Lint:0 errors/11 warnings (existing release/toolchain advisories and Uri.parse-to-KTX suggestions). Compiling the test APK is not counted as executing Android tests. Raw Cloud build/lint/JVM XML and actual runner transcripts/converted XML are retained alongside this report.

Passing modern runtime jobs: API36 `148748090462`, API37 `148748090889`; build `148748090995`. API28 final job: `148946394237` (attempt2).

Android coverage includes actual URI permission revocation/regrant, moved synthetic files, real Room relink/duplicates/conflict/stale guards and reopening, retained playlist/favorite/watch-later/history associations, unchanged original SHA256 on removal, and removal of a background-playing entry ending its shared session/notification. Preference/metadata/permission retention is checked through `adb install -r` from actual version8 production sources (`6faad65`) to version9, then same-version replacement. Only the baseline's test-only fixture sources/manifest are refreshed; baseline application code is unchanged. CI uses its own isolated per-job signing identity; owner APK signing is independently checked below.

Real background process termination restores Library; force-stop/fresh launch returns Home on all three APIs. These are separate restoration outcomes, not extra unique JUnit cases.

Accessibility tests assert48dp hit regions, labels/no blank clickable overlays, actual edge-tap/drag positions, accessible SetProgress seeking and keyboard left seeking, accepted starting keyboard focus and Close→PiP→Exit traversal. A native Android Tab event establishes keyboard mode before assertions. Library confirmation/cancel/removal and actual2.0 font-scale portrait/landscape checks execute. Small480×240dp landscape player tests run at200%, assert essential controls fit without scrolling and actual FIT video aspect; normal/fullscreen/rotation tests retain the same player, position and playing/paused state. Existing background/PiP/native-expand/format regressions run again.

CI synthetic screenshots/full logs remain in Actions artifacts. Screenshot pixels were not independently visually reviewed in Cloud; quantitative bounds/aspect/configuration assertions did execute. TalkBack spoken output/service behavior is not established by semantics or keyboard tests. API37 retains the existing isolated host-decoder workaround with real AOSP software AVC decoding.

Final run conclusion: **SUCCESS**, including the isolated API28 retry. Full logs/screenshots remain in [Actions](https://github.com/rahadul231/YouPlayerTube/actions/runs/48428394341); report artifact metadata is retained in actions-artifacts.json.

## Owner update APK

`YouPlayerTube-0.0.10-phase03.8-v9-da5ebba8.apk`, code9/name0.0.10-phase03.8, package `com.youplayertube.app`. SHA256 `da5ebba8f6700386aae6b543c9fe1af08e6901637ebf2e8604033e2855005fb8`. Public signer SHA256 `1d752f8188831d8c46717f6ea0af00e4018d00b5ea7521f14cca31e59fb357c2`, directly compared with delivered owner version8 APK. Guarded Cloud build used the existing owner TEST key; this is not production signing. No private key/password is in repository or report/delivery archive. An earlier undelivered candidate was removed to prevent confusing links.

Install as an update, keeping the existing app/data. Do not uninstall or clear storage. Disposable Actions APKs may have a different signer and are not owner updates. Actual Samsung code8→9 installation/retention remains a phone check.

## Samsung evidence and remaining limits

Prior owner reports: sound/pause/seeking/reopen, fullscreen controls hide/show, background audio/media notification and native PiP work. These are prior-milestone user observations, not new Phase03.8 automated/device evidence. No new Samsung result is asserted here. Actual TalkBack/Voice Assistant speech/order, largest Samsung font/display zoom, provider-specific behavior, incoming calls, real headphone/Bluetooth disconnection and prolonged battery-restricted playback remain UNVERIFIED.

[Behavior/architecture and Samsung checklist](../../phase-03-8-library-recovery.md). Provider-not-found is not proof of physical deletion; some providers keep a stable URI after moving a file. Availability is transient. First100 metadata display cap, search/pagination, complete collections/history UI, export and unfinished release scope remain PLANNED. Original artwork masters remain missing. Official-policy access/Play Console remain BLOCKED/unknown; no production readiness claim is made.

## Exact representative format coverage

The format loop checks parsed track types and actual playing decoder MIME types; this is not universal support for every codec/profile in a container. The following fixtures passed on all three APIs in the final suite.

| Container | Video codec | Audio codec |
|---|---|---|
| MP4 |H.264/AVC |AAC |
| MKV |H.264/AVC |AAC |
| WebM |VP9 |Opus |
| MP3 |none |MPEG audio |
| M4A |none |AAC |
| WAV |none |PCM (`audio/raw`) |
| Ogg |none |Vorbis |
| FLAC |none |FLAC |

WMV/ASF fixture and damaged MP4 were expected extractor rejections; unsupported playback retained its stored entry and reported an error. No extractor/decoder dependency added. Samsung codec combinations beyond reported files remain unverified.

## Failed attempts retained separately

- Run48422929372/source1b57ed8: API28 plugin resolution failed before compilation (zero Android tests). API36 and37 each executed42 tests with one slider size assertion failure; the other41 passed. Initial layout-only measurement was followed by checking actual hit bounds.
- Run48424960443/sourcea674149: all three APIs executed42 tests with one failure, confirming the actual stock slider hit height was44dp. Fixed the application with a real48dp parent hit/adjustable surface while retaining native child dragging; the requirement was not weakened.
- Run48426721261/sourcefd1fffd: all three APIs executed42 tests with one header focus assertion failure. Target size, edge/drag handling, accessibility SetProgress and keyboard seeking passed first. The test had ignored acceptance of a focus request while potentially in touchscreen mode. Final test setup enters native keyboard mode and asserts starting focus before traversal; no production focus workaround was added solely for tests.
- Final run48428394341/source91a9b1d: first API28 attempt failed resolving the existing Compose plugin before compilation (zero Android tests); the isolated retry passed42 tests,4 upgrade/replacement checkpoints and both restoration outcomes. No dependency pins changed and successful modern jobs were not restarted.

Failed raw transcripts/XML remain clearly named attempt1/2/3 and are not counted as passing final results. The prior Cloud transport interruption recovered with saved files intact. The final reports commit changes documentation/evidence only; application/test/workflow sources remain those verified above.
