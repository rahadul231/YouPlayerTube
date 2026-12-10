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
