# Phase03.11 — original-source launcher icons (verification in progress)

2026-12-12, Asia/Dhaka. PR14 remains draft/open/unmerged. App source047e2b9; Actions74/run48848024073 is running. No delivery or Android execution pass is claimed yet.

## Approved artwork and processing

The owner explicitly chose the original supplied symbol unchanged, rejecting alternativeB. The approximate generated comparison board is not a production source. Uploaded ZIP93842d365058cdcda756a13d021d034258237072260394767dd3f93dd553230f contained one1600×900JPEG. JPEG60301bytes/SHA256a03efffb273246aa1a4e02e5f9a989257067e9262a85a79505bfe746a94a8477 is preserved byte-for-byte under artwork/launcher. It matches the visually reviewed original logo.

A fixed x400/y40/width810/height500 region contains the complete symbol/orbit above the wordmark. Source-region PNG is lossless: all405000 decodedRGB pixels equal the source. Deterministic JDK ImageIO performs uniform density scaling only. No generative redraw, tracing, recolouring, background removal or use of generated optionA. Source white backdrop remains; JPEG white can be253 rather than255. Standard resampling interpolates pixels while preserving design/proportions. Original JPEG bytes and source crop are retained with provenance/digests.

Normal adaptive and round icons reference432px bitmap layers corresponding to108units with the crop60units wide. Legacy72unit canvas uses the same60unit art width and produces normal/round PNGs at48/72/96/144/192. All essential red geometry survives four simulated masks at32/48/96/192exact pixels; previews were inspected. These are deterministic resource previews, not screenshots from Samsung.

Android33+ optionally supplies an alpha silhouette derived from the original red geometry. Android's themed launcher applies its own tint; play triangle and negative space remain transparent. This is system-themed representation, not a new symbol or a colour change to the normal icon. Android9 loads the full-colour v26 fallback. No new Y/lettering/icon concept is introduced.

## Files and protected boundaries

Production changes: manifest icon/roundIcon resource references; v26 and v33 adaptive XML; foreground/monochrome PNGs; white colour resource; five normal/round legacy densities; code14/name0.0.15-phase03.11. New deterministic generator, source/provenance, native Android tests and v13 upgrade baseline/evidence accompany them. Application Kotlin, player/queue/fullscreen/background/PiP, Room schema, preferences, backup policy, permissions, package and dependency/toolchain pins are unchanged. All58 requirement definitions and original provider/feature boundaries remain. The ten-screen composite supplies visual context only; no feature claims/counts are newly treated as working.

## Cloud checks actually completed

- Existing wrapper/JDK17: debug APK assembly, lint and corrected Android-test APK compilation SUCCESS.
-88 JVM cases executed in the initial build:0failures/errors/skips. The initial overall build FAILED because the new Android test used a nullable Drawable without a nonnull check. The follow-up build corrects only test source and reuses the valid unchanged JVM results(UP-TO-DATE), rather than claiming a second fresh execution. Both transcripts and individual XML are retained. No Android tests executed locally; Cloud has no /dev/kvm.
- Lint:0errors/19warnings. Compared with the previous12, MissingApplicationIcon is resolved and8 icon warnings are added: v26 folder/minSdk26 redundancy(1), opaque white legacy normal containers(5), missing monochrome on v26 variants(2). Monochrome is supplied in v33, with actual native resolution to be checked. These remain visible, not suppressed or counted as errors. Existing backup/Play/PiP warnings remain separate; backup policy is preserved.
- Owner APK verification: same public certificate1d752f8188831d8c46717f6ea0af00e4018d00b5ea7521f14cca31e59fb357c2, packagecom.youplayertube.app,14>delivered13. APK SHA256b368b4d415a624f599c011bc99a0ffdcae749eab78a0f94a1710d4bef1ce04a9. The private key/passwords have not been displayed/copied/uploaded or regenerated.

## Actions gates — PENDING

Expected64 Android cases perAPI28/36/37(61unchanged+3native icon methods), four v13→v14/replacement checkpoints and two real process/fresh-launch outcomes perAPI. Build-debug runs fresh JVM tests and original-art regeneration/diff verification. Font-dependent documentation raster bytes are not cross-host resource goldens.

New actual Android assertions: platform/round resource resolution and unchanged label/entrypoint; legacy APKPNG decode sizes; native mask retains all red geometry and white play triangle; four Canvas mask shapes at four exact sizes with no clipped red pixels; API33+ native monochrome availability and transparent cutout; API28 actual v26 colour fallback with theme support explicitly N/A. Native outputs are retained in Actions launcher-renders artifact. Compiled tests are not executed tests; numeric assertions are not a physical Samsung recognition check.

## Samsung checklist — UNVERIFIED for the new icon

1. Install the delivered version14 APK using Update; do not uninstall or clear app/launcher data. Confirm existing Library entries, sorting and background preference.
2. Inspect Home shortcut and Apps drawer. The original red orbital-play symbol should appear without text inside the icon, on its retained white backdrop; app label remains YouPlayerTube. Confirm orbit is complete, proportions intact and symbol recognizable at normal size. Launch the app from it.
3. If an old shortcut icon remains cached, check the Apps drawer and allow time or restart the phone. Do not clear Samsung launcher storage, which can remove the home layout.
4. Briefly import/play a file, use queue, fullscreen/rotation, Home/background notification and PiP; preserve existing imports/preferences. Report any regression separately.
5. Android9 does not provide Android13 themed icons. Themed behaviour on a supported newer launcher remains a separate manual check. Exact Samsung/OEM icon masks/cache/shadows are not established by emulator numeric assertions.

Previous owner confirms portrait/landscape fullscreen, multiple import and other narrowly reported playback checks; this is not expanded into icon acceptance, square/metadata coverage, spoken TalkBack, calls, headphones or removal/relink. Those unreported physical checks remain unverified.

## Remaining release limits

User-selected original strongly resembles YouTube's red play-button branding. This implementation honours the owner's decision; it is not trademark clearance or Google Play approval. Current official branding/Play policy text remains unverified after recorded outbound403; production signing, public naming/listing and Play gates remain separate. Existing test certificate is not a production-key decision. No merge/key rotation/purchase/Play submission.
