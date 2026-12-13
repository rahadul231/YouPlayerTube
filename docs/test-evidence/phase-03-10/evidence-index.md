# Evidence index

The authoritative scope/counts/blocker are in report.md and verification-summary.json. Filenames from rejected trials are preserved; “final” in an earlier trial filename is not a claim that its APK was delivered.

| Evidence | Source / role |
|---|---|
| cloud-build.txt, jvm/, lint.xml | Shipping app17671e;81 JVM/build/lint |
| cloud-initial-build.txt | Earlier Cloud build of the import work |
| android-api28-final.*, api28-upgrade-restoration.txt | Shipping-source Android9 pass:54 cases,4 checkpoints,2 restart outcomes |
| android-api36-attempt2-failed.* | Latest executed shipping-source API36:54/1 failure |
| android-api37-attempt1-failed.* | Executed shipping-source API37:54/1 failure |
| android-api36-attempt1-failed.*, *decoder-attempt1* | Earlier shipping-source failed modern runs |
| ci-attempt1-*-precompile.txt, ci-attempt2-api37-precompile.txt | Plugin resolution failures before tests;0 executed |
| cloud-sync-codec-build.txt, jvm-final/, lint-final.xml, ci-final-build.txt, *sync-failed*, *sync-decoder-error* | REJECTED synchronous-adapter trialf1a2e76; not delivered |
| cloud-surface-fallback-build.txt, jvm-surface/, lint-surface.xml, ci-surface-build.txt, *surface-failed*, *surface-decoder-error* | REJECTED codec-recreation trial0659263; not delivered |
| artifacts-*.json | Remote metadata/links; no claim of downloaded or visually reviewed screenshots |
| delivery.md | Owner APK identity and blocked GitHub asset upload; direct chat download fallback |

Repeated trials are not added to unique shipping test counts. All four new import Android cases passed in each executed suite; the unrelated player failure is retained, not hidden or counted as a pass.
