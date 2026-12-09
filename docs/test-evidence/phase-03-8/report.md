# Phase 03.8 — actual verification report

Application source `fd1fffdea217eff29bf1f3ea71040b4b1c3e3ff1`.

Review PR [#10](https://github.com/rahadul231/YouPlayerTube/pull/10), open/unmerged and stacked on PR #9 / prerequisites #3–8. No signing-key, application ID, backup policy, dependency or Room v1 schema change. Version code9/name0.0.10-phase03.8. All58 definitions and original ten-screen design intent preserved.

## Executed Cloud checks

Existing JDK17/Gradle wrapper9.6/Android37 configuration and existing-key guard. Debug app and Android-test APK built; **64 JVM tests, zero failures/errors/skips**. XML/build logs retained here. Lint **0 errors/11 warnings**, primarily existing release/tooling advisories and a new Uri.parse-to-KTX suggestion. Instrumentation compilation is not runtime execution. The Cloud workspace briefly disconnected and recovered with saved work intact.

## Android runtime checks

Pending final Actions execution; no passing result claimed yet. Private read-only synthetic providers exercise actual platform grants/revocation and moved files. Tests retain original-file SHA256, verify Room associations/reopen and stale/conflicting relink behavior, and exercise actual background-session invalidation on entry removal. UI tests check 48dp labels, keyboard traversal, confirmation cancellation/removal and 200% landscape/player layouts. Upgrade tests install actual v8→v9 without uninstall and verify metadata, preferences and durable URI access; test-only baseline fixtures are refreshed without changing baseline application sources.

## Samsung observations (separate from automation)

Prior owner reports: local sound/pause/seeking/reopen, fullscreen controls hide/show, background audio/media notification and native PiP work. These reports remain prior-milestone evidence; no new Samsung result is asserted for Phase03.8. Real incoming calls, unplug/Bluetooth behavior, long battery-restricted playback, actual TalkBack speech/order and 200% Samsung controls remain UNVERIFIED. No emulator semantics assertion is described as TalkBack speech or physical-device testing.

## Behavior and limits

[Architecture/behavior and short Samsung checklist](../../phase-03-8-library-recovery.md). Removal changes metadata/collection references only; relink preserves stable ID, creation date and associations, checks actual media type and lasting access, rejects conflicts and rolls back new unused grants on failure. Same-URI reimport refreshes one row; identical filenames/different URIs stay separate. File-access state is transient and provider-dependent: missing means provider not-found, not proof of physical deletion. The first100 record display cap, search/pagination, collections/history UI and incomplete release scope remain planned.

No owner phone uninstall/data clear or key rotation. Official-policy access remains blocked and no Play readiness/submission claim is made. The public signer comparison is separate from ephemeral CI signing; only the verified owner-signed Cloud APK is an update for the phone.

## Initial failed verification (retained, not passing evidence)

Actions48422929372/source1b57ed8: build job passed; API28 could not resolve the existing Compose plugin before compilation (zero device tests). API36 executed42 tests:41 passed and one accessibility assertion failed measuring the Slider's painted/layout height rather than its touch bounds. Recovery/Room/background-removal and200% player transition tests passed in that run. Corrected the target-size check to inspect actual platform Compose hit bounds, retaining the48dp requirement, with explicit orientation/font assertions and keyboard order still required. Raw failed transcript retained; final rerun results are reported separately.

The corrected hit-bound check in sourcea674149/Actions48424960443 confirmed the stock slider hit region is actually44dp, not48dp (API28:42 tests/one failure). A real48dp parent hit/adjustable surface now owns edge taps, keyboard left/right and accessibility SetProgress while the child retains native dragging. The target requirement was retained; the final suite exercises an edge tap and real seeking action. This supersedes the initial hypothesis that only measurement was wrong.

## Owner update candidate

`YouPlayerTube-0.0.10-phase03.8-v9-da5ebba8.apk`, package `com.youplayertube.app`, code9/name0.0.10-phase03.8. SHA256 `da5ebba8f6700386aae6b543c9fe1af08e6901637ebf2e8604033e2855005fb8`. Public signing certificate SHA256 `1d752f8188831d8c46717f6ea0af00e4018d00b5ea7521f14cca31e59fb357c2`, directly compared with the delivered owner code8 APK. Guarded Cloud build used the existing owner test key. No private key/password is in repository, report archive or APK delivery folder. Earlier undelivered candidate was removed to prevent confusing download links.

Actual owner Samsung code8→9 installation/retention still requires the phone check. Install as an update, keeping app data; do not uninstall or clear data. CI artifacts have disposable runner signatures and are not owner updates.

## Exact representative format coverage

The existing format loop asserts parsed track types and the actual playing decoder output MIME types; it does not prove every codec/profile in a container. Final Actions results above determine completed execution for this source.

| Container | Video codec | Audio codec |
|---|---|---|
| MP4 | H.264/AVC | AAC |
| MKV | H.264/AVC | AAC |
| WebM | VP9 | Opus |
| MP3 | none | MPEG audio |
| M4A | none | AAC |
| WAV | none | PCM (`audio/raw`) |
| Ogg | none | Vorbis |
| FLAC | none | FLAC |

WMV/ASF fixture and damaged MP4 are expected extractor rejections; unsupported playback keeps its stored entry and reports an error. No extractor/decoder dependency added. Real Samsung codec combinations beyond the owner's reported files remain unverified.

Actions48426721261/sourcefd1fffd: API28 executed42 tests with one header focus-order assertion failure. Target size, edge/drag event handling, accessibility SetProgress and keyboard seeking reached/passed before that assertion. The test had requested Material-button focus without asserting acceptance while Android could still be in touchscreen mode. Final verification enters native keyboard mode with a platform Tab event and asserts that Close actually accepts focus before testing Close→PiP→Exit. It also explicitly verifies pointer edge-tap/drag positions, separately from accessibility seeking. No production focus behavior is changed merely to satisfy a test.
