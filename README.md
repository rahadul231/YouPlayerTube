# YouPlayerTube

Existing Kotlin/Compose Android application, package `com.youplayertube.app`. Operational review scope: local audio/video single and multiple import, Room Library with removal/relinking, saved sorting and background preference, Media3 playback, fullscreen overlays/orientation, background media controls, native video PiP and ordered session queues. Home YouTube integration, Downloads, collections editors and most Settings remain unfinished.

[Integration review and merge plan for approval](docs/integration-plan-2026-12-13.md) records the verified cumulative PR dependencies, current gates and next proposed functional milestone. Current premerge API28 gate is blocked by baseline plugin resolution; no merge is authorized by the plan.

**Start here: [developer handover and build guide](docs/developer-handover.md).** It covers a clone without private keys and links architecture, testing, supported devices/formats, migrations and release/update procedures.

Current review baseline is versionCode **14**, versionName **0.0.15-phase03.11**. Launcher resources use the owner's supplied original symbol without its wordmark; Samsung normal-icon appearance and retained Library/preferences are now [owner-confirmed](docs/test-evidence/phase-03-11-launcher/samsung-confirmation.md) (2026-12-13); other unreported checks remain unverified. The original PDF is not in Git; the supplied ten-screen image and actual logo artwork are recorded in [visual QA](docs/visual-qa.md) and [launcher provenance](artwork/launcher/source-provenance.json). Earlier milestone reports describe historical versions, not necessarily today's behaviour.

At handover, `main` remains `37999db` (foundation plus planning). Implementation PRs #3–#14 are stacked and unmerged; the current handover branch is `codex/developer-handover`, based on PR #14. Cloning only `main` will not give the current functional app. Review and merge order requires owner approval; do not merge automatically.

[Requirements](docs/requirements.md) preserve YPT-001–YPT-058 and add eight maintainability/handover requirements, YPT-059–YPT-066. Read [requirement status](docs/release-readiness-matrix.md), [authoritative progress](docs/progress.md), [current architecture](docs/architecture.md) and [release blockers](docs/release-readiness-plan.md). Definitions and planned features are not claims of implementation or passing tests.

Use Codex Cloud and GitHub Actions for owner builds; the owner's 4 GB Windows laptop does not need to build. New developers can use a capable machine with the pinned toolchain. Never install an arbitrary Actions APK over the owner's app: CI debug certificates can differ. See [signing](docs/signing.md) and [release/update checks](docs/release-and-update.md). No private key, password, owner data or APK belongs in Git.

YouTube references remain metadata only; planned YouTube playback uses the authorized embedded player. Native playback/PiP/background audio apply to imported local media today. Authorized remote playback/downloads remain planned workflows. No YouTube extraction, ad bypass or DRM workaround. Independent app; not affiliated with YouTube or Google. Production signing, privacy/store review and Play submission remain blocked or planned; no publication is authorized.
