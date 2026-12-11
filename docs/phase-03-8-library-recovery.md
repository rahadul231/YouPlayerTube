# Phase 03.8 — Library management/recovery and accessibility

Scope approved 2026-12-10 (Asia/Dhaka). Builds on the unmerged release-readiness branch/PR #9 and its stacked prerequisites; no PR is merged by this milestone. All 58 approved definitions, original ten-screen design intent, provider boundaries, package, Room v1 schema and backup policy remain unchanged. Missing original design artifacts remain missing.

## IMPLEMENTED

- Remove from Library asks for confirmation and removes app metadata/collection associations only. No original document is deleted, renamed, copied or written. Successful removal/relink stops the affected application-scoped playback session before releasing unused access.
- Read-only probes distinguish readable, missing/provider-not-found, lost permission, provider unavailable and unchecked. These states never delete entries. Visible rows are probed with bounded concurrency; Check file access retries; Locate file uses the system document picker. Actual tracks are inspected before accepting a relink, with lasting read permission required. Video remains video and audio remains audio.
- Transactional relink retains ID, creation date and collection/history associations. Ordinary save still prohibits source reclassification. A stale source or conflicting document owner cannot overwrite another entry. Failed/canceled writes roll back only newly acquired unused grants. Database failures never trigger destructive recreation.
- Reimporting the same document refreshes one existing entry and explicitly says Already in Library. After relink the retained ID is found by source; reimporting its former URI creates a separate entry. Equal filenames with different document URIs remain separate; no expensive or misleading byte/filename deduplication is claimed.
- Reactive, virtualized Library list retains DataStore sort and Room records. Availability is intentionally transient, because a provider can change independently of the database. Showing the first 100 metadata records remains a disclosed limitation.
- Filled red buttons use explicit black content (AA normal-text contrast); action text uses light red on dark surfaces. Player Close and Play/Pause/Retry use labeled icons, with 48 dp controls, full filename semantics, grouped traversal, an accessible overlay toggle and no blank clickable overlay containers. Video bounds remain independent of controls. Recovery remains available after playback errors. Queue buttons remain disabled and are labeled unavailable.
- Version code 9 / name 0.0.10-phase03.8. Same owner test signer required by delivery verifier. No new permissions or dependencies, no schema migration, no backup-policy or signing change.

## TESTED — automated scope

Actual results:64 JVM tests and42 Android tests plus4 separately sequenced upgrade/replacement checkpoints on EACH of API28,36,37.0; all passed. Real process-death/fresh-launch outcomes passed on each. [Complete report and failed attempts](test-evidence/phase-03-8/report.md). Lint0 errors/11 warnings.

JVM cases cover relink identity/creation, duplicate conflict, cancellation/new-grant rollback, type mismatch/damaged files, successful/failed removal, reimport after relink, equal names and transient access states, plus actual theme contrast pairs. Android cases use private synthetic read-only providers with real platform URI grants/revocation and actual moved files, real Room transactions/reopen/collections, original byte hashes, Library confirmation and accessibility semantics. Existing real video tests now exercise 200% small landscape layouts, normal/fullscreen transitions, playback controls and aspect ratio. Actual keyboard focus order is checked separately from TalkBack speech.

Actions tests update the actual Phase 03.7 version-code-8 application to version-code-9 using install -r, keeping marker bytes, Room metadata, sort, background preference and persisted URI access. Only the baseline's test APK fixtures are refreshed; baseline production sources stay unchanged. CI uses an isolated test key shared within a job; it is not the owner phone update APK. Same-owner-certificate verification is performed separately on the Cloud-built deliverable.

## UNVERIFIED / PLANNED / BLOCKED

Samsung checks for this milestone, actual TalkBack spoken output/order, maximum Samsung font setting/display zoom and provider-specific behavior remain UNVERIFIED until owner testing. Emulator semantics/keyboard checks do not establish TalkBack speech quality. Incoming calls/headphone disconnection remain unverified Samsung checks from prior milestones. Search/pagination, collections UI/history recording, queues and unfinished release scope remain PLANNED. Official-policy access/Play Console remain BLOCKED/unknown as documented by the audit; independent development continues without a policy or Play submission claim.

## Samsung checklist (update without uninstalling)

1. Install the verified v9 APK as an update. Confirm existing imports, sort and background setting remain.
2. Import one audio/video twice: one entry, Already in Library. Two different files sharing a name may remain distinct.
3. Remove a test entry, first Cancel then confirm. Verify its original file still opens in Samsung My Files; other entries remain.
4. Move a test file with My Files. If its provider no longer resolves the old reference, use Check file access, then Locate file. Some providers keep a stable URI after a move and it remains readable normally. Select its new location if needed; play it and restart the app. Canceling Locate leaves the entry unchanged. Selecting a file already used by another entry must show a conflict, retaining both.
5. Enable TalkBack and large (200% where available) font. Check labels/order, Library action reachability, confirmation actions, portrait/landscape playback, fullscreen show/hide, seeking and Back. Check readable button text. Report any clipped/spoken/untouchable controls.
6. Recheck background notification/Stop and PiP. No claims about Samsung incoming calls or headphone disconnection are added without your confirmation.
