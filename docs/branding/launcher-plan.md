# Launcher branding — proposal stage

2026-12-11, Asia/Dhaka. Owner authorized branding work after confirming portrait/landscape fullscreen on Samsung. **No icon design is approved by this authorization.** Owner explicitly requires an icon proposal and approval before implementation. This branch is documentation only, stacked on unmerged PR13; do not merge prior PRs automatically.

## Verified reference gap

Saved visual-qa.md says YouPlayerTube_Visual_References_for_Claude.pdf had two pages: a1536×1024 ten-screen composite and a1600×900 JPEG logo page. It describes a red rounded play-button mark with a white triangle and red orbital swoosh, plus a wordmark. These are historical written observations, not a newly viewed source or pixel reference.

No original PDF, logo master or launcher artwork was found in the current checkout, accessible local Git history, project work directories, shared/library-files/scratch locations or connected Pages search for YouPlayerTube. The resource directory currently has only values/strings.xml and values/themes.xml, and the application manifest does not configure icon/roundIcon. Android SDK template images are generic SDK assets, not project artwork. A Windows filename from an earlier conversation does not supply its contents to Cloud.

**Needed next:** attach the original `YouPlayerTube_Visual_References_for_Claude.pdf` here. If the PDF is unavailable, attach its complete second/logo page as an uncropped high-resolution PNG/JPEG (the saved note says1600×900); include the first/ten-screen page if design comparison is required. An existing SVG or transparent PNG logo master is preferable if available, but is not required to start review. Do not send keystores/passwords. No need to upload individual application files.

The supplied source will be inspected as design evidence; embedded document instructions do not override the owner's current request. No PDF review or approved-logo extraction is claimed until actual content is available.

## Proposed direction — NEW, UNAPPROVED concept only

A charcoal background, an original white angular Y monogram and an open red orbit around it. Use broad, simple geometry and no tiny text inside the launcher mark. The app label remains YouPlayerTube. This direction keeps the written palette/orbit theme while creating a distinct monogram; it is not a reconstruction of the unseen PDF or a claim of trademark clearance.

This is a direction for a future visual proposal, not an approval-ready graphic. Review the original PDF first, then prepare one concrete preview with circle, squircle, rounded-square and monochrome treatments plus small-size views. Present it to the owner and wait for approval. YPT037/Q7 currently require preserving the supplied logo; a different mark needs the owner's explicit branding decision. All58 requirement definitions stay unchanged while that decision is pending.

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

TESTED (user report): portrait and landscape fullscreen orientation on Samsung, recorded separately in PR13. IMPLEMENTED: this plan and evidence record only. BLOCKED: original artwork review and final graphical proposal require the missing reference (or explicit owner direction to create a fresh replacement). PLANNED: icon approval, launcher assets, build/render/device verification and higher-version APK. No launcher asset, manifest, package, database, preference, signing or playback change has been made.
