# Phase 03.10 delivery — 2026-12-11 Asia/Dhaka

Owner review APK: `YouPlayerTube-0.0.12-phase03.10-v11-d69b0f47.apk`.

- Application source: `17671e0f08ec7e0f9a43cf3755e2e398dfa0ca07`.
- Version code11/name0.0.12-phase03.10; previous delivered owner code10.
- Package com.youplayertube.app; original test signing certificate; no private key/password in repository or delivery.
- APK SHA256: `d69b0f47115aa51af9973b26a39c3a6891115d1103ee34f731f0bad2312ac19c`.
- Public certificate SHA256: `1d752f8188831d8c46717f6ea0af00e4018d00b5ea7521f14cca31e59fb357c2`.
- PR12 remains draft/unmerged. Final app/test files match17671e exactly. Original player matches Phase03.9; rejected decoder trials are excluded.

New batch tests pass on APIs28/36/37,81 JVM tests pass, and Android9 passes all54 tests plus upgrade/replacement/restart checks. The existing paused PiP close/reopen check still fails on modern emulators. Complete cross-version acceptance and merge readiness are BLOCKED, not passing. Samsung batch/update acceptance remains manual. See report.md and verification-summary.json for actual results and unrun checks.

GitHub test-release asset upload was attempted, but the Cloud proxy denied CONNECT to uploads.github.com with403. No release/tag remains published. Git pushes and PR access work. No network policy was changed, and no key/credential was uploaded. The owner APK, reports archive, SHA256SUMS and Samsung instructions are delivered as absolute file links in the originating chat; supported desktop clients provide Save as….

Install as an update; do not uninstall/clear storage. Library records/preferences/grants and the previous schema/backup policy remain. Session queues have their existing Stop/process/update lifetime. Do not substitute differently signed Actions APKs.
