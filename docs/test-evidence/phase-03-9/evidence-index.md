# Evidence index

Final results and test-source reuse are explained in report.md and verification-proof.json.

- Final Cloud: cloud-final-build.txt, jvm-final/ (73 cases), lint-final.xml, signature-final.txt.
- Final Actions build: actions-final-build-summary.txt, run48577986782/source7492f2d.
- Android28/36: api-28/36-device-tests.txt and device.xml; upgrade-restoration.txt has4 sequenced checkpoints and2 restoration outcomes each. These valid f060971 results are retained because the renderer change is guarded to37+.
- Android37: api-37-device-tests.txt/device.xml and upgrade-restoration.txt, focused run48575287275/job149254026907/source dc6caf5; final helper/opt-in changes no renderer settings or assertions.
- Failed/earlier results: attempt-prefixed files, api37-f060-failed-device.*, opt-in failure logs/XML, interrupted Cloud log. Their failures are preserved, not included as final passes. Older generic Cloud/JVM/signature paths are earlier candidates.
- Original work: resume-preservation-manifest.json lists the57 modified/untracked files snapshotted before resume edits, including51 evidence files. The full verified snapshot remains /workspace/work/phase039-resume-snapshot/saved-work-before-final-verification.zip.
- Actions artifact metadata: actions-artifacts.json. Synthetic screenshots remain in Actions; pixels and TalkBack speech were not independently reviewed here.

Final build-only device job was intentionally unrun; older failed API37's later replacement/restoration checks were unrun. New API37 completion is independently recorded. Samsung queue/update checks and the listed accessibility/interruption checks remain manual/unverified. No signing keys or passwords are in this evidence set.
