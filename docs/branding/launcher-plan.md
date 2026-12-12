# Launcher branding — proposal stage

2026-12-11, Asia/Dhaka. Owner authorized branding work after confirming portrait/landscape fullscreen on Samsung. **No icon design is approved by this authorization.** Owner explicitly requires an icon proposal and approval before implementation. Initial work was documentation only; this branch now implements the owner-selected original artwork after the source ZIP arrived, stacked on unmerged PR13. Do not merge prior PRs automatically.

## Original references now supplied and reviewed

The owner supplied two images in this conversation on2026-12-11: `1793991313987_IMG_7011.PNG` (ten-screen composite) and `1793991313985_IMG_7010.JPG.jpeg` (logo/wordmark). These were visually reviewed in the conversation. The original PDF/vector master is still not on disk, but the supplied images are sufficient for this proposal; do not ask for the same images again. Earlier missing-reference notes are historical, superseded for proposal review.

The logo symbol is a red rounded rectangle containing a white play triangle, surrounded by a red elliptical orbital swoosh. The wordmark and underline are excluded from the launcher proposal. The first composite is a visual reference only: its YouTube/download/background claims, demo counts, architecture labels and feature checklist do not authorize changed provider boundaries or claims of implemented functionality. All58 requirements and current implementation statuses remain intact.

## Historical generated previews — superseded by original-source choice

![Original symbol and distinct alternative under illustrative launcher masks](previews/launcher-options-v1.png)

- **A — Original symbol:** symbol-only adaptation based on the supplied logo; no app-name text/wordmark. This is an illustrative reconstruction, not a pixel-exact extracted/traced source or approved production asset.
- **B — Distinct alternative (recommended):** an original white angular Y monogram with a broad open red orbit on charcoal, replacing the red play-button rectangle/white triangle combination. The app name/package remain unchanged; approval of this different mark is an explicit branding decision under YPT037/Q7, not permission to silently rewrite requirements.

Each option is shown as a circle, squircle, rounded square and monochrome/themed concept, with small-size views. The composite is AI-generated proposal artwork,1536×1024, saved with provenance/hash. Its48px/32px captions are illustrative, not measured production raster sizes. These are not Android-rendered masks, actual adaptive layers, verified safe-zone geometry or Samsung screenshots. Actual vector/layer geometry, monochrome legibility, density outputs and device behavior require verification after a choice is approved. No Android resources or manifest wiring have been implemented.

## Branding resemblance and Play preparation

Visual assessment: A retains the red rounded-rectangle/white-play-triangle combination strongly associated with YouTube. Adding the orbit does not remove that recognizable resemblance. B removes that combination and is more visually distinct while retaining the project's red/white/orbit theme. Recommend B for the next review step. This is a comparative design assessment, not trademark clearance or Google Play approval; the YouPlayerTube name and future store wording also need separate public-release review. No automatic rename or application-ID change.

Direct retrieval of the official YouTube developer branding guidelines and Google Play policy page was attempted, but the Cloud outbound proxy returned CONNECT403 for both. Exact URLs/results are saved in previews/official-policy-access.json. Current policy text was not successfully fetched or claimed verified. No policy conclusion or publishing guarantee is inferred from this blocked access; the existing release-readiness policy gate remains.

**Historical approval gate, now resolved:** owner selected the unchanged original symbol and supplied exact source bytes. B is rejected; generated A is not a production source. Do not ask the same A/B question again. Deterministic crop/sizing and Android packaging are authorized under the prior milestone; material artistic changes are not.

## Implementation only AFTER visual approval

1. Save the approved source, provenance and exact approval scope under a branding asset directory. Keep the mark separate from its wordmark. No unrelated UI/splash redesign, rename, package or provider-claim change.
2. Add Android adaptive foreground/background layers on a108dp canvas, with essential recognizable geometry inside the central safe area (nominal66dp); validate the actual chosen mark under each mask. Configure mipmap-anydpi-v26/ic_launcher.xml and ic_launcher_round.xml for Android9 compatibility.
3. Add a separately legible monochrome silhouette in Android13+ mipmap-anydpi-v33 adaptive resources. Use the launcher theme's tint. Themed-icon availability depends on launcher/OS; Samsung Android9 gets the normal icon, not an Android13 themed-icon claim.
4. Add legacy raster resources at mdpi48, hdpi72, xhdpi96, xxhdpi144 and xxxhdpi192 pixels, with round fallbacks where applicable. Check edges, alpha and density scaling. Set application icon/roundIcon only after approval.
5. Increment version code above13 (normally14 if no intervening delivery). Use the same existing test certificate, verified against the delivered APK; preserve com.youplayertube.app, Roomv1, preferences, backup policy and playback code. Never upload/rotate the private key.

## Acceptance and verification

- Owner has reviewed the original reference or explicitly authorized an independently designed replacement, and approved the concrete visual preview before resources are implemented.
- Automated render inspection covers circle, squircle, rounded-square and available OEM-style masks, with small-size and light/dark monochrome previews. Essential geometry stays recognizable and unclipped; centered artwork, clean alpha, distinct silhouette and contrast are visually reviewed, not inferred solely from XML compilation.
- Build debug APK with existing Cloud wrapper/toolchain; run applicable resource/lint/package tests and existing unit suite. Actual Android launcher installation/rendering on available API28/36/37 emulators is distinct from compiled-only checks. Retain renders and actual test reports.
- Verify same public signing certificate, higher version code, exact APK filename/source/checksum, unchanged package/manifest permissions/storage policies, and non-destructive upgrade retaining imports, persisted URI grants and preferences. Reuse valid unchanged playback evidence; run affected smoke/regression checks if lifecycle/resources change.
- Deliver owner-signed update and reports through an unmerged PR. Mark actual unrun/failed checks honestly. A Samsung launcher check must be supplied by the owner: update in place, inspect Home/app drawer at normal icon size, verify label/shape/recognizability and opening the app, Library/preferences plus brief playback/PiP/fullscreen regression. Do not clear launcher/app storage or uninstall to refresh icons; launcher cache delays are reported separately.

## Historical proposal-stage status — superseded by owner decision/source receipt below

TESTED (user report): portrait and landscape fullscreen orientation on Samsung, recorded separately in PR13. IMPLEMENTED: documentation and proposal board only. Reference-review gap is resolved for this proposal by the two supplied images. **BLOCKED on owner icon-preview approval**, not on another reference upload. PLANNED after approval: adaptive/legacy/themed launcher resources, resource/render/build/upgrade verification and a higher-version owner-signed APK. Current app, package, permissions, signing setup, Room data/preferences and playback remain unchanged. No new APK/build is justified at this proposal-only stage; unchanged earlier automated results are not relabeled as launcher tests.

## Owner decision — 2026-12-12 (Asia/Dhaka)

Owner statement: “No, keep the original without change what i have given. If it is mandatory, then option A.”

Selected direction: the **original supplied symbol**, without the wordmark, preserving its geometry, colours, proportions, white play triangle and orbital swoosh. OptionB is rejected. The generated optionA is only an approximate masked preview and is not approved as a replacement source. Adaptive/legacy asset sizing and launcher masks may present the original symbol with safe padding; they do not authorize drawing a different symbol, changing its palette or baking the generated approximation into the app. The alternative was a design recommendation, not an established mandatory Play requirement. No newly verified policy text establishes a forced redesign; existing public-release review remains separate.

Approval of the original direction is recorded. Do not ask the owner to choose A/B again. Implementation of unchanged original-symbol launcher resources is authorized by the earlier task once exact source artwork is available. A material visual change or a modified standalone monochrome mark still needs review; Android13 themed output must be presented honestly as system-tinted rendering rather than a change to the normal full-colour symbol.

**Technical source-file blocker:** the two original images are visible in conversation, but neither is materialized as an accessible local file and no downloadable uploaded-file identifier is available in this tool context. A scoped filename/image search found only the generated comparison PNG and its saved copy. The download_file tool requires an actual Sediment file ID; filenames and a Windows path cannot be substituted or invented. The image-generation tool can reference the conversation, but cannot establish pixel-exact reproduction. Therefore do not generate another approximation, trace from the contact sheet or silently alter the artwork.

One next step: request a downloadable ZIP containing the original `1793991313985_IMG_7010.JPG.jpeg` (or an existing symbol-only PNG/SVG master). A ZIP preserves the supplied image bytes and avoids another reference-only inline image. Record source digest/provenance when available, then prepare the original-symbol assets and real mask previews without modifying source art. This is a request for accessible source bytes, not another design-approval gate.

Current status: original direction APPROVED; optionB REJECTED; exact source bytes BLOCKED. No app icon/manifest/version/signing/storage/playback changes or APK build have occurred in this documentation-only update. No claim of a new build, tests, Samsung icon acceptance or Google Play approval.

## Original ZIP received — Phase03.11 implementation, 2026-12-12

Owner supplied the requested downloadable ZIP, resolving the exact-source blocker. The archive contained one60301-byte1600×900JPEG, preserved byte-for-byte as artwork/launcher/original-logo.jpeg. SourceSHA256 `a03efffb273246aa1a4e02e5f9a989257067e9262a85a79505bfe746a94a8477`; uploadSHA256 `93842d365058cdcda756a13d021d034258237072260394767dd3f93dd553230f`. The provided image was inspected before use. No embedded instructions were present beyond the visual artwork.

The symbol occupies the top of the image. A fixed x400,y40,width810,height500 crop excludes the wordmark and preserves all405000 decodedRGB source pixels exactly in a losslessPNG. Deterministic JDK ImageIO processing creates standard resource sizes by uniform interpolation; no generative redraw, tracing, recolouring, background removal or use of the approximate optionA/B board. The source's white backdrop is retained. Source pixels can include253/253/253JPEG white; preserving them is intentional.

IMPLEMENTED (verification pending): v26 adaptive foreground/background and round variant; v33 monochrome declaration; normal and round legacy PNGs at48/72/96/144/192; manifest icon/roundIcon references. Version14/name0.0.15-phase03.11, unchanged package/signing/storage/playback. Main application Kotlin is unchanged. Themed mode is an optional launcher-controlled tint of an original-derived alpha silhouette, retaining the triangular cutout and orbit; normal icon colours are unchanged. Android9 uses the normal full-colour fallback. New glyph geometry/lettering is not introduced.

[Deterministic previews](rendered/original-symbol-masks.png) use actual32/48/96/192pixel output sizes and four simulated masks, with identical red-pixel counts before/after clipping. These supersede generated contact-sheet approximations for implementation review; they are not Samsung screenshots. Actual platform AdaptiveIconDrawable bounds/mask/resource resolution, packaged legacy PNG decode, monochrome availability/cutout and alternate Canvas masks will be tested separately on Actions28/36/37. Broad geometry stays centered in the adaptive safe region. Platform launcher/OEM caching and Samsung recognition remain physical checks.

The original art is the approved source. No repeat A/B approval is required for its deterministic crop/size assets. Earlier generated proposals remain historical only. Asset generation script and hashes make the source and operations reproducible; CI compares resource/source outputs, while font-dependent documentation previews are not used as byte-exact cross-host goldens. Current official-policy access remains unverified; original artwork choice is not a Google Play/trademark clearance.

## Final automated outcome — 2026-12-12

[Verification complete within recorded scope](../test-evidence/phase-03-11-launcher/report.md): source047e2b9, test-only correction9b31488. CI75passes28/36; validAPI37job reused fromCI74.64Android cases+4upgrade/replacement+2restart perAPI,88JVM, lint0errors19warnings. All3native icon methods pass; APK certificate matches delivered13. Native renders were downloaded/visually inspected; actual v26fallback passes on28, optionalmonochrome36/37 passes. Raw failures/unrun checks remain: initialround-metadata test defect and isolatedGoldfish decoder error. Decoder error did not reproduce in fullcurrent75 nor3v14+3v13 repetitions; rootcauseunestablished, assertionsunchanged, no production decoder fix claimed.

Owner testAPK14uses exactoriginal supplied art, not generatedA/B. Samsung icon recognition/cache/themedbehaviour and update smoke checks remainunverified. PR14is unmerged; public Play/brand/key transition gates remain separate. No further design-selection question is needed for this original-source implementation.


## Samsung follow-up — 2026-12-13

Owner confirms the normal launcher icon/update and retained Library/preferences in response to that specific question: “Everything was perfect 100%”. [User-reported physical record](../test-evidence/phase-03-11-launcher/samsung-confirmation.md). Other unreported checks, newer-device themed appearance and public-brand/policy clearance remain separate; no artwork, package, signing or data change. [Integration plan](../integration-plan-2026-12-13.md) is for approval only; no PR merged.
