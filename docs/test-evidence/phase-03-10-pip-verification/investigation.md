> Final verification is complete in [report.md](report.md). These chronological notes retain the hypotheses and pending/failed statuses as recorded during investigation.

# PR12 PiP close/reopen investigation — execution pending

Baseline: delivered owner version11, application17671e/report head18d9229. Samsung multiple import confirmation is in samsung-confirmation.md, separately from test evidence. Earlier failed/unrun reports and rejected adapter trials are retained unchanged in ../phase-03-10/.

## Hypothesis and bounded change

The old app retained a prepared paused decoder graph after its last PiP window was finished with background playback disabled. Disabling the video track alone did not serialize decoder/surface teardown with window destruction. Modern-emulator logs report released-codec operations, and the app then incorrectly marks the readable Library item unavailable. Whether the trigger is framework resource reclamation, window teardown timing or a test artifact must be verified by the controlled comparison; this is a hypothesis, not a finished diagnosis.

Candidate version12 releases preparation using Media3 stop(), retaining the same application player/media items/index/position, while invisible with background disabled. Visibility restoration prepares that same paused player. A finishing Activity detaches its surface before destruction. The background-enabled path continues audio with video disabled; no new player/service/queue/source is created. Delayed Library lookup does not prepare a new hidden decoder graph with background disabled. Explicit Stop still clears the session queue; suspended preparation does not clear data or queue metadata.

No renderer/decoder dependency or codec-selection change, auto-retry that masks errors, schema migration, data reset, signing change or provider-boundary change. The previous API37 adapter is retained.

## Required evidence

CI installs the actual delivered version11 production source18d9229 on each isolated emulator. Only test diagnostics/fixtures are refreshed. The same original paused-PiP-close/reopen test is executed, with failures preserved as baseline diagnostics, not counted as current passes. It must complete exactly one non-skipped case; an incomplete/aborted baseline capture fails its collection step. Current version12 then upgrades in place and executes all56 cases, four upgrade/replacement checkpoints and two restart outcomes/API28/36/37. Build/lint and81 JVM tests are separate gates.

The PiP test retains all original READY/error-free/video-size/playing-intent/item/player assertions. It additionally checks close/reopen position and logs elapsed lifecycle/decoder/error facts, including native codec error/recoverability. New real Android cases exercise two Home/return cycles with a paused7000ms three-item queue and a finishing PiP window with continuing background audio/queue/notification, actual video return and explicit Stop. Existing delayed-lookup assertions additionally require no prepared hidden decoder.

No assertion was disabled or relaxed. Baseline failures, candidate failures, passed gates and unrun checks must be reported separately. Root-cause classification and PR readiness remain PENDING until execution.

## First candidate b768eaa — actual results, retained

Run48654143851: baseline v11 focused PiP case passed on API28 and failed on API36 with native CodecException ENODEV(-19) after window destruction. On the same API36 emulator, v12 passed the original paused and playing PiP close/reopen checks: paused position1200ms retained, playing position1091ms advanced to1559ms, READY with no player/UI error. API28 passed56/56, four upgrade/replacement checkpoints and both restart checks.

API36 still failed1/56: the new stress case immediately finishes a background queue's PiP window while entry is animating. A native queueInputBuffer-on-Released-codec error prevented continuing audio. This is a real failed assertion, not counted as a pass. Later replacement/restart checks were unrun for that failed job. API37 failed existing Compose-plugin resolution before compilation;0 Android tests executed. All failed/unrun records are preserved.

The follow-up candidate retires the old PiP controller and synchronizes video detachment before an app-requested finish begins window destruction, and ignores late callbacks/parameter writes from released/finishing windows. The original callback owner is not allowed to re-enable video after closure. The rapid-close test is unchanged; no animation delay or relaxed assertion was added. Exact source and all-platform acceptance remain pending the next full run.

## Candidate2 c0def2f — PiP passes all platforms; separate results-test defect

Run48657669444: current-version API28 and API36 each passed56/56 plus all four upgrade/replacement checkpoints and both restart outcomes. API37 passed all PiP/window/queue cases but failed1/56 in the mixed import-results200% landscape visibility check (not a decoder error). Its later replacement/restart checks were unrun. Baseline v11 diagnostic remained a real failure on modern Android and a pass on28, separately retained.

The results test waited only for process fontScale, then scrolled a lazy item containing a long error paragraph. It did not await landscape dialog measurement or explicitly expose the filename heading inside a row taller than the viewport. Test-only repair waits for actual landscape/font configuration and measured landscape viewport, then scrolls the actual heading into view, retains both heading-display assertions and48dp Close check, and adds Close-visible plus numeric heading-bounds evidence. Production UI/player/APK are unchanged fromc0def2f. The next full run verifies all56 current tests on all platforms; no failed/unrun result is relabeled.
