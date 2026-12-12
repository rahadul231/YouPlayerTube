# Phase 03.11 — original-source launcher icons

Date: **2026-12-12, Asia/Dhaka**. **IMPLEMENTED / AUTOMATED VERIFICATION COMPLETE; Samsung normal-icon/Library-preference retention now user-confirmed2026-12-13; see [physical scope](samsung-confirmation.md).** PR14 stays unmerged. The original supplied symbol is used, without the wordmark or a generative redraw. AlternativeB and the generated approximateA are not production sources.

Application/resource source: `047e2b90d544b60e359c816e94e8332438f026f0`.
Final test/workflow source: `9b31488b00020fa77a52c9886bfb58a217de0c08` (test/diagnostic-only changes; production APK/resources identical).
[CI75](https://github.com/rahadul231/YouPlayerTube/actions/runs/48851314691) passes build and affectedAPI28/36. ValidAPI37 passing evidence is reused from [CI74](https://github.com/rahadul231/YouPlayerTube/actions/runs/48848024073), job150205637161. CI74's overall result remains FAILED because its other two jobs failed; it is not relabeled successful.

## Original artwork and exact processing

The owner chose the original logo unchanged and then supplied `1793991313985_IMG_7010.JPG.zip`. It contained one60301-byte1600×900JPEG, preserved byte-for-byte as `artwork/launcher/original-logo.jpeg`.

- ZIP SHA256: `93842d365058cdcda756a13d021d034258237072260394767dd3f93dd553230f`.
- JPEG SHA256: `a03efffb273246aa1a4e02e5f9a989257067e9262a85a79505bfe746a94a8477`.
- Symbol crop: x400,y40,width810,height500; excludes the separate wordmark and retains the complete orbit. All405000 decodedRGB pixels match the source region in the losslessPNG.

Deterministic JDK ImageIO performs only the crop and uniform density scaling. No tracing, generative editing, recolouring or background removal. Source white backdrop is retained; JPEG whites can be253 rather than255. Standard resampling interpolates pixels without changing the design/proportions. Original compressed JPEG bytes are unchanged and retained alongside crop/provenance. `scripts/GenerateLauncherIcons.java` fails closed if its source digest changes. CI regeneration reproduces the committed artwork/resources; font-dependent documentation previews are not cross-host byte goldens.

The adaptive bitmap uses a108unit/432pixel canvas, with the crop60units wide and centered. Legacy uses a72unit canvas with the same60unit artwork. Foreground/background overscan follows native Android adaptive geometry. [Deterministic mask/size previews](../../branding/rendered/original-symbol-masks.png) are actual32/48/96/192pixel samples under four simulated shapes. Native Android renders are also retained and inspected. These are not Samsung screenshots.

## Implemented files and protected behaviour

Production delta: application icon/roundIcon manifest references; two v26 adaptive XMLs; two v33 adaptive XMLs including monochrome; normal foreground/monochrome PNGs; white colour resource; ten normal/round legacy density PNGs(48/72/96/144/192); code14/name0.0.15-phase03.11. Source/provenance, generator, tests and evidence accompany these files.

Android13+ can optionally tint an original-derived alpha silhouette, retaining the play cutout and orbit. This is the launcher's themed representation; the normal red/white artwork remains unchanged. Android9 loads the full-colour v26 fallback. The blue-tint sample is an actual native monochrome layer rendered with a sample tint, not a screenshot of a specific OEM wallpaper/theme.

Application Kotlin and existing navigation, player/queue/fullscreen/background/PiP, media repositories, Roomv1, preferences, backup policy, permissions, package and dependency/toolchain pins are unchanged. All58 requirement definitions and provider boundaries remain. The ten-screen composite is visual context, not authorization for restricted YouTube features, fabricated counts or unfinished-feature claims. Launcher branding does not establish custom SplashScreen acceptance.

## Actual automated results

| Check | Result / source |
|---|---|
| Cloud wrapper debug APK / corrected Android test APK | SUCCESS; JDK17, existing Gradle9.6/toolchain |
| Cloud JVM | 88 executed,0failures/errors/skips during initial run; valid results reused after test compile correction |
| CI74 and CI75 build/JVM/regeneration | SUCCESS; each explicitly reports88 executed JVM cases |
| Cloud lint | 0errors,19warnings; full report retained |
| Android9/API28 | CI75:64executed,0failures/errors/skips |
| API36 | CI75:64executed,0failures/errors/skips |
| API37 | CI74 job150205637161:64executed,0failures/errors/skips; reused for unchanged production source |
| Each API's upgrade/replacement | 4sequenced checkpoints: v13prepare→v14verify, then currentprepare→package replacement→verify; no uninstall |
| Each API's restart checks | 2outcomes: real background-process termination restores Library; force-stop/fresh launch starts Home |
| API36 extra current repetition | 3additional v14 runs of the original PiP-close/background/reopen case, all pass |
| Separate API36 diagnostic baseline | 3v13 control runs of the same case, all pass; not counted as current-version passes |

The64case suite retains61existing cases and adds3native launcher methods. It includes existing media-source/import/duplicate/grant/Room/recovery/accessibility, queue, playback, background notification/Stop, fullscreen/rotation/metadata and nativePiP checks. Initial application Kotlin is unchanged by the later round-icon expectation correction and added failure messages; API37 satisfied the stricter primary-ID condition, so its passing image/pixel assertions remain valid under the corrected normal-or-round expectation. No unnecessary API37 rerun was used to replace valid results.

New launcher methods actually verify native AdaptiveIconDrawable and round resources, unchanged app label/entrypoint, all ten packaged legacyPNG decode dimensions, complete red geometry/white play triangle under the native system mask, four Android Canvas shape clips at32/48/96/192, and nativeAPI33+ monochrome availability/transparent cutout. API28 explicitly checks its actual v26 normal fallback; Android13 themed support is N/A there, not a claimed API28 themed test. Alternate Canvas masks are controlled simulations; native default mask pixels were also saved. Native PNGs were downloaded from Actions and visually inspected.

Upgrade assertions retain Room rows, readable persistedURI grants for media, Library sort/background preference and a private-file marker. These are synthetic emulator records, not direct inspection of the owner's phone. Strict collection checks raw runner events, exactly64cases, the three new methods, all four upgrade transcripts and both restart messages. `final-execution-summary.json` maps platforms to their actual runs/source commits. Raw transcripts, XML, artifact digests, checkpoints, original and native renders are retained.

## Failed and unrun history — not counted as passes

The initial Cloud overall build FAILED because a new test passed a nullableDrawable to a nonnull helper.88JVM cases had already passed. The corrected Cloud build reused those valid JVM outputs(UP-TO-DATE) and compiled the Android tests. Android-test compilation was never counted as device execution.

CI74/API28 executed64with3failures at a shared test helper: the emulator legitimately selected the manifest's roundIcon while the helper required primaryIcon. The corrected helper accepts either declared ID, preserving all drawable/pixel/density/mask assertions. This is a test expectation defect, not incorrect launcher wiring. CI75's full64case run then passes on28.

CI74/API36 executed64with1failure in the existing post-PiP-close background continuation check. Causal logcat shows c2.goldfish.h264.decoder CodecException0xe and a subsequent released-state flush error. It was not assumed to be a mere500ms sampling delay. Original assertions, seek conditions and500ms interval remain unchanged; only diagnostic context was added. All three launcher cases had already passed36. Later replacement/restart steps were UNRUN after both failed suites.

The API36 error did not reproduce in CI75's full suite, three additional v14 repetitions or three same-emulator v13 controls. **Its exact root cause is unestablished** as application, emulator or test timing; no production decoder/lifecycle fix is claimed. The failed result and causal logs remain visible, separate from current passes. No assertion/test was disabled to obtain a green result. Physical Samsung/OEM hardware smoke testing is still required.

## Lint accounting

Previous12warnings − resolvedMissingApplicationIcon +8new icon warnings =19. Added warnings: v26 folder redundant with minSdk26(1), opaque white legacy normal containers(5), monochrome absent on v26 variants(2). The v33 variants supply monochrome and native36/37 resolution/cutout tests pass. No warnings were suppressed. Existing PiP/dependency/backup/KTX/catalog warnings remain; backup policy was deliberately not changed. These warnings are not test failures or proof of Play compliance.

## Owner-signed review APK

`YouPlayerTube-0.0.15-phase03.11-v14-b368b4d4.apk`

- Packagecom.youplayertube.app; code14>delivered13; name0.0.15-phase03.11; minSdk26.
- APK SHA256: `b368b4d415a624f599c011bc99a0ffdcae749eab78a0f94a1710d4bef1ce04a9`.
- Public certificate SHA256: `1d752f8188831d8c46717f6ea0af00e4018d00b5ea7521f14cca31e59fb357c2`.

Actual deliveredv13 and builtv14 APK certificates match. Package/version/resources were read back from the APK. Private keystore/passwords were not displayed, copied, uploaded, regenerated or rotated. Actions APKs use isolated test signing; the owner update is the separately verified Cloud-built APK. Original full wordmark/source JPEG and historical proposal board are outside app resources and are not substituted into the launcher.

## Samsung checklist — original checklist; limited confirmation now recorded

1. Install the exact deliveredAPK as Update. Do not uninstall or clear app/launcher data. Confirm Library imports, sort and background preference remain.
2. Inspect Home shortcut and Apps drawer: original red orbital-play symbol, no wordmark inside the icon, retained white backdrop, full orbit/proportions recognizable at normal size. Label remainsYouPlayerTube. Open it.
3. If an old shortcut icon remains cached, compare Apps drawer, allow time or restart the phone. Do not clear Samsung launcher storage, which can remove the home layout.
4. Briefly play imported media, use queue, fullscreen/rotation, background notification/Stop and PiP/return. Report regressions separately.
5. Android9 does not support Android13 themed icons. Newer supported launchers' actual wallpaper/theme behaviour remains a separate manual check.

On2026-12-13 the owner replied “Everything was perfect 100%” to the launcher/Library/preferences question; [exact words and limits](samsung-confirmation.md). Normal-icon appearance and retained Library/preferences are confirmed; cache procedure, individual playback regressions and newer-device theming are not inferred. Prior Samsung portrait/landscape fullscreen, multiple import and other reported playback confirmations remain separate. Calls, headphone disconnection, removal/relink and spoken TalkBack remain unverified unless separately confirmed. Numeric emulator assertions are not physical Samsung recognition/cache tests.

## Remaining release limits

Original branding remains visually close to YouTube; the owner explicitly selected it. Implementation is not trademark clearance or Google Play approval. Current official-policy text remains unverified after recorded outbound403; production signing/backups, public naming/listing and Console gates remain separate. Existing test certificate is not production signing. No merge, key rotation, rename, purchase or Play submission. Review PR14 and Samsung acceptance before further integration.
