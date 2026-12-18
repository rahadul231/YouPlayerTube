# Release and update procedure

This app is a test/review build, not Play-ready. Read [signing and backups](signing.md), [release blockers](release-readiness-plan.md), [requirement matrix](release-readiness-matrix.md) and [testing/support](testing-and-support.md). Do not merge PRs, upload to Play, change key/package/backup policy, buy services or uninstall/clear owner data without the applicable explicit approval.

## Identify the build

Current package: `com.youplayertube.app`, schema1. Integrated main4725cb6 is owner-accepted code17; unmerged review branches add18collections,19history and now20browser (0.0.21-phase03.17). The newest browser candidate is withheld until its applicable checks pass; use the current browser report, not historical artifact links. [Exact source/build/test/signature/delivery status](test-evidence/phase-03-15-collections/report.md) is authoritative. Earlier milestone source/version tuples remain historical. A future update requires a code higher than the then-installed build, not an obsolete About-screen string.

1. Inspect Git status/full SHA and dependencies; do not package unrecorded functional changes or claim `main` when building a review branch. Record exact toolchain and commands.
2. Bump `versionCode`/`versionName` for a new functional update and review the owner verifier's expected version. Never change the expected public signer to make a mismatch pass. Keep namespace/applicationId and existing key. A docs/comment-only PR needs no update APK/version bump.
3. Run affected tests and assembly, record actual results and any unrun gate. Preserve earlier valid evidence only for unchanged code. A release-blocking failure is not cured by packaging the APK anyway.
4. For an owner update use only the **existing configured owner test key** in the trusted Cloud environment. Check its availability before building; absence is a blocker, not permission to let Android create a replacement. The environment's existing fail-closed init guard at `/workspace/work/apk-review/require-existing-key.init.gradle` is external Cloud configuration, not part of a portable clone and not a production signing setup. Do not copy private signing files to a clone or log their contents.
5. In that configured Cloud environment, after selecting its JDK/SDK, build with its existing guard:

```sh
sh ./gradlew --no-daemon -I /workspace/work/apk-review/require-existing-key.init.gradle :app:assembleDebug
python scripts/verify-owner-apk.py app/build/outputs/apk/debug/app-debug.apk
```

The script verifies public certificate/package and the **currently pinned code20**. Future version increments require an explicit expected-version update with review. Its match establishes the current test update identity, not production signing. Stop delivery on mismatch; never suggest uninstall to bypass it.

6. Record APK SHA-256 separately from certificate SHA-256, plus filename, source SHA, version metadata, test report and known limitations. Use `apksigner verify --print-certs` and SDK `aapt dump badging` when independently inspecting artifacts. Inspect real Library/settings/player as needed to catch stale downloads; About copy alone is insufficient. Compare the final downloaded bytes to the published APK checksum.
7. Deliver a clearly labelled test artifact with an exact filename and link. When uploading is authorized, attach APK/checksum/report only; never a keystore, signing properties, passwords, real app data or private media. If an upload endpoint is blocked, report that honestly and provide an allowed direct artifact rather than inventing a GitHub release URL. Expiring Actions links require sign-in/retention awareness and a signer check.
8. Owner installs **as an update**, without uninstall or clear-storage, then checks existing Library/preferences and affected functions. Do not claim Samsung verification before their response. If Android says incompatible, stop and inspect package/certificate/version; preserve data. A signing key is not an app-data backup.

## CI signing and secure signing jobs

Current workflow does not consume a reusable signing secret; default CI debug keys may differ from Cloud and between ephemeral runners. CI same-job replacement tests prove that controlled pair's retention, not compatibility with the owner's APK. Never relabel a CI-signed APK as an owner update solely because its version is higher.

A future reviewed signing job can consume GitHub encrypted secrets through a protected trusted environment. Suggested **names only** and restrictions are in [signing](signing.md). Do not enable it during this handover, run secret-bearing builds on arbitrary PR code or disclose secret values. Repository permissions alone do not prove a private key's existence or a tested backup.

## Production / Play transition remains separate

The existing debug key is not a production signing identity. Plan a production key/upload key and Play App Signing using current official guidance, secure backups and owner-controlled recovery. An upload key signs bundles for submission; Play's app-signing certificate determines installed identity. Do not assume it matches the test app. A different signer can prevent in-place replacement of the installed test app under this package, especially Android9. Explain and approve migration/export/relink consequences before changing anything; no silent uninstall or app-ID workaround.

`sh ./gradlew --no-daemon :app:bundleRelease` currently produces an **unsigned** AAB under `app/build/outputs/bundle/release/`; this is not proof of a signed, accepted Play upload. Production signing, bundle validation, policy/target compatibility, privacy policy/Data safety, dependency licences, distinct branding assessment and internal/any required closed testing are unresolved gates in the saved audit. Official policy access was blocked in that audit; do not claim current requirements verified. Console account-specific testing requirements remain unknown until the owner configures/checks it. Development can continue independently; guide account steps one at a time when needed.

Rollback means a reviewed forward fix with a higher versionCode and compatible schema/data. Do not force a lower-code install, destructive DB downgrade or storage reset on the owner's device. Retain previous source/reports privately as appropriate, but an old APK is not a safe data rollback procedure.


Phase03.15 review artifact: `YouPlayerTube-0.0.19-phase03.15-v18-fee0b1cc.apk`, tested sourcefee0b1cc41b80efe3ff4a9671dba88d02100e2ed. Existing owner certificate matches17; all392payloads match CI98. [Receipt and exact checksum](test-evidence/phase-03-15-collections/ci98-owner-delivery.json). Choose Update; never substitute the differently signed CI APK or uninstall to resolve an unexpected mismatch. No production-key or backup-policy change.


Phase03.16 targets an in-place owner v18→v19 test update, keeping the existing owner certificate, package, Roomv1, Library/collections/playlists/grants and backup policy. History is local-only and recording defaultsON when its new preference key is absent; OFF retains existing history, and subsequent actual play/resume after enabling can record. No production signing transition is authorized. APK identity/payload and actual update evidence must pass before delivery; [current report](test-evidence/phase-03-16-history/report.md).


Phase 03.16 final status: CI #100 at `346ec7b` passes 122 JVM tests, 12 focused history tests and 104 full Android tests on each API 28/36/37, plus upgrade/restart gates; lint has 0 errors and 26 warnings. Samsung v19 is unverified. PRs #22 and #23 remain unmerged. [Exact-source and signed-update evidence](test-evidence/phase-03-16-history/report.md).


Phase03.17 update boundary: code20 exceeds delivered19, with the same owner test certificate and package. Verify guarded final-source assembly, signature, payload equivalence to tested CI, exact checksum and actual upgrade/restart results before delivery. The independently signed ephemeral Actions APK is not an owner-compatible update. Internet/WebView networking adds privacy/terms review; provider shortcuts do not establish authenticated integration or filtering in external tabs. Current official-policy research in the browser audit supersedes the earlier access-blocked snapshot only for its documented sources/scope, not Play clearance. Production signing and publication remain unauthorized.
