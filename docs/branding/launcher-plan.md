# Launcher branding — proposal stage

2026-12-11, Asia/Dhaka. Owner authorized branding work after confirming portrait/landscape fullscreen on Samsung. **No icon design is approved by this authorization.** Owner explicitly requires an icon proposal and approval before implementation. This branch is documentation only, stacked on unmerged PR13; do not merge prior PRs automatically.

## Original references now supplied and reviewed

The owner supplied two images in this conversation on2026-12-11: `1793991313987_IMG_7011.PNG` (ten-screen composite) and `1793991313985_IMG_7010.JPG.jpeg` (logo/wordmark). These were visually reviewed in the conversation. The original PDF/vector master is still not on disk, but the supplied images are sufficient for this proposal; do not ask for the same images again. Earlier missing-reference notes are historical, superseded for proposal review.

The logo symbol is a red rounded rectangle containing a white play triangle, surrounded by a red elliptical orbital swoosh. The wordmark and underline are excluded from the launcher proposal. The first composite is a visual reference only: its YouTube/download/background claims, demo counts, architecture labels and feature checklist do not authorize changed provider boundaries or claims of implemented functionality. All58 requirements and current implementation statuses remain intact.

## Concrete previews — owner approval pending

![Original symbol and distinct alternative under illustrative launcher masks](previews/launcher-options-v1.png)

- **A — Original symbol:** symbol-only adaptation based on the supplied logo; no app-name text/wordmark. This is an illustrative reconstruction, not a pixel-exact extracted/traced source or approved production asset.
- **B — Distinct alternative (recommended):** an original white angular Y monogram with a broad open red orbit on charcoal, replacing the red play-button rectangle/white triangle combination. The app name/package remain unchanged; approval of this different mark is an explicit branding decision under YPT037/Q7, not permission to silently rewrite requirements.

Each option is shown as a circle, squircle, rounded square and monochrome/themed concept, with small-size views. The composite is AI-generated proposal artwork,1536×1024, saved with provenance/hash. Its48px/32px captions are illustrative, not measured production raster sizes. These are not Android-rendered masks, actual adaptive layers, verified safe-zone geometry or Samsung screenshots. Actual vector/layer geometry, monochrome legibility, density outputs and device behavior require verification after a choice is approved. No Android resources or manifest wiring have been implemented.

## Branding resemblance and Play preparation

Visual assessment: A retains the red rounded-rectangle/white-play-triangle combination strongly associated with YouTube. Adding the orbit does not remove that recognizable resemblance. B removes that combination and is more visually distinct while retaining the project's red/white/orbit theme. Recommend B for the next review step. This is a comparative design assessment, not trademark clearance or Google Play approval; the YouPlayerTube name and future store wording also need separate public-release review. No automatic rename or application-ID change.

Direct retrieval of the official YouTube developer branding guidelines and Google Play policy page was attempted, but the Cloud outbound proxy returned CONNECT403 for both. Exact URLs/results are saved in previews/official-policy-access.json. Current policy text was not successfully fetched or claimed verified. No policy conclusion or publishing guarantee is inferred from this blocked access; the existing release-readiness policy gate remains.

**Approval gate:** ask the owner to approve A or B, or request changes to this concrete preview. Stop before implementation. If approved, produce deterministic production artwork/layers faithful to the selected geometry, validate them under real Android masks and show material deviations for review. Neither the original project's existence nor provision of references approves a launcher proposal automatically.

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

## Current status

TESTED (user report): portrait and landscape fullscreen orientation on Samsung, recorded separately in PR13. IMPLEMENTED: documentation and proposal board only. Reference-review gap is resolved for this proposal by the two supplied images. **BLOCKED on owner icon-preview approval**, not on another reference upload. PLANNED after approval: adaptive/legacy/themed launcher resources, resource/render/build/upgrade verification and a higher-version owner-signed APK. Current app, package, permissions, signing setup, Room data/preferences and playback remain unchanged. No new APK/build is justified at this proposal-only stage; unchanged earlier automated results are not relabeled as launcher tests.
